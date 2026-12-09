package com.example.ui.components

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bedtime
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.service.LocalAppStrings
import com.example.service.MusicPlayerState
import com.example.service.MusicRepeatMode
import com.example.ui.theme.BrightGold
import com.example.ui.theme.SaffronGlow
import com.example.ui.theme.SaffronOrange
import com.example.ui.theme.SoftIvory
import com.example.ui.theme.TempleGold
import com.example.ui.theme.TempleMaroonDark

fun formatDurationMs(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val mins = totalSec / 60L
    val secs = totalSec % 60L
    return "%02d:%02d".format(mins, secs)
}

/**
 * Persistent Mini Bar dedicated strictly to Real Devotional Music Playback (MediaPlayer).
 * Never displays fake playback progress when audio is unavailable.
 */
@Composable
fun MiniMusicPlayerBar(
    musicState: MusicPlayerState,
    onOpenFullPlayer: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val song = musicState.currentSong ?: return
    val progress = if (musicState.durationMs > 0L) {
        (musicState.currentPositionMs.toFloat() / musicState.durationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onOpenFullPlayer)
            .testTag("mini_music_player"),
        color = TempleMaroonDark,
        contentColor = SoftIvory,
        border = BorderStroke(1.dp, BrightGold.copy(alpha = 0.75f)),
        shadowElevation = 6.dp
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(song.imageRes),
                    contentDescription = song.titleTelugu,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = song.titleTelugu,
                        style = MaterialTheme.typography.titleSmall,
                        color = SoftIvory,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val subtitle = when {
                        musicState.isAudioUnavailable -> strings.audioNotAvailableTitle
                        musicState.isLoading || musicState.isBuffering -> strings.bufferingLabel
                        musicState.errorMessage != null -> musicState.errorMessage
                        else -> "${song.artistOrComposerTelugu} • ${formatDurationMs(musicState.currentPositionMs)}/${formatDurationMs(musicState.durationMs)}"
                    }
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (musicState.isAudioUnavailable || musicState.errorMessage != null) SaffronGlow else BrightGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (musicState.isLoading || musicState.isBuffering) {
                    CircularProgressIndicator(
                        color = BrightGold,
                        strokeWidth = 2.dp,
                        modifier = Modifier
                            .padding(horizontal = 12.dp)
                            .size(22.dp)
                    )
                } else {
                    IconButton(
                        onClick = onTogglePlayPause,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("mini_music_play_pause")
                    ) {
                        Icon(
                            imageVector = if (musicState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (musicState.isPlaying) strings.pauseLabel else strings.playLabel,
                            tint = BrightGold
                        )
                    }
                }
                IconButton(onClick = onNext, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Default.SkipNext, contentDescription = strings.nextLabel, tint = SoftIvory)
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Default.Close, contentDescription = strings.closeLabel, tint = SoftIvory.copy(alpha = 0.7f))
                }
            }
            if (!musicState.isAudioUnavailable && musicState.durationMs > 0L) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp),
                    color = BrightGold,
                    trackColor = Color.White.copy(alpha = 0.15f)
                )
            }
        }
    }
}

/**
 * Full-Screen Real Devotional Music Player Overlay (MediaPlayer).
 * Shows honest "Audio Not Available" state with Retry + Local MP3/AAC picker + Optional Lyrics tab.
 */
@Composable
fun FullScreenMusicPlayerOverlay(
    musicState: MusicPlayerState,
    onClose: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onStop: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSeek: (Long) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onSetSleepTimer: (Int) -> Unit = {},
    onRetry: () -> Unit,
    onAttachLocalAudio: () -> Unit
) {
    val strings = LocalAppStrings.current
    val song = musicState.currentSong ?: return
    var showLyrics by remember(song.id) { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(TempleMaroonDark, Color(0xFF28080A), Color(0xFF1A0706)))
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("full_screen_music_player")
    ) {
        DivineParticlesOverlay(modifier = Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("close_music_player_button")
                ) {
                    Icon(Icons.Default.KeyboardArrowDown, contentDescription = strings.closeLabel, tint = BrightGold)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(strings.musicPlayerTitle, style = MaterialTheme.typography.titleMedium, color = BrightGold)
                    Text(song.category.titleTelugu, style = MaterialTheme.typography.labelSmall, color = SoftIvory.copy(alpha = 0.75f))
                }
                IconButton(onClick = onStop, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Default.Stop, contentDescription = strings.stopLabel, tint = SoftIvory)
                }
            }

            Spacer(Modifier.height(14.dp))

            // Song Artwork
            Box(
                modifier = Modifier
                    .size(220.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(BrightGold.copy(alpha = 0.22f))
                    .padding(3.dp)
            ) {
                Image(
                    painter = painterResource(song.imageRes),
                    contentDescription = song.titleTelugu,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(25.dp))
                )
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = song.titleTelugu,
                style = MaterialTheme.typography.headlineSmall,
                color = SoftIvory,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = song.artistOrComposerTelugu,
                style = MaterialTheme.typography.bodyMedium,
                color = BrightGold,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(16.dp))

            // Honest Audio Unavailable / Error Banner
            if (musicState.isAudioUnavailable || musicState.errorMessage != null) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SaffronOrange.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, SaffronGlow),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("audio_not_available_banner")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.MusicOff, contentDescription = null, tint = BrightGold, modifier = Modifier.size(28.dp))
                        Text(
                            text = if (musicState.isAudioUnavailable) strings.audioNotAvailableTitle else strings.storyPlaybackErrorTitle,
                            style = MaterialTheme.typography.titleSmall,
                            color = BrightGold,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = if (musicState.isAudioUnavailable) strings.audioNotAvailableBody else musicState.errorMessage.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = SoftIvory.copy(alpha = 0.9f),
                            textAlign = TextAlign.Center
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = onRetry,
                                border = BorderStroke(1.dp, BrightGold)
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, tint = BrightGold, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(strings.retryLabel, color = BrightGold)
                            }
                            Button(
                                onClick = onAttachLocalAudio,
                                colors = ButtonDefaults.buttonColors(containerColor = BrightGold, contentColor = TempleMaroonDark)
                            ) {
                                Icon(Icons.Default.AudioFile, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(strings.attachLocalAudioButton, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            } else {
                GoldenWaveform(
                    isPlaying = musicState.isPlaying,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                )

                if (musicState.isLoading || musicState.isBuffering) {
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CircularProgressIndicator(color = BrightGold, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                        Text(
                            text = if (musicState.isLoading) strings.loadingAudioLabel else strings.bufferingLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = BrightGold
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Real Millisecond Seek Bar
                val dur = musicState.durationMs.coerceAtLeast(1L)
                Slider(
                    value = musicState.currentPositionMs.toFloat().coerceIn(0f, dur.toFloat()),
                    onValueChange = { onSeek(it.toLong()) },
                    valueRange = 0f..dur.toFloat(),
                    colors = SliderDefaults.colors(
                        thumbColor = BrightGold,
                        activeTrackColor = BrightGold,
                        inactiveTrackColor = SoftIvory.copy(alpha = 0.25f)
                    )
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(formatDurationMs(musicState.currentPositionMs), style = MaterialTheme.typography.labelSmall, color = SoftIvory.copy(alpha = 0.8f))
                    Text(formatDurationMs(musicState.durationMs), style = MaterialTheme.typography.labelSmall, color = SoftIvory.copy(alpha = 0.8f))
                }
            }

            Spacer(Modifier.height(16.dp))

            // Main Transport Controls (Shuffle, Prev, Play/Pause, Next, Repeat)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onToggleShuffle, modifier = Modifier.size(48.dp)) {
                    Icon(
                        Icons.Default.Shuffle,
                        contentDescription = strings.shuffleLabel,
                        tint = if (musicState.shuffleEnabled) BrightGold else SoftIvory.copy(alpha = 0.45f)
                    )
                }
                IconButton(onClick = onPrevious, modifier = Modifier.size(54.dp)) {
                    Icon(Icons.Default.SkipPrevious, contentDescription = strings.previousLabel, tint = SoftIvory, modifier = Modifier.size(34.dp))
                }
                Button(
                    onClick = onTogglePlayPause,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = BrightGold, contentColor = TempleMaroonDark),
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier
                        .size(68.dp)
                        .testTag("full_music_play_pause")
                ) {
                    Icon(
                        imageVector = if (musicState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (musicState.isPlaying) strings.pauseLabel else strings.playLabel,
                        modifier = Modifier.size(36.dp)
                    )
                }
                IconButton(onClick = onNext, modifier = Modifier.size(54.dp)) {
                    Icon(Icons.Default.SkipNext, contentDescription = strings.nextLabel, tint = SoftIvory, modifier = Modifier.size(34.dp))
                }
                IconButton(onClick = onCycleRepeat, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = if (musicState.repeatMode == MusicRepeatMode.ONE) Icons.Default.RepeatOne else Icons.Default.Repeat,
                        contentDescription = strings.repeatLabel,
                        tint = if (musicState.repeatMode != MusicRepeatMode.OFF) BrightGold else SoftIvory.copy(alpha = 0.45f)
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Volume Control
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = strings.volumeLabel, tint = BrightGold, modifier = Modifier.size(20.dp))
                Slider(
                    value = musicState.volume,
                    onValueChange = onVolumeChange,
                    valueRange = 0f..1f,
                    colors = SliderDefaults.colors(
                        thumbColor = BrightGold,
                        activeTrackColor = BrightGold,
                        inactiveTrackColor = SoftIvory.copy(alpha = 0.25f)
                    ),
                    modifier = Modifier.weight(1f)
                )
                Text("${(musicState.volume * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = SoftIvory)
            }

            Spacer(Modifier.height(10.dp))

            // Sleep Timer Chips (Off / 10m / 15m / 30m)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("music_sleep_timer_row"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Bedtime, contentDescription = "Sleep Timer", tint = BrightGold, modifier = Modifier.size(18.dp))
                val timerOptions = listOf(0, 10, 15, 30)
                timerOptions.forEach { mins ->
                    val isSelected = if (mins == 0) {
                        musicState.sleepTimerRemainingSec <= 0
                    } else {
                        musicState.sleepTimerRemainingSec > 0 && ((musicState.sleepTimerRemainingSec + 59) / 60) in (mins - 2)..mins
                    }
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSetSleepTimer(mins) },
                        label = {
                            Text(
                                text = if (mins == 0) "Off" else "${mins}m",
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrightGold,
                            selectedLabelColor = TempleMaroonDark,
                            labelColor = SoftIvory
                        )
                    )
                }
                if (musicState.sleepTimerRemainingSec > 0) {
                    Text(
                        text = formatDurationMs(musicState.sleepTimerRemainingSec * 1000L),
                        style = MaterialTheme.typography.labelSmall,
                        color = BrightGold
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // Separate Optional Lyrics Viewer (NEVER read aloud by TTS)
            TextButton(onClick = { showLyrics = !showLyrics }) {
                Icon(Icons.Default.LibraryMusic, contentDescription = null, tint = BrightGold, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (showLyrics) strings.hideLyricsLabel else strings.viewLyricsLabel, color = BrightGold)
            }

            if (showLyrics) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, TempleGold.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        song.lyricsTelugu.forEach { line ->
                            Text(line, style = MaterialTheme.typography.bodyMedium, color = SoftIvory)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(song.meaningTelugu, style = MaterialTheme.typography.bodySmall, color = BrightGold.copy(alpha = 0.9f))
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}
