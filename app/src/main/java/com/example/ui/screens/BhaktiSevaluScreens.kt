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
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AppRoute
import com.example.model.BhaktiSevaItem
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
fun BhaktiSevaluListScreen(
    viewModel: DivyaKathaluViewModel,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val globalAudio by viewModel.globalAudioState.collectAsStateWithLifecycle()

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf("అన్నీ") }

    val allSevalu = viewModel.repository.bhaktiSevalu
    val favoriteIds = remember(favorites) { favorites.map { it.itemId }.toSet() }
    val categories = remember(allSevalu) {
        listOf("అన్నీ", "ఇష్టమైనవి") + allSevalu.map { it.categoryTelugu }.distinct()
    }

    val filteredSevalu = remember(allSevalu, searchQuery, selectedCategory, favoriteIds) {
        val q = searchQuery.trim().lowercase()
        allSevalu.filter { seva ->
            val matchesCat = when (selectedCategory) {
                "అన్నీ" -> true
                "ఇష్టమైనవి" -> "seva_${seva.id}" in favoriteIds
                else -> seva.categoryTelugu == selectedCategory
            }
            val matchesQuery = q.isEmpty() ||
                seva.titleTelugu.lowercase().contains(q) ||
                seva.titleEnglish.lowercase().contains(q) ||
                seva.deityDisplayTelugu.lowercase().contains(q) ||
                seva.shortDescriptionTelugu.lowercase().contains(q) ||
                seva.searchKeywords.any { it.lowercase().contains(q) }
            matchesCat && matchesQuery
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("bhakti_sevalu_list_screen")
    ) {
        DevotionalTopBar(
            titleTelugu = "భక్తి సేవలు",
            subtitleTelugu = "${allSevalu.size} సంప్రదాయ పూజా & సేవా విధానాలు",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 124.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                // Interactive Daily Pooja Shortcut Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(TempleMaroonDark, DeepMaroon, Color(0xFF9A3412))
                            )
                        )
                        .clickable { viewModel.navigateTo(AppRoute.DailyPooja) }
                        .padding(16.dp)
                        .testTag("open_interactive_daily_pooja")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = BrightGold.copy(alpha = 0.2f),
                            modifier = Modifier.size(52.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.LocalFireDepartment,
                                    contentDescription = "నిత్య పూజ",
                                    tint = BrightGold,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "నిత్య పూజా విధానం (Interactive Pooja)",
                                style = MaterialTheme.typography.titleMedium,
                                color = BrightGold,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "దీపారాధన, హారతి, ఉదయం & సాయంత్రం శ్లోకాలతో మీ ఇష్టదైవానికి నిత్య పూజ చేయండి.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SoftIvory.copy(alpha = 0.9f)
                            )
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("భక్తి సేవ, పూజ, వ్రతం లేదా మంత్రం వెతకండి...") },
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
                        .testTag("bhakti_sevalu_search_input")
                )
            }

            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DeepMaroon,
                                selectedLabelColor = BrightGold
                            ),
                            modifier = Modifier.testTag("seva_filter_$cat")
                        )
                    }
                }
            }

            if (filteredSevalu.isEmpty()) {
                item {
                    TempleCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("ఈ విభాగంలో భక్తి సేవలు కనిపించలేదు", style = MaterialTheme.typography.titleMedium)
                            OutlinedButton(
                                onClick = {
                                    searchQuery = ""
                                    selectedCategory = "అన్నీ"
                                }
                            ) {
                                Text("అన్ని భక్తి సేవలు చూపించు")
                            }
                        }
                    }
                }
            } else {
                items(filteredSevalu, key = { it.id }) { seva ->
                    val favKey = "seva_${seva.id}"
                    val isFav = favKey in favoriteIds
                    val isPlaying = globalAudio.activeAudioId == "seva_${seva.id}" && globalAudio.isPlaying
                    BhaktiSevaCard(
                        seva = seva,
                        isFavorite = isFav,
                        isCurrentlyPlaying = isPlaying,
                        onOpenDetail = { viewModel.navigateTo(AppRoute.BhaktiSevaDetail(seva.id)) },
                        onPlayAudio = {
                            viewModel.playBhaktiSevaAudio(seva)
                            viewModel.openFullScreenStoryPlayer(true)
                        },
                        onToggleFavorite = {
                            viewModel.toggleFavorite(
                                itemId = favKey,
                                itemType = "bhakti_seva",
                                titleTelugu = seva.titleTelugu,
                                subtitleTelugu = "${seva.categoryTelugu} • ${seva.deityDisplayTelugu}"
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun BhaktiSevaCard(
    seva: BhaktiSevaItem,
    isFavorite: Boolean,
    isCurrentlyPlaying: Boolean,
    onOpenDetail: () -> Unit,
    onPlayAudio: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    TempleCard(
        onClick = onOpenDetail,
        contentPadding = PaddingValues(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .testTag("bhakti_seva_card_${seva.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Image(
                painter = painterResource(seva.imageRes),
                contentDescription = seva.titleTelugu,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(84.dp)
                    .clip(RoundedCornerShape(16.dp))
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = SaffronOrange.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = seva.categoryTelugu,
                            style = MaterialTheme.typography.labelSmall,
                            color = SaffronOrange,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("seva_fav_${seva.id}")
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = if (isFavorite) "ఇష్టమైన వాటి నుండి తొలగించు" else "ఇష్టమైన వాటిలో చేర్చు",
                            tint = if (isFavorite) SaffronOrange else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Text(
                    text = seva.titleTelugu,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = seva.shortDescriptionTelugu,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        Icons.Default.AccessTime,
                        contentDescription = null,
                        tint = DeepMaroon,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = seva.bestTimeTelugu,
                        style = MaterialTheme.typography.labelSmall,
                        color = DeepMaroon,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onOpenDetail,
                colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon, contentColor = BrightGold),
                modifier = Modifier
                    .weight(1f)
                    .testTag("seva_detail_btn_${seva.id}")
            ) {
                Text("పూర్తి విధానం", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            OutlinedButton(
                onClick = onPlayAudio,
                border = BorderStroke(1.dp, SaffronOrange),
                modifier = Modifier
                    .weight(1f)
                    .testTag("seva_audio_btn_${seva.id}")
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = null,
                    tint = SaffronOrange,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = if (isCurrentlyPlaying) "వినబడుతోంది" else "ఆడియో వినండి",
                    color = SaffronOrange,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun BhaktiSevaDetailScreen(
    viewModel: DivyaKathaluViewModel,
    sevaId: String,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val seva = remember(sevaId) { viewModel.repository.getBhaktiSevaById(sevaId) }
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()

    if (seva == null) {
        Column(modifier = Modifier.fillMaxSize()) {
            DevotionalTopBar(titleTelugu = "భక్తి సేవ", onBack = onBack)
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("ఈ భక్తి సేవ వివరాలు అందుబాటులో లేవు", style = MaterialTheme.typography.titleMedium)
                    Button(onClick = onBack) { Text("వెనుకకు వెళ్ళండి") }
                }
            }
        }
        return
    }

    val favKey = "seva_${seva.id}"
    val isFavorite = favorites.any { it.itemId == favKey }
    val checkedMaterials = remember(seva.id) { mutableStateListOf<Int>() }
    val completedSteps = remember(seva.id) { mutableStateListOf<Int>() }

    val relatedStories = remember(seva.relatedStoryIds) {
        seva.relatedStoryIds.mapNotNull { viewModel.repository.getStoryById(it) }
    }
    val relatedSongs = remember(seva.relatedSongIds) {
        seva.relatedSongIds.mapNotNull { viewModel.repository.getSongById(it) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("bhakti_seva_detail_screen")
    ) {
        DevotionalTopBar(
            titleTelugu = seva.titleTelugu,
            subtitleTelugu = "${seva.categoryTelugu} • ${seva.deityDisplayTelugu}",
            onBack = onBack,
            actions = {
                IconButton(
                    onClick = {
                        viewModel.toggleFavorite(
                            itemId = favKey,
                            itemType = "bhakti_seva",
                            titleTelugu = seva.titleTelugu,
                            subtitleTelugu = "${seva.categoryTelugu} • ${seva.deityDisplayTelugu}"
                        )
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "ఇష్టమైనది",
                        tint = if (isFavorite) SaffronGlow else BrightGold
                    )
                }
                IconButton(
                    onClick = {
                        val shareBody = buildString {
                            append("${seva.titleTelugu} (${seva.titleEnglish})\n\n")
                            append("${seva.completeExplanationTelugu}\n\n")
                            append("శుభ సమయం: ${seva.bestTimeTelugu}\n\n")
                            append("మంత్రాలు:\n${seva.mantrasTelugu.joinToString("\n")}\n\n")
                            append("— దివ్య కథలు భక్తి యాప్")
                        }
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareBody)
                        }
                        context.startActivity(Intent.createChooser(intent, "భక్తి సేవ షేర్ చేయండి"))
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Default.Share, contentDescription = "షేర్ చేయండి", tint = BrightGold)
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 124.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                ) {
                    Image(
                        painter = painterResource(seva.imageRes),
                        contentDescription = seva.titleTelugu,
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
                        Text(
                            text = seva.deityDisplayTelugu,
                            style = MaterialTheme.typography.labelLarge,
                            color = BrightGold
                        )
                        Text(
                            text = seva.titleTelugu,
                            style = MaterialTheme.typography.headlineSmall,
                            color = SoftIvory,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = seva.titleEnglish,
                            style = MaterialTheme.typography.bodySmall,
                            color = SoftIvory.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            item {
                // Audio CTA + Best Time
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            viewModel.playBhaktiSevaAudio(seva)
                            viewModel.openFullScreenStoryPlayer(true)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon, contentColor = BrightGold),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("seva_detail_play_audio")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("పూర్తి సేవా విధానం వినండి")
                    }
                }
            }

            item {
                TempleCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.AccessTime, contentDescription = null, tint = SaffronOrange)
                        Text(
                            text = "శుభ సమయం (Best Time)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = DeepMaroon
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = seva.bestTimeTelugu,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            item {
                TempleCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text(
                        text = "సంపూర్ణ వివరణ & ఆధ్యాత్మిక ప్రాముఖ్యత",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = DeepMaroon
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = seva.completeExplanationTelugu,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            item {
                TempleCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text(
                        text = "కావలసిన పూజా సామగ్రి (${checkedMaterials.size}/${seva.requiredMaterialsTelugu.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = DeepMaroon
                    )
                    Spacer(Modifier.height(8.dp))
                    seva.requiredMaterialsTelugu.forEachIndexed { idx, itemText ->
                        val isChecked = idx in checkedMaterials
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (isChecked) checkedMaterials.remove(idx) else checkedMaterials.add(idx)
                                }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = isChecked,
                                onCheckedChange = { checked ->
                                    if (checked) {
                                        if (idx !in checkedMaterials) checkedMaterials.add(idx)
                                    } else {
                                        checkedMaterials.remove(idx)
                                    }
                                },
                                colors = CheckboxDefaults.colors(checkedColor = DeepMaroon, checkmarkColor = BrightGold)
                            )
                            Text(
                                text = itemText,
                                style = MaterialTheme.typography.bodyMedium,
                                textDecoration = if (isChecked) TextDecoration.LineThrough else TextDecoration.None
                            )
                        }
                    }
                }
            }

            item {
                TempleCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text(
                        text = "దశలవారీ సేవా విధానం (${completedSteps.size}/${seva.stepsTelugu.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = DeepMaroon
                    )
                    Spacer(Modifier.height(10.dp))
                    seva.stepsTelugu.forEachIndexed { idx, stepText ->
                        val done = idx in completedSteps
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    if (done) completedSteps.remove(idx) else completedSteps.add(idx)
                                }
                                .padding(vertical = 6.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = if (done) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (done) SaffronOrange else DeepMaroon,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(22.dp)
                            )
                            Text(
                                text = "${idx + 1}. $stepText",
                                style = MaterialTheme.typography.bodyMedium,
                                textDecoration = if (done) TextDecoration.LineThrough else TextDecoration.None
                            )
                        }
                    }
                }
            }

            item {
                TempleCard(
                    containerColor = TempleMaroonDark,
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.SelfImprovement, contentDescription = null, tint = BrightGold)
                        Text(
                            text = "పవిత్ర మంత్రాలు & శ్లోకాలు",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = BrightGold
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    seva.mantrasTelugu.forEach { mantra ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White.copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, TempleGold.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Text(
                                text = mantra,
                                style = MaterialTheme.typography.bodyLarge,
                                color = SoftIvory,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }

            if (relatedStories.isNotEmpty()) {
                item {
                    SectionHeader(titleTelugu = "సంబంధిత భక్తి కథలు")
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(relatedStories, key = { it.id }) { story ->
                            TempleCard(
                                onClick = { viewModel.navigateTo(AppRoute.StoryDetail(story.id)) },
                                contentPadding = PaddingValues(12.dp),
                                modifier = Modifier.width(210.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Image(
                                        painter = painterResource(story.imageRes),
                                        contentDescription = story.titleTelugu,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Icon(Icons.Default.AutoStories, contentDescription = null, tint = SaffronOrange, modifier = Modifier.size(16.dp))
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
            }

            if (relatedSongs.isNotEmpty()) {
                item {
                    SectionHeader(titleTelugu = "సంబంధిత భక్తి గీతాలు")
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(relatedSongs, key = { it.id }) { song ->
                            TempleCard(
                                onClick = {
                                    viewModel.playDevotionalSong(song)
                                    viewModel.openFullScreenMusicPlayer(true)
                                },
                                contentPadding = PaddingValues(12.dp),
                                modifier = Modifier.width(210.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Image(
                                        painter = painterResource(song.imageRes),
                                        contentDescription = song.titleTelugu,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Icon(Icons.Default.MusicNote, contentDescription = null, tint = DeepMaroon, modifier = Modifier.size(16.dp))
                                        Text(
                                            text = song.titleTelugu,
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
            }
        }
    }
}
