package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import kotlin.math.sin

@Composable
internal fun TempleMoment(hour: Int, telugu: Boolean, enter: () -> Unit) {
    val period = when (hour) {
        in 4..11 -> 0
        in 12..16 -> 1
        in 17..20 -> 2
        else -> 3
    }
    val greeting = if (telugu) listOf("శుభోదయం", "శుభ మధ్యాహ్నం", "శుభ సాయంత్రం", "శుభ రాత్రి")
        else listOf("Good morning", "Good afternoon", "Good evening", "Good night")
    val prayer = if (telugu) listOf("శ్రీరామ జయం", "ఓం నమో నారాయణాయ", "ఓం నమః శివాయ", "హరి స్మరణ")
        else listOf("Sri Rama Jayam", "Om Namo Narayanaya", "Om Namah Shivaya", "Hari Smarana")
    val tint = listOf(Color(0x35FFB653), Color(0x30FFD683), Color(0x70B7351C), Color(0xAE151242))[period]
    val shape = RoundedCornerShape(22.dp)
    Box(Modifier.fillMaxWidth().clip(shape).border(1.dp, Color(0x80F6CD80), shape)
        .clickable(role = Role.Button, onClick = enter)) {
        Image(painterResource(R.drawable.img_auth_temple_sunrise_1795263713107), null,
            Modifier.matchParentSize(), contentScale = ContentScale.Crop)
        Box(Modifier.matchParentSize().background(tint).background(Brush.horizontalGradient(
            listOf(Color(0xF42C0C19), Color(0xB53A1019), Color(0x2522080B)))))
        Box(Modifier.matchParentSize().background(Brush.verticalGradient(
            listOf(Color.Transparent, Color(0x88240815)))))
        Lamp(Modifier.align(Alignment.BottomEnd).padding(end = 4.dp).width(100.dp).height(154.dp))
        Column(Modifier.padding(start = 18.dp, top = 21.dp, bottom = 20.dp, end = 94.dp)) {
            Text(greeting[period], color = Color(0xFFFFDB97), style = MaterialTheme.typography.titleMedium)
            Text(prayer[period], color = Color.White, fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(18.dp))
            Text(if (telugu) "నా భక్తి ఆవరణం  ›" else "Bhakti Courtyard  ›",
                color = Color(0xFF501722), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold,
                modifier = Modifier.background(Color(0xFFFFDC92), RoundedCornerShape(18.dp))
                    .padding(horizontal = 13.dp, vertical = 9.dp))
        }
    }
}

@Composable
private fun Lamp(modifier: Modifier) {
    // Read animation state only while drawing. Compose respects the system duration scale.
    val cycle = rememberInfiniteTransition(label = "Temple light")
    val phase by cycle.animateFloat(0f, 6.2831855f, infiniteRepeatable(tween(7200, easing = LinearEasing)), label = "Flame")
    Canvas(modifier) {
        val angle = phase
        val wind = sin(angle * 3) * 2.6f + sin(angle * 7)
        val glow = 0.92f + 0.08f * sin(angle * 5)
        withTransform({ scale(size.width / 100f, size.height / 154f, Offset.Zero) }) {
            val center = Offset(50f, 86f)
            drawCircle(Brush.radialGradient(listOf(Color(0xDDFFBA39), Color.Transparent),
                center, 49f * glow), 49f, center)
            repeat(7) { i ->
                val t = (angle / 6.2831855f + i * 0.143f) % 1f
                val x = 50f + sin(i * 4.3f + angle) * (14 + 28 * t)
                drawCircle(Color(0xFFFFE3A4).copy(alpha = sin(t * 3.14159f) * 0.8f),
                    1.15f, Offset(x, 90 - t * 84))
            }
            val brass = Brush.horizontalGradient(listOf(Color(0xFF91340C), Color(0xFFFFCC66),
                Color(0xFFFFE59F), Color(0xFFA44113)), 14f, 86f)
            drawRoundRect(brass, Offset(44f, 111f), Size(12f, 17f), CornerRadius(4f))
            drawOval(brass, Offset(25f, 124f), Size(50f, 9f))
            drawPath(Path().apply {
                moveTo(12f, 99f)
                cubicTo(23f, 126f, 77f, 126f, 88f, 99f)
                close()
            }, brass)
            drawOval(Color(0xFFFFDE89), Offset(12f, 94f), Size(76f, 11f))
            drawOval(Color(0xFF7A2B12), Offset(17f, 96f), Size(66f, 7f))
            drawPath(Path().apply {
                moveTo(50f + wind, 99f - 41f * glow)
                cubicTo(49f, 71f, 26f, 98f, 50f, 100f)
                cubicTo(69f, 99f, 54f + wind, 76f, 50f + wind, 99f - 41f * glow)
            }, Brush.verticalGradient(listOf(Color(0xFFFF7B21), Color(0xFFFFE466)), 58f, 100f))
            drawOval(Color(0xFFFFFBE1), Offset(45f, 80f), Size(10f, 19f))
        }
    }
}
