package com.example.ui.theme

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

enum class AppThemeMode(val key: String) {
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromKey(key: String?): AppThemeMode =
            entries.firstOrNull { it.key == key } ?: LIGHT
    }
}

enum class AppAccentColor(val key: String) {
    PINK("pink"),
    AMBER("amber"),
    BLACK("black");

    companion object {
        fun fromKey(key: String?): AppAccentColor =
            entries.firstOrNull { it.key == key } ?: PINK
    }
}

@Immutable
data class TryOneExtendedColors(
    val isDark: Boolean,
    val accent: Color,
    val onAccent: Color,
    val canvasBackground: Color,
    val cardBackground: Color,
    val cardElevated: Color,
    val blushSurface: Color,
    val borderSubtle: Color,
    val mutedText: Color,
    val upcomingCellBackground: Color,
    val missedCellBackground: Color,
    val accentTint: Color,
    val navBarBackground: Color,
    val amberBadge: Color = TryOneAmber,
    val onAmberBadge: Color = TryOneBlack
)

val LocalTryOneColors = staticCompositionLocalOf {
    TryOneExtendedColors(
        isDark = false,
        accent = TryOnePink,
        onAccent = TryOneWhite,
        canvasBackground = TryOneSoftCanvas,
        cardBackground = TryOneWhite,
        cardElevated = TryOneWhite,
        blushSurface = TryOneBlush,
        borderSubtle = TryOneLightBorder,
        mutedText = TryOneLightMutedText,
        upcomingCellBackground = TryOneWhite,
        missedCellBackground = TryOneWhite,
        accentTint = TryOneBlush,
        navBarBackground = TryOneWhite
    )
}

private val TryOneShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

@Composable
fun TryOneTheme(
    themeMode: AppThemeMode = AppThemeMode.LIGHT,
    accentColor: AppAccentColor = AppAccentColor.PINK,
    fontFamily: AppFontFamily = AppFontFamily.POPPINS,
    fontScale: Float = 1.0f,
    content: @Composable () -> Unit
) {
    val isDark = themeMode == AppThemeMode.DARK

    val (accent, onAccent, accentTint) = when (accentColor) {
        AppAccentColor.PINK -> Triple(
            TryOnePink,
            TryOneWhite,
            if (isDark) TryOneDarkPinkTint else TryOneBlush
        )
        AppAccentColor.AMBER -> Triple(
            TryOneAmber,
            TryOneBlack,
            if (isDark) TryOneDarkAmberTint else Color(0xFFFFF6E3)
        )
        AppAccentColor.BLACK -> if (isDark) {
            Triple(TryOneWhite, TryOneBlack, TryOneDarkSurfaceElevated)
        } else {
            Triple(TryOneBlack, TryOneWhite, Color(0xFFEEECEE))
        }
    }

    val canvas = if (isDark) TryOneDarkCanvas else TryOneSoftCanvas
    val card = if (isDark) TryOneDarkSurface else TryOneWhite

    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = accent,
            onPrimary = onAccent,
            secondary = TryOneAmber,
            onSecondary = TryOneBlack,
            background = canvas,
            onBackground = TryOneWhite,
            surface = card,
            onSurface = TryOneWhite,
            surfaceVariant = TryOneDarkSurfaceElevated,
            onSurfaceVariant = TryOneDarkMutedText,
            outline = TryOneDarkBorder,
            error = TryOnePink,
            onError = TryOneWhite
        )
    } else {
        lightColorScheme(
            primary = accent,
            onPrimary = onAccent,
            secondary = TryOneAmber,
            onSecondary = TryOneBlack,
            background = canvas,
            onBackground = TryOneBlack,
            surface = card,
            onSurface = TryOneBlack,
            surfaceVariant = TryOneBlush,
            onSurfaceVariant = TryOneLightMutedText,
            outline = TryOneLightBorder,
            error = TryOnePink,
            onError = TryOneWhite
        )
    }

    val extendedColors = TryOneExtendedColors(
        isDark = isDark,
        accent = accent,
        onAccent = onAccent,
        canvasBackground = canvas,
        cardBackground = card,
        cardElevated = if (isDark) TryOneDarkSurfaceElevated else TryOneWhite,
        blushSurface = if (isDark) TryOneDarkPinkTint else TryOneBlush,
        borderSubtle = if (isDark) TryOneDarkBorder else TryOneLightBorder,
        mutedText = if (isDark) TryOneDarkMutedText else TryOneLightMutedText,
        upcomingCellBackground = if (isDark) TryOneDarkSurfaceElevated else TryOneWhite,
        missedCellBackground = if (isDark) TryOneDarkSurfaceElevated else TryOneWhite,
        accentTint = accentTint,
        navBarBackground = if (isDark) TryOneDarkSurface else TryOneWhite
    )

    val typography = buildTryOneTypography(
        fontFamily = fontFamily.toComposeFontFamily(),
        scale = fontScale
    )

    CompositionLocalProvider(LocalTryOneColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = TryOneShapes,
            content = content
        )
    }
}

object TryOneThemeDefaults {
    val colors: TryOneExtendedColors
        @Composable get() = LocalTryOneColors.current
}
