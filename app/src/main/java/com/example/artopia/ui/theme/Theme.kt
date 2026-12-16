package com.example.artopia.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.view.WindowCompat
import com.example.artopia.core.preferences.AppLanguage
import com.example.artopia.core.preferences.AppTheme
import java.util.Locale

private val DarkColorScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = Color(0xFF241A06),
    primaryContainer = GoldContainerDark,
    onPrimaryContainer = GoldLight,
    secondary = GoldLight,
    onSecondary = Color(0xFF1C1713),
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSubtle,
    outline = DarkOutline
)

private val LightColorScheme = lightColorScheme(
    primary = GoldPrimary,
    onPrimary = Color.White,
    primaryContainer = GoldContainerLight,
    onPrimaryContainer = GoldDark,
    secondary = GoldDark,
    onSecondary = Color.White,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSubtle,
    outline = LightOutline
)

private val DarkCustomColors = ArtopiaColors(
    brandGold = GoldPrimary,
    brandGoldLight = GoldLight,
    brandGoldDark = GoldDark,
    goldenButtonGradient = listOf(GoldLight, GoldDark),
    splashBackground = DarkBackground,
    onboardingBackground = DarkBackground,
    textPrimary = DarkTextPrimary,
    textSubtle = DarkTextSubtle,
    overlayGradientStops = listOf(
        0.0f to Color.Black.copy(alpha = 0.10f),
        0.50f to Color.Transparent,
        0.80f to DarkBackground.copy(alpha = 0.5f),
        1.0f to DarkBackground.copy(alpha = 0.8f)
    )
)

private val LightCustomColors = ArtopiaColors(
    brandGold = GoldPrimary,
    brandGoldLight = GoldLight,
    brandGoldDark = GoldDark,
    goldenButtonGradient = listOf(Color(0xFFE4B445), Color(0xFFA5771F)),
    splashBackground = DarkBackground,
    onboardingBackground = LightBackground,
    textPrimary = LightTextPrimary,
    textSubtle = LightTextSubtle,
    overlayGradientStops = listOf(
        0.0f to Color.Black.copy(alpha = 0.10f),
        0.50f to Color.Transparent,
        0.80f to DarkBackground.copy(alpha = 0.5f),
        1.0f to DarkBackground.copy(alpha = 0.8f)
    )
)

val MaterialTheme.artopiaColors: ArtopiaColors
    @Composable
    @ReadOnlyComposable
    get() = LocalArtopiaColors.current

@Composable
fun ArtopiaTheme(
    appTheme: AppTheme = AppTheme.SYSTEM,
    appLanguage: AppLanguage = AppLanguage.SYSTEM,
    content: @Composable () -> Unit
) {
    val isDark = when (appTheme) {
        AppTheme.SYSTEM -> isSystemInDarkTheme()
        AppTheme.LIGHT -> false
        AppTheme.DARK -> true
    }

    val colorScheme = if (isDark) DarkColorScheme else LightColorScheme
    val customColors = if (isDark) DarkCustomColors else LightCustomColors

    val isArabic = when (appLanguage) {
        AppLanguage.SYSTEM -> Locale.getDefault().language == "ar"
        AppLanguage.ARABIC -> true
        AppLanguage.ENGLISH -> false
    }

    val layoutDirection = if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr

    val context = LocalContext.current
    SideEffect {
        if (context is Activity) {
            val window = context.window
            window.statusBarColor = Color.Transparent.toArgb()
            window.navigationBarColor = Color.Transparent.toArgb()
            val insetsController = WindowCompat.getInsetsController(window, window.decorView)
            insetsController.isAppearanceLightStatusBars = !isDark
            insetsController.isAppearanceLightNavigationBars = !isDark
        }
    }

    CompositionLocalProvider(
        LocalArtopiaColors provides customColors,
        LocalLayoutDirection provides layoutDirection
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
