package com.sonora.player.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

enum class ThemeMode {
    SYSTEM, DARK, LIGHT
}

private val DarkColorScheme = darkColorScheme(
    primary = CoralAccent,
    onPrimary = InkBlack,
    primaryContainer = InkSurfaceElevated,
    onPrimaryContainer = InkTextPrimary,
    secondary = LavenderSecondary,
    onSecondary = InkBlack,
    secondaryContainer = InkSurfaceElevated,
    onSecondaryContainer = InkTextPrimary,
    tertiary = SageSuccess,
    background = InkBlack,
    onBackground = InkTextPrimary,
    surface = InkSurface,
    onSurface = InkTextPrimary,
    surfaceVariant = InkSurfaceElevated,
    onSurfaceVariant = InkTextSecondary,
    outline = InkOutline,
    error = RoseError
)

private val LightColorScheme = lightColorScheme(
    primary = CoralMuted,
    onPrimary = PaperSurface,
    primaryContainer = PaperSurfaceElevated,
    onPrimaryContainer = PaperTextPrimary,
    secondary = LavenderMuted,
    onSecondary = PaperSurface,
    secondaryContainer = PaperSurfaceElevated,
    onSecondaryContainer = PaperTextPrimary,
    tertiary = SageSuccess,
    background = PaperWhite,
    onBackground = PaperTextPrimary,
    surface = PaperSurface,
    onSurface = PaperTextPrimary,
    surfaceVariant = PaperSurfaceElevated,
    onSurfaceVariant = PaperTextSecondary,
    outline = PaperOutline,
    error = RoseError
)

@Composable
fun SonoraTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }
    MaterialTheme(
        colorScheme = if (useDark) DarkColorScheme else LightColorScheme,
        typography = SonoraTypography,
        shapes = SonoraShapes,
        content = content
    )
}
