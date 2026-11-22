package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.BhakthiCategory
import com.example.data.BhakthiHubItem
import com.example.data.BhakthiSadhanaiCatalog
import com.example.model.AppLanguage
import com.example.model.AppRoute
import com.example.ui.components.DevotionalTopBar
import com.example.ui.components.TempleCard
import com.example.ui.theme.BrightGold
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.SaffronOrange
import com.example.ui.theme.SoftIvory
import com.example.ui.theme.TempleMaroonDark
import com.example.viewmodel.DivyaKathaluViewModel

/**
 * Dedicated Bhakthi — See All screen displaying 100% of real Bhakthi items across
 * Stories, Balala Bhakti, Drushya Kathalu, Bhakti Sevalu, Songs, Temples, Festivals,
 * Deity Gallery, and HD Wallpapers with search and category filters.
 */
@Composable
fun BhakthiAllScreen(
    viewModel: DivyaKathaluViewModel,
    showBackButton: Boolean = true,
    onBack: () -> Unit
) {
    if (showBackButton) {
        BackHandler(onBack = onBack)
    }

    val selectedLanguage by viewModel.selectedLanguage.collectAsStateWithLifecycle()
    val isTelugu = selectedLanguage == AppLanguage.TELUGU
    val allItems = remember(viewModel) { viewModel.allBhakthiItems }

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(BhakthiCategory.ALL) }

    val filteredItems = remember(allItems, selectedCategory, searchQuery) {
        BhakthiSadhanaiCatalog.filterBhakthiItems(allItems, selectedCategory, searchQuery)
    }

    val quickActions = remember(isTelugu) {
        listOf(
            Triple(if (isTelugu) "భక్తి సేవలు (12)" else "Bhakti Sevalu", Icons.Default.VolunteerActivism, AppRoute.BhaktiSevaluList),
            Triple(if (isTelugu) "సాధన — అన్నీ" else "Sadhanai All", Icons.Default.SelfImprovement, AppRoute.SadhanaiAll),
            Triple(if (isTelugu) "నిత్య పూజ" else "Nitya Pooja", Icons.Default.LocalFireDepartment, AppRoute.DailyPooja),
            Triple(if (isTelugu) "మంత్ర జపమాల" else "Mantras & Japa", Icons.Default.SelfImprovement, AppRoute.Japamala),
            Triple(if (isTelugu) "ప్రార్థన డైరీ" else "Daily Prayers", Icons.Default.EditNote, AppRoute.PrayerJournal),
            Triple(if (isTelugu) "భక్తి AI గైడ్" else "Spiritual AI Guide", Icons.Default.AutoAwesome, AppRoute.AiAssistant),
            Triple(if (isTelugu) "పంచాంగం" else "Panchangam", Icons.Default.CalendarMonth, AppRoute.Panchangam),
            Triple(if (isTelugu) "వ్రతాలు" else "Vrathams", Icons.Default.EventAvailable, AppRoute.VrathamTracker),
            Triple(if (isTelugu) "ఇష్టమైనవి" else "Favorites", Icons.Default.Favorite, AppRoute.Favorites)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("bhakthi_all_screen")
    ) {
        if (showBackButton) {
            DevotionalTopBar(
                titleTelugu = if (isTelugu) "భక్తి లోకం — అన్నీ" else "Bhakti & Sadhana",
                subtitleTelugu = if (isTelugu) "${filteredItems.size} / ${allItems.size} ఆధ్యాత్మిక అంశాలు"
                else "${filteredItems.size} of ${allItems.size} devotional items",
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
                        Text(
                            text = if (isTelugu) "భక్తి & సాధన" else "Bhakti & Sadhana",
                            style = MaterialTheme.typography.headlineMedium,
                            color = BrightGold,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isTelugu) "భక్తి సేవలు • పూజా విధానం • మంత్రాలు • సాధన (${allItems.size})"
                            else "Bhakti Sevalu • Pooja Vidhanam • Mantras • Guides",
                            style = MaterialTheme.typography.labelSmall,
                            color = SoftIvory.copy(alpha = 0.88f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { viewModel.navigateTo(AppRoute.Favorites) },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("bhakti_favorites_button")
                        ) {
                            Icon(Icons.Default.Favorite, contentDescription = "Favorites", tint = BrightGold)
                        }
                        IconButton(
                            onClick = { viewModel.navigateTo(AppRoute.Search) },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("bhakti_search_button")
                        ) {
                            Icon(Icons.Default.Search, contentDescription = "Search", tint = SoftIvory)
                        }
                    }
                }
            }
        }

        // Integrated Bhakti Sevalu, Sadhana, Pooja, Mantras & Spiritual Guides quick bar
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(quickActions, key = { it.third.routeId }) { (label, icon, route) ->
                AssistChip(
                    onClick = { viewModel.navigateTo(route) },
                    label = { Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold) },
                    leadingIcon = {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = DeepMaroon,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = BrightGold.copy(alpha = 0.16f),
                        labelColor = DeepMaroon
                    ),
                    border = BorderStroke(1.dp, BrightGold.copy(alpha = 0.55f)),
                    modifier = Modifier.testTag("bhakti_quick_${route.routeId}")
                )
            }
        }

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = {
                Text(if (isTelugu) "భక్తి సేవలు, మంత్రాలు, పూజ, కథలు, పుణ్యక్షేత్రాలు వెతకండి..." else "Search sevalu, mantras, pooja, temples, stories...")
            },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = DeepMaroon) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear search")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .testTag("bhakthi_all_search")
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(bottom = 10.dp)
        ) {
            items(BhakthiCategory.entries) { cat ->
                val count = if (cat == BhakthiCategory.ALL) allItems.size else allItems.count { it.category == cat }
                val label = if (isTelugu) cat.labelTelugu else cat.labelEnglish
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text("$label ($count)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = DeepMaroon,
                        selectedLabelColor = BrightGold
                    ),
                    modifier = Modifier.testTag("bhakthi_cat_${cat.key}")
                )
            }
        }

        if (filteredItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                TempleCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.SearchOff, contentDescription = null, tint = SaffronOrange, modifier = Modifier.size(44.dp))
                        Text(
                            text = if (isTelugu) "ఫలితాలు కనుగొనబడలేదు" else "No matching Bhakthi items found",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        OutlinedButton(onClick = { searchQuery = ""; selectedCategory = BhakthiCategory.ALL }) {
                            Text(if (isTelugu) "అన్నీ చూపించు" else "Reset Filters")
                        }
                    }
                }
            }
        } else {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val columns = when {
                    maxWidth >= 840.dp -> GridCells.Fixed(4)
                    maxWidth >= 600.dp -> GridCells.Fixed(3)
                    else -> GridCells.Fixed(2)
                }
                LazyVerticalGrid(
                    columns = columns,
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 120.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredItems, key = { it.id }) { item ->
                        BhakthiGridCard(
                            item = item,
                            isTelugu = isTelugu,
                            onClick = { viewModel.navigateTo(AppRoute.BhakthiDetail(item.id)) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BhakthiGridCard(
    item: BhakthiHubItem,
    isTelugu: Boolean,
    onClick: () -> Unit
) {
    TempleCard(
        onClick = onClick,
        contentPadding = PaddingValues(0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("bhakthi_item_${item.id}")
    ) {
        Box {
            Image(
                painter = painterResource(item.imageRes),
                contentDescription = item.titleTelugu,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(118.dp)
            )
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = TempleMaroonDark.copy(alpha = 0.85f),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(6.dp)
            ) {
                Text(
                    text = if (isTelugu) item.category.labelTelugu else item.category.labelEnglish,
                    style = MaterialTheme.typography.labelSmall,
                    color = BrightGold,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                )
            }
        }
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = item.titleTelugu,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = item.subtitleTelugu,
                style = MaterialTheme.typography.labelSmall,
                color = SaffronOrange,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = item.descriptionTelugu,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun BhakthiDetailScreen(
    viewModel: DivyaKathaluViewModel,
    itemId: String,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val selectedLanguage by viewModel.selectedLanguage.collectAsStateWithLifecycle()
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val isTelugu = selectedLanguage == AppLanguage.TELUGU
    val item = remember(itemId) { viewModel.getBhakthiItemById(itemId) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("bhakthi_detail_screen")
    ) {
        DevotionalTopBar(
            titleTelugu = item?.titleTelugu ?: if (isTelugu) "భక్తి వివరాలు" else "Bhakthi Detail",
            subtitleTelugu = item?.let { if (isTelugu) it.category.labelTelugu else it.category.labelEnglish },
            onBack = onBack
        )

        if (item == null) {
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                TempleCard {
                    Text(if (isTelugu) "ఈ భక్తి అంశం కనుగొనబడలేదు." else "Bhakthi item not found.")
                }
            }
            return
        }

        val isFav = favorites.any { it.itemId == item.sourceId }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Hero Image Banner
            Surface(
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.5.dp, BrightGold.copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.height(220.dp)) {
                    Image(
                        painter = painterResource(item.imageRes),
                        contentDescription = item.titleTelugu,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, TempleMaroonDark.copy(alpha = 0.88f))
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = BrightGold.copy(alpha = 0.25f)
                        ) {
                            Text(
                                text = "${if (isTelugu) item.category.labelTelugu else item.category.labelEnglish} • ${item.badgeTelugu}",
                                style = MaterialTheme.typography.labelSmall,
                                color = BrightGold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = item.titleTelugu,
                            style = MaterialTheme.typography.headlineSmall,
                            color = SoftIvory,
                            fontWeight = FontWeight.Bold
                        )
                        if (item.titleEnglish.isNotBlank() && item.titleEnglish != item.titleTelugu) {
                            Text(
                                text = item.titleEnglish,
                                style = MaterialTheme.typography.bodySmall,
                                color = BrightGold.copy(alpha = 0.9f)
                            )
                        }
                    }
                }
            }

            TempleCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = item.subtitleTelugu,
                    style = MaterialTheme.typography.titleSmall,
                    color = SaffronOrange,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = item.descriptionTelugu,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            // Primary Launch Action (opens exact full experience or plays song!)
            Button(
                onClick = {
                    if (item.category == BhakthiCategory.SONGS) {
                        viewModel.repository.getSongById(item.sourceId)?.let { song ->
                            viewModel.playDevotionalSong(song)
                            viewModel.openFullScreenMusicPlayer(true)
                        } ?: viewModel.navigateTo(item.targetRoute)
                    } else {
                        viewModel.navigateTo(item.targetRoute)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon, contentColor = BrightGold),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("bhakthi_detail_open_full_button")
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isTelugu) "పూర్తి విభాగం తెరవండి" else "Open Full Experience",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            OutlinedButton(
                onClick = {
                    val favType = when (item.category) {
                        BhakthiCategory.SONGS -> "song"
                        BhakthiCategory.TEMPLES -> "temple"
                        BhakthiCategory.WALLPAPERS -> "wallpaper"
                        else -> "story"
                    }
                    viewModel.toggleFavorite(
                        itemId = item.sourceId,
                        itemType = favType,
                        titleTelugu = item.titleTelugu,
                        subtitleTelugu = item.subtitleTelugu
                    )
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = null,
                    tint = SaffronOrange
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isFav) {
                        if (isTelugu) "ఇష్టమైన వాటిలో ఉంది" else "Saved in Favorites"
                    } else {
                        if (isTelugu) "ఇష్టమైన వాటిలో చేర్చండి" else "Add to Favorites"
                    }
                )
            }
        }
    }
}
