package com.example.service

import com.example.data.SongLibrary
import com.example.model.AnimatedStory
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

data class VisualStoryUiState(
    val activeStory: AnimatedStory? = null,
    val currentSceneIndex: Int = 0,
    val isPlaying: Boolean = false,
    val isPaused: Boolean = false,
    val isCompleted: Boolean = false,
    val bgmEnabled: Boolean = true,
    val sfxEnabled: Boolean = true,
    val isFullScreen: Boolean = false,
    val sceneProgressFraction: Float = 0f,
    val errorMessage: String? = null
) {
    val totalScenes: Int get() = activeStory?.scenes?.size ?: 0
    val isMoralFinaleVisible: Boolean
        get() = activeStory != null && (isCompleted || currentSceneIndex >= (activeStory.scenes.lastIndex).coerceAtLeast(0))
}

/**
 * Dedicated Visual Story (Drushya Kathalu) Playback Engine.
 *
 * Coordinates three cleanly separated channels:
 * - VISUAL_STORY_NARRATION (Telugu scene-by-scene narration via [StoryNarrationService])
 * - BACKGROUND_MUSIC (mood-matched soft looping devotional BGM via [DevotionalSoundEffects])
 * - SOUND_EFFECTS (temple bell on start/finish and gentle chime on scene transitions)
 *
 * Guarantees smooth start-to-finish playback across all scenes with manual Next/Previous,
 * Pause/Resume, Replay, BGM/SFX toggles, and Fullscreen support.
 */
class VisualStoryEngine(
    private val globalAudioController: GlobalAudioController,
    private val soundEffects: DevotionalSoundEffects
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val _state = MutableStateFlow(VisualStoryUiState())
    val state: StateFlow<VisualStoryUiState> = _state.asStateFlow()

    private var sceneProgressJob: Job? = null
    private var activeVisualTrackId: String? = null
    private var activeSessionToken: Long = 0L

    init {
        val narration = globalAudioController.storyNarrationService
        val prevSentenceListener = narration.onSentenceChangedListener
        narration.onSentenceChangedListener = { trackId, sentenceIdx ->
            prevSentenceListener?.invoke(trackId, sentenceIdx)
            handleNarrationSentenceChanged(trackId, sentenceIdx)
        }
        val prevFinishedListener = narration.onTrackFinishedListener
        narration.onTrackFinishedListener = { trackId ->
            prevFinishedListener?.invoke(trackId)
            handleNarrationCompleted(trackId)
        }
    }

    fun selectStory(story: AnimatedStory, autoPlay: Boolean = false) {
        val sameStory = _state.value.activeStory?.id == story.id
        if (sameStory && !autoPlay) return

        stopPlaybackInternal(clearStory = false)
        _state.update {
            it.copy(
                activeStory = story,
                currentSceneIndex = 0,
                isPlaying = false,
                isPaused = false,
                isCompleted = false,
                sceneProgressFraction = 0f,
                errorMessage = null
            )
        }
        if (autoPlay) {
            play(story, startSceneIndex = 0)
        }
    }

    fun play(story: AnimatedStory? = _state.value.activeStory, startSceneIndex: Int = _state.value.currentSceneIndex) {
        val target = story ?: return
        if (target.scenes.isEmpty()) {
            _state.update { it.copy(errorMessage = "ఈ దృశ్య కథకు దృశ్యాలు అందుబాటులో లేవు.") }
            return
        }

        val safeIdx = startSceneIndex.coerceIn(0, target.scenes.lastIndex)
        val sessionToken = ++activeSessionToken
        sceneProgressJob?.cancel()

        val sentences = buildVisualStorySentences(target)
        val trackId = "drushya_${target.id}"
        activeVisualTrackId = trackId

        val track = AudioPlaybackTrack(
            id = trackId,
            itemType = "drushya_katha",
            titleTelugu = target.titleTelugu,
            subtitleTelugu = "దృశ్య కథ • ${target.categoryTelugu}",
            sentences = sentences,
            imageRes = target.imageRes,
            storyId = target.id,
            episodeId = "scene_${safeIdx + 1}",
            episodeNumber = safeIdx + 1,
            language = AppLanguage.TELUGU,
            playTanpuraDrone = false
        )

        _state.update {
            it.copy(
                activeStory = target,
                currentSceneIndex = safeIdx,
                isPlaying = true,
                isPaused = false,
                isCompleted = false,
                sceneProgressFraction = 0f,
                errorMessage = null
            )
        }

        // Start narration through GlobalAudioController (automatically stops any running song/story)
        globalAudioController.playVisualStoryNarration(track, safeIdx)

        // Start mood-matched soft BGM and temple bell SFX
        val cur = _state.value
        if (cur.bgmEnabled) {
            soundEffects.startBackgroundMusic(SongLibrary.resolveBgmResForMood(target.moodTypeForScene(safeIdx)), volume = 0.17f)
        } else {
            soundEffects.stopBackgroundMusic()
        }
        if (cur.sfxEnabled && safeIdx == 0) {
            soundEffects.playTempleBell(volume = 0.42f)
        }

        startVisualFallbackProgressTimer(sessionToken, target, safeIdx)
    }

    fun pause() {
        if (!_state.value.isPlaying) return
        activeSessionToken++
        sceneProgressJob?.cancel()
        globalAudioController.storyNarrationService.pause()
        soundEffects.pauseBackgroundMusic()
        _state.update { it.copy(isPlaying = false, isPaused = true) }
    }

    fun resume() {
        val cur = _state.value
        val story = cur.activeStory ?: return
        if (cur.isCompleted) {
            replay()
            return
        }
        val narrationTrack = globalAudioController.storyNarrationService.state.value.currentTrack
        if (cur.isPaused && narrationTrack?.id == activeVisualTrackId) {
            val sessionToken = ++activeSessionToken
            globalAudioController.storyNarrationService.resume()
            if (cur.bgmEnabled) {
                soundEffects.startBackgroundMusic(SongLibrary.resolveBgmResForMood(story.moodTypeForScene(cur.currentSceneIndex)), volume = 0.17f)
            }
            _state.update { it.copy(isPlaying = true, isPaused = false) }
            startVisualFallbackProgressTimer(sessionToken, story, cur.currentSceneIndex)
        } else {
            play(story, cur.currentSceneIndex)
        }
    }

    fun togglePlayPause() {
        val cur = _state.value
        when {
            cur.isPlaying -> pause()
            cur.isPaused -> resume()
            else -> play(cur.activeStory, if (cur.isCompleted) 0 else cur.currentSceneIndex)
        }
    }

    fun replay() {
        val story = _state.value.activeStory ?: return
        play(story, startSceneIndex = 0)
    }

    fun selectScene(index: Int) {
        val cur = _state.value
        val story = cur.activeStory ?: return
        if (story.scenes.isEmpty()) return
        val safeIdx = index.coerceIn(0, story.scenes.lastIndex)
        _state.update {
            it.copy(
                currentSceneIndex = safeIdx,
                isCompleted = false,
                sceneProgressFraction = 0f
            )
        }
        if (cur.sfxEnabled) {
            soundEffects.playSceneChime(volume = 0.30f)
        }
        if (cur.isPlaying) {
            if (cur.bgmEnabled) {
                soundEffects.startBackgroundMusic(SongLibrary.resolveBgmResForMood(story.moodTypeForScene(safeIdx)), volume = 0.17f)
            }
            if (globalAudioController.storyNarrationService.state.value.currentTrack?.id == activeVisualTrackId) {
                globalAudioController.storyNarrationService.seekToSentence(safeIdx)
                val sessionToken = ++activeSessionToken
                startVisualFallbackProgressTimer(sessionToken, story, safeIdx)
            } else {
                play(story, safeIdx)
            }
        }
    }

    fun nextScene() {
        val cur = _state.value
        val story = cur.activeStory ?: return
        if (cur.currentSceneIndex < story.scenes.lastIndex) {
            selectScene(cur.currentSceneIndex + 1)
        }
    }

    fun previousScene() {
        val cur = _state.value
        if (cur.currentSceneIndex > 0) {
            selectScene(cur.currentSceneIndex - 1)
        }
    }

    fun toggleBgm() {
        val next = !_state.value.bgmEnabled
        _state.update { it.copy(bgmEnabled = next) }
        val story = _state.value.activeStory
        if (next && _state.value.isPlaying && story != null) {
            soundEffects.startBackgroundMusic(SongLibrary.resolveBgmResForMood(story.moodTypeForScene(_state.value.currentSceneIndex)), volume = 0.17f)
        } else {
            soundEffects.stopBackgroundMusic()
        }
    }

    fun toggleSfx() {
        val next = !_state.value.sfxEnabled
        _state.update { it.copy(sfxEnabled = next) }
        if (next) {
            soundEffects.playSceneChime(volume = 0.30f)
        } else {
            soundEffects.stopSfx()
        }
    }

    fun toggleFullScreen() {
        _state.update { it.copy(isFullScreen = !it.isFullScreen) }
    }

    fun setFullScreen(fullScreen: Boolean) {
        _state.update { it.copy(isFullScreen = fullScreen) }
    }

    fun stop() {
        stopPlaybackInternal(clearStory = false)
        if (globalAudioController.storyNarrationService.state.value.currentTrack?.id == activeVisualTrackId) {
            globalAudioController.storyNarrationService.stop()
        }
        activeVisualTrackId = null
    }

    internal fun onExternalAudioTookOwnership() {
        activeSessionToken++
        sceneProgressJob?.cancel()
        soundEffects.stopBackgroundMusic()
        _state.update { it.copy(isPlaying = false, isPaused = false, sceneProgressFraction = 0f) }
    }

    private fun stopPlaybackInternal(clearStory: Boolean) {
        activeSessionToken++
        sceneProgressJob?.cancel()
        sceneProgressJob = null
        soundEffects.stopBackgroundMusic()
        soundEffects.stopSfx()
        _state.update {
            it.copy(
                activeStory = if (clearStory) null else it.activeStory,
                isPlaying = false,
                isPaused = false,
                sceneProgressFraction = 0f
            )
        }
    }

    private fun handleNarrationSentenceChanged(trackId: String, sentenceIdx: Int) {
        if (trackId != activeVisualTrackId) return
        val cur = _state.value
        val story = cur.activeStory ?: return
        val clampedScene = sentenceIdx.coerceIn(0, story.scenes.lastIndex.coerceAtLeast(0))
        if (clampedScene != cur.currentSceneIndex) {
            if (cur.sfxEnabled) {
                soundEffects.playSceneChime(volume = 0.30f)
            }
            if (cur.bgmEnabled && cur.isPlaying) {
                soundEffects.startBackgroundMusic(SongLibrary.resolveBgmResForMood(story.moodTypeForScene(clampedScene)), volume = 0.17f)
            }
            _state.update {
                it.copy(
                    currentSceneIndex = clampedScene,
                    sceneProgressFraction = 0f
                )
            }
            val sessionToken = ++activeSessionToken
            startVisualFallbackProgressTimer(sessionToken, story, clampedScene)
        }
    }

    private fun handleNarrationCompleted(trackId: String) {
        if (trackId != activeVisualTrackId) return
        activeSessionToken++
        sceneProgressJob?.cancel()
        soundEffects.stopBackgroundMusic()
        if (_state.value.sfxEnabled) {
            soundEffects.playTempleBell(volume = 0.40f)
        }
        val lastIdx = (_state.value.activeStory?.scenes?.lastIndex ?: 0).coerceAtLeast(0)
        _state.update {
            it.copy(
                currentSceneIndex = lastIdx,
                isPlaying = false,
                isPaused = false,
                isCompleted = true,
                sceneProgressFraction = 1f
            )
        }
    }

    /**
     * Smoothly animates the per-scene progress indicator AND provides a graceful fallback timer
     * so visual stories advance smoothly from start to finish even on emulators where Android TTS
     * callbacks do not fire.
     */
    private fun startVisualFallbackProgressTimer(
        sessionToken: Long,
        story: AnimatedStory,
        sceneIndex: Int
    ) {
        sceneProgressJob?.cancel()
        val scene = story.scenes.getOrNull(sceneIndex) ?: return
        val estimatedDurationMs = ((scene.narrationTelugu.length / 11.5f) * 1000f)
            .toLong()
            .coerceIn(4_500L, 16_000L)

        sceneProgressJob = scope.launch {
            val startTime = System.currentTimeMillis()
            while (isActive && sessionToken == activeSessionToken && _state.value.isPlaying) {
                val elapsed = System.currentTimeMillis() - startTime
                val fraction = (elapsed.toFloat() / estimatedDurationMs.toFloat()).coerceIn(0f, 1f)
                _state.update { it.copy(sceneProgressFraction = fraction) }

                // If TTS engine is not actively speaking (e.g., headless emulator without TTS binder),
                // advance cleanly at the end of the scene's estimated reading duration.
                val ttsState = globalAudioController.storyNarrationService.state.value
                val ttsActivelyDriving = ttsState.isEngineReady &&
                    ttsState.isPlaying &&
                    ttsState.currentTrack?.id == activeVisualTrackId &&
                    ttsState.errorMessage == null

                if (elapsed >= estimatedDurationMs && !ttsActivelyDriving) {
                    if (sceneIndex < story.scenes.lastIndex) {
                        selectScene(sceneIndex + 1)
                    } else {
                        handleNarrationCompleted(activeVisualTrackId ?: return@launch)
                    }
                    break
                }
                delay(180L)
            }
        }
    }

    private fun buildVisualStorySentences(story: AnimatedStory): List<String> {
        val sceneLines = story.scenes.mapIndexed { idx, scene ->
            if (idx == story.scenes.lastIndex && story.moralTelugu.isNotBlank()) {
                "${scene.titleTelugu}. ${scene.narrationTelugu} నీతి: ${story.moralTelugu}"
            } else {
                "${scene.titleTelugu}. ${scene.narrationTelugu}"
            }
        }
        return sceneLines.ifEmpty { listOf(story.titleTelugu) }
    }

    fun release() {
        stopPlaybackInternal(clearStory = true)
        scope.cancel()
    }
}
