package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

enum class ThemeMode { SYSTEM, LIGHT, DARK }
enum class AppLanguage { ARABIC, ENGLISH }

private val LightOceanColorScheme = lightColorScheme(
    primary = OceanPrimary,
    onPrimary = Color.White,
    primaryContainer = OceanMist,
    onPrimaryContainer = OceanDeep,
    secondary = GoldAccent,
    onSecondary = Color.White,
    secondaryContainer = GoldContainerLight,
    onSecondaryContainer = Color(0xFF5C4510),
    tertiary = OceanBright,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD9F3F8),
    onTertiaryContainer = OceanDeep,
    background = OceanSurfaceLight,
    onBackground = TextPrimaryLight,
    surface = OceanCardLight,
    onSurface = TextPrimaryLight,
    surfaceVariant = OceanMistSoft,
    onSurfaceVariant = TextSecondaryLight,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = OceanSurfaceLight,
    surfaceContainer = OceanMistSoft,
    surfaceContainerHigh = OceanMist,
    surfaceContainerHighest = Color(0xFFD6ECF2),
    outline = OceanBorderLight,
    outlineVariant = Color(0xFFE1EFF4),
    error = CoralError,
    onError = Color.White,
    errorContainer = CoralSoft,
    onErrorContainer = Color(0xFF6B1B1F)
)

private val DarkOceanColorScheme = darkColorScheme(
    primary = OceanCyan,
    onPrimary = OceanNightBg,
    primaryContainer = OceanNightElevated,
    onPrimaryContainer = OceanMist,
    secondary = GoldSoft,
    onSecondary = Color(0xFF2B210B),
    secondaryContainer = GoldContainerDark,
    onSecondaryContainer = GoldSoft,
    tertiary = Color(0xFF47C1D6),
    onTertiary = OceanNightBg,
    tertiaryContainer = Color(0xFF0E3C4F),
    onTertiaryContainer = Color(0xFFCCF4FA),
    background = OceanNightBg,
    onBackground = OceanNightText,
    surface = OceanNightSurface,
    onSurface = OceanNightText,
    surfaceVariant = OceanNightCard,
    onSurfaceVariant = OceanNightTextMuted,
    surfaceContainerLowest = Color(0xFF041017),
    surfaceContainerLow = OceanNightSurface,
    surfaceContainer = OceanNightCard,
    surfaceContainerHigh = OceanNightElevated,
    surfaceContainerHighest = Color(0xFF1D485F),
    outline = OceanNightBorder,
    outlineVariant = Color(0xFF143547),
    error = Color(0xFFF28B8F),
    onError = Color(0xFF4E0E12),
    errorContainer = Color(0xFF5D1F23),
    onErrorContainer = Color(0xFFFFDADF)
)

val WijhahShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun WijhahTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    language: AppLanguage = AppLanguage.ARABIC,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = if (darkTheme) DarkOceanColorScheme else LightOceanColorScheme
    val layoutDirection = if (language == AppLanguage.ARABIC) LayoutDirection.Rtl else LayoutDirection.Ltr

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = WijhahTypography,
            shapes = WijhahShapes,
            content = content
        )
    }
}
