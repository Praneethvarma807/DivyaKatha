package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.AnimatedDiyaFlame
import com.example.ui.components.DivineParticlesOverlay
import com.example.ui.theme.BrightGold
import com.example.ui.theme.SaffronGlow
import com.example.ui.theme.SoftIvory
import com.example.ui.theme.TempleMaroonDark
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    isTelugu: Boolean = false,
    isAuthRestoring: Boolean = false,
    onFinished: () -> Unit
) {
    var showDiya by remember { mutableStateOf(false) }
    var showLogo by remember { mutableStateOf(false) }
    var showSubtitle by remember { mutableStateOf(false) }
    var minDelayElapsed by remember { mutableStateOf(false) }
    var finishedSent by remember { mutableStateOf(false) }

    fun finishOnce() {
        if (!finishedSent) {
            finishedSent = true
            onFinished()
        }
    }

    LaunchedEffect(Unit) {
        delay(80L)
        showDiya = true
        delay(220L)
        showLogo = true
        delay(220L)
        showSubtitle = true
        delay(680L)
        minDelayElapsed = true
    }

    LaunchedEffect(minDelayElapsed, isAuthRestoring) {
        if (minDelayElapsed && !isAuthRestoring) {
            finishOnce()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TempleMaroonDark)
            .clickable(enabled = !isAuthRestoring, onClick = { finishOnce() })
            .testTag("splash_screen")
    ) {
        // 1. Majestic Temple Gopuram Background
        Image(
            painter = painterResource(R.drawable.img_splash_temple_1795150293439),
            contentDescription = if (isTelugu) "దివ్య ఆలయ గోపురం" else "Sacred Temple Gopuram",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Warm devotional gradient veil
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            TempleMaroonDark.copy(alpha = 0.55f),
                            TempleMaroonDark.copy(alpha = 0.35f),
                            TempleMaroonDark.copy(alpha = 0.88f)
                        )
                    )
                )
        )

        // 2. Floating Golden Particles & Marigold Petals
        DivineParticlesOverlay(modifier = Modifier.fillMaxSize())

        // 3. Staggered Diya, Logo & Subtitle Sequence
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp, vertical = 48.dp)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(Modifier.weight(1f))

            AnimatedVisibility(
                visible = showDiya,
                enter = fadeIn(tween(380)) + scaleIn(tween(380), initialScale = 0.78f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Surface(
                        shape = CircleShape,
                        color = BrightGold.copy(alpha = 0.16f),
                        modifier = Modifier.size(136.dp)
                    ) {}
                    AnimatedDiyaFlame(modifier = Modifier.size(116.dp))
                }
            }

            Spacer(Modifier.height(22.dp))

            AnimatedVisibility(
                visible = showLogo,
                enter = fadeIn(tween(420)) + slideInVertically(tween(420)) { it / 4 }
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(
                        painter = painterResource(R.drawable.img_app_icon_foreground_1795150291640),
                        contentDescription = if (isTelugu) "దివ్య కథలు లోగో" else "Divya Kathalu Logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                    )
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = if (isTelugu) "దివ్య కథలు" else "Divya Kathalu",
                        style = MaterialTheme.typography.displayLarge,
                        color = BrightGold,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            AnimatedVisibility(
                visible = showSubtitle,
                enter = fadeIn(tween(420))
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (isTelugu) "తెలుగు భక్తి కథలు" else "Sacred Devotional Stories",
                        style = MaterialTheme.typography.headlineMedium,
                        color = SoftIvory,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = if (isTelugu) {
                            "రామాయణం • భాగవతం • హనుమాన్ చరిత్ర • పంచాంగం"
                        } else {
                            "Ramayanam • Bhagavatam • Hanuman Charitra • Songs"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = SaffronGlow,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            Text(
                text = if (isTelugu) "శుభం భవతు • కొనసాగడానికి తాకండి" else "Subham Bhavatu • Tap to continue",
                style = MaterialTheme.typography.labelSmall,
                color = SoftIvory.copy(alpha = 0.72f)
            )
        }
    }
}
