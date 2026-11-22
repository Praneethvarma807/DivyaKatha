package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AppRoute
import com.example.service.LocalAppStrings
import com.example.ui.components.TempleCard
import com.example.ui.theme.BrightGold
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.SaffronOrange
import com.example.ui.theme.SoftIvory
import com.example.ui.theme.TempleMaroonDark
import com.example.viewmodel.DivyaKathaluViewModel

@Composable
fun StoryLibraryScreen(
    viewModel: DivyaKathaluViewModel,
    initialCategoryId: String? = null,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    var selectedCategoryId by remember(initialCategoryId) { mutableStateOf(initialCategoryId ?: "all") }
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val downloads by viewModel.downloadedStories.collectAsStateWithLifecycle()

    val categories = viewModel.repository.categories
    val filteredStories = remember(selectedCategoryId) {
        if (selectedCategoryId == "all") {
            viewModel.repository.stories
        } else {
            viewModel.repository.stories.filter { it.categoryId == selectedCategoryId }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("story_library_screen")
    ) {
        // Header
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
                    Text(strings.storyLibraryTitle, style = MaterialTheme.typography.headlineMedium, color = BrightGold)
                    Text(strings.storyLibrarySubtitle, style = MaterialTheme.typography.labelSmall, color = SoftIvory.copy(alpha = 0.85f))
                }
                IconButton(
                    onClick = { viewModel.navigateTo(AppRoute.Search) },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("library_search_button")
                ) {
                    Icon(Icons.Default.Search, contentDescription = strings.navSearch, tint = BrightGold)
                }
            }
        }

        // Category Filter Row (+ 1-tap Drushya Kathalu & Balala Bhakti access)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = selectedCategoryId == "all",
                    onClick = { selectedCategoryId = "all" },
                    label = { Text("${strings.allCategoriesLabel} (${viewModel.repository.stories.size})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = DeepMaroon,
                        selectedLabelColor = BrightGold
                    )
                )
            }
            items(categories, key = { it.id }) { cat ->
                FilterChip(
                    selected = selectedCategoryId == cat.id,
                    onClick = { selectedCategoryId = cat.id },
                    label = { Text(cat.titleTelugu) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = DeepMaroon,
                        selectedLabelColor = BrightGold
                    )
                )
            }
            item {
                AssistChip(
                    onClick = { viewModel.navigateTo(AppRoute.DrushyaKathaluList) },
                    label = { Text("${strings.animatedStoriesLabel} (${viewModel.repository.animatedStories.size})") },
                    leadingIcon = { Icon(Icons.Default.Movie, contentDescription = null, tint = DeepMaroon, modifier = Modifier.size(18.dp)) },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = BrightGold.copy(alpha = 0.18f),
                        labelColor = DeepMaroon
                    ),
                    border = BorderStroke(1.dp, BrightGold.copy(alpha = 0.6f)),
                    modifier = Modifier.testTag("library_drushya_kathalu_chip")
                )
            }
            item {
                AssistChip(
                    onClick = { viewModel.navigateTo(AppRoute.KidsMode) },
                    label = { Text(strings.kidsModeLabel) },
                    leadingIcon = { Icon(Icons.Default.ChildCare, contentDescription = null, tint = DeepMaroon, modifier = Modifier.size(18.dp)) },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = BrightGold.copy(alpha = 0.18f),
                        labelColor = DeepMaroon
                    ),
                    border = BorderStroke(1.dp, BrightGold.copy(alpha = 0.6f)),
                    modifier = Modifier.testTag("library_kids_mode_chip")
                )
            }
        }

        // Story List
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(filteredStories, key = { it.id }) { story ->
                val totalEps = remember(story) { story.chapters.sumOf { it.episodes.size } }
                val isFav = favorites.any { it.itemId == story.id }
                val isDownloaded = downloads.any { it.storyId == story.id }

                TempleCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("library_story_${story.id}"),
                    onClick = { viewModel.navigateTo(AppRoute.StoryDetail(story.id)) },
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.Top) {
                        Image(
                            painter = painterResource(story.imageRes),
                            contentDescription = story.titleTelugu,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(92.dp)
                                .clip(RoundedCornerShape(16.dp))
                        )
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = story.titleTelugu,
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (isFav) {
                                    Icon(Icons.Default.Favorite, contentDescription = "ఇష్టమైనది", tint = SaffronOrange, modifier = Modifier.size(18.dp))
                                }
                                if (isDownloaded) {
                                    Spacer(Modifier.width(4.dp))
                                    Icon(Icons.Default.DownloadDone, contentDescription = "ఆఫ్‌లైన్ సిద్ధం", tint = DeepMaroon, modifier = Modifier.size(18.dp))
                                }
                            }
                            Text(
                                text = story.subtitleTelugu,
                                style = MaterialTheme.typography.labelMedium,
                                color = SaffronOrange
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = story.introTelugu,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        text = "${story.chapters.size} భాగాలు • $totalEps అధ్యాయాలు",
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.PlayCircle, contentDescription = null, tint = SaffronOrange, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(3.dp))
                                    Text("తెలుగు ఆడియో", style = MaterialTheme.typography.labelSmall, color = SaffronOrange)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
