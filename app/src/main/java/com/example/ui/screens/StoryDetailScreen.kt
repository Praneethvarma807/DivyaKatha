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
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TextDecrease
import androidx.compose.material.icons.filled.TextIncrease
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.DevotionalTopBar
import com.example.ui.components.TeluguVoiceMissingBanner
import com.example.ui.components.TempleCard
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
    val story = remember(storyId) { viewModel.repository.getStoryById(storyId) }
    if (story == null) {
        Column(modifier = Modifier.fillMaxSize()) {
            DevotionalTopBar(titleTelugu = "కథ", onBack = onBack)
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("కథ అందుబాటులో లేదు.")
            }
        }
        return
    }

    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val downloads by viewModel.downloadedStories.collectAsStateWithLifecycle()
    val ttsState by viewModel.ttsState.collectAsStateWithLifecycle()
    val settings by viewModel.userSettings.collectAsStateWithLifecycle()

    val resolvedInitialChapter = remember(story, initialChapterId, initialEpisodeId) {
        when {
            initialChapterId != null -> story.chapters.find { it.id == initialChapterId }
            initialEpisodeId != null -> story.chapters.find { ch -> ch.episodes.any { it.id == initialEpisodeId } }
            else -> null
        } ?: story.chapters.first()
    }

    var selectedChapterId by remember(storyId) { mutableStateOf(resolvedInitialChapter.id) }
    val selectedChapter = story.chapters.find { it.id == selectedChapterId } ?: story.chapters.first()

    val resolvedInitialEpisode = remember(selectedChapter, initialEpisodeId) {
        selectedChapter.episodes.find { it.id == initialEpisodeId } ?: selectedChapter.episodes.first()
    }
    var selectedEpisodeId by remember(selectedChapterId) { mutableStateOf(resolvedInitialEpisode.id) }
    val selectedEpisode = selectedChapter.episodes.find { it.id == selectedEpisodeId } ?: selectedChapter.episodes.first()

    // Flat episode list for Prev / Next navigation across chapters
    val flatEpisodes = remember(story) {
        story.chapters.flatMap { ch -> ch.episodes.map { ep -> ch.id to ep } }
    }
    val currentFlatIndex = flatEpisodes.indexOfFirst { it.second.id == selectedEpisode.id }.coerceAtLeast(0)
    val progressPct = (currentFlatIndex + 1).toFloat() / flatEpisodes.size.coerceAtLeast(1)

    LaunchedEffect(story.id, selectedChapter.id, selectedEpisode.id) {
        viewModel.markEpisodeRead(story, selectedChapter.id, selectedEpisode)
    }

    val isFav = favorites.any { it.itemId == story.id }
    val isBookmarked = bookmarks.any { it.id == "${story.id}:${selectedEpisode.id}" }
    val isDownloaded = downloads.any { it.storyId == story.id }
    val isThisEpisodePlaying = ttsState.currentTrack?.episodeId == selectedEpisode.id && ttsState.isPlaying
    val isThisEpisodeLoaded = ttsState.currentTrack?.episodeId == selectedEpisode.id

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("story_detail_screen")
    ) {
        DevotionalTopBar(
            titleTelugu = story.titleTelugu,
            subtitleTelugu = selectedChapter.titleTelugu,
            onBack = onBack,
            actions = {
                IconButton(
                    onClick = { viewModel.toggleFavorite(story.id, "story", story.titleTelugu, story.subtitleTelugu) },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "ఇష్టమైనవి",
                        tint = if (isFav) BrightGold else SoftIvory
                    )
                }
                IconButton(
                    onClick = { viewModel.toggleBookmark(story, selectedChapter.id, selectedEpisode) },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = "బుక్‌మార్క్",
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
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Story Hero & Intro
            item {
                TempleCard(contentPadding = PaddingValues(0.dp)) {
                    Image(
                        painter = painterResource(story.imageRes),
                        contentDescription = story.titleTelugu,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(175.dp)
                    )
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(story.titleTelugu, style = MaterialTheme.typography.headlineSmall)
                        Text(story.introTelugu, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            // Missing Telugu TTS notice if applicable
            if (!ttsState.isTeluguVoiceAvailable && ttsState.voiceStatusMessageTelugu.isNotBlank()) {
                item {
                    TeluguVoiceMissingBanner(
                        messageTelugu = ttsState.voiceStatusMessageTelugu,
                        onInstallClick = {
                            try {
                                context.startActivity(viewModel.createInstallTeluguVoiceIntent())
                            } catch (_: Exception) {
                            }
                        }
                    )
                }
            }

            // Action Controls Bar: Play Audio, Text Size, Download, Share
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            if (isThisEpisodeLoaded) {
                                viewModel.ttsEngine.togglePlayPause()
                            } else {
                                viewModel.playStoryEpisode(story, selectedEpisode, 0)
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
                        Text(if (isThisEpisodePlaying) "నిలిపివేయి" else "తెలుగులో వినండి")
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
                                Icon(Icons.Default.TextDecrease, contentDescription = "అక్షర పరిమాణం తగ్గించు")
                            }
                            IconButton(
                                onClick = {
                                    viewModel.updateSettings { it.copy(fontSizeScale = (it.fontSizeScale + 0.1f).coerceAtMost(1.5f)) }
                                },
                                modifier = Modifier.size(44.dp)
                            ) {
                                Icon(Icons.Default.TextIncrease, contentDescription = "అక్షర పరిమాణం పెంచు")
                            }
                        }
                    }

                    IconButton(
                        onClick = { viewModel.toggleDownloadStory(story) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = if (isDownloaded) Icons.Default.DownloadDone else Icons.Default.Download,
                            contentDescription = "ఆఫ్‌లైన్ సేవ్",
                            tint = if (isDownloaded) SaffronOrange else MaterialTheme.colorScheme.onBackground
                        )
                    }

                    IconButton(
                        onClick = {
                            val shareText = "${story.titleTelugu}\n${selectedEpisode.titleTelugu}\n\n${selectedEpisode.paragraphsTelugu.firstOrNull().orEmpty()}\n\nనీతి: ${selectedEpisode.moralTelugu}\n— దివ్య కథలు"
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(Intent.createChooser(intent, "కథ పంచండి"))
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = "పంచండి")
                    }
                }
            }

            // Chapter Selector (Kandas / Skandhas / Parts)
            if (story.chapters.size > 1) {
                item {
                    Text("కాండలు / భాగాలు (${story.chapters.size})", style = MaterialTheme.typography.titleMedium)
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

            // Episode Selector within Selected Chapter
            if (selectedChapter.episodes.size > 1) {
                item {
                    Text("${selectedChapter.titleTelugu} — అధ్యాయాలు (${selectedChapter.episodes.size})", style = MaterialTheme.typography.titleSmall, color = SaffronOrange)
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(selectedChapter.episodes, key = { it.id }) { ep ->
                            FilterChip(
                                selected = ep.id == selectedEpisode.id,
                                onClick = { selectedEpisodeId = ep.id },
                                label = {
                                    Text(
                                        text = "${ep.episodeNumber}. ${ep.titleTelugu.removePrefix("అధ్యాయం ${ep.episodeNumber}: ")}",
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
                    Text(
                        text = selectedEpisode.titleTelugu,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${selectedEpisode.summaryTelugu} • సుమారు ${selectedEpisode.estimatedMinutes} నిమిషాలు",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(14.dp))

                    val scaledFontSize = (16.5f * settings.fontSizeScale).sp
                    val scaledLineHeight = (28f * settings.fontSizeScale).sp

                    selectedEpisode.paragraphsTelugu.forEachIndexed { idx, paragraph ->
                        // Sentence index 0 in TTS track is Title, so paragraph idx corresponds to idx + 1
                        val isHighlighted = isThisEpisodeLoaded && ttsState.currentSentenceIndex == idx + 1
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isHighlighted) devotional.cardHighlight else androidx.compose.ui.graphics.Color.Transparent
                                )
                                .clickable {
                                    viewModel.playStoryEpisode(story, selectedEpisode, startSentenceIndex = idx + 1)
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
                            Text("కథా సందేశం / నీతి", style = MaterialTheme.typography.labelLarge, color = TempleMaroonDark, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(4.dp))
                            Text(selectedEpisode.moralTelugu, style = MaterialTheme.typography.bodyMedium, color = TempleMaroonDark)
                        }
                    }
                }
            }

            // Previous / Next Episode Navigation Buttons
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            if (currentFlatIndex > 0) {
                                val (prevChId, prevEp) = flatEpisodes[currentFlatIndex - 1]
                                selectedChapterId = prevChId
                                selectedEpisodeId = prevEp.id
                            }
                        },
                        enabled = currentFlatIndex > 0,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("మునుపటి కథ")
                    }
                    Button(
                        onClick = {
                            if (currentFlatIndex < flatEpisodes.lastIndex) {
                                val (nextChId, nextEp) = flatEpisodes[currentFlatIndex + 1]
                                selectedChapterId = nextChId
                                selectedEpisodeId = nextEp.id
                            }
                        },
                        enabled = currentFlatIndex < flatEpisodes.lastIndex,
                        colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon, contentColor = BrightGold),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("తదుపరి కథ")
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}
