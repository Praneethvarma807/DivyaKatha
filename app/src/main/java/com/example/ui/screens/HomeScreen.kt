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
import androidx.compose.material.icons.filled.AccountCircle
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
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()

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

    val isTelugu = selectedLanguage == AppLanguage.TELUGU
    val quickModules = remember(strings, isTelugu) {
        listOf(
            QuickModuleItem(strings.kidsModeLabel, if (isTelugu) "12 బాలల కథలు" else "12 Kids Stories", Icons.Default.ChildCare, Color(0xFF00838F), AppRoute.KidsMode, "quick_kids_mode"),
            QuickModuleItem(strings.animatedStoriesLabel, if (isTelugu) "10 దృశ్య కథలు" else "10 Visual Stories", Icons.Default.Movie, Color(0xFFC62828), AppRoute.DrushyaKathaluList, "quick_animated_stories"),
            QuickModuleItem(if (isTelugu) "భక్తి సేవలు" else "Bhakti Sevalu", if (isTelugu) "12 సేవా విధానాలు" else "12 Sacred Sevas", Icons.Default.VolunteerActivism, Color(0xFF6A1B9A), AppRoute.BhaktiSevaluList, "quick_bhakti_sevalu"),
            QuickModuleItem(if (isTelugu) "దేవతా చిత్రాలు" else "Deity Gallery", if (isTelugu) "9 దేవతల గ్యాలరీ" else "9 Sacred Deities", Icons.Default.PhotoLibrary, Color(0xFFB71C1C), AppRoute.DeityGallery(), "quick_deity_gallery"),
            QuickModuleItem(strings.templeExplorerLabel, if (isTelugu) "31 పుణ్యక్షేత్రాలు" else "31 Sacred Temples", Icons.Default.AccountBalance, Color(0xFF283593), AppRoute.TempleExplorer, "quick_temples"),
            QuickModuleItem(strings.wallpapersLabel, if (isTelugu) "12 HD వాల్‌పేపర్లు" else "12 HD Wallpapers", Icons.Default.Wallpaper, Color(0xFF8E24AA), AppRoute.Wallpapers, "quick_wallpapers"),
            QuickModuleItem(strings.navSongs, if (isTelugu) "18 భక్తి గీతాలు" else "18 Devotional Songs", Icons.Default.MusicNote, Color(0xFFEF6C00), AppRoute.Songs, "quick_songs"),
            QuickModuleItem(strings.dailyPoojaLabel, if (isTelugu) "నిత్య పూజ & హారతి" else "Pooja & Aarti", Icons.Default.LocalFireDepartment, Color(0xFFD84315), AppRoute.DailyPooja, "quick_daily_pooja"),
            QuickModuleItem(strings.japamalaLabel, if (isTelugu) "108 మంత్ర జపమాల" else "108 Mantra Counter", Icons.Default.SelfImprovement, Color(0xFFAD1457), AppRoute.Japamala, "quick_japamala"),
            QuickModuleItem(strings.panchangamLabel, strings.festivalCalendarLabel, Icons.Default.CalendarMonth, Color(0xFF00695C), AppRoute.Panchangam, "quick_panchangam"),
            QuickModuleItem(strings.quizzesLabel, if (isTelugu) "భక్తి క్విజ్" else "Devotional Quiz", Icons.Default.Quiz, Color(0xFF2E7D32), AppRoute.Quizzes, "quick_quizzes"),
            QuickModuleItem(if (isTelugu) "ప్రార్థన డైరీ" else "Prayer Journal", if (isTelugu) "వ్యక్తిగత ప్రార్థనలు" else "Daily Reflections", Icons.Default.EditNote, Color(0xFF5D4037), AppRoute.PrayerJournal, "quick_prayer_journal"),
            QuickModuleItem(if (isTelugu) "వ్రతాల ట్రాకర్" else "Vratham Tracker", if (isTelugu) "వ్రతాలు & పూజలు" else "Fasting & Vows", Icons.Default.EventAvailable, Color(0xFF00796B), AppRoute.VrathamTracker, "quick_vratham_tracker"),
            QuickModuleItem(strings.aiAssistantLabel, if (isTelugu) "భక్తి సహాయకుడు" else "Spiritual Guide", Icons.Default.AutoAwesome, Color(0xFF4527A0), AppRoute.AiAssistant, "quick_ai_assistant")
        )
    }

    val preferredDeity = settings.preferredDeityKey.takeUnless { it.isBlank() || it == "all" }.orEmpty()
    val personalizedStories = remember(preferredDeity) {
        val all = viewModel.repository.stories
        if (preferredDeity.isBlank()) all
        else all.sortedByDescending { it.deityKey.equals(preferredDeity, ignoreCase = true) }
    }
    val personalizedSongs = remember(preferredDeity) {
        val all = viewModel.repository.songs
        if (preferredDeity.isBlank()) all
        else all.sortedByDescending { it.deityKey.equals(preferredDeity, ignoreCase = true) }
    }
    val personalizedTemples = remember(preferredDeity) {
        val all = viewModel.repository.temples
        if (preferredDeity.isBlank()) all
        else all.sortedByDescending { it.deityKey.equals(preferredDeity, ignoreCase = true) }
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
                            onClick = { viewModel.navigateProtected(AppRoute.Profile) },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("home_account_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountCircle,
                                contentDescription = currentUser?.fullName ?: "Login / Account",
                                tint = if (currentUser != null) BrightGold else SoftIvory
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

        // 5A. Bhakthi — Complete Devotional Collection + Prominent See All
        item {
            val bhakthiPreview = remember(viewModel) { viewModel.allBhakthiItems.take(8) }
            SectionHeader(
                titleTelugu = if (selectedLanguage == AppLanguage.TELUGU) "భక్తి (${viewModel.allBhakthiItems.size})" else "Bhakthi (${viewModel.allBhakthiItems.size})",
                actionLabelTelugu = if (selectedLanguage == AppLanguage.TELUGU) "అన్నీ చూడండి" else "See All",
                onActionClick = { viewModel.navigateTo(AppRoute.BhakthiAll) },
                modifier = Modifier.testTag("home_bhakthi_see_all")
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(bhakthiPreview, key = { it.id }) { item ->
                    TempleCard(
                        modifier = Modifier.width(196.dp),
                        onClick = { viewModel.navigateTo(AppRoute.BhakthiDetail(item.id)) },
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Image(
                            painter = painterResource(item.imageRes),
                            contentDescription = item.titleTelugu,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(102.dp)
                        )
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(item.category.labelTelugu, style = MaterialTheme.typography.labelSmall, color = SaffronOrange, maxLines = 1)
                            Text(item.titleTelugu, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(item.subtitleTelugu, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        // 5B. Sadhanai — Spiritual Practices & Activities + Prominent See All
        item {
            val sadhanaiPreview = remember(viewModel) { viewModel.allSadhanaiActivities.take(8) }
            SectionHeader(
                titleTelugu = if (selectedLanguage == AppLanguage.TELUGU) "సాధన (${viewModel.allSadhanaiActivities.size})" else "Sadhanai (${viewModel.allSadhanaiActivities.size})",
                actionLabelTelugu = if (selectedLanguage == AppLanguage.TELUGU) "అన్నీ చూడండి" else "See All",
                onActionClick = { viewModel.navigateTo(AppRoute.SadhanaiAll) },
                modifier = Modifier.testTag("home_sadhanai_see_all")
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(sadhanaiPreview, key = { it.id }) { act ->
                    TempleCard(
                        modifier = Modifier.width(196.dp),
                        onClick = { viewModel.navigateTo(AppRoute.SadhanaiDetail(act.id)) },
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Image(
                            painter = painterResource(act.imageRes),
                            contentDescription = act.titleTelugu,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(98.dp)
                        )
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(act.durationLabelTelugu, style = MaterialTheme.typography.labelSmall, color = SaffronOrange, maxLines = 1)
                            Text(act.titleTelugu, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(act.subtitleTelugu, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        // 5C. Deity-Wise Personalized Home Selector
        item {
            SectionHeader(
                titleTelugu = if (isTelugu) "మీ ఇష్టదైవం" else "Personalize by Deity",
                actionLabelTelugu = if (isTelugu) "చిత్రమాలిక" else "Gallery",
                onActionClick = { viewModel.navigateTo(AppRoute.DeityGallery(preferredDeity.takeIf { it.isNotBlank() })) }
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = preferredDeity.isBlank(),
                        onClick = { viewModel.selectPreferredDeity("") },
                        label = { Text(strings.allCategoriesLabel) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DeepMaroon,
                            selectedLabelColor = BrightGold
                        ),
                        modifier = Modifier.testTag("home_deity_all")
                    )
                }
                items(viewModel.repository.deityGallerySections, key = { it.deityKey }) { section ->
                    FilterChip(
                        selected = preferredDeity == section.deityKey,
                        onClick = { viewModel.selectPreferredDeity(section.deityKey) },
                        label = { Text(if (isTelugu) section.nameTelugu else section.nameEnglish) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DeepMaroon,
                            selectedLabelColor = BrightGold
                        ),
                        modifier = Modifier.testTag("home_deity_${section.deityKey}")
                    )
                }
            }
        }

        // 6. Featured Epics (Personalized by Preferred Deity)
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
                items(personalizedStories.take(6), key = { it.id }) { story ->
                    StoryShowcaseCard(
                        story = story,
                        onClick = { viewModel.navigateTo(AppRoute.StoryDetail(story.id)) }
                    )
                }
            }
        }

        // 7. Balala Bhakti Showcase (12 Complete Children's Stories + Prominent See All)
        item {
            SectionHeader(
                titleTelugu = if (isTelugu) "బాలల భక్తి కథలు (12)" else "Kids Bhakti Stories (12)",
                actionLabelTelugu = strings.seeAllLabel,
                onActionClick = { viewModel.navigateTo(AppRoute.KidsMode) },
                modifier = Modifier.testTag("home_balala_see_all")
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(viewModel.repository.balalaBhaktiStories.take(6), key = { it.id }) { story ->
                    StoryShowcaseCard(
                        story = story,
                        onClick = { viewModel.navigateTo(AppRoute.StoryDetail(story.id)) }
                    )
                }
            }
        }

        // 8. Drushya Kathalu Showcase (10 Visual Stories + Prominent See All)
        item {
            SectionHeader(
                titleTelugu = if (isTelugu) "దృశ్య కథలు (10)" else "Drushya Kathalu — Visual Stories (10)",
                actionLabelTelugu = strings.seeAllLabel,
                onActionClick = { viewModel.navigateTo(AppRoute.DrushyaKathaluList) },
                modifier = Modifier.testTag("home_drushya_see_all")
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(viewModel.repository.animatedStories.take(6), key = { it.id }) { anim ->
                    TempleCard(
                        modifier = Modifier.width(214.dp),
                        onClick = { viewModel.navigateTo(AppRoute.AnimatedStories(anim.id)) },
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Image(
                            painter = painterResource(anim.imageRes),
                            contentDescription = anim.titleTelugu,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(112.dp)
                        )
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(anim.categoryTelugu, style = MaterialTheme.typography.labelSmall, color = SaffronOrange, maxLines = 1)
                            Text(anim.titleTelugu, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text("${anim.scenes.size} దృశ్యాలు • ఆడియో", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        // 9. Bhakthi Sevalu Showcase (12 Complete Devotional Services + Prominent See All)
        item {
            SectionHeader(
                titleTelugu = if (isTelugu) "భక్తి సేవలు (12)" else "Bhakti Sevalu (12)",
                actionLabelTelugu = strings.seeAllLabel,
                onActionClick = { viewModel.navigateTo(AppRoute.BhaktiSevaluList) },
                modifier = Modifier.testTag("home_bhakti_sevalu_see_all")
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(viewModel.repository.bhaktiSevalu.take(6), key = { it.id }) { seva ->
                    TempleCard(
                        modifier = Modifier.width(220.dp),
                        onClick = { viewModel.navigateTo(AppRoute.BhaktiSevaDetail(seva.id)) },
                        contentPadding = PaddingValues(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Image(
                                painter = painterResource(seva.imageRes),
                                contentDescription = seva.titleTelugu,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(seva.categoryTelugu, style = MaterialTheme.typography.labelSmall, color = SaffronOrange, maxLines = 1)
                                Text(seva.titleTelugu, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }

        // 10. Sacred Temples Pan-India Directory Showcase (31 Temples + Prominent See All)
        item {
            SectionHeader(
                titleTelugu = if (isTelugu) "పుణ్యక్షేత్రాలు (${viewModel.repository.temples.size})" else "Sacred Temples (${viewModel.repository.temples.size})",
                actionLabelTelugu = strings.seeAllLabel,
                onActionClick = { viewModel.navigateTo(AppRoute.TempleExplorer) },
                modifier = Modifier.testTag("home_temples_see_all")
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(personalizedTemples.take(6), key = { it.id }) { temple ->
                    TempleCard(
                        modifier = Modifier.width(214.dp),
                        onClick = { viewModel.navigateTo(AppRoute.TempleDetail(temple.id)) },
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Image(
                            painter = painterResource(temple.imageRes),
                            contentDescription = temple.nameTelugu,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(108.dp)
                        )
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(temple.nameTelugu, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(temple.locationTelugu, style = MaterialTheme.typography.labelSmall, color = SaffronOrange, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(temple.deityTelugu, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        // 11. Strict Deity Gallery & HD Wallpapers Preview
        item {
            SectionHeader(
                titleTelugu = if (isTelugu) "దేవతా చిత్రమాలిక & HD వాల్‌పేపర్లు" else "Deity Gallery & HD Wallpapers",
                actionLabelTelugu = strings.seeAllLabel,
                onActionClick = { viewModel.navigateTo(AppRoute.DeityGallery()) },
                modifier = Modifier.testTag("home_gallery_see_all")
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(viewModel.repository.deityGallerySections, key = { "gal_${it.deityKey}" }) { section ->
                    TempleCard(
                        modifier = Modifier.width(126.dp),
                        onClick = { viewModel.navigateTo(AppRoute.DeityGallery(section.deityKey)) },
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Image(
                            painter = painterResource(section.primaryImageRes),
                            contentDescription = section.nameEnglish,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp)
                        )
                        Text(
                            text = if (isTelugu) section.nameTelugu else section.nameEnglish,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        // 12. Devotional Songs Preview Row (Strictly opens MusicPlaybackService — NEVER TTS)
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
                items(personalizedSongs.take(6), key = { it.id }) { song ->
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
