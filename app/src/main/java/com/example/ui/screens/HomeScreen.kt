package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.model.AppLanguage
import com.example.model.AppRoute
import com.example.model.Story
import com.example.service.LocalAppStrings
import com.example.ui.components.SectionHeader
import com.example.ui.components.TempleCard
import com.example.ui.theme.BrightGold
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.LocalDevotionalColors
import com.example.ui.theme.SaffronGlow
import com.example.ui.theme.SaffronOrange
import com.example.ui.theme.SoftIvory
import com.example.ui.theme.TempleGold
import com.example.ui.theme.TempleMaroonDark
import com.example.viewmodel.DivyaKathaluViewModel
import java.util.Calendar

private data class QuickModuleItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color,
    val route: AppRoute,
    val testTag: String
)

@Composable
fun HomeScreen(
    viewModel: DivyaKathaluViewModel,
    onOpenNotifications: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val devotional = LocalDevotionalColors.current
    val strings = LocalAppStrings.current
    val selectedLanguage by viewModel.selectedLanguage.collectAsStateWithLifecycle()
    val readingProgress by viewModel.readingProgress.collectAsStateWithLifecycle()
    val audioProgress by viewModel.audioProgress.collectAsStateWithLifecycle()
    val panchangam by viewModel.panchangam.collectAsStateWithLifecycle()
    val settings by viewModel.userSettings.collectAsStateWithLifecycle()

    val daily = remember { viewModel.repository.getTodayDevotional() }
    val greeting = remember(selectedLanguage) {
        val hr = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        if (selectedLanguage == AppLanguage.TELUGU) {
            when (hr) {
                in 4..11 -> "శుభోదయం • శ్రీరామ జయం"
                in 12..16 -> "శుభ మధ్యాహ్నం • ఓం నమో నారాయణాయ"
                in 17..20 -> "శుభ సాయంత్రం • ఓం నమః శివాయ"
                else -> "శుభ రాత్రి • హరి స్మరణ"
            }
        } else {
            when (hr) {
                in 4..11 -> "Subhodayam • Sri Rama Jayam"
                in 12..16 -> "Om Namo Narayanaya"
                in 17..20 -> "Subha Sayantram • Om Namah Shivaya"
                else -> "Subha Ratri • Hari Smarana"
            }
        }
    }

    val quickModules = remember(strings) {
        listOf(
            QuickModuleItem(strings.japamalaLabel, "108 Beads", Icons.Default.SelfImprovement, Color(0xFFD84315), AppRoute.Japamala, "quick_japamala"),
            QuickModuleItem(strings.dailyPoojaLabel, "Aarti & Stotras", Icons.Default.LocalFireDepartment, Color(0xFF8E24AA), AppRoute.DailyPooja, "quick_daily_pooja"),
            QuickModuleItem(strings.panchangamLabel, strings.festivalCalendarLabel, Icons.Default.CalendarMonth, Color(0xFF00695C), AppRoute.Panchangam, "quick_panchangam"),
            QuickModuleItem(strings.templeExplorerLabel, "Sacred Temples", Icons.Default.AccountBalance, Color(0xFF283593), AppRoute.TempleExplorer, "quick_temples"),
            QuickModuleItem(strings.kidsModeLabel, "Kids & Stories", Icons.Default.ChildCare, Color(0xFF00838F), AppRoute.KidsMode, "quick_kids_mode"),
            QuickModuleItem(strings.animatedStoriesLabel, "Visual Mode", Icons.Default.Movie, Color(0xFFC62828), AppRoute.AnimatedStories, "quick_animated_stories"),
            QuickModuleItem(strings.navSongs, "Keerthanas", Icons.Default.MusicNote, Color(0xFFEF6C00), AppRoute.Songs, "quick_songs"),
            QuickModuleItem(strings.wallpapersLabel, "Devotional Art", Icons.Default.Wallpaper, Color(0xFF6A1B9A), AppRoute.Wallpapers, "quick_wallpapers"),
            QuickModuleItem(strings.quizzesLabel, "Daily Quiz", Icons.Default.Quiz, Color(0xFF2E7D32), AppRoute.Quizzes, "quick_quizzes"),
            QuickModuleItem("ప్రార్థన డైరీ", "Prayer Journal", Icons.Default.EditNote, Color(0xFF5D4037), AppRoute.PrayerJournal, "quick_prayer_journal"),
            QuickModuleItem("వ్రతాల ట్రాకర్", "Vratham Tracker", Icons.Default.EventAvailable, Color(0xFF00796B), AppRoute.VrathamTracker, "quick_vratham_tracker"),
            QuickModuleItem(strings.aiAssistantLabel, "Bhakti Q&A", Icons.Default.AutoAwesome, Color(0xFFAD1457), AppRoute.AiAssistant, "quick_ai_assistant")
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("home_screen"),
        contentPadding = PaddingValues(bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Temple Header Banner (Direct open — zero login/auth)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(TempleMaroonDark, DeepMaroon)))
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(R.drawable.img_app_icon_foreground_1795150291640),
                            contentDescription = strings.appTitle,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.appTitle,
                                style = MaterialTheme.typography.headlineMedium,
                                color = BrightGold,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = greeting,
                                style = MaterialTheme.typography.labelMedium,
                                color = SoftIvory.copy(alpha = 0.88f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = { viewModel.navigateTo(AppRoute.Search) },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("home_search_button")
                        ) {
                            Icon(Icons.Default.Search, contentDescription = strings.navSearch, tint = BrightGold)
                        }
                        IconButton(
                            onClick = onOpenNotifications,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("home_notifications_button")
                        ) {
                            Icon(Icons.Default.Notifications, contentDescription = strings.remindersTitle, tint = SoftIvory)
                        }
                        IconButton(
                            onClick = { viewModel.navigateTo(AppRoute.Settings) },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("home_settings_button")
                        ) {
                            Icon(Icons.Default.Settings, contentDescription = strings.settingsTitle, tint = BrightGold)
                        }
                    }

                    // Compact Panchangam & Language Strip
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.10f),
                        border = BorderStroke(1.dp, TempleGold.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.navigateTo(AppRoute.Panchangam) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${panchangam.vaaramTelugu} • ${panchangam.tithiTelugu}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = BrightGold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${panchangam.nakshatramTelugu} • ${panchangam.rahukalam}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SoftIvory.copy(alpha = 0.85f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = BrightGold.copy(alpha = 0.22f),
                                    modifier = Modifier.clickable { viewModel.navigateTo(AppRoute.Settings) }
                                ) {
                                    Text(
                                        text = selectedLanguage.nativeName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BrightGold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = SaffronOrange
                                ) {
                                    Text(
                                        text = "${settings.readingStreakDays}d",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SoftIvory,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Daily Bhakti Card (Quote, Daily Slokam, Daily Mantra, Daily Deity, Festival Note & Daily Story)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.5.dp, devotional.goldBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Box {
                    Image(
                        painter = painterResource(daily.imageRes),
                        contentDescription = strings.dailyBhaktiBadge,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .matchParentSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        TempleMaroonDark.copy(alpha = 0.48f),
                                        TempleMaroonDark.copy(alpha = 0.84f),
                                        TempleMaroonDark.copy(alpha = 0.96f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = BrightGold.copy(alpha = 0.22f),
                                border = BorderStroke(1.dp, BrightGold.copy(alpha = 0.7f))
                            ) {
                                Text(
                                    text = strings.dailyBhaktiBadge,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = BrightGold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                            IconButton(
                                onClick = {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            "${strings.appTitle} — ${strings.dailyBhaktiBadge}:\n${daily.quoteTelugu}\n(${daily.quoteSourceTelugu})\n\n${strings.dailySlokamLabel}: ${daily.dailySlokamTelugu}\n${strings.dailyMantraLabel}: ${daily.dailyMantraTelugu}"
                                        )
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, strings.shareLabel))
                                },
                                modifier = Modifier.size(44.dp)
                            ) {
                                Icon(Icons.Default.Share, contentDescription = strings.shareLabel, tint = BrightGold)
                            }
                        }

                        if (daily.dailyDeityTelugu.isNotBlank()) {
                            Text(
                                text = "${strings.dailyDeityLabel}: ${daily.dailyDeityTelugu}",
                                style = MaterialTheme.typography.labelMedium,
                                color = SaffronGlow
                            )
                        }

                        Text(
                            text = "“${daily.quoteTelugu}”",
                            style = MaterialTheme.typography.titleMedium,
                            color = SoftIvory,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "— ${daily.quoteSourceTelugu}",
                            style = MaterialTheme.typography.labelMedium,
                            color = BrightGold
                        )

                        if (daily.dailySlokamTelugu.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White.copy(alpha = 0.09f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                    Text(strings.dailySlokamLabel, style = MaterialTheme.typography.labelSmall, color = BrightGold)
                                    Text(
                                        text = daily.dailySlokamTelugu,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SoftIvory
                                    )
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White.copy(alpha = 0.12f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(strings.dailyMantraLabel, style = MaterialTheme.typography.labelSmall, color = SaffronGlow)
                                    Text(
                                        text = daily.dailyMantraTelugu,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = SoftIvory
                                    )
                                }
                                IconButton(
                                    onClick = { viewModel.storyNarrationService.speakSingleMantra(daily.dailyMantraTelugu) },
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = strings.dailyMantraLabel, tint = BrightGold)
                                }
                            }
                        }

                        if (daily.upcomingFestivalNoteTelugu.isNotBlank()) {
                            Text(
                                text = "${strings.festivalCalendarLabel}: ${daily.upcomingFestivalNoteTelugu}",
                                style = MaterialTheme.typography.labelSmall,
                                color = BrightGold.copy(alpha = 0.9f)
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    viewModel.navigateTo(
                                        AppRoute.StoryDetail(
                                            storyId = daily.featuredStoryId,
                                            initialEpisodeId = daily.featuredEpisodeId
                                        )
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = BrightGold, contentColor = TempleMaroonDark),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.testTag("daily_story_open_button")
                            ) {
                                Icon(Icons.Default.AutoStories, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.readTodayStory)
                            }
                        }
                    }
                }
            }
        }

        // 3. Continue Listening Section
        if (audioProgress.isNotEmpty()) {
            item {
                SectionHeader(titleTelugu = strings.continueListening)
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(audioProgress.take(6), key = { it.trackId }) { item ->
                        TempleCard(
                            modifier = Modifier.width(248.dp),
                            onClick = { viewModel.playResumeAudioProgress(item) }
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = CircleShape,
                                    color = DeepMaroon,
                                    modifier = Modifier.size(42.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Default.GraphicEq, contentDescription = null, tint = BrightGold)
                                    }
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.titleTelugu, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(item.subtitleTelugu, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                                }
                                Icon(Icons.Default.PlayArrow, contentDescription = strings.resumeLabel, tint = SaffronOrange)
                            }
                            Spacer(Modifier.height(10.dp))
                            val pct = when {
                                item.durationMs > 0L -> (item.positionMs.toFloat() / item.durationMs.toFloat())
                                item.totalSentences > 0 -> (item.sentenceIndex + 1).toFloat() / item.totalSentences
                                else -> 0f
                            }
                            LinearProgressIndicator(
                                progress = { pct.coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = SaffronOrange
                            )
                        }
                    }
                }
            }
        }

        // 4. Continue Reading Section
        if (readingProgress.isNotEmpty()) {
            item {
                SectionHeader(titleTelugu = strings.continueReading)
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(readingProgress.take(6), key = { it.storyId }) { prog ->
                        TempleCard(
                            modifier = Modifier.width(248.dp),
                            onClick = {
                                viewModel.navigateTo(
                                    AppRoute.StoryDetail(
                                        storyId = prog.storyId,
                                        initialChapterId = prog.chapterId,
                                        initialEpisodeId = prog.episodeId
                                    )
                                )
                            }
                        ) {
                            Text(prog.storyTitleTelugu, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Spacer(Modifier.height(2.dp))
                            Text(prog.episodeTitleTelugu, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Spacer(Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = { prog.progressPercent },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = DeepMaroon
                            )
                        }
                    }
                }
            }
        }

        // 5. Devotional Modules Hub
        item {
            SectionHeader(titleTelugu = strings.devotionalModulesTitle)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(quickModules) { mod ->
                    TempleCard(
                        modifier = Modifier
                            .width(136.dp)
                            .testTag(mod.testTag),
                        onClick = { viewModel.navigateTo(mod.route) },
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = mod.accent.copy(alpha = 0.14f),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(mod.icon, contentDescription = mod.title, tint = mod.accent)
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = mod.title,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = mod.subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // 6. Featured Epics (Ramayanam, Bhagavatam, Hanuman Charitra, Mahabharatam)
        item {
            SectionHeader(
                titleTelugu = strings.featuredEpicsTitle,
                actionLabelTelugu = strings.seeAllLabel,
                onActionClick = { viewModel.navigateTo(AppRoute.Stories()) }
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(viewModel.repository.stories.take(5), key = { it.id }) { story ->
                    StoryShowcaseCard(
                        story = story,
                        onClick = { viewModel.navigateTo(AppRoute.StoryDetail(story.id)) }
                    )
                }
            }
        }

        // 7. Expanded Sacred Collections (Vishnu Puranam, Lakshmi, Prahlada, Dhruva, Markandeya, Alwar, Nayanmar, Venkateswara, Subrahmanya, Navagraha, Sai Baba, etc.)
        item {
            SectionHeader(
                titleTelugu = strings.moreSacredTitle,
                actionLabelTelugu = strings.seeAllLabel,
                onActionClick = { viewModel.navigateTo(AppRoute.Stories()) }
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(viewModel.repository.stories.drop(5), key = { it.id }) { story ->
                    StoryShowcaseCard(
                        story = story,
                        onClick = { viewModel.navigateTo(AppRoute.StoryDetail(story.id)) }
                    )
                }
            }
        }

        // 8. Devotional Songs Preview Row (Strictly opens MusicPlaybackService — NEVER TTS)
        item {
            SectionHeader(
                titleTelugu = strings.devotionalMusicPreviewTitle,
                actionLabelTelugu = strings.seeAllLabel,
                onActionClick = { viewModel.navigateTo(AppRoute.Songs) }
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(viewModel.repository.songs.take(6), key = { it.id }) { song ->
                    TempleCard(
                        modifier = Modifier.width(210.dp),
                        onClick = {
                            viewModel.playDevotionalSong(song)
                            viewModel.openFullScreenMusicPlayer(true)
                        },
                        contentPadding = PaddingValues(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(song.imageRes),
                                contentDescription = song.titleTelugu,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(song.titleTelugu, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(song.category.titleTelugu, style = MaterialTheme.typography.labelSmall, color = SaffronOrange, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StoryShowcaseCard(
    story: Story,
    onClick: () -> Unit
) {
    val totalEpisodes = remember(story) { story.chapters.sumOf { it.episodes.size } }
    TempleCard(
        modifier = Modifier
            .width(236.dp)
            .testTag("story_card_${story.id}"),
        onClick = onClick,
        contentPadding = PaddingValues(0.dp)
    ) {
        Box {
            Image(
                painter = painterResource(story.imageRes),
                contentDescription = story.titleTelugu,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(126.dp)
            )
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = TempleMaroonDark.copy(alpha = 0.85f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
            ) {
                Text(
                    text = "${story.chapters.size} • $totalEpisodes",
                    style = MaterialTheme.typography.labelSmall,
                    color = BrightGold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = story.titleTelugu,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = story.subtitleTelugu,
                style = MaterialTheme.typography.labelMedium,
                color = SaffronOrange,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = story.introTelugu,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
