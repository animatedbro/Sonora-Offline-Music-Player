package com.sonora.player.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sonora.player.data.preferences.AppSkin

val LocalAppSkin = staticCompositionLocalOf { AppSkin.DEFAULT }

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

// 1. Liquid Glass Pop
private val LiquidGlassDark = darkColorScheme(
    primary = Color(0xFF6FFFE9),
    onPrimary = Color(0xFF07131E),
    primaryContainer = Color(0x4D2A3866),
    onPrimaryContainer = Color(0xFFF0F6FF),
    secondary = Color(0xFFB892FF),
    onSecondary = Color(0xFF120B24),
    secondaryContainer = Color(0x4D362B5E),
    onSecondaryContainer = Color(0xFFF3ECFF),
    tertiary = Color(0xFFFF7EB6),
    background = Color(0xFF0A0F1F),
    onBackground = Color(0xFFF2F6FF),
    surface = Color(0xB3141C33),
    onSurface = Color(0xFFF2F6FF),
    surfaceVariant = Color(0x991E2949),
    onSurfaceVariant = Color(0xFFB5C4E8),
    outline = Color(0x6688B4FF),
    error = Color(0xFFFF6B8B)
)

private val LiquidGlassLight = lightColorScheme(
    primary = Color(0xFF00B4D8),
    onPrimary = Color.White,
    primaryContainer = Color(0xCCE0F7FF),
    onPrimaryContainer = Color(0xFF092338),
    secondary = Color(0xFF8338EC),
    onSecondary = Color.White,
    secondaryContainer = Color(0xCCF0E4FF),
    onSecondaryContainer = Color(0xFF230B47),
    tertiary = Color(0xFFFF4D97),
    background = Color(0xFFF1F6FF),
    onBackground = Color(0xFF101828),
    surface = Color(0xCCFFFFFF),
    onSurface = Color(0xFF101828),
    surfaceVariant = Color(0xB3E4EEFF),
    onSurfaceVariant = Color(0xFF475467),
    outline = Color(0x8090B8FF),
    error = Color(0xFFE11D48)
)

// 2. Phantom Kinetic (Stark Black, Crimson & Acid Yellow)
private val PhantomDark = darkColorScheme(
    primary = Color(0xFFFF1E42),
    onPrimary = Color(0xFFFAFAFA),
    primaryContainer = Color(0xFF2B060D),
    onPrimaryContainer = Color(0xFFFAFAFA),
    secondary = Color(0xFFF6FF00),
    onSecondary = Color(0xFF08080A),
    secondaryContainer = Color(0xFF1F1F26),
    onSecondaryContainer = Color(0xFFF6FF00),
    tertiary = Color(0xFF00F0FF),
    background = Color(0xFF08080A),
    onBackground = Color(0xFFFAFAFA),
    surface = Color(0xFF111115),
    onSurface = Color(0xFFFAFAFA),
    surfaceVariant = Color(0xFF1C1C22),
    onSurfaceVariant = Color(0xFFB8B8C2),
    outline = Color(0xFFFF1E42),
    error = Color(0xFFFF1E42)
)

private val PhantomLight = lightColorScheme(
    primary = Color(0xFFE10028),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF0A0A0D),
    onPrimaryContainer = Color(0xFFFAFAFA),
    secondary = Color(0xFFFFD600),
    onSecondary = Color(0xFF08080A),
    secondaryContainer = Color(0xFFFFF3B0),
    onSecondaryContainer = Color(0xFF08080A),
    tertiary = Color(0xFF08080A),
    background = Color(0xFFFAFAFA),
    onBackground = Color(0xFF08080A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF08080A),
    surfaceVariant = Color(0xFFECECEF),
    onSurfaceVariant = Color(0xFF3E3E46),
    outline = Color(0xFF08080A),
    error = Color(0xFFE10028)
)

// 3. Tactile Hi-Fi (Braun / Cassette Hardware Deck)
private val TactileDark = darkColorScheme(
    primary = Color(0xFFFF5500),
    onPrimary = Color(0xFF141517),
    primaryContainer = Color(0xFF2D231C),
    onPrimaryContainer = Color(0xFFFFB000),
    secondary = Color(0xFF2CE59B),
    onSecondary = Color(0xFF0D1D16),
    secondaryContainer = Color(0xFF23252A),
    onSecondaryContainer = Color(0xFFE6E3DC),
    tertiary = Color(0xFFFFB000),
    background = Color(0xFF16171A),
    onBackground = Color(0xFFEAE6DC),
    surface = Color(0xFF1F2125),
    onSurface = Color(0xFFEAE6DC),
    surfaceVariant = Color(0xFF2A2D33),
    onSurfaceVariant = Color(0xFFA7A49C),
    outline = Color(0xFF454954),
    error = Color(0xFFFF4433)
)

private val TactileLight = lightColorScheme(
    primary = Color(0xFFFF5500),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCD7CB),
    onPrimaryContainer = Color(0xFF1B1C1E),
    secondary = Color(0xFF008F6B),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0DDD4),
    onSecondaryContainer = Color(0xFF1B1C1E),
    tertiary = Color(0xFFD98200),
    background = Color(0xFFEAE6DC),
    onBackground = Color(0xFF1B1C1E),
    surface = Color(0xFFF3F0E8),
    onSurface = Color(0xFF1B1C1E),
    surfaceVariant = Color(0xFFDED9CE),
    onSurfaceVariant = Color(0xFF5A5852),
    outline = Color(0xFFB5B0A4),
    error = Color(0xFFD62828)
)

// 4. Y2K Chrome & Aero (Glossy Aqua & Brushed Silver)
private val Y2kDark = darkColorScheme(
    primary = Color(0xFF00D4FF),
    onPrimary = Color(0xFF041827),
    primaryContainer = Color(0xFF0E3454),
    onPrimaryContainer = Color(0xFFE6F8FF),
    secondary = Color(0xFF6BFF9E),
    onSecondary = Color(0xFF042214),
    secondaryContainer = Color(0xFF163D5C),
    onSecondaryContainer = Color(0xFFE6F8FF),
    tertiary = Color(0xFFD0D9E2),
    background = Color(0xFF07192B),
    onBackground = Color(0xFFEAF7FF),
    surface = Color(0xFF0E263E),
    onSurface = Color(0xFFEAF7FF),
    surfaceVariant = Color(0xFF173654),
    onSurfaceVariant = Color(0xFF9AC5E3),
    outline = Color(0xFF7FD8FF),
    error = Color(0xFFFF5C8A)
)

private val Y2kLight = lightColorScheme(
    primary = Color(0xFF008CFF),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFC9EEFF),
    onPrimaryContainer = Color(0xFF05243D),
    secondary = Color(0xFF00C896),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD6FFF1),
    onSecondaryContainer = Color(0xFF052B21),
    tertiary = Color(0xFF8FA3B8),
    background = Color(0xFFE7F6FF),
    onBackground = Color(0xFF092238),
    surface = Color(0xFFF5FBFF),
    onSurface = Color(0xFF092238),
    surfaceVariant = Color(0xFFD8ECF8),
    onSurfaceVariant = Color(0xFF3E5E7A),
    outline = Color(0xFF8AC4E8),
    error = Color(0xFFE11D48)
)

// 5. Swiss Vinyl Monograph (Archival Paper & Gallery Ink)
private val SwissDark = darkColorScheme(
    primary = Color(0xFFE8482E),
    onPrimary = Color(0xFFFAF8F4),
    primaryContainer = Color(0xFF1D1D1F),
    onPrimaryContainer = Color(0xFFFAF8F4),
    secondary = Color(0xFFD6D1C7),
    onSecondary = Color(0xFF111111),
    secondaryContainer = Color(0xFF1F1F22),
    onSecondaryContainer = Color(0xFFFAF8F4),
    tertiary = Color(0xFF9A958C),
    background = Color(0xFF111111),
    onBackground = Color(0xFFF5F2EA),
    surface = Color(0xFF161618),
    onSurface = Color(0xFFF5F2EA),
    surfaceVariant = Color(0xFF202022),
    onSurfaceVariant = Color(0xFFA6A198),
    outline = Color(0xFF333336),
    error = Color(0xFFE8482E)
)

private val SwissLight = lightColorScheme(
    primary = Color(0xFFD9381E),
    onPrimary = Color(0xFFF7F4ED),
    primaryContainer = Color(0xFFECE8DF),
    onPrimaryContainer = Color(0xFF111111),
    secondary = Color(0xFF111111),
    onSecondary = Color(0xFFF7F4ED),
    secondaryContainer = Color(0xFFEAE5DB),
    onSecondaryContainer = Color(0xFF111111),
    tertiary = Color(0xFF6E6A63),
    background = Color(0xFFF7F4ED),
    onBackground = Color(0xFF111111),
    surface = Color(0xFFFDFBF6),
    onSurface = Color(0xFF111111),
    surfaceVariant = Color(0xFFEFECE3),
    onSurfaceVariant = Color(0xFF5C5852),
    outline = Color(0xFFD1CCC0),
    error = Color(0xFFD9381E)
)

@Composable
fun SonoraTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    appColorScheme: AppColorScheme = AppColorScheme.DEFAULT,
    appFontStyle: AppFontStyle = AppFontStyle.EDITORIAL_SERIF,
    appSkin: AppSkin = AppSkin.DEFAULT,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }
    val colors = when (appSkin) {
        AppSkin.LIQUID_GLASS_POP -> if (useDark) LiquidGlassDark else LiquidGlassLight
        AppSkin.PHANTOM_KINETIC -> if (useDark) PhantomDark else PhantomLight
        AppSkin.TACTILE_HIFI -> if (useDark) TactileDark else TactileLight
        AppSkin.Y2K_CHROME_AERO -> if (useDark) Y2kDark else Y2kLight
        AppSkin.SWISS_MONOGRAPH -> if (useDark) SwissDark else SwissLight
        AppSkin.DEFAULT -> when (appColorScheme) {
            AppColorScheme.DEFAULT -> if (useDark) DarkColorScheme else LightColorScheme
            AppColorScheme.BUBBLY_ART_POP -> if (useDark) BubblyPopDarkColorScheme else BubblyPopLightColorScheme
            AppColorScheme.PERSONA_5_ROYAL -> if (useDark) P5RoyalDarkColorScheme else P5RoyalLightColorScheme
        }
    }

    val typography = when (appSkin) {
        AppSkin.TACTILE_HIFI -> SonoraTypography.copy(
            displayLarge = SonoraTypography.displayLarge.copy(fontFamily = FontFamily.Monospace, letterSpacing = (-1).sp),
            displayMedium = SonoraTypography.displayMedium.copy(fontFamily = FontFamily.Monospace),
            headlineLarge = SonoraTypography.headlineLarge.copy(fontFamily = FontFamily.Monospace),
            headlineMedium = SonoraTypography.headlineMedium.copy(fontFamily = FontFamily.Monospace),
            titleLarge = SonoraTypography.titleLarge.copy(fontFamily = FontFamily.Monospace),
            labelLarge = SonoraTypography.labelLarge.copy(fontFamily = FontFamily.Monospace, letterSpacing = 0.8.sp),
            labelSmall = SonoraTypography.labelSmall.copy(fontFamily = FontFamily.Monospace, letterSpacing = 0.8.sp)
        )
        AppSkin.SWISS_MONOGRAPH -> SonoraTypography.copy(
            displayLarge = SonoraTypography.displayLarge.copy(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Normal),
            displayMedium = SonoraTypography.displayMedium.copy(fontFamily = FontFamily.Serif),
            headlineLarge = SonoraTypography.headlineLarge.copy(fontFamily = FontFamily.Serif),
            labelLarge = SonoraTypography.labelLarge.copy(fontFamily = FontFamily.SansSerif, letterSpacing = 1.2.sp),
            labelSmall = SonoraTypography.labelSmall.copy(fontFamily = FontFamily.SansSerif, letterSpacing = 1.4.sp)
        )
        AppSkin.LIQUID_GLASS_POP, AppSkin.PHANTOM_KINETIC, AppSkin.Y2K_CHROME_AERO -> SonoraTypography.copy(
            displayLarge = SonoraTypography.displayLarge.copy(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.ExtraBold),
            displayMedium = SonoraTypography.displayMedium.copy(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold),
            headlineLarge = SonoraTypography.headlineLarge.copy(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold),
            headlineMedium = SonoraTypography.headlineMedium.copy(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold)
        )
        AppSkin.DEFAULT -> if (appFontStyle == AppFontStyle.MODERN_SANS) {
            SonoraTypography.copy(
                displayLarge = SonoraTypography.displayLarge.copy(fontFamily = FontFamily.SansSerif),
                displayMedium = SonoraTypography.displayMedium.copy(fontFamily = FontFamily.SansSerif),
                headlineLarge = SonoraTypography.headlineLarge.copy(fontFamily = FontFamily.SansSerif),
                headlineMedium = SonoraTypography.headlineMedium.copy(fontFamily = FontFamily.SansSerif)
            )
        } else SonoraTypography
    }

    val shapes = when (appSkin) {
        AppSkin.SWISS_MONOGRAPH -> Shapes(
            extraSmall = RoundedCornerShape(0.dp),
            small = RoundedCornerShape(0.dp),
            medium = RoundedCornerShape(2.dp),
            large = RoundedCornerShape(2.dp),
            extraLarge = RoundedCornerShape(4.dp)
        )
        AppSkin.PHANTOM_KINETIC, AppSkin.TACTILE_HIFI -> Shapes(
            extraSmall = RoundedCornerShape(2.dp),
            small = RoundedCornerShape(4.dp),
            medium = RoundedCornerShape(6.dp),
            large = RoundedCornerShape(8.dp),
            extraLarge = RoundedCornerShape(10.dp)
        )
        AppSkin.LIQUID_GLASS_POP, AppSkin.Y2K_CHROME_AERO -> Shapes(
            extraSmall = RoundedCornerShape(12.dp),
            small = RoundedCornerShape(16.dp),
            medium = RoundedCornerShape(24.dp),
            large = RoundedCornerShape(28.dp),
            extraLarge = RoundedCornerShape(36.dp)
        )
        AppSkin.DEFAULT -> SonoraShapes
    }

    CompositionLocalProvider(LocalAppSkin provides appSkin) {
        MaterialTheme(
            colorScheme = colors,
            typography = typography,
            shapes = shapes,
            content = content
        )
    }
}
