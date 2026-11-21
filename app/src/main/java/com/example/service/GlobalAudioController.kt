package com.example.service

import android.content.Context
import android.util.Log
import com.example.model.AudioPlaybackTrack
import com.example.model.DevotionalSong
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

enum class ActiveAudioChannel {
    NONE,
    NARRATION,
    MUSIC
}

enum class GlobalAudioStatus {
    IDLE,
    LOADING,
    BUFFERING,
    PLAYING,
    PAUSED,
    COMPLETED,
    UNAVAILABLE,
    ERROR
}

/**
 * Unified snapshot exposed by [GlobalAudioController] across the entire application.
 * Guarantees a single source of truth for the currently active story, Balala Bhakti story,
 * Drushya Katha, Bhakti Seva, temple narration, or devotional song.
 */
data class GlobalAudioState(
    val activeAudioId: String? = null,
    val activeChannel: ActiveAudioChannel = ActiveAudioChannel.NONE,
    val itemType: String = "",
    val titleTelugu: String = "",
    val subtitleTelugu: String = "",
    val imageRes: Int = 0,
    val status: GlobalAudioStatus = GlobalAudioStatus.IDLE,
    val currentPositionMs: Long = 0L,
    val durationMs: Long = 0L,
    val currentSentenceIndex: Int = 0,
    val totalSentences: Int = 0,
    val errorMessage: String? = null,
    val sessionId: Long = 0L
) {
    val isPlaying: Boolean get() = status == GlobalAudioStatus.PLAYING
    val isPaused: Boolean get() = status == GlobalAudioStatus.PAUSED
    val isLoadingOrBuffering: Boolean get() = status == GlobalAudioStatus.LOADING || status == GlobalAudioStatus.BUFFERING
}

/**
 * Centralized Global Audio Service & Queue Manager for Divya Kathalu.
 *
 * Root-cause protection against overlapping or stalled playback when switching stories/songs:
 * 1. Owns the single app-wide [StoryNarrationService] and [MusicPlaybackService] instances.
 * 2. Before starting ANY new audio item (Ramayanam, Bhagavatam, Hanuman Charitra, Balala Bhakti,
 *    Drushya Kathalu, Bhakti Sevalu, Temple History, or Devotional Song), unconditionally stops
 *    the inactive channel (even if it is still LOADING, BUFFERING, or PAUSED) and increments the
 *    global [activeSessionId].
 * 3. Guarantees only ONE audio source is ever active at a time across every screen and navigation jump.
 */
class GlobalAudioController(
    context: Context,
    onStoryProgressPersist: (AudioPlaybackTrack, Int, Long, Long, Float) -> Unit = { _, _, _, _, _ -> },
    onMusicProgressPersist: (DevotionalSong, Long, Long) -> Unit = { _, _, _ -> },
    onStoryCompletedAutoNext: (AudioPlaybackTrack) -> Unit = {}
) {
    companion object {
        private const val TAG = "GlobalAudioController"
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    @Volatile
    private var activeChannel: ActiveAudioChannel = ActiveAudioChannel.NONE

    @Volatile
    private var globalSessionId: Long = 0L

    val musicService: MusicPlaybackService = MusicPlaybackService(
        context = context,
        onWillStartPlayback = {
            // Hard-stop narration engine unconditionally (covers PLAYING, LOADING, BUFFERING, PAUSED, pending TTS)
            Log.d(TAG, "Music channel taking audio ownership; stopping narration channel unconditionally.")
            storyNarrationService.stop()
            activeChannel = ActiveAudioChannel.MUSIC
        },
        onProgressPersist = onMusicProgressPersist
    )

    val storyNarrationService: StoryNarrationService = StoryNarrationService(
        context = context,
        onWillStartPlayback = {
            // Hard-stop music engine unconditionally (covers PLAYING, LOADING, BUFFERING, PAUSED)
            Log.d(TAG, "Narration channel taking audio ownership; stopping music channel unconditionally.")
            musicService.stop()
            activeChannel = ActiveAudioChannel.NARRATION
        },
        onProgressPersist = onStoryProgressPersist,
        onTrackCompletedAutoNext = onStoryCompletedAutoNext
    )

    private val _globalState = MutableStateFlow(GlobalAudioState())
    val globalState: StateFlow<GlobalAudioState> = _globalState.asStateFlow()

    init {
        scope.launch {
            combine(storyNarrationService.state, musicService.state) { narration, music ->
                buildGlobalState(narration, music)
            }.collect { unified ->
                _globalState.value = unified
            }
        }
    }

    /**
     * Plays any spoken/narrated audio track (Story, Balala Bhakti, Drushya Katha, Bhakti Seva, Temple History)
     * cleanly from the requested index/position after stopping any previous story or song.
     */
    fun playNarrationTrack(
        track: AudioPlaybackTrack,
        startSentenceIndex: Int = 0,
        startPositionMs: Long = 0L
    ) {
        globalSessionId++
        activeChannel = ActiveAudioChannel.NARRATION
        musicService.stop()
        storyNarrationService.playTrack(track, startSentenceIndex, startPositionMs)
    }

    /**
     * Plays a devotional song via MediaPlayer (never TTS) after stopping any active story narration.
     */
    fun playSong(
        song: DevotionalSong,
        queue: List<DevotionalSong>,
        startPositionMs: Long = 0L
    ) {
        globalSessionId++
        activeChannel = ActiveAudioChannel.MUSIC
        storyNarrationService.stop()
        musicService.playSong(song, queue, startPositionMs)
    }

    fun togglePlayPause() {
        when (activeChannel) {
            ActiveAudioChannel.MUSIC -> musicService.togglePlayPause()
            ActiveAudioChannel.NARRATION -> storyNarrationService.togglePlayPause()
            ActiveAudioChannel.NONE -> Unit
        }
    }

    fun pauseAll() {
        storyNarrationService.pause()
        musicService.pause()
    }

    fun stopAll() {
        globalSessionId++
        storyNarrationService.stop()
        musicService.stop()
        activeChannel = ActiveAudioChannel.NONE
    }

    fun release() {
        stopAll()
        musicService.release()
        storyNarrationService.release()
        scope.cancel()
    }

    private fun buildGlobalState(
        narration: StoryNarrationState,
        music: MusicPlayerState
    ): GlobalAudioState {
        return when (activeChannel) {
            ActiveAudioChannel.MUSIC -> {
                val song = music.currentSong
                if (song == null) {
                    GlobalAudioState(sessionId = globalSessionId)
                } else {
                    val status = when {
                        music.isAudioUnavailable -> GlobalAudioStatus.UNAVAILABLE
                        music.errorMessage != null -> GlobalAudioStatus.ERROR
                        music.isLoading -> GlobalAudioStatus.LOADING
                        music.isBuffering -> GlobalAudioStatus.BUFFERING
                        music.isPlaying -> GlobalAudioStatus.PLAYING
                        music.isPaused -> GlobalAudioStatus.PAUSED
                        else -> GlobalAudioStatus.IDLE
                    }
                    GlobalAudioState(
                        activeAudioId = "song_${song.id}",
                        activeChannel = ActiveAudioChannel.MUSIC,
                        itemType = "song",
                        titleTelugu = song.titleTelugu,
                        subtitleTelugu = song.artistOrComposerTelugu,
                        imageRes = song.imageRes,
                        status = status,
                        currentPositionMs = music.currentPositionMs,
                        durationMs = music.durationMs,
                        errorMessage = music.errorMessage,
                        sessionId = music.playbackSessionId
                    )
                }
            }

            ActiveAudioChannel.NARRATION -> {
                val track = narration.currentTrack
                if (track == null) {
                    GlobalAudioState(sessionId = globalSessionId)
                } else {
                    val status = when (narration.playbackStatus) {
                        StoryPlaybackStatus.IDLE -> GlobalAudioStatus.IDLE
                        StoryPlaybackStatus.LOADING -> if (narration.isBuffering) GlobalAudioStatus.BUFFERING else GlobalAudioStatus.LOADING
                        StoryPlaybackStatus.PLAYING -> GlobalAudioStatus.PLAYING
                        StoryPlaybackStatus.PAUSED -> GlobalAudioStatus.PAUSED
                        StoryPlaybackStatus.COMPLETED -> GlobalAudioStatus.COMPLETED
                        StoryPlaybackStatus.ERROR -> GlobalAudioStatus.ERROR
                    }
                    GlobalAudioState(
                        activeAudioId = track.id,
                        activeChannel = ActiveAudioChannel.NARRATION,
                        itemType = track.itemType,
                        titleTelugu = track.titleTelugu,
                        subtitleTelugu = track.subtitleTelugu,
                        imageRes = track.imageRes,
                        status = status,
                        currentPositionMs = narration.currentPositionMs,
                        durationMs = narration.durationMs,
                        currentSentenceIndex = narration.currentSentenceIndex,
                        totalSentences = track.sentences.size,
                        errorMessage = narration.errorMessage,
                        sessionId = narration.playbackSessionId
                    )
                }
            }

            ActiveAudioChannel.NONE -> GlobalAudioState(sessionId = globalSessionId)
        }
    }
}
