package com.example.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.util.Log
import com.example.model.AppLanguage
import com.example.model.AudioPlaybackTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.sin

enum class StoryAudioMode {
    NONE,
    RECORDED_AUDIO,
    LANGUAGE_TTS
}

data class StoryNarrationState(
    val isEngineReady: Boolean = false,
    val audioMode: StoryAudioMode = StoryAudioMode.NONE,
    val activeLanguage: AppLanguage = AppLanguage.TELUGU,
    val isLanguageVoiceAvailable: Boolean = true,
    val voiceStatusMessage: String = "",
    val errorMessage: String? = null,
    val availableVoicesForLanguage: List<String> = emptyList(),
    val selectedVoiceGender: String = "default",
    val currentTrack: AudioPlaybackTrack? = null,
    val currentSentenceIndex: Int = 0,
    val currentPositionMs: Long = 0L,
    val durationMs: Long = 0L,
    val isLoading: Boolean = false,
    val isBuffering: Boolean = false,
    val isPlaying: Boolean = false,
    val isPaused: Boolean = false,
    val playbackSpeed: Float = 1.0f,
    val repeatEnabled: Boolean = false,
    val autoNextEnabled: Boolean = true,
    val tanpuraEnabled: Boolean = false,
    val sleepTimerRemainingSec: Int = 0
) {
    // Compatibility helper properties for existing UI bindings
    val isTeluguVoiceAvailable: Boolean get() = isLanguageVoiceAvailable
    val voiceStatusMessageTelugu: String get() = voiceStatusMessage
}

/**
 * Dedicated Story Narration Engine (strictly separate from MusicPlaybackService).
 * - Supports recorded narration audio (MP3/AAC via MediaPlayer) when a story episode has an authorized audioUrl.
 * - Falls back to language-matched Android TextToSpeech (te-IN, en-IN, hi-IN, ta-IN, kn-IN, ml-IN) when recorded
 *   narration is unavailable — NEVER silently falling back to an unrelated language.
 * - Fixes cold-start TTS race conditions by queueing pending playback until TextToSpeech.onInit completes.
 * - Verifies engine.speak() return codes and reports clear, retryable errors instead of fake playback state.
 * - Enforces single active narration session and mutual exclusion with MusicPlaybackService.
 */
class StoryNarrationService(
    private val context: Context,
    private val onWillStartPlayback: () -> Unit = {},
    private val onProgressPersist: (AudioPlaybackTrack, Int, Long, Long, Float) -> Unit = { _, _, _, _, _ -> },
    private val onTrackCompletedAutoNext: (AudioPlaybackTrack) -> Unit = {}
) : TextToSpeech.OnInitListener {

    companion object {
        private const val TAG = "StoryNarrationService"
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private var focusRequest: AudioFocusRequest? = null

    private var tts: TextToSpeech? = null
    private var recordedPlayer: MediaPlayer? = null
    private var progressJob: Job? = null
    private var sleepTimerJob: Job? = null
    private var droneJob: Job? = null
    private var audioTrack: AudioTrack? = null
    private var activeLanguageVoices: List<Voice> = emptyList()
    private var activeSessionId: Long = 0L
    private var pendingTrackRequest: Pair<AudioPlaybackTrack, Int>? = null
    private var noisyReceiverRegistered = false

    private val _state = MutableStateFlow(StoryNarrationState())
    val state: StateFlow<StoryNarrationState> = _state.asStateFlow()

    private val becomingNoisyReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            if (intent?.action == AudioManager.ACTION_AUDIO_BECOMING_NOISY) {
                pause()
            }
        }
    }

    init {
        try {
            tts = TextToSpeech(context.applicationContext, this)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to construct Android TextToSpeech: ${e.message}", e)
            _state.update {
                it.copy(
                    isEngineReady = false,
                    isLanguageVoiceAvailable = false,
                    errorMessage = "Text-to-Speech initialization failed: ${e.localizedMessage ?: "unknown error"}"
                )
            }
        }
    }

    override fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS) {
            Log.e(TAG, "TextToSpeech.onInit failed with status=$status")
            pendingTrackRequest = null
            _state.update {
                it.copy(
                    isEngineReady = false,
                    isLoading = false,
                    isPlaying = false,
                    isLanguageVoiceAvailable = false,
                    errorMessage = "వాయిస్ ఇంజిన్ ప్రారంభించడంలో లోపం జరిగింది. దయచేసి TTS సెట్టింగ్స్ తనిఖీ చేసి మళ్ళీ ప్రయత్నించండి.",
                    voiceStatusMessage = "వాయిస్ ఇంజిన్ ప్రారంభించడంలో లోపం (status=$status)."
                )
            }
            return
        }

        val engine = tts ?: return
        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                scope.launch {
                    _state.update { it.copy(isLoading = false, isBuffering = false, errorMessage = null) }
                }
            }

            override fun onDone(utteranceId: String?) {
                val parsed = parseUtteranceId(utteranceId) ?: return
                scope.launch {
                    if (parsed.first != activeSessionId) return@launch
                    val cur = _state.value
                    val track = cur.currentTrack ?: return@launch
                    if (!cur.isPlaying || cur.audioMode != StoryAudioMode.LANGUAGE_TTS) return@launch

                    val nextIndex = parsed.second + 1
                    if (nextIndex < track.sentences.size) {
                        _state.update { it.copy(currentSentenceIndex = nextIndex) }
                        onProgressPersist(track, nextIndex, 0L, 0L, cur.playbackSpeed)
                        delay(260L)
                        if (_state.value.isPlaying && activeSessionId == parsed.first) {
                            speakCurrentSentence()
                        }
                    } else if (cur.repeatEnabled) {
                        _state.update { it.copy(currentSentenceIndex = 0) }
                        delay(400L)
                        if (_state.value.isPlaying && activeSessionId == parsed.first) {
                            speakCurrentSentence()
                        }
                    } else {
                        stopTanpuraDrone()
                        _state.update { it.copy(isPlaying = false, isPaused = false, currentSentenceIndex = 0) }
                        onProgressPersist(track, track.sentences.size, 0L, 0L, cur.playbackSpeed)
                        if (cur.autoNextEnabled) {
                            onTrackCompletedAutoNext(track)
                        }
                    }
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                handleTtsPlaybackError("TTS utterance failed for id=$utteranceId")
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                handleTtsPlaybackError("TTS utterance error code=$errorCode")
            }
        })

        val initialLang = _state.value.activeLanguage
        configureTtsForLanguage(initialLang)

        val pending = pendingTrackRequest
        pendingTrackRequest = null
        if (pending != null) {
            playTrack(pending.first, pending.second)
        }
    }

    private fun handleTtsPlaybackError(reason: String) {
        Log.e(TAG, reason)
        scope.launch {
            stopTanpuraDrone()
            _state.update {
                it.copy(
                    isPlaying = false,
                    isPaused = false,
                    isLoading = false,
                    isBuffering = false,
                    errorMessage = "కథ ఆడియో ప్లే చేయడంలో లోపం జరిగింది ($reason). దయచేసి వాయిస్ డేటా తనిఖీ చేసి మళ్ళీ ప్రయత్నించండి."
                )
            }
        }
    }

    private fun configureTtsForLanguage(language: AppLanguage): Boolean {
        val engine = tts ?: return false
        val locale = Locale.forLanguageTag(language.localeTag)
        val availability = try {
            engine.isLanguageAvailable(locale)
        } catch (e: Exception) {
            Log.e(TAG, "isLanguageAvailable failed for ${language.localeTag}: ${e.message}")
            TextToSpeech.LANG_NOT_SUPPORTED
        }
        val available = availability >= TextToSpeech.LANG_AVAILABLE

        val voices = try {
            engine.voices?.filter { v ->
                v.locale?.language?.equals(language.code, ignoreCase = true) == true
            }?.sortedBy { it.name }.orEmpty()
        } catch (_: Exception) {
            emptyList()
        }
        activeLanguageVoices = voices

        if (available) {
            engine.language = locale
            engine.setSpeechRate(_state.value.playbackSpeed)
            engine.setPitch(1.0f)
            applyVoiceGender(_state.value.selectedVoiceGender, locale)
        }

        val statusMsg = if (available) {
            ""
        } else {
            "${language.nativeName} (${language.localeTag}) voice data is not installed on this device. Install the ${language.englishName} TTS voice pack so narration does not fall back to another language."
        }

        _state.update {
            it.copy(
                isEngineReady = true,
                activeLanguage = language,
                isLanguageVoiceAvailable = available,
                availableVoicesForLanguage = voices.map { v -> v.name },
                voiceStatusMessage = statusMsg
            )
        }
        return available
    }

    fun playTrack(
        track: AudioPlaybackTrack,
        startSentenceIndex: Int = 0,
        startPositionMs: Long = 0L
    ) {
        if (track.sentences.isEmpty() && track.recordedAudioUrl.isNullOrBlank()) {
            _state.update {
                it.copy(
                    currentTrack = track,
                    isPlaying = false,
                    isLoading = false,
                    errorMessage = "Story audio and narration text are both unavailable for this episode."
                )
            }
            return
        }

        // Stop any previous playback & notify coordinator so MusicPlaybackService pauses
        onWillStartPlayback()
        releaseRecordedPlayerOnly()
        tts?.stop()
        stopTanpuraDrone()

        // Prefer recorded narration audio when a valid URL is configured
        val recordedUrl = track.recordedAudioUrl?.takeIf { it.isNotBlank() }
        if (recordedUrl != null) {
            playRecordedNarration(track, recordedUrl, startPositionMs)
            return
        }

        // Otherwise use language-matched TTS (never silently falling back to another language)
        val cur = _state.value
        if (!cur.isEngineReady) {
            pendingTrackRequest = track to startSentenceIndex
            _state.update {
                it.copy(
                    currentTrack = track,
                    audioMode = StoryAudioMode.LANGUAGE_TTS,
                    activeLanguage = track.language,
                    currentSentenceIndex = startSentenceIndex.coerceIn(0, track.sentences.lastIndex),
                    isLoading = true,
                    isPlaying = false,
                    isPaused = false,
                    errorMessage = null
                )
            }
            return
        }

        val langAvailable = configureTtsForLanguage(track.language)
        if (!langAvailable) {
            Log.w(TAG, "Requested TTS language ${track.language.localeTag} unavailable; refusing silent fallback.")
            _state.update {
                it.copy(
                    currentTrack = track,
                    audioMode = StoryAudioMode.LANGUAGE_TTS,
                    isPlaying = false,
                    isPaused = false,
                    isLoading = false,
                    errorMessage = "${track.language.nativeName} (${track.language.localeTag}) voice data is not installed on this device."
                )
            }
            return
        }

        requestAudioFocus()
        registerNoisyReceiver()
        activeSessionId++
        val safeIdx = startSentenceIndex.coerceIn(0, track.sentences.lastIndex)
        _state.update {
            it.copy(
                currentTrack = track,
                audioMode = StoryAudioMode.LANGUAGE_TTS,
                activeLanguage = track.language,
                currentSentenceIndex = safeIdx,
                currentPositionMs = 0L,
                durationMs = 0L,
                isLoading = false,
                isBuffering = false,
                isPlaying = true,
                isPaused = false,
                errorMessage = null,
                tanpuraEnabled = track.playTanpuraDrone || it.tanpuraEnabled
            )
        }
        onProgressPersist(track, safeIdx, 0L, 0L, _state.value.playbackSpeed)
        if (_state.value.tanpuraEnabled) {
            startTanpuraDrone(track.droneFreqHz)
        }
        speakCurrentSentence()
    }

    private fun playRecordedNarration(
        track: AudioPlaybackTrack,
        url: String,
        startPositionMs: Long
    ) {
        requestAudioFocus()
        registerNoisyReceiver()
        activeSessionId++

        _state.update {
            it.copy(
                currentTrack = track,
                audioMode = StoryAudioMode.RECORDED_AUDIO,
                activeLanguage = track.language,
                currentPositionMs = startPositionMs.coerceAtLeast(0L),
                durationMs = 0L,
                isLoading = true,
                isBuffering = true,
                isPlaying = false,
                isPaused = false,
                errorMessage = null
            )
        }

        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                if (url.startsWith("http://", ignoreCase = true) || url.startsWith("https://", ignoreCase = true)) {
                    setDataSource(url)
                } else {
                    setDataSource(context.applicationContext, Uri.parse(url))
                }
                setOnPreparedListener { player ->
                    val dur = player.duration.toLong().coerceAtLeast(0L)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        try {
                            player.playbackParams = PlaybackParams().setSpeed(_state.value.playbackSpeed)
                        } catch (_: Exception) {
                        }
                    }
                    if (startPositionMs > 0L && (dur == 0L || startPositionMs < dur)) {
                        player.seekTo(startPositionMs.toInt())
                    }
                    player.start()
                    _state.update {
                        it.copy(
                            isLoading = false,
                            isBuffering = false,
                            isPlaying = true,
                            isPaused = false,
                            durationMs = dur,
                            currentPositionMs = player.currentPosition.toLong().coerceAtLeast(0L),
                            errorMessage = null
                        )
                    }
                    startRecordedProgressTicker()
                }
                setOnInfoListener { _, what, _ ->
                    when (what) {
                        MediaPlayer.MEDIA_INFO_BUFFERING_START -> {
                            _state.update { it.copy(isBuffering = true) }
                            true
                        }
                        MediaPlayer.MEDIA_INFO_BUFFERING_END -> {
                            _state.update { it.copy(isBuffering = false) }
                            true
                        }
                        else -> false
                    }
                }
                setOnCompletionListener {
                    stopRecordedProgressTicker()
                    val cur = _state.value
                    onProgressPersist(track, track.sentences.size, cur.durationMs, cur.durationMs, cur.playbackSpeed)
                    if (cur.repeatEnabled) {
                        playRecordedNarration(track, url, 0L)
                    } else {
                        _state.update { it.copy(isPlaying = false, isPaused = false, currentPositionMs = 0L) }
                        if (cur.autoNextEnabled) {
                            onTrackCompletedAutoNext(track)
                        }
                    }
                }
                setOnErrorListener { _, what, extra ->
                    Log.e(TAG, "Recorded story audio failed for track=${track.id}: what=$what extra=$extra")
                    stopRecordedProgressTicker()
                    releaseRecordedPlayerOnly()
                    _state.update {
                        it.copy(
                            isLoading = false,
                            isBuffering = false,
                            isPlaying = false,
                            isPaused = false,
                            errorMessage = "Recorded story audio failed (code $what/$extra). Check network connection or retry."
                        )
                    }
                    true
                }
                prepareAsync()
            }
            recordedPlayer = mp
        } catch (e: Exception) {
            Log.e(TAG, "Failed to open recorded narration URL for track=${track.id}: ${e.message}", e)
            releaseRecordedPlayerOnly()
            _state.update {
                it.copy(
                    isLoading = false,
                    isBuffering = false,
                    isPlaying = false,
                    isPaused = false,
                    errorMessage = e.localizedMessage ?: "Unable to load recorded story audio."
                )
            }
        }
    }

    fun retry() {
        val cur = _state.value
        val track = cur.currentTrack ?: return
        playTrack(track, cur.currentSentenceIndex, cur.currentPositionMs)
    }

    fun restart() {
        val track = _state.value.currentTrack ?: return
        playTrack(track, 0, 0L)
    }

    fun speakSingleMantra(mantraText: String, language: AppLanguage = AppLanguage.TELUGU) {
        if (!_state.value.isEngineReady) return
        if (!configureTtsForLanguage(language)) return
        onWillStartPlayback()
        requestAudioFocus()
        val engine = tts ?: return
        engine.language = Locale.forLanguageTag(language.localeTag)
        engine.setSpeechRate(_state.value.playbackSpeed)
        val result = engine.speak(mantraText, TextToSpeech.QUEUE_FLUSH, null, "mantra_${System.currentTimeMillis()}")
        if (result != TextToSpeech.SUCCESS) {
            Log.e(TAG, "speakSingleMantra returned error code=$result")
        }
    }

    fun togglePlayPause() {
        val cur = _state.value
        val track = cur.currentTrack ?: return
        when {
            cur.isPlaying -> pause()
            cur.isPaused -> resume()
            else -> playTrack(track, cur.currentSentenceIndex, cur.currentPositionMs)
        }
    }

    fun pause() {
        activeSessionId++
        val cur = _state.value
        if (cur.audioMode == StoryAudioMode.RECORDED_AUDIO) {
            try {
                recordedPlayer?.let { mp ->
                    if (mp.isPlaying) mp.pause()
                    val pos = mp.currentPosition.toLong().coerceAtLeast(0L)
                    cur.currentTrack?.let { onProgressPersist(it, cur.currentSentenceIndex, pos, cur.durationMs, cur.playbackSpeed) }
                    _state.update { it.copy(isPlaying = false, isPaused = true, currentPositionMs = pos) }
                }
            } catch (_: Exception) {
            }
            stopRecordedProgressTicker()
        } else {
            tts?.stop()
            stopTanpuraDrone()
            cur.currentTrack?.let { onProgressPersist(it, cur.currentSentenceIndex, 0L, 0L, cur.playbackSpeed) }
            _state.update { it.copy(isPlaying = false, isPaused = true) }
        }
    }

    fun resume() {
        val cur = _state.value
        val track = cur.currentTrack ?: return
        onWillStartPlayback()
        requestAudioFocus()
        registerNoisyReceiver()
        if (cur.audioMode == StoryAudioMode.RECORDED_AUDIO) {
            val mp = recordedPlayer ?: run {
                playTrack(track, cur.currentSentenceIndex, cur.currentPositionMs)
                return
            }
            try {
                mp.start()
                _state.update { it.copy(isPlaying = true, isPaused = false, errorMessage = null) }
                startRecordedProgressTicker()
            } catch (e: Exception) {
                Log.e(TAG, "Resume recorded story failed: ${e.message}")
                _state.update { it.copy(isPlaying = false, errorMessage = "Unable to resume narration.") }
            }
        } else {
            if (!cur.isEngineReady || !cur.isLanguageVoiceAvailable) {
                playTrack(track, cur.currentSentenceIndex, 0L)
                return
            }
            activeSessionId++
            _state.update { it.copy(isPlaying = true, isPaused = false, errorMessage = null) }
            if (cur.tanpuraEnabled) {
                startTanpuraDrone(track.droneFreqHz)
            }
            speakCurrentSentence()
        }
    }

    fun stop() {
        activeSessionId++
        pendingTrackRequest = null
        releaseRecordedPlayerOnly()
        tts?.stop()
        stopTanpuraDrone()
        abandonAudioFocus()
        unregisterNoisyReceiver()
        sleepTimerJob?.cancel()
        _state.update {
            it.copy(
                isPlaying = false,
                isPaused = false,
                isLoading = false,
                isBuffering = false,
                currentSentenceIndex = 0,
                currentPositionMs = 0L,
                sleepTimerRemainingSec = 0
            )
        }
    }

    fun dismissPlayer() {
        stop()
        _state.update { it.copy(currentTrack = null, errorMessage = null, audioMode = StoryAudioMode.NONE) }
    }

    fun seekToSentence(index: Int) {
        val cur = _state.value
        val track = cur.currentTrack ?: return
        if (track.sentences.isEmpty()) return
        val safeIdx = index.coerceIn(0, track.sentences.lastIndex)
        activeSessionId++
        tts?.stop()
        _state.update { it.copy(currentSentenceIndex = safeIdx) }
        onProgressPersist(track, safeIdx, cur.currentPositionMs, cur.durationMs, cur.playbackSpeed)
        if (cur.isPlaying && cur.audioMode == StoryAudioMode.LANGUAGE_TTS) {
            speakCurrentSentence()
        }
    }

    fun seekToPositionMs(positionMs: Long) {
        val cur = _state.value
        if (cur.audioMode != StoryAudioMode.RECORDED_AUDIO) return
        val mp = recordedPlayer ?: return
        val clamped = if (cur.durationMs > 0L) positionMs.coerceIn(0L, cur.durationMs) else positionMs.coerceAtLeast(0L)
        try {
            mp.seekTo(clamped.toInt())
            _state.update { it.copy(currentPositionMs = clamped) }
            cur.currentTrack?.let { onProgressPersist(it, cur.currentSentenceIndex, clamped, cur.durationMs, cur.playbackSpeed) }
        } catch (_: Exception) {
        }
    }

    fun nextSentence() {
        val cur = _state.value
        val track = cur.currentTrack ?: return
        if (cur.currentSentenceIndex < track.sentences.lastIndex) {
            seekToSentence(cur.currentSentenceIndex + 1)
        }
    }

    fun previousSentence() {
        val cur = _state.value
        if (cur.currentSentenceIndex > 0) {
            seekToSentence(cur.currentSentenceIndex - 1)
        }
    }

    fun setPlaybackSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.75f, 2.0f)
        tts?.setSpeechRate(clamped)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            try {
                recordedPlayer?.let { mp ->
                    if (_state.value.audioMode == StoryAudioMode.RECORDED_AUDIO) {
                        mp.playbackParams = PlaybackParams().setSpeed(clamped)
                    }
                }
            } catch (_: Exception) {
            }
        }
        _state.update { it.copy(playbackSpeed = clamped) }
        if (_state.value.isPlaying && _state.value.audioMode == StoryAudioMode.LANGUAGE_TTS) {
            activeSessionId++
            tts?.stop()
            speakCurrentSentence()
        }
    }

    fun setVoiceGender(gender: String) {
        _state.update { it.copy(selectedVoiceGender = gender) }
        val locale = Locale.forLanguageTag(_state.value.activeLanguage.localeTag)
        applyVoiceGender(gender, locale)
        if (_state.value.isPlaying && _state.value.audioMode == StoryAudioMode.LANGUAGE_TTS) {
            activeSessionId++
            tts?.stop()
            speakCurrentSentence()
        }
    }

    fun toggleRepeat() {
        _state.update { it.copy(repeatEnabled = !it.repeatEnabled) }
    }

    fun toggleAutoNext() {
        _state.update { it.copy(autoNextEnabled = !it.autoNextEnabled) }
    }

    fun toggleTanpuraDrone() {
        val next = !_state.value.tanpuraEnabled
        _state.update { it.copy(tanpuraEnabled = next) }
        if (next && _state.value.isPlaying && _state.value.audioMode == StoryAudioMode.LANGUAGE_TTS) {
            startTanpuraDrone(_state.value.currentTrack?.droneFreqHz ?: 146.83f)
        } else {
            stopTanpuraDrone()
        }
    }

    fun setSleepTimerMinutes(minutes: Int) {
        sleepTimerJob?.cancel()
        if (minutes <= 0) {
            _state.update { it.copy(sleepTimerRemainingSec = 0) }
            return
        }
        val totalSec = minutes * 60
        _state.update { it.copy(sleepTimerRemainingSec = totalSec) }
        sleepTimerJob = scope.launch {
            var remaining = totalSec
            while (remaining > 0 && isActive) {
                delay(1000L)
                remaining--
                _state.update { it.copy(sleepTimerRemainingSec = remaining) }
            }
            if (remaining <= 0) {
                pause()
            }
        }
    }

    fun createInstallVoiceIntent(): Intent {
        return Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    private fun applyVoiceGender(gender: String, locale: Locale) {
        val engine = tts ?: return
        if (activeLanguageVoices.isEmpty()) {
            engine.setPitch(
                when (gender) {
                    "male" -> 0.86f
                    "female" -> 1.12f
                    else -> 1.0f
                }
            )
            return
        }
        val matched = when (gender) {
            "male" -> activeLanguageVoices.firstOrNull {
                it.name.contains("male", ignoreCase = true) ||
                    it.name.contains("teb", ignoreCase = true) ||
                    it.name.contains("ted", ignoreCase = true)
            }
            "female" -> activeLanguageVoices.firstOrNull {
                it.name.contains("female", ignoreCase = true) ||
                    it.name.contains("tea", ignoreCase = true) ||
                    it.name.contains("tec", ignoreCase = true)
            }
            else -> activeLanguageVoices.firstOrNull()
        }
        if (matched != null) {
            try {
                engine.voice = matched
                engine.setPitch(1.0f)
            } catch (_: Exception) {
                engine.language = locale
            }
        } else {
            engine.setPitch(if (gender == "male") 0.86f else if (gender == "female") 1.12f else 1.0f)
        }
    }

    private fun speakCurrentSentence() {
        val engine = tts
        val cur = _state.value
        val track = cur.currentTrack ?: return
        if (engine == null || !cur.isEngineReady || !cur.isLanguageVoiceAvailable) {
            handleTtsPlaybackError("TTS engine or ${track.language.localeTag} voice unavailable")
            return
        }
        val sentence = track.sentences.getOrNull(cur.currentSentenceIndex) ?: return

        engine.language = Locale.forLanguageTag(track.language.localeTag)
        engine.setSpeechRate(cur.playbackSpeed)
        val params = Bundle().apply {
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
        }
        val utteranceId = "${activeSessionId}:${cur.currentSentenceIndex}"
        val status = engine.speak(sentence, TextToSpeech.QUEUE_FLUSH, params, utteranceId)
        if (status != TextToSpeech.SUCCESS) {
            handleTtsPlaybackError("engine.speak returned status=$status")
        }
    }

    private fun startRecordedProgressTicker() {
        stopRecordedProgressTicker()
        progressJob = scope.launch {
            var tick = 0
            while (isActive) {
                val mp = recordedPlayer
                val cur = _state.value
                if (mp != null && cur.isPlaying && cur.audioMode == StoryAudioMode.RECORDED_AUDIO) {
                    try {
                        val pos = mp.currentPosition.toLong().coerceAtLeast(0L)
                        val dur = mp.duration.toLong().coerceAtLeast(cur.durationMs)
                        _state.update { it.copy(currentPositionMs = pos, durationMs = dur) }
                        if (tick % 5 == 0) {
                            cur.currentTrack?.let { onProgressPersist(it, cur.currentSentenceIndex, pos, dur, cur.playbackSpeed) }
                        }
                    } catch (_: Exception) {
                    }
                }
                tick++
                delay(500L)
            }
        }
    }

    private fun stopRecordedProgressTicker() {
        progressJob?.cancel()
        progressJob = null
    }

    private fun releaseRecordedPlayerOnly() {
        stopRecordedProgressTicker()
        try {
            recordedPlayer?.stop()
        } catch (_: Exception) {
        }
        try {
            recordedPlayer?.reset()
            recordedPlayer?.release()
        } catch (_: Exception) {
        }
        recordedPlayer = null
    }

    private fun parseUtteranceId(id: String?): Pair<Long, Int>? {
        if (id == null) return null
        val parts = id.split(":")
        if (parts.size != 2) return null
        val session = parts[0].toLongOrNull() ?: return null
        val idx = parts[1].toIntOrNull() ?: return null
        return session to idx
    }

    private fun startTanpuraDrone(baseFreqHz: Float) {
        stopTanpuraDrone()
        droneJob = scope.launch(Dispatchers.Default) {
            try {
                val sampleRate = 22050
                val bufferSamples = sampleRate / 4
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(maxOf(minBuf, bufferSamples * 2))
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
                audioTrack = track
                track.play()

                val pcm = ShortArray(bufferSamples)
                var sampleIndex = 0L
                val sa = baseFreqHz.toDouble()
                val pa = sa * 1.5
                val highSa = sa * 2.0

                while (isActive) {
                    for (i in pcm.indices) {
                        val t = (sampleIndex + i).toDouble() / sampleRate
                        val env = 0.65 + 0.35 * sin(2.0 * PI * 0.22 * t)
                        val wave = (
                            0.50 * sin(2.0 * PI * sa * t) +
                                0.28 * sin(2.0 * PI * pa * t) +
                                0.22 * sin(2.0 * PI * highSa * t)
                            ) * env * 1400.0
                        pcm[i] = wave.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                    }
                    sampleIndex += bufferSamples
                    track.write(pcm, 0, pcm.size)
                }
            } catch (_: Exception) {
            }
        }
    }

    private fun stopTanpuraDrone() {
        droneJob?.cancel()
        droneJob = null
        try {
            audioTrack?.stop()
            audioTrack?.release()
        } catch (_: Exception) {
        }
        audioTrack = null
    }

    private fun requestAudioFocus() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                .setOnAudioFocusChangeListener { change ->
                    if (change == AudioManager.AUDIOFOCUS_LOSS || change == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT) {
                        scope.launch { pause() }
                    }
                }
                .build()
            focusRequest = req
            audioManager.requestAudioFocus(req)
        }
    }

    private fun abandonAudioFocus() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            focusRequest?.let { audioManager.abandonAudioFocusRequest(it) }
        }
    }

    private fun registerNoisyReceiver() {
        if (noisyReceiverRegistered) return
        try {
            val filter = IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.applicationContext.registerReceiver(becomingNoisyReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
            } else {
                context.applicationContext.registerReceiver(becomingNoisyReceiver, filter)
            }
            noisyReceiverRegistered = true
        } catch (_: Exception) {
        }
    }

    private fun unregisterNoisyReceiver() {
        if (!noisyReceiverRegistered) return
        try {
            context.applicationContext.unregisterReceiver(becomingNoisyReceiver)
        } catch (_: Exception) {
        }
        noisyReceiverRegistered = false
    }

    fun release() {
        stop()
        tts?.shutdown()
        tts = null
    }
}
