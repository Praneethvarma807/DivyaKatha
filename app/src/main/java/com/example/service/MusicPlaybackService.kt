package com.example.service

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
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
import java.io.File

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
    val sleepTimerRemainingSec: Int = 0,
    val isAudioUnavailable: Boolean = false,
    val errorMessage: String? = null,
    val attachedLocalAudioUris: Map<String, String> = emptyMap(),
    val downloadedAudioPaths: Map<String, String> = emptyMap()
)

/**
 * Production Devotional Music Playback Engine powered by Jetpack Media3 [ExoPlayer].
 *
 * - Strictly plays authorized audio assets (bundled `res/raw/` MP3 files, downloaded offline files,
 *   user-attached local audio URIs, or HTTPS audio streams).
 * - NEVER invokes Text-to-Speech (TTS) for songs.
 * - Handles audio focus & headphone/Bluetooth becoming-noisy pause automatically via ExoPlayer.
 * - Guards all player callbacks with [activeSessionId] so rapid switching never overlaps audio.
 * - Supports Shuffle, Repeat (OFF / ALL / ONE), Queue Management, Sleep Timer, and Offline playback.
 */
class MusicPlaybackService(
    private val context: Context,
    private val onWillStartPlayback: () -> Unit = {},
    private val onProgressPersist: (DevotionalSong, Long, Long) -> Unit = { _, _, _ -> }
) {
    companion object {
        private const val TAG = "MusicPlaybackService"
    }

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var exoPlayer: ExoPlayer? = null
    private var progressJob: Job? = null
    private var sleepTimerJob: Job? = null

    @Volatile
    private var activeSessionId: Long = 0L

    private val _state = MutableStateFlow(MusicPlayerState())
    val state: StateFlow<MusicPlayerState> = _state.asStateFlow()

    private val playerListener = object : Player.Listener {
        override fun onPlaybackStateChanged(playbackState: Int) {
            val cur = _state.value
            val player = exoPlayer ?: return
            when (playbackState) {
                Player.STATE_BUFFERING -> {
                    _state.update { it.copy(isBuffering = true, isLoading = !it.isPlaying) }
                }
                Player.STATE_READY -> {
                    val dur = player.duration.takeIf { it != C.TIME_UNSET && it > 0L } ?: cur.durationMs
                    val pos = player.currentPosition.coerceAtLeast(0L)
                    _state.update {
                        it.copy(
                            isLoading = false,
                            isBuffering = false,
                            durationMs = dur,
                            currentPositionMs = pos,
                            isPlaying = player.isPlaying,
                            isPaused = !player.isPlaying && cur.currentSong != null,
                            errorMessage = null
                        )
                    }
                    if (player.isPlaying) {
                        startProgressTicker(activeSessionId)
                    }
                }
                Player.STATE_ENDED -> {
                    stopProgressTicker()
                    handleSongCompleted()
                }
                Player.STATE_IDLE -> {
                    stopProgressTicker()
                }
            }
        }

        override fun onIsPlayingChanged(isPlaying: Boolean) {
            val cur = _state.value
            if (cur.currentSong == null) return
            val pos = exoPlayer?.currentPosition?.coerceAtLeast(0L) ?: cur.currentPositionMs
            val dur = exoPlayer?.duration?.takeIf { it != C.TIME_UNSET && it > 0L } ?: cur.durationMs
            _state.update {
                it.copy(
                    isPlaying = isPlaying,
                    isPaused = !isPlaying && !it.isLoading && it.errorMessage == null,
                    currentPositionMs = pos,
                    durationMs = dur
                )
            }
            if (isPlaying) {
                startProgressTicker(activeSessionId)
            } else {
                stopProgressTicker()
                cur.currentSong.let { onProgressPersist(it, pos, dur) }
            }
        }

        override fun onPlayerError(error: PlaybackException) {
            val cur = _state.value
            Log.e(TAG, "ExoPlayer error for songId=${cur.currentSong?.id}: ${error.errorCodeName} (${error.message})", error)
            stopProgressTicker()
            _state.update {
                it.copy(
                    isPlaying = false,
                    isPaused = false,
                    isLoading = false,
                    isBuffering = false,
                    errorMessage = "Audio playback error (${error.errorCodeName}). Please check source or retry."
                )
            }
        }
    }

    private fun getOrCreateExoPlayer(): ExoPlayer? {
        exoPlayer?.let { return it }
        return try {
            val audioAttrs = AudioAttributes.Builder()
                .setUsage(C.USAGE_MEDIA)
                .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                .build()
            ExoPlayer.Builder(appContext)
                .setAudioAttributes(audioAttrs, true) // automatic AudioFocus handling
                .setHandleAudioBecomingNoisy(true) // automatic headphone/Bluetooth disconnect pause
                .build()
                .apply {
                    addListener(playerListener)
                    volume = _state.value.volume
                }
                .also { exoPlayer = it }
        } catch (e: Exception) {
            Log.e(TAG, "Unable to create Media3 ExoPlayer: ${e.message}", e)
            null
        }
    }

    fun attachLocalAudioUri(songId: String, uriString: String) {
        _state.update { cur ->
            cur.copy(attachedLocalAudioUris = cur.attachedLocalAudioUris + (songId to uriString))
        }
    }

    fun updateDownloadedAudioMap(downloaded: Map<String, String>) {
        _state.update { cur ->
            cur.copy(downloadedAudioPaths = downloaded)
        }
    }

    fun resolvedAudioSource(song: DevotionalSong): String? {
        val localUri = _state.value.attachedLocalAudioUris[song.id]
        if (!localUri.isNullOrBlank()) return localUri

        val offlinePath = _state.value.downloadedAudioPaths[song.id]
        if (!offlinePath.isNullOrBlank() && File(offlinePath).exists()) {
            return Uri.fromFile(File(offlinePath)).toString()
        }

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

    @OptIn(UnstableApi::class)
    fun playSong(
        song: DevotionalSong,
        queue: List<DevotionalSong> = listOf(song),
        startPositionMs: Long = 0L
    ) {
        val sessionId = ++activeSessionId
        val effectiveQueue = if (queue.any { it.id == song.id }) queue else listOf(song) + queue
        val idx = effectiveQueue.indexOfFirst { it.id == song.id }.coerceAtLeast(0)
        val source = resolvedAudioSource(song)

        // Stop any other active audio engine (story narration / visual story) before starting music
        onWillStartPlayback()
        stopProgressTicker()

        if (source.isNullOrBlank()) {
            runCatching { exoPlayer?.stop(); exoPlayer?.clearMediaItems() }
            Log.w(TAG, "session=$sessionId: Audio unavailable for songId=${song.id}")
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

        val player = getOrCreateExoPlayer()
        if (player == null) {
            _state.update {
                it.copy(
                    isLoading = false,
                    isBuffering = false,
                    errorMessage = "Audio playback engine could not be initialized on this device."
                )
            }
            return
        }

        try {
            val bundledRawResId = SongLibrary.resolveRawResIdFromUri(source)
            val resolvedUri: Uri = if (bundledRawResId != null) {
                Uri.parse("android.resource://${appContext.packageName}/$bundledRawResId")
            } else {
                Uri.parse(source)
            }

            val mediaItem = MediaItem.Builder()
                .setMediaId(song.id)
                .setUri(resolvedUri)
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(song.titleTelugu)
                        .setArtist(song.artistOrComposerTelugu)
                        .setAlbumTitle("Divya Kathalu Devotional")
                        .build()
                )
                .build()

            player.stop()
            player.clearMediaItems()
            player.setMediaItem(mediaItem)
            player.volume = _state.value.volume
            player.prepare()
            if (startPositionMs > 0L) {
                player.seekTo(startPositionMs.coerceAtLeast(0L))
            }
            player.playWhenReady = true
        } catch (e: Exception) {
            Log.e(TAG, "session=$sessionId: Failed to start ExoPlayer for songId=${song.id}: ${e.message}", e)
            _state.update {
                it.copy(
                    isPlaying = false,
                    isPaused = false,
                    isLoading = false,
                    isBuffering = false,
                    errorMessage = e.localizedMessage ?: "Unable to load devotional audio."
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
            cur.isPaused && exoPlayer != null -> resume()
            else -> playSong(song, cur.queue, cur.currentPositionMs)
        }
    }

    fun pause() {
        val player = exoPlayer
        if (player != null) {
            try {
                player.pause()
                val pos = player.currentPosition.coerceAtLeast(0L)
                val dur = player.duration.takeIf { it != C.TIME_UNSET && it > 0L } ?: _state.value.durationMs
                _state.value.currentSong?.let { onProgressPersist(it, pos, dur) }
                _state.update { it.copy(isPlaying = false, isPaused = true, currentPositionMs = pos, durationMs = dur) }
            } catch (e: Exception) {
                Log.w(TAG, "Pause failed: ${e.message}")
            }
        } else {
            _state.update { it.copy(isPlaying = false, isPaused = false) }
        }
        stopProgressTicker()
    }

    fun resume() {
        val player = exoPlayer ?: run {
            _state.value.currentSong?.let { playSong(it, _state.value.queue, _state.value.currentPositionMs) }
            return
        }
        onWillStartPlayback()
        try {
            player.volume = _state.value.volume
            player.play()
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
        stopProgressTicker()
        sleepTimerJob?.cancel()
        sleepTimerJob = null
        try {
            exoPlayer?.stop()
            exoPlayer?.clearMediaItems()
        } catch (_: Exception) {
        }
        _state.update {
            it.copy(
                isPlaying = false,
                isPaused = false,
                isLoading = false,
                isBuffering = false,
                currentPositionMs = 0L,
                sleepTimerRemainingSec = 0
            )
        }
    }

    fun dismiss() {
        stop()
        _state.update { it.copy(currentSong = null, isAudioUnavailable = false, errorMessage = null) }
    }

    fun seekTo(positionMs: Long) {
        val player = exoPlayer ?: return
        val dur = _state.value.durationMs
        val clamped = if (dur > 0L) positionMs.coerceIn(0L, dur) else positionMs.coerceAtLeast(0L)
        try {
            player.seekTo(clamped)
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
            exoPlayer?.volume = clamped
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
                delay(1_000L)
                remaining--
                _state.update { it.copy(sleepTimerRemainingSec = remaining) }
            }
            if (remaining <= 0) {
                pause()
            }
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
        if (cur.currentPositionMs > 3_000L && exoPlayer != null) {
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
                }
            }
        }
    }

    private fun startProgressTicker(sessionId: Long) {
        stopProgressTicker()
        progressJob = scope.launch {
            var tick = 0
            while (isActive && sessionId == activeSessionId) {
                val player = exoPlayer
                if (player != null && _state.value.isPlaying) {
                    try {
                        val pos = player.currentPosition.coerceAtLeast(0L)
                        val dur = player.duration.takeIf { it != C.TIME_UNSET && it > 0L } ?: _state.value.durationMs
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

    fun release() {
        stop()
        try {
            exoPlayer?.removeListener(playerListener)
            exoPlayer?.release()
        } catch (_: Exception) {
        }
        exoPlayer = null
        scope.cancel()
    }
}
