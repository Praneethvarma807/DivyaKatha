package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.TextDecrease
import androidx.compose.material.icons.filled.TextIncrease
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AppLanguage
import com.example.model.AppRoute
import com.example.service.LocalAppStrings
import com.example.ui.components.DevotionalTopBar
import com.example.ui.components.TeluguVoiceMissingBanner
import com.example.ui.components.TempleCard
import com.example.ui.components.formatDurationMs
import com.example.ui.theme.BrightGold
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.LocalDevotionalColors
import com.example.ui.theme.SaffronOrange
import com.example.ui.theme.SoftIvory
import com.example.ui.theme.TempleMaroonDark
import com.example.viewmodel.DivyaKathaluViewModel

@Composable
fun StoryDetailScreen(
    viewModel: DivyaKathaluViewModel,
    storyId: String,
    initialChapterId: String? = null,
    initialEpisodeId: String? = null,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val devotional = LocalDevotionalColors.current
    val strings = LocalAppStrings.current
    val selectedLanguage by viewModel.selectedLanguage.collectAsStateWithLifecycle()
    val narrationLanguage by viewModel.narrationLanguage.collectAsStateWithLifecycle()

    val story = remember(storyId) { viewModel.repository.getStoryById(storyId) }
    if (story == null) {
        Column(modifier = Modifier.fillMaxSize()) {
            DevotionalTopBar(titleTelugu = strings.navStories, onBack = onBack)
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(strings.noSearchResultsMessage)
            }
        }
        return
    }

    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val downloads by viewModel.downloadedStories.collectAsStateWithLifecycle()
    val narrationState by viewModel.storyNarrationState.collectAsStateWithLifecycle()
    val settings by viewModel.userSettings.collectAsStateWithLifecycle()
    val storyReference by viewModel.activeStoryReference.collectAsStateWithLifecycle()

    val recommendations = remember(story.id) {
        viewModel.repository.getRecommendationsForStory(story)
    }

    val resolvedInitialChapter = remember(story, initialChapterId, initialEpisodeId) {
        when {
            initialChapterId != null -> story.chapters.find { it.id == initialChapterId }
            initialEpisodeId != null -> story.chapters.find { ch -> ch.episodes.any { it.id == initialEpisodeId } }
            else -> null
        } ?: story.chapters.first()
    }

    var selectedChapterId by remember(storyId, initialChapterId, initialEpisodeId) {
        mutableStateOf(resolvedInitialChapter.id)
    }
    val selectedChapter = story.chapters.find { it.id == selectedChapterId } ?: story.chapters.first()

    val resolvedInitialEpisode = remember(story, resolvedInitialChapter, initialEpisodeId) {
        resolvedInitialChapter.episodes.find { it.id == initialEpisodeId } ?: resolvedInitialChapter.episodes.first()
    }
    var selectedEpisodeId by remember(storyId, initialChapterId, initialEpisodeId) {
        mutableStateOf(resolvedInitialEpisode.id)
    }
    val selectedEpisode = selectedChapter.episodes.find { it.id == selectedEpisodeId } ?: selectedChapter.episodes.first()
    val owner by viewModel.monthly.owner.collectAsStateWithLifecycle()
    val signedIn by viewModel.currentUser.collectAsStateWithLifecycle()
    val premium = owner != null && owner == signedIn?.userId
    val partNumber = com.example.data.StoryParts.number(story, selectedEpisode)
    if (!com.example.data.StoryParts.allowed(partNumber, premium)) {
        val te = selectedLanguage == AppLanguage.TELUGU
        val first = story.chapters.first()
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.fillMaxSize().padding(28.dp),
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
            horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
        ) {
            Text(if (te) "భాగం $partNumber · ప్రీమియం" else "Part $partNumber · Premium", style = MaterialTheme.typography.headlineSmall)
            Text(if (te) "మొదటి రెండు భాగాలు ఉచితం" else "The first two parts are free", modifier = Modifier.padding(16.dp))
            androidx.compose.material3.Button(onClick = { viewModel.monthly.show.value = true }) {
                Text(if (te) "నెలవారీ సభ్యత్వం" else "View monthly plan")
            }
            androidx.compose.material3.TextButton(onClick = {
                selectedChapterId = first.id
                selectedEpisodeId = first.episodes.first().id
            }) { Text(if (te) "మొదటి భాగం చదవండి" else "Read part one") }
            androidx.compose.material3.TextButton(onClick = onBack) { Text(if (te) "వెనుకకు" else "Back") }
        }
        return
    }
    var showStoryExplanation by remember(storyId, selectedEpisode.id) { mutableStateOf(false) }

    // Flat episode list for Prev / Next navigation across chapters
    val flatEpisodes = remember(story) {
        story.chapters.flatMap { ch -> ch.episodes.map { ep -> ch.id to ep } }
    }
    val currentFlatIndex = flatEpisodes.indexOfFirst { it.second.id == selectedEpisode.id }.coerceAtLeast(0)
    val progressPct = (currentFlatIndex + 1).toFloat() / flatEpisodes.size.coerceAtLeast(1)

    // Language availability handling (never silently hide unavailable translations)
    val useEnglishText = selectedLanguage == AppLanguage.ENGLISH && selectedEpisode.paragraphsEnglish.isNotEmpty()
    val isLanguageContentAvailable = when (selectedLanguage) {
        AppLanguage.TELUGU -> true
        AppLanguage.ENGLISH -> selectedEpisode.paragraphsEnglish.isNotEmpty()
        else -> story.availableLanguages.contains(selectedLanguage)
    }
    val displayedStoryTitle = if (useEnglishText && story.titleEnglish.isNotBlank()) story.titleEnglish else story.titleTelugu
    val displayedStoryIntro = if (useEnglishText && story.introEnglish.isNotBlank()) story.introEnglish else story.introTelugu
    val displayedEpisodeTitle = if (useEnglishText && selectedEpisode.titleEnglish.isNotBlank()) selectedEpisode.titleEnglish else selectedEpisode.titleTelugu
    val displayedParagraphs = if (useEnglishText) selectedEpisode.paragraphsEnglish else selectedEpisode.paragraphsTelugu
    val displayedMoral = if (useEnglishText && selectedEpisode.moralEnglish.isNotBlank()) selectedEpisode.moralEnglish else selectedEpisode.moralTelugu

    LaunchedEffect(story.id, selectedChapter.id, selectedEpisode.id) {
        viewModel.markEpisodeRead(story, selectedChapter.id, selectedEpisode)
    }

    LaunchedEffect(story.id, selectedLanguage) {
        viewModel.loadStoryOpenApiReference(story)
    }

    val isStoryFav = favorites.any { it.itemId == story.id }
    val episodeFavId = "ep_${story.id}_${selectedEpisode.id}"
    val isEpisodeFav = favorites.any { it.itemId == episodeFavId }
    val isBookmarked = bookmarks.any { it.id == "${story.id}:${selectedEpisode.id}" }
    val isDownloaded = downloads.any { it.storyId == story.id }
    val isThisEpisodeLoaded = narrationState.currentStoryId == story.id &&
        narrationState.currentEpisodeId == selectedEpisode.id
    val isThisEpisodePlaying = isThisEpisodeLoaded && narrationState.isPlaying

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("story_detail_screen")
    ) {
        DevotionalTopBar(
            titleTelugu = displayedStoryTitle,
            subtitleTelugu = selectedChapter.titleTelugu,
            onBack = onBack,
            actions = {
                IconButton(
                    onClick = { viewModel.toggleFavorite(story.id, "story", story.titleTelugu, story.subtitleTelugu) },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("story_favorite_button")
                ) {
                    Icon(
                        imageVector = if (isStoryFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = strings.addToFavoritesLabel,
                        tint = if (isStoryFav) BrightGold else SoftIvory
                    )
                }
                IconButton(
                    onClick = { viewModel.toggleBookmark(story, selectedChapter.id, selectedEpisode) },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = strings.bookmarksTab,
                        tint = if (isBookmarked) BrightGold else SoftIvory
                    )
                }
            }
        )

        LinearProgressIndicator(
            progress = { progressPct },
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp),
            color = SaffronOrange
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 124.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Story Hero, Deity & Source Metadata
            item {
                TempleCard(contentPadding = PaddingValues(0.dp)) {
                    Image(
                        painter = painterResource(story.imageRes),
                        contentDescription = displayedStoryTitle,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(175.dp)
                    )
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(displayedStoryTitle, style = MaterialTheme.typography.headlineSmall)
                        if (story.deityDisplayTelugu.isNotBlank() || story.sourceReference.isNotBlank()) {
                            Text(
                                text = listOf(story.deityDisplayTelugu, story.sourceReference)
                                    .filter { it.isNotBlank() }
                                    .joinToString(" • "),
                                style = MaterialTheme.typography.labelMedium,
                                color = SaffronOrange
                            )
                        }
                        Text(displayedStoryIntro, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            // Explicit Language Unavailability Banner with 1-tap Switch
            if (!isLanguageContentAvailable) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = devotional.cardHighlight,
                        border = BorderStroke(1.dp, SaffronOrange),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("language_unavailable_banner")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Default.Language, contentDescription = null, tint = SaffronOrange)
                                Text(
                                    text = strings.contentNotAvailableInLanguageTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TempleMaroonDark,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = strings.contentNotAvailableInLanguageBody,
                                style = MaterialTheme.typography.bodySmall,
                                color = TempleMaroonDark
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { viewModel.selectLanguage(AppLanguage.TELUGU) },
                                    colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon, contentColor = BrightGold)
                                ) {
                                    Text(strings.switchToTeluguButton)
                                }
                                if (selectedEpisode.paragraphsEnglish.isNotEmpty() && selectedLanguage != AppLanguage.ENGLISH) {
                                    OutlinedButton(onClick = { viewModel.selectLanguage(AppLanguage.ENGLISH) }) {
                                        Text("English")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Story Audio Playback Error Banner with Retry
            if (isThisEpisodeLoaded && narrationState.errorMessage != null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFFFF3E0),
                        border = BorderStroke(1.dp, SaffronOrange),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(strings.storyPlaybackErrorTitle, style = MaterialTheme.typography.titleSmall, color = TempleMaroonDark, fontWeight = FontWeight.Bold)
                            Text(narrationState.errorMessage.orEmpty(), style = MaterialTheme.typography.bodySmall, color = TempleMaroonDark)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { viewModel.storyNarrationService.retry() }) {
                                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(strings.retryLabel)
                                }
                                if (!narrationState.isLanguageVoiceAvailable) {
                                    OutlinedButton(onClick = {
                                        try {
                                            context.startActivity(viewModel.createInstallTeluguVoiceIntent())
                                        } catch (_: Exception) {
                                        }
                                    }) {
                                        Text(strings.voiceInstallAction)
                                    }
                                }
                            }
                        }
                    }
                }
            } else if (!narrationState.isLanguageVoiceAvailable &&
                context.resources.getIdentifier("te_${story.id}_$partNumber", "raw", context.packageName) != 0) {
                item {
                    Text(if (selectedLanguage == AppLanguage.TELUGU) "ఆఫ్‌లైన్ తెలుగు ఆడియో అందుబాటులో ఉంది" else "Offline Telugu narration available",
                        style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 8.dp))
                }
            } else if (!narrationState.isLanguageVoiceAvailable && narrationState.voiceStatusMessage.isNotBlank()) {
                item {
                    TeluguVoiceMissingBanner(
                        messageTelugu = narrationState.voiceStatusMessage,
                        onInstallClick = {
                            try {
                                context.startActivity(viewModel.createInstallTeluguVoiceIntent())
                            } catch (_: Exception) {
                            }
                        }
                    )
                }
            }

            // Action Controls Bar: Play Story Narration, Text Size, Download, Share
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            if (isThisEpisodeLoaded && narrationState.errorMessage == null) {
                                viewModel.storyNarrationService.togglePlayPause()
                            } else {
                                viewModel.playStoryEpisode(story, selectedEpisode, 0, 0L, narrationLanguage)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon, contentColor = BrightGold),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("story_play_narration_button")
                    ) {
                        Icon(if (isThisEpisodePlaying) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isThisEpisodePlaying) strings.pauseLabel else strings.listenStoryButton,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, devotional.goldBorder)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    viewModel.updateSettings { it.copy(fontSizeScale = (it.fontSizeScale - 0.1f).coerceAtLeast(0.85f)) }
                                },
                                modifier = Modifier.size(44.dp)
                            ) {
                                Icon(Icons.Default.TextDecrease, contentDescription = "Decrease font")
                            }
                            IconButton(
                                onClick = {
                                    viewModel.updateSettings { it.copy(fontSizeScale = (it.fontSizeScale + 0.1f).coerceAtMost(1.5f)) }
                                },
                                modifier = Modifier.size(44.dp)
                            ) {
                                Icon(Icons.Default.TextIncrease, contentDescription = "Increase font")
                            }
                        }
                    }

                    IconButton(
                        onClick = { viewModel.toggleDownloadStory(story) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = if (isDownloaded) Icons.Default.DownloadDone else Icons.Default.Download,
                            contentDescription = strings.offlineLibraryTab,
                            tint = if (isDownloaded) SaffronOrange else MaterialTheme.colorScheme.onBackground
                        )
                    }

                    IconButton(
                        onClick = {
                            val shareText = "$displayedStoryTitle\n$displayedEpisodeTitle\n\n${displayedParagraphs.firstOrNull().orEmpty()}\n\n$displayedMoral\n— ${strings.appTitle}"
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(Intent.createChooser(intent, strings.shareLabel))
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = strings.shareLabel)
                    }
                }
            }

            // Inline Story Audio Player Card (Play/Pause/Resume/Stop, 0.75x-2x Speed, Sleep Timer, Progress & Seek, Auto-Next)
            if (isThisEpisodeLoaded) {
                item {
                    val speeds = listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f)
                    val totalMs = narrationState.durationMs.coerceAtLeast(1L)
                    val posMs = narrationState.currentPositionMs.coerceIn(0L, totalMs)
                    val isTeluguUi = selectedLanguage == AppLanguage.TELUGU
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = TempleMaroonDark,
                        border = BorderStroke(1.dp, BrightGold.copy(alpha = 0.65f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("story_inline_audio_player")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    if (narrationState.isLoading || narrationState.isBuffering) {
                                        CircularProgressIndicator(color = BrightGold, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                                    } else {
                                        Icon(Icons.Default.GraphicEq, contentDescription = null, tint = BrightGold, modifier = Modifier.size(20.dp))
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = displayedEpisodeTitle,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = SoftIvory,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = when {
                                                narrationState.isLoading || narrationState.isBuffering -> if (isTeluguUi) "ఆడియో లోడ్ అవుతోంది..." else "Loading story audio..."
                                                narrationState.isPlaying -> if (isTeluguUi) "వినబడుతోంది • ${narrationState.playbackSpeed}x" else "Playing • ${narrationState.playbackSpeed}x"
                                                narrationState.isPaused -> if (isTeluguUi) "నిలిపివేయబడింది" else "Paused"
                                                else -> displayedStoryTitle
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = BrightGold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { viewModel.openFullScreenStoryPlayer(true) },
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(Icons.Default.OpenInFull, contentDescription = "Open Full Player", tint = BrightGold, modifier = Modifier.size(18.dp))
                                }
                            }

                            // Seekable Progress Slider + Current / Total Duration
                            Slider(
                                value = posMs.toFloat(),
                                onValueChange = { viewModel.storyNarrationService.seekToPositionMs(it.toLong()) },
                                valueRange = 0f..totalMs.toFloat(),
                                colors = SliderDefaults.colors(
                                    thumbColor = BrightGold,
                                    activeTrackColor = BrightGold,
                                    inactiveTrackColor = SoftIvory.copy(alpha = 0.25f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("story_inline_seek_slider")
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(formatDurationMs(posMs), style = MaterialTheme.typography.labelSmall, color = SoftIvory.copy(alpha = 0.85f))
                                Text(
                                    "${narrationState.currentSentenceIndex + 1}/${(narrationState.currentTrack?.sentences?.size ?: 1).coerceAtLeast(1)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BrightGold
                                )
                                Text(formatDurationMs(totalMs), style = MaterialTheme.typography.labelSmall, color = SoftIvory.copy(alpha = 0.85f))
                            }

                            // Transport Buttons (Rewind, Play/Pause, Stop, Forward)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = { viewModel.storyNarrationService.previousSentence() },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(Icons.Default.FastRewind, contentDescription = strings.previousLabel, tint = SoftIvory)
                                }
                                Button(
                                    onClick = { viewModel.storyNarrationService.togglePlayPause() },
                                    colors = ButtonDefaults.buttonColors(containerColor = BrightGold, contentColor = TempleMaroonDark),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.testTag("story_inline_play_pause_button")
                                ) {
                                    Icon(if (narrationState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text(if (narrationState.isPlaying) strings.pauseLabel else if (narrationState.isPaused) strings.resumeLabel else strings.playLabel)
                                }
                                IconButton(
                                    onClick = { viewModel.storyNarrationService.stop() },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("story_inline_stop_button")
                                ) {
                                    Icon(Icons.Default.Stop, contentDescription = strings.stopLabel, tint = SoftIvory)
                                }
                                IconButton(
                                    onClick = { viewModel.storyNarrationService.nextSentence() },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(Icons.Default.FastForward, contentDescription = strings.nextLabel, tint = SoftIvory)
                                }
                            }

                            // Playback Speed Chips (0.75x, 1x, 1.25x, 1.5x) + Auto-Next
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                items(speeds) { sp ->
                                    val label = if (sp == 1.0f) "1x" else "${sp}x"
                                    FilterChip(
                                        selected = narrationState.playbackSpeed == sp,
                                        onClick = { viewModel.setNarrationSpeed(sp) },
                                        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = BrightGold,
                                            selectedLabelColor = TempleMaroonDark,
                                            labelColor = SoftIvory
                                        )
                                    )
                                }
                                item {
                                    FilterChip(
                                        selected = narrationState.autoNextEnabled,
                                        onClick = { viewModel.storyNarrationService.toggleAutoNext() },
                                        label = { Text(if (isTeluguUi) "ఆటో-తదుపరి" else "Auto-Next", style = MaterialTheme.typography.labelSmall) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = SaffronOrange,
                                            selectedLabelColor = SoftIvory,
                                            labelColor = SoftIvory
                                        )
                                    )
                                }
                                item {
                                    val remSec = narrationState.sleepTimerRemainingSec
                                    val nextMinutes = when {
                                        remSec <= 0 -> 15
                                        remSec <= 15 * 60 -> 30
                                        else -> 0
                                    }
                                    val timerLabel = if (remSec > 0) {
                                        "${(remSec + 59) / 60}m"
                                    } else {
                                        if (isTeluguUi) "స్లీప్" else "Sleep"
                                    }
                                    FilterChip(
                                        selected = remSec > 0,
                                        onClick = { viewModel.storyNarrationService.setSleepTimerMinutes(nextMinutes) },
                                        label = { Text(timerLabel, style = MaterialTheme.typography.labelSmall) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = BrightGold,
                                            selectedLabelColor = TempleMaroonDark,
                                            labelColor = SoftIvory
                                        ),
                                        modifier = Modifier.testTag("story_inline_sleep_timer_chip")
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Chapter Selector
            if (story.chapters.size > 1) {
                item {
                    Text("${strings.chaptersLabel} (${story.chapters.size})", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(story.chapters, key = { it.id }) { chapter ->
                            FilterChip(
                                selected = chapter.id == selectedChapter.id,
                                onClick = {
                                    selectedChapterId = chapter.id
                                    selectedEpisodeId = chapter.episodes.first().id
                                },
                                label = { Text(chapter.titleTelugu) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = DeepMaroon,
                                    selectedLabelColor = BrightGold
                                )
                            )
                        }
                    }
                }
            }

            // Episode Selector
            if (selectedChapter.episodes.size > 1) {
                item {
                    Text("${selectedChapter.titleTelugu} — ${strings.episodesLabel} (${selectedChapter.episodes.size})", style = MaterialTheme.typography.titleSmall, color = SaffronOrange)
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(selectedChapter.episodes, key = { it.id }) { ep ->
                            FilterChip(
                                selected = ep.id == selectedEpisode.id,
                                onClick = { selectedEpisodeId = ep.id },
                                label = {
                                    Text(
                                        text = (if (!com.example.data.StoryParts.allowed(com.example.data.StoryParts.number(story, ep), premium)) "🔒 " else "") + "${ep.episodeNumber}. ${ep.titleTelugu.removePrefix("అధ్యాయం ${ep.episodeNumber}: ")}",
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SaffronOrange,
                                    selectedLabelColor = SoftIvory
                                )
                            )
                        }
                    }
                }
            }

            // Active Episode Story Reader Card
            item {
                TempleCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = displayedEpisodeTitle,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = {
                                viewModel.toggleFavorite(
                                    itemId = episodeFavId,
                                    itemType = "episode",
                                    titleTelugu = selectedEpisode.titleTelugu,
                                    subtitleTelugu = story.titleTelugu,
                                    parentStoryId = story.id
                                )
                            },
                            modifier = Modifier
                                .size(44.dp)
                                .testTag("episode_favorite_button")
                        ) {
                            Icon(
                                imageVector = if (isEpisodeFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = strings.addToFavoritesLabel,
                                tint = if (isEpisodeFav) SaffronOrange else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${selectedEpisode.summaryTelugu} • ~${selectedEpisode.estimatedMinutes} min",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(14.dp))

                    val scaledFontSize = (16.5f * settings.fontSizeScale).sp
                    val scaledLineHeight = (28f * settings.fontSizeScale).sp

                    displayedParagraphs.forEachIndexed { idx, paragraph ->
                        val isHighlighted = isThisEpisodeLoaded && narrationState.currentSentenceIndex == idx + 1
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isHighlighted) devotional.cardHighlight else Color.Transparent
                                )
                                .clickable {
                                    viewModel.playStoryEpisode(story, selectedEpisode, startSentenceIndex = idx + 1, startPositionMs = 0L, narrationLanguage = narrationLanguage)
                                }
                                .padding(horizontal = if (isHighlighted) 10.dp else 0.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = paragraph,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = scaledFontSize,
                                    lineHeight = scaledLineHeight
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                    }

                    Spacer(Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = devotional.cardHighlight,
                        border = BorderStroke(1.dp, devotional.goldBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(strings.moralTitle, style = MaterialTheme.typography.labelLarge, color = TempleMaroonDark, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(4.dp))
                            Text(displayedMoral, style = MaterialTheme.typography.bodyMedium, color = TempleMaroonDark)
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    // Honest AI Story Explanation / Study Notes Card (Preserves original story text untouched)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, devotional.goldBorder.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showStoryExplanation = !showStoryExplanation }
                            .testTag("story_ai_explanation_toggle")
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = SaffronOrange, modifier = Modifier.size(18.dp))
                                    Text("కథా భావార్థం & AI వివరణ", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                }
                                Icon(
                                    imageVector = if (showStoryExplanation) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = null,
                                    tint = DeepMaroon
                                )
                            }
                            if (showStoryExplanation) {
                                Text(
                                    text = "సారాంశం: ${selectedEpisode.summaryTelugu}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "ధర్మ సందేశం: $displayedMoral",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(Modifier.height(4.dp))
                                Button(
                                    onClick = { viewModel.askAboutStoryInAiChat(displayedStoryTitle, displayedEpisodeTitle) },
                                    colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon, contentColor = BrightGold),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.testTag("story_ask_firebase_ai_button")
                                ) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        if (selectedLanguage == AppLanguage.TELUGU) "Firebase AI లో లోతైన వివరణ అడగండి"
                                        else "Ask Firebase AI Guide about this episode"
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Cached Open API Sacred Context Card
            storyReference?.let { ref ->
                if (ref.summary.isNotBlank()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, devotional.goldBorder.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("story_open_api_reference_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (selectedLanguage == AppLanguage.TELUGU) "శాస్త్రీయ నేపథ్యం" else "Sacred Reference",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = DeepMaroon,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (ref.isFromCacheOrOffline) "${ref.sourceName} • Offline" else ref.sourceName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SaffronOrange
                                    )
                                }
                                Text(
                                    text = ref.summary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 4,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // Previous / Next Episode Navigation Buttons (seamlessly continues narration when active)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            if (currentFlatIndex > 0) {
                                val wasPlaying = isThisEpisodePlaying
                                val (prevChId, prevEp) = flatEpisodes[currentFlatIndex - 1]
                                selectedChapterId = prevChId
                                selectedEpisodeId = prevEp.id
                                if (wasPlaying) {
                                    viewModel.playStoryEpisode(story, prevEp, 0, 0L, narrationLanguage)
                                }
                            }
                        },
                        enabled = currentFlatIndex > 0,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.previousStoryButton, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Button(
                        onClick = {
                            if (currentFlatIndex < flatEpisodes.lastIndex) {
                                val wasPlaying = isThisEpisodePlaying
                                val (nextChId, nextEp) = flatEpisodes[currentFlatIndex + 1]
                                selectedChapterId = nextChId
                                selectedEpisodeId = nextEp.id
                                if (wasPlaying) {
                                    viewModel.playStoryEpisode(story, nextEp, 0, 0L, narrationLanguage)
                                }
                            }
                        },
                        enabled = currentFlatIndex < flatEpisodes.lastIndex,
                        colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon, contentColor = BrightGold),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(strings.nextStoryButton, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }

            // Related Content Recommendations (Deity & Metadata Matched)
            if (recommendations.relatedStories.isNotEmpty() || recommendations.relatedSongs.isNotEmpty() || recommendations.relatedMantras.isNotEmpty()) {
                item {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.testTag("related_recommendations_section")
                    ) {
                        Text(strings.relatedRecommendationsTitle, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)

                        if (recommendations.relatedStories.isNotEmpty()) {
                            Text(strings.relatedStoriesLabel, style = MaterialTheme.typography.titleSmall, color = SaffronOrange)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(recommendations.relatedStories, key = { it.id }) { relStory ->
                                    TempleCard(
                                        modifier = Modifier.width(205.dp),
                                        onClick = { viewModel.navigateTo(AppRoute.StoryDetail(relStory.id)) },
                                        contentPadding = PaddingValues(12.dp)
                                    ) {
                                        Image(
                                            painter = painterResource(relStory.imageRes),
                                            contentDescription = relStory.titleTelugu,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(88.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        Text(relStory.titleTelugu, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(relStory.subtitleTelugu, style = MaterialTheme.typography.labelSmall, color = SaffronOrange, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }

                        if (recommendations.relatedSongs.isNotEmpty()) {
                            Text(strings.relatedSongsLabel, style = MaterialTheme.typography.titleSmall, color = SaffronOrange)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(recommendations.relatedSongs, key = { it.id }) { relSong ->
                                    TempleCard(
                                        modifier = Modifier.width(210.dp),
                                        onClick = {
                                            viewModel.playDevotionalSong(relSong)
                                            viewModel.openFullScreenMusicPlayer(true)
                                        },
                                        contentPadding = PaddingValues(12.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.MusicNote, contentDescription = null, tint = SaffronOrange)
                                            Spacer(Modifier.width(8.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(relSong.titleTelugu, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                Text(relSong.artistOrComposerTelugu, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (recommendations.relatedMantras.isNotEmpty()) {
                            Text(strings.relatedSlokasLabel, style = MaterialTheme.typography.titleSmall, color = SaffronOrange)
                            recommendations.relatedMantras.forEach { mantra ->
                                val isSlokaFav = favorites.any { it.itemId == mantra.id }
                                TempleCard(
                                    onClick = { viewModel.navigateTo(AppRoute.Japamala) },
                                    contentPadding = PaddingValues(12.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.SelfImprovement, contentDescription = null, tint = DeepMaroon)
                                        Spacer(Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(mantra.nameTelugu, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text(mantra.mantraTextTelugu, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                        }
                                        IconButton(
                                            onClick = {
                                                viewModel.toggleFavorite(
                                                    itemId = mantra.id,
                                                    itemType = "sloka",
                                                    titleTelugu = mantra.nameTelugu,
                                                    subtitleTelugu = mantra.mantraTextTelugu
                                                )
                                            },
                                            modifier = Modifier.size(40.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isSlokaFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                                contentDescription = strings.addToFavoritesLabel,
                                                tint = if (isSlokaFav) SaffronOrange else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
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
}
