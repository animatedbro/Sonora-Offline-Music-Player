package com.sonora.player.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily

enum class ThemeMode {
    SYSTEM, DARK, LIGHT
}

enum class AppColorScheme(val label: String) {
    DEFAULT("Default"),
    BUBBLY_ART_POP("Bubbly Art Pop"),
    PERSONA_5_ROYAL("Persona 5 Royal")
}

enum class AppFontStyle(val label: String) {
    EDITORIAL_SERIF("Editorial Serif"),
    MODERN_SANS("Modern Sans")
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

private val BubblyPopDarkColorScheme = darkColorScheme(
    primary = BubblyPink,
    onPrimary = BubblyPlum,
    primaryContainer = BubblySurfaceElevated,
    onPrimaryContainer = BubblyWhite,
    secondary = BubblyMint,
    onSecondary = BubblyPlum,
    secondaryContainer = BubblySurfaceElevated,
    onSecondaryContainer = BubblyWhite,
    tertiary = BubblyTangerine,
    background = BubblyPlum,
    onBackground = BubblyWhite,
    surface = BubblySurface,
    onSurface = BubblyWhite,
    surfaceVariant = BubblySurfaceElevated,
    onSurfaceVariant = Color(0xFFCBBEE6),
    outline = BubblyPink,
    error = RoseError
)

private val BubblyPopLightColorScheme = lightColorScheme(
    primary = BubblyPinkMuted,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE5EF),
    onPrimaryContainer = PaperTextPrimary,
    secondary = BubblyMintMuted,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0FAF4),
    onSecondaryContainer = PaperTextPrimary,
    tertiary = BubblyTangerine,
    background = BubblyWhite,
    onBackground = PaperTextPrimary,
    surface = Color.White,
    onSurface = PaperTextPrimary,
    surfaceVariant = Color(0xFFF6ECF2),
    onSurfaceVariant = PaperTextSecondary,
    outline = BubblyPinkMuted,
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
    appFontStyle: AppFontStyle = AppFontStyle.EDITORIAL_SERIF,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }
    val colors = when (appColorScheme) {
        AppColorScheme.DEFAULT -> if (useDark) DarkColorScheme else LightColorScheme
        AppColorScheme.BUBBLY_ART_POP -> if (useDark) BubblyPopDarkColorScheme else BubblyPopLightColorScheme
        AppColorScheme.PERSONA_5_ROYAL -> if (useDark) P5RoyalDarkColorScheme else P5RoyalLightColorScheme
    }
    MaterialTheme(
        colorScheme = colors,
        typography = if (appFontStyle == AppFontStyle.MODERN_SANS) {
            SonoraTypography.copy(
                displayLarge = SonoraTypography.displayLarge.copy(fontFamily = FontFamily.SansSerif),
                displayMedium = SonoraTypography.displayMedium.copy(fontFamily = FontFamily.SansSerif),
                headlineLarge = SonoraTypography.headlineLarge.copy(fontFamily = FontFamily.SansSerif),
                headlineMedium = SonoraTypography.headlineMedium.copy(fontFamily = FontFamily.SansSerif)
            )
        } else SonoraTypography,
        shapes = SonoraShapes,
        content = content
    )
}
