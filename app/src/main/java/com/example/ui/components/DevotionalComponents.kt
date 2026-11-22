package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.service.LocalAppStrings
import com.example.service.StoryAudioMode
import com.example.service.StoryNarrationState
import com.example.ui.theme.BrightGold
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.LocalDevotionalColors
import com.example.ui.theme.SaffronGlow
import com.example.ui.theme.SaffronOrange
import com.example.ui.theme.SoftIvory
import com.example.ui.theme.TempleGold
import com.example.ui.theme.TempleMaroonDark
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun TempleCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val devotional = LocalDevotionalColors.current
    val baseModifier = if (onClick != null) {
        modifier.clickable(onClick = onClick)
    } else {
        modifier
    }
    Card(
        modifier = baseModifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, devotional.goldBorder.copy(alpha = 0.7f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

@Composable
fun DevotionalTopBar(
    titleTelugu: String,
    subtitleTelugu: String? = null,
    onBack: () -> Unit,
    actions: @Composable () -> Unit = {}
) {
    val devotional = LocalDevotionalColors.current
    Surface(
        color = DeepMaroon,
        contentColor = SoftIvory,
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("top_bar_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "వెనుకకు",
                    tint = BrightGold
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titleTelugu,
                    style = MaterialTheme.typography.titleLarge,
                    color = SoftIvory,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitleTelugu.isNullOrBlank()) {
                    Text(
                        text = subtitleTelugu,
                        style = MaterialTheme.typography.labelMedium,
                        color = devotional.templeGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            actions()
        }
    }
}

@Composable
fun SectionHeader(
    titleTelugu: String,
    actionLabelTelugu: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(20.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Brush.verticalGradient(listOf(SaffronOrange, TempleGold)))
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = titleTelugu,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        if (actionLabelTelugu != null && onActionClick != null) {
            Text(
                text = actionLabelTelugu,
                style = MaterialTheme.typography.labelLarge,
                color = SaffronOrange,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
fun AnimatedDiyaFlame(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "diya_flame")
    val flickerState = transition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "flicker"
    )
    val swayState = transition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 950, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sway"
    )
    val outerFlame = remember { Path() }
    val innerFlame = remember { Path() }
    val bowlPath = remember { Path() }

    Canvas(modifier = modifier) {
        val flicker = flickerState.value
        val sway = swayState.value
        val cx = size.width / 2f
        val cy = size.height * 0.56f

        // Divine golden halo glow
        val haloCenter = Offset(cx, cy - size.height * 0.14f)
        val haloRadius = size.minDimension * 0.52f * flicker
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    BrightGold.copy(alpha = 0.55f * flicker),
                    SaffronGlow.copy(alpha = 0.25f),
                    Color.Transparent
                ),
                center = haloCenter,
                radius = haloRadius
            ),
            radius = haloRadius,
            center = haloCenter
        )

        // Outer flame (reused Path)
        outerFlame.reset()
        outerFlame.moveTo(cx, cy)
        outerFlame.cubicTo(
            cx - size.width * 0.17f, cy - size.height * 0.12f,
            cx - size.width * 0.11f + sway, cy - size.height * 0.34f,
            cx + sway, cy - size.height * 0.44f * flicker
        )
        outerFlame.cubicTo(
            cx + size.width * 0.11f + sway, cy - size.height * 0.34f,
            cx + size.width * 0.17f, cy - size.height * 0.12f,
            cx, cy
        )
        outerFlame.close()
        drawPath(
            path = outerFlame,
            brush = Brush.verticalGradient(
                colors = listOf(BrightGold, SaffronGlow, SaffronOrange)
            )
        )

        // Inner white-gold core (reused Path)
        innerFlame.reset()
        innerFlame.moveTo(cx, cy - 2f)
        innerFlame.cubicTo(
            cx - size.width * 0.08f, cy - size.height * 0.09f,
            cx - size.width * 0.05f + sway * 0.5f, cy - size.height * 0.22f,
            cx + sway * 0.5f, cy - size.height * 0.28f * flicker
        )
        innerFlame.cubicTo(
            cx + size.width * 0.05f + sway * 0.5f, cy - size.height * 0.22f,
            cx + size.width * 0.08f, cy - size.height * 0.09f,
            cx, cy - 2f
        )
        innerFlame.close()
        drawPath(innerFlame, color = SoftIvory.copy(alpha = 0.95f))

        // Brass diya bowl (reused Path)
        bowlPath.reset()
        bowlPath.moveTo(cx - size.width * 0.34f, cy + size.height * 0.02f)
        bowlPath.quadraticTo(cx, cy + size.height * 0.32f, cx + size.width * 0.34f, cy + size.height * 0.02f)
        bowlPath.quadraticTo(cx, cy + size.height * 0.10f, cx - size.width * 0.34f, cy + size.height * 0.02f)
        bowlPath.close()
        drawPath(
            path = bowlPath,
            brush = Brush.horizontalGradient(listOf(Color(0xFFB8860B), BrightGold, Color(0xFF9C6D00)))
        )
    }
}

@Composable
fun DivineParticlesOverlay(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "divine_particles")
    val phaseState = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )

    Canvas(modifier = modifier) {
        val phase = phaseState.value
        val count = 22
        for (i in 0 until count) {
            val seedX = ((i * 73) % 100) / 100f
            val seedY = ((i * 41) % 100) / 100f
            val yFrac = (seedY - phase + 1f) % 1f
            val xDrift = sin(phase * 2 * PI + i).toFloat() * 18f
            val x = size.width * seedX + xDrift
            val y = size.height * yFrac
            val isPetal = i % 3 == 0
            val color = if (isPetal) SaffronGlow.copy(alpha = 0.45f) else BrightGold.copy(alpha = 0.55f)
            val radius = if (isPetal) 5.5f else 3.2f
            drawCircle(color = color, radius = radius, center = Offset(x, y))
        }
    }
}

@Composable
fun GoldenWaveform(isPlaying: Boolean, modifier: Modifier = Modifier) {
    val phaseState = if (isPlaying) {
        val transition = rememberInfiniteTransition(label = "waveform")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = (2 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "wave_phase"
        )
    } else {
        null
    }
    Canvas(modifier = modifier) {
        val phase = phaseState?.value ?: 0f
        val barCount = 24
        val barWidth = size.width / (barCount * 1.8f)
        val gap = (size.width - barCount * barWidth) / (barCount - 1).coerceAtLeast(1)
        val centerY = size.height / 2f

        for (i in 0 until barCount) {
            val amp = if (isPlaying) {
                0.28f + 0.68f * ((sin(phase + i * 0.55f) + 1f) / 2f)
            } else {
                0.18f + 0.14f * ((sin(i * 0.7f) + 1f) / 2f)
            }
            val barH = size.height * amp
            val x = i * (barWidth + gap)
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(BrightGold, SaffronGlow)),
                topLeft = Offset(x, centerY - barH / 2f),
                size = androidx.compose.ui.geometry.Size(barWidth, barH),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }
    }
}

@Composable
fun TeluguVoiceMissingBanner(
    messageTelugu: String,
    onInstallClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (messageTelugu.isBlank()) return
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0)),
        border = BorderStroke(1.dp, SaffronOrange)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Warning, contentDescription = null, tint = SaffronOrange)
                Text(
                    text = "తెలుగు వాయిస్ డేటా సూచన (te-IN)",
                    style = MaterialTheme.typography.titleSmall,
                    color = TempleMaroonDark,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = messageTelugu,
                style = MaterialTheme.typography.bodySmall,
                color = TempleMaroonDark
            )
            OutlinedButton(
                onClick = onInstallClick,
                border = BorderStroke(1.dp, DeepMaroon),
                modifier = Modifier.testTag("install_telugu_tts_button")
            ) {
                Text("తెలుగు వాయిస్ డేటా ఇన్‌స్టాల్ చేయండి", color = DeepMaroon)
            }
        }
    }
}

@Composable
fun MiniAudioPlayerBar(
    ttsState: StoryNarrationState,
    onOpenFullPlayer: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val track = ttsState.currentTrack ?: return
    val progress = when {
        ttsState.durationMs > 0L ->
            (ttsState.currentPositionMs.toFloat() / ttsState.durationMs.toFloat()).coerceIn(0f, 1f)
        track.sentences.isNotEmpty() ->
            (ttsState.currentSentenceIndex + 1).toFloat() / track.sentences.size.toFloat()
        else -> 0f
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onOpenFullPlayer)
            .testTag("mini_audio_player"),
        color = TempleMaroonDark,
        contentColor = SoftIvory,
        border = BorderStroke(1.dp, TempleGold.copy(alpha = 0.7f)),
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
                    painter = painterResource(track.imageRes),
                    contentDescription = track.titleTelugu,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = track.titleTelugu,
                        style = MaterialTheme.typography.titleSmall,
                        color = SoftIvory,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val subtitle = when {
                        ttsState.errorMessage != null -> ttsState.errorMessage
                        ttsState.isLoading || ttsState.isBuffering -> strings.storyAudioBuffering
                        ttsState.durationMs > 0L ->
                            "${track.subtitleTelugu} • ${formatDurationMs(ttsState.currentPositionMs)}/${formatDurationMs(ttsState.durationMs)}"
                        else -> "${track.subtitleTelugu} • ${ttsState.currentSentenceIndex + 1}/${track.sentences.size}"
                    }
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (ttsState.errorMessage != null) SaffronGlow else BrightGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (ttsState.isLoading || ttsState.isBuffering) {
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
                            .testTag("mini_player_play_pause")
                    ) {
                        Icon(
                            imageVector = if (ttsState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (ttsState.isPlaying) strings.pauseLabel else strings.playLabel,
                            tint = BrightGold
                        )
                    }
                }
                IconButton(
                    onClick = onNext,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Default.SkipNext, contentDescription = strings.nextLabel, tint = SoftIvory)
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Default.Close, contentDescription = strings.closeLabel, tint = SoftIvory.copy(alpha = 0.7f))
                }
            }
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

@Composable
fun FullScreenAudioPlayerOverlay(
    ttsState: StoryNarrationState,
    onClose: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onStop: () -> Unit,
    onRestart: () -> Unit = {},
    onRetry: () -> Unit = {},
    onPreviousEpisode: () -> Unit = {},
    onNextEpisode: () -> Unit = {},
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSeek: (Int) -> Unit,
    onSeekMs: (Long) -> Unit = {},
    onSpeedChange: (Float) -> Unit,
    onVolumeChange: (Float) -> Unit = {},
    onVoiceGenderChange: (String) -> Unit,
    onToggleRepeat: () -> Unit,
    onToggleAutoNext: () -> Unit,
    onToggleTanpura: () -> Unit,
    onSetSleepTimer: (Int) -> Unit,
    onInstallTeluguVoice: () -> Unit
) {
    val strings = LocalAppStrings.current
    val track = ttsState.currentTrack ?: return
    val speeds = listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f)
    val timers = listOf(0, 5, 15, 30, 60)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(TempleMaroonDark, Color(0xFF28080A), Color(0xFF1A0706))
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("full_screen_audio_player")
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
                        .testTag("close_full_player_button")
                ) {
                    Icon(Icons.Default.KeyboardArrowDown, contentDescription = strings.closeLabel, tint = BrightGold)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(strings.storyNarrationTitle, style = MaterialTheme.typography.titleMedium, color = BrightGold)
                    val modeTag = if (ttsState.audioMode == StoryAudioMode.RECORDED_AUDIO) {
                        "Recorded Audio • ${track.language.nativeName}"
                    } else {
                        "${track.language.nativeName} (${track.language.localeTag})"
                    }
                    Text(modeTag, style = MaterialTheme.typography.labelSmall, color = SoftIvory.copy(alpha = 0.75f))
                }
                IconButton(onClick = onStop, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Default.Stop, contentDescription = strings.stopLabel, tint = SoftIvory)
                }
            }

            if (ttsState.errorMessage != null) {
                Spacer(Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SaffronOrange.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, SaffronGlow),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("story_audio_error_banner")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(strings.storyPlaybackErrorTitle, style = MaterialTheme.typography.titleSmall, color = BrightGold, fontWeight = FontWeight.Bold)
                        Text(ttsState.errorMessage, style = MaterialTheme.typography.bodySmall, color = SoftIvory)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = onRetry, border = BorderStroke(1.dp, BrightGold)) {
                                Icon(Icons.Default.Refresh, contentDescription = null, tint = BrightGold, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(strings.retryLabel, color = BrightGold)
                            }
                            if (!ttsState.isLanguageVoiceAvailable) {
                                OutlinedButton(onClick = onInstallTeluguVoice, border = BorderStroke(1.dp, SoftIvory)) {
                                    Text(strings.voiceInstallAction, color = SoftIvory)
                                }
                            }
                        }
                    }
                }
            } else if (!ttsState.isLanguageVoiceAvailable && ttsState.voiceStatusMessage.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                TeluguVoiceMissingBanner(
                    messageTelugu = ttsState.voiceStatusMessage,
                    onInstallClick = onInstallTeluguVoice
                )
            }

            Spacer(Modifier.height(14.dp))

            // Large Devotional Artwork with golden ring
            Box(
                modifier = Modifier
                    .size(216.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(BrightGold.copy(alpha = 0.2f))
                    .padding(3.dp)
            ) {
                Image(
                    painter = painterResource(track.imageRes),
                    contentDescription = track.titleTelugu,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(25.dp))
                )
            }

            Spacer(Modifier.height(14.dp))

            Text(
                text = track.titleTelugu,
                style = MaterialTheme.typography.headlineSmall,
                color = SoftIvory,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (track.episodeNumber > 0) "${track.subtitleTelugu} • #${track.episodeNumber}" else track.subtitleTelugu,
                style = MaterialTheme.typography.bodyMedium,
                color = BrightGold,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(12.dp))

            if (ttsState.isLoading || ttsState.isBuffering) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CircularProgressIndicator(color = BrightGold, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                    Text(strings.storyAudioBuffering, style = MaterialTheme.typography.labelMedium, color = BrightGold)
                }
            } else {
                GoldenWaveform(
                    isPlaying = ttsState.isPlaying,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                )
            }

            Spacer(Modifier.height(12.dp))

            // Active synchronized sentence display
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White.copy(alpha = 0.08f),
                border = BorderStroke(1.dp, TempleGold.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = track.sentences.getOrNull(ttsState.currentSentenceIndex).orEmpty(),
                    style = MaterialTheme.typography.bodyLarge,
                    color = SoftIvory,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(14.dp)
                )
            }

            Spacer(Modifier.height(12.dp))

            // Seek Slider: Millisecond seek with mm:ss / mm:ss in both recorded audio and narration TTS modes
            if (ttsState.durationMs > 0L) {
                Slider(
                    value = ttsState.currentPositionMs.toFloat().coerceIn(0f, ttsState.durationMs.toFloat()),
                    onValueChange = { onSeekMs(it.toLong()) },
                    valueRange = 0f..ttsState.durationMs.toFloat(),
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
                    Text(formatDurationMs(ttsState.currentPositionMs), style = MaterialTheme.typography.labelSmall, color = SoftIvory.copy(alpha = 0.75f))
                    Text(
                        text = if (ttsState.sleepTimerRemainingSec > 0) {
                            val m = ttsState.sleepTimerRemainingSec / 60
                            val s = ttsState.sleepTimerRemainingSec % 60
                            "%02d:%02d".format(m, s)
                        } else {
                            "${ttsState.currentSentenceIndex + 1} / ${track.sentences.size.coerceAtLeast(1)}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = BrightGold
                    )
                    Text(formatDurationMs(ttsState.durationMs), style = MaterialTheme.typography.labelSmall, color = SoftIvory.copy(alpha = 0.75f))
                }
            } else {
                val maxIdx = (track.sentences.size - 1).coerceAtLeast(1)
                Slider(
                    value = ttsState.currentSentenceIndex.toFloat().coerceIn(0f, maxIdx.toFloat()),
                    onValueChange = { onSeek(it.toInt()) },
                    valueRange = 0f..maxIdx.toFloat(),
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
                    Text(
                        text = "${ttsState.currentSentenceIndex + 1} / ${track.sentences.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = SoftIvory.copy(alpha = 0.75f)
                    )
                    if (ttsState.sleepTimerRemainingSec > 0) {
                        val m = ttsState.sleepTimerRemainingSec / 60
                        val s = ttsState.sleepTimerRemainingSec % 60
                        Text(
                            text = "%02d:%02d".format(m, s),
                            style = MaterialTheme.typography.labelSmall,
                            color = BrightGold
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Main Transport Controls (Repeat, Prev Sentence, Play/Pause, Next Sentence, Restart)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onToggleRepeat, modifier = Modifier.size(48.dp)) {
                    Icon(
                        Icons.Default.Repeat,
                        contentDescription = strings.repeatLabel,
                        tint = if (ttsState.repeatEnabled) BrightGold else SoftIvory.copy(alpha = 0.45f)
                    )
                }
                IconButton(onClick = onPrevious, modifier = Modifier.size(52.dp)) {
                    Icon(Icons.Default.FastRewind, contentDescription = strings.previousLabel, tint = SoftIvory, modifier = Modifier.size(30.dp))
                }
                Button(
                    onClick = onTogglePlayPause,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = BrightGold, contentColor = TempleMaroonDark),
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier
                        .size(66.dp)
                        .testTag("full_player_play_pause")
                ) {
                    Icon(
                        imageVector = if (ttsState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (ttsState.isPlaying) strings.pauseLabel else strings.playLabel,
                        modifier = Modifier.size(34.dp)
                    )
                }
                IconButton(onClick = onNext, modifier = Modifier.size(52.dp)) {
                    Icon(Icons.Default.FastForward, contentDescription = strings.nextLabel, tint = SoftIvory, modifier = Modifier.size(30.dp))
                }
                IconButton(onClick = onRestart, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Default.Replay, contentDescription = strings.restartLabel, tint = SoftIvory)
                }
            }

            Spacer(Modifier.height(10.dp))

            // Previous / Next Episode Controls
            if (track.storyId != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onPreviousEpisode,
                        border = BorderStroke(1.dp, TempleGold.copy(alpha = 0.6f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.SkipPrevious, contentDescription = null, tint = BrightGold, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.previousStoryButton, color = SoftIvory, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    OutlinedButton(
                        onClick = onNextEpisode,
                        border = BorderStroke(1.dp, TempleGold.copy(alpha = 0.6f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(strings.nextStoryButton, color = SoftIvory, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.Default.SkipNext, contentDescription = null, tint = BrightGold, modifier = Modifier.size(18.dp))
                    }
                }
                Spacer(Modifier.height(14.dp))
            }

            // Speed controls (0.75x .. 2x)
            Text("Playback Speed", style = MaterialTheme.typography.labelMedium, color = BrightGold)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(speeds) { sp ->
                    val selected = ttsState.playbackSpeed == sp
                    FilterChip(
                        selected = selected,
                        onClick = { onSpeedChange(sp) },
                        label = { Text("${sp}x") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrightGold,
                            selectedLabelColor = TempleMaroonDark,
                            labelColor = SoftIvory
                        )
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Volume Control
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Volume", tint = BrightGold, modifier = Modifier.size(20.dp))
                Slider(
                    value = ttsState.volume,
                    onValueChange = onVolumeChange,
                    valueRange = 0f..1f,
                    colors = SliderDefaults.colors(
                        thumbColor = BrightGold,
                        activeTrackColor = BrightGold,
                        inactiveTrackColor = SoftIvory.copy(alpha = 0.25f)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("story_player_volume_slider")
                )
                Text(
                    text = "${(ttsState.volume * 100).toInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = SoftIvory.copy(alpha = 0.85f)
                )
            }

            Spacer(Modifier.height(12.dp))

            // Voice, Tanpura & Auto-Next Row
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val voices = listOf("default" to "Default", "female" to "Female", "male" to "Male")
                items(voices) { (key, label) ->
                    FilterChip(
                        selected = ttsState.selectedVoiceGender == key,
                        onClick = { onVoiceGenderChange(key) },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SaffronGlow,
                            selectedLabelColor = TempleMaroonDark,
                            labelColor = SoftIvory
                        )
                    )
                }
                item {
                    FilterChip(
                        selected = ttsState.autoNextEnabled,
                        onClick = onToggleAutoNext,
                        label = { Text("Auto-Next") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrightGold,
                            selectedLabelColor = TempleMaroonDark,
                            labelColor = SoftIvory
                        )
                    )
                }
                item {
                    FilterChip(
                        selected = ttsState.tanpuraEnabled,
                        onClick = onToggleTanpura,
                        leadingIcon = { Icon(Icons.Default.GraphicEq, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text("Tanpura") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrightGold,
                            selectedLabelColor = TempleMaroonDark,
                            labelColor = SoftIvory
                        )
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Sleep Timer Selector
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Default.Bedtime, contentDescription = null, tint = BrightGold, modifier = Modifier.size(16.dp))
                Text("Sleep Timer (min)", style = MaterialTheme.typography.labelMedium, color = BrightGold)
            }
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(timers) { mins ->
                    val active = (mins == 0 && ttsState.sleepTimerRemainingSec == 0) ||
                        (mins > 0 && ttsState.sleepTimerRemainingSec in ((mins - 1) * 60 + 1)..(mins * 60))
                    FilterChip(
                        selected = active,
                        onClick = { onSetSleepTimer(mins) },
                        label = { Text(if (mins == 0) "Off" else "${mins}m") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrightGold,
                            selectedLabelColor = TempleMaroonDark,
                            labelColor = SoftIvory
                        )
                    )
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}
