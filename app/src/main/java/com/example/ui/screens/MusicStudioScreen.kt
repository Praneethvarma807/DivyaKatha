package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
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
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.PlaylistEntity
import com.example.model.DevotionalSong
import com.example.model.SongCategory
import com.example.service.LocalAppStrings
import com.example.service.MultilingualSearchService
import com.example.service.MusicRepeatMode
import com.example.ui.components.TempleCard
import com.example.ui.theme.BrightGold
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.LocalDevotionalColors
import com.example.ui.theme.SaffronOrange
import com.example.ui.theme.SoftIvory
import com.example.ui.theme.TempleMaroonDark
import com.example.viewmodel.DivyaKathaluViewModel

/**
 * Dedicated Devotional Music Player & Playlists Screen.
 * Uses strictly MusicPlaybackService (Android MediaPlayer for real MP3/AAC/OGG audio).
 * NEVER invokes TextToSpeech or reads song lyrics aloud automatically.
 */
@Composable
fun MusicStudioScreen(
    viewModel: DivyaKathaluViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val devotional = LocalDevotionalColors.current
    val strings = LocalAppStrings.current
    val musicState by viewModel.musicState.collectAsStateWithLifecycle()
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()
    val recentlyPlayed by viewModel.recentlyPlayed.collectAsStateWithLifecycle()
    val downloadedAudio by viewModel.downloadedAudio.collectAsStateWithLifecycle()

    val recentSongs = remember(recentlyPlayed) {
        recentlyPlayed
            .filter { it.contentType == "song" }
            .mapNotNull { viewModel.repository.getSongById(it.contentId) }
            .distinctBy { it.id }
            .take(6)
    }

    var selectedCategory by remember { mutableStateOf(SongCategory.ALL) }
    var searchQuery by remember { mutableStateOf("") }
    var expandedSongId by remember { mutableStateOf<String?>(null) }
    var showCreatePlaylistDialog by remember { mutableStateOf(false) }
    var newPlaylistName by remember { mutableStateOf("") }
    var playlistToRename by remember { mutableStateOf<PlaylistEntity?>(null) }
    var renameInput by remember { mutableStateOf("") }
    var playlistToManageId by remember { mutableStateOf<Long?>(null) }
    var songToAddToPlaylist by remember { mutableStateOf<DevotionalSong?>(null) }
    var showOnlyFavorites by remember { mutableStateOf(false) }
    var songAwaitingLocalAudio by remember { mutableStateOf<DevotionalSong?>(null) }

    val localAudioPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val targetSong = songAwaitingLocalAudio
        if (uri != null && targetSong != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
                // Non-persistable URI can still be played for the active session
            }
            viewModel.attachLocalAudioToSong(targetSong, uri.toString())
            viewModel.openFullScreenMusicPlayer(true)
        }
        songAwaitingLocalAudio = null
    }

    val filteredSongs = remember(selectedCategory, searchQuery, showOnlyFavorites, favorites) {
        val baseSongs = if (searchQuery.isBlank()) {
            viewModel.repository.songs
        } else {
            MultilingualSearchService.search(
                rawQuery = searchQuery,
                stories = emptyList(),
                songs = viewModel.repository.songs,
                mantras = emptyList(),
                temples = emptyList(),
                festivals = emptyList()
            ).songs
        }
        baseSongs.filter { song ->
            val catOk = selectedCategory == SongCategory.ALL || song.category == selectedCategory
            val favOk = !showOnlyFavorites || favorites.any { it.itemId == song.id }
            catOk && favOk
        }
    }

    val managedPlaylist = playlists.find { it.id == playlistToManageId }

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
                        Text(strings.musicStudioTitle, style = MaterialTheme.typography.headlineMedium, color = BrightGold)
                        Text(strings.musicStudioSubtitle, style = MaterialTheme.typography.labelSmall, color = SoftIvory.copy(alpha = 0.85f))
                    }
                    Row {
                        IconButton(onClick = { viewModel.musicService.toggleShuffle() }, modifier = Modifier.size(44.dp)) {
                            Icon(
                                Icons.Default.Shuffle,
                                contentDescription = strings.shuffleLabel,
                                tint = if (musicState.shuffleEnabled) BrightGold else SoftIvory.copy(alpha = 0.55f)
                            )
                        }
                        IconButton(onClick = { viewModel.musicService.cycleRepeatMode() }, modifier = Modifier.size(44.dp)) {
                            Icon(
                                imageVector = if (musicState.repeatMode == MusicRepeatMode.ONE) Icons.Default.RepeatOne else Icons.Default.Repeat,
                                contentDescription = strings.repeatLabel,
                                tint = if (musicState.repeatMode != MusicRepeatMode.OFF) BrightGold else SoftIvory.copy(alpha = 0.55f)
                            )
                        }
                        IconButton(
                            onClick = { showCreatePlaylistDialog = true },
                            modifier = Modifier
                                .size(44.dp)
                                .testTag("create_playlist_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = strings.createPlaylistTitle, tint = BrightGold)
                        }
                    }
                }

                // Multilingual Song Search
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(strings.musicSearchPlaceholder, color = SoftIvory.copy(alpha = 0.7f)) },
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
                    label = { Text(strings.favoritesTitle) },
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
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Honest Real-Audio Notice (Zero TTS for Songs)
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = devotional.cardHighlight,
                    border = BorderStroke(1.dp, devotional.goldBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("music_real_audio_notice")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.GraphicEq, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(
                            text = strings.musicNoTtsNotice,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Recently Played Devotional Songs Strip
            if (recentSongs.isNotEmpty()) {
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.History, contentDescription = null, tint = SaffronOrange, modifier = Modifier.size(18.dp))
                        Text("ఇటీవల విన్న పాటలు (${recentSongs.size})", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(recentSongs, key = { "recent_song_${it.id}" }) { song ->
                            TempleCard(
                                onClick = {
                                    viewModel.playDevotionalSong(song, filteredSongs.ifEmpty { viewModel.repository.songs })
                                    viewModel.openFullScreenMusicPlayer(true)
                                },
                                contentPadding = PaddingValues(10.dp),
                                modifier = Modifier
                                    .width(205.dp)
                                    .testTag("recent_song_card_${song.id}")
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Image(
                                        painter = painterResource(song.imageRes),
                                        contentDescription = song.titleTelugu,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = song.titleTelugu,
                                            style = MaterialTheme.typography.titleSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = song.category.titleTelugu,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SaffronOrange,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Icon(Icons.Default.PlayArrow, contentDescription = strings.playLabel, tint = DeepMaroon)
                                }
                            }
                        }
                    }
                }
            }

            // User Playlists Section (Full CRUD: Create, Rename, Reorder, Delete, Play)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${strings.myPlaylistsTitle} (${playlists.size})", style = MaterialTheme.typography.titleMedium)
                    TextButton(onClick = { showCreatePlaylistDialog = true }) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.createLabel)
                    }
                }
                if (playlists.isEmpty()) {
                    TempleCard(contentPadding = PaddingValues(12.dp)) {
                        Text(strings.emptyPlaylistsMessage, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(playlists, key = { it.id }) { pl ->
                            val songIds = pl.songIdsCsv.split(",").filter { it.isNotBlank() }
                            TempleCard(
                                modifier = Modifier
                                    .width(230.dp)
                                    .testTag("playlist_card_${pl.id}"),
                                onClick = { playlistToManageId = pl.id },
                                contentPadding = PaddingValues(12.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.AutoMirrored.Filled.QueueMusic, contentDescription = null, tint = SaffronOrange)
                                    Spacer(Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(pl.nameTelugu, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("${songIds.size} ${strings.filterSongs}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    IconButton(
                                        onClick = {
                                            playlistToRename = pl
                                            renameInput = pl.nameTelugu
                                        },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(Icons.Default.Edit, contentDescription = strings.renameLabel, modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(onClick = { viewModel.deletePlaylist(pl.id) }, modifier = Modifier.size(36.dp)) {
                                        Icon(Icons.Default.Delete, contentDescription = strings.deleteLabel, modifier = Modifier.size(18.dp))
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Button(
                                        onClick = { viewModel.playPlaylist(pl, shuffle = false) },
                                        enabled = songIds.isNotEmpty(),
                                        colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon, contentColor = BrightGold),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(strings.playLabel, style = MaterialTheme.typography.labelSmall)
                                    }
                                    OutlinedButton(
                                        onClick = { playlistToManageId = pl.id },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text("${songIds.size}", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Songs List
            items(filteredSongs, key = { it.id }) { song ->
                val isCurrent = musicState.currentSong?.id == song.id
                val isPlaying = isCurrent && musicState.isPlaying
                val isFav = favorites.any { it.itemId == song.id }
                val isOfflineDownloaded = downloadedAudio.any { it.songId == song.id }
                val expanded = expandedSongId == song.id
                val hasAudio = viewModel.musicService.hasPlayableAudio(song)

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
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("${song.category.titleTelugu} • వాద్య సంగీతం • ${song.durationLabel}", style = MaterialTheme.typography.labelSmall, color = SaffronOrange)
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (isOfflineDownloaded) SaffronOrange.copy(alpha = 0.16f) else if (hasAudio) DeepMaroon.copy(alpha = 0.12f) else SaffronOrange.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = when {
                                            isOfflineDownloaded -> "Offline Saved"
                                            hasAudio -> "MP3 Ready"
                                            else -> strings.audioNotAvailableTitle.substringBefore(" (")
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isOfflineDownloaded) SaffronOrange else if (hasAudio) DeepMaroon else SaffronOrange,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        IconButton(
                            onClick = {
                                if (isCurrent && !musicState.isAudioUnavailable) {
                                    viewModel.musicService.togglePlayPause()
                                } else {
                                    viewModel.playDevotionalSong(song, filteredSongs)
                                    viewModel.openFullScreenMusicPlayer(true)
                                }
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("song_play_button_${song.id}")
                        ) {
                            Icon(
                                imageVector = when {
                                    isPlaying -> Icons.Default.Pause
                                    !hasAudio -> Icons.Default.MusicOff
                                    else -> Icons.Default.PlayArrow
                                },
                                contentDescription = if (isPlaying) strings.pauseLabel else strings.playLabel,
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
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { viewModel.toggleFavorite(song.id, "song", song.titleTelugu, song.artistOrComposerTelugu) },
                                modifier = Modifier.size(44.dp)
                            ) {
                                Icon(
                                    if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = strings.addToFavoritesLabel,
                                    tint = if (isFav) SaffronOrange else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = { songToAddToPlaylist = song },
                                modifier = Modifier.size(44.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.PlaylistAdd, contentDescription = strings.addToPlaylistTitle)
                            }
                            IconButton(
                                onClick = { viewModel.toggleDownloadSong(song) },
                                modifier = Modifier
                                    .size(44.dp)
                                    .testTag("song_download_button_${song.id}")
                            ) {
                                Icon(
                                    imageVector = if (isOfflineDownloaded) Icons.Default.DownloadDone else Icons.Default.Download,
                                    contentDescription = if (isOfflineDownloaded) "Remove offline copy" else "Download for offline listening",
                                    tint = if (isOfflineDownloaded) SaffronOrange else DeepMaroon
                                )
                            }
                            IconButton(
                                onClick = {
                                    songAwaitingLocalAudio = song
                                    localAudioPicker.launch(arrayOf("audio/*"))
                                },
                                modifier = Modifier.size(44.dp)
                            ) {
                                Icon(Icons.Default.AudioFile, contentDescription = strings.attachLocalAudioButton, tint = DeepMaroon)
                            }
                        }
                        TextButton(onClick = { expandedSongId = if (expanded) null else song.id }) {
                            Text(if (expanded) strings.hideLyricsLabel else strings.viewLyricsLabel)
                            Icon(if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = null)
                        }
                    }

                    // Separate Optional Lyrics Viewer (never spoken by TTS)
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
                                text = song.meaningTelugu,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        viewModel.playDevotionalSong(song, filteredSongs)
                                        viewModel.openFullScreenMusicPlayer(true)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon, contentColor = BrightGold)
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text(strings.musicPlayerTitle)
                                }
                                if (!hasAudio) {
                                    OutlinedButton(
                                        onClick = {
                                            songAwaitingLocalAudio = song
                                            localAudioPicker.launch(arrayOf("audio/*"))
                                        }
                                    ) {
                                        Icon(Icons.Default.AudioFile, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("MP3/AAC")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Create Playlist Dialog
    if (showCreatePlaylistDialog) {
        AlertDialog(
            onDismissRequest = { showCreatePlaylistDialog = false },
            title = { Text(strings.createPlaylistTitle) },
            text = {
                OutlinedTextField(
                    value = newPlaylistName,
                    onValueChange = { newPlaylistName = it },
                    label = { Text(strings.playlistNameHint) },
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
                    Text(strings.createLabel)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreatePlaylistDialog = false }) { Text(strings.cancelLabel) }
            }
        )
    }

    // Rename Playlist Dialog
    playlistToRename?.let { target ->
        AlertDialog(
            onDismissRequest = { playlistToRename = null },
            title = { Text(strings.renamePlaylistTitle) },
            text = {
                OutlinedTextField(
                    value = renameInput,
                    onValueChange = { renameInput = it },
                    label = { Text(strings.playlistNameHint) },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.renamePlaylist(target, renameInput)
                        playlistToRename = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon, contentColor = BrightGold)
                ) {
                    Text(strings.saveLabel)
                }
            },
            dismissButton = {
                TextButton(onClick = { playlistToRename = null }) { Text(strings.cancelLabel) }
            }
        )
    }

    // Manage Playlist Dialog (Reorder Songs Up/Down, Remove Song, Play, Shuffle)
    managedPlaylist?.let { pl ->
        val plSongs = pl.songIdsCsv.split(",").filter { it.isNotBlank() }.mapNotNull { viewModel.repository.getSongById(it) }
        AlertDialog(
            onDismissRequest = { playlistToManageId = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text(pl.nameTelugu, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    IconButton(onClick = {
                        playlistToRename = pl
                        renameInput = pl.nameTelugu
                    }) {
                        Icon(Icons.Default.Edit, contentDescription = strings.renameLabel)
                    }
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (plSongs.isEmpty()) {
                        Text(strings.emptyPlaylistsMessage, style = MaterialTheme.typography.bodySmall)
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    viewModel.playPlaylist(pl, shuffle = false)
                                    playlistToManageId = null
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon, contentColor = BrightGold),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(strings.playLabel)
                            }
                            OutlinedButton(
                                onClick = {
                                    viewModel.playPlaylist(pl, shuffle = true)
                                    playlistToManageId = null
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Shuffle, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(strings.shuffleLabel)
                            }
                        }
                        LazyColumn(
                            modifier = Modifier.height(240.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            itemsIndexed(plSongs, key = { idx, s -> "${s.id}_$idx" }) { index, song ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${index + 1}. ${song.titleTelugu}",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        IconButton(
                                            onClick = { viewModel.reorderSongInPlaylist(pl, index, index - 1) },
                                            enabled = index > 0,
                                            modifier = Modifier.size(34.dp)
                                        ) {
                                            Icon(Icons.Default.ArrowUpward, contentDescription = strings.moveUpLabel, modifier = Modifier.size(16.dp))
                                        }
                                        IconButton(
                                            onClick = { viewModel.reorderSongInPlaylist(pl, index, index + 1) },
                                            enabled = index < plSongs.lastIndex,
                                            modifier = Modifier.size(34.dp)
                                        ) {
                                            Icon(Icons.Default.ArrowDownward, contentDescription = strings.moveDownLabel, modifier = Modifier.size(16.dp))
                                        }
                                        IconButton(
                                            onClick = { viewModel.removeSongFromPlaylist(pl, song.id) },
                                            modifier = Modifier.size(34.dp)
                                        ) {
                                            Icon(Icons.Default.Delete, contentDescription = strings.removeFromPlaylistLabel, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { playlistToManageId = null }) { Text(strings.closeLabel) }
            }
        )
    }

    // Add Song to Playlist Dialog
    songToAddToPlaylist?.let { targetSong ->
        AlertDialog(
            onDismissRequest = { songToAddToPlaylist = null },
            title = { Text(strings.addToPlaylistTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (playlists.isEmpty()) {
                        Text(strings.emptyPlaylistsMessage)
                        Button(
                            onClick = {
                                viewModel.createPlaylist(strings.myPlaylistsTitle, targetSong.id)
                                songToAddToPlaylist = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon, contentColor = BrightGold)
                        ) {
                            Text(strings.createPlaylistTitle)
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
                TextButton(onClick = { songToAddToPlaylist = null }) { Text(strings.closeLabel) }
            }
        )
    }
}
