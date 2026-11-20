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
fun SplashScreen(onFinished: () -> Unit) {
    var showDiya by remember { mutableStateOf(false) }
    var showLogo by remember { mutableStateOf(false) }
    var showSubtitle by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(220L)
        showDiya = true
        delay(420L)
        showLogo = true
        delay(420L)
        showSubtitle = true
        delay(1650L)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TempleMaroonDark)
            .clickable(onClick = onFinished)
            .testTag("splash_screen")
    ) {
        // 1. Majestic Temple Gopuram Background
        Image(
            painter = painterResource(R.drawable.img_splash_temple_1795150293439),
            contentDescription = "దివ్య ఆలయ గోపురం",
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
                enter = fadeIn(tween(550)) + scaleIn(tween(550), initialScale = 0.7f)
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
                enter = fadeIn(tween(600)) + slideInVertically(tween(600)) { it / 3 }
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(
                        painter = painterResource(R.drawable.img_app_icon_foreground_1795150291640),
                        contentDescription = "దివ్య కథలు లోగో",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                    )
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "దివ్య కథలు",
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
                enter = fadeIn(tween(600))
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "తెలుగు భక్తి కథలు",
                        style = MaterialTheme.typography.headlineMedium,
                        color = SoftIvory,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "రామాయణం • భాగవతం • హనుమాన్ చరిత్ర • పంచాంగం",
                        style = MaterialTheme.typography.bodySmall,
                        color = SaffronGlow,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            Text(
                text = "శుభం భవతు • కొనసాగడానికి తాకండి",
                style = MaterialTheme.typography.labelSmall,
                color = SoftIvory.copy(alpha = 0.72f)
            )
        }
    }
}
