package com.example.service

import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Build
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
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

data class TtsPlayerState(
    val isEngineReady: Boolean = false,
    val isTeluguVoiceAvailable: Boolean = true,
    val voiceStatusMessageTelugu: String = "",
    val availableTeluguVoices: List<String> = emptyList(),
    val selectedVoiceGender: String = "default",
    val currentTrack: AudioPlaybackTrack? = null,
    val currentSentenceIndex: Int = 0,
    val isPlaying: Boolean = false,
    val isPaused: Boolean = false,
    val playbackSpeed: Float = 1.0f,
    val repeatEnabled: Boolean = false,
    val autoNextEnabled: Boolean = true,
    val tanpuraEnabled: Boolean = false,
    val sleepTimerRemainingSec: Int = 0
)

/**
 * Dedicated Telugu (te-IN) Text-to-Speech & Devotional Audio Narration Engine.
 * - Verifies te-IN voice support explicitly; never silently falls back to English.
 * - Supports paragraph/sentence synchronization, speed (0.75x..2.0x), male/female Telugu voice selection,
 *   repeat, auto-next, sleep timer, AudioFocus, and optional synthesized harmonic Tanpura drone.
 */
class TeluguTtsEngine(
    private val context: Context,
    private val onProgressPersist: (AudioPlaybackTrack, Int) -> Unit = { _, _ -> },
    private val onTrackCompletedAutoNext: (AudioPlaybackTrack) -> Unit = {}
) : TextToSpeech.OnInitListener {

    private val teluguLocale = Locale.Builder().setLanguage("te").setRegion("IN").build()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private var focusRequest: AudioFocusRequest? = null

    private var tts: TextToSpeech? = null
    private var sleepTimerJob: Job? = null
    private var droneJob: Job? = null
    private var audioTrack: AudioTrack? = null
    private var teluguVoices: List<Voice> = emptyList()
    private var activeSessionId: Long = 0L

    private val _state = MutableStateFlow(TtsPlayerState())
    val state: StateFlow<TtsPlayerState> = _state.asStateFlow()

    init {
        tts = TextToSpeech(context.applicationContext, this)
    }

    override fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS) {
            _state.update {
                it.copy(
                    isEngineReady = false,
                    isTeluguVoiceAvailable = false,
                    voiceStatusMessageTelugu = "తెలుగు వాయిస్ ఇంజిన్ ప్రారంభించడంలో లోపం జరిగింది. దయచేసి Google Speech Services సెట్టింగ్స్ తనిఖీ చేయండి."
                )
            }
            return
        }

        val engine = tts ?: return
        val availability = engine.isLanguageAvailable(teluguLocale)
        val hasTelugu = availability >= TextToSpeech.LANG_AVAILABLE

        val voices = try {
            engine.voices?.filter { v ->
                v.locale?.language?.equals("te", ignoreCase = true) == true
            }?.sortedBy { it.name }.orEmpty()
        } catch (_: Exception) {
            emptyList()
        }
        teluguVoices = voices

        if (hasTelugu) {
            engine.language = teluguLocale
            engine.setSpeechRate(_state.value.playbackSpeed)
            engine.setPitch(1.0f)
            applyVoiceGender(_state.value.selectedVoiceGender)
        }

        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) = Unit

            override fun onDone(utteranceId: String?) {
                val parsed = parseUtteranceId(utteranceId) ?: return
                scope.launch {
                    if (parsed.first != activeSessionId) return@launch
                    val cur = _state.value
                    val track = cur.currentTrack ?: return@launch
                    if (!cur.isPlaying) return@launch

                    val nextIndex = parsed.second + 1
                    if (nextIndex < track.sentences.size) {
                        _state.update { it.copy(currentSentenceIndex = nextIndex) }
                        onProgressPersist(track, nextIndex)
                        delay(280L) // Natural devotional sentence pause
                        if (_state.value.isPlaying && activeSessionId == parsed.first) {
                            speakCurrentSentence()
                        }
                    } else if (cur.repeatEnabled) {
                        _state.update { it.copy(currentSentenceIndex = 0) }
                        delay(450L)
                        if (_state.value.isPlaying && activeSessionId == parsed.first) {
                            speakCurrentSentence()
                        }
                    } else {
                        stopTanpuraDrone()
                        _state.update { it.copy(isPlaying = false, isPaused = false, currentSentenceIndex = 0) }
                        onProgressPersist(track, track.sentences.size)
                        if (cur.autoNextEnabled) {
                            onTrackCompletedAutoNext(track)
                        }
                    }
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                scope.launch {
                    stopTanpuraDrone()
                    _state.update {
                        it.copy(
                            isPlaying = false,
                            isPaused = false,
                            voiceStatusMessageTelugu = "తెలుగు పఠనంలో అంతరాయం కలిగింది. దయచేసి తెలుగు వాయిస్ డేటా ఇన్‌స్టాల్ అయిందో లేదో చూడండి."
                        )
                    }
                }
            }
        })

        _state.update {
            it.copy(
                isEngineReady = true,
                isTeluguVoiceAvailable = hasTelugu,
                availableTeluguVoices = voices.map { v -> v.name },
                voiceStatusMessageTelugu = if (hasTelugu) {
                    ""
                } else {
                    "మీ పరికరంలో తెలుగు (te-IN) వాయిస్ డేటా అందుబాటులో లేదు. ఆంగ్లంలోకి మారకుండా స్పష్టమైన తెలుగు పఠనం కోసం 'తెలుగు వాయిస్ ఇన్‌స్టాల్ చేయండి' బటన్ నొక్కండి."
                }
            )
        }
    }

    fun playTrack(track: AudioPlaybackTrack, startSentenceIndex: Int = 0) {
        if (track.sentences.isEmpty()) return
        val curState = _state.value
        if (curState.isEngineReady && !curState.isTeluguVoiceAvailable) {
            _state.update {
                it.copy(
                    currentTrack = track,
                    isPlaying = false,
                    isPaused = false,
                    voiceStatusMessageTelugu = "తెలుగు (te-IN) వాయిస్ డేటా అవసరం. దయచేసి క్రింది బటన్ ద్వారా తెలుగు వాయిస్ డేటాను ఇన్‌స్టాల్ చేయండి."
                )
            }
            return
        }

        requestAudioFocus()
        activeSessionId++
        val safeIdx = startSentenceIndex.coerceIn(0, track.sentences.lastIndex)
        _state.update {
            it.copy(
                currentTrack = track,
                currentSentenceIndex = safeIdx,
                isPlaying = true,
                isPaused = false,
                tanpuraEnabled = track.playTanpuraDrone || it.tanpuraEnabled
            )
        }
        onProgressPersist(track, safeIdx)
        if (_state.value.tanpuraEnabled) {
            startTanpuraDrone(track.droneFreqHz)
        }
        speakCurrentSentence()
    }

    fun speakSingleMantra(mantraText: String) {
        if (!_state.value.isEngineReady || !_state.value.isTeluguVoiceAvailable) return
        requestAudioFocus()
        val engine = tts ?: return
        engine.language = teluguLocale
        engine.setSpeechRate(_state.value.playbackSpeed)
        engine.speak(mantraText, TextToSpeech.QUEUE_FLUSH, null, "mantra_${System.currentTimeMillis()}")
    }

    fun togglePlayPause() {
        val cur = _state.value
        val track = cur.currentTrack ?: return
        if (cur.isPlaying) {
            pause()
        } else {
            resume()
        }
    }

    fun pause() {
        activeSessionId++
        tts?.stop()
        stopTanpuraDrone()
        val cur = _state.value
        cur.currentTrack?.let { onProgressPersist(it, cur.currentSentenceIndex) }
        _state.update { it.copy(isPlaying = false, isPaused = true) }
    }

    fun resume() {
        val cur = _state.value
        val track = cur.currentTrack ?: return
        if (cur.isEngineReady && !cur.isTeluguVoiceAvailable) return
        requestAudioFocus()
        activeSessionId++
        _state.update { it.copy(isPlaying = true, isPaused = false) }
        if (cur.tanpuraEnabled) {
            startTanpuraDrone(track.droneFreqHz)
        }
        speakCurrentSentence()
    }

    fun stop() {
        activeSessionId++
        tts?.stop()
        stopTanpuraDrone()
        abandonAudioFocus()
        sleepTimerJob?.cancel()
        _state.update {
            it.copy(
                isPlaying = false,
                isPaused = false,
                currentSentenceIndex = 0,
                sleepTimerRemainingSec = 0
            )
        }
    }

    fun dismissPlayer() {
        stop()
        _state.update { it.copy(currentTrack = null) }
    }

    fun seekToSentence(index: Int) {
        val cur = _state.value
        val track = cur.currentTrack ?: return
        val safeIdx = index.coerceIn(0, track.sentences.lastIndex)
        activeSessionId++
        tts?.stop()
        _state.update { it.copy(currentSentenceIndex = safeIdx) }
        onProgressPersist(track, safeIdx)
        if (cur.isPlaying) {
            speakCurrentSentence()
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
        _state.update { it.copy(playbackSpeed = clamped) }
        if (_state.value.isPlaying) {
            activeSessionId++
            tts?.stop()
            speakCurrentSentence()
        }
    }

    fun setVoiceGender(gender: String) {
        _state.update { it.copy(selectedVoiceGender = gender) }
        applyVoiceGender(gender)
        if (_state.value.isPlaying) {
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
        if (next && _state.value.isPlaying) {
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

    fun createInstallTeluguVoiceIntent(): Intent {
        return Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    private fun applyVoiceGender(gender: String) {
        val engine = tts ?: return
        if (teluguVoices.isEmpty()) {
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
            "male" -> teluguVoices.firstOrNull {
                it.name.contains("male", ignoreCase = true) ||
                    it.name.contains("teb", ignoreCase = true) ||
                    it.name.contains("ted", ignoreCase = true)
            }
            "female" -> teluguVoices.firstOrNull {
                it.name.contains("female", ignoreCase = true) ||
                    it.name.contains("tea", ignoreCase = true) ||
                    it.name.contains("tec", ignoreCase = true)
            }
            else -> teluguVoices.firstOrNull()
        }
        if (matched != null) {
            try {
                engine.voice = matched
                engine.setPitch(1.0f)
            } catch (_: Exception) {
                engine.language = teluguLocale
            }
        } else {
            engine.setPitch(if (gender == "male") 0.86f else if (gender == "female") 1.12f else 1.0f)
        }
    }

    private fun speakCurrentSentence() {
        val engine = tts ?: return
        val cur = _state.value
        val track = cur.currentTrack ?: return
        if (!cur.isTeluguVoiceAvailable) return
        val sentence = track.sentences.getOrNull(cur.currentSentenceIndex) ?: return

        engine.language = teluguLocale
        engine.setSpeechRate(cur.playbackSpeed)
        val params = Bundle().apply {
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
        }
        val utteranceId = "${activeSessionId}:${cur.currentSentenceIndex}"
        engine.speak(sentence, TextToSpeech.QUEUE_FLUSH, params, utteranceId)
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
                        ) * env * 1400.0 // Gentle background devotional hum
                        pcm[i] = wave.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                    }
                    sampleIndex += bufferSamples
                    track.write(pcm, 0, pcm.size)
                }
            } catch (_: Exception) {
                // Gracefully ignore audio track failure on restricted devices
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

    fun release() {
        stop()
        tts?.shutdown()
        tts = null
    }
}
