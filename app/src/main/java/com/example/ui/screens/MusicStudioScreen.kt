package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.model.DevotionalSong
import com.example.model.SongCategory
import com.example.ui.components.TempleCard
import com.example.ui.theme.BrightGold
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.LocalDevotionalColors
import com.example.ui.theme.SaffronOrange
import com.example.ui.theme.SoftIvory
import com.example.ui.theme.TempleGold
import com.example.ui.theme.TempleMaroonDark
import com.example.viewmodel.DivyaKathaluViewModel

@Composable
fun MusicStudioScreen(
    viewModel: DivyaKathaluViewModel,
    modifier: Modifier = Modifier
) {
    val devotional = LocalDevotionalColors.current
    val ttsState by viewModel.ttsState.collectAsStateWithLifecycle()
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()
    val shuffleEnabled by viewModel.musicShuffleEnabled.collectAsStateWithLifecycle()

    var selectedCategory by remember { mutableStateOf(SongCategory.ALL) }
    var searchQuery by remember { mutableStateOf("") }
    var expandedSongId by remember { mutableStateOf<String?>(null) }
    var showCreatePlaylistDialog by remember { mutableStateOf(false) }
    var newPlaylistName by remember { mutableStateOf("") }
    var songToAddToPlaylist by remember { mutableStateOf<DevotionalSong?>(null) }
    var showOnlyFavorites by remember { mutableStateOf(false) }

    val filteredSongs = remember(selectedCategory, searchQuery, showOnlyFavorites, favorites) {
        viewModel.repository.songs.filter { song ->
            val catOk = selectedCategory == SongCategory.ALL || song.category == selectedCategory
            val favOk = !showOnlyFavorites || favorites.any { it.itemId == song.id }
            val q = searchQuery.trim().lowercase()
            val queryOk = q.isEmpty() ||
                song.titleTelugu.lowercase().contains(q) ||
                song.artistOrComposerTelugu.lowercase().contains(q) ||
                song.searchKeywords.any { it.lowercase().contains(q) }
            catOk && favOk && queryOk
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("music_studio_screen")
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(TempleMaroonDark, DeepMaroon)))
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("భక్తి సంగీత మందిరం", style = MaterialTheme.typography.headlineMedium, color = BrightGold)
                        Text("అన్నమయ్య • త్యాగరాజ • సుప్రభాతం • భజనలు", style = MaterialTheme.typography.labelSmall, color = SoftIvory.copy(alpha = 0.85f))
                    }
                    Row {
                        IconButton(onClick = { viewModel.toggleMusicShuffle() }, modifier = Modifier.size(44.dp)) {
                            Icon(
                                Icons.Default.Shuffle,
                                contentDescription = "షఫుల్",
                                tint = if (shuffleEnabled) BrightGold else SoftIvory.copy(alpha = 0.55f)
                            )
                        }
                        IconButton(onClick = { viewModel.ttsEngine.toggleRepeat() }, modifier = Modifier.size(44.dp)) {
                            Icon(
                                Icons.Default.Repeat,
                                contentDescription = "పునరావృతం",
                                tint = if (ttsState.repeatEnabled) BrightGold else SoftIvory.copy(alpha = 0.55f)
                            )
                        }
                        IconButton(
                            onClick = { showCreatePlaylistDialog = true },
                            modifier = Modifier
                                .size(44.dp)
                                .testTag("create_playlist_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "ప్లేలిస్ట్ సృష్టించు", tint = BrightGold)
                        }
                    }
                }

                // Inline Search
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("కీర్తన లేదా భజన వెతకండి...", color = SoftIvory.copy(alpha = 0.7f)) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = BrightGold) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = SoftIvory,
                        unfocusedTextColor = SoftIvory,
                        focusedBorderColor = BrightGold,
                        unfocusedBorderColor = BrightGold.copy(alpha = 0.55f),
                        cursorColor = BrightGold
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Category Chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = showOnlyFavorites,
                    onClick = { showOnlyFavorites = !showOnlyFavorites },
                    label = { Text("ఇష్టమైనవి") },
                    leadingIcon = { Icon(Icons.Default.Favorite, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = SaffronOrange, selectedLabelColor = SoftIvory)
                )
            }
            items(SongCategory.entries) { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat.titleTelugu) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepMaroon, selectedLabelColor = BrightGold)
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 115.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Public domain & Tanpura info note
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = devotional.cardHighlight,
                    border = BorderStroke(1.dp, devotional.goldBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.GraphicEq, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(
                            text = "పబ్లిక్ డొమైన్ సాంప్రదాయ కీర్తనలు & తంబూర నాదంతో తెలుగు ఆడియో శ్రవణం.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // User Playlists Row
            if (playlists.isNotEmpty()) {
                item {
                    Text("మీ ప్లేలిస్ట్‌లు", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(playlists, key = { it.id }) { pl ->
                            val songIds = pl.songIdsCsv.split(",").filter { it.isNotBlank() }
                            TempleCard(
                                modifier = Modifier.width(190.dp),
                                onClick = {
                                    val firstSong = songIds.firstOrNull()?.let { viewModel.repository.getSongById(it) }
                                    if (firstSong != null) {
                                        viewModel.playDevotionalSong(firstSong)
                                        viewModel.openFullScreenPlayer(true)
                                    }
                                },
                                contentPadding = PaddingValues(12.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.QueueMusic, contentDescription = null, tint = SaffronOrange)
                                    Spacer(Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(pl.nameTelugu, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("${songIds.size} పాటలు", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    IconButton(onClick = { viewModel.deletePlaylist(pl.id) }, modifier = Modifier.size(36.dp)) {
                                        Icon(Icons.Default.Delete, contentDescription = "తొలగించు", modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Songs List
            items(filteredSongs, key = { it.id }) { song ->
                val isCurrent = ttsState.currentTrack?.id == "song_${song.id}"
                val isPlaying = isCurrent && ttsState.isPlaying
                val isFav = favorites.any { it.itemId == song.id }
                val expanded = expandedSongId == song.id

                TempleCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("song_card_${song.id}"),
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(song.imageRes),
                            contentDescription = song.titleTelugu,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(58.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(song.titleTelugu, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(song.artistOrComposerTelugu, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${song.category.titleTelugu} • ${song.durationLabel}", style = MaterialTheme.typography.labelSmall, color = SaffronOrange)
                        }
                        IconButton(
                            onClick = {
                                if (isCurrent) {
                                    viewModel.ttsEngine.togglePlayPause()
                                } else {
                                    viewModel.playDevotionalSong(song)
                                }
                            },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (isPlaying) "నిలిపివేయి" else "ప్లే చేయి",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row {
                            IconButton(
                                onClick = { viewModel.toggleFavorite(song.id, "song", song.titleTelugu, song.artistOrComposerTelugu) },
                                modifier = Modifier.size(44.dp)
                            ) {
                                Icon(
                                    if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "ఇష్టమైనది",
                                    tint = if (isFav) SaffronOrange else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = { songToAddToPlaylist = song },
                                modifier = Modifier.size(44.dp)
                            ) {
                                Icon(Icons.Default.PlaylistAdd, contentDescription = "ప్లేలిస్ట్‌లో చేర్చు")
                            }
                        }
                        TextButton(onClick = { expandedSongId = if (expanded) null else song.id }) {
                            Text(if (expanded) "సాహిత్యం దాచు" else "సాహిత్యం చూడండి")
                            Icon(if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = null)
                        }
                    }

                    AnimatedVisibility(visible = expanded) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            song.lyricsTelugu.forEach { line ->
                                Text(line, style = MaterialTheme.typography.bodyMedium)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "భావం: ${song.meaningTelugu}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = {
                                    viewModel.playDevotionalSong(song)
                                    viewModel.openFullScreenPlayer(true)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon, contentColor = BrightGold)
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("ఫుల్ ప్లేయర్‌లో వినండి")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreatePlaylistDialog) {
        AlertDialog(
            onDismissRequest = { showCreatePlaylistDialog = false },
            title = { Text("కొత్త ప్లేలిస్ట్ సృష్టించండి") },
            text = {
                OutlinedTextField(
                    value = newPlaylistName,
                    onValueChange = { newPlaylistName = it },
                    label = { Text("ప్లేలిస్ట్ పేరు (ఉదా: ఉదయకాల భజనలు)") },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.createPlaylist(newPlaylistName)
                        newPlaylistName = ""
                        showCreatePlaylistDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon, contentColor = BrightGold)
                ) {
                    Text("సృష్టించు")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreatePlaylistDialog = false }) { Text("రద్దు") }
            }
        )
    }

    songToAddToPlaylist?.let { targetSong ->
        AlertDialog(
            onDismissRequest = { songToAddToPlaylist = null },
            title = { Text("ప్లేలిస్ట్ ఎంచుకోండి") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (playlists.isEmpty()) {
                        Text("ఇంకా ప్లేలిస్ట్‌లు లేవు. ఈ పాటతో కొత్త ప్లేలిస్ట్ సృష్టించండి.")
                        Button(
                            onClick = {
                                viewModel.createPlaylist("నా భక్తి ప్లేలిస్ట్", targetSong.id)
                                songToAddToPlaylist = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon, contentColor = BrightGold)
                        ) {
                            Text("'నా భక్తి ప్లేలిస్ట్' సృష్టించి చేర్చు")
                        }
                    } else {
                        playlists.forEach { pl ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth(),
                                onClick = {
                                    viewModel.addSongToPlaylist(pl, targetSong.id)
                                    songToAddToPlaylist = null
                                }
                            ) {
                                Text(pl.nameTelugu, modifier = Modifier.padding(14.dp), style = MaterialTheme.typography.titleSmall)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { songToAddToPlaylist = null }) { Text("మూసివేయి") }
            }
        )
    }
}
