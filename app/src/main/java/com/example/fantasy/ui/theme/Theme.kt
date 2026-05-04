package com.example.fantasy.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

enum class AppThemeMode {
    Light,
    Dark
}

@Immutable
data class FantasyUiColors(
    val background: Color,
    val content: Color,
    val accent: Color,
    val secondaryAccent: Color,
    val card: Color,
    val cardBorder: Color,
    val highlightCard: Color,
    val highlightBorder: Color,
    val overlaySubtle: Color,
    val overlayMedium: Color,
    val overlayStrong: Color,
    val labelBackground: Color,
    val stadiumOverlay: Color
)

private val DarkFantasyUiColors = FantasyUiColors(
    background = FieldBackgroundDark,
    content = FieldContent,
    accent = NeonLime,
    secondaryAccent = VibrantEmerald,
    card = SurfaceCard,
    cardBorder = OverlayWhite12,
    highlightCard = SurfaceHighlight,
    highlightBorder = SurfaceHighlightBorder,
    overlaySubtle = OverlayWhite05,
    overlayMedium = OverlayWhite12,
    overlayStrong = OverlayWhite24,
    labelBackground = PlayerLabelBackground,
    stadiumOverlay = StadiumOverlay
)

private val LightFantasyUiColors = FantasyUiColors(
    background = LightBackground,
    content = LightOnSurface,
    accent = ForestGreen,
    secondaryAccent = VibrantEmerald,
    card = LightSurface,
    cardBorder = LightSurfaceBorder,
    highlightCard = LightHighlightSurface,
    highlightBorder = LightHighlightBorder,
    overlaySubtle = OverlayBlack04,
    overlayMedium = OverlayBlack10,
    overlayStrong = OverlayBlack18,
    labelBackground = Color(0xCCFFFFFF),
    stadiumOverlay = OverlayBlack14
)

private val LocalFantasyUiColors = staticCompositionLocalOf { DarkFantasyUiColors }

object FantasyThemeExtras {
    val colors: FantasyUiColors
        @Composable get() = LocalFantasyUiColors.current
}

private val DarkColorScheme = darkColorScheme(
    primary = NeonLime,
    secondary = VibrantEmerald,
    tertiary = VibrantEmerald,
    background = FieldBackgroundDark,
    surface = FieldBackgroundDark,
    onPrimary = FieldBackgroundDark,
    onSecondary = FieldContent,
    onBackground = FieldContent,
    onSurface = FieldContent
)

private val LightColorScheme = lightColorScheme(
    primary = ForestGreen,
    secondary = VibrantEmerald,
    tertiary = VibrantEmerald,
    background = LightBackground,
    surface = LightSurface,
    onPrimary = FieldContent,
    onSecondary = FieldContent,
    onBackground = LightOnSurface,
    onSurface = LightOnSurface
)

@Composable
fun FantasyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val uiColors = if (darkTheme) DarkFantasyUiColors else LightFantasyUiColors

    CompositionLocalProvider(LocalFantasyUiColors provides uiColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
