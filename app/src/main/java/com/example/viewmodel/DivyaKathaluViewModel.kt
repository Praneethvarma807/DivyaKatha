package com.example.viewmodel

import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DevotionalRepository
import com.example.data.local.AudioProgressEntity
import com.example.data.local.BookmarkEntity
import com.example.data.local.DivyaKathaluDatabase
import com.example.data.local.DownloadedStoryEntity
import com.example.data.local.FavoriteEntity
import com.example.data.local.MantraSessionEntity
import com.example.data.local.PlaylistEntity
import com.example.data.local.PrayerJournalEntryEntity
import com.example.data.local.QuizAttemptEntity
import com.example.data.local.ReadingProgressEntity
import com.example.data.local.SearchHistoryEntity
import com.example.data.local.UserSettingsEntity
import com.example.data.local.VrathamRecordEntity
import com.example.model.AiChatMessage
import com.example.model.AppLanguage
import com.example.model.AppRoute
import com.example.model.AudioPlaybackTrack
import com.example.model.BottomNavTab
import com.example.model.DevotionalSong
import com.example.model.MantraItem
import com.example.model.PanchangamCity
import com.example.model.PanchangamData
import com.example.model.Story
import com.example.model.StoryEpisode
import com.example.service.AppStrings
import com.example.service.BhaktiAiRepository
import com.example.service.LanguageService
import com.example.service.MusicPlaybackService
import com.example.service.MusicPlayerState
import com.example.service.SampleBhaktiAiRepository
import com.example.service.StoryAudioMode
import com.example.service.StoryNarrationService
import com.example.service.StoryNarrationState
import com.example.service.TeluguPanchangamEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class JapamalaUiState(
    val selectedMantraIndex: Int = 0,
    val useCustomMantra: Boolean = false,
    val currentBeadCount: Int = 0,
    val completedMalasToday: Int = 0,
    val totalBeadsToday: Int = 0,
    val chantAudioEnabled: Boolean = true
)

data class AiAssistantUiState(
    val messages: List<AiChatMessage> = listOf(
        AiChatMessage(
            id = "welcome_msg",
            isUser = false,
            textTelugu = "నమస్కారం! నేను దివ్య భక్తి సహాయకుడిని. రామాయణం, భాగవతం, భగవద్గీత, హనుమాన్ చరిత్ర లేదా ధర్మ సందేహాలను తెలుగులో అడగండి.",
            timestampMillis = System.currentTimeMillis(),
            isSampleResponse = true
        )
    ),
    val isLoading: Boolean = false,
    val statusNoticeTelugu: String = ""
)

class DivyaKathaluViewModel(application: Application) : AndroidViewModel(application) {

    private val database = DivyaKathaluDatabase.getInstance(application)
    val repository = DevotionalRepository(database.devotionalDao())
    private val aiRepository: BhaktiAiRepository = SampleBhaktiAiRepository()

    // Strictly separated Engine 1: Real Music Playback (MediaPlayer only — NEVER calls TTS)
    val musicService: MusicPlaybackService = MusicPlaybackService(
        context = application,
        onWillStartPlayback = {
            // Mutual exclusion: pause story narration whenever real music starts
            if (storyNarrationService.state.value.isPlaying) {
                storyNarrationService.pause()
            }
        },
        onProgressPersist = { song, posMs, durMs ->
            viewModelScope.launch {
                repository.saveAudioProgress(
                    trackId = "music_${song.id}",
                    itemType = "music",
                    titleTelugu = song.titleTelugu,
                    subtitleTelugu = song.artistOrComposerTelugu,
                    storyId = null,
                    episodeId = null,
                    sentenceIndex = 0,
                    totalSentences = 1,
                    positionMs = posMs,
                    durationMs = durMs,
                    playbackSpeed = 1.0f
                )
            }
        }
    )

    // Strictly separated Engine 2: Story Narration (Recorded audio or Language-matched TTS)
    val storyNarrationService: StoryNarrationService = StoryNarrationService(
        context = application,
        onWillStartPlayback = {
            // Mutual exclusion: pause music whenever story narration starts
            if (musicService.state.value.isPlaying) {
                musicService.pause()
            }
        },
        onProgressPersist = { track, sentenceIdx, posMs, durMs, speed ->
            viewModelScope.launch {
                val type = if (storyNarrationService.state.value.audioMode == StoryAudioMode.RECORDED_AUDIO) {
                    "story_audio"
                } else {
                    "story_tts"
                }
                repository.saveAudioProgress(
                    trackId = track.id,
                    itemType = type,
                    titleTelugu = track.titleTelugu,
                    subtitleTelugu = track.subtitleTelugu,
                    storyId = track.storyId,
                    episodeId = track.episodeId,
                    sentenceIndex = sentenceIdx,
                    totalSentences = track.sentences.size.coerceAtLeast(1),
                    positionMs = posMs,
                    durationMs = durMs,
                    playbackSpeed = speed
                )
            }
        },
        onTrackCompletedAutoNext = { completedTrack ->
            handleAutoNextStoryEpisode(completedTrack)
        }
    )

    // Convenience alias strictly for story/mantra narration callers (never used for songs)
    val ttsEngine: StoryNarrationService
        get() = storyNarrationService

    val musicState: StateFlow<MusicPlayerState> = musicService.state
    val storyNarrationState: StateFlow<StoryNarrationState> = storyNarrationService.state
    val ttsState: StateFlow<StoryNarrationState> = storyNarrationService.state

    // Navigation Backstack (opens directly to Home — zero authentication)
    private val _backStack = MutableStateFlow<List<AppRoute>>(listOf(AppRoute.Home))
    val backStack: StateFlow<List<AppRoute>> = _backStack.asStateFlow()

    val currentRoute: AppRoute
        get() = _backStack.value.lastOrNull() ?: AppRoute.Home

    private val _isSplashVisible = MutableStateFlow(true)
    val isSplashVisible: StateFlow<Boolean> = _isSplashVisible.asStateFlow()

    private val _isFullScreenStoryPlayerOpen = MutableStateFlow(false)
    val isFullScreenStoryPlayerOpen: StateFlow<Boolean> = _isFullScreenStoryPlayerOpen.asStateFlow()

    private val _isFullScreenMusicPlayerOpen = MutableStateFlow(false)
    val isFullScreenMusicPlayerOpen: StateFlow<Boolean> = _isFullScreenMusicPlayerOpen.asStateFlow()

    // Reactive Room Persistence Flows
    val favorites: StateFlow<List<FavoriteEntity>> = repository.favorites
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val bookmarks: StateFlow<List<BookmarkEntity>> = repository.bookmarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val readingProgress: StateFlow<List<ReadingProgressEntity>> = repository.readingProgress
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val audioProgress: StateFlow<List<AudioProgressEntity>> = repository.audioProgress
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val mantraSessions: StateFlow<List<MantraSessionEntity>> = repository.mantraSessions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val quizAttempts: StateFlow<List<QuizAttemptEntity>> = repository.quizAttempts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val downloadedStories: StateFlow<List<DownloadedStoryEntity>> = repository.downloadedStories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val playlists: StateFlow<List<PlaylistEntity>> = repository.playlists
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val searchHistory: StateFlow<List<SearchHistoryEntity>> = repository.searchHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val userSettings: StateFlow<UserSettingsEntity> = repository.userSettings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UserSettingsEntity())

    val prayerJournalEntries: StateFlow<List<PrayerJournalEntryEntity>> = repository.prayerJournalEntries
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val vrathams: StateFlow<List<VrathamRecordEntity>> = repository.vrathams
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    // Application UI language (never interrupts or resets active story narration)
    val selectedLanguage: StateFlow<AppLanguage> = userSettings
        .map { AppLanguage.fromCode(it.selectedLanguageCode) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AppLanguage.TELUGU)

    // Dedicated Story Narration language (strictly separated from App UI language)
    val narrationLanguage: StateFlow<AppLanguage> = userSettings
        .map { AppLanguage.fromCode(it.narrationLanguageCode) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AppLanguage.TELUGU)

    val appStrings: StateFlow<AppStrings> = selectedLanguage
        .map { LanguageService.stringsFor(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), LanguageService.stringsFor(AppLanguage.TELUGU))

    // Panchangam state
    private val _selectedDateMillis = MutableStateFlow(System.currentTimeMillis())
    val selectedDateMillis: StateFlow<Long> = _selectedDateMillis.asStateFlow()

    private val _selectedCity = MutableStateFlow(TeluguPanchangamEngine.supportedCities.first())
    val selectedCity: StateFlow<PanchangamCity> = _selectedCity.asStateFlow()

    private val _panchangam = MutableStateFlow(
        TeluguPanchangamEngine.calculate(System.currentTimeMillis(), TeluguPanchangamEngine.supportedCities.first())
    )
    val panchangam: StateFlow<PanchangamData> = _panchangam.asStateFlow()

    // Japamala state
    private val _japamalaState = MutableStateFlow(JapamalaUiState())
    val japamalaState: StateFlow<JapamalaUiState> = _japamalaState.asStateFlow()

    // AI Bhakti Assistant state
    private val _aiState = MutableStateFlow(
        AiAssistantUiState(statusNoticeTelugu = aiRepository.statusNoticeTelugu)
    )
    val aiState: StateFlow<AiAssistantUiState> = _aiState.asStateFlow()

    private var audioPrefsRestored = false

    init {
        viewModelScope.launch {
            repository.userSettings.collect { settings ->
                val city = TeluguPanchangamEngine.supportedCities.find { it.id == settings.selectedCityId }
                    ?: TeluguPanchangamEngine.supportedCities.first()
                if (city.id != _selectedCity.value.id) {
                    _selectedCity.value = city
                    recalculatePanchangam()
                }
                if (!audioPrefsRestored) {
                    audioPrefsRestored = true
                    storyNarrationService.setPlaybackSpeed(settings.ttsSpeed)
                    storyNarrationService.setVoiceGender(settings.ttsVoiceGender)
                }
            }
        }
    }

    fun dismissSplash() {
        _isSplashVisible.value = false
    }

    fun selectLanguage(language: AppLanguage) {
        viewModelScope.launch {
            repository.updateSelectedLanguage(userSettings.value, language)
        }
    }

    fun selectNarrationLanguage(language: AppLanguage) {
        viewModelScope.launch {
            repository.updateNarrationLanguage(userSettings.value, language)
        }
    }

    fun setNarrationSpeed(speed: Float) {
        storyNarrationService.setPlaybackSpeed(speed)
        updateSettings { it.copy(ttsSpeed = speed.coerceIn(0.75f, 2.0f)) }
    }

    fun setNarrationVoiceGender(gender: String) {
        storyNarrationService.setVoiceGender(gender)
        updateSettings { it.copy(ttsVoiceGender = gender) }
    }

    fun setNarrationVolume(volume: Float) {
        storyNarrationService.setVolume(volume)
    }

    fun navigateTo(route: AppRoute) {
        _backStack.update { stack ->
            if (stack.lastOrNull() == route) stack else stack + route
        }
    }

    fun selectBottomTab(tab: BottomNavTab) {
        val target = when (tab) {
            BottomNavTab.HOME -> AppRoute.Home
            BottomNavTab.STORIES -> AppRoute.Stories()
            BottomNavTab.SONGS -> AppRoute.Songs
            BottomNavTab.SEARCH -> AppRoute.Search
            BottomNavTab.FAVORITES -> AppRoute.Favorites
        }
        _backStack.value = listOf(target)
    }

    fun navigateBack(): Boolean {
        if (_isFullScreenMusicPlayerOpen.value) {
            _isFullScreenMusicPlayerOpen.value = false
            return true
        }
        if (_isFullScreenStoryPlayerOpen.value) {
            _isFullScreenStoryPlayerOpen.value = false
            return true
        }
        val current = _backStack.value
        if (current.size > 1) {
            _backStack.value = current.dropLast(1)
            return true
        }
        if (current.firstOrNull() != AppRoute.Home) {
            _backStack.value = listOf(AppRoute.Home)
            return true
        }
        return false
    }

    fun openFullScreenStoryPlayer(open: Boolean) {
        if (open) _isFullScreenMusicPlayerOpen.value = false
        _isFullScreenStoryPlayerOpen.value = open
    }

    fun openFullScreenMusicPlayer(open: Boolean) {
        if (open) _isFullScreenStoryPlayerOpen.value = false
        _isFullScreenMusicPlayerOpen.value = open
    }

    fun openFullScreenPlayer(open: Boolean) = openFullScreenStoryPlayer(open)

    // --- Story Narration (Engine 2) ---
    fun playStoryEpisode(
        story: Story,
        episode: StoryEpisode,
        startSentenceIndex: Int = 0,
        startPositionMs: Long = 0L,
        narrationLanguage: AppLanguage = this.narrationLanguage.value
    ) {
        val useEnglish = narrationLanguage == AppLanguage.ENGLISH && episode.paragraphsEnglish.isNotEmpty()
        val effectiveLanguage = if (useEnglish) AppLanguage.ENGLISH else AppLanguage.TELUGU
        val title = if (useEnglish && episode.titleEnglish.isNotBlank()) episode.titleEnglish else episode.titleTelugu
        val storyTitle = if (useEnglish && story.titleEnglish.isNotBlank()) story.titleEnglish else story.titleTelugu
        val bodyParagraphs = if (useEnglish) episode.paragraphsEnglish else episode.paragraphsTelugu
        val moral = if (useEnglish && episode.moralEnglish.isNotBlank()) episode.moralEnglish else episode.moralTelugu

        val sentences = buildList {
            add("$storyTitle. $title.")
            addAll(bodyParagraphs)
            if (moral.isNotBlank()) add(moral)
        }
        val track = AudioPlaybackTrack(
            id = "episode_${story.id}_${episode.id}",
            itemType = "story",
            titleTelugu = title,
            subtitleTelugu = storyTitle,
            sentences = sentences,
            imageRes = story.imageRes,
            storyId = story.id,
            episodeId = episode.id,
            episodeNumber = episode.episodeNumber,
            language = effectiveLanguage,
            recordedAudioUrl = episode.audioUrl,
            playTanpuraDrone = false
        )
        storyNarrationService.playTrack(track, startSentenceIndex, startPositionMs)
    }

    fun playAdjacentStoryEpisode(delta: Int) {
        val cur = storyNarrationService.state.value.currentTrack ?: return
        val story = cur.storyId?.let { repository.getStoryById(it) } ?: return
        val allEps = story.chapters.flatMap { it.episodes }
        val idx = allEps.indexOfFirst { it.id == cur.episodeId }
        val targetIdx = idx + delta
        if (idx >= 0 && targetIdx in allEps.indices) {
            playStoryEpisode(story, allEps[targetIdx], 0, 0L)
        }
    }

    // --- Real Devotional Music Playback (Engine 1 — NEVER calls TTS) ---
    fun playDevotionalSong(
        song: DevotionalSong,
        queue: List<DevotionalSong> = repository.songs,
        startPositionMs: Long = 0L
    ) {
        musicService.playSong(song, queue, startPositionMs)
    }

    fun playPlaylist(playlist: PlaylistEntity, shuffle: Boolean = false) {
        val songIds = playlist.songIdsCsv.split(",").filter { it.isNotBlank() }
        val songs = songIds.mapNotNull { repository.getSongById(it) }
        if (songs.isEmpty()) return
        if (shuffle != musicService.state.value.shuffleEnabled) {
            musicService.toggleShuffle()
        }
        val firstSong = if (shuffle) songs.random() else songs.first()
        musicService.playSong(firstSong, songs, 0L)
        openFullScreenMusicPlayer(true)
    }

    fun attachLocalAudioToSong(song: DevotionalSong, uriString: String) {
        musicService.attachLocalAudioUri(song.id, uriString)
        musicService.playSong(song, repository.songs, 0L)
    }

    fun playResumeAudioProgress(progress: AudioProgressEntity) {
        when (progress.itemType) {
            "music", "song" -> {
                val songId = progress.trackId.removePrefix("music_").removePrefix("song_")
                val song = repository.getSongById(songId) ?: return
                playDevotionalSong(song, repository.songs, progress.positionMs)
                openFullScreenMusicPlayer(true)
            }
            else -> {
                if (progress.storyId != null && progress.episodeId != null) {
                    val story = repository.getStoryById(progress.storyId) ?: return
                    val ep = story.chapters.flatMap { it.episodes }.find { it.id == progress.episodeId } ?: return
                    storyNarrationService.setPlaybackSpeed(progress.playbackSpeed)
                    playStoryEpisode(story, ep, progress.sentenceIndex.coerceAtLeast(0), progress.positionMs)
                    openFullScreenStoryPlayer(true)
                }
            }
        }
    }

    private fun handleAutoNextStoryEpisode(completed: AudioPlaybackTrack) {
        val story = completed.storyId?.let { repository.getStoryById(it) } ?: return
        val allEps = story.chapters.flatMap { it.episodes }
        val idx = allEps.indexOfFirst { it.id == completed.episodeId }
        if (idx >= 0 && idx + 1 < allEps.size) {
            playStoryEpisode(story, allEps[idx + 1], 0, 0L)
        }
    }

    fun createInstallTeluguVoiceIntent(): Intent = storyNarrationService.createInstallVoiceIntent()

    // Favorites (Stories, Episodes, Songs, Slokas, Wallpapers)
    fun toggleFavorite(
        itemId: String,
        itemType: String,
        titleTelugu: String,
        subtitleTelugu: String,
        parentStoryId: String? = null
    ) {
        val isFav = favorites.value.any { it.itemId == itemId }
        viewModelScope.launch {
            repository.toggleFavorite(itemId, itemType, titleTelugu, subtitleTelugu, isFav, parentStoryId)
        }
    }

    fun toggleBookmark(story: Story, chapterId: String, episode: StoryEpisode) {
        val key = "${story.id}:${episode.id}"
        val isBookmarked = bookmarks.value.any { it.id == key }
        viewModelScope.launch {
            repository.toggleBookmark(story.id, chapterId, episode.id, story.titleTelugu, episode.titleTelugu, isBookmarked)
        }
    }

    fun markEpisodeRead(story: Story, chapterId: String, episode: StoryEpisode) {
        val allEps = story.chapters.flatMap { it.episodes }
        val idx = allEps.indexOfFirst { it.id == episode.id }.coerceAtLeast(0)
        val pct = ((idx + 1).toFloat() / allEps.size.coerceAtLeast(1).toFloat()).coerceIn(0.05f, 1f)
        viewModelScope.launch {
            repository.saveReadingProgress(story.id, chapterId, episode.id, story.titleTelugu, episode.titleTelugu, pct)
            touchActiveStreak(isChanting = false)
        }
    }

    fun toggleDownloadStory(story: Story) {
        val isDownloaded = downloadedStories.value.any { it.storyId == story.id }
        viewModelScope.launch {
            repository.toggleDownloadStory(story, isDownloaded)
        }
    }

    fun deleteDownload(storyId: String) {
        viewModelScope.launch { repository.deleteDownload(storyId) }
    }

    fun clearAllDownloads() {
        viewModelScope.launch { repository.clearAllDownloads() }
    }

    // Full Playlists CRUD (Create, Rename, Add, Remove, Reorder, Delete)
    fun createPlaylist(nameTelugu: String, initialSongId: String? = null) {
        if (nameTelugu.isBlank()) return
        viewModelScope.launch {
            repository.createPlaylist(nameTelugu, listOfNotNull(initialSongId))
        }
    }

    fun renamePlaylist(playlist: PlaylistEntity, newName: String) {
        viewModelScope.launch { repository.renamePlaylist(playlist, newName) }
    }

    fun addSongToPlaylist(playlist: PlaylistEntity, songId: String) {
        viewModelScope.launch { repository.addSongToPlaylist(playlist, songId) }
    }

    fun removeSongFromPlaylist(playlist: PlaylistEntity, songId: String) {
        viewModelScope.launch { repository.removeSongFromPlaylist(playlist, songId) }
    }

    fun reorderSongInPlaylist(playlist: PlaylistEntity, fromIndex: Int, toIndex: Int) {
        viewModelScope.launch { repository.reorderSongInPlaylist(playlist, fromIndex, toIndex) }
    }

    fun deletePlaylist(playlistId: Long) {
        viewModelScope.launch { repository.deletePlaylist(playlistId) }
    }

    // Mantra Japamala
    fun selectMantra(index: Int) {
        val safeIdx = index.coerceIn(0, repository.mantras.lastIndex)
        _japamalaState.update { it.copy(selectedMantraIndex = safeIdx, useCustomMantra = false, currentBeadCount = 0) }
    }

    fun selectCustomMantraMode(enabled: Boolean) {
        _japamalaState.update { it.copy(useCustomMantra = enabled, currentBeadCount = 0) }
    }

    fun updateCustomMantra(text: String) {
        val trimmed = text.trim()
        updateSettings { it.copy(customMantraText = trimmed) }
        if (trimmed.isNotEmpty()) {
            _japamalaState.update { it.copy(useCustomMantra = true) }
        }
    }

    fun updateDailyMantraGoal(goal: Int) {
        val clamped = goal.coerceIn(108, 10800)
        updateSettings { it.copy(dailyMantraGoal = clamped) }
    }

    fun toggleJapamalaAudio() {
        _japamalaState.update { it.copy(chantAudioEnabled = !it.chantAudioEnabled) }
    }

    fun decrementJapamalaBead() {
        _japamalaState.update { cur ->
            if (cur.currentBeadCount > 0) {
                cur.copy(
                    currentBeadCount = cur.currentBeadCount - 1,
                    totalBeadsToday = (cur.totalBeadsToday - 1).coerceAtLeast(0)
                )
            } else {
                cur
            }
        }
    }

    fun incrementJapamalaBead(): Boolean {
        val curState = _japamalaState.value
        val customText = userSettings.value.customMantraText.trim()
        val usingCustom = curState.useCustomMantra && customText.isNotEmpty()
        val mantra: MantraItem = repository.mantras[curState.selectedMantraIndex]
        val spokenText = if (usingCustom) customText else mantra.mantraTextTelugu
        val mantraId = if (usingCustom) "custom_mantra" else mantra.id
        val mantraLabel = if (usingCustom) "స్వీయ మంత్రం" else mantra.nameTelugu

        if (curState.chantAudioEnabled) {
            storyNarrationService.speakSingleMantra(spokenText)
        }
        var malaJustCompleted = false
        _japamalaState.update { cur ->
            val nextCount = cur.currentBeadCount + 1
            if (nextCount >= 108) {
                malaJustCompleted = true
                cur.copy(
                    currentBeadCount = 0,
                    completedMalasToday = cur.completedMalasToday + 1,
                    totalBeadsToday = cur.totalBeadsToday + 1
                )
            } else {
                cur.copy(
                    currentBeadCount = nextCount,
                    totalBeadsToday = cur.totalBeadsToday + 1
                )
            }
        }

        if (malaJustCompleted) {
            val todayKey = todayDateKey()
            viewModelScope.launch {
                repository.recordMantraSession(
                    mantraId = mantraId,
                    mantraNameTelugu = mantraLabel,
                    beadCount = 108,
                    completedMalas = 1,
                    dateKey = todayKey
                )
                touchActiveStreak(isChanting = true)
            }
        }
        return malaJustCompleted
    }

    fun savePartialMantraSessionAndReset() {
        val cur = _japamalaState.value
        val customText = userSettings.value.customMantraText.trim()
        val usingCustom = cur.useCustomMantra && customText.isNotEmpty()
        val mantra = repository.mantras[cur.selectedMantraIndex]
        if (cur.currentBeadCount > 0) {
            viewModelScope.launch {
                repository.recordMantraSession(
                    mantraId = if (usingCustom) "custom_mantra" else mantra.id,
                    mantraNameTelugu = if (usingCustom) "స్వీయ మంత్రం" else mantra.nameTelugu,
                    beadCount = cur.currentBeadCount,
                    completedMalas = 0,
                    dateKey = todayDateKey()
                )
                touchActiveStreak(isChanting = true)
            }
        }
        _japamalaState.update { it.copy(currentBeadCount = 0) }
    }

    // Panchangam controls
    fun selectPanchangamCity(city: PanchangamCity) {
        _selectedCity.value = city
        recalculatePanchangam()
        updateSettings { it.copy(selectedCityId = city.id) }
    }

    fun shiftPanchangamDays(deltaDays: Int) {
        _selectedDateMillis.update { it + deltaDays * 24L * 60L * 60L * 1000L }
        recalculatePanchangam()
    }

    fun resetPanchangamToToday() {
        _selectedDateMillis.value = System.currentTimeMillis()
        recalculatePanchangam()
    }

    private fun recalculatePanchangam() {
        _panchangam.value = TeluguPanchangamEngine.calculate(_selectedDateMillis.value, _selectedCity.value)
    }

    // AI Bhakti Assistant
    fun askBhaktiAssistant(questionText: String, speakReply: Boolean = false) {
        val trimmed = questionText.trim()
        if (trimmed.isEmpty() || _aiState.value.isLoading) return

        val userMsg = AiChatMessage(
            id = "u_${System.currentTimeMillis()}",
            isUser = true,
            textTelugu = trimmed,
            timestampMillis = System.currentTimeMillis()
        )
        _aiState.update { it.copy(messages = it.messages + userMsg, isLoading = true) }

        viewModelScope.launch {
            val result = aiRepository.askQuestionTelugu(trimmed)
            val botMsg = AiChatMessage(
                id = "a_${System.currentTimeMillis()}",
                isUser = false,
                textTelugu = result.answerTelugu,
                timestampMillis = System.currentTimeMillis(),
                isSampleResponse = result.isSampleResponse
            )
            _aiState.update { it.copy(messages = it.messages + botMsg, isLoading = false) }
            if (speakReply) {
                storyNarrationService.speakSingleMantra(result.answerTelugu.replace("[నమూనా సమాధానం — Sample Response]", ""))
            }
        }
    }

    // Quiz
    fun recordQuizResult(quizId: String, quizTitle: String, score: Int, total: Int) {
        viewModelScope.launch {
            repository.recordQuizAttempt(quizId, quizTitle, score, total)
        }
    }

    // Search history
    fun recordSearchQuery(query: String) {
        viewModelScope.launch { repository.saveSearchQuery(query) }
    }

    fun clearSearchHistory() {
        viewModelScope.launch { repository.clearSearchHistory() }
    }

    fun clearListeningAndReadingHistory() {
        viewModelScope.launch {
            repository.clearReadingProgress()
            repository.clearAudioProgress()
        }
    }

    // Prayer Journal CRUD
    fun savePrayerJournalEntry(
        id: Long = 0,
        title: String,
        body: String,
        moodTag: String = "భక్తి",
        existingCreatedAt: Long? = null
    ) {
        val cleanTitle = title.trim()
        val cleanBody = body.trim()
        if (cleanTitle.isEmpty() && cleanBody.isEmpty()) return
        val now = System.currentTimeMillis()
        viewModelScope.launch {
            repository.savePrayerJournalEntry(
                PrayerJournalEntryEntity(
                    id = id,
                    title = cleanTitle.ifEmpty { "ప్రార్థన నోట్" },
                    body = cleanBody,
                    moodTag = moodTag.ifBlank { "భక్తి" },
                    createdAt = existingCreatedAt ?: now,
                    updatedAt = now
                )
            )
        }
    }

    fun deletePrayerJournalEntry(id: Long) {
        viewModelScope.launch { repository.deletePrayerJournalEntry(id) }
    }

    // Vratham Tracker CRUD
    fun addOrUpdateVratham(record: VrathamRecordEntity) {
        if (record.nameTelugu.isBlank()) return
        viewModelScope.launch {
            repository.saveVratham(record)
        }
    }

    fun markVrathamCompleted(record: VrathamRecordEntity) {
        val today = todayDateKey()
        viewModelScope.launch {
            repository.saveVratham(
                record.copy(
                    completedCount = record.completedCount + 1,
                    lastCompletedDateKey = today
                )
            )
        }
    }

    fun toggleVrathamReminder(record: VrathamRecordEntity, enabled: Boolean) {
        viewModelScope.launch {
            repository.saveVratham(record.copy(reminderEnabled = enabled))
        }
    }

    fun deleteVratham(id: Long) {
        viewModelScope.launch { repository.deleteVratham(id) }
    }

    // Settings
    fun updateSettings(transform: (UserSettingsEntity) -> UserSettingsEntity) {
        val updated = transform(userSettings.value)
        viewModelScope.launch {
            repository.saveSettings(updated)
        }
    }

    private suspend fun touchActiveStreak(isChanting: Boolean) {
        val today = todayDateKey()
        val cur = userSettings.value
        if (cur.lastActiveDateKey != today) {
            val updated = cur.copy(
                readingStreakDays = if (!isChanting) cur.readingStreakDays + 1 else cur.readingStreakDays,
                chantingStreakDays = if (isChanting) cur.chantingStreakDays + 1 else cur.chantingStreakDays,
                lastActiveDateKey = today
            )
            repository.saveSettings(updated)
        }
    }

    private fun todayDateKey(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).format(Date())
    }

    override fun onCleared() {
        super.onCleared()
        musicService.release()
        storyNarrationService.release()
    }
}
