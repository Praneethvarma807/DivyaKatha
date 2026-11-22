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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AppLanguage
import com.example.model.AppRoute
import com.example.service.DevotionalNotificationHelper
import com.example.service.LocalAppStrings
import com.example.service.MultilingualSearchService
import com.example.ui.components.DevotionalTopBar
import com.example.ui.components.TempleCard
import com.example.ui.theme.BrightGold
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.LocalDevotionalColors
import com.example.ui.theme.SaffronOrange
import com.example.ui.theme.SoftIvory
import com.example.ui.theme.TempleMaroonDark
import com.example.viewmodel.DivyaKathaluViewModel

/**
 * Advanced Multilingual & Transliteration Search Screen.
 * Supports Telugu, English, Hindi, Tamil, Kannada, Malayalam queries across
 * Stories, Episodes, Songs, Mantras/Slokas, Temples, Festivals, and Quotes.
 */
@Composable
fun GlobalSearchScreen(
    viewModel: DivyaKathaluViewModel,
    showBackButton: Boolean = true,
    onBack: () -> Unit = {}
) {
    if (showBackButton) {
        BackHandler(onBack = onBack)
    }

    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val selectedLanguage by viewModel.selectedLanguage.collectAsStateWithLifecycle()
    val history by viewModel.searchHistory.collectAsStateWithLifecycle()
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()

    var query by remember { mutableStateOf("") }
    var isVoiceActive by remember { mutableStateOf(false) }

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
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, selectedLanguage.localeTag)
        }
        rec.startListening(intent)
    }

    val audioPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) startVoiceSearch()
    }

    val trimmed = query.trim()
    val searchResults = remember(trimmed) {
        if (trimmed.isEmpty()) null else viewModel.repository.searchAll(trimmed)
    }
    val liveSuggestions = remember(trimmed) {
        MultilingualSearchService.suggestionsFor(trimmed)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("global_search_screen")
    ) {
        if (showBackButton) {
            DevotionalTopBar(
                titleTelugu = strings.searchScreenTitle,
                subtitleTelugu = strings.searchScreenSubtitle,
                onBack = onBack
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(TempleMaroonDark, DeepMaroon)))
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.searchScreenTitle, style = MaterialTheme.typography.headlineMedium, color = BrightGold)
                        Text(strings.searchScreenSubtitle, style = MaterialTheme.typography.labelSmall, color = SoftIvory.copy(alpha = 0.85f))
                    }
                    IconButton(
                        onClick = { viewModel.navigateTo(AppRoute.Settings) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Default.Settings, contentDescription = strings.settingsTitle, tint = BrightGold)
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(strings.searchPlaceholder) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = strings.clearLabel)
                            }
                        }
                        IconButton(
                            onClick = {
                                val ok = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                                if (ok) startVoiceSearch() else audioPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        ) {
                            Icon(Icons.Default.Mic, contentDescription = "Voice search", tint = if (isVoiceActive) SaffronOrange else DeepMaroon)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("global_search_input")
            )
        }

        // Live Suggestions Strip while typing
        if (liveSuggestions.isNotEmpty()) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                items(liveSuggestions) { term ->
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

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (trimmed.isEmpty()) {
                if (history.isNotEmpty()) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(strings.recentSearchesTitle, style = MaterialTheme.typography.titleMedium)
                            TextButton(onClick = { viewModel.clearSearchHistory() }) { Text(strings.clearLabel) }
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
            } else if (searchResults != null) {
                if (searchResults.stories.isNotEmpty()) {
                    item { Text("${strings.searchStoriesSection} (${searchResults.stories.size})", style = MaterialTheme.typography.titleMedium, color = DeepMaroon) }
                    items(searchResults.stories, key = { "st_${it.id}" }) { s ->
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
                                    Text(
                                        text = if (s.titleEnglish.isNotBlank()) "${s.titleEnglish} • ${s.subtitleTelugu}" else s.subtitleTelugu,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                if (searchResults.episodes.isNotEmpty()) {
                    item { Text("${strings.searchEpisodesSection} (${searchResults.episodes.size})", style = MaterialTheme.typography.titleMedium, color = DeepMaroon) }
                    items(searchResults.episodes, key = { "ep_${it.story.id}_${it.episode.id}" }) { hit ->
                        TempleCard(
                            onClick = {
                                viewModel.recordSearchQuery(query)
                                viewModel.navigateTo(
                                    AppRoute.StoryDetail(
                                        storyId = hit.story.id,
                                        initialChapterId = hit.chapterId,
                                        initialEpisodeId = hit.episode.id
                                    )
                                )
                            },
                            contentPadding = PaddingValues(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = DeepMaroon)
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(hit.episode.titleTelugu, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${hit.story.titleTelugu} • ${hit.chapterTitle}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                                }
                            }
                        }
                    }
                }

                if (searchResults.songs.isNotEmpty()) {
                    item { Text("${strings.searchSongsSection} (${searchResults.songs.size})", style = MaterialTheme.typography.titleMedium, color = DeepMaroon) }
                    items(searchResults.songs, key = { "sg_${it.id}" }) { song ->
                        TempleCard(
                            onClick = {
                                viewModel.recordSearchQuery(query)
                                viewModel.playDevotionalSong(song)
                                viewModel.openFullScreenMusicPlayer(true)
                            },
                            contentPadding = PaddingValues(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.MusicNote, contentDescription = null, tint = SaffronOrange)
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(song.titleTelugu, style = MaterialTheme.typography.titleSmall)
                                    Text("${song.artistOrComposerTelugu} • ${song.category.titleTelugu}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }

                if (searchResults.mantras.isNotEmpty()) {
                    item { Text("${strings.searchMantrasSection} (${searchResults.mantras.size})", style = MaterialTheme.typography.titleMedium, color = DeepMaroon) }
                    items(searchResults.mantras, key = { "mn_${it.id}" }) { m ->
                        val isFav = favorites.any { it.itemId == m.id }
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
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(m.nameTelugu, style = MaterialTheme.typography.titleSmall)
                                    Text(m.mantraTextTelugu, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                IconButton(
                                    onClick = { viewModel.toggleFavorite(m.id, "sloka", m.nameTelugu, m.mantraTextTelugu) },
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                        contentDescription = strings.addToFavoritesLabel,
                                        tint = if (isFav) SaffronOrange else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                if (searchResults.temples.isNotEmpty()) {
                    item { Text("${strings.searchTemplesSection} (${searchResults.temples.size})", style = MaterialTheme.typography.titleMedium, color = DeepMaroon) }
                    items(searchResults.temples, key = { "tp_${it.id}" }) { t ->
                        TempleCard(
                            onClick = {
                                viewModel.recordSearchQuery(query)
                                viewModel.navigateTo(AppRoute.TempleDetail(t.id))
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

                if (searchResults.festivals.isNotEmpty()) {
                    item { Text("${strings.searchFestivalsSection} (${searchResults.festivals.size})", style = MaterialTheme.typography.titleMedium, color = DeepMaroon) }
                    items(searchResults.festivals, key = { "fv_${it.id}" }) { f ->
                        TempleCard(
                            onClick = {
                                viewModel.recordSearchQuery(query)
                                viewModel.navigateTo(AppRoute.Panchangam)
                            },
                            contentPadding = PaddingValues(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Celebration, contentDescription = null, tint = SaffronOrange)
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(f.nameTelugu, style = MaterialTheme.typography.titleSmall)
                                    Text("${f.dateLabelTelugu} • ${f.significanceTelugu}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }

                if (searchResults.quotes.isNotEmpty()) {
                    item { Text("${strings.searchQuotesSection} (${searchResults.quotes.size})", style = MaterialTheme.typography.titleMedium, color = DeepMaroon) }
                    items(searchResults.quotes, key = { "qt_${it.id}" }) { q ->
                        TempleCard(
                            onClick = {
                                viewModel.recordSearchQuery(query)
                                viewModel.navigateTo(AppRoute.StoryDetail(q.storyId, initialEpisodeId = q.episodeId))
                            },
                            contentPadding = PaddingValues(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.FormatQuote, contentDescription = null, tint = DeepMaroon)
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(q.quoteTelugu, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    Text(q.sourceTelugu, style = MaterialTheme.typography.labelSmall, color = SaffronOrange)
                                }
                            }
                        }
                    }
                }

                if (searchResults.isEmpty) {
                    item {
                        TempleCard {
                            Text("“$query” — ${strings.noSearchResultsMessage}", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Dedicated Favorites Tab Screen (5th Bottom Navigation Tab).
 * Supports filtering across All, Stories, Episodes, Songs, and Slokas with local Room persistence.
 */
@Composable
fun FavoritesScreen(
    viewModel: DivyaKathaluViewModel,
    onBack: () -> Unit = { viewModel.navigateBack() },
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val strings = LocalAppStrings.current
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    var selectedFilter by remember { mutableStateOf("all") }

    val filtered = remember(favorites, selectedFilter) {
        if (selectedFilter == "all") favorites
        else favorites.filter { it.itemType == selectedFilter }
    }

    val filterChips = listOf(
        "all" to strings.filterAll,
        "story" to strings.filterStories,
        "episode" to strings.filterEpisodes,
        "song" to strings.filterSongs,
        "sloka" to strings.filterSlokas,
        "temple" to strings.searchTemplesSection
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("favorites_screen")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(TempleMaroonDark, DeepMaroon)))
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("favorites_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.backLabel, tint = BrightGold)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(strings.favoritesTitle, style = MaterialTheme.typography.headlineMedium, color = BrightGold)
                    Text(strings.favoritesSubtitle, style = MaterialTheme.typography.labelSmall, color = SoftIvory.copy(alpha = 0.85f))
                }
                IconButton(
                    onClick = { viewModel.navigateTo(AppRoute.Settings) },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("favorites_settings_button")
                ) {
                    Icon(Icons.Default.Settings, contentDescription = strings.settingsTitle, tint = BrightGold)
                }
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filterChips) { (key, label) ->
                val count = if (key == "all") favorites.size else favorites.count { it.itemType == key }
                FilterChip(
                    selected = selectedFilter == key,
                    onClick = { selectedFilter = key },
                    label = { Text("$label ($count)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = DeepMaroon,
                        selectedLabelColor = BrightGold
                    )
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (filtered.isEmpty()) {
                item {
                    TempleCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.FavoriteBorder, contentDescription = null, tint = SaffronOrange, modifier = Modifier.size(42.dp))
                            Text(strings.emptyFavoritesTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(strings.emptyFavoritesBody, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            } else {
                items(filtered, key = { it.itemId }) { fav ->
                    TempleCard(
                        onClick = {
                            when (fav.itemType) {
                                "story" -> viewModel.navigateTo(AppRoute.StoryDetail(fav.itemId))
                                "episode" -> {
                                    val parentId = fav.parentStoryId
                                    val epId = fav.itemId.removePrefix("ep_${parentId}_")
                                    if (!parentId.isNullOrBlank()) {
                                        viewModel.navigateTo(AppRoute.StoryDetail(parentId, initialEpisodeId = epId))
                                    }
                                }
                                "song" -> viewModel.repository.getSongById(fav.itemId)?.let {
                                    viewModel.playDevotionalSong(it)
                                    viewModel.openFullScreenMusicPlayer(true)
                                }
                                "sloka" -> viewModel.navigateTo(AppRoute.Japamala)
                                "temple" -> viewModel.navigateTo(AppRoute.TempleDetail(fav.itemId))
                                else -> viewModel.navigateTo(AppRoute.Wallpapers)
                            }
                        },
                        contentPadding = PaddingValues(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val icon = when (fav.itemType) {
                                "story" -> Icons.Default.AutoStories
                                "episode" -> Icons.AutoMirrored.Filled.MenuBook
                                "song" -> Icons.Default.MusicNote
                                "sloka" -> Icons.Default.SelfImprovement
                                "temple" -> Icons.Default.AccountBalance
                                else -> Icons.Default.Favorite
                            }
                            Icon(icon, contentDescription = null, tint = SaffronOrange)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(fav.titleTelugu, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(fav.subtitleTelugu, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            IconButton(
                                onClick = {
                                    viewModel.toggleFavorite(fav.itemId, fav.itemType, fav.titleTelugu, fav.subtitleTelugu, fav.parentStoryId)
                                },
                                modifier = Modifier.size(44.dp)
                            ) {
                                Icon(Icons.Default.Favorite, contentDescription = strings.removeFromFavoritesLabel, tint = SaffronOrange)
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Settings, 6-Language Selector, Bookmarks & Offline Downloads Screen.
 * Operates completely without Firebase Authentication — persists all preferences locally in Room.
 */
@Composable
fun SettingsAndOfflineScreen(
    viewModel: DivyaKathaluViewModel,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    if (onBack != null) {
        BackHandler(onBack = onBack)
    }

    val context = LocalContext.current
    val devotional = LocalDevotionalColors.current
    val strings = LocalAppStrings.current
    val selectedLanguage by viewModel.selectedLanguage.collectAsStateWithLifecycle()
    val narrationLanguage by viewModel.narrationLanguage.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val downloads by viewModel.downloadedStories.collectAsStateWithLifecycle()
    val settings by viewModel.userSettings.collectAsStateWithLifecycle()
    val mantraSessions by viewModel.mantraSessions.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val isTelugu = selectedLanguage == AppLanguage.TELUGU

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Settings & Language, 1 = Offline, 2 = Bookmarks
    var editableName by remember(settings.displayName) { mutableStateOf(settings.displayName) }
    var showLogoutConfirmDialog by remember { mutableStateOf(false) }

    if (showLogoutConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirmDialog = false },
            title = {
                Text(
                    text = if (isTelugu) "లాగ్అవుట్ నిర్ధారణ" else "Confirm Logout",
                    fontWeight = FontWeight.Bold,
                    color = DeepMaroon
                )
            },
            text = {
                Text(
                    text = if (isTelugu) {
                        "మీరు నిజంగా లాగ్అవుట్ అవ్వాలనుకుంటున్నారా? తదుపరిసారి యాప్ తెరిచినప్పుడు మళ్ళీ లాగిన్ చేయాలి."
                    } else {
                        "Are you sure you want to log out? You will need to log in again next time you open the app."
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutConfirmDialog = false
                        viewModel.logoutUser(context)
                        Toast.makeText(
                            context,
                            if (isTelugu) "విజయవంతంగా లాగ్అవుట్ అయ్యారు." else "Logged out successfully.",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFC62828),
                        contentColor = SoftIvory
                    ),
                    modifier = Modifier.testTag("settings_confirm_logout_button")
                ) {
                    Text(if (isTelugu) "లాగ్అవుట్" else "Log Out")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showLogoutConfirmDialog = false },
                    modifier = Modifier.testTag("settings_cancel_logout_button")
                ) {
                    Text(if (isTelugu) "రద్దు" else "Cancel")
                }
            }
        )
    }

    val notifPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            DevotionalNotificationHelper.sendDevotionalReminder(
                context,
                "${strings.appTitle} — ${strings.dailyBhaktiBadge}",
                "Sri Rama Jayam! Time for your daily devotional reading & chanting."
            )
            Toast.makeText(context, "Reminder sent!", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "Notification permission denied.", Toast.LENGTH_SHORT).show()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("settings_offline_screen")
    ) {
        if (onBack != null) {
            DevotionalTopBar(
                titleTelugu = strings.settingsTitle,
                subtitleTelugu = "${selectedLanguage.nativeName} • ${settings.displayName}",
                onBack = onBack
            )
        } else {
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
                        modifier = Modifier.size(52.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = BrightGold, modifier = Modifier.size(28.dp))
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.settingsTitle, style = MaterialTheme.typography.titleLarge, color = BrightGold)
                        Text(
                            text = "${settings.displayName} • ${selectedLanguage.nativeName} • ${mantraSessions.size} sessions",
                            style = MaterialTheme.typography.labelSmall,
                            color = SoftIvory.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }

        TabRow(selectedTabIndex = selectedTab, contentColor = DeepMaroon) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text(strings.settingsTitle.substringBefore(" &")) })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("${strings.offlineLibraryTab} (${downloads.size})") })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("${strings.bookmarksTab} (${bookmarks.size})") })
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (selectedTab) {
                0 -> {
                    // Devotional Account & Authentication Card (Login / Register / Profile / Logout)
                    item {
                        TempleCard(modifier = Modifier.fillMaxWidth().testTag("settings_account_card")) {
                            val user = currentUser
                            if (user != null) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = DeepMaroon,
                                        border = BorderStroke(1.5.dp, BrightGold),
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = user.fullName.take(1).uppercase(),
                                                style = MaterialTheme.typography.titleMedium,
                                                color = BrightGold,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(user.fullName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = user.email.ifBlank { user.mobileNumber },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { viewModel.navigateProtected(AppRoute.Profile) },
                                        colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon, contentColor = BrightGold),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(if (isTelugu) "నా ఖాతా" else "My Account")
                                    }
                                    OutlinedButton(
                                        onClick = { showLogoutConfirmDialog = true },
                                        modifier = Modifier.weight(1f).testTag("settings_logout_button")
                                    ) {
                                        Text(if (isTelugu) "లాగ్అవుట్" else "Log Out")
                                    }
                                }
                            } else {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Icon(Icons.Default.Person, contentDescription = null, tint = DeepMaroon)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isTelugu) "దివ్య కథలు ఖాతా" else "Divya Kathalu Account",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = if (isTelugu) "లాగిన్ చేసి మీ వ్యక్తిగత భక్తి ప్రొఫైల్ మరియు సాధన వివరాలను సురక్షితంగా ఉంచుకోండి."
                                            else "Sign in to access your personal devotional profile and progress.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { viewModel.navigateTo(AppRoute.Login()) },
                                        colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon, contentColor = BrightGold),
                                        modifier = Modifier.weight(1f).testTag("settings_login_button")
                                    ) {
                                        Text(if (isTelugu) "లాగిన్" else "Log In")
                                    }
                                    OutlinedButton(
                                        onClick = { viewModel.navigateTo(AppRoute.Register) },
                                        modifier = Modifier.weight(1f).testTag("settings_register_button")
                                    ) {
                                        Text(if (isTelugu) "నమోదు" else "Register")
                                    }
                                }
                            }
                        }
                    }

                    // 6-Language Selector Card (Telugu, English, Hindi, Tamil, Kannada, Malayalam)
                    item {
                        TempleCard(modifier = Modifier.testTag("language_selector_card")) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Default.Language, contentDescription = null, tint = DeepMaroon)
                                Column {
                                    Text(strings.languageSettingsTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(strings.languageSettingsSubtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                AppLanguage.entries.chunked(2).forEach { pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        pair.forEach { lang ->
                                            val isSelected = selectedLanguage == lang
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = if (isSelected) DeepMaroon else MaterialTheme.colorScheme.surfaceVariant,
                                                border = BorderStroke(1.dp, if (isSelected) BrightGold else devotional.goldBorder.copy(alpha = 0.5f)),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clickable { viewModel.selectLanguage(lang) }
                                                    .testTag("lang_option_${lang.code}")
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Column {
                                                        Text(
                                                            text = lang.nativeName,
                                                            style = MaterialTheme.typography.titleSmall,
                                                            color = if (isSelected) BrightGold else MaterialTheme.colorScheme.onSurface
                                                        )
                                                        Text(
                                                            text = lang.englishName,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = if (isSelected) SoftIvory.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                    if (isSelected) {
                                                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = BrightGold, modifier = Modifier.size(18.dp))
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Dedicated Story Narration Language Selector (Independent from App UI Language)
                    item {
                        TempleCard(modifier = Modifier.testTag("narration_language_card")) {
                            Text(
                                text = if (isTelugu) "కథా శ్రవణ భాష" else "Story Narration Language",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (isTelugu) {
                                    "యాప్ UI భాష మార్చినా ప్రస్తుతం ప్లే అవుతున్న కథా ఆడియో ఆగిపోదు. తదుపరి కథా శ్రవణానికి భాషను ఇక్కడ ఎంచుకోండి."
                                } else {
                                    "Changing the app UI language does not interrupt active story narration. Choose your preferred narration language below."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(AppLanguage.TELUGU, AppLanguage.ENGLISH).forEach { lang ->
                                    val selected = narrationLanguage == lang
                                    FilterChip(
                                        selected = selected,
                                        onClick = { viewModel.selectNarrationLanguage(lang) },
                                        label = { Text("${lang.nativeName} (${lang.englishName})") },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = DeepMaroon,
                                            selectedLabelColor = BrightGold
                                        ),
                                        modifier = Modifier.testTag("narration_lang_${lang.code}")
                                    )
                                }
                            }
                        }
                    }

                    // Audio Preferences (Persisted Playback Speed & Voice)
                    item {
                        val speeds = listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f)
                        val voices = listOf("default" to "Default", "female" to "Female", "male" to "Male")
                        TempleCard(modifier = Modifier.testTag("audio_preferences_card")) {
                            Text(
                                text = if (isTelugu) "ఆడియో ప్రాధాన్యతలు" else "Audio Preferences",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = if (isTelugu) "కథా శ్రవణ వేగం" else "Narration Speed",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(4.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(speeds) { sp ->
                                    FilterChip(
                                        selected = settings.ttsSpeed == sp,
                                        onClick = { viewModel.setNarrationSpeed(sp) },
                                        label = { Text("${sp}x") },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = DeepMaroon,
                                            selectedLabelColor = BrightGold
                                        )
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = if (isTelugu) "వాయిస్ శైలి" else "Voice Style",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                voices.forEach { (key, label) ->
                                    FilterChip(
                                        selected = settings.ttsVoiceGender == key,
                                        onClick = { viewModel.setNarrationVoiceGender(key) },
                                        label = { Text(label) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = SaffronOrange,
                                            selectedLabelColor = SoftIvory
                                        )
                                    )
                                }
                            }
                        }
                    }

                    // Display Name (Local Device Preference — No Account)
                    item {
                        TempleCard {
                            Text("Display Name (Local Device)", style = MaterialTheme.typography.titleMedium)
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
                                            Toast.makeText(context, "${strings.saveLabel} ✓", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon, contentColor = BrightGold)
                                ) {
                                    Text(strings.saveLabel)
                                }
                            }
                        }
                    }

                    // Appearance & Font Size
                    item {
                        TempleCard {
                            Text(strings.appearanceTitle, style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Default.DarkMode, contentDescription = null, tint = DeepMaroon)
                                    Text(strings.darkModeLabel, style = MaterialTheme.typography.bodyMedium)
                                }
                                Switch(
                                    checked = settings.darkThemeEnabled,
                                    onCheckedChange = { enabled -> viewModel.updateSettings { it.copy(darkThemeEnabled = enabled) } }
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Text("${strings.fontSizeLabel}: ${(settings.fontSizeScale * 100).toInt()}%", style = MaterialTheme.typography.bodySmall)
                            Slider(
                                value = settings.fontSizeScale,
                                onValueChange = { scale -> viewModel.updateSettings { it.copy(fontSizeScale = scale) } },
                                valueRange = 0.85f..1.5f
                            )
                        }
                    }

                    // Devotional Reminders
                    item {
                        TempleCard {
                            Text(strings.remindersTitle, style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(6.dp))
                            ReminderToggleRow("Morning Pooja Reminder", settings.morningPoojaReminder) { v ->
                                viewModel.updateSettings { it.copy(morningPoojaReminder = v) }
                            }
                            ReminderToggleRow("Evening Pooja Reminder", settings.eveningPoojaReminder) { v ->
                                viewModel.updateSettings { it.copy(eveningPoojaReminder = v) }
                            }
                            ReminderToggleRow("Daily Mantra Chanting Reminder", settings.dailyMantraReminder) { v ->
                                viewModel.updateSettings { it.copy(dailyMantraReminder = v) }
                            }
                            ReminderToggleRow("Daily Devotional Story Reminder", settings.dailyStoryReminder) { v ->
                                viewModel.updateSettings { it.copy(dailyStoryReminder = v) }
                            }
                            ReminderToggleRow("Festival Calendar Alerts", settings.festivalReminder) { v ->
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
                                                "${strings.appTitle} — ${strings.dailyBhaktiBadge}",
                                                "Sri Rama Jayam! Time for daily devotional reading & mantra chanting."
                                            )
                                            Toast.makeText(context, "Reminder sent!", Toast.LENGTH_SHORT).show()
                                        } else {
                                            notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        }
                                    } else {
                                        DevotionalNotificationHelper.sendDevotionalReminder(
                                            context,
                                            "${strings.appTitle} — ${strings.dailyBhaktiBadge}",
                                            "Sri Rama Jayam! Time for daily devotional reading & mantra chanting."
                                        )
                                        Toast.makeText(context, "Reminder sent!", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("test_notification_button")
                            ) {
                                Icon(Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.testReminderButton)
                            }
                        }
                    }

                    // History Management
                    item {
                        TempleCard(modifier = Modifier.testTag("history_management_card")) {
                            Text(
                                text = if (isTelugu) "చరిత్ర నిర్వహణ" else "History Management",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        viewModel.clearSearchHistory()
                                        Toast.makeText(
                                            context,
                                            if (isTelugu) "శోధన చరిత్ర తొలగించబడింది." else "Search history cleared.",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = if (isTelugu) "శోధన చరిత్ర క్లియర్" else "Clear Search",
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                OutlinedButton(
                                    onClick = {
                                        viewModel.clearListeningAndReadingHistory()
                                        Toast.makeText(
                                            context,
                                            if (isTelugu) "పఠన & శ్రవణ చరిత్ర క్లియర్ చేయబడింది." else "Reading & listening history cleared.",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = if (isTelugu) "పఠన చరిత్ర క్లియర్" else "Clear Reading",
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    // About Divya Kathalu
                    item {
                        TempleCard(modifier = Modifier.testTag("about_app_card")) {
                            Text(
                                text = if (isTelugu) "దివ్య కథలు గురించి" else "About Divya Kathalu",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = if (isTelugu) {
                                    "దివ్య కథలు – భక్తి కథలు (v1.0)\nరామాయణం, భాగవతం, మహాభారతం, హనుమాన్ చరిత్ర, భక్తి గీతాలు, జపమాల, తెలుగు పంచాంగం, పుణ్యక్షేత్ర దర్శిని, ప్రార్థన డైరీ మరియు వ్రతాల ట్రాకర్."
                                } else {
                                    "Divya Kathalu (v1.0)\nExplore Ramayanam, Bhagavatam, Mahabharatam, Hanuman Charitra, Bhakthi & Sadhanai guides, devotional songs, Japamala, Telugu Panchangam, Sacred Temples, Prayer Journal, and Vratham Tracker."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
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
                                    Text(strings.offlineManagerTitle, style = MaterialTheme.typography.titleMedium)
                                    Text("${downloads.size} items • $totalKb KB", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (downloads.isNotEmpty()) {
                                    TextButton(onClick = { viewModel.clearAllDownloads() }) { Text(strings.clearAllDownloadsLabel) }
                                }
                            }
                        }
                    }
                    if (downloads.isEmpty()) {
                        item {
                            TempleCard {
                                Text(strings.offlineEmptyMessage, style = MaterialTheme.typography.bodySmall)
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
                                        Icon(Icons.Default.Delete, contentDescription = strings.deleteLabel)
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    if (bookmarks.isEmpty()) {
                        item {
                            TempleCard {
                                Text("No bookmarks saved yet. Tap the bookmark icon while reading any episode.", style = MaterialTheme.typography.bodySmall)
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
