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
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Search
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.AppRoute
import com.example.model.BottomNavTab
import com.example.service.AppStrings
import com.example.service.DevotionalNotificationHelper
import com.example.service.LocalAppStrings
import com.example.ui.components.FullScreenAudioPlayerOverlay
import com.example.ui.components.FullScreenMusicPlayerOverlay
import com.example.ui.components.MiniAudioPlayerBar
import com.example.ui.components.MiniMusicPlayerBar
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.AnimatedStoryModeScreen
import com.example.ui.screens.DailyPoojaScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.GlobalSearchScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.JapamalaScreen
import com.example.ui.screens.KidsBhaktiModeScreen
import com.example.ui.screens.MusicStudioScreen
import com.example.ui.screens.PanchangamScreen
import com.example.ui.screens.PrayerJournalScreen
import com.example.ui.screens.QuizzesScreen
import com.example.ui.screens.SettingsAndOfflineScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StoryDetailScreen
import com.example.ui.screens.StoryLibraryScreen
import com.example.ui.screens.TempleDetailScreen
import com.example.ui.screens.TempleExplorerScreen
import com.example.ui.screens.VrathamTrackerScreen
import com.example.ui.screens.WallpapersScreen
import com.example.ui.theme.BrightGold
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.DivyaKathaluTheme
import com.example.viewmodel.DivyaKathaluViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        DevotionalNotificationHelper.ensureChannel(this)

        setContent {
            val viewModel: DivyaKathaluViewModel = viewModel()
            val settings by viewModel.userSettings.collectAsStateWithLifecycle()
            val appStrings by viewModel.appStrings.collectAsStateWithLifecycle()

            CompositionLocalProvider(LocalAppStrings provides appStrings) {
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
    val strings = LocalAppStrings.current
    val isSplashVisible by viewModel.isSplashVisible.collectAsStateWithLifecycle()
    val backStack by viewModel.backStack.collectAsStateWithLifecycle()
    val narrationState by viewModel.storyNarrationState.collectAsStateWithLifecycle()
    val musicState by viewModel.musicState.collectAsStateWithLifecycle()
    val isFullStoryPlayerOpen by viewModel.isFullScreenStoryPlayerOpen.collectAsStateWithLifecycle()
    val isFullMusicPlayerOpen by viewModel.isFullScreenMusicPlayerOpen.collectAsStateWithLifecycle()

    val currentRoute = backStack.lastOrNull() ?: AppRoute.Home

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
    BackHandler(enabled = !isSplashVisible && (anyFullPlayerOpen || backStack.size > 1 || currentRoute != AppRoute.Home)) {
        viewModel.navigateBack()
    }

    if (isSplashVisible) {
        SplashScreen(onFinished = { viewModel.dismissSplash() })
        return
    }

    // 5 Main Bottom Tabs: Home, Stories, Songs, Search, Favorites (opens directly to Home — zero authentication)
    val isMainTab = currentRoute is AppRoute.Home ||
        currentRoute is AppRoute.Stories ||
        currentRoute is AppRoute.Songs ||
        (currentRoute is AppRoute.Search && backStack.size == 1) ||
        currentRoute is AppRoute.Favorites

    val activeTab = when (currentRoute) {
        is AppRoute.Home -> BottomNavTab.HOME
        is AppRoute.Stories -> BottomNavTab.STORIES
        is AppRoute.Songs -> BottomNavTab.SONGS
        is AppRoute.Search -> BottomNavTab.SEARCH
        is AppRoute.Favorites -> BottomNavTab.FAVORITES
        else -> BottomNavTab.HOME
    }

    val showMusicMiniBar = musicState.currentSong != null && !anyFullPlayerOpen &&
        (musicState.isPlaying || narrationState.currentTrack == null || !narrationState.isPlaying)
    val showStoryMiniBar = !showMusicMiniBar && narrationState.currentTrack != null && !anyFullPlayerOpen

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
                            icon = { Icon(navIconFor(tab, selected), contentDescription = label) },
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
                                            Icon(
                                                imageVector = navIconFor(tab, selected),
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
                    when (val route = currentRoute) {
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
                            showBackButton = backStack.size > 1,
                            onBack = { viewModel.navigateBack() }
                        )
                        is AppRoute.Favorites -> FavoritesScreen(viewModel = viewModel)
                        is AppRoute.Settings, is AppRoute.Profile -> SettingsAndOfflineScreen(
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
                        is AppRoute.AnimatedStories -> AnimatedStoryModeScreen(viewModel = viewModel, onBack = { viewModel.navigateBack() })
                        is AppRoute.Wallpapers -> WallpapersScreen(viewModel = viewModel, onBack = { viewModel.navigateBack() })
                        is AppRoute.Quizzes -> QuizzesScreen(viewModel = viewModel, onBack = { viewModel.navigateBack() })
                        is AppRoute.PrayerJournal -> PrayerJournalScreen(viewModel = viewModel, onBack = { viewModel.navigateBack() })
                        is AppRoute.VrathamTracker -> VrathamTrackerScreen(viewModel = viewModel, onBack = { viewModel.navigateBack() })
                    }

                    // Show Mini Player on secondary screens as well when active
                    if (!isMainTab && currentRoute !is AppRoute.AiAssistant) {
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

private fun navIconFor(tab: BottomNavTab, selected: Boolean): ImageVector {
    return when (tab) {
        BottomNavTab.HOME -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
        BottomNavTab.STORIES -> if (selected) Icons.Filled.AutoStories else Icons.Outlined.AutoStories
        BottomNavTab.SONGS -> if (selected) Icons.Filled.MusicNote else Icons.Outlined.MusicNote
        BottomNavTab.SEARCH -> if (selected) Icons.Filled.Search else Icons.Outlined.Search
        BottomNavTab.FAVORITES -> if (selected) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder
    }
}

private fun navLabelFor(tab: BottomNavTab, strings: AppStrings): String {
    return when (tab) {
        BottomNavTab.HOME -> strings.navHome
        BottomNavTab.STORIES -> strings.navStories
        BottomNavTab.SONGS -> strings.navSongs
        BottomNavTab.SEARCH -> strings.navSearch
        BottomNavTab.FAVORITES -> strings.navFavorites
    }
}
