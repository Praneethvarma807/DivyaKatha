package com.example.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.util.Log
import com.example.data.SongLibrary
import com.example.model.DevotionalSong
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

enum class MusicRepeatMode {
    OFF,
    ALL,
    ONE
}

data class MusicPlayerState(
    val currentSong: DevotionalSong? = null,
    val queue: List<DevotionalSong> = emptyList(),
    val currentIndex: Int = -1,
    val playbackSessionId: Long = 0L,
    val isPlaying: Boolean = false,
    val isPaused: Boolean = false,
    val isLoading: Boolean = false,
    val isBuffering: Boolean = false,
    val currentPositionMs: Long = 0L,
    val durationMs: Long = 0L,
    val volume: Float = 1.0f,
    val repeatMode: MusicRepeatMode = MusicRepeatMode.OFF,
    val shuffleEnabled: Boolean = false,
    val isAudioUnavailable: Boolean = false,
    val errorMessage: String? = null,
    val attachedLocalAudioUris: Map<String, String> = emptyMap()
)

/**
 * Dedicated Devotional Music Playback Engine using Android MediaPlayer.
 * - Strictly plays real authorized audio sources (MP3, AAC, M4A, OGG, WAV via HTTP/HTTPS or local URI).
 * - NEVER invokes Text-to-Speech (TTS) and NEVER reads song lyrics aloud.
 * - Guards all MediaPlayer callbacks with [activeSessionId] and clears listeners on release so rapid
 *   track switching never causes stale callbacks or overlapping audio.
 * - Reports "Audio Not Available" honestly when a song has no authorized audio URL/URI attached,
 *   without fabricating fake playback progress or fake audio URLs.
 */
class MusicPlaybackService(
    private val context: Context,
    private val onWillStartPlayback: () -> Unit = {},
    private val onProgressPersist: (DevotionalSong, Long, Long) -> Unit = { _, _, _ -> }
) {
    companion object {
        private const val TAG = "MusicPlaybackService"
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private var focusRequest: AudioFocusRequest? = null
    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null
    private var noisyReceiverRegistered = false

    @Volatile
    private var activeSessionId: Long = 0L

    private val _state = MutableStateFlow(MusicPlayerState())
    val state: StateFlow<MusicPlayerState> = _state.asStateFlow()

    private val becomingNoisyReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            if (intent?.action == AudioManager.ACTION_AUDIO_BECOMING_NOISY) {
                Log.i(TAG, "Headphones/audio output disconnected; pausing music playback.")
                pause()
            }
        }
    }

    fun attachLocalAudioUri(songId: String, uriString: String) {
        _state.update { cur ->
            cur.copy(attachedLocalAudioUris = cur.attachedLocalAudioUris + (songId to uriString))
        }
    }

    fun resolvedAudioSource(song: DevotionalSong): String? {
        val localUri = _state.value.attachedLocalAudioUris[song.id]
        if (!localUri.isNullOrBlank()) return localUri
        return song.audioUrl?.takeIf { it.isNotBlank() }
    }

    fun hasPlayableAudio(song: DevotionalSong): Boolean = resolvedAudioSource(song) != null

    fun addToQueue(song: DevotionalSong) {
        _state.update { cur ->
            if (cur.queue.any { it.id == song.id }) cur
            else cur.copy(queue = cur.queue + song)
        }
    }

    fun removeFromQueue(songId: String) {
        _state.update { cur ->
            val updated = cur.queue.filterNot { it.id == songId }
            val newIndex = cur.currentSong?.let { active ->
                updated.indexOfFirst { it.id == active.id }
            } ?: -1
            cur.copy(queue = updated, currentIndex = newIndex)
        }
    }

    fun playSong(
        song: DevotionalSong,
        queue: List<DevotionalSong> = listOf(song),
        startPositionMs: Long = 0L
    ) {
        val sessionId = ++activeSessionId
        val effectiveQueue = if (queue.any { it.id == song.id }) queue else listOf(song) + queue
        val idx = effectiveQueue.indexOfFirst { it.id == song.id }.coerceAtLeast(0)
        val source = resolvedAudioSource(song)

        // Always stop & detach previous playback instance first AND notify coordinator
        // so any currently playing/loading story narration stops immediately.
        onWillStartPlayback()
        releaseMediaPlayerOnly()

        if (source.isNullOrBlank()) {
            Log.w(TAG, "session=$sessionId: Audio unavailable for songId=${song.id}: no authorized audio URL or local file attached.")
            _state.update {
                it.copy(
                    currentSong = song,
                    queue = effectiveQueue,
                    currentIndex = idx,
                    playbackSessionId = sessionId,
                    isPlaying = false,
                    isPaused = false,
                    isLoading = false,
                    isBuffering = false,
                    currentPositionMs = 0L,
                    durationMs = 0L,
                    isAudioUnavailable = true,
                    errorMessage = "Audio Not Available"
                )
            }
            return
        }

        requestAudioFocus()
        registerNoisyReceiver()

        _state.update {
            it.copy(
                currentSong = song,
                queue = effectiveQueue,
                currentIndex = idx,
                playbackSessionId = sessionId,
                isPlaying = false,
                isPaused = false,
                isLoading = true,
                isBuffering = true,
                currentPositionMs = startPositionMs.coerceAtLeast(0L),
                durationMs = 0L,
                isAudioUnavailable = false,
                errorMessage = null
            )
        }

        try {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                val vol = _state.value.volume
                setVolume(vol, vol)

                val bundledRawResId = SongLibrary.resolveRawResIdFromUri(source)
                if (bundledRawResId != null) {
                    val afd = context.resources.openRawResourceFd(bundledRawResId)
                        ?: throw IllegalStateException("Bundled devotional audio resource not found.")
                    try {
                        setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                    } finally {
                        try {
                            afd.close()
                        } catch (_: Exception) {
                        }
                    }
                } else if (source.startsWith("http://", ignoreCase = true) || source.startsWith("https://", ignoreCase = true)) {
                    setDataSource(source)
                } else {
                    setDataSource(context.applicationContext, Uri.parse(source))
                }

                setOnPreparedListener { mp ->
                    if (sessionId != activeSessionId) {
                        safelyDisposePlayer(mp)
                        return@setOnPreparedListener
                    }
                    val dur = mp.duration.toLong().coerceAtLeast(0L)
                    if (startPositionMs > 0L && (dur == 0L || startPositionMs < dur)) {
                        mp.seekTo(startPositionMs.toInt())
                    }
                    val currentVol = _state.value.volume
                    mp.setVolume(currentVol, currentVol)
                    mp.start()
                    _state.update {
                        it.copy(
                            isPlaying = true,
                            isPaused = false,
                            isLoading = false,
                            isBuffering = false,
                            durationMs = dur,
                            currentPositionMs = mp.currentPosition.toLong().coerceAtLeast(0L),
                            errorMessage = null
                        )
                    }
                    startProgressTicker(sessionId)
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
                    stopProgressTicker()
                    handleSongCompleted()
                }

                setOnErrorListener { mp, what, extra ->
                    if (sessionId != activeSessionId) {
                        safelyDisposePlayer(mp)
                        return@setOnErrorListener true
                    }
                    Log.e(TAG, "session=$sessionId: MediaPlayer error for songId=${song.id} (what=$what, extra=$extra)")
                    stopProgressTicker()
                    releaseMediaPlayerOnly()
                    _state.update {
                        it.copy(
                            isPlaying = false,
                            isPaused = false,
                            isLoading = false,
                            isBuffering = false,
                            errorMessage = "Audio playback failed (code $what/$extra). Please check audio source or network connection and retry."
                        )
                    }
                    true
                }

                prepareAsync()
            }
            mediaPlayer = player
        } catch (e: Exception) {
            Log.e(TAG, "session=$sessionId: Failed to initialize MediaPlayer for songId=${song.id}: ${e.message}", e)
            releaseMediaPlayerOnly()
            _state.update {
                it.copy(
                    isPlaying = false,
                    isPaused = false,
                    isLoading = false,
                    isBuffering = false,
                    errorMessage = e.localizedMessage ?: "Unable to load audio source."
                )
            }
        }
    }

    fun retry() {
        val cur = _state.value
        val song = cur.currentSong ?: return
        playSong(song, cur.queue, cur.currentPositionMs)
    }

    fun togglePlayPause() {
        val cur = _state.value
        val song = cur.currentSong ?: return
        when {
            cur.isPlaying -> pause()
            cur.isPaused && mediaPlayer != null -> resume()
            else -> playSong(song, cur.queue, cur.currentPositionMs)
        }
    }

    fun pause() {
        val mp = mediaPlayer
        if (mp != null) {
            try {
                if (mp.isPlaying) {
                    mp.pause()
                }
                val pos = mp.currentPosition.toLong().coerceAtLeast(0L)
                val dur = mp.duration.toLong().coerceAtLeast(0L)
                _state.value.currentSong?.let { onProgressPersist(it, pos, dur) }
                _state.update { it.copy(isPlaying = false, isPaused = true, currentPositionMs = pos) }
            } catch (e: Exception) {
                Log.w(TAG, "Pause failed: ${e.message}")
            }
        } else {
            _state.update { it.copy(isPlaying = false, isPaused = false) }
        }
        stopProgressTicker()
    }

    fun resume() {
        val mp = mediaPlayer ?: run {
            _state.value.currentSong?.let { playSong(it, _state.value.queue, _state.value.currentPositionMs) }
            return
        }
        onWillStartPlayback()
        requestAudioFocus()
        registerNoisyReceiver()
        try {
            val vol = _state.value.volume
            mp.setVolume(vol, vol)
            mp.start()
            _state.update { it.copy(isPlaying = true, isPaused = false, errorMessage = null) }
            startProgressTicker(activeSessionId)
        } catch (e: Exception) {
            Log.e(TAG, "Resume failed: ${e.message}", e)
            _state.update { it.copy(isPlaying = false, errorMessage = "Unable to resume playback.") }
        }
    }

    fun stop() {
        activeSessionId++
        val cur = _state.value
        cur.currentSong?.let { onProgressPersist(it, 0L, cur.durationMs) }
        releaseMediaPlayerOnly()
        abandonAudioFocus()
        unregisterNoisyReceiver()
        _state.update {
            it.copy(
                isPlaying = false,
                isPaused = false,
                isLoading = false,
                isBuffering = false,
                currentPositionMs = 0L
            )
        }
    }

    fun dismiss() {
        stop()
        _state.update { it.copy(currentSong = null, isAudioUnavailable = false, errorMessage = null) }
    }

    fun seekTo(positionMs: Long) {
        val mp = mediaPlayer ?: return
        val dur = _state.value.durationMs
        val clamped = if (dur > 0L) positionMs.coerceIn(0L, dur) else positionMs.coerceAtLeast(0L)
        try {
            mp.seekTo(clamped.toInt())
            _state.update { it.copy(currentPositionMs = clamped) }
            _state.value.currentSong?.let { onProgressPersist(it, clamped, dur) }
        } catch (e: Exception) {
            Log.w(TAG, "Seek failed: ${e.message}")
        }
    }

    fun setVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        _state.update { it.copy(volume = clamped) }
        try {
            mediaPlayer?.setVolume(clamped, clamped)
        } catch (_: Exception) {
        }
    }

    fun toggleShuffle() {
        _state.update { it.copy(shuffleEnabled = !it.shuffleEnabled) }
    }

    fun cycleRepeatMode() {
        _state.update { cur ->
            val next = when (cur.repeatMode) {
                MusicRepeatMode.OFF -> MusicRepeatMode.ALL
                MusicRepeatMode.ALL -> MusicRepeatMode.ONE
                MusicRepeatMode.ONE -> MusicRepeatMode.OFF
            }
            cur.copy(repeatMode = next)
        }
    }

    fun playNext() {
        val cur = _state.value
        if (cur.queue.isEmpty()) return
        val nextIndex = if (cur.shuffleEnabled && cur.queue.size > 1) {
            cur.queue.indices.filter { it != cur.currentIndex }.random()
        } else if (cur.currentIndex + 1 < cur.queue.size) {
            cur.currentIndex + 1
        } else if (cur.repeatMode == MusicRepeatMode.ALL) {
            0
        } else {
            return
        }
        playSong(cur.queue[nextIndex], cur.queue, 0L)
    }

    fun playPrevious() {
        val cur = _state.value
        if (cur.queue.isEmpty()) return
        if (cur.currentPositionMs > 3000L && mediaPlayer != null) {
            seekTo(0L)
            return
        }
        val prevIndex = if (cur.currentIndex > 0) {
            cur.currentIndex - 1
        } else if (cur.repeatMode == MusicRepeatMode.ALL) {
            cur.queue.lastIndex
        } else {
            0
        }
        playSong(cur.queue[prevIndex], cur.queue, 0L)
    }

    private fun handleSongCompleted() {
        val cur = _state.value
        val currentSong = cur.currentSong ?: return
        onProgressPersist(currentSong, cur.durationMs, cur.durationMs)
        when (cur.repeatMode) {
            MusicRepeatMode.ONE -> playSong(currentSong, cur.queue, 0L)
            MusicRepeatMode.ALL -> playNext()
            MusicRepeatMode.OFF -> {
                if (cur.currentIndex + 1 < cur.queue.size) {
                    playNext()
                } else {
                    _state.update { it.copy(isPlaying = false, isPaused = false, currentPositionMs = 0L) }
                    abandonAudioFocus()
                }
            }
        }
    }

    private fun startProgressTicker(sessionId: Long) {
        stopProgressTicker()
        progressJob = scope.launch {
            var tick = 0
            while (isActive && sessionId == activeSessionId) {
                val mp = mediaPlayer
                if (mp != null && _state.value.isPlaying) {
                    try {
                        val pos = mp.currentPosition.toLong().coerceAtLeast(0L)
                        val dur = mp.duration.toLong().coerceAtLeast(_state.value.durationMs)
                        _state.update { it.copy(currentPositionMs = pos, durationMs = dur) }
                        if (tick % 5 == 0) {
                            _state.value.currentSong?.let { onProgressPersist(it, pos, dur) }
                        }
                    } catch (_: Exception) {
                    }
                }
                tick++
                delay(500L)
            }
        }
    }

    private fun stopProgressTicker() {
        progressJob?.cancel()
        progressJob = null
    }

    private fun safelyDisposePlayer(mp: MediaPlayer) {
        try {
            mp.setOnPreparedListener(null)
            mp.setOnInfoListener(null)
            mp.setOnCompletionListener(null)
            mp.setOnErrorListener(null)
        } catch (_: Exception) {
        }
        try {
            if (mp.isPlaying) mp.stop()
        } catch (_: Exception) {
        }
        try {
            mp.reset()
            mp.release()
        } catch (_: Exception) {
        }
    }

    private fun releaseMediaPlayerOnly() {
        stopProgressTicker()
        val old = mediaPlayer
        mediaPlayer = null
        if (old != null) {
            safelyDisposePlayer(old)
        }
    }

    private fun requestAudioFocus() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setOnAudioFocusChangeListener { change ->
                    when (change) {
                        AudioManager.AUDIOFOCUS_LOSS,
                        AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> scope.launch { pause() }
                        AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                            try {
                                mediaPlayer?.setVolume(_state.value.volume * 0.25f, _state.value.volume * 0.25f)
                            } catch (_: Exception) {
                            }
                        }
                        AudioManager.AUDIOFOCUS_GAIN -> {
                            try {
                                mediaPlayer?.setVolume(_state.value.volume, _state.value.volume)
                            } catch (_: Exception) {
                            }
                        }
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
        scope.cancel()
    }
}
