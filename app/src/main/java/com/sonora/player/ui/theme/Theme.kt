package com.sonora.player.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

enum class ThemeMode {
    SYSTEM, DARK, LIGHT
}

enum class AppColorScheme(val label: String) {
    DEFAULT("Default"),
    PERSONA_5_ROYAL("Persona 5 Royal")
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

private val P5RoyalDarkColorScheme = darkColorScheme(
    primary = P5CrimsonBright,
    onPrimary = P5White,
    primaryContainer = P5Crimson,
    onPrimaryContainer = P5White,
    secondary = P5Gold,
    onSecondary = P5Black,
    secondaryContainer = P5SurfaceElevated,
    onSecondaryContainer = P5White,
    tertiary = P5White,
    background = P5Black,
    onBackground = P5White,
    surface = P5Surface,
    onSurface = P5White,
    surfaceVariant = P5SurfaceElevated,
    onSurfaceVariant = P5Gray,
    outline = P5Crimson,
    error = P5CrimsonBright
)

private val P5RoyalLightColorScheme = lightColorScheme(
    primary = P5Crimson,
    onPrimary = P5White,
    primaryContainer = P5Black,
    onPrimaryContainer = P5White,
    secondary = P5Gold,
    onSecondary = P5Black,
    secondaryContainer = PaperSurfaceElevated,
    onSecondaryContainer = P5Black,
    tertiary = P5Black,
    background = P5White,
    onBackground = P5Black,
    surface = PaperSurface,
    onSurface = P5Black,
    surfaceVariant = PaperSurfaceElevated,
    onSurfaceVariant = PaperTextSecondary,
    outline = P5Crimson,
    error = P5Crimson
)

@Composable
fun SonoraTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    appColorScheme: AppColorScheme = AppColorScheme.DEFAULT,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }
    val colors = when (appColorScheme) {
        AppColorScheme.DEFAULT -> if (useDark) DarkColorScheme else LightColorScheme
        AppColorScheme.PERSONA_5_ROYAL -> if (useDark) P5RoyalDarkColorScheme else P5RoyalLightColorScheme
    }
    MaterialTheme(
        colorScheme = colors,
        typography = SonoraTypography,
        shapes = SonoraShapes,
        content = content
    )
}
