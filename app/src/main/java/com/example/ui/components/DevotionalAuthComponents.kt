package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.AuthGoldOutline
import com.example.ui.theme.AuthMutedInk
import com.example.ui.theme.AuthSaffron
import com.example.ui.theme.AuthSoftWhite
import com.example.ui.theme.AuthTempleGold
import com.example.ui.theme.AuthWarmIvory
import com.example.ui.theme.DivineIndigo
import com.example.ui.theme.DivineIndigoDeep
import com.example.ui.theme.DivineIndigoLight
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Full-bleed atmospheric Indian temple sunrise background with rotating mandala,
 * soft divine light rays, and slowly ascending golden stardust particles.
 */
@Composable
fun DevotionalBackground(modifier: Modifier = Modifier) {
    val infinite = rememberInfiniteTransition(label = "devotional_bg")
    val mandalaAngleState = infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 52_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "mandala_rotation"
    )
    val particlePhaseState = infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "golden_particles"
    )
    val rayPulseState = infinite.animateFloat(
        initialValue = 0.08f,
        targetValue = 0.22f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3_800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "divine_rays"
    )
    val bgScrimBrush = remember {
        Brush.verticalGradient(
            colorStops = arrayOf(
                0.0f to DivineIndigoDeep.copy(alpha = 0.86f),
                0.28f to DivineIndigo.copy(alpha = 0.68f),
                0.52f to DivineIndigo.copy(alpha = 0.56f),
                0.78f to DivineIndigoDeep.copy(alpha = 0.88f),
                1.0f to DivineIndigoDeep.copy(alpha = 0.96f)
            )
        )
    }

    Box(modifier = modifier.fillMaxSize()) {
        // 1. Temple sunrise sacred artwork
        Image(
            painter = painterResource(R.drawable.img_auth_temple_sunrise_1795263713107),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // 2. Deep Divine Indigo atmospheric gradient scrim preserving warm horizon glow
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(bgScrimBrush)
        )

        // 3. Animated sacred mandala, soft divine rays & floating golden particles (draw-phase only)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val mandalaAngle = mandalaAngleState.value
            val particlePhase = particlePhaseState.value
            val rayPulse = rayPulseState.value
            val center = Offset(size.width * 0.5f, size.height * 0.19f)
            val maxRadius = size.minDimension * 0.44f

            // Soft divine sun-glow & light rays behind the top emblem
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        AuthTempleGold.copy(alpha = rayPulse * 1.4f),
                        AuthSaffron.copy(alpha = rayPulse * 0.65f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = maxRadius * 1.35f
                ),
                radius = maxRadius * 1.35f,
                center = center
            )

            // Rotating delicate sacred lotus mandala rings
            rotate(degrees = mandalaAngle, pivot = center) {
                val petalCount = 12
                val ringStroke = Stroke(width = 1.2.dp.toPx())
                drawCircle(
                    color = AuthTempleGold.copy(alpha = 0.16f),
                    radius = maxRadius * 0.62f,
                    center = center,
                    style = ringStroke
                )
                drawCircle(
                    color = AuthTempleGold.copy(alpha = 0.10f),
                    radius = maxRadius * 0.92f,
                    center = center,
                    style = ringStroke
                )
                for (i in 0 until petalCount) {
                    val angleRad = (i * (360.0 / petalCount)) * PI / 180.0
                    val innerPt = Offset(
                        center.x + (maxRadius * 0.46f * cos(angleRad)).toFloat(),
                        center.y + (maxRadius * 0.46f * sin(angleRad)).toFloat()
                    )
                    val outerPt = Offset(
                        center.x + (maxRadius * 0.98f * cos(angleRad)).toFloat(),
                        center.y + (maxRadius * 0.98f * sin(angleRad)).toFloat()
                    )
                    drawLine(
                        color = AuthTempleGold.copy(alpha = 0.14f),
                        start = innerPt,
                        end = outerPt,
                        strokeWidth = 1.dp.toPx()
                    )
                    drawCircle(
                        color = AuthTempleGold.copy(alpha = 0.22f),
                        radius = 2.6.dp.toPx(),
                        center = outerPt
                    )
                }
            }

            // Floating golden particles drifting slowly upward
            val particleSeeds = 18
            for (i in 0 until particleSeeds) {
                val baseX = ((i * 73 + 19) % 100) / 100f
                val speedMul = 0.65f + (i % 4) * 0.22f
                val progress = (particlePhase * speedMul + i * 0.13f) % 1f
                val yPos = size.height * (1.05f - progress * 1.1f)
                val xSway = sin(progress * 2f * PI + i).toFloat() * 14.dp.toPx()
                val xPos = size.width * baseX + xSway
                val alpha = (sin(progress * PI).toFloat().coerceIn(0f, 1f)) * (0.35f + (i % 3) * 0.18f)
                val radius = (1.6f + (i % 3) * 1.1f).dp.toPx()

                drawCircle(
                    color = if (i % 2 == 0) AuthTempleGold.copy(alpha = alpha) else AuthSaffron.copy(alpha = alpha),
                    radius = radius,
                    center = Offset(xPos, yPos)
                )
            }
        }
    }
}

/**
 * Floating translucent lotus petals with gentle drift and subtle rotation.
 */
@Composable
fun LotusAnimation(modifier: Modifier = Modifier) {
    val infinite = rememberInfiniteTransition(label = "lotus_petals")
    val driftState = infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 19_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "petal_drift"
    )
    val petalPath = remember { Path() }

    Canvas(modifier = modifier.fillMaxSize()) {
        val drift = driftState.value
        val petalCount = 7
        for (i in 0 until petalCount) {
            val seedX = ((i * 37 + 11) % 90 + 5) / 100f
            val progress = (drift + i * 0.145f) % 1f
            val x = size.width * seedX + sin((progress * 2.5 * PI + i * 1.3)).toFloat() * 24.dp.toPx()
            val y = size.height * (0.98f - progress * 0.96f)
            val rot = (progress * 90f + i * 48f) % 360f
            val alpha = sin(progress * PI).toFloat().coerceIn(0f, 1f) * 0.34f
            val petalW = (10f + (i % 3) * 3f).dp.toPx()
            val petalH = petalW * 1.75f

            rotate(degrees = rot, pivot = Offset(x, y)) {
                petalPath.reset()
                petalPath.moveTo(x, y - petalH * 0.5f)
                petalPath.cubicTo(
                    x + petalW * 0.85f, y - petalH * 0.15f,
                    x + petalW * 0.65f, y + petalH * 0.42f,
                    x, y + petalH * 0.5f
                )
                petalPath.cubicTo(
                    x - petalW * 0.65f, y + petalH * 0.42f,
                    x - petalW * 0.85f, y - petalH * 0.15f,
                    x, y - petalH * 0.5f
                )
                petalPath.close()
                drawPath(
                    path = petalPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            AuthWarmIvory.copy(alpha = alpha),
                            AuthTempleGold.copy(alpha = alpha * 0.8f),
                            AuthSaffron.copy(alpha = alpha * 0.45f)
                        ),
                        startY = y - petalH * 0.5f,
                        endY = y + petalH * 0.5f
                    )
                )
            }
        }
    }
}

/**
 * Glowing Diya inside a Blooming Lotus illustration with flickering flame light
 * and softly pulsing golden aura.
 */
@Composable
fun DiyaAnimation(
    size: Dp = 112.dp,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "diya_flame")
    val auraScaleState = infinite.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2_400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "diya_aura_scale"
    )
    val flameFlickerState = infinite.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 520, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "diya_flame_flicker"
    )
    val swayXState = infinite.animateFloat(
        initialValue = -1.8f,
        targetValue = 1.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "diya_flame_sway"
    )

    Box(
        modifier = modifier
            .size(size + 28.dp)
            .testTag("diya_animation_emblem"),
        contentAlignment = Alignment.Center
    ) {
        // Outer softly pulsing golden aura (draw-phase read)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val auraScale = auraScaleState.value
            val flameFlicker = flameFlickerState.value
            val c = Offset(this.size.width / 2f, this.size.height / 2f)
            val rad = (this.size.minDimension / 2f) * auraScale
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        AuthTempleGold.copy(alpha = 0.42f * flameFlicker),
                        AuthSaffron.copy(alpha = 0.18f),
                        Color.Transparent
                    ),
                    center = c,
                    radius = rad
                ),
                radius = rad,
                center = c
            )
        }

        // Sacred lotus & diya artwork medallion
        Surface(
            shape = CircleShape,
            color = DivineIndigo,
            border = BorderStroke(2.dp, AuthTempleGold),
            shadowElevation = 10.dp,
            modifier = Modifier.size(size)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(R.drawable.img_auth_lotus_diya_1795263709239),
                    contentDescription = "Glowing Sacred Diya in Lotus",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                // Subtle natural flame flicker glow directly above the diya wick
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val swayX = swayXState.value
                    val flameFlicker = flameFlickerState.value
                    val wickCenter = Offset(
                        x = this.size.width * 0.5f + swayX.dp.toPx(),
                        y = this.size.height * 0.42f
                    )
                    val flameRadius = this.size.minDimension * 0.28f * (0.9f + 0.15f * flameFlicker)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                AuthWarmIvory.copy(alpha = 0.36f * flameFlicker),
                                AuthSaffron.copy(alpha = 0.24f * flameFlicker),
                                Color.Transparent
                            ),
                            center = wickCenter,
                            radius = flameRadius
                        ),
                        radius = flameRadius,
                        center = wickCenter
                    )
                }
            }
        }
    }
}

/**
 * Glowing open sacred storybook emblem for the Registration screen.
 */
@Composable
fun SacredStorybookEmblem(
    size: Dp = 104.dp,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "storybook_glow")
    val glowPulseState = infinite.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2_600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "storybook_pulse"
    )

    Box(
        modifier = modifier
            .size(size + 24.dp)
            .testTag("storybook_animation_emblem"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val glowPulse = glowPulseState.value
            val c = Offset(this.size.width / 2f, this.size.height / 2f)
            val rad = (this.size.minDimension / 2f) * glowPulse
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        AuthTempleGold.copy(alpha = 0.40f),
                        AuthSaffron.copy(alpha = 0.16f),
                        Color.Transparent
                    ),
                    center = c,
                    radius = rad
                ),
                radius = rad,
                center = c
            )
        }

        Surface(
            shape = CircleShape,
            color = DivineIndigo,
            border = BorderStroke(2.dp, AuthTempleGold),
            shadowElevation = 10.dp,
            modifier = Modifier.size(size)
        ) {
            Image(
                painter = painterResource(R.drawable.img_auth_sacred_storybook_1795263772298),
                contentDescription = "Glowing Sacred Storybook",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

/**
 * Reusable devotional authentication layout wrapper with temple sunrise backdrop,
 * floating lotus petals, app logo badge, hero illustration, language switcher,
 * keyboard-aware smooth scrolling, and an animated rounded Warm Ivory card.
 */
@Composable
fun AuthLayout(
    title: String,
    subtitle: String,
    isTelugu: Boolean,
    showBackButton: Boolean,
    onBack: () -> Unit,
    onToggleLanguage: () -> Unit,
    screenTestTag: String,
    heroEmblem: @Composable () -> Unit,
    bottomFooter: @Composable ColumnScope.() -> Unit,
    cardContent: @Composable ColumnScope.() -> Unit
) {
    var cardVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        cardVisible = true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DivineIndigoDeep)
            .testTag(screenTestTag)
    ) {
        DevotionalBackground()
        LotusAnimation()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Row: Optional Back Button + Divya Kathalu App Logo Pill + Language Switcher
            Row(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (showBackButton) {
                    Surface(
                        shape = CircleShape,
                        color = DivineIndigo.copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, AuthTempleGold.copy(alpha = 0.55f)),
                        modifier = Modifier.size(44.dp)
                    ) {
                        IconButton(onClick = onBack, modifier = Modifier.size(44.dp)) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = if (isTelugu) "వెనుకకు" else "Back",
                                tint = AuthTempleGold
                            )
                        }
                    }
                } else {
                    // Compact Divya Kathalu Brand Logo Pill
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = DivineIndigo.copy(alpha = 0.75f),
                        border = BorderStroke(1.dp, AuthTempleGold.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 6.dp, end = 12.dp, top = 5.dp, bottom = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Image(
                                painter = painterResource(R.drawable.img_app_icon_foreground_1795150291640),
                                contentDescription = "Divya Kathalu Logo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                            )
                            Text(
                                text = if (isTelugu) "దివ్య కథలు" else "Divya Kathalu",
                                style = MaterialTheme.typography.labelMedium,
                                color = AuthWarmIvory,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                // Language Toggle Pill (English <-> Telugu, persists across restart & logout)
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = DivineIndigo.copy(alpha = 0.80f),
                    border = BorderStroke(1.dp, AuthTempleGold.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .clickable(onClick = onToggleLanguage)
                        .testTag("auth_language_toggle")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Language,
                            contentDescription = "Switch Language",
                            tint = AuthTempleGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (isTelugu) "English" else "తెలుగు",
                            style = MaterialTheme.typography.labelMedium,
                            color = AuthTempleGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            // Animated Hero Illustration (Diya or Sacred Storybook)
            heroEmblem()

            Spacer(Modifier.height(4.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = AuthWarmIvory,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = AuthTempleGold.copy(alpha = 0.95f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp)
            )

            Spacer(Modifier.height(18.dp))

            // Animated Devotional Form Card
            AnimatedVisibility(
                visible = cardVisible,
                enter = fadeIn(tween(420)) + slideInVertically(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessLow
                    ),
                    initialOffsetY = { it / 7 }
                )
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = AuthWarmIvory.copy(alpha = 0.97f),
                    border = BorderStroke(1.3.dp, AuthTempleGold.copy(alpha = 0.65f)),
                    shadowElevation = 14.dp,
                    modifier = Modifier
                        .widthIn(max = 520.dp)
                        .fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 22.dp),
                        content = cardContent
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            Column(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                content = bottomFooter
            )

            Spacer(Modifier.height(14.dp))
        }
    }
}

/**
 * Reusable staggered-entrance devotional text input field.
 */
@Composable
fun AuthInput(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String = "",
    leadingIcon: ImageVector,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    enabled: Boolean = true,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onTogglePasswordVisibility: (() -> Unit)? = null,
    passwordToggleTestTag: String? = null,
    staggerIndex: Int = 0,
    testTag: String,
    modifier: Modifier = Modifier
) {
    var visible by remember { mutableStateOf(staggerIndex == 0) }
    LaunchedEffect(Unit) {
        if (staggerIndex > 0) {
            delay((staggerIndex * 32L).coerceAtMost(160L))
        }
        visible = true
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(220)) + slideInVertically(tween(220)) { 12 }
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            label = { Text(label) },
            placeholder = if (placeholder.isNotBlank()) {
                { Text(placeholder, color = AuthMutedInk.copy(alpha = 0.65f)) }
            } else null,
            leadingIcon = {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = DivineIndigo
                )
            },
            trailingIcon = if (isPassword && onTogglePasswordVisibility != null) {
                {
                    IconButton(
                        onClick = onTogglePasswordVisibility,
                        modifier = Modifier
                            .size(48.dp)
                            .then(if (passwordToggleTestTag != null) Modifier.testTag(passwordToggleTestTag) else Modifier)
                    ) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = if (passwordVisible) "Hide password" else "Show password",
                            tint = AuthMutedInk
                        )
                    }
                }
            } else null,
            visualTransformation = if (isPassword && !passwordVisible) {
                PasswordVisualTransformation()
            } else {
                VisualTransformation.None
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardType,
                imeAction = imeAction
            ),
            keyboardActions = keyboardActions,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = DivineIndigo,
                unfocusedBorderColor = AuthGoldOutline,
                focusedLabelColor = DivineIndigo,
                unfocusedLabelColor = AuthMutedInk,
                focusedContainerColor = AuthSoftWhite,
                unfocusedContainerColor = AuthSoftWhite,
                cursorColor = AuthSaffron,
                focusedTextColor = DivineIndigoDeep,
                unfocusedTextColor = DivineIndigoDeep
            ),
            modifier = modifier
                .fillMaxWidth()
                .testTag(testTag)
        )
    }
}

/**
 * Premium Deep Divine Indigo primary CTA with Temple Gold border,
 * continuous subtle golden shimmer sweep, press scale feedback,
 * loading spinner, and animated success checkmark state.
 */
@Composable
fun AuthShimmerPrimaryButton(
    text: String,
    isLoading: Boolean,
    isSuccess: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scaleState = animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.97f else 1.0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "cta_press_scale"
    )
    val infinite = rememberInfiniteTransition(label = "cta_shimmer")
    val shimmerOffsetState = infinite.animateFloat(
        initialValue = -0.4f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2_800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_sweep"
    )

    val containerBrush = remember(isSuccess) {
        if (isSuccess) {
            Brush.horizontalGradient(listOf(Color(0xFF1B5E20), Color(0xFF2E7D32)))
        } else {
            Brush.horizontalGradient(listOf(DivineIndigo, DivineIndigoLight, DivineIndigo))
        }
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.4.dp, AuthTempleGold),
        shadowElevation = if (isPressed) 2.dp else 6.dp,
        color = Color.Transparent,
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .graphicsLayer {
                val s = scaleState.value
                scaleX = s
                scaleY = s
            }
            .clip(RoundedCornerShape(16.dp))
            .background(containerBrush)
            .clickable(
                enabled = enabled && !isLoading && !isSuccess,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .testTag(testTag)
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            // Subtle golden shimmer sweep across the button (draw-phase read)
            if (!isLoading && !isSuccess) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val startX = size.width * shimmerOffsetState.value
                    val bandW = size.width * 0.28f
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                AuthTempleGold.copy(alpha = 0.20f),
                                AuthWarmIvory.copy(alpha = 0.14f),
                                Color.Transparent
                            ),
                            start = Offset(startX - bandW, 0f),
                            end = Offset(startX + bandW, size.height)
                        )
                    )
                }
            }

            when {
                isLoading -> AuthLoadingAnimation(size = 26.dp, ringColor = AuthTempleGold)
                isSuccess -> Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Success",
                        tint = AuthWarmIvory,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = text,
                        style = MaterialTheme.typography.titleMedium,
                        color = AuthWarmIvory,
                        fontWeight = FontWeight.Bold
                    )
                }
                else -> Text(
                    text = text,
                    style = MaterialTheme.typography.titleMedium,
                    color = AuthWarmIvory,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/**
 * Official-styled "Continue with Google" button on Soft White surface
 * with crisp 4-color Google "G" emblem and real loading state.
 */
@Composable
fun GoogleLoginButton(
    text: String,
    isLoading: Boolean,
    enabled: Boolean = true,
    onClick: () -> Unit,
    testTag: String = "login_google_button",
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scaleState = animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.98f else 1.0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "google_btn_scale"
    )

    OutlinedButton(
        onClick = onClick,
        enabled = enabled && !isLoading,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.2.dp, Color(0xFFDADCE0)),
        colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
            containerColor = AuthSoftWhite,
            contentColor = Color(0xFF1F1F1F),
            disabledContainerColor = AuthSoftWhite.copy(alpha = 0.72f)
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .graphicsLayer {
                val s = scaleState.value
                scaleX = s
                scaleY = s
            }
            .testTag(testTag)
    ) {
        if (isLoading) {
            AuthLoadingAnimation(size = 22.dp, ringColor = DivineIndigo)
        } else {
            GoogleColorLogo(modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.titleSmall,
                color = Color(0xFF1F1F1F),
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

/**
 * Clean vector-drawn 4-color Google "G" mark.
 */
@Composable
private fun GoogleColorLogo(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val strokeW = size.minDimension * 0.21f
        val inset = strokeW / 2f
        val arcSize = Size(size.width - strokeW, size.height - strokeW)
        val topLeft = Offset(inset, inset)
        val stroke = Stroke(width = strokeW, cap = StrokeCap.Butt)

        // Red top-left arc
        drawArc(
            color = Color(0xFFEA4335),
            startAngle = 210f,
            sweepAngle = 115f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = stroke
        )
        // Yellow left arc
        drawArc(
            color = Color(0xFFFBBC05),
            startAngle = 140f,
            sweepAngle = 72f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = stroke
        )
        // Green bottom arc
        drawArc(
            color = Color(0xFF34A853),
            startAngle = 42f,
            sweepAngle = 100f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = stroke
        )
        // Blue right-bottom arc
        drawArc(
            color = Color(0xFF4285F4),
            startAngle = -10f,
            sweepAngle = 55f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = stroke
        )
        // Blue horizontal bar of the G
        val centerY = size.height / 2f
        drawLine(
            color = Color(0xFF4285F4),
            start = Offset(size.width * 0.50f, centerY),
            end = Offset(size.width - inset * 0.35f, centerY),
            strokeWidth = strokeW,
            cap = StrokeCap.Butt
        )
    }
}

/**
 * Dual-ring golden lotus loading spinner for authentication and session restore.
 */
@Composable
fun AuthLoadingAnimation(
    size: Dp = 36.dp,
    ringColor: Color = AuthTempleGold,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "auth_loader")
    val outerAngleState = infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1_100, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "outer_spin"
    )
    val innerAngleState = infinite.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1_650, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "inner_spin"
    )

    Canvas(modifier = modifier.size(size)) {
        val strokeOuter = (this.size.minDimension * 0.11f).coerceAtLeast(2.dp.toPx())
        val strokeInner = (this.size.minDimension * 0.08f).coerceAtLeast(1.5.dp.toPx())

        rotate(outerAngleState.value) {
            drawArc(
                color = ringColor,
                startAngle = 0f,
                sweepAngle = 240f,
                useCenter = false,
                style = Stroke(width = strokeOuter, cap = StrokeCap.Round)
            )
        }
        val pad = this.size.minDimension * 0.22f
        rotate(innerAngleState.value) {
            drawArc(
                color = AuthSaffron.copy(alpha = 0.85f),
                startAngle = 45f,
                sweepAngle = 190f,
                useCenter = false,
                topLeft = Offset(pad, pad),
                size = Size(this.size.width - pad * 2f, this.size.height - pad * 2f),
                style = Stroke(width = strokeInner, cap = StrokeCap.Round)
            )
        }
    }
}

/**
 * Animated validation error and success status banners for auth forms.
 */
@Composable
fun AuthStatusBannerAnimated(
    errorText: String?,
    successText: String?
) {
    AnimatedVisibility(
        visible = !errorText.isNullOrBlank(),
        enter = expandVertically(tween(260)) + fadeIn(tween(260)),
        exit = shrinkVertically(tween(200)) + fadeOut(tween(180))
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFFFFEBEE),
            border = BorderStroke(1.dp, Color(0xFFD32F2F)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
                .testTag("auth_error_banner")
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = Color(0xFFC62828))
                Text(
                    text = errorText.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFB71C1C),
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }

    AnimatedVisibility(
        visible = !successText.isNullOrBlank(),
        enter = expandVertically(tween(260)) + fadeIn(tween(260)),
        exit = shrinkVertically(tween(200)) + fadeOut(tween(180))
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFFE8F5E9),
            border = BorderStroke(1.dp, Color(0xFF2E7D32)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
                .testTag("auth_success_banner")
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF2E7D32))
                Text(
                    text = successText.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF1B5E20),
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
