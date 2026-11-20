package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class DevotionalExtendedColors(
    val templeGold: Color,
    val goldBorder: Color,
    val saffronGlow: Color,
    val deepMaroon: Color,
    val softParchment: Color,
    val onBannerText: Color,
    val cardHighlight: Color
)

val LocalDevotionalColors = staticCompositionLocalOf {
    DevotionalExtendedColors(
        templeGold = TempleGold,
        goldBorder = HairlineGold,
        saffronGlow = SaffronGlow,
        deepMaroon = DeepMaroon,
        softParchment = ParchmentCream,
        onBannerText = SoftIvory,
        cardHighlight = GoldContainer
    )
}

private val LightDevotionalColorScheme = lightColorScheme(
    primary = DeepMaroon,
    onPrimary = SoftIvory,
    primaryContainer = SaffronSoft,
    onPrimaryContainer = TempleMaroonDark,
    secondary = SaffronOrange,
    onSecondary = SoftIvory,
    secondaryContainer = GoldContainer,
    onSecondaryContainer = SandalwoodBrown,
    tertiary = AntiqueGold,
    onTertiary = SoftIvory,
    tertiaryContainer = ParchmentCream,
    onTertiaryContainer = SandalwoodBrown,
    background = WarmCream,
    onBackground = SandalwoodBrown,
    surface = SoftIvory,
    onSurface = SandalwoodBrown,
    surfaceVariant = ParchmentCream,
    onSurfaceVariant = WarmBrown,
    outline = HairlineGold,
    outlineVariant = Color(0xFFEDD9B0),
    error = Color(0xFFB3261E),
    onError = SoftIvory
)

private val DarkDevotionalColorScheme = darkColorScheme(
    primary = BrightGold,
    onPrimary = TempleMaroonDark,
    primaryContainer = DeepMaroon,
    onPrimaryContainer = GoldContainer,
    secondary = SaffronGlow,
    onSecondary = NightSanctumBg,
    secondaryContainer = Color(0xFF4A2412),
    onSecondaryContainer = SaffronSoft,
    tertiary = TempleGold,
    onTertiary = NightSanctumBg,
    tertiaryContainer = NightElevatedSurface,
    onTertiaryContainer = NightIvoryText,
    background = NightSanctumBg,
    onBackground = NightIvoryText,
    surface = NightCardSurface,
    onSurface = NightIvoryText,
    surfaceVariant = NightElevatedSurface,
    onSurfaceVariant = NightMutedText,
    outline = NightGoldBorder,
    outlineVariant = Color(0xFF4A351E),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410)
)

private val DevotionalShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun DivyaKathaluTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkDevotionalColorScheme else LightDevotionalColorScheme
    val extendedColors = if (darkTheme) {
        DevotionalExtendedColors(
            templeGold = BrightGold,
            goldBorder = NightGoldBorder,
            saffronGlow = SaffronGlow,
            deepMaroon = RoyalBurgundy,
            softParchment = NightElevatedSurface,
            onBannerText = SoftIvory,
            cardHighlight = Color(0xFF3E2614)
        )
    } else {
        DevotionalExtendedColors(
            templeGold = TempleGold,
            goldBorder = HairlineGold,
            saffronGlow = SaffronGlow,
            deepMaroon = DeepMaroon,
            softParchment = ParchmentCream,
            onBannerText = SoftIvory,
            cardHighlight = GoldContainer
        )
    }

    CompositionLocalProvider(LocalDevotionalColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = DevotionalShapes,
            content = content
        )
    }
}
