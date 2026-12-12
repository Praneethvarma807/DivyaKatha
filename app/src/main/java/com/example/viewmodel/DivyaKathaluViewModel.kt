package com.example.viewmodel

import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.api.AiProviderMode
import com.example.api.ApiResult
import com.example.api.AstronomicalSunTimes
import com.example.api.ConfigurableAiDevotionalApiService
import com.example.api.GitaSlokaApiItem
import com.example.api.NetworkConnectivityMonitor
import com.example.api.OpenApiRegistry
import com.example.api.RoomApiCacheStore
import com.example.api.SacredReferenceSummary
import com.example.data.BhakthiHubItem
import com.example.data.BhakthiSadhanaiCatalog
import com.example.data.DevotionalRepository
import com.example.data.SadhanaiActivityItem
import com.example.data.SongLibrary
import com.example.data.local.AiChatMessageEntity
import com.example.data.local.AudioProgressEntity
import com.example.data.local.BookmarkEntity
import com.example.data.local.DivyaKathaluDatabase
import com.example.data.local.DownloadedAudioEntity
import com.example.data.local.DownloadedStoryEntity
import com.example.data.local.DownloadedWallpaperEntity
import com.example.data.local.FavoriteEntity
import com.example.data.local.MantraSessionEntity
import com.example.data.local.PlaylistEntity
import com.example.data.local.PrayerJournalEntryEntity
import com.example.data.local.QuizAttemptEntity
import com.example.data.local.ReadingProgressEntity
import com.example.data.local.RecentlyPlayedEntity
import com.example.data.local.SearchHistoryEntity
import com.example.data.local.UserSettingsEntity
import com.example.data.local.VrathamRecordEntity
import com.example.model.AiChatMessage
import com.example.model.AnimatedStory
import com.example.model.AppLanguage
import com.example.model.AppRoute
import com.example.model.AudioPlaybackTrack
import com.example.model.BhaktiSevaItem
import com.example.model.BottomNavTab
import com.example.model.DevotionalSong
import com.example.model.MantraItem
import com.example.model.PanchangamCity
import com.example.model.PanchangamData
import com.example.model.Story
import com.example.model.StoryEpisode
import com.example.model.TempleItem
import com.example.service.AiRateLimitException
import com.example.service.AppStrings
import com.example.service.AuthResult
import com.example.service.AuthService
import com.example.service.AuthenticatedUser
import com.example.service.DevotionalSoundEffects
import com.example.service.FirebaseAIService
import com.example.service.GlobalAudioController
import com.example.service.GlobalAudioState
import com.example.service.LanguageService
import com.example.service.MusicPlaybackService
import com.example.service.MusicPlayerState
import com.example.service.StoryAudioMode
import com.example.service.StoryNarrationService
import com.example.service.StoryNarrationState
import com.example.service.TeluguPanchangamEngine
import com.example.service.VisualStoryEngine
import com.example.service.VisualStoryUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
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
    val messages: List<AiChatMessage> = listOf(defaultWelcomeAiMessage()),
    val isLoading: Boolean = false,
    val streamingText: String = "",
    val errorMessage: String? = null,
    val lastFailedPrompt: String? = null,
    val isLiveAiEnabled: Boolean = true,
    val statusNoticeTelugu: String = "",
    val activeProviderLabel: String = "Firebase AI Logic (Gemini)"
)

private fun defaultWelcomeAiMessage(): AiChatMessage = AiChatMessage(
    id = "welcome_msg",
    isUser = false,
    textTelugu = "నమస్కారం! నేను దివ్య భక్తి సహాయకుడిని (Firebase AI). రామాయణం, భాగవతం, భగవద్గీత, హనుమాన్ చరిత్ర, మంత్రాలు లేదా ధర్మ సందేహాలను తెలుగులో లేదా English లో అడగండి.",
    timestampMillis = System.currentTimeMillis(),
    isSampleResponse = false
)

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorTelugu: String? = null,
    val errorEnglish: String? = null,
    val successTelugu: String? = null,
    val successEnglish: String? = null,
    val pendingProtectedRoute: AppRoute? = null
)

class DivyaKathaluViewModel(application: Application) : AndroidViewModel(application) {

    private val database = DivyaKathaluDatabase.getInstance(application)
    val monthly = com.example.service.MonthlyAccess(application)
    val repository = DevotionalRepository(database.devotionalDao())
    val authService = AuthService(database.devotionalDao())
    val openApiRegistry = OpenApiRegistry(
        context = application,
        repository = repository,
        cacheStore = RoomApiCacheStore(database.devotionalDao()),
        connectivityMonitor = NetworkConnectivityMonitor(application)
    )
    val aiService: FirebaseAIService = (openApiRegistry.aiDevotionalApi as? ConfigurableAiDevotionalApiService)
        ?.firebaseAiService ?: FirebaseAIService(application)
    private var activeAiJob: Job? = null
    private var storyReferenceJob: Job? = null
    private var isLoggingOut: Boolean = false

    val isOnline: StateFlow<Boolean> = openApiRegistry.connectivityMonitor.isOnline

    val allBhakthiItems: List<BhakthiHubItem> by lazy {
        BhakthiSadhanaiCatalog.buildAllBhakthiItems(repository)
    }

    val allSadhanaiActivities: List<SadhanaiActivityItem> by lazy {
        BhakthiSadhanaiCatalog.buildAllSadhanaiActivities(repository)
    }

    // Centralized Single-Instance Global Audio Controller (guarantees strictly 1 active audio item app-wide)
    val globalAudioController: GlobalAudioController = GlobalAudioController(
        context = application,
        onStoryProgressPersist = { track, sentenceIdx, posMs, durMs, speed ->
            viewModelScope.launch {
                val type = when {
                    track.itemType in setOf("drushya_katha", "bhakti_seva", "temple") -> track.itemType
                    storyNarrationService.state.value.audioMode == StoryAudioMode.RECORDED_AUDIO -> "story_audio"
                    else -> "story_tts"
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
        onMusicProgressPersist = { song, posMs, durMs ->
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
        },
        onStoryCompletedAutoNext = { completedTrack ->
            handleAutoNextStoryEpisode(completedTrack)
        }
    )

    val musicService: MusicPlaybackService
        get() = globalAudioController.musicService

    val storyNarrationService: StoryNarrationService
        get() = globalAudioController.storyNarrationService

    val visualStoryEngine: VisualStoryEngine
        get() = globalAudioController.visualStoryEngine

    val soundEffects: DevotionalSoundEffects
        get() = globalAudioController.soundEffects

    // Convenience alias strictly for story/mantra narration callers (never used for songs)
    val ttsEngine: StoryNarrationService
        get() = globalAudioController.storyNarrationService

    val globalAudioState: StateFlow<GlobalAudioState> = globalAudioController.globalState
    val musicState: StateFlow<MusicPlayerState> = musicService.state
    val storyNarrationState: StateFlow<StoryNarrationState> = storyNarrationService.state
    val ttsState: StateFlow<StoryNarrationState> = storyNarrationService.state
    val visualStoryState: StateFlow<VisualStoryUiState> = visualStoryEngine.state

    // Navigation Backstack (public devotional stories & songs are open immediately; signed-in sessions restore automatically)
    private val _backStack = MutableStateFlow<List<AppRoute>>(listOf(AppRoute.Login()))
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

    val downloadedAudio: StateFlow<List<DownloadedAudioEntity>> = repository.downloadedAudio
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val downloadedWallpapers: StateFlow<List<DownloadedWallpaperEntity>> = repository.downloadedWallpapers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val recentlyPlayed: StateFlow<List<RecentlyPlayedEntity>> = repository.recentlyPlayed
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

    // Authentication State, Startup Restoration Gate & Active User Session
    private val _isAuthRestoring = MutableStateFlow(true)
    val isAuthRestoring: StateFlow<Boolean> = _isAuthRestoring.asStateFlow()

    private val _currentUser = MutableStateFlow<AuthenticatedUser?>(null)
    val currentUser: StateFlow<AuthenticatedUser?> = _currentUser.asStateFlow()

    private val _authUiState = MutableStateFlow(AuthUiState())
    val authUiState: StateFlow<AuthUiState> = _authUiState.asStateFlow()

    // Application UI language — defaults to English, persists independently of authentication
    val selectedLanguage: StateFlow<AppLanguage> = userSettings
        .map { AppLanguage.fromCode(it.selectedLanguageCode) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AppLanguage.ENGLISH)

    // Dedicated Story Narration language (strictly separated from App UI language)
    val narrationLanguage: StateFlow<AppLanguage> = userSettings
        .map { AppLanguage.fromCode(it.narrationLanguageCode) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AppLanguage.TELUGU)

    val appStrings: StateFlow<AppStrings> = selectedLanguage
        .map { LanguageService.stringsFor(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), LanguageService.stringsFor(AppLanguage.ENGLISH))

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

    // Open API Enriched Devotional State (Room-cached & offline-resilient)
    private val _dailyGitaSloka = MutableStateFlow<GitaSlokaApiItem?>(null)
    val dailyGitaSloka: StateFlow<GitaSlokaApiItem?> = _dailyGitaSloka.asStateFlow()

    private val _activeStoryReference = MutableStateFlow<SacredReferenceSummary?>(null)
    val activeStoryReference: StateFlow<SacredReferenceSummary?> = _activeStoryReference.asStateFlow()

    private val _activeSunTimes = MutableStateFlow<AstronomicalSunTimes?>(null)
    val activeSunTimes: StateFlow<AstronomicalSunTimes?> = _activeSunTimes.asStateFlow()

    private val _activeAiProviderMode = MutableStateFlow(openApiRegistry.aiDevotionalApi.activeProviderMode)
    val activeAiProviderMode: StateFlow<AiProviderMode> = _activeAiProviderMode.asStateFlow()

    // AI Bhakti Assistant state (backed by Configurable AI Service + Room/Firestore history)
    private val _aiState = MutableStateFlow(
        AiAssistantUiState(
            isLiveAiEnabled = openApiRegistry.aiDevotionalApi.isLiveAiEnabled,
            statusNoticeTelugu = openApiRegistry.aiDevotionalApi.statusNoticeTelugu,
            activeProviderLabel = openApiRegistry.aiDevotionalApi.activeProviderLabel
        )
    )
    val aiState: StateFlow<AiAssistantUiState> = _aiState.asStateFlow()

    private var audioPrefsRestored = false

    init {
        viewModelScope.launch {
            val restoredUser = authService.restoreOrRefreshSession()
            _currentUser.value = restoredUser
            _backStack.value = listOf(if (restoredUser == null) AppRoute.Login() else AppRoute.Home)
            _isAuthRestoring.value = false

            authService.activeSessionFlow.collect { activeUser ->
                _currentUser.value = activeUser
            }
        }

        // Sync offline-downloaded devotional audio paths into Media3 MusicPlaybackService
        viewModelScope.launch {
            repository.downloadedAudio.collect { downloaded ->
                musicService.updateDownloadedAudioMap(downloaded.associate { it.songId to it.localFilePath })
            }
        }

        // Fetch Daily Bhagavad Gita Sloka from Open API (served from Room cache offline)
        loadDailyGitaSloka()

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

        // Restore persistent AI chat conversation history from Room
        viewModelScope.launch {
            val saved = repository.getAiChatMessagesOnce()
            if (saved.isNotEmpty()) {
                val restored = saved.map { entity ->
                    AiChatMessage(
                        id = entity.id,
                        isUser = entity.isUser,
                        textTelugu = entity.text,
                        timestampMillis = entity.timestampMillis,
                        isSampleResponse = false
                    )
                }
                _aiState.update { it.copy(messages = listOf(defaultWelcomeAiMessage()) + restored) }
            }
        }
    }

    /**
     * Re-validates the active session (e.g. on app resume).
     * Automatically rotates an expired access token if the refresh token is valid,
     * and gracefully returns to Guest mode if the session expired without locking public stories.
     */
    fun verifyActiveSessionOrRedirect() {
        if (_isAuthRestoring.value) return
        viewModelScope.launch {
            val hadUser = _currentUser.value != null
            val validUser = authService.restoreOrRefreshSession()
            _currentUser.value = validUser
            if (hadUser && validUser == null) {
                globalAudioController.stopAll()
                _authUiState.value = AuthUiState(
                    errorTelugu = "మీ సెషన్ గడువు ముగిసింది. దయచేసి మళ్ళీ లాగిన్ చేయండి.",
                    errorEnglish = "Your session has expired. Please log in again."
                )
                _backStack.value = listOf(AppRoute.Login())
            }
        }
    }

    fun onAppBackgrounded() {
        // Pause visual story scenes/BGM when app moves offscreen while keeping user-initiated audio intact
        if (visualStoryEngine.state.value.isPlaying) {
            visualStoryEngine.pause()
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
            when {
                route is AppRoute.Home -> listOf(AppRoute.Home)
                stack.lastOrNull() == route -> stack
                else -> stack + route
            }
        }
    }

    /**
     * Login is the root for signed-out users.
     */
    fun navigateToLoginRoot(prefilledIdentifier: String = "") {
        val loginRoute = AppRoute.Login(prefilledIdentifier = prefilledIdentifier)
        _backStack.value = listOf(loginRoute)
    }

    /**
     * Protected Route Guard: navigates directly when authenticated, or redirects to Login
     * and preserves the intended destination for automatic post-login redirect.
     */
    fun navigateProtected(route: AppRoute) {
        if (currentUser.value != null) {
            navigateTo(route)
        } else {
            _authUiState.update {
                it.copy(
                    pendingProtectedRoute = route,
                    errorTelugu = "ఈ విభాగాన్ని చూడటానికి దయచేసి లాగిన్ చేయండి.",
                    errorEnglish = "Please log in to access your personal account.",
                    successTelugu = null,
                    successEnglish = null
                )
            }
            navigateTo(AppRoute.Login())
        }
    }

    fun clearAuthMessages() {
        _authUiState.update {
            it.copy(errorTelugu = null, errorEnglish = null, successTelugu = null, successEnglish = null)
        }
    }

    fun registerUser(
        fullName: String,
        email: String,
        mobileNumber: String = "",
        password: String,
        confirmPassword: String,
        acceptedTerms: Boolean,
        onRegistrationComplete: () -> Unit
    ) {
        if (_authUiState.value.isLoading) return
        _authUiState.update {
            it.copy(isLoading = true, errorTelugu = null, errorEnglish = null, successTelugu = null, successEnglish = null)
        }
        viewModelScope.launch {
            when (val res = authService.register(fullName, email, mobileNumber, password, confirmPassword, acceptedTerms)) {
                is AuthResult.Success -> {
                    val sessionUser = authService.createSessionForAccount(res.data, rememberMe = true)
                    _currentUser.value = sessionUser
                    repository.saveSettings(userSettings.value.copy(displayName = sessionUser.fullName))
                    val pending = _authUiState.value.pendingProtectedRoute
                    _authUiState.update {
                        it.copy(
                            isLoading = false,
                            successTelugu = res.messageTelugu,
                            successEnglish = res.messageEnglish,
                            pendingProtectedRoute = null
                        )
                    }
                    onRegistrationComplete()
                    completePostLoginNavigation(pending)
                }
                is AuthResult.Error -> {
                    _authUiState.update {
                        it.copy(
                            isLoading = false,
                            errorTelugu = res.messageTelugu,
                            errorEnglish = res.messageEnglish
                        )
                    }
                }
            }
        }
    }

    fun loginUser(
        identifier: String,
        password: String,
        rememberMe: Boolean,
        onLoginComplete: () -> Unit
    ) {
        if (_authUiState.value.isLoading) return
        _authUiState.update {
            it.copy(isLoading = true, errorTelugu = null, errorEnglish = null, successTelugu = null, successEnglish = null)
        }
        viewModelScope.launch {
            when (val res = authService.login(identifier, password, rememberMe)) {
                is AuthResult.Success -> {
                    _currentUser.value = res.data
                    repository.saveSettings(userSettings.value.copy(displayName = res.data.fullName))
                    val pending = _authUiState.value.pendingProtectedRoute
                    _authUiState.update {
                        it.copy(
                            isLoading = false,
                            successTelugu = res.messageTelugu,
                            successEnglish = res.messageEnglish,
                            pendingProtectedRoute = null
                        )
                    }
                    completePostLoginNavigation(pending)
                    onLoginComplete()
                }
                is AuthResult.Error -> {
                    _authUiState.update {
                        it.copy(
                            isLoading = false,
                            errorTelugu = res.messageTelugu,
                            errorEnglish = res.messageEnglish
                        )
                    }
                }
            }
        }
    }

    fun completeGoogleSignIn(
        firebaseUid: String,
        fullName: String,
        email: String,
        onLoginComplete: () -> Unit
    ) {
        if (_authUiState.value.isLoading) return
        _authUiState.update {
            it.copy(isLoading = true, errorTelugu = null, errorEnglish = null)
        }
        viewModelScope.launch {
            when (val res = authService.signInWithGoogleProfile(firebaseUid, fullName, email)) {
                is AuthResult.Success -> {
                    _currentUser.value = res.data
                    repository.saveSettings(userSettings.value.copy(displayName = res.data.fullName))
                    val pending = _authUiState.value.pendingProtectedRoute
                    _authUiState.update {
                        it.copy(
                            isLoading = false,
                            successTelugu = res.messageTelugu,
                            successEnglish = res.messageEnglish,
                            pendingProtectedRoute = null
                        )
                    }
                    completePostLoginNavigation(pending)
                    onLoginComplete()
                }
                is AuthResult.Error -> {
                    _authUiState.update {
                        it.copy(
                            isLoading = false,
                            errorTelugu = res.messageTelugu,
                            errorEnglish = res.messageEnglish
                        )
                    }
                }
            }
        }
    }

    fun setAuthError(telugu: String, english: String) {
        _authUiState.update {
            it.copy(isLoading = false, errorTelugu = telugu, errorEnglish = english, successTelugu = null, successEnglish = null)
        }
    }

    fun resetPassword(
        identifier: String,
        newPassword: String,
        confirmPassword: String,
        onSuccessRedirectToLogin: (String) -> Unit
    ) {
        if (_authUiState.value.isLoading) return
        _authUiState.update {
            it.copy(isLoading = true, errorTelugu = null, errorEnglish = null, successTelugu = null, successEnglish = null)
        }
        viewModelScope.launch {
            when (val res = authService.forgotPasswordReset(identifier, newPassword, confirmPassword)) {
                is AuthResult.Success -> {
                    _authUiState.update {
                        it.copy(
                            isLoading = false,
                            successTelugu = res.messageTelugu,
                            successEnglish = res.messageEnglish
                        )
                    }
                    onSuccessRedirectToLogin(identifier.trim())
                }
                is AuthResult.Error -> {
                    _authUiState.update {
                        it.copy(
                            isLoading = false,
                            errorTelugu = res.messageTelugu,
                            errorEnglish = res.messageEnglish
                        )
                    }
                }
            }
        }
    }

    fun logoutUser(context: android.content.Context) {
        if (isLoggingOut) return
        isLoggingOut = true
        viewModelScope.launch {
            try {
                globalAudioController.stopAll()
                _isFullScreenMusicPlayerOpen.value = false
                _isFullScreenStoryPlayerOpen.value = false
                AuthService.signOutGoogleSession(context)
                authService.logout()
                _currentUser.value = null
                // Intentionally preserve userSettings.selectedLanguageCode across logout
                _authUiState.value = AuthUiState(
                    successTelugu = "మీరు విజయవంతంగా లాగ్అవుట్ అయ్యారు.",
                    successEnglish = "You have been logged out successfully."
                )
                _backStack.value = listOf(AppRoute.Login())
            } finally {
                isLoggingOut = false
            }
        }
    }

    private fun completePostLoginNavigation(pending: AppRoute?) {
        val nextStack = buildList {
            add(AppRoute.Home)
            if (pending != null && pending !is AppRoute.Home && pending !is AppRoute.Login && pending !is AppRoute.Register && pending !is AppRoute.ForgotPassword) {
                add(pending)
            }
        }
        _backStack.value = nextStack
    }

    fun getBhakthiItemById(itemId: String): BhakthiHubItem? =
        allBhakthiItems.find { it.id == itemId }

    fun getSadhanaiActivityById(activityId: String): SadhanaiActivityItem? =
        allSadhanaiActivities.find { it.id == activityId }

    fun playSadhanaiChant(activity: SadhanaiActivityItem) {
        val lines = activity.chantOrSlokaLines.ifEmpty {
            listOf(activity.titleTelugu, activity.descriptionTelugu)
        }
        val track = AudioPlaybackTrack(
            id = "sadhanai_${activity.id}",
            itemType = "mantra",
            titleTelugu = activity.titleTelugu,
            subtitleTelugu = activity.subtitleTelugu,
            sentences = lines,
            imageRes = activity.imageRes,
            storyId = activity.id,
            episodeId = "chant",
            episodeNumber = 1,
            language = AppLanguage.TELUGU,
            playTanpuraDrone = true
        )
        globalAudioController.playNarrationTrack(track, 0, 0L)
    }

    fun selectBottomTab(tab: BottomNavTab) {
        val target = when (tab) {
            BottomNavTab.HOME -> AppRoute.Home
            BottomNavTab.STORIES -> AppRoute.Stories()
            BottomNavTab.SONGS -> AppRoute.Songs
            BottomNavTab.BHAKTI -> AppRoute.BhakthiAll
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

    // --- Centralized Story / Balala Bhakti / Drushya Katha / Bhakti Seva / Temple Audio ---
    fun playStoryEpisode(
        story: Story,
        episode: StoryEpisode,
        startSentenceIndex: Int = 0,
        startPositionMs: Long = 0L,
        narrationLanguage: AppLanguage = this.narrationLanguage.value
    ) {
        val user = currentUser.value ?: return
        val part = com.example.data.StoryParts.number(story, episode)
        if (!com.example.data.StoryParts.allowed(part, monthly.owner.value == user.userId)) {
            monthly.show.value = true
            return
        }
        val useEnglish = narrationLanguage == AppLanguage.ENGLISH && episode.paragraphsEnglish.isNotEmpty() &&
            storyNarrationService.canNarrate(AppLanguage.ENGLISH)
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
        val itemType = if (story.categoryId == "cat_balala_bhakti") "balala_bhakti" else "story"
        val track = AudioPlaybackTrack(
            id = "episode_${story.id}_${episode.id}",
            itemType = itemType,
            titleTelugu = title,
            subtitleTelugu = storyTitle,
            sentences = sentences,
            imageRes = story.imageRes,
            storyId = story.id,
            episodeId = episode.id,
            episodeNumber = episode.episodeNumber,
            language = effectiveLanguage,
            recordedAudioUrl = episode.audioUrl?.takeIf { it.isNotBlank() } ?: if (
                !useEnglish && !storyNarrationService.canNarrate(AppLanguage.TELUGU)
            ) {
                val app = getApplication<Application>()
                val raw = app.resources.getIdentifier("te_${story.id}_$part", "raw", app.packageName)
                if (raw == 0) null else "android.resource://${app.packageName}/$raw"
            } else null,
            playTanpuraDrone = false
        )
        globalAudioController.playNarrationTrack(track, startSentenceIndex, startPositionMs)
        viewModelScope.launch {
            repository.recordRecentlyPlayed(
                itemId = story.id,
                itemType = itemType,
                titleTelugu = story.titleTelugu,
                subtitleTelugu = episode.titleTelugu,
                deityKey = story.deityKey
            )
        }
    }

    fun playDrushyaKatha(story: AnimatedStory, startSceneIndex: Int = 0) {
        visualStoryEngine.play(story, startSceneIndex)
        viewModelScope.launch {
            repository.recordRecentlyPlayed(
                itemId = story.id,
                itemType = "drushya_katha",
                titleTelugu = story.titleTelugu,
                subtitleTelugu = story.categoryTelugu,
                deityKey = story.deityKey
            )
        }
    }

    fun playBhaktiSevaAudio(seva: BhaktiSevaItem) {
        val sentences = buildList {
            add("${seva.titleTelugu}. ${seva.shortDescriptionTelugu}")
            add(seva.completeExplanationTelugu)
            if (seva.stepsTelugu.isNotEmpty()) {
                add("పూజా విధానం:")
                addAll(seva.stepsTelugu)
            }
            if (seva.mantrasTelugu.isNotEmpty()) {
                add("ప్రధాన మంత్రాలు:")
                addAll(seva.mantrasTelugu)
            }
        }
        val track = AudioPlaybackTrack(
            id = "seva_${seva.id}",
            itemType = "bhakti_seva",
            titleTelugu = seva.titleTelugu,
            subtitleTelugu = "భక్తి సేవ • ${seva.categoryTelugu}",
            sentences = sentences,
            imageRes = seva.imageRes,
            storyId = seva.id,
            episodeId = "seva_guide",
            episodeNumber = 1,
            language = AppLanguage.TELUGU,
            playTanpuraDrone = false
        )
        globalAudioController.playNarrationTrack(track, 0, 0L)
        viewModelScope.launch {
            repository.recordRecentlyPlayed(
                itemId = seva.id,
                itemType = "bhakti_seva",
                titleTelugu = seva.titleTelugu,
                subtitleTelugu = seva.categoryTelugu,
                deityKey = seva.deityKey
            )
        }
    }

    fun playTempleHistoryAudio(temple: TempleItem) {
        val sentences = buildList {
            add("${temple.nameTelugu}. ${temple.deityTelugu}. ${temple.locationTelugu}.")
            addAll(temple.historyTelugu.split("\n\n").filter { it.isNotBlank() })
            if (temple.religiousSignificanceTelugu.isNotBlank()) {
                add(temple.religiousSignificanceTelugu)
            }
        }
        val track = AudioPlaybackTrack(
            id = "temple_${temple.id}",
            itemType = "temple",
            titleTelugu = temple.nameTelugu,
            subtitleTelugu = temple.locationTelugu,
            sentences = sentences,
            imageRes = temple.imageRes,
            storyId = temple.id,
            episodeId = "history",
            episodeNumber = 1,
            language = AppLanguage.TELUGU,
            playTanpuraDrone = false
        )
        globalAudioController.playNarrationTrack(track, 0, 0L)
        viewModelScope.launch {
            repository.recordRecentlyPlayed(
                itemId = temple.id,
                itemType = "temple",
                titleTelugu = temple.nameTelugu,
                subtitleTelugu = temple.locationTelugu,
                deityKey = temple.deityKey
            )
        }
    }

    fun playAdjacentStoryEpisode(delta: Int) {
        val cur = storyNarrationService.state.value.currentTrack ?: return
        when (cur.itemType) {
            "drushya_katha" -> {
                val list = repository.animatedStories
                val idx = list.indexOfFirst { it.id == cur.storyId }
                val target = idx + delta
                if (idx >= 0 && target in list.indices) {
                    playDrushyaKatha(list[target], 0)
                }
            }
            "bhakti_seva" -> {
                val list = repository.bhaktiSevalu
                val idx = list.indexOfFirst { it.id == cur.storyId }
                val target = idx + delta
                if (idx >= 0 && target in list.indices) {
                    playBhaktiSevaAudio(list[target])
                }
            }
            else -> {
                val story = cur.storyId?.let { repository.getStoryById(it) } ?: return
                val allEps = story.chapters.flatMap { it.episodes }
                val idx = allEps.indexOfFirst { it.id == cur.episodeId }
                val targetIdx = idx + delta
                if (idx >= 0 && targetIdx in allEps.indices) {
                    playStoryEpisode(story, allEps[targetIdx], 0, 0L)
                }
            }
        }
    }

    // --- Real Devotional Music Playback (Engine 1 — NEVER calls TTS) ---
    fun playDevotionalSong(
        song: DevotionalSong,
        queue: List<DevotionalSong> = repository.songs,
        startPositionMs: Long = 0L
    ) {
        globalAudioController.playSong(song, queue, startPositionMs)
        viewModelScope.launch {
            repository.recordRecentlyPlayed(
                itemId = song.id,
                itemType = "song",
                titleTelugu = song.titleTelugu,
                subtitleTelugu = song.artistOrComposerTelugu,
                deityKey = song.deityKey
            )
        }
    }

    fun playPlaylist(playlist: PlaylistEntity, shuffle: Boolean = false) {
        val songIds = playlist.songIdsCsv.split(",").filter { it.isNotBlank() }
        val songs = songIds.mapNotNull { repository.getSongById(it) }
        if (songs.isEmpty()) return
        if (shuffle != musicService.state.value.shuffleEnabled) {
            musicService.toggleShuffle()
        }
        val firstSong = if (shuffle) songs.random() else songs.first()
        playDevotionalSong(firstSong, songs, 0L)
        openFullScreenMusicPlayer(true)
    }

    fun attachLocalAudioToSong(song: DevotionalSong, uriString: String) {
        musicService.attachLocalAudioUri(song.id, uriString)
        playDevotionalSong(song, repository.songs, 0L)
    }

    fun playResumeAudioProgress(progress: AudioProgressEntity) {
        when (progress.itemType) {
            "music", "song" -> {
                val songId = progress.trackId.removePrefix("music_")
                val song = repository.getSongById(songId) ?: return
                playDevotionalSong(song, repository.songs, progress.positionMs)
                openFullScreenMusicPlayer(true)
            }
            "drushya_katha" -> {
                val id = progress.storyId ?: progress.trackId.removePrefix("drushya_")
                val anim = repository.getAnimatedStoryById(id) ?: return
                playDrushyaKatha(anim, progress.sentenceIndex.coerceAtLeast(0))
                openFullScreenStoryPlayer(true)
            }
            "bhakti_seva" -> {
                val id = progress.storyId ?: progress.trackId.removePrefix("seva_")
                val seva = repository.getBhaktiSevaById(id) ?: return
                playBhaktiSevaAudio(seva)
                openFullScreenStoryPlayer(true)
            }
            "temple" -> {
                val id = progress.storyId ?: progress.trackId.removePrefix("temple_")
                val temple = repository.getTempleById(id) ?: return
                playTempleHistoryAudio(temple)
                openFullScreenStoryPlayer(true)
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

    /**
     * Downloads or removes an offline MP3 copy of a devotional song into app-private storage,
     * indexed in Room (`downloaded_audio`) for instant offline Media3 ExoPlayer playback.
     */
    fun toggleDownloadSong(song: DevotionalSong) {
        viewModelScope.launch {
            val existing = repository.getDownloadedAudio(song.id)
            if (existing != null) {
                withContext(Dispatchers.IO) {
                    runCatching { File(existing.localFilePath).delete() }
                }
                repository.deleteDownloadedAudio(song.id)
                return@launch
            }
            val saved = withContext(Dispatchers.IO) {
                runCatching {
                    val dir = File(getApplication<Application>().filesDir, "offline_songs")
                    if (!dir.exists()) dir.mkdirs()
                    val outFile = File(dir, "${song.id}.mp3")
                    val rawResId = SongLibrary.songRawResources[song.id]
                    if (rawResId != null && rawResId != 0) {
                        getApplication<Application>().resources.openRawResource(rawResId).use { input ->
                            outFile.outputStream().use { output -> input.copyTo(output) }
                        }
                        outFile
                    } else null
                }.getOrNull()
            }
            if (saved != null && saved.exists() && saved.length() > 0L) {
                repository.saveDownloadedAudio(
                    DownloadedAudioEntity(
                        songId = song.id,
                        titleTelugu = song.titleTelugu,
                        artistTelugu = song.artistOrComposerTelugu,
                        localFilePath = saved.absolutePath,
                        sizeKb = ((saved.length() + 1023L) / 1024L).toInt().coerceAtLeast(1),
                        sourceUri = "raw://${song.id}",
                        downloadedAt = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    // --- Open API Loaders (Cached in Room with Offline Fallback) ---
    fun loadDailyGitaSloka() {
        viewModelScope.launch {
            val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
            val featuredPairs = listOf(
                2 to 47, 4 to 7, 4 to 8, 9 to 22, 18 to 66, 2 to 20, 6 to 5, 11 to 32, 12 to 13, 15 to 15
            )
            val (chapter, verse) = featuredPairs[dayOfYear % featuredPairs.size]
            when (val res = openApiRegistry.bhagavatamApi.fetchDailyGitaSloka(chapter, verse)) {
                is ApiResult.Success -> _dailyGitaSloka.value = res.data
                else -> Unit
            }
        }
    }

    fun loadStoryOpenApiReference(story: Story) {
        storyReferenceJob?.cancel()
        storyReferenceJob = viewModelScope.launch {
            val lang = selectedLanguage.value
            val result = openApiRegistry.storiesApi.fetchStoryReference(story, lang)
            _activeStoryReference.value = when (result) {
                is ApiResult.Success -> result.data
                is ApiResult.OfflineFallback -> result.data
                is ApiResult.Error -> null
            }
        }
    }

    fun loadSunTimesForCity(city: PanchangamCity) {
        viewModelScope.launch {
            when (val res = openApiRegistry.festivalsApi.fetchCitySunTimes(city)) {
                is ApiResult.Success -> _activeSunTimes.value = res.data
                else -> Unit
            }
        }
    }

    fun setAiProviderMode(mode: AiProviderMode) {
        openApiRegistry.aiDevotionalApi.setPreferredProvider(mode)
        _activeAiProviderMode.value = openApiRegistry.aiDevotionalApi.activeProviderMode
        _aiState.update {
            it.copy(
                statusNoticeTelugu = openApiRegistry.aiDevotionalApi.statusNoticeTelugu,
                activeProviderLabel = openApiRegistry.aiDevotionalApi.activeProviderLabel
            )
        }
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

    // AI Bhakti Assistant (Real Firebase AI Logic — Gemini streaming + Room/Firestore persistence)
    fun askBhaktiAssistant(questionText: String, speakReply: Boolean = false) {
        val trimmed = questionText.trim()
        if (trimmed.isEmpty() || _aiState.value.isLoading) return

        val priorHistory = _aiState.value.messages
        val userMsg = AiChatMessage(
            id = "u_${System.currentTimeMillis()}",
            isUser = true,
            textTelugu = trimmed,
            timestampMillis = System.currentTimeMillis(),
            isSampleResponse = false
        )
        val lang = selectedLanguage.value
        _aiState.update {
            it.copy(
                messages = it.messages + userMsg,
                isLoading = true,
                streamingText = "",
                errorMessage = null,
                lastFailedPrompt = null
            )
        }

        activeAiJob?.cancel()
        activeAiJob = viewModelScope.launch {
            repository.saveAiChatMessage(
                AiChatMessageEntity(
                    id = userMsg.id,
                    isUser = true,
                    text = trimmed,
                    languageCode = lang.code,
                    timestampMillis = userMsg.timestampMillis
                )
            )
            openApiRegistry.aiDevotionalApi.syncMessageIfSignedIn(userMsg, lang.code)

            val accumulated = StringBuilder()
            try {
                openApiRegistry.aiDevotionalApi.streamDevotionalAnswer(
                    question = trimmed,
                    history = priorHistory,
                    preferredLanguage = lang
                ).collect { chunk ->
                    accumulated.append(chunk)
                    _aiState.update { it.copy(streamingText = accumulated.toString()) }
                }

                val finalAnswer = accumulated.toString().trim()
                if (finalAnswer.isEmpty()) {
                    throw IllegalStateException("AI returned an empty response. Please try again.")
                }

                val botMsg = AiChatMessage(
                    id = "a_${System.currentTimeMillis()}",
                    isUser = false,
                    textTelugu = finalAnswer,
                    timestampMillis = System.currentTimeMillis(),
                    isSampleResponse = false
                )
                repository.saveAiChatMessage(
                    AiChatMessageEntity(
                        id = botMsg.id,
                        isUser = false,
                        text = finalAnswer,
                        languageCode = lang.code,
                        timestampMillis = botMsg.timestampMillis
                    )
                )
                openApiRegistry.aiDevotionalApi.syncMessageIfSignedIn(botMsg, lang.code)

                _aiState.update {
                    it.copy(
                        messages = it.messages + botMsg,
                        isLoading = false,
                        streamingText = "",
                        errorMessage = null,
                        lastFailedPrompt = null
                    )
                }
                if (speakReply) {
                    storyNarrationService.speakSingleMantra(finalAnswer, lang)
                }
            } catch (ce: CancellationException) {
                _aiState.update { it.copy(isLoading = false, streamingText = "") }
                throw ce
            } catch (rle: AiRateLimitException) {
                _aiState.update {
                    it.copy(
                        isLoading = false,
                        streamingText = "",
                        errorMessage = rle.message,
                        lastFailedPrompt = trimmed
                    )
                }
            } catch (e: Exception) {
                val friendlyError = when {
                    !isOnline.value ->
                        "ఇంటర్నెట్ కనెక్షన్ లేదు. ఆఫ్‌లైన్ కథలు మరియు పాటలు అందుబాటులో ఉన్నాయి; AI కోసం ఇంటర్నెట్ ఆన్ చేయండి. (You are offline — reconnect to use the AI Assistant.)"
                    e.message?.contains("timeout", ignoreCase = true) == true ->
                        "AI స్పందన ఆలస్యమైంది. దయచేసి మళ్ళీ ప్రయత్నించండి. (Request timed out — please retry.)"
                    e.message?.contains("Unable to resolve host", ignoreCase = true) == true ||
                        e.message?.contains("network", ignoreCase = true) == true ->
                        "ఇంటర్నెట్ కనెక్షన్ తనిఖీ చేసి మళ్ళీ ప్రయత్నించండి. (Check internet connection and retry.)"
                    else ->
                        "AI సేవ తాత్కాలికంగా అందుబాటులో లేదు: ${e.localizedMessage ?: "Unknown error"}"
                }
                _aiState.update {
                    it.copy(
                        isLoading = false,
                        streamingText = "",
                        errorMessage = friendlyError,
                        lastFailedPrompt = trimmed
                    )
                }
            }
        }
    }

    fun retryLastAiQuestion() {
        val prompt = _aiState.value.lastFailedPrompt ?: return
        _aiState.update { it.copy(errorMessage = null, lastFailedPrompt = null) }
        askBhaktiAssistant(prompt, speakReply = false)
    }

    fun clearAiError() {
        _aiState.update { it.copy(errorMessage = null) }
    }

    fun startNewAiChat() {
        activeAiJob?.cancel()
        _aiState.value = AiAssistantUiState(
            messages = listOf(defaultWelcomeAiMessage()),
            isLoading = false,
            streamingText = "",
            errorMessage = null,
            lastFailedPrompt = null,
            isLiveAiEnabled = openApiRegistry.aiDevotionalApi.isLiveAiEnabled,
            statusNoticeTelugu = openApiRegistry.aiDevotionalApi.statusNoticeTelugu,
            activeProviderLabel = openApiRegistry.aiDevotionalApi.activeProviderLabel
        )
    }

    fun clearAiChatHistory() {
        activeAiJob?.cancel()
        startNewAiChat()
        viewModelScope.launch {
            repository.clearAiChatMessages()
            openApiRegistry.aiDevotionalApi.clearRemoteHistoryIfSignedIn()
        }
    }

    fun askAboutStoryInAiChat(storyTitle: String, episodeTitle: String) {
        navigateTo(AppRoute.AiAssistant)
        val prompt = if (selectedLanguage.value == AppLanguage.TELUGU) {
            "\"$storyTitle - $episodeTitle\" యొక్క ఆధ్యాత్మిక అర్థం మరియు ముఖ్య నీతిని తెలుగులో వివరించండి."
        } else {
            "Please explain the spiritual significance and moral lesson of \"$storyTitle - $episodeTitle\" clearly."
        }
        askBhaktiAssistant(prompt, speakReply = false)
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

    // Settings & Personalization
    fun updateSettings(transform: (UserSettingsEntity) -> UserSettingsEntity) {
        val updated = transform(userSettings.value)
        viewModelScope.launch {
            repository.saveSettings(updated)
        }
    }

    fun selectPreferredDeity(deityKey: String) {
        viewModelScope.launch {
            repository.updatePreferredDeity(userSettings.value, deityKey)
        }
    }

    fun recordDownloadedWallpaper(
        wallpaperId: String,
        titleTelugu: String,
        deityKey: String,
        imageRes: Int,
        savedUri: String
    ) {
        viewModelScope.launch {
            repository.recordDownloadedWallpaper(wallpaperId, titleTelugu, deityKey, imageRes, savedUri)
        }
    }

    fun deleteDownloadedWallpaper(wallpaperId: String) {
        viewModelScope.launch {
            repository.deleteDownloadedWallpaper(wallpaperId)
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
        monthly.close()
        super.onCleared()
        activeAiJob?.cancel()
        storyReferenceJob?.cancel()
        openApiRegistry.release()
        globalAudioController.release()
    }
}
