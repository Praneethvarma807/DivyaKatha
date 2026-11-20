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
import com.example.data.local.QuizAttemptEntity
import com.example.data.local.ReadingProgressEntity
import com.example.data.local.SearchHistoryEntity
import com.example.data.local.UserSettingsEntity
import com.example.model.AiChatMessage
import com.example.model.AppRoute
import com.example.model.AudioPlaybackTrack
import com.example.model.BottomNavTab
import com.example.model.DevotionalSong
import com.example.model.MantraItem
import com.example.model.PanchangamCity
import com.example.model.PanchangamData
import com.example.model.Story
import com.example.model.StoryEpisode
import com.example.service.BhaktiAiRepository
import com.example.service.SampleBhaktiAiRepository
import com.example.service.TeluguPanchangamEngine
import com.example.service.TeluguTtsEngine
import com.example.service.TtsPlayerState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class JapamalaUiState(
    val selectedMantraIndex: Int = 0,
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

    val ttsEngine: TeluguTtsEngine = TeluguTtsEngine(
        context = application,
        onProgressPersist = { track, sentenceIdx ->
            viewModelScope.launch {
                repository.saveAudioProgress(
                    trackId = track.id,
                    itemType = track.itemType,
                    titleTelugu = track.titleTelugu,
                    subtitleTelugu = track.subtitleTelugu,
                    storyId = track.storyId,
                    episodeId = track.episodeId,
                    sentenceIndex = sentenceIdx,
                    totalSentences = track.sentences.size
                )
            }
        },
        onTrackCompletedAutoNext = { completedTrack ->
            handleAutoNextTrack(completedTrack)
        }
    )

    val ttsState: StateFlow<TtsPlayerState> = ttsEngine.state

    // Navigation Backstack
    private val _backStack = MutableStateFlow<List<AppRoute>>(listOf(AppRoute.Home))
    val backStack: StateFlow<List<AppRoute>> = _backStack.asStateFlow()

    val currentRoute: AppRoute
        get() = _backStack.value.lastOrNull() ?: AppRoute.Home

    private val _isSplashVisible = MutableStateFlow(true)
    val isSplashVisible: StateFlow<Boolean> = _isSplashVisible.asStateFlow()

    private val _isFullScreenPlayerOpen = MutableStateFlow(false)
    val isFullScreenPlayerOpen: StateFlow<Boolean> = _isFullScreenPlayerOpen.asStateFlow()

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

    // Music shuffle state
    private val _musicShuffleEnabled = MutableStateFlow(false)
    val musicShuffleEnabled: StateFlow<Boolean> = _musicShuffleEnabled.asStateFlow()

    init {
        viewModelScope.launch {
            repository.userSettings.collect { settings ->
                val city = TeluguPanchangamEngine.supportedCities.find { it.id == settings.selectedCityId }
                    ?: TeluguPanchangamEngine.supportedCities.first()
                if (city.id != _selectedCity.value.id) {
                    _selectedCity.value = city
                    recalculatePanchangam()
                }
            }
        }
    }

    fun dismissSplash() {
        _isSplashVisible.value = false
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
            BottomNavTab.PANCHANGAM -> AppRoute.Panchangam
            BottomNavTab.PROFILE -> AppRoute.Profile
        }
        _backStack.value = listOf(target)
    }

    fun navigateBack(): Boolean {
        if (_isFullScreenPlayerOpen.value) {
            _isFullScreenPlayerOpen.value = false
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

    fun openFullScreenPlayer(open: Boolean) {
        _isFullScreenPlayerOpen.value = open
    }

    // Audio playback helpers
    fun playStoryEpisode(story: Story, episode: StoryEpisode, startSentenceIndex: Int = 0) {
        val sentences = buildList {
            add("${story.titleTelugu}. ${episode.titleTelugu}.")
            addAll(episode.paragraphsTelugu)
            add("నీతి: ${episode.moralTelugu}")
        }
        val track = AudioPlaybackTrack(
            id = "episode_${story.id}_${episode.id}",
            itemType = "story",
            titleTelugu = episode.titleTelugu,
            subtitleTelugu = story.titleTelugu,
            sentences = sentences,
            imageRes = story.imageRes,
            storyId = story.id,
            episodeId = episode.id,
            playTanpuraDrone = false
        )
        ttsEngine.playTrack(track, startSentenceIndex)
    }

    fun playDevotionalSong(song: DevotionalSong, startSentenceIndex: Int = 0) {
        val sentences = buildList {
            add("${song.titleTelugu}.")
            addAll(song.lyricsTelugu)
        }
        val track = AudioPlaybackTrack(
            id = "song_${song.id}",
            itemType = "song",
            titleTelugu = song.titleTelugu,
            subtitleTelugu = song.artistOrComposerTelugu,
            sentences = sentences,
            imageRes = song.imageRes,
            playTanpuraDrone = true,
            droneFreqHz = song.droneBaseFreqHz
        )
        ttsEngine.playTrack(track, startSentenceIndex)
    }

    fun playResumeAudioProgress(progress: AudioProgressEntity) {
        if (progress.itemType == "story" && progress.storyId != null && progress.episodeId != null) {
            val story = repository.getStoryById(progress.storyId) ?: return
            val ep = story.chapters.flatMap { it.episodes }.find { it.id == progress.episodeId } ?: return
            playStoryEpisode(story, ep, progress.sentenceIndex.coerceAtLeast(0))
        } else if (progress.itemType == "song") {
            val songId = progress.trackId.removePrefix("song_")
            val song = repository.getSongById(songId) ?: return
            playDevotionalSong(song, progress.sentenceIndex.coerceAtLeast(0))
        }
    }

    fun toggleMusicShuffle() {
        _musicShuffleEnabled.update { !it }
    }

    private fun handleAutoNextTrack(completed: AudioPlaybackTrack) {
        when (completed.itemType) {
            "story" -> {
                val story = completed.storyId?.let { repository.getStoryById(it) } ?: return
                val allEps = story.chapters.flatMap { it.episodes }
                val idx = allEps.indexOfFirst { it.id == completed.episodeId }
                if (idx >= 0 && idx + 1 < allEps.size) {
                    playStoryEpisode(story, allEps[idx + 1], 0)
                }
            }
            "song" -> {
                val currentSongId = completed.id.removePrefix("song_")
                val songs = repository.songs
                if (songs.isEmpty()) return
                val nextSong = if (_musicShuffleEnabled.value && songs.size > 1) {
                    songs.filter { it.id != currentSongId }.random()
                } else {
                    val idx = songs.indexOfFirst { it.id == currentSongId }
                    if (idx >= 0 && idx + 1 < songs.size) songs[idx + 1] else songs.first()
                }
                playDevotionalSong(nextSong, 0)
            }
        }
    }

    fun createInstallTeluguVoiceIntent(): Intent = ttsEngine.createInstallTeluguVoiceIntent()

    // Favorites, Bookmarks, Reading Progress, Downloads
    fun toggleFavorite(itemId: String, itemType: String, titleTelugu: String, subtitleTelugu: String) {
        val isFav = favorites.value.any { it.itemId == itemId }
        viewModelScope.launch {
            repository.toggleFavorite(itemId, itemType, titleTelugu, subtitleTelugu, isFav)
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

    // Playlists
    fun createPlaylist(nameTelugu: String, initialSongId: String? = null) {
        if (nameTelugu.isBlank()) return
        viewModelScope.launch {
            repository.createPlaylist(nameTelugu, listOfNotNull(initialSongId))
        }
    }

    fun addSongToPlaylist(playlist: PlaylistEntity, songId: String) {
        viewModelScope.launch { repository.addSongToPlaylist(playlist, songId) }
    }

    fun deletePlaylist(playlistId: Long) {
        viewModelScope.launch { repository.deletePlaylist(playlistId) }
    }

    // Mantra Japamala
    fun selectMantra(index: Int) {
        val safeIdx = index.coerceIn(0, repository.mantras.lastIndex)
        _japamalaState.update { it.copy(selectedMantraIndex = safeIdx, currentBeadCount = 0) }
    }

    fun toggleJapamalaAudio() {
        _japamalaState.update { it.copy(chantAudioEnabled = !it.chantAudioEnabled) }
    }

    fun incrementJapamalaBead(): Boolean {
        val mantra: MantraItem = repository.mantras[_japamalaState.value.selectedMantraIndex]
        if (_japamalaState.value.chantAudioEnabled) {
            ttsEngine.speakSingleMantra(mantra.mantraTextTelugu)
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
                    mantraId = mantra.id,
                    mantraNameTelugu = mantra.nameTelugu,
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
        val mantra = repository.mantras[cur.selectedMantraIndex]
        if (cur.currentBeadCount > 0) {
            viewModelScope.launch {
                repository.recordMantraSession(
                    mantraId = mantra.id,
                    mantraNameTelugu = mantra.nameTelugu,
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
                ttsEngine.speakSingleMantra(result.answerTelugu.replace("[నమూనా సమాధానం — Sample Response]", ""))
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
        ttsEngine.release()
    }
}
