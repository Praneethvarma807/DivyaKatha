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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AnimatedStory
import com.example.model.AppRoute
import com.example.ui.components.DevotionalTopBar
import com.example.ui.components.SectionHeader
import com.example.ui.components.TempleCard
import com.example.ui.theme.BrightGold
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.SaffronGlow
import com.example.ui.theme.SaffronOrange
import com.example.ui.theme.SoftIvory
import com.example.ui.theme.TempleGold
import com.example.ui.theme.TempleMaroonDark
import com.example.viewmodel.DivyaKathaluViewModel

@Composable
fun DrushyaKathaluListScreen(
    viewModel: DivyaKathaluViewModel,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val recentlyPlayed by viewModel.recentlyPlayed.collectAsStateWithLifecycle()
    val globalAudio by viewModel.globalAudioState.collectAsStateWithLifecycle()

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf("అన్నీ") }

    val allStories = viewModel.repository.animatedStories
    val favoriteIds = remember(favorites) { favorites.map { it.itemId }.toSet() }
    val recentDrushya = remember(recentlyPlayed, allStories) {
        recentlyPlayed
            .filter { it.contentType == "drushya_katha" }
            .mapNotNull { entry -> allStories.find { it.id == entry.contentId } }
            .distinctBy { it.id }
            .take(6)
    }

    val filterCategories = remember(allStories) {
        listOf("అన్నీ", "ఇష్టమైనవి") + allStories.map { it.categoryTelugu }.distinct()
    }

    val filteredStories = remember(allStories, searchQuery, selectedCategory, favoriteIds) {
        val q = searchQuery.trim().lowercase()
        allStories.filter { story ->
            val matchesCategory = when (selectedCategory) {
                "అన్నీ" -> true
                "ఇష్టమైనవి" -> "drushya_${story.id}" in favoriteIds
                else -> story.categoryTelugu == selectedCategory
            }
            val matchesQuery = q.isEmpty() ||
                story.titleTelugu.lowercase().contains(q) ||
                story.categoryTelugu.lowercase().contains(q) ||
                story.deityDisplayTelugu.lowercase().contains(q) ||
                story.descriptionTelugu.lowercase().contains(q) ||
                story.searchKeywords.any { it.lowercase().contains(q) }
            matchesCategory && matchesQuery
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("drushya_kathalu_list_screen")
    ) {
        DevotionalTopBar(
            titleTelugu = "దృశ్య కథలు",
            subtitleTelugu = "${allStories.size} సచిత్ర & ఆడియో భక్తి కథలు",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 124.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                // Hero summary banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(TempleMaroonDark, DeepMaroon, Color(0xFF8B2E0D))
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = BrightGold,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "సచిత్ర దృశ్య కథల భాండాగారం",
                                style = MaterialTheme.typography.titleMedium,
                                color = BrightGold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "రామాయణం, కృష్ణ లీలలు, హనుమాన్ చరిత్ర, శివ పురాణం మరియు దేవీ గాథలను ప్రతి దృశ్యాన్ని తెలుగు కథనంతో ఆస్వాదించండి.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SoftIvory.copy(alpha = 0.92f)
                        )
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("దృశ్య కథ లేదా దేవత పేరు వెతకండి...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "వెతకండి") },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "తొలగించు")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("drushya_search_input")
                )
            }

            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filterCategories) { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = { selectedCategory = category },
                            label = { Text(category) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DeepMaroon,
                                selectedLabelColor = BrightGold
                            ),
                            modifier = Modifier.testTag("drushya_filter_$category")
                        )
                    }
                }
            }

            if (recentDrushya.isNotEmpty() && searchQuery.isBlank() && selectedCategory == "అన్నీ") {
                item {
                    SectionHeader(titleTelugu = "ఇటీవల చూసిన దృశ్య కథలు")
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(recentDrushya, key = { "recent_${it.id}" }) { story ->
                            TempleCard(
                                onClick = { viewModel.navigateTo(AppRoute.AnimatedStories(story.id)) },
                                contentPadding = PaddingValues(0.dp),
                                modifier = Modifier.width(208.dp)
                            ) {
                                Image(
                                    painter = painterResource(story.imageRes),
                                    contentDescription = story.titleTelugu,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(104.dp)
                                )
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.History,
                                            contentDescription = null,
                                            tint = SaffronOrange,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = story.categoryTelugu,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SaffronOrange,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        text = story.titleTelugu,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (filteredStories.isEmpty()) {
                item {
                    TempleCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "ఈ విభాగంలో దృశ్య కథలు కనిపించలేదు",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            OutlinedButton(
                                onClick = {
                                    searchQuery = ""
                                    selectedCategory = "అన్నీ"
                                }
                            ) {
                                Text("అన్ని దృశ్య కథలు చూపించు")
                            }
                        }
                    }
                }
            } else {
                items(filteredStories, key = { it.id }) { story ->
                    val favKey = "drushya_${story.id}"
                    val isFav = favKey in favoriteIds
                    val isCurrentlyPlaying = globalAudio.activeAudioId == "drushya_${story.id}" && globalAudio.isPlaying
                    DrushyaStoryListCard(
                        story = story,
                        isFavorite = isFav,
                        isCurrentlyPlaying = isCurrentlyPlaying,
                        onOpenViewer = {
                            viewModel.navigateTo(AppRoute.AnimatedStories(story.id))
                        },
                        onPlayAudio = {
                            viewModel.playDrushyaKatha(story, 0)
                            viewModel.openFullScreenStoryPlayer(true)
                        },
                        onToggleFavorite = {
                            viewModel.toggleFavorite(
                                itemId = favKey,
                                itemType = "drushya_katha",
                                titleTelugu = story.titleTelugu,
                                subtitleTelugu = "${story.categoryTelugu} • ${story.scenes.size} దృశ్యాలు"
                            )
                        },
                        onShare = {
                            val shareText = buildString {
                                append("దృశ్య కథ: ${story.titleTelugu}\n")
                                append("${story.descriptionTelugu}\n")
                                if (story.moralTelugu.isNotBlank()) {
                                    append("నీతి: ${story.moralTelugu}\n")
                                }
                                append("— దివ్య కథలు యాప్")
                            }
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(Intent.createChooser(intent, "దృశ్య కథ షేర్ చేయండి"))
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun DrushyaStoryListCard(
    story: AnimatedStory,
    isFavorite: Boolean,
    isCurrentlyPlaying: Boolean,
    onOpenViewer: () -> Unit,
    onPlayAudio: () -> Unit,
    onToggleFavorite: () -> Unit,
    onShare: () -> Unit
) {
    TempleCard(
        onClick = onOpenViewer,
        contentPadding = PaddingValues(0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .testTag("drushya_card_${story.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(176.dp)
        ) {
            Image(
                painter = painterResource(story.imageRes),
                contentDescription = story.titleTelugu,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Black.copy(alpha = 0.15f),
                                Color.Black.copy(alpha = 0.72f)
                            )
                        )
                    )
            )
            // Top badges + favorite button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = TempleMaroonDark.copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, BrightGold.copy(alpha = 0.7f))
                ) {
                    Text(
                        text = "${story.scenes.size} దృశ్యాలు • ${story.categoryTelugu}",
                        style = MaterialTheme.typography.labelSmall,
                        color = BrightGold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("drushya_fav_${story.id}")
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = if (isFavorite) "ఇష్టమైన వాటి నుండి తొలగించు" else "ఇష్టమైన వాటిలో చేర్చు",
                        tint = if (isFavorite) SaffronGlow else SoftIvory
                    )
                }
            }
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(14.dp)
            ) {
                if (story.deityDisplayTelugu.isNotBlank()) {
                    Text(
                        text = story.deityDisplayTelugu,
                        style = MaterialTheme.typography.labelMedium,
                        color = BrightGold,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Text(
                    text = story.titleTelugu,
                    style = MaterialTheme.typography.titleLarge,
                    color = SoftIvory,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = story.descriptionTelugu.ifBlank {
                    story.scenes.firstOrNull()?.narrationTelugu.orEmpty()
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onOpenViewer,
                    colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon, contentColor = BrightGold),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("drushya_open_${story.id}")
                ) {
                    Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("దృశ్యాలు చూడండి", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }

                OutlinedButton(
                    onClick = onPlayAudio,
                    border = BorderStroke(1.dp, SaffronOrange),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("drushya_play_${story.id}")
                ) {
                    Icon(
                        Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = SaffronOrange,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (isCurrentlyPlaying) "ప్లే అవుతోంది" else "ఆడియో వినండి",
                        color = SaffronOrange,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = onShare,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Default.Share, contentDescription = "షేర్ చేయండి", tint = DeepMaroon)
                }
            }
        }
    }
}
