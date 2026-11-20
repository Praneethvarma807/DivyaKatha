package com.example

import android.Manifest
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
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Person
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
import com.example.service.DevotionalNotificationHelper
import com.example.ui.components.FullScreenAudioPlayerOverlay
import com.example.ui.components.MiniAudioPlayerBar
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.AnimatedStoryModeScreen
import com.example.ui.screens.DailyPoojaScreen
import com.example.ui.screens.GlobalSearchScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.JapamalaScreen
import com.example.ui.screens.KidsBhaktiModeScreen
import com.example.ui.screens.MusicStudioScreen
import com.example.ui.screens.PanchangamScreen
import com.example.ui.screens.ProfileAndLibraryScreen
import com.example.ui.screens.QuizzesScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StoryDetailScreen
import com.example.ui.screens.StoryLibraryScreen
import com.example.ui.screens.TempleExplorerScreen
import com.example.ui.screens.WallpapersScreen
import com.example.ui.theme.BrightGold
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.DivyaKathaluTheme
import com.example.ui.theme.SaffronOrange
import com.example.ui.theme.TempleMaroonDark
import com.example.viewmodel.DivyaKathaluViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        DevotionalNotificationHelper.ensureChannel(this)

        setContent {
            val viewModel: DivyaKathaluViewModel = viewModel()
            val settings by viewModel.userSettings.collectAsStateWithLifecycle()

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

@Composable
private fun DivyaKathaluRootApp(viewModel: DivyaKathaluViewModel) {
    val context = LocalContext.current
    val isSplashVisible by viewModel.isSplashVisible.collectAsStateWithLifecycle()
    val backStack by viewModel.backStack.collectAsStateWithLifecycle()
    val ttsState by viewModel.ttsState.collectAsStateWithLifecycle()
    val isFullPlayerOpen by viewModel.isFullScreenPlayerOpen.collectAsStateWithLifecycle()

    val currentRoute = backStack.lastOrNull() ?: AppRoute.Home

    val notifPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            DevotionalNotificationHelper.sendDevotionalReminder(
                context,
                "దివ్య కథలు — భక్తి స్మరణ",
                "నేటి శ్రీరామ నామస్మరణ & నిత్య పూజ కోసం శుభ సమయం!"
            )
            Toast.makeText(context, "భక్తి నోటిఫికేషన్ సిద్ధంగా ఉంది!", Toast.LENGTH_SHORT).show()
        }
    }

    // Top-level back handler when on non-Home bottom tab or full-screen audio player
    BackHandler(enabled = !isSplashVisible && (isFullPlayerOpen || backStack.size > 1 || currentRoute != AppRoute.Home)) {
        viewModel.navigateBack()
    }

    if (isSplashVisible) {
        SplashScreen(onFinished = { viewModel.dismissSplash() })
        return
    }

    val isMainTab = currentRoute is AppRoute.Home ||
        currentRoute is AppRoute.Stories ||
        currentRoute is AppRoute.Songs ||
        currentRoute is AppRoute.Panchangam ||
        currentRoute is AppRoute.Profile

    val activeTab = when (currentRoute) {
        is AppRoute.Home -> BottomNavTab.HOME
        is AppRoute.Stories -> BottomNavTab.STORIES
        is AppRoute.Songs -> BottomNavTab.SONGS
        is AppRoute.Panchangam -> BottomNavTab.PANCHANGAM
        is AppRoute.Profile -> BottomNavTab.PROFILE
        else -> BottomNavTab.HOME
    }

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
                        NavigationRailItem(
                            selected = selected,
                            onClick = { viewModel.selectBottomTab(tab) },
                            icon = { Icon(navIconFor(tab, selected), contentDescription = tab.labelTelugu) },
                            label = { Text(tab.labelTelugu, style = MaterialTheme.typography.labelSmall) },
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
                            if (ttsState.currentTrack != null && !isFullPlayerOpen) {
                                MiniAudioPlayerBar(
                                    ttsState = ttsState,
                                    onOpenFullPlayer = { viewModel.openFullScreenPlayer(true) },
                                    onTogglePlayPause = { viewModel.ttsEngine.togglePlayPause() },
                                    onNext = { viewModel.ttsEngine.nextSentence() },
                                    onDismiss = { viewModel.ttsEngine.dismissPlayer() }
                                )
                            }
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                windowInsets = WindowInsets.navigationBars,
                                tonalElevation = 4.dp
                            ) {
                                BottomNavTab.entries.forEach { tab ->
                                    val selected = activeTab == tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { viewModel.selectBottomTab(tab) },
                                        icon = {
                                            Icon(
                                                imageVector = navIconFor(tab, selected),
                                                contentDescription = tab.labelTelugu
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = tab.labelTelugu,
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
                                            "దివ్య కథలు — నేటి భక్తి సందేశం",
                                            "శ్రీరామ జయం! నేటి కథ మరియు పంచాంగం సిద్ధంగా ఉన్నాయి."
                                        )
                                        Toast.makeText(context, "భక్తి రిమైండర్ పంపబడింది!", Toast.LENGTH_SHORT).show()
                                    } else {
                                        notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                } else {
                                    DevotionalNotificationHelper.sendDevotionalReminder(
                                        context,
                                        "దివ్య కథలు — నేటి భక్తి సందేశం",
                                        "శ్రీరామ జయం! నేటి కథ మరియు పంచాంగం సిద్ధంగా ఉన్నాయి."
                                    )
                                    Toast.makeText(context, "భక్తి రిమైండర్ పంపబడింది!", Toast.LENGTH_SHORT).show()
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
                        is AppRoute.Panchangam -> PanchangamScreen(viewModel = viewModel)
                        is AppRoute.Profile -> ProfileAndLibraryScreen(viewModel = viewModel)
                        is AppRoute.Japamala -> JapamalaScreen(viewModel = viewModel, onBack = { viewModel.navigateBack() })
                        is AppRoute.DailyPooja -> DailyPoojaScreen(viewModel = viewModel, onBack = { viewModel.navigateBack() })
                        is AppRoute.AiAssistant -> AiAssistantScreen(viewModel = viewModel, onBack = { viewModel.navigateBack() })
                        is AppRoute.TempleExplorer -> TempleExplorerScreen(viewModel = viewModel, onBack = { viewModel.navigateBack() })
                        is AppRoute.KidsMode -> KidsBhaktiModeScreen(viewModel = viewModel, onBack = { viewModel.navigateBack() })
                        is AppRoute.AnimatedStories -> AnimatedStoryModeScreen(viewModel = viewModel, onBack = { viewModel.navigateBack() })
                        is AppRoute.Wallpapers -> WallpapersScreen(viewModel = viewModel, onBack = { viewModel.navigateBack() })
                        is AppRoute.Quizzes -> QuizzesScreen(viewModel = viewModel, onBack = { viewModel.navigateBack() })
                        is AppRoute.Search -> GlobalSearchScreen(viewModel = viewModel, onBack = { viewModel.navigateBack() })
                    }

                    // Show Mini Player on secondary screens as well when audio is active
                    if (!isMainTab && ttsState.currentTrack != null && !isFullPlayerOpen && currentRoute !is AppRoute.AiAssistant) {
                        MiniAudioPlayerBar(
                            ttsState = ttsState,
                            onOpenFullPlayer = { viewModel.openFullScreenPlayer(true) },
                            onTogglePlayPause = { viewModel.ttsEngine.togglePlayPause() },
                            onNext = { viewModel.ttsEngine.nextSentence() },
                            onDismiss = { viewModel.ttsEngine.dismissPlayer() },
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 14.dp)
                        )
                    }
                }
            }
        }

        // Full-Screen Premium Audio Player Overlay
        AnimatedVisibility(
            visible = isFullPlayerOpen && ttsState.currentTrack != null,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut()
        ) {
            FullScreenAudioPlayerOverlay(
                ttsState = ttsState,
                onClose = { viewModel.openFullScreenPlayer(false) },
                onTogglePlayPause = { viewModel.ttsEngine.togglePlayPause() },
                onStop = { viewModel.ttsEngine.stop() },
                onPrevious = { viewModel.ttsEngine.previousSentence() },
                onNext = { viewModel.ttsEngine.nextSentence() },
                onSeek = { viewModel.ttsEngine.seekToSentence(it) },
                onSpeedChange = { viewModel.ttsEngine.setPlaybackSpeed(it) },
                onVoiceGenderChange = { viewModel.ttsEngine.setVoiceGender(it) },
                onToggleRepeat = { viewModel.ttsEngine.toggleRepeat() },
                onToggleAutoNext = { viewModel.ttsEngine.toggleAutoNext() },
                onToggleTanpura = { viewModel.ttsEngine.toggleTanpuraDrone() },
                onSetSleepTimer = { viewModel.ttsEngine.setSleepTimerMinutes(it) },
                onInstallTeluguVoice = {
                    try {
                        context.startActivity(viewModel.createInstallTeluguVoiceIntent())
                    } catch (_: Exception) {
                        Toast.makeText(context, "TTS సెట్టింగ్స్ తెరవలేకపోయాము.", Toast.LENGTH_SHORT).show()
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
        BottomNavTab.PANCHANGAM -> if (selected) Icons.Filled.CalendarMonth else Icons.Outlined.CalendarMonth
        BottomNavTab.PROFILE -> if (selected) Icons.Filled.Person else Icons.Outlined.Person
    }
}
