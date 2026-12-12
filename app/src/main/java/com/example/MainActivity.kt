package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.AppLanguage
import com.example.model.AppRoute
import com.example.model.BottomNavTab
import com.example.service.ActiveAudioChannel
import com.example.service.AppStrings
import com.example.service.DevotionalNotificationHelper
import com.example.service.LocalAppStrings
import com.example.service.configureAppCheck
import com.example.ui.components.AuthLoadingAnimation
import com.example.ui.components.DevotionalBackground
import com.example.ui.components.DiyaAnimation
import com.example.ui.components.FullScreenAudioPlayerOverlay
import com.example.ui.components.FullScreenMusicPlayerOverlay
import com.example.ui.components.MiniAudioPlayerBar
import com.example.ui.components.MiniMusicPlayerBar
import com.example.ui.screens.AccountProfileScreen
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.AnimatedStoryModeScreen
import com.example.ui.screens.BhakthiAllScreen
import com.example.ui.screens.BhakthiDetailScreen
import com.example.ui.screens.BhaktiSevaDetailScreen
import com.example.ui.screens.BhaktiSevaluListScreen
import com.example.ui.screens.DailyPoojaScreen
import com.example.ui.screens.DeityGalleryScreen
import com.example.ui.screens.DrushyaKathaluListScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.ForgotPasswordScreen
import com.example.ui.screens.GlobalSearchScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.JapamalaScreen
import com.example.ui.screens.KidsBhaktiModeScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.MusicStudioScreen
import com.example.ui.screens.PanchangamScreen
import com.example.ui.screens.PrayerJournalScreen
import com.example.ui.screens.QuizzesScreen
import com.example.ui.screens.RegisterScreen
import com.example.ui.screens.SadhanaiAllScreen
import com.example.ui.screens.SadhanaiDetailScreen
import com.example.ui.screens.SettingsAndOfflineScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StoryDetailScreen
import com.example.ui.screens.StoryLibraryScreen
import com.example.ui.screens.TempleDetailScreen
import com.example.ui.screens.TempleExplorerScreen
import com.example.ui.screens.VrathamTrackerScreen
import com.example.ui.screens.WallpapersScreen
import com.example.ui.theme.AuthTempleGold
import com.example.ui.theme.AuthWarmIvory
import com.example.ui.theme.BrightGold
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.DivyaKathaluTheme
import com.example.ui.theme.SoftIvory
import com.example.ui.theme.TempleMaroonDark
import com.example.viewmodel.DivyaKathaluViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        DevotionalNotificationHelper.ensureChannel(this)

        com.example.ui.screens.largeControls.value = getSharedPreferences("display", 0).getBoolean("large", false)
        setContent {
            val viewModel: DivyaKathaluViewModel = viewModel()
            val settings by viewModel.userSettings.collectAsStateWithLifecycle()
            val appStrings by viewModel.appStrings.collectAsStateWithLifecycle()

            val density = androidx.compose.ui.platform.LocalDensity.current
            val large by com.example.ui.screens.largeControls
            CompositionLocalProvider(LocalAppStrings provides appStrings,
                androidx.compose.ui.platform.LocalDensity provides if (large)
                    androidx.compose.ui.unit.Density(density.density * 1.08f, maxOf(1.3f, density.fontScale)) else density) {
                DivyaKathaluTheme(darkTheme = settings.darkThemeEnabled) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        DivyaKathaluRootApp(viewModel = viewModel)
                    }
                }
            }
        }
    }
}

@Composable
private fun DivyaKathaluRootApp(viewModel: DivyaKathaluViewModel) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val strings = LocalAppStrings.current
    val selectedLanguage by viewModel.selectedLanguage.collectAsStateWithLifecycle()
    val isSplashVisible by viewModel.isSplashVisible.collectAsStateWithLifecycle()
    val isAuthRestoring by viewModel.isAuthRestoring.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val backStack by viewModel.backStack.collectAsStateWithLifecycle()
    val globalAudioState by viewModel.globalAudioState.collectAsStateWithLifecycle()
    val narrationState by viewModel.storyNarrationState.collectAsStateWithLifecycle()
    val musicState by viewModel.musicState.collectAsStateWithLifecycle()
    val isFullStoryPlayerOpen by viewModel.isFullScreenStoryPlayerOpen.collectAsStateWithLifecycle()
    val isFullMusicPlayerOpen by viewModel.isFullScreenMusicPlayerOpen.collectAsStateWithLifecycle()

    // Re-check session validity on resume & pause offscreen visual story engine on background
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> { viewModel.verifyActiveSessionOrRedirect(); viewModel.monthly.refresh() }
                Lifecycle.Event.ON_STOP -> viewModel.onAppBackgrounded()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val currentRoute = backStack.lastOrNull() ?: AppRoute.Home
    val isAuthRoute = currentRoute is AppRoute.Login ||
        currentRoute is AppRoute.Register ||
        currentRoute is AppRoute.ForgotPassword

    val localAudioPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val activeSong = musicState.currentSong
        if (uri != null && activeSong != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
                // Non-persistable URI still works for the current session
            }
            viewModel.attachLocalAudioToSong(activeSong, uri.toString())
        }
    }

    val notifPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            DevotionalNotificationHelper.sendDevotionalReminder(
                context,
                "${strings.appTitle} — ${strings.dailyBhaktiBadge}",
                "Sri Rama Jayam! Daily devotional stories & chanting await."
            )
            Toast.makeText(context, "Reminder ready!", Toast.LENGTH_SHORT).show()
        }
    }

    val anyFullPlayerOpen = isFullMusicPlayerOpen || isFullStoryPlayerOpen
    val canHandleBack = (currentUser != null || currentRoute is AppRoute.Register || currentRoute is AppRoute.ForgotPassword) && !isSplashVisible && !isAuthRestoring && (
        anyFullPlayerOpen ||
            backStack.size > 1 ||
            currentRoute != AppRoute.Home
        )
    BackHandler(enabled = canHandleBack) {
        viewModel.navigateBack()
    }

    val monthly = viewModel.monthly
    androidx.compose.runtime.LaunchedEffect(currentUser?.userId) {
        monthly.session(currentUser?.userId)
        if (currentUser == null) {
            viewModel.globalAudioController.stopAll()
            viewModel.storyNarrationService.dismissPlayer()
            viewModel.openFullScreenStoryPlayer(false)
            viewModel.openFullScreenMusicPlayer(false)
        }
    }
    val subscriber by monthly.owner.collectAsStateWithLifecycle()
    androidx.compose.runtime.LaunchedEffect(subscriber, currentUser?.userId, narrationState.currentTrack?.id) {
        val track = narrationState.currentTrack ?: return@LaunchedEffect
        if (track.itemType in setOf("story", "balala_bhakti") &&
            (subscriber == null || subscriber != currentUser?.userId)) {
            val story = track.storyId?.let(viewModel.repository::getStoryById) ?: return@LaunchedEffect
            val part = story.chapters.flatMap { it.episodes }.indexOfFirst { it.id == track.episodeId } + 1
            if (!com.example.data.StoryParts.allowed(part, false)) {
                viewModel.storyNarrationService.dismissPlayer()
                viewModel.openFullScreenStoryPlayer(false)
            }
        }
    }
    val paywall by monthly.show.collectAsStateWithLifecycle()
    if (paywall && currentUser != null) {
        val price by monthly.price.collectAsStateWithLifecycle()
        val message by monthly.message.collectAsStateWithLifecycle()
        val telugu = selectedLanguage == AppLanguage.TELUGU
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { monthly.show.value = false },
            title = { androidx.compose.material3.Text(if (telugu) "దివ్య కథలు ప్రీమియం" else "Divya Kathalu Premium") },
            text = {
                androidx.compose.foundation.layout.Column {
                    androidx.compose.material3.Text(if (telugu)
                        "ప్రతి కథలో మొదటి రెండు భాగాలు ఉచితం. మిగిలిన భాగాలను చదవడానికి, వినడానికి నెలవారీ సభ్యత్వం తీసుకోండి. రద్దు చేసే వరకు ప్రతి నెలా స్వయంగా పునరుద్ధరించబడుతుంది. Google Play లో రద్దు చేయవచ్చు."
                        else "The first two parts of every story are free. Read and listen to all parts with a monthly subscription. Renews monthly until canceled in Google Play.")
                    if (message.isNotBlank()) androidx.compose.material3.Text(message)
                    androidx.compose.material3.TextButton(onClick = { monthly.refresh() }) {
                        androidx.compose.material3.Text(if (telugu) "సభ్యత్వం పునరుద్ధరించు" else "Restore purchases")
                    }
                }
            },
            confirmButton = {
                androidx.compose.material3.Button(enabled = price.isNotBlank(), onClick = {
                    (context as? android.app.Activity)?.let { monthly.subscribe(it) }
                }) { androidx.compose.material3.Text(if (price.isBlank()) { if (telugu) "అందుబాటులో లేదు" else "Unavailable" } else if (telugu) "నెలకు $price" else "$price / month") }
            },
            dismissButton = { androidx.compose.material3.TextButton(onClick = { monthly.show.value = false }) {
                androidx.compose.material3.Text(if (telugu) "ఇప్పుడు వద్దు" else "Not now")
            } }
        )
    }
    val currentPhase = when {
        isSplashVisible -> AppPhase.SPLASH
        isAuthRestoring -> AppPhase.AUTH_RESTORING
        currentUser == null || isAuthRoute -> AppPhase.AUTH
        else -> AppPhase.MAIN
    }

    AnimatedContent(
        targetState = currentPhase,
        transitionSpec = {
            fadeIn(tween(300)) togetherWith fadeOut(tween(220))
        },
        label = "app_phase_transition"
    ) { phase ->
        when (phase) {
            AppPhase.SPLASH -> {
                SplashScreen(
                    isTelugu = selectedLanguage == AppLanguage.TELUGU,
                    isAuthRestoring = isAuthRestoring,
                    onFinished = { viewModel.dismissSplash() }
                )
            }

            AppPhase.AUTH_RESTORING -> {
                AuthSessionRestoreView(
                    appTitle = strings.appTitle,
                    isTelugu = selectedLanguage == AppLanguage.TELUGU
                )
            }

            AppPhase.AUTH -> {
                val authTarget = when (currentRoute) {
                    is AppRoute.Login, is AppRoute.Register, is AppRoute.ForgotPassword -> currentRoute
                    else -> AppRoute.Login()
                }
                AnimatedContent(
                    targetState = authTarget,
                    transitionSpec = {
                        val forward = (initialState is AppRoute.Login &&
                            (targetState is AppRoute.Register || targetState is AppRoute.ForgotPassword))
                        if (forward) {
                            (slideInHorizontally(tween(320)) { it / 3 } + fadeIn(tween(280))) togetherWith
                                (slideOutHorizontally(tween(260)) { -it / 4 } + fadeOut(tween(220)))
                        } else {
                            (slideInHorizontally(tween(320)) { -it / 3 } + fadeIn(tween(280))) togetherWith
                                (slideOutHorizontally(tween(260)) { it / 4 } + fadeOut(tween(220)))
                        }
                    },
                    label = "auth_route_transition"
                ) { authRoute ->
                    when (authRoute) {
                        is AppRoute.Login -> LoginScreen(
                            viewModel = viewModel,
                            prefilledIdentifier = authRoute.prefilledIdentifier,
                            showBackButton = currentUser != null,
                            onBack = { viewModel.navigateBack() }
                        )
                        is AppRoute.Register -> RegisterScreen(
                            viewModel = viewModel,
                            onBack = { viewModel.navigateBack() }
                        )
                        is AppRoute.ForgotPassword -> ForgotPasswordScreen(
                            viewModel = viewModel,
                            prefilledIdentifier = authRoute.prefilledIdentifier,
                            onBack = { viewModel.navigateBack() }
                        )
                        else -> Unit
                    }
                }
            }

            AppPhase.MAIN -> {
                // Exact 4 Bottom Navigation Tabs: Home, Stories, Songs, Bhakti 🙏
                val isMainTab = currentRoute is AppRoute.Home ||
                    currentRoute is AppRoute.Stories ||
                    currentRoute is AppRoute.Songs ||
                    (currentRoute is AppRoute.BhakthiAll && backStack.size == 1)

    val activeTab = when (currentRoute) {
        is AppRoute.Home -> BottomNavTab.HOME
        is AppRoute.Stories -> BottomNavTab.STORIES
        is AppRoute.Songs -> BottomNavTab.SONGS
        is AppRoute.BhakthiAll -> BottomNavTab.BHAKTI
        else -> BottomNavTab.HOME
    }

    val showMusicMiniBar = !anyFullPlayerOpen &&
        globalAudioState.activeChannel == ActiveAudioChannel.MUSIC &&
        musicState.currentSong != null
    val showStoryMiniBar = !anyFullPlayerOpen &&
        globalAudioState.activeChannel == ActiveAudioChannel.NARRATION &&
        narrationState.currentTrack != null

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useNavigationRail && isMainTab) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxHeight()
                ) {
                    BottomNavTab.entries.forEach { tab ->
                        val selected = activeTab == tab
                        val label = navLabelFor(tab, strings)
                        NavigationRailItem(
                            selected = selected,
                            onClick = { viewModel.selectBottomTab(tab) },
                            icon = { NavTabIcon(tab = tab, selected = selected, contentDescription = label) },
                            label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.testTag("nav_tab_${tab.routeId}")
                        )
                    }
                }
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    if (isMainTab && !useNavigationRail) {
                        Column {
                            if (showMusicMiniBar) {
                                MiniMusicPlayerBar(
                                    musicState = musicState,
                                    onOpenFullPlayer = { viewModel.openFullScreenMusicPlayer(true) },
                                    onTogglePlayPause = { viewModel.musicService.togglePlayPause() },
                                    onNext = { viewModel.musicService.playNext() },
                                    onDismiss = { viewModel.musicService.dismiss() }
                                )
                            } else if (showStoryMiniBar) {
                                MiniAudioPlayerBar(
                                    ttsState = narrationState,
                                    onOpenFullPlayer = { viewModel.openFullScreenStoryPlayer(true) },
                                    onTogglePlayPause = { viewModel.storyNarrationService.togglePlayPause() },
                                    onNext = { viewModel.storyNarrationService.nextSentence() },
                                    onDismiss = { viewModel.storyNarrationService.dismissPlayer() }
                                )
                            }
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                windowInsets = WindowInsets.navigationBars,
                                tonalElevation = 4.dp
                            ) {
                                BottomNavTab.entries.forEach { tab ->
                                    val selected = activeTab == tab
                                    val label = navLabelFor(tab, strings)
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { viewModel.selectBottomTab(tab) },
                                        icon = {
                                            NavTabIcon(
                                                tab = tab,
                                                selected = selected,
                                                contentDescription = label
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 1
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = DeepMaroon,
                                            selectedTextColor = DeepMaroon,
                                            indicatorColor = BrightGold.copy(alpha = 0.28f),
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        ),
                                        modifier = Modifier.testTag("nav_tab_${tab.routeId}")
                                    )
                                }
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    var lastMainRoute by remember { mutableStateOf<AppRoute>(AppRoute.Home) }
                    if (currentRoute !is AppRoute.Login &&
                        currentRoute !is AppRoute.Register &&
                        currentRoute !is AppRoute.ForgotPassword
                    ) {
                        lastMainRoute = currentRoute
                    }
                    when (val route = lastMainRoute) {
                        is AppRoute.Home -> HomeScreen(
                            viewModel = viewModel,
                            onOpenNotifications = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
                                    if (granted) {
                                        DevotionalNotificationHelper.sendDevotionalReminder(
                                            context,
                                            "${strings.appTitle} — ${strings.dailyBhaktiBadge}",
                                            "Sri Rama Jayam! Today's story and panchangam are ready."
                                        )
                                        Toast.makeText(context, "Reminder sent!", Toast.LENGTH_SHORT).show()
                                    } else {
                                        notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                } else {
                                    DevotionalNotificationHelper.sendDevotionalReminder(
                                        context,
                                        "${strings.appTitle} — ${strings.dailyBhaktiBadge}",
                                        "Sri Rama Jayam! Today's story and panchangam are ready."
                                    )
                                    Toast.makeText(context, "Reminder sent!", Toast.LENGTH_SHORT).show()
                                }
                            }
                        )
                        is AppRoute.Stories -> StoryLibraryScreen(
                            viewModel = viewModel,
                            initialCategoryId = route.initialCategoryId
                        )
                        is AppRoute.StoryDetail -> StoryDetailScreen(
                            viewModel = viewModel,
                            storyId = route.storyId,
                            initialChapterId = route.initialChapterId,
                            initialEpisodeId = route.initialEpisodeId,
                            onBack = { viewModel.navigateBack() }
                        )
                        is AppRoute.Songs -> MusicStudioScreen(viewModel = viewModel)
                        is AppRoute.Search -> GlobalSearchScreen(
                            viewModel = viewModel,
                            showBackButton = currentUser != null,
                            onBack = { viewModel.navigateBack() }
                        )
                        is AppRoute.Favorites -> FavoritesScreen(
                            viewModel = viewModel,
                            onBack = { viewModel.navigateBack() }
                        )
                        is AppRoute.Settings -> SettingsAndOfflineScreen(
                            viewModel = viewModel,
                            onBack = { viewModel.navigateBack() }
                        )
                        is AppRoute.Profile -> AccountProfileScreen(
                            viewModel = viewModel,
                            onBack = { viewModel.navigateBack() }
                        )
                        is AppRoute.Panchangam -> PanchangamScreen(
                            viewModel = viewModel,
                            onBack = { viewModel.navigateBack() }
                        )
                        is AppRoute.Japamala -> JapamalaScreen(viewModel = viewModel, onBack = { viewModel.navigateBack() })
                        is AppRoute.DailyPooja -> DailyPoojaScreen(viewModel = viewModel, onBack = { viewModel.navigateBack() })
                        is AppRoute.AiAssistant -> AiAssistantScreen(viewModel = viewModel, onBack = { viewModel.navigateBack() })
                        is AppRoute.TempleExplorer -> TempleExplorerScreen(viewModel = viewModel, onBack = { viewModel.navigateBack() })
                        is AppRoute.TempleDetail -> TempleDetailScreen(
                            viewModel = viewModel,
                            templeId = route.templeId,
                            onBack = { viewModel.navigateBack() }
                        )
                        is AppRoute.KidsMode -> KidsBhaktiModeScreen(viewModel = viewModel, onBack = { viewModel.navigateBack() })
                        is AppRoute.DrushyaKathaluList -> DrushyaKathaluListScreen(viewModel = viewModel, onBack = { viewModel.navigateBack() })
                        is AppRoute.AnimatedStories -> AnimatedStoryModeScreen(
                            viewModel = viewModel,
                            initialStoryId = route.initialStoryId,
                            onBack = { viewModel.navigateBack() }
                        )
                        is AppRoute.BhaktiSevaluList -> BhaktiSevaluListScreen(viewModel = viewModel, onBack = { viewModel.navigateBack() })
                        is AppRoute.BhaktiSevaDetail -> BhaktiSevaDetailScreen(
                            viewModel = viewModel,
                            sevaId = route.sevaId,
                            onBack = { viewModel.navigateBack() }
                        )
                        is AppRoute.DeityGallery -> DeityGalleryScreen(
                            viewModel = viewModel,
                            initialDeityKey = route.initialDeityKey,
                            onBack = { viewModel.navigateBack() }
                        )
                        is AppRoute.Wallpapers -> WallpapersScreen(viewModel = viewModel, onBack = { viewModel.navigateBack() })
                        is AppRoute.Quizzes -> QuizzesScreen(viewModel = viewModel, onBack = { viewModel.navigateBack() })
                        is AppRoute.PrayerJournal -> PrayerJournalScreen(viewModel = viewModel, onBack = { viewModel.navigateBack() })
                        is AppRoute.VrathamTracker -> VrathamTrackerScreen(viewModel = viewModel, onBack = { viewModel.navigateBack() })
                        is AppRoute.Login, is AppRoute.Register, is AppRoute.ForgotPassword -> Unit
                        is AppRoute.BhakthiAll -> BhakthiAllScreen(
                            viewModel = viewModel,
                            showBackButton = backStack.size > 1,
                            onBack = { viewModel.navigateBack() }
                        )
                        is AppRoute.BhakthiDetail -> BhakthiDetailScreen(
                            viewModel = viewModel,
                            itemId = route.itemId,
                            onBack = { viewModel.navigateBack() }
                        )
                        is AppRoute.SadhanaiAll -> SadhanaiAllScreen(
                            viewModel = viewModel,
                            onBack = { viewModel.navigateBack() }
                        )
                        is AppRoute.SadhanaiDetail -> SadhanaiDetailScreen(
                            viewModel = viewModel,
                            activityId = route.activityId,
                            onBack = { viewModel.navigateBack() }
                        )
                    }

                    // Show Mini Player on secondary screens as well when active
                    val hideMiniPlayerOnScreen = currentRoute is AppRoute.AiAssistant ||
                        currentRoute is AppRoute.Login ||
                        currentRoute is AppRoute.Register ||
                        currentRoute is AppRoute.ForgotPassword
                    if (!isMainTab && !hideMiniPlayerOnScreen) {
                        if (showMusicMiniBar) {
                            MiniMusicPlayerBar(
                                musicState = musicState,
                                onOpenFullPlayer = { viewModel.openFullScreenMusicPlayer(true) },
                                onTogglePlayPause = { viewModel.musicService.togglePlayPause() },
                                onNext = { viewModel.musicService.playNext() },
                                onDismiss = { viewModel.musicService.dismiss() },
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 14.dp)
                            )
                        } else if (showStoryMiniBar) {
                            MiniAudioPlayerBar(
                                ttsState = narrationState,
                                onOpenFullPlayer = { viewModel.openFullScreenStoryPlayer(true) },
                                onTogglePlayPause = { viewModel.storyNarrationService.togglePlayPause() },
                                onNext = { viewModel.storyNarrationService.nextSentence() },
                                onDismiss = { viewModel.storyNarrationService.dismissPlayer() },
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 14.dp)
                            )
                        }
                    }
                }
            }
        }

        // Full-Screen Dedicated Music Player Overlay (MediaPlayer — NEVER TTS)
        AnimatedVisibility(
            visible = isFullMusicPlayerOpen && musicState.currentSong != null,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut()
        ) {
            FullScreenMusicPlayerOverlay(
                musicState = musicState,
                onClose = { viewModel.openFullScreenMusicPlayer(false) },
                onTogglePlayPause = { viewModel.musicService.togglePlayPause() },
                onStop = { viewModel.musicService.stop() },
                onPrevious = { viewModel.musicService.playPrevious() },
                onNext = { viewModel.musicService.playNext() },
                onSeek = { viewModel.musicService.seekTo(it) },
                onVolumeChange = { viewModel.musicService.setVolume(it) },
                onToggleShuffle = { viewModel.musicService.toggleShuffle() },
                onCycleRepeat = { viewModel.musicService.cycleRepeatMode() },
                onSetSleepTimer = { viewModel.musicService.setSleepTimerMinutes(it) },
                onRetry = { viewModel.musicService.retry() },
                onAttachLocalAudio = { localAudioPicker.launch(arrayOf("audio/*")) }
            )
        }

        // Full-Screen Dedicated Story Narration Player Overlay
        AnimatedVisibility(
            visible = isFullStoryPlayerOpen && narrationState.currentTrack != null,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut()
        ) {
            FullScreenAudioPlayerOverlay(
                ttsState = narrationState,
                onClose = { viewModel.openFullScreenStoryPlayer(false) },
                onTogglePlayPause = { viewModel.storyNarrationService.togglePlayPause() },
                onStop = { viewModel.storyNarrationService.stop() },
                onRestart = { viewModel.storyNarrationService.restart() },
                onRetry = { viewModel.storyNarrationService.retry() },
                onPreviousEpisode = { viewModel.playAdjacentStoryEpisode(-1) },
                onNextEpisode = { viewModel.playAdjacentStoryEpisode(1) },
                onPrevious = { viewModel.storyNarrationService.previousSentence() },
                onNext = { viewModel.storyNarrationService.nextSentence() },
                onSeek = { viewModel.storyNarrationService.seekToSentence(it) },
                onSeekMs = { viewModel.storyNarrationService.seekToPositionMs(it) },
                onSpeedChange = { viewModel.setNarrationSpeed(it) },
                onVolumeChange = { viewModel.setNarrationVolume(it) },
                onVoiceGenderChange = { viewModel.setNarrationVoiceGender(it) },
                onToggleRepeat = { viewModel.storyNarrationService.toggleRepeat() },
                onToggleAutoNext = { viewModel.storyNarrationService.toggleAutoNext() },
                onToggleTanpura = { viewModel.storyNarrationService.toggleTanpuraDrone() },
                onSetSleepTimer = { viewModel.storyNarrationService.setSleepTimerMinutes(it) },
                onInstallTeluguVoice = {
                    try {
                        context.startActivity(viewModel.createInstallTeluguVoiceIntent())
                    } catch (_: Exception) {
                        Toast.makeText(context, "Unable to open TTS settings.", Toast.LENGTH_SHORT).show()
                    }
                }
            )
        }
    }
            }
        }
    }
}

private enum class AppPhase {
    SPLASH,
    AUTH_RESTORING,
    AUTH,
    MAIN
}

@Composable
private fun AuthSessionRestoreView(
    appTitle: String,
    isTelugu: Boolean
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("auth_restoring_view"),
        contentAlignment = Alignment.Center
    ) {
        DevotionalBackground()
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            DiyaAnimation(size = 96.dp)
            AuthLoadingAnimation(size = 40.dp, ringColor = AuthTempleGold)
            Spacer(Modifier.height(2.dp))
            Text(
                text = appTitle,
                style = MaterialTheme.typography.headlineSmall,
                color = AuthWarmIvory,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (isTelugu) "మీ సెషన్ పునరుద్ధరిస్తున్నాము..." else "Restoring your session...",
                style = MaterialTheme.typography.bodyMedium,
                color = AuthTempleGold.copy(alpha = 0.92f)
            )
        }
    }
}

@Composable
private fun NavTabIcon(
    tab: BottomNavTab,
    selected: Boolean,
    contentDescription: String
) {
    when (tab) {
        BottomNavTab.HOME -> Icon(
            imageVector = if (selected) Icons.Filled.Home else Icons.Outlined.Home,
            contentDescription = contentDescription,
            modifier = Modifier.size(24.dp)
        )
        BottomNavTab.STORIES -> Icon(
            imageVector = if (selected) Icons.Filled.AutoStories else Icons.Outlined.AutoStories,
            contentDescription = contentDescription,
            modifier = Modifier.size(24.dp)
        )
        BottomNavTab.SONGS -> Icon(
            imageVector = if (selected) Icons.Filled.MusicNote else Icons.Outlined.MusicNote,
            contentDescription = contentDescription,
            modifier = Modifier.size(24.dp)
        )
        BottomNavTab.BHAKTI -> Icon(
            painter = painterResource(
                if (selected) R.drawable.ic_nav_bhakti_namaste_filled
                else R.drawable.ic_nav_bhakti_namaste_outlined
            ),
            contentDescription = contentDescription,
            modifier = Modifier.size(24.dp)
        )
    }
}

private fun navLabelFor(tab: BottomNavTab, strings: AppStrings): String {
    return when (tab) {
        BottomNavTab.HOME -> strings.navHome
        BottomNavTab.STORIES -> strings.navStories
        BottomNavTab.SONGS -> strings.navSongs
        BottomNavTab.BHAKTI -> strings.navBhakti
    }
}
