package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AppRoute
import com.example.service.DevotionalNotificationHelper
import com.example.ui.components.DevotionalTopBar
import com.example.ui.components.TempleCard
import com.example.ui.theme.BrightGold
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.LocalDevotionalColors
import com.example.ui.theme.SaffronOrange
import com.example.ui.theme.SoftIvory
import com.example.ui.theme.TempleMaroonDark
import com.example.viewmodel.DivyaKathaluViewModel

@Composable
fun GlobalSearchScreen(
    viewModel: DivyaKathaluViewModel,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val history by viewModel.searchHistory.collectAsStateWithLifecycle()
    var query by remember { mutableStateOf("") }
    var isVoiceActive by remember { mutableStateOf(false) }

    val suggestedTerms = remember {
        listOf("రామాయణం", "హనుమాన్", "భాగవతం", "కృష్ణ", "అన్నమయ్య", "తిరుమల", "శివ", "ఉగాది")
    }

    val speechRecognizer = remember {
        if (SpeechRecognizer.isRecognitionAvailable(context)) SpeechRecognizer.createSpeechRecognizer(context) else null
    }
    DisposableEffect(Unit) { onDispose { speechRecognizer?.destroy() } }

    fun startVoiceSearch() {
        val rec = speechRecognizer ?: return
        rec.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { isVoiceActive = true }
            override fun onBeginningOfSpeech() = Unit
            override fun onRmsChanged(rmsdB: Float) = Unit
            override fun onBufferReceived(buffer: ByteArray?) = Unit
            override fun onEndOfSpeech() { isVoiceActive = false }
            override fun onError(error: Int) { isVoiceActive = false }
            override fun onResults(results: Bundle?) {
                isVoiceActive = false
                val spoken = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                if (!spoken.isNullOrBlank()) {
                    query = spoken
                    viewModel.recordSearchQuery(spoken)
                }
            }
            override fun onPartialResults(partialResults: Bundle?) = Unit
            override fun onEvent(eventType: Int, params: Bundle?) = Unit
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "te-IN")
        }
        rec.startListening(intent)
    }

    val audioPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) startVoiceSearch()
    }

    val trimmed = query.trim().lowercase()
    val matchedStories = remember(trimmed) {
        if (trimmed.isEmpty()) emptyList() else viewModel.repository.stories.filter { s ->
            s.titleTelugu.lowercase().contains(trimmed) ||
                s.introTelugu.lowercase().contains(trimmed) ||
                s.searchKeywords.any { it.lowercase().contains(trimmed) } ||
                s.chapters.any { ch -> ch.titleTelugu.lowercase().contains(trimmed) || ch.episodes.any { it.titleTelugu.lowercase().contains(trimmed) } }
        }
    }
    val matchedSongs = remember(trimmed) {
        if (trimmed.isEmpty()) emptyList() else viewModel.repository.songs.filter { s ->
            s.titleTelugu.lowercase().contains(trimmed) || s.searchKeywords.any { it.lowercase().contains(trimmed) }
        }
    }
    val matchedMantras = remember(trimmed) {
        if (trimmed.isEmpty()) emptyList() else viewModel.repository.mantras.filter { m ->
            m.nameTelugu.lowercase().contains(trimmed) || m.mantraTextTelugu.lowercase().contains(trimmed) || m.searchKeywords.any { it.lowercase().contains(trimmed) }
        }
    }
    val matchedTemples = remember(trimmed) {
        if (trimmed.isEmpty()) emptyList() else viewModel.repository.temples.filter { t ->
            t.nameTelugu.lowercase().contains(trimmed) || t.deityTelugu.lowercase().contains(trimmed) || t.searchKeywords.any { it.lowercase().contains(trimmed) }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("global_search_screen")
    ) {
        DevotionalTopBar(
            titleTelugu = "వెతకండి (Search)",
            subtitleTelugu = "తెలుగు లేదా ఆంగ్ల అక్షరాలతో వెతకండి",
            onBack = onBack
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("కథలు, పాటలు, మంత్రాలు, ఆలయాలు...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    IconButton(
                        onClick = {
                            val ok = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                            if (ok) startVoiceSearch() else audioPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    ) {
                        Icon(Icons.Default.Mic, contentDescription = "వాయిస్ సెర్చ్", tint = if (isVoiceActive) SaffronOrange else DeepMaroon)
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("global_search_input")
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (trimmed.isEmpty()) {
                item {
                    Text("సూచించిన పదాలు", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(suggestedTerms) { term ->
                            AssistChip(
                                onClick = {
                                    query = term
                                    viewModel.recordSearchQuery(term)
                                },
                                label = { Text(term) }
                            )
                        }
                    }
                }
                if (history.isNotEmpty()) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("ఇటీవలి శోధనలు", style = MaterialTheme.typography.titleMedium)
                            TextButton(onClick = { viewModel.clearSearchHistory() }) { Text("క్లియర్") }
                        }
                    }
                    items(history, key = { it.query }) { h ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { query = h.query }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.History, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.width(10.dp))
                            Text(h.query, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            } else {
                if (matchedStories.isNotEmpty()) {
                    item { Text("కథలు (${matchedStories.size})", style = MaterialTheme.typography.titleMedium, color = DeepMaroon) }
                    items(matchedStories, key = { it.id }) { s ->
                        TempleCard(
                            onClick = {
                                viewModel.recordSearchQuery(query)
                                viewModel.navigateTo(AppRoute.StoryDetail(s.id))
                            },
                            contentPadding = PaddingValues(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AutoStories, contentDescription = null, tint = SaffronOrange)
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(s.titleTelugu, style = MaterialTheme.typography.titleSmall)
                                    Text(s.subtitleTelugu, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }

                if (matchedSongs.isNotEmpty()) {
                    item { Text("భక్తి పాటలు (${matchedSongs.size})", style = MaterialTheme.typography.titleMedium, color = DeepMaroon) }
                    items(matchedSongs, key = { it.id }) { song ->
                        TempleCard(
                            onClick = {
                                viewModel.recordSearchQuery(query)
                                viewModel.playDevotionalSong(song)
                                viewModel.openFullScreenPlayer(true)
                            },
                            contentPadding = PaddingValues(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.MusicNote, contentDescription = null, tint = SaffronOrange)
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(song.titleTelugu, style = MaterialTheme.typography.titleSmall)
                                    Text(song.category.titleTelugu, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }

                if (matchedMantras.isNotEmpty()) {
                    item { Text("మంత్రాలు (${matchedMantras.size})", style = MaterialTheme.typography.titleMedium, color = DeepMaroon) }
                    items(matchedMantras, key = { it.id }) { m ->
                        TempleCard(
                            onClick = {
                                viewModel.recordSearchQuery(query)
                                viewModel.navigateTo(AppRoute.Japamala)
                            },
                            contentPadding = PaddingValues(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.SelfImprovement, contentDescription = null, tint = SaffronOrange)
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(m.nameTelugu, style = MaterialTheme.typography.titleSmall)
                                    Text(m.mantraTextTelugu, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }

                if (matchedTemples.isNotEmpty()) {
                    item { Text("పుణ్యక్షేత్రాలు (${matchedTemples.size})", style = MaterialTheme.typography.titleMedium, color = DeepMaroon) }
                    items(matchedTemples, key = { it.id }) { t ->
                        TempleCard(
                            onClick = {
                                viewModel.recordSearchQuery(query)
                                viewModel.navigateTo(AppRoute.TempleExplorer)
                            },
                            contentPadding = PaddingValues(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AccountBalance, contentDescription = null, tint = SaffronOrange)
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(t.nameTelugu, style = MaterialTheme.typography.titleSmall)
                                    Text(t.locationTelugu, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }

                if (matchedStories.isEmpty() && matchedSongs.isEmpty() && matchedMantras.isEmpty() && matchedTemples.isEmpty()) {
                    item {
                        TempleCard {
                            Text("“$query” కు ఫలితాలు దొరకలేదు. దయచేసి వేరే తెలుగు లేదా ఆంగ్ల పదంతో ప్రయత్నించండి.", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileAndLibraryScreen(
    viewModel: DivyaKathaluViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val devotional = LocalDevotionalColors.current
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val downloads by viewModel.downloadedStories.collectAsStateWithLifecycle()
    val settings by viewModel.userSettings.collectAsStateWithLifecycle()
    val mantraSessions by viewModel.mantraSessions.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Library, 1 = Offline Downloads, 2 = Settings & Reminders
    var editableName by remember(settings.displayName) { mutableStateOf(settings.displayName) }

    val notifPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            DevotionalNotificationHelper.sendDevotionalReminder(
                context,
                "దివ్య కథలు — భక్తి స్మరణ",
                "శ్రీరామ జయం! నేటి నిత్య పూజ మరియు మంత్ర జపం కోసం సమయం అయింది."
            )
            Toast.makeText(context, "భక్తి రిమైండర్ పంపబడింది!", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "నోటిఫికేషన్ అనుమతి నిరాకరించబడింది.", Toast.LENGTH_SHORT).show()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("profile_library_screen")
    ) {
        // Profile Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(TempleMaroonDark, DeepMaroon)))
                .statusBarsPadding()
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = BrightGold.copy(alpha = 0.22f),
                    border = BorderStroke(1.5.dp, BrightGold),
                    modifier = Modifier.size(56.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = BrightGold, modifier = Modifier.size(30.dp))
                    }
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(settings.displayName, style = MaterialTheme.typography.titleLarge, color = BrightGold)
                    Text("అతిథి మోడ్ • లోకల్ స్టోరేజ్ (ఆఫ్‌లైన్ సిద్ధం)", style = MaterialTheme.typography.labelSmall, color = SoftIvory.copy(alpha = 0.85f))
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "పఠన శ్రేణి: ${settings.readingStreakDays} రో. • జప శ్రేణి: ${settings.chantingStreakDays} రో. • మొత్తం జప సెషన్లు: ${mantraSessions.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = BrightGold.copy(alpha = 0.9f)
                    )
                }
            }
        }

        TabRow(selectedTabIndex = selectedTab, contentColor = DeepMaroon) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("నా లైబ్రరీ") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("ఆఫ్‌లైన్ (${downloads.size})") })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("సెట్టింగ్స్") })
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 115.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (selectedTab) {
                0 -> {
                    // Guest Mode & Cloud Sync Status Note
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = devotional.cardHighlight,
                            border = BorderStroke(1.dp, devotional.goldBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Default.CloudOff, contentDescription = null, tint = DeepMaroon)
                                Text(
                                    text = "మీ ఇష్టమైనవి, బుక్‌మార్క్‌లు, పఠన పురోగతి మరియు జప చరిత్ర పరికరంలో సురక్షితంగా సేవ్ చేయబడుతున్నాయి. క్లౌడ్ సింక్ కోసం Firebase అవసరం.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TempleMaroonDark
                                )
                            }
                        }
                    }

                    item { Text("ఇష్టమైనవి (${favorites.size})", style = MaterialTheme.typography.titleMedium, color = DeepMaroon) }
                    if (favorites.isEmpty()) {
                        item {
                            TempleCard {
                                Text("ఇంకా ఇష్టమైన కథలు లేదా పాటలు చేర్చబడలేదు. కథ లేదా పాటపై హృదయం గుర్తును నొక్కండి.", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    } else {
                        items(favorites, key = { it.itemId }) { fav ->
                            TempleCard(
                                onClick = {
                                    when (fav.itemType) {
                                        "story" -> viewModel.navigateTo(AppRoute.StoryDetail(fav.itemId))
                                        "song" -> viewModel.repository.getSongById(fav.itemId)?.let { viewModel.playDevotionalSong(it) }
                                        else -> viewModel.navigateTo(AppRoute.Wallpapers)
                                    }
                                },
                                contentPadding = PaddingValues(12.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Favorite, contentDescription = null, tint = SaffronOrange)
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(fav.titleTelugu, style = MaterialTheme.typography.titleSmall)
                                        Text(fav.subtitleTelugu, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }

                    item { Text("బుక్‌మార్క్‌లు (${bookmarks.size})", style = MaterialTheme.typography.titleMedium, color = DeepMaroon) }
                    if (bookmarks.isEmpty()) {
                        item {
                            TempleCard {
                                Text("ఇంకా బుక్‌మార్క్‌లు లేవు. ఏదైనా కథా అధ్యాయాన్ని బుక్‌మార్క్ చేసి ఇక్కడ నుండి తక్షణమే తెరవండి.", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    } else {
                        items(bookmarks, key = { it.id }) { bm ->
                            TempleCard(
                                onClick = {
                                    viewModel.navigateTo(
                                        AppRoute.StoryDetail(
                                            storyId = bm.storyId,
                                            initialChapterId = bm.chapterId,
                                            initialEpisodeId = bm.episodeId
                                        )
                                    )
                                },
                                contentPadding = PaddingValues(12.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Bookmark, contentDescription = null, tint = DeepMaroon)
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(bm.episodeTitleTelugu, style = MaterialTheme.typography.titleSmall)
                                        Text(bm.storyTitleTelugu, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    val totalKb = downloads.sumOf { it.sizeKb }
                    item {
                        TempleCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("ఆఫ్‌లైన్ డౌన్‌లోడ్ మేనేజర్", style = MaterialTheme.typography.titleMedium)
                                    Text("సేవ్ చేసిన కథలు: ${downloads.size} • ఉపయోగించిన స్థలం: $totalKb KB", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (downloads.isNotEmpty()) {
                                    TextButton(onClick = { viewModel.clearAllDownloads() }) { Text("అన్నీ తొలగించు") }
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "ఆఫ్‌లైన్ ఫీచర్లు: కథలు, బుక్‌మార్క్‌లు, ఇష్టమైనవి, జపమాల, పూజ, పంచాంగం. ఆన్‌లైన్ ఫీచర్లు: ప్రత్యక్ష AI (Firebase AI Logic).",
                                style = MaterialTheme.typography.labelSmall,
                                color = SaffronOrange
                            )
                        }
                    }
                    if (downloads.isEmpty()) {
                        item {
                            TempleCard {
                                Text("ఇంకా కథలు ఆఫ్‌లైన్ కోసం డౌన్‌లోడ్ చేయబడలేదు. ఏదైనా కథను తెరిచి డౌన్‌లోడ్ బటన్ నొక్కండి.", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    } else {
                        items(downloads, key = { it.storyId }) { dl ->
                            TempleCard(
                                onClick = { viewModel.navigateTo(AppRoute.StoryDetail(dl.storyId)) },
                                contentPadding = PaddingValues(12.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.DownloadDone, contentDescription = null, tint = DeepMaroon)
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(dl.titleTelugu, style = MaterialTheme.typography.titleSmall)
                                        Text("${dl.categoryTitleTelugu} • ${dl.sizeKb} KB", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    IconButton(onClick = { viewModel.deleteDownload(dl.storyId) }, modifier = Modifier.size(44.dp)) {
                                        Icon(Icons.Default.Delete, contentDescription = "తొలగించు")
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    item {
                        TempleCard {
                            Text("భక్తుని పేరు (Guest Profile)", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = editableName,
                                    onValueChange = { editableName = it },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                Button(
                                    onClick = {
                                        if (editableName.isNotBlank()) {
                                            viewModel.updateSettings { it.copy(displayName = editableName.trim()) }
                                            Toast.makeText(context, "పేరు సేవ్ చేయబడింది!", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon, contentColor = BrightGold)
                                ) {
                                    Text("సేవ్")
                                }
                            }
                        }
                    }

                    item {
                        TempleCard {
                            Text("రూపం & అక్షర పరిమాణం", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Default.DarkMode, contentDescription = null, tint = DeepMaroon)
                                    Text("రాత్రి ఆలయ థీమ్ (Dark Mode)", style = MaterialTheme.typography.bodyMedium)
                                }
                                Switch(
                                    checked = settings.darkThemeEnabled,
                                    onCheckedChange = { enabled -> viewModel.updateSettings { it.copy(darkThemeEnabled = enabled) } }
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Text("తెలుగు అక్షర పరిమాణం: ${(settings.fontSizeScale * 100).toInt()}%", style = MaterialTheme.typography.bodySmall)
                            Slider(
                                value = settings.fontSizeScale,
                                onValueChange = { scale -> viewModel.updateSettings { it.copy(fontSizeScale = scale) } },
                                valueRange = 0.85f..1.5f
                            )
                        }
                    }

                    item {
                        TempleCard {
                            Text("భక్తి రిమైండర్ నోటిఫికేషన్లు", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(6.dp))
                            ReminderToggleRow("ఉదయకాల పూజ రిమైండర్", settings.morningPoojaReminder) { v ->
                                viewModel.updateSettings { it.copy(morningPoojaReminder = v) }
                            }
                            ReminderToggleRow("సాయంకాల పూజ రిమైండర్", settings.eveningPoojaReminder) { v ->
                                viewModel.updateSettings { it.copy(eveningPoojaReminder = v) }
                            }
                            ReminderToggleRow("దినసరి మంత్ర జప రిమైండర్", settings.dailyMantraReminder) { v ->
                                viewModel.updateSettings { it.copy(dailyMantraReminder = v) }
                            }
                            ReminderToggleRow("నేటి భక్తి కథ సూచన", settings.dailyStoryReminder) { v ->
                                viewModel.updateSettings { it.copy(dailyStoryReminder = v) }
                            }
                            ReminderToggleRow("తెలుగు పండుగల హెచ్చరిక", settings.festivalReminder) { v ->
                                viewModel.updateSettings { it.copy(festivalReminder = v) }
                            }
                            Spacer(Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
                                        if (granted) {
                                            DevotionalNotificationHelper.sendDevotionalReminder(
                                                context,
                                                "దివ్య కథలు — భక్తి స్మరణ",
                                                "శ్రీరామ జయం! నేటి నిత్య పూజ మరియు మంత్ర జపం కోసం సమయం అయింది."
                                            )
                                            Toast.makeText(context, "భక్తి రిమైండర్ పంపబడింది!", Toast.LENGTH_SHORT).show()
                                        } else {
                                            notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        }
                                    } else {
                                        DevotionalNotificationHelper.sendDevotionalReminder(
                                            context,
                                            "దివ్య కథలు — భక్తి స్మరణ",
                                            "శ్రీరామ జయం! నేటి నిత్య పూజ మరియు మంత్ర జపం కోసం సమయం అయింది."
                                        )
                                        Toast.makeText(context, "భక్తి రిమైండర్ పంపబడింది!", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("test_notification_button")
                            ) {
                                Icon(Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("రిమైండర్ నోటిఫికేషన్ పరీక్షించు")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReminderToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
