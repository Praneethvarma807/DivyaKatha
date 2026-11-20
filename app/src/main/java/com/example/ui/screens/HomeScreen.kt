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
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VolumeUp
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
import com.example.model.AppRoute
import com.example.model.Story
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
    val titleTelugu: String,
    val subtitleTelugu: String,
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
    val readingProgress by viewModel.readingProgress.collectAsStateWithLifecycle()
    val audioProgress by viewModel.audioProgress.collectAsStateWithLifecycle()
    val panchangam by viewModel.panchangam.collectAsStateWithLifecycle()
    val settings by viewModel.userSettings.collectAsStateWithLifecycle()

    val daily = remember { viewModel.repository.getTodayDevotional() }
    val greeting = remember {
        val hr = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when (hr) {
            in 4..11 -> "శుభోదయం • శ్రీరామ జయం"
            in 12..16 -> "శుభ మధ్యాహ్నం • ఓం నమో నారాయణాయ"
            in 17..20 -> "శుభ సాయంత్రం • ఓం నమః శివాయ"
            else -> "శుభ రాత్రి • హరి స్మరణ"
        }
    }

    val quickModules = remember {
        listOf(
            QuickModuleItem("మంత్ర జపమాల", "108 పూసల జపం", Icons.Default.SelfImprovement, Color(0xFFD84315), AppRoute.Japamala, "quick_japamala"),
            QuickModuleItem("నిత్య పూజ", "ఉదయ • సంధ్యా హారతి", Icons.Default.LocalFireDepartment, Color(0xFF8E24AA), AppRoute.DailyPooja, "quick_daily_pooja"),
            QuickModuleItem("తెలుగు పంచాంగం", "తిథి • రాహుకాలం", Icons.Default.CalendarMonth, Color(0xFF00695C), AppRoute.Panchangam, "quick_panchangam"),
            QuickModuleItem("దివ్య భక్తి AI", "భక్తి సహాయకుడు", Icons.Default.AutoAwesome, Color(0xFFAD1457), AppRoute.AiAssistant, "quick_ai_assistant"),
            QuickModuleItem("పుణ్యక్షేత్రాలు", "ప్రముఖ ఆలయాలు", Icons.Default.AccountBalance, Color(0xFF283593), AppRoute.TempleExplorer, "quick_temples"),
            QuickModuleItem("బాలల భక్తి", "పిల్లల కథలు & క్విజ్", Icons.Default.ChildCare, Color(0xFF00838F), AppRoute.KidsMode, "quick_kids_mode"),
            QuickModuleItem("దృశ్య కథలు", "యానిమేటెడ్ కథలు", Icons.Default.Movie, Color(0xFFC62828), AppRoute.AnimatedStories, "quick_animated_stories"),
            QuickModuleItem("భక్తి పాటలు", "కీర్తనలు & భజనలు", Icons.Default.MusicNote, Color(0xFFEF6C00), AppRoute.Songs, "quick_songs"),
            QuickModuleItem("వాల్‌పేపర్లు", "భక్తి చిత్రాలు", Icons.Default.Wallpaper, Color(0xFF6A1B9A), AppRoute.Wallpapers, "quick_wallpapers"),
            QuickModuleItem("భక్తి క్విజ్", "నేటి ప్రశ్నలు", Icons.Default.Quiz, Color(0xFF2E7D32), AppRoute.Quizzes, "quick_quizzes")
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("home_screen"),
        contentPadding = PaddingValues(bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Temple Header Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(listOf(TempleMaroonDark, DeepMaroon))
                    )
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
                            contentDescription = "దివ్య కథలు లోగో",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "దివ్య కథలు",
                                style = MaterialTheme.typography.headlineMedium,
                                color = BrightGold,
                                fontWeight = FontWeight.Bold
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
                            Icon(Icons.Default.Search, contentDescription = "వెతకండి", tint = BrightGold)
                        }
                        IconButton(
                            onClick = onOpenNotifications,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("home_notifications_button")
                        ) {
                            Icon(Icons.Default.Notifications, contentDescription = "నోటిఫికేషన్లు", tint = SoftIvory)
                        }
                        IconButton(
                            onClick = { viewModel.navigateTo(AppRoute.Profile) },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("home_profile_button")
                        ) {
                            Icon(Icons.Default.Person, contentDescription = "ప్రొఫైల్", tint = SoftIvory)
                        }
                    }

                    // Compact Panchangam Strip + Streak Badge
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
                                    text = "నక్షత్రం: ${panchangam.nakshatramTelugu} • రాహుకాలం: ${panchangam.rahukalam}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SoftIvory.copy(alpha = 0.85f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = SaffronOrange
                            ) {
                                Text(
                                    text = "${settings.readingStreakDays} రో.",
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

        // 2. Daily Devotional Card (Quote, Mantra, Daily Image & Story)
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
                        contentDescription = "నేటి భక్తి చిత్రం",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp)
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        TempleMaroonDark.copy(alpha = 0.35f),
                                        TempleMaroonDark.copy(alpha = 0.78f),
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
                                    text = "నేటి దివ్య భక్తి సందేశం",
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
                                            "దివ్య కథలు — నేటి సుభాషితం:\n${daily.quoteTelugu}\n(${daily.quoteSourceTelugu})\n\nనేటి మంత్రం: ${daily.dailyMantraTelugu}"
                                        )
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "భక్తి సందేశం పంచండి"))
                                },
                                modifier = Modifier.size(44.dp)
                            ) {
                                Icon(Icons.Default.Share, contentDescription = "పంచండి", tint = BrightGold)
                            }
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
                                    Text("నేటి మంత్రం", style = MaterialTheme.typography.labelSmall, color = SaffronGlow)
                                    Text(
                                        text = daily.dailyMantraTelugu,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = SoftIvory
                                    )
                                }
                                IconButton(
                                    onClick = { viewModel.ttsEngine.speakSingleMantra(daily.dailyMantraTelugu) },
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Icon(Icons.Default.VolumeUp, contentDescription = "మంత్రం వినండి", tint = BrightGold)
                                }
                            }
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
                                Text("నేటి కథ చదవండి")
                            }
                        }
                    }
                }
            }
        }

        // 3. Continue Listening Section
        if (audioProgress.isNotEmpty()) {
            item {
                SectionHeader(titleTelugu = "వినడం కొనసాగించండి")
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
                                Icon(Icons.Default.PlayArrow, contentDescription = "కొనసాగించు", tint = SaffronOrange)
                            }
                            Spacer(Modifier.height(10.dp))
                            val pct = if (item.totalSentences > 0) (item.sentenceIndex + 1).toFloat() / item.totalSentences else 0f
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
                SectionHeader(titleTelugu = "చదవడం కొనసాగించండి")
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

        // 5. Devotional Super-App Modules Hub
        item {
            SectionHeader(titleTelugu = "భక్తి సేవలు & సాధనాలు")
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
                                Icon(mod.icon, contentDescription = mod.titleTelugu, tint = mod.accent)
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = mod.titleTelugu,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = mod.subtitleTelugu,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // 6. Featured Epics (Ramayanam, Bhagavatam, Hanuman Charitra)
        item {
            SectionHeader(
                titleTelugu = "మహాపురాణాలు & ఇతిహాసాలు",
                actionLabelTelugu = "అన్నీ చూడండి",
                onActionClick = { viewModel.navigateTo(AppRoute.Stories()) }
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(viewModel.repository.stories.take(4), key = { it.id }) { story ->
                    StoryShowcaseCard(
                        story = story,
                        onClick = { viewModel.navigateTo(AppRoute.StoryDetail(story.id)) }
                    )
                }
            }
        }

        // 7. More Sacred Collections (Bhagavad Gita, Shiva Puranam, Krishna Leelalu, Hanuman Chalisa, Ganesha, Devi & Sai)
        item {
            SectionHeader(
                titleTelugu = "గీతామృతం, శివ పురాణం & హనుమాన్ చాలీసా",
                actionLabelTelugu = "లైబ్రరీ",
                onActionClick = { viewModel.navigateTo(AppRoute.Stories()) }
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(viewModel.repository.stories.drop(4), key = { it.id }) { story ->
                    StoryShowcaseCard(
                        story = story,
                        onClick = { viewModel.navigateTo(AppRoute.StoryDetail(story.id)) }
                    )
                }
            }
        }

        // 8. Devotional Songs Preview Row
        item {
            SectionHeader(
                titleTelugu = "భక్తి సంగీతం & కీర్తనలు",
                actionLabelTelugu = "అన్నీ వినండి",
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
                            viewModel.openFullScreenPlayer(true)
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
                    text = "${story.chapters.size} భాగాలు • $totalEpisodes కథలు",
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
