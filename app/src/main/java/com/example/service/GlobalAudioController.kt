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
    VISUAL_STORY,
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
 * Centralized Global Audio Service & 5-Channel Coordinator for Divya Kathalu:
 * 1. STORY_NARRATION ([StoryNarrationService])
 * 2. VISUAL_STORY_NARRATION ([VisualStoryEngine] + [StoryNarrationService])
 * 3. DEVOTIONAL_MUSIC ([MusicPlaybackService] — strictly real MP3 audio, never TTS)
 * 4. BACKGROUND_MUSIC ([DevotionalSoundEffects] looping ambient BGM under Visual Stories)
 * 5. SOUND_EFFECTS ([DevotionalSoundEffects] temple bell / conch / scene chime)
 *
 * Guarantees only ONE primary audio item is ever active at a time across every screen.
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

    val soundEffects: DevotionalSoundEffects = DevotionalSoundEffects(context)

    val musicService: MusicPlaybackService = MusicPlaybackService(
        context = context,
        onWillStartPlayback = {
            Log.d(TAG, "Music channel taking audio ownership; stopping narration & visual BGM unconditionally.")
            soundEffects.stopBackgroundMusic()
            visualStoryEngine.onExternalAudioTookOwnership()
            storyNarrationService.stop()
            activeChannel = ActiveAudioChannel.MUSIC
        },
        onProgressPersist = onMusicProgressPersist
    )

    val storyNarrationService: StoryNarrationService = StoryNarrationService(
        context = context,
        onWillStartPlayback = {
            Log.d(TAG, "Narration channel taking audio ownership; stopping music channel unconditionally.")
            musicService.stop()
            if (activeChannel != ActiveAudioChannel.VISUAL_STORY) {
                soundEffects.stopBackgroundMusic()
                visualStoryEngine.onExternalAudioTookOwnership()
                activeChannel = ActiveAudioChannel.NARRATION
            }
        },
        onProgressPersist = onStoryProgressPersist,
        onTrackCompletedAutoNext = onStoryCompletedAutoNext
    )

    val visualStoryEngine: VisualStoryEngine = VisualStoryEngine(
        globalAudioController = this,
        soundEffects = soundEffects
    )

    private val appContext = context.applicationContext
    private var lastNotificationSignature: String = ""

    private val _globalState = MutableStateFlow(GlobalAudioState())
    val globalState: StateFlow<GlobalAudioState> = _globalState.asStateFlow()

    init {
        DevotionalMediaPlaybackService.attachBridge(object : DevotionalMediaPlaybackService.Companion.TransportBridge {
            override fun onMediaPlayPause() {
                scope.launch { togglePlayPause() }
            }

            override fun onMediaNext() {
                scope.launch {
                    when (activeChannel) {
                        ActiveAudioChannel.MUSIC -> musicService.playNext()
                        ActiveAudioChannel.NARRATION,
                        ActiveAudioChannel.VISUAL_STORY -> storyNarrationService.nextSentence()
                        ActiveAudioChannel.NONE -> Unit
                    }
                }
            }

            override fun onMediaPrevious() {
                scope.launch {
                    when (activeChannel) {
                        ActiveAudioChannel.MUSIC -> musicService.playPrevious()
                        ActiveAudioChannel.NARRATION,
                        ActiveAudioChannel.VISUAL_STORY -> storyNarrationService.previousSentence()
                        ActiveAudioChannel.NONE -> Unit
                    }
                }
            }

            override fun onMediaStop() {
                scope.launch { stopAll() }
            }
        })

        scope.launch {
            combine(storyNarrationService.state, musicService.state) { narration, music ->
                buildGlobalState(narration, music)
            }.collect { unified ->
                _globalState.value = unified
                syncMediaPlaybackNotification(unified)
            }
        }
    }

    private fun syncMediaPlaybackNotification(state: GlobalAudioState) {
        if (state.activeChannel == ActiveAudioChannel.NONE ||
            state.status == GlobalAudioStatus.IDLE ||
            state.status == GlobalAudioStatus.COMPLETED ||
            state.titleTelugu.isBlank()
        ) {
            if (lastNotificationSignature.isNotEmpty()) {
                lastNotificationSignature = ""
                DevotionalMediaPlaybackService.stopPlaybackService(appContext)
            }
            return
        }
        val sig = "${state.activeAudioId}|${state.status}|${state.titleTelugu}"
        if (sig != lastNotificationSignature) {
            lastNotificationSignature = sig
            DevotionalMediaPlaybackService.updatePlaybackNotification(
                context = appContext,
                title = state.titleTelugu,
                subtitle = state.subtitleTelugu,
                isPlaying = state.isPlaying,
                imageRes = state.imageRes,
                positionMs = state.currentPositionMs,
                durationMs = state.durationMs
            )
        }
    }

    /**
     * Plays any spoken/narrated audio track (Story, Balala Bhakti, Bhakti Seva, Temple History)
     * cleanly from the requested index/position after stopping any previous story, visual story, or song.
     */
    fun playNarrationTrack(
        track: AudioPlaybackTrack,
        startSentenceIndex: Int = 0,
        startPositionMs: Long = 0L
    ) {
        globalSessionId++
        activeChannel = ActiveAudioChannel.NARRATION
        soundEffects.stopBackgroundMusic()
        visualStoryEngine.onExternalAudioTookOwnership()
        musicService.stop()
        storyNarrationService.playTrack(track, startSentenceIndex, startPositionMs)
    }

    /**
     * Plays synchronized narration for Visual Stories (Drushya Kathalu) while allowing
     * [VisualStoryEngine] to layer soft mood-matched ambient BGM & subtle temple chimes.
     */
    internal fun playVisualStoryNarration(
        track: AudioPlaybackTrack,
        startSceneIndex: Int = 0
    ) {
        globalSessionId++
        activeChannel = ActiveAudioChannel.VISUAL_STORY
        musicService.stop()
        storyNarrationService.playTrack(track, startSceneIndex, 0L)
    }

    /**
     * Plays a devotional song via MediaPlayer (never TTS) after stopping any active story narration or visual BGM.
     */
    fun playSong(
        song: DevotionalSong,
        queue: List<DevotionalSong>,
        startPositionMs: Long = 0L
    ) {
        globalSessionId++
        activeChannel = ActiveAudioChannel.MUSIC
        soundEffects.stopBackgroundMusic()
        visualStoryEngine.onExternalAudioTookOwnership()
        storyNarrationService.stop()
        musicService.playSong(song, queue, startPositionMs)
    }

    fun togglePlayPause() {
        when (activeChannel) {
            ActiveAudioChannel.MUSIC -> musicService.togglePlayPause()
            ActiveAudioChannel.VISUAL_STORY -> visualStoryEngine.togglePlayPause()
            ActiveAudioChannel.NARRATION -> storyNarrationService.togglePlayPause()
            ActiveAudioChannel.NONE -> Unit
        }
    }

    fun pauseAll() {
        if (activeChannel == ActiveAudioChannel.VISUAL_STORY) {
            visualStoryEngine.pause()
        } else {
            storyNarrationService.pause()
            soundEffects.pauseBackgroundMusic()
        }
        musicService.pause()
    }

    fun stopAll() {
        globalSessionId++
        visualStoryEngine.onExternalAudioTookOwnership()
        soundEffects.stopBackgroundMusic()
        soundEffects.stopSfx()
        storyNarrationService.stop()
        musicService.stop()
        activeChannel = ActiveAudioChannel.NONE
    }

    fun release() {
        stopAll()
        DevotionalMediaPlaybackService.attachBridge(null)
        DevotionalMediaPlaybackService.stopPlaybackService(appContext)
        visualStoryEngine.release()
        soundEffects.release()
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

            ActiveAudioChannel.NARRATION,
            ActiveAudioChannel.VISUAL_STORY -> {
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
                        activeChannel = activeChannel,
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
