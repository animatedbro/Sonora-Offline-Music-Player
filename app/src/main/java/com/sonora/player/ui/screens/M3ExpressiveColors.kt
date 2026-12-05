package com.sonora.player.ui.screens

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.core.graphics.ColorUtils
import androidx.palette.graphics.Palette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.abs

@Immutable
data class M3ExpressiveColorScheme(
    val seed: Color,
    val surface: Color,
    val surfaceContainerLow: Color,
    val surfaceContainer: Color,
    val surfaceContainerHigh: Color,
    val surfaceContainerHighest: Color,
    val onSurface: Color,
    val onSurfaceVariant: Color,
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val secondary: Color,
    val onSecondary: Color,
    val secondaryContainer: Color,
    val onSecondaryContainer: Color,
    val tertiary: Color,
    val onTertiary: Color,
    val tertiaryContainer: Color,
    val onTertiaryContainer: Color,
    val outline: Color,
    val outlineVariant: Color
) {
    fun toMaterialColorScheme(isDark: Boolean): ColorScheme = if (isDark) {
        darkColorScheme(
            primary = primary,
            onPrimary = onPrimary,
            primaryContainer = primaryContainer,
            onPrimaryContainer = onPrimaryContainer,
            secondary = secondary,
            onSecondary = onSecondary,
            secondaryContainer = secondaryContainer,
            onSecondaryContainer = onSecondaryContainer,
            tertiary = tertiary,
            onTertiary = onTertiary,
            tertiaryContainer = tertiaryContainer,
            onTertiaryContainer = onTertiaryContainer,
            background = surface,
            onBackground = onSurface,
            surface = surface,
            onSurface = onSurface,
            surfaceVariant = surfaceContainerHigh,
            onSurfaceVariant = onSurfaceVariant,
            surfaceContainerLow = surfaceContainerLow,
            surfaceContainer = surfaceContainer,
            surfaceContainerHigh = surfaceContainerHigh,
            surfaceContainerHighest = surfaceContainerHighest,
            outline = outline,
            outlineVariant = outlineVariant
        )
    } else {
        lightColorScheme(
            primary = primary,
            onPrimary = onPrimary,
            primaryContainer = primaryContainer,
            onPrimaryContainer = onPrimaryContainer,
            secondary = secondary,
            onSecondary = onSecondary,
            secondaryContainer = secondaryContainer,
            onSecondaryContainer = onSecondaryContainer,
            tertiary = tertiary,
            onTertiary = onTertiary,
            tertiaryContainer = tertiaryContainer,
            onTertiaryContainer = onTertiaryContainer,
            background = surface,
            onBackground = onSurface,
            surface = surface,
            onSurface = onSurface,
            surfaceVariant = surfaceContainerHigh,
            onSurfaceVariant = onSurfaceVariant,
            surfaceContainerLow = surfaceContainerLow,
            surfaceContainer = surfaceContainer,
            surfaceContainerHigh = surfaceContainerHigh,
            surfaceContainerHighest = surfaceContainerHighest,
            outline = outline,
            outlineVariant = outlineVariant
        )
    }
}

private val FallbackSeeds = intArrayOf(
    0xFF6750A4.toInt(),
    0xFF006A6A.toInt(),
    0xFF984061.toInt(),
    0xFF386A20.toInt(),
    0xFF0061A4.toInt(),
    0xFF8E4D00.toInt()
)

fun fallbackSeedForSong(songId: Long): Int {
    val idx = (abs(songId) % FallbackSeeds.size).toInt()
    return FallbackSeeds[idx]
}

@Composable
fun rememberM3ExpressiveColors(
    artUri: String?,
    songId: Long,
    isDark: Boolean,
    reduceMotion: Boolean
): M3ExpressiveColorScheme {
    val context = LocalContext.current
    val fallbackSeed = remember(songId) { fallbackSeedForSong(songId) }
    var seedArgb by remember(artUri, songId) { mutableIntStateOf(fallbackSeed) }

    LaunchedEffect(artUri, songId) {
        seedArgb = if (artUri.isNullOrBlank()) {
            fallbackSeed
        } else {
            extractExpressiveSeed(context, artUri, fallbackSeed)
        }
    }

    val target = remember(seedArgb, isDark) {
        buildTonalSchemeFromSeed(seedArgb, isDark)
    }

    val animDuration = if (reduceMotion) 0 else 500
    val colorSpec = remember(animDuration) { tween<Color>(durationMillis = animDuration) }

    val surface by animateColorAsState(target.surface, colorSpec, label = "m3e_surface")
    val surfaceContainerLow by animateColorAsState(target.surfaceContainerLow, colorSpec, label = "m3e_surfaceLow")
    val surfaceContainer by animateColorAsState(target.surfaceContainer, colorSpec, label = "m3e_surfaceCont")
    val surfaceContainerHigh by animateColorAsState(target.surfaceContainerHigh, colorSpec, label = "m3e_surfaceHigh")
    val surfaceContainerHighest by animateColorAsState(target.surfaceContainerHighest, colorSpec, label = "m3e_surfaceHighest")
    val onSurface by animateColorAsState(target.onSurface, colorSpec, label = "m3e_onSurface")
    val onSurfaceVariant by animateColorAsState(target.onSurfaceVariant, colorSpec, label = "m3e_onSurfaceVar")
    val primary by animateColorAsState(target.primary, colorSpec, label = "m3e_primary")
    val onPrimary by animateColorAsState(target.onPrimary, colorSpec, label = "m3e_onPrimary")
    val primaryContainer by animateColorAsState(target.primaryContainer, colorSpec, label = "m3e_primaryCont")
    val onPrimaryContainer by animateColorAsState(target.onPrimaryContainer, colorSpec, label = "m3e_onPrimaryCont")
    val secondary by animateColorAsState(target.secondary, colorSpec, label = "m3e_secondary")
    val onSecondary by animateColorAsState(target.onSecondary, colorSpec, label = "m3e_onSecondary")
    val secondaryContainer by animateColorAsState(target.secondaryContainer, colorSpec, label = "m3e_secondaryCont")
    val onSecondaryContainer by animateColorAsState(target.onSecondaryContainer, colorSpec, label = "m3e_onSecondaryCont")
    val tertiary by animateColorAsState(target.tertiary, colorSpec, label = "m3e_tertiary")
    val onTertiary by animateColorAsState(target.onTertiary, colorSpec, label = "m3e_onTertiary")
    val tertiaryContainer by animateColorAsState(target.tertiaryContainer, colorSpec, label = "m3e_tertiaryCont")
    val onTertiaryContainer by animateColorAsState(target.onTertiaryContainer, colorSpec, label = "m3e_onTertiaryCont")
    val outline by animateColorAsState(target.outline, colorSpec, label = "m3e_outline")
    val outlineVariant by animateColorAsState(target.outlineVariant, colorSpec, label = "m3e_outlineVar")

    return M3ExpressiveColorScheme(
        seed = target.seed,
        surface = surface,
        surfaceContainerLow = surfaceContainerLow,
        surfaceContainer = surfaceContainer,
        surfaceContainerHigh = surfaceContainerHigh,
        surfaceContainerHighest = surfaceContainerHighest,
        onSurface = onSurface,
        onSurfaceVariant = onSurfaceVariant,
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        secondary = secondary,
        onSecondary = onSecondary,
        secondaryContainer = secondaryContainer,
        onSecondaryContainer = onSecondaryContainer,
        tertiary = tertiary,
        onTertiary = onTertiary,
        tertiaryContainer = tertiaryContainer,
        onTertiaryContainer = onTertiaryContainer,
        outline = outline,
        outlineVariant = outlineVariant
    )
}

private suspend fun extractExpressiveSeed(
    context: Context,
    artUri: String,
    fallbackSeed: Int
): Int = withContext(Dispatchers.IO) {
    runCatching {
        val uri = Uri.parse(artUri)
        val options = BitmapFactory.Options().apply { inSampleSize = 4 }
        val bitmap = context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, options)
        } ?: return@withContext fallbackSeed

        val palette = Palette.from(bitmap)
            .maximumColorCount(16)
            .generate()
        bitmap.recycle()

        val candidates = listOfNotNull(
            palette.vibrantSwatch,
            palette.lightVibrantSwatch,
            palette.darkVibrantSwatch,
            palette.dominantSwatch,
            palette.mutedSwatch
        )

        val chosen = candidates.firstOrNull { swatch ->
            val hsl = swatch.hsl
            hsl[1] >= 0.22f && hsl[2] in 0.15f..0.85f
        } ?: palette.dominantSwatch ?: palette.vibrantSwatch

        chosen?.rgb ?: fallbackSeed
    }.getOrDefault(fallbackSeed)
}

fun buildTonalSchemeFromSeed(seedArgb: Int, isDark: Boolean): M3ExpressiveColorScheme {
    val seedHsl = FloatArray(3)
    ColorUtils.colorToHSL(seedArgb, seedHsl)

    val primaryHue = seedHsl[0]
    val primarySat = seedHsl[1].coerceIn(0.32f, 0.85f)
    val secondaryHue = (primaryHue + 28f) % 360f
    val secondarySat = (primarySat * 0.58f).coerceIn(0.20f, 0.55f)
    val tertiaryHue = (primaryHue + 64f) % 360f
    val tertiarySat = (primarySat * 0.68f).coerceIn(0.26f, 0.72f)
    val neutralSat = (primarySat * 0.18f).coerceIn(0.05f, 0.14f)
    val neutralVarSat = (primarySat * 0.26f).coerceIn(0.08f, 0.20f)

    fun hslColor(hue: Float, sat: Float, lightness: Float): Color =
        Color(ColorUtils.HSLToColor(floatArrayOf(hue, sat, lightness.coerceIn(0f, 1f))))

    return if (isDark) {
        M3ExpressiveColorScheme(
            seed = Color(seedArgb),
            surface = hslColor(primaryHue, neutralSat, 0.065f),
            surfaceContainerLow = hslColor(primaryHue, neutralSat, 0.095f),
            surfaceContainer = hslColor(primaryHue, neutralSat, 0.125f),
            surfaceContainerHigh = hslColor(primaryHue, neutralSat, 0.165f),
            surfaceContainerHighest = hslColor(primaryHue, neutralSat, 0.215f),
            onSurface = hslColor(primaryHue, neutralSat * 0.5f, 0.92f),
            onSurfaceVariant = hslColor(primaryHue, neutralVarSat, 0.75f),
            primary = hslColor(primaryHue, primarySat, 0.78f),
            onPrimary = hslColor(primaryHue, primarySat, 0.16f),
            primaryContainer = hslColor(primaryHue, (primarySat * 0.78f).coerceIn(0.25f, 0.72f), 0.28f),
            onPrimaryContainer = hslColor(primaryHue, primarySat, 0.91f),
            secondary = hslColor(secondaryHue, secondarySat, 0.78f),
            onSecondary = hslColor(secondaryHue, secondarySat, 0.18f),
            secondaryContainer = hslColor(secondaryHue, secondarySat, 0.26f),
            onSecondaryContainer = hslColor(secondaryHue, secondarySat, 0.90f),
            tertiary = hslColor(tertiaryHue, tertiarySat, 0.78f),
            onTertiary = hslColor(tertiaryHue, tertiarySat, 0.18f),
            tertiaryContainer = hslColor(tertiaryHue, tertiarySat, 0.27f),
            onTertiaryContainer = hslColor(tertiaryHue, tertiarySat, 0.91f),
            outline = hslColor(primaryHue, neutralVarSat, 0.56f),
            outlineVariant = hslColor(primaryHue, neutralVarSat, 0.28f)
        )
    } else {
        M3ExpressiveColorScheme(
            seed = Color(seedArgb),
            surface = hslColor(primaryHue, neutralSat, 0.975f),
            surfaceContainerLow = hslColor(primaryHue, neutralSat, 0.955f),
            surfaceContainer = hslColor(primaryHue, neutralSat, 0.935f),
            surfaceContainerHigh = hslColor(primaryHue, neutralSat, 0.905f),
            surfaceContainerHighest = hslColor(primaryHue, neutralSat, 0.875f),
            onSurface = hslColor(primaryHue, neutralSat * 0.8f, 0.10f),
            onSurfaceVariant = hslColor(primaryHue, neutralVarSat, 0.32f),
            primary = hslColor(primaryHue, primarySat, 0.38f),
            onPrimary = Color.White,
            primaryContainer = hslColor(primaryHue, (primarySat * 0.75f).coerceIn(0.28f, 0.75f), 0.88f),
            onPrimaryContainer = hslColor(primaryHue, primarySat, 0.12f),
            secondary = hslColor(secondaryHue, secondarySat, 0.38f),
            onSecondary = Color.White,
            secondaryContainer = hslColor(secondaryHue, secondarySat, 0.88f),
            onSecondaryContainer = hslColor(secondaryHue, secondarySat, 0.12f),
            tertiary = hslColor(tertiaryHue, tertiarySat, 0.38f),
            onTertiary = Color.White,
            tertiaryContainer = hslColor(tertiaryHue, tertiarySat, 0.88f),
            onTertiaryContainer = hslColor(tertiaryHue, tertiarySat, 0.12f),
            outline = hslColor(primaryHue, neutralVarSat, 0.46f),
            outlineVariant = hslColor(primaryHue, neutralVarSat, 0.76f)
        )
    }
}
