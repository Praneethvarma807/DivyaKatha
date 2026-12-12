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
import com.example.data.SongLibrary
import com.example.model.AppLanguage
import com.example.model.AudioPlaybackTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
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

enum class StoryPlaybackStatus {
    IDLE,
    LOADING,
    PLAYING,
    PAUSED,
    COMPLETED,
    ERROR
}

data class StoryNarrationState(
    val isEngineReady: Boolean = false,
    val audioMode: StoryAudioMode = StoryAudioMode.NONE,
    val playbackStatus: StoryPlaybackStatus = StoryPlaybackStatus.IDLE,
    val playbackSessionId: Long = 0L,
    val activeLanguage: AppLanguage = AppLanguage.TELUGU,
    val isLanguageVoiceAvailable: Boolean = true,
    val voiceStatusMessage: String = "",
    val errorMessage: String? = null,
    val availableVoicesForLanguage: List<String> = emptyList(),
    val selectedVoiceGender: String = "default",
    val currentTrack: AudioPlaybackTrack? = null,
    val currentStoryId: String? = null,
    val currentEpisodeId: String? = null,
    val currentAudioUrl: String? = null,
    val currentSentenceIndex: Int = 0,
    val currentPositionMs: Long = 0L,
    val durationMs: Long = 0L,
    val isLoading: Boolean = false,
    val isBuffering: Boolean = false,
    val isPlaying: Boolean = false,
    val isPaused: Boolean = false,
    val playbackSpeed: Float = 1.0f,
    val volume: Float = 1.0f,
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
 * Centralized Story Audio Manager / Narration Engine (strictly separate from MusicPlaybackService).
 *
 * Enforces deterministic single-session playback switching:
 * 1. Increments [activeSessionId] BEFORE stopping/cancelling prior audio so late TTS/MediaPlayer callbacks
 *    from a superseded episode can NEVER corrupt or stop the newly selected episode.
 * 2. Cancels pending sentence-advance coroutines and pending cold-start TTS requests.
 * 3. Clears all listeners on the prior MediaPlayer before stop/reset/release.
 * 4. Stops Android TextToSpeech via tts.stop() and stops any ambient tanpura AudioTrack.
 * 5. Validates recorded audio URLs (http/https/content/file) or language-matched TTS availability.
 * 6. Guards every MediaPlayer and UtteranceProgressListener callback with `sessionId == activeSessionId`.
 * 7. Never fabricates audio URLs, fake progress, or fake duration, and never pretends TTS is recorded audio.
 */
class StoryNarrationService(
    private val context: Context,
    private val onWillStartPlayback: () -> Unit = {},
    private val onProgressPersist: (AudioPlaybackTrack, Int, Long, Long, Float) -> Unit = { _, _, _, _, _ -> },
    private val onTrackCompletedAutoNext: (AudioPlaybackTrack) -> Unit = {}
) : TextToSpeech.OnInitListener {

    companion object {
        private const val TAG = "StoryNarrationService"
        private val ALLOWED_AUDIO_SCHEMES = setOf("http", "https", "content", "file", "android.resource")
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private var focusRequest: AudioFocusRequest? = null

    private var tts: TextToSpeech? = null
    private var recordedPlayer: MediaPlayer? = null
    private var progressJob: Job? = null
    private var sentenceAdvanceJob: Job? = null
    private var sleepTimerJob: Job? = null
    private var droneJob: Job? = null
    private var audioTrack: AudioTrack? = null
    private var activeLanguageVoices: List<Voice> = emptyList()

    @Volatile
    private var activeSessionId: Long = 0L

    private data class PendingTtsRequest(
        val track: AudioPlaybackTrack,
        val startSentenceIndex: Int,
        val sessionId: Long
    )

    private var pendingTrackRequest: PendingTtsRequest? = null
    private var noisyReceiverRegistered = false
    private var ttsSentenceDurationsMs: List<Long> = emptyList()
    private var ttsSentenceStartMs: Long = 0L

    /** Optional synchronized callbacks used by VisualStoryEngine */
    var onSentenceChangedListener: ((trackId: String, sentenceIndex: Int) -> Unit)? = null
    var onTrackFinishedListener: ((trackId: String) -> Unit)? = null

    private val _state = MutableStateFlow(StoryNarrationState())
    val state: StateFlow<StoryNarrationState> = _state.asStateFlow()

    private val becomingNoisyReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            if (intent?.action == AudioManager.ACTION_AUDIO_BECOMING_NOISY) {
                Log.i(TAG, "Audio output becoming noisy; pausing story narration.")
                pauseStory()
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
                    playbackStatus = StoryPlaybackStatus.ERROR,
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
                    playbackStatus = StoryPlaybackStatus.ERROR,
                    errorMessage = "వాయిస్ ఇంజిన్ ప్రారంభించడంలో లోపం జరిగింది. దయచేసి TTS సెట్టింగ్స్ తనిఖీ చేసి మళ్ళీ ప్రయత్నించండి.",
                    voiceStatusMessage = "వాయిస్ ఇంజిన్ ప్రారంభించడంలో లోపం (status=$status)."
                )
            }
            return
        }

        val engine = tts ?: return
        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                val parsed = parseUtteranceId(utteranceId) ?: return
                scope.launch {
                    if (parsed.first != activeSessionId) {
                        Log.d(TAG, "Ignoring stale TTS onStart for session=${parsed.first}, active=$activeSessionId")
                        return@launch
                    }
                    _state.update {
                        it.copy(
                            isLoading = false,
                            isBuffering = false,
                            isPlaying = true,
                            isPaused = false,
                            playbackStatus = StoryPlaybackStatus.PLAYING,
                            errorMessage = null
                        )
                    }
                }
            }

            override fun onDone(utteranceId: String?) {
                val parsed = parseUtteranceId(utteranceId) ?: return
                scope.launch {
                    if (parsed.first != activeSessionId) {
                        Log.d(TAG, "Ignoring stale TTS onDone for session=${parsed.first}, active=$activeSessionId")
                        return@launch
                    }
                    val cur = _state.value
                    val track = cur.currentTrack ?: return@launch
                    if (!cur.isPlaying || cur.audioMode != StoryAudioMode.LANGUAGE_TTS) return@launch

                    val nextIndex = parsed.second + 1
                    if (nextIndex < track.sentences.size) {
                        val nextOffsetMs = sentenceStartOffsetMs(nextIndex)
                        ttsSentenceStartMs = System.currentTimeMillis()
                        _state.update {
                            it.copy(
                                currentSentenceIndex = nextIndex,
                                currentPositionMs = nextOffsetMs
                            )
                        }
                        onSentenceChangedListener?.invoke(track.id, nextIndex)
                        onProgressPersist(track, nextIndex, nextOffsetMs, cur.durationMs, cur.playbackSpeed)
                        scheduleNextSentence(parsed.first, delayMs = 240L)
                    } else if (cur.repeatEnabled) {
                        ttsSentenceStartMs = System.currentTimeMillis()
                        _state.update { it.copy(currentSentenceIndex = 0, currentPositionMs = 0L) }
                        onSentenceChangedListener?.invoke(track.id, 0)
                        scheduleNextSentence(parsed.first, delayMs = 360L)
                    } else {
                        stopRecordedProgressTicker()
                        stopTanpuraDrone()
                        _state.update {
                            it.copy(
                                isPlaying = false,
                                isPaused = false,
                                playbackStatus = StoryPlaybackStatus.COMPLETED,
                                currentSentenceIndex = 0,
                                currentPositionMs = cur.durationMs
                            )
                        }
                        onProgressPersist(track, track.sentences.size, cur.durationMs, cur.durationMs, cur.playbackSpeed)
                        onTrackFinishedListener?.invoke(track.id)
                        if (cur.autoNextEnabled && track.itemType != "drushya_katha") {
                            onTrackCompletedAutoNext(track)
                        }
                    }
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                val parsed = parseUtteranceId(utteranceId)
                if (parsed == null || parsed.first != activeSessionId) {
                    Log.d(TAG, "Ignoring stale/non-story TTS onError for utteranceId=$utteranceId (active=$activeSessionId)")
                    return
                }
                handleTtsPlaybackError(parsed.first, "TTS utterance failed for id=$utteranceId")
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                val parsed = parseUtteranceId(utteranceId)
                if (parsed == null || parsed.first != activeSessionId) {
                    Log.d(TAG, "Ignoring stale/non-story TTS onError(code=$errorCode) for utteranceId=$utteranceId (active=$activeSessionId)")
                    return
                }
                handleTtsPlaybackError(parsed.first, "TTS utterance error code=$errorCode")
            }
        })

        val initialLang = _state.value.activeLanguage
        configureTtsForLanguage(initialLang)

        val pending = pendingTrackRequest
        pendingTrackRequest = null
        if (pending != null && pending.sessionId == activeSessionId) {
            startLanguageTtsForSession(pending.track, pending.startSentenceIndex, pending.sessionId)
        }
    }

    private fun scheduleNextSentence(sessionId: Long, delayMs: Long) {
        sentenceAdvanceJob?.cancel()
        sentenceAdvanceJob = scope.launch {
            delay(delayMs)
            if (sessionId == activeSessionId && _state.value.isPlaying && _state.value.audioMode == StoryAudioMode.LANGUAGE_TTS) {
                speakCurrentSentence(sessionId)
            }
        }
    }

    private fun handleTtsPlaybackError(sessionId: Long, reason: String) {
        Log.e(TAG, "session=$sessionId: $reason")
        scope.launch {
            if (sessionId != activeSessionId) return@launch
            stopTanpuraDrone()
            _state.update {
                it.copy(
                    isPlaying = false,
                    isPaused = false,
                    isLoading = false,
                    isBuffering = false,
                    playbackStatus = StoryPlaybackStatus.ERROR,
                    errorMessage = "కథ ఆడియో ప్లే చేయడంలో లోపం జరిగింది ($reason). దయచేసి వాయిస్ డేటా తనిఖీ చేసి మళ్ళీ ప్రయత్నించండి."
                )
            }
        }
    }

    fun canNarrate(language: AppLanguage): Boolean {
        if (!_state.value.isEngineReady) return false
        val engine = tts ?: return false
        return runCatching {
            engine.isLanguageAvailable(Locale.forLanguageTag(language.localeTag)) >= TextToSpeech.LANG_AVAILABLE
        }.getOrDefault(false)
    }

    private fun configureTtsForLanguage(language: AppLanguage): Boolean {
        val engine = tts ?: return false
        val primaryLocale = Locale.forLanguageTag(language.localeTag)
        val fallbackLocale = Locale.forLanguageTag(language.code)
        val primaryAvail = try {
            engine.isLanguageAvailable(primaryLocale)
        } catch (e: Exception) {
            Log.e(TAG, "isLanguageAvailable failed for ${language.localeTag}: ${e.message}")
            TextToSpeech.LANG_NOT_SUPPORTED
        }
        val fallbackAvail = if (primaryAvail >= TextToSpeech.LANG_AVAILABLE) {
            primaryAvail
        } else {
            try {
                engine.isLanguageAvailable(fallbackLocale)
            } catch (_: Exception) {
                TextToSpeech.LANG_NOT_SUPPORTED
            }
        }
        val available = primaryAvail >= TextToSpeech.LANG_AVAILABLE || fallbackAvail >= TextToSpeech.LANG_AVAILABLE
        val resolvedLocale = when {
            primaryAvail >= TextToSpeech.LANG_AVAILABLE -> primaryLocale
            fallbackAvail >= TextToSpeech.LANG_AVAILABLE -> fallbackLocale
            else -> Locale.getDefault()
        }

        val voices = try {
            engine.voices?.filter { v ->
                v.locale?.language?.equals(language.code, ignoreCase = true) == true
            }?.sortedBy { it.name }.orEmpty()
        } catch (_: Exception) {
            emptyList()
        }
        activeLanguageVoices = voices

        try {
            engine.language = resolvedLocale
            engine.setSpeechRate(_state.value.playbackSpeed)
            engine.setPitch(1.0f)
            if (available) {
                applyVoiceGender(_state.value.selectedVoiceGender, resolvedLocale)
            }
        } catch (e: Exception) {
            Log.w(TAG, "Unable to set TTS locale $resolvedLocale: ${e.message}")
        }

        val statusMsg = if (available) {
            ""
        } else {
            "${language.nativeName} (${language.localeTag}) voice pack is not installed; using device narration voice. Tap Install Voice for natural Telugu."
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

    // Centralized StoryAudioManager API aliases
    fun playStory(
        track: AudioPlaybackTrack,
        startSentenceIndex: Int = 0,
        startPositionMs: Long = 0L
    ) = playTrack(track, startSentenceIndex, startPositionMs)

    fun switchStory(
        track: AudioPlaybackTrack,
        startSentenceIndex: Int = 0,
        startPositionMs: Long = 0L
    ) = playTrack(track, startSentenceIndex, startPositionMs)

    fun pauseStory() = pause()
    fun resumeStory() = resume()
    fun stopStory() = stop()
    fun restartStory() = restart()
    fun seekTo(positionMs: Long) = seekToPositionMs(positionMs)
    fun dispose() = release()

    /**
     * Mandatory 14-step playback switching sequence:
     * invalidates prior session callbacks first, stops/releases all prior sources, clears stale state,
     * validates the new source, and starts playback exclusively for the new session.
     */
    fun playTrack(
        track: AudioPlaybackTrack,
        startSentenceIndex: Int = 0,
        startPositionMs: Long = 0L
    ) {
        // 1-2. Increment session ID FIRST & invalidate all prior callbacks/pending timers
        val sessionId = ++activeSessionId
        sentenceAdvanceJob?.cancel()
        sentenceAdvanceJob = null
        pendingTrackRequest = null

        // 3-6. Notify coordinator (pauses MusicPlaybackService), stop & release prior audio/TTS/tanpura
        onWillStartPlayback()
        releaseRecordedPlayerOnly()
        try {
            tts?.stop()
        } catch (_: Exception) {
        }
        stopTanpuraDrone()

        // 7-8. Validate new track content
        val recordedUrl = track.recordedAudioUrl?.trim()?.takeIf { it.isNotEmpty() }
        if (track.sentences.isEmpty() && recordedUrl == null) {
            Log.w(TAG, "session=$sessionId: Episode ${track.episodeId} has neither recorded audio nor narration text.")
            _state.update {
                it.copy(
                    currentTrack = track,
                    currentStoryId = track.storyId,
                    currentEpisodeId = track.episodeId,
                    currentAudioUrl = null,
                    playbackSessionId = sessionId,
                    audioMode = StoryAudioMode.NONE,
                    playbackStatus = StoryPlaybackStatus.ERROR,
                    currentSentenceIndex = 0,
                    currentPositionMs = 0L,
                    durationMs = 0L,
                    isPlaying = false,
                    isPaused = false,
                    isLoading = false,
                    isBuffering = false,
                    errorMessage = "Story audio and narration text are both unavailable for this episode."
                )
            }
            return
        }

        // 9-10. Prefer recorded narration audio when a valid URL is configured
        if (recordedUrl != null) {
            if (!isValidAudioUrl(recordedUrl)) {
                Log.e(TAG, "session=$sessionId: Invalid recorded audio URL '$recordedUrl' for track=${track.id}")
                _state.update {
                    it.copy(
                        currentTrack = track,
                        currentStoryId = track.storyId,
                        currentEpisodeId = track.episodeId,
                        currentAudioUrl = recordedUrl,
                        playbackSessionId = sessionId,
                        audioMode = StoryAudioMode.RECORDED_AUDIO,
                        playbackStatus = StoryPlaybackStatus.ERROR,
                        currentPositionMs = 0L,
                        durationMs = 0L,
                        isPlaying = false,
                        isPaused = false,
                        isLoading = false,
                        isBuffering = false,
                        errorMessage = "Invalid audio URL for this story episode. Please verify the audio source."
                    )
                }
                return
            }
            playRecordedNarration(track, recordedUrl, startPositionMs, sessionId)
            return
        }

        // Otherwise use language-matched TTS (with graceful device-locale fallback when te-IN pack is absent)
        val safeIdx = startSentenceIndex.coerceIn(0, track.sentences.lastIndex)
        val speed = _state.value.playbackSpeed
        ttsSentenceDurationsMs = computeSentenceDurationsMs(track.sentences, speed)
        val estTotalMs = ttsSentenceDurationsMs.sum().coerceAtLeast(1_000L)
        val initialPosMs = if (startPositionMs > 0L) startPositionMs.coerceIn(0L, estTotalMs) else sentenceStartOffsetMs(safeIdx)

        if (!_state.value.isEngineReady) {
            pendingTrackRequest = PendingTtsRequest(track, safeIdx, sessionId)
            _state.update {
                it.copy(
                    currentTrack = track,
                    currentStoryId = track.storyId,
                    currentEpisodeId = track.episodeId,
                    currentAudioUrl = null,
                    playbackSessionId = sessionId,
                    audioMode = StoryAudioMode.LANGUAGE_TTS,
                    playbackStatus = StoryPlaybackStatus.LOADING,
                    activeLanguage = track.language,
                    currentSentenceIndex = safeIdx,
                    currentPositionMs = initialPosMs,
                    durationMs = estTotalMs,
                    isLoading = true,
                    isBuffering = false,
                    isPlaying = false,
                    isPaused = false,
                    errorMessage = null
                )
            }
            return
        }

        startLanguageTtsForSession(track, safeIdx, sessionId)
    }

    private fun computeSentenceDurationsMs(sentences: List<String>, speed: Float): List<Long> {
        val rate = speed.coerceIn(0.75f, 2.0f)
        return sentences.map { text ->
            val chars = text.trim().length.coerceAtLeast(12)
            // ~12.5 Telugu/English characters per second at 1.0x narration pace
            val rawMs = ((chars / 12.5f) * 1000f / rate).toLong()
            rawMs.coerceIn(2_400L, 45_000L)
        }
    }

    private fun sentenceStartOffsetMs(sentenceIndex: Int): Long {
        if (ttsSentenceDurationsMs.isEmpty() || sentenceIndex <= 0) return 0L
        val end = sentenceIndex.coerceAtMost(ttsSentenceDurationsMs.size)
        var sum = 0L
        for (i in 0 until end) {
            sum += ttsSentenceDurationsMs[i]
        }
        return sum
    }

    private fun sentenceIndexForPositionMs(positionMs: Long): Int {
        if (ttsSentenceDurationsMs.isEmpty()) return 0
        var acc = 0L
        for (i in ttsSentenceDurationsMs.indices) {
            acc += ttsSentenceDurationsMs[i]
            if (positionMs < acc) return i
        }
        return ttsSentenceDurationsMs.lastIndex
    }

    private fun startLanguageTtsForSession(
        track: AudioPlaybackTrack,
        startSentenceIndex: Int,
        sessionId: Long
    ) {
        if (sessionId != activeSessionId) return
        configureTtsForLanguage(track.language)

        requestAudioFocus()
        registerNoisyReceiver()
        val safeIdx = startSentenceIndex.coerceIn(0, track.sentences.lastIndex)
        val speed = _state.value.playbackSpeed
        ttsSentenceDurationsMs = computeSentenceDurationsMs(track.sentences, speed)
        val totalMs = ttsSentenceDurationsMs.sum().coerceAtLeast(1_000L)
        val startOffsetMs = sentenceStartOffsetMs(safeIdx)
        ttsSentenceStartMs = System.currentTimeMillis()

        _state.update {
            it.copy(
                currentTrack = track,
                currentStoryId = track.storyId,
                currentEpisodeId = track.episodeId,
                currentAudioUrl = null,
                playbackSessionId = sessionId,
                audioMode = StoryAudioMode.LANGUAGE_TTS,
                playbackStatus = StoryPlaybackStatus.PLAYING,
                activeLanguage = track.language,
                currentSentenceIndex = safeIdx,
                currentPositionMs = startOffsetMs,
                durationMs = totalMs,
                isLoading = false,
                isBuffering = false,
                isPlaying = true,
                isPaused = false,
                errorMessage = null,
                tanpuraEnabled = track.playTanpuraDrone || it.tanpuraEnabled
            )
        }
        onSentenceChangedListener?.invoke(track.id, safeIdx)
        onProgressPersist(track, safeIdx, startOffsetMs, totalMs, speed)
        if (_state.value.tanpuraEnabled) {
            startTanpuraDrone(track.droneFreqHz)
        }
        startTtsProgressTicker(sessionId)
        speakCurrentSentence(sessionId)
    }

    private fun playRecordedNarration(
        track: AudioPlaybackTrack,
        url: String,
        startPositionMs: Long,
        sessionId: Long
    ) {
        requestAudioFocus()
        registerNoisyReceiver()

        _state.update {
            it.copy(
                currentTrack = track,
                currentStoryId = track.storyId,
                currentEpisodeId = track.episodeId,
                currentAudioUrl = url,
                playbackSessionId = sessionId,
                audioMode = StoryAudioMode.RECORDED_AUDIO,
                playbackStatus = StoryPlaybackStatus.LOADING,
                activeLanguage = track.language,
                currentSentenceIndex = 0,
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
                val vol = _state.value.volume
                setVolume(vol, vol)

                val bundledRawResId = SongLibrary.resolveRawResIdFromUri(url)
                if (bundledRawResId != null) {
                    val afd = context.resources.openRawResourceFd(bundledRawResId)
                        ?: throw IllegalStateException("Bundled story audio resource not found.")
                    try {
                        setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                    } finally {
                        try {
                            afd.close()
                        } catch (_: Exception) {
                        }
                    }
                } else if (url.startsWith("http://", ignoreCase = true) || url.startsWith("https://", ignoreCase = true)) {
                    setDataSource(url)
                } else {
                    setDataSource(context.applicationContext, Uri.parse(url))
                }
                setOnPreparedListener { player ->
                    if (sessionId != activeSessionId) {
                        Log.d(TAG, "Releasing stale MediaPlayer prepared for superseded session=$sessionId")
                        safelyDisposePlayer(player)
                        return@setOnPreparedListener
                    }
                    val dur = player.duration.toLong().coerceAtLeast(0L)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        try {
                            player.playbackParams = PlaybackParams().setSpeed(_state.value.playbackSpeed)
                        } catch (_: Exception) {
                        }
                    }
                    val currentVol = _state.value.volume
                    player.setVolume(currentVol, currentVol)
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
                            playbackStatus = StoryPlaybackStatus.PLAYING,
                            durationMs = dur,
                            currentPositionMs = player.currentPosition.toLong().coerceAtLeast(0L),
                            errorMessage = null
                        )
                    }
                    startRecordedProgressTicker(sessionId)
                }
                setOnInfoListener { _, what, _ ->
                    if (sessionId != activeSessionId) return@setOnInfoListener true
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
                    if (sessionId != activeSessionId) return@setOnCompletionListener
                    stopRecordedProgressTicker()
                    val cur = _state.value
                    onProgressPersist(track, track.sentences.size, cur.durationMs, cur.durationMs, cur.playbackSpeed)
                    if (cur.repeatEnabled) {
                        val nextSession = ++activeSessionId
                        releaseRecordedPlayerOnly()
                        playRecordedNarration(track, url, 0L, nextSession)
                    } else {
                        _state.update {
                            it.copy(
                                isPlaying = false,
                                isPaused = false,
                                playbackStatus = StoryPlaybackStatus.COMPLETED,
                                currentPositionMs = 0L
                            )
                        }
                        if (cur.autoNextEnabled) {
                            onTrackCompletedAutoNext(track)
                        }
                    }
                }
                setOnErrorListener { player, what, extra ->
                    if (sessionId != activeSessionId) {
                        safelyDisposePlayer(player)
                        return@setOnErrorListener true
                    }
                    Log.e(TAG, "session=$sessionId: Recorded story audio failed for track=${track.id}: what=$what extra=$extra")
                    stopRecordedProgressTicker()
                    releaseRecordedPlayerOnly()
                    _state.update {
                        it.copy(
                            isLoading = false,
                            isBuffering = false,
                            isPlaying = false,
                            isPaused = false,
                            playbackStatus = StoryPlaybackStatus.ERROR,
                            errorMessage = "Recorded story audio failed (code $what/$extra). Check network connection or retry."
                        )
                    }
                    true
                }
                prepareAsync()
            }
            recordedPlayer = mp
        } catch (e: Exception) {
            Log.e(TAG, "session=$sessionId: Failed to open recorded narration URL for track=${track.id}: ${e.message}", e)
            releaseRecordedPlayerOnly()
            _state.update {
                it.copy(
                    isLoading = false,
                    isBuffering = false,
                    isPlaying = false,
                    isPaused = false,
                    playbackStatus = StoryPlaybackStatus.ERROR,
                    errorMessage = e.localizedMessage ?: "Unable to load recorded story audio."
                )
            }
        }
    }

    fun isValidAudioUrl(url: String): Boolean {
        return try {
            val trimmed = url.trim()
            if (trimmed.isEmpty() || trimmed.contains(" ")) return false
            val uri = Uri.parse(trimmed)
            val scheme = uri.scheme?.lowercase(Locale.ROOT) ?: return false
            if (scheme !in ALLOWED_AUDIO_SCHEMES) return false
            if (scheme == "http" || scheme == "https") {
                !uri.host.isNullOrBlank()
            } else {
                !uri.path.isNullOrBlank() || !uri.schemeSpecificPart.isNullOrBlank()
            }
        } catch (_: Exception) {
            false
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
        if (mantraText.isBlank()) return
        if (!_state.value.isEngineReady) return
        // Cleanly invalidate/pause any active story narration session before flushing TTS
        if (_state.value.isPlaying || _state.value.isLoading) {
            pause()
        } else {
            activeSessionId++
            sentenceAdvanceJob?.cancel()
        }
        configureTtsForLanguage(language)
        onWillStartPlayback()
        requestAudioFocus()
        val engine = tts ?: return
        engine.setSpeechRate(_state.value.playbackSpeed)
        val params = Bundle().apply {
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, _state.value.volume)
        }
        val result = engine.speak(mantraText, TextToSpeech.QUEUE_FLUSH, params, "mantra_${System.currentTimeMillis()}")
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
        sentenceAdvanceJob?.cancel()
        sentenceAdvanceJob = null
        val cur = _state.value
        if (cur.audioMode == StoryAudioMode.RECORDED_AUDIO) {
            try {
                recordedPlayer?.let { mp ->
                    if (mp.isPlaying) mp.pause()
                    val pos = mp.currentPosition.toLong().coerceAtLeast(0L)
                    cur.currentTrack?.let { onProgressPersist(it, cur.currentSentenceIndex, pos, cur.durationMs, cur.playbackSpeed) }
                    _state.update {
                        it.copy(
                            isPlaying = false,
                            isPaused = true,
                            isLoading = false,
                            isBuffering = false,
                            playbackStatus = StoryPlaybackStatus.PAUSED,
                            currentPositionMs = pos
                        )
                    }
                }
            } catch (_: Exception) {
                _state.update { it.copy(isPlaying = false, isPaused = true, playbackStatus = StoryPlaybackStatus.PAUSED) }
            }
            stopRecordedProgressTicker()
        } else {
            stopRecordedProgressTicker()
            try {
                tts?.stop()
            } catch (_: Exception) {
            }
            stopTanpuraDrone()
            cur.currentTrack?.let {
                onProgressPersist(it, cur.currentSentenceIndex, cur.currentPositionMs, cur.durationMs, cur.playbackSpeed)
            }
            _state.update {
                it.copy(
                    isPlaying = false,
                    isPaused = cur.currentTrack != null,
                    isLoading = false,
                    isBuffering = false,
                    playbackStatus = if (cur.currentTrack != null) StoryPlaybackStatus.PAUSED else StoryPlaybackStatus.IDLE
                )
            }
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
            val sessionId = ++activeSessionId
            try {
                mp.setVolume(cur.volume, cur.volume)
                mp.start()
                _state.update {
                    it.copy(
                        isPlaying = true,
                        isPaused = false,
                        playbackSessionId = sessionId,
                        playbackStatus = StoryPlaybackStatus.PLAYING,
                        errorMessage = null
                    )
                }
                startRecordedProgressTicker(sessionId)
            } catch (e: Exception) {
                Log.e(TAG, "Resume recorded story failed: ${e.message}")
                _state.update {
                    it.copy(
                        isPlaying = false,
                        playbackStatus = StoryPlaybackStatus.ERROR,
                        errorMessage = "Unable to resume narration."
                    )
                }
            }
        } else {
            if (!cur.isEngineReady) {
                playTrack(track, cur.currentSentenceIndex, cur.currentPositionMs)
                return
            }
            val sessionId = ++activeSessionId
            sentenceAdvanceJob?.cancel()
            ttsSentenceStartMs = System.currentTimeMillis()
            _state.update {
                it.copy(
                    isPlaying = true,
                    isPaused = false,
                    playbackSessionId = sessionId,
                    playbackStatus = StoryPlaybackStatus.PLAYING,
                    errorMessage = null
                )
            }
            if (cur.tanpuraEnabled) {
                startTanpuraDrone(track.droneFreqHz)
            }
            startTtsProgressTicker(sessionId)
            speakCurrentSentence(sessionId)
        }
    }

    fun stop() {
        activeSessionId++
        sentenceAdvanceJob?.cancel()
        sentenceAdvanceJob = null
        pendingTrackRequest = null
        releaseRecordedPlayerOnly()
        try {
            tts?.stop()
        } catch (_: Exception) {
        }
        stopTanpuraDrone()
        abandonAudioFocus()
        unregisterNoisyReceiver()
        sleepTimerJob?.cancel()
        sleepTimerJob = null
        _state.update {
            it.copy(
                isPlaying = false,
                isPaused = false,
                isLoading = false,
                isBuffering = false,
                playbackStatus = StoryPlaybackStatus.IDLE,
                currentSentenceIndex = 0,
                currentPositionMs = 0L,
                sleepTimerRemainingSec = 0
            )
        }
    }

    fun dismissPlayer() {
        stop()
        _state.update {
            it.copy(
                currentTrack = null,
                currentStoryId = null,
                currentEpisodeId = null,
                currentAudioUrl = null,
                durationMs = 0L,
                errorMessage = null,
                audioMode = StoryAudioMode.NONE,
                playbackStatus = StoryPlaybackStatus.IDLE
            )
        }
    }

    fun seekToSentence(index: Int) {
        val cur = _state.value
        val track = cur.currentTrack ?: return
        if (track.sentences.isEmpty()) return
        val safeIdx = index.coerceIn(0, track.sentences.lastIndex)
        val sessionId = ++activeSessionId
        sentenceAdvanceJob?.cancel()
        try {
            tts?.stop()
        } catch (_: Exception) {
        }
        val offsetMs = sentenceStartOffsetMs(safeIdx)
        ttsSentenceStartMs = System.currentTimeMillis()
        _state.update {
            it.copy(
                currentSentenceIndex = safeIdx,
                currentPositionMs = offsetMs,
                playbackSessionId = sessionId
            )
        }
        onSentenceChangedListener?.invoke(track.id, safeIdx)
        onProgressPersist(track, safeIdx, offsetMs, cur.durationMs, cur.playbackSpeed)
        if (cur.isPlaying && cur.audioMode == StoryAudioMode.LANGUAGE_TTS) {
            startTtsProgressTicker(sessionId)
            speakCurrentSentence(sessionId)
        }
    }

    fun seekToPositionMs(positionMs: Long) {
        val cur = _state.value
        val clamped = if (cur.durationMs > 0L) positionMs.coerceIn(0L, cur.durationMs) else positionMs.coerceAtLeast(0L)
        if (cur.audioMode == StoryAudioMode.RECORDED_AUDIO) {
            val mp = recordedPlayer ?: return
            try {
                mp.seekTo(clamped.toInt())
                _state.update { it.copy(currentPositionMs = clamped) }
                cur.currentTrack?.let { onProgressPersist(it, cur.currentSentenceIndex, clamped, cur.durationMs, cur.playbackSpeed) }
            } catch (_: Exception) {
            }
        } else if (cur.audioMode == StoryAudioMode.LANGUAGE_TTS) {
            val targetIdx = sentenceIndexForPositionMs(clamped)
            seekToSentence(targetIdx)
        }
    }

    fun nextSentence() {
        val cur = _state.value
        val track = cur.currentTrack ?: return
        if (cur.audioMode == StoryAudioMode.RECORDED_AUDIO && cur.durationMs > 0L) {
            seekToPositionMs(cur.currentPositionMs + 15_000L)
        } else if (cur.currentSentenceIndex < track.sentences.lastIndex) {
            seekToSentence(cur.currentSentenceIndex + 1)
        }
    }

    fun previousSentence() {
        val cur = _state.value
        if (cur.audioMode == StoryAudioMode.RECORDED_AUDIO && cur.durationMs > 0L) {
            seekToPositionMs((cur.currentPositionMs - 15_000L).coerceAtLeast(0L))
        } else if (cur.currentSentenceIndex > 0) {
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
        val curTrack = _state.value.currentTrack
        val recalculatedDur = if (_state.value.audioMode == StoryAudioMode.LANGUAGE_TTS && curTrack != null) {
            ttsSentenceDurationsMs = computeSentenceDurationsMs(curTrack.sentences, clamped)
            ttsSentenceDurationsMs.sum().coerceAtLeast(1_000L)
        } else {
            _state.value.durationMs
        }
        val recalculatedPos = if (_state.value.audioMode == StoryAudioMode.LANGUAGE_TTS && curTrack != null) {
            sentenceStartOffsetMs(_state.value.currentSentenceIndex)
        } else {
            _state.value.currentPositionMs
        }
        _state.update {
            it.copy(
                playbackSpeed = clamped,
                durationMs = recalculatedDur,
                currentPositionMs = recalculatedPos
            )
        }
        if (_state.value.isPlaying && _state.value.audioMode == StoryAudioMode.LANGUAGE_TTS) {
            val sessionId = ++activeSessionId
            sentenceAdvanceJob?.cancel()
            tts?.stop()
            ttsSentenceStartMs = System.currentTimeMillis()
            startTtsProgressTicker(sessionId)
            speakCurrentSentence(sessionId)
        }
    }

    fun setVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        _state.update { it.copy(volume = clamped) }
        try {
            recordedPlayer?.setVolume(clamped, clamped)
        } catch (_: Exception) {
        }
        if (_state.value.isPlaying && _state.value.audioMode == StoryAudioMode.LANGUAGE_TTS) {
            val sessionId = ++activeSessionId
            sentenceAdvanceJob?.cancel()
            tts?.stop()
            speakCurrentSentence(sessionId)
        }
    }

    fun setVoiceGender(gender: String) {
        _state.update { it.copy(selectedVoiceGender = gender) }
        val locale = Locale.forLanguageTag(_state.value.activeLanguage.localeTag)
        applyVoiceGender(gender, locale)
        if (_state.value.isPlaying && _state.value.audioMode == StoryAudioMode.LANGUAGE_TTS) {
            val sessionId = ++activeSessionId
            sentenceAdvanceJob?.cancel()
            tts?.stop()
            speakCurrentSentence(sessionId)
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

    private fun speakCurrentSentence(sessionId: Long) {
        if (sessionId != activeSessionId) return
        val engine = tts
        val cur = _state.value
        val track = cur.currentTrack ?: return
        if (engine == null || !cur.isEngineReady) {
            handleTtsPlaybackError(sessionId, "TTS engine unavailable")
            return
        }
        val sentence = track.sentences.getOrNull(cur.currentSentenceIndex) ?: return

        if (cur.isLanguageVoiceAvailable) {
            try {
                engine.language = Locale.forLanguageTag(track.language.localeTag)
            } catch (_: Exception) {
            }
        }
        engine.setSpeechRate(cur.playbackSpeed)
        val params = Bundle().apply {
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, cur.volume)
        }
        val utteranceId = "${sessionId}:${cur.currentSentenceIndex}"
        val status = engine.speak(sentence, TextToSpeech.QUEUE_FLUSH, params, utteranceId)
        if (status != TextToSpeech.SUCCESS) {
            handleTtsPlaybackError(sessionId, "engine.speak returned status=$status")
        }
    }

    private fun startTtsProgressTicker(sessionId: Long) {
        stopRecordedProgressTicker()
        progressJob = scope.launch {
            while (isActive && sessionId == activeSessionId) {
                val cur = _state.value
                if (cur.isPlaying && cur.audioMode == StoryAudioMode.LANGUAGE_TTS && cur.durationMs > 0L) {
                    val baseMs = sentenceStartOffsetMs(cur.currentSentenceIndex)
                    val sentenceEst = ttsSentenceDurationsMs.getOrNull(cur.currentSentenceIndex) ?: 3_000L
                    val elapsedInSentence = (System.currentTimeMillis() - ttsSentenceStartMs).coerceIn(0L, (sentenceEst - 200L).coerceAtLeast(0L))
                    val estimatedPos = (baseMs + elapsedInSentence).coerceAtMost(cur.durationMs)
                    if (estimatedPos != cur.currentPositionMs) {
                        _state.update { it.copy(currentPositionMs = estimatedPos) }
                    }
                }
                delay(350L)
            }
        }
    }

    private fun startRecordedProgressTicker(sessionId: Long) {
        stopRecordedProgressTicker()
        progressJob = scope.launch {
            var tick = 0
            while (isActive && sessionId == activeSessionId) {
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

    private fun safelyDisposePlayer(player: MediaPlayer) {
        try {
            player.setOnPreparedListener(null)
            player.setOnInfoListener(null)
            player.setOnCompletionListener(null)
            player.setOnErrorListener(null)
        } catch (_: Exception) {
        }
        try {
            if (player.isPlaying) player.stop()
        } catch (_: Exception) {
        }
        try {
            player.reset()
            player.release()
        } catch (_: Exception) {
        }
    }

    private fun releaseRecordedPlayerOnly() {
        stopRecordedProgressTicker()
        val old = recordedPlayer
        recordedPlayer = null
        if (old != null) {
            safelyDisposePlayer(old)
        }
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
                    val volGain = _state.value.volume.toDouble() * 1400.0
                    for (i in pcm.indices) {
                        val t = (sampleIndex + i).toDouble() / sampleRate
                        val env = 0.65 + 0.35 * sin(2.0 * PI * 0.22 * t)
                        val wave = (
                            0.50 * sin(2.0 * PI * sa * t) +
                                0.28 * sin(2.0 * PI * pa * t) +
                                0.22 * sin(2.0 * PI * highSa * t)
                            ) * env * volGain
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
        try {
            tts?.setOnUtteranceProgressListener(null)
            tts?.shutdown()
        } catch (_: Exception) {
        }
        tts = null
        scope.cancel()
    }
}
