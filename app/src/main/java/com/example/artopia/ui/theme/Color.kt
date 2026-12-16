package com.example.artopia.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Primary Gold Palette
val GoldPrimary = Color(0xFFD6A638)
val GoldLight = Color(0xFFEBC15E)
val GoldDark = Color(0xFF9E7016)
val GoldContainerLight = Color(0xFFFCE9C2)
val GoldContainerDark = Color(0xFF42320E)

// Dark Theme Surface & Text Palette
val DarkBackground = Color(0xFF14100C)
val DarkSurface = Color(0xFF1C1713)
val DarkSurfaceVariant = Color(0xFF28211A)
val DarkTextPrimary = Color(0xFFFFF8EA)
val DarkTextSubtle = Color(0xFFA89C8E)
val DarkOutline = Color(0xFF594D3F)

// Light Theme Surface & Text Palette
val LightBackground = Color(0xFFF7F2E8)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFEFE8DA)
val LightTextPrimary = Color(0xFF1E1914)
val LightTextSubtle = Color(0xFF6E655B)
val LightOutline = Color(0xFFBDAE9C)

@Immutable
data class ArtopiaColors(
    val brandGold: Color,
    val brandGoldLight: Color,
    val brandGoldDark: Color,
    val goldenButtonGradient: List<Color>,
    val splashBackground: Color,
    val onboardingBackground: Color,
    val textPrimary: Color,
    val textSubtle: Color,
    val overlayGradientStops: List<Pair<Float, Color>>
)

val LocalArtopiaColors = staticCompositionLocalOf {
    ArtopiaColors(
        brandGold = GoldPrimary,
        brandGoldLight = GoldLight,
        brandGoldDark = GoldDark,
        goldenButtonGradient = listOf(GoldLight, GoldDark),
        splashBackground = DarkBackground,
        onboardingBackground = LightBackground,
        textPrimary = DarkTextPrimary,
        textSubtle = DarkTextSubtle,
        overlayGradientStops = listOf(0.0f to Color.Transparent, 1.0f to Color.Black)
    )
}
