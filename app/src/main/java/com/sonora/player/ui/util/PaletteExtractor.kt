package com.sonora.player.ui.util

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.palette.graphics.Palette
import com.sonora.player.ui.theme.CoralAccent
import com.sonora.player.ui.theme.InkBlack
import com.sonora.player.ui.theme.LavenderSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class ArtworkPaletteColors(
    val primary: Color = CoralAccent,
    val secondary: Color = LavenderSecondary,
    val background: Color = InkBlack
)

@Composable
fun rememberArtworkPalette(artUri: String?): ArtworkPaletteColors {
    val context = LocalContext.current
    var colors by remember(artUri) { mutableStateOf(ArtworkPaletteColors()) }

    LaunchedEffect(artUri) {
        if (artUri.isNullOrBlank()) {
            colors = ArtworkPaletteColors()
            return@LaunchedEffect
        }
        colors = extractPaletteFromUri(context, artUri)
    }
    return colors
}

private suspend fun extractPaletteFromUri(context: Context, uriStr: String): ArtworkPaletteColors =
    withContext(Dispatchers.IO) {
        runCatching {
            val uri = Uri.parse(uriStr)
            val options = BitmapFactory.Options().apply { inSampleSize = 4 }
            val bitmap = context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, options)
            } ?: return@withContext ArtworkPaletteColors()

            val palette = Palette.from(bitmap).generate()
            bitmap.recycle()

            val primaryInt = palette.getVibrantColor(palette.getMutedColor(0xFFFF8A73.toInt()))
            val secondaryInt = palette.getLightVibrantColor(palette.getDarkVibrantColor(0xFF9B8CFF.toInt()))
            val darkBgInt = palette.getDarkMutedColor(0xFF0E0E12.toInt())

            ArtworkPaletteColors(
                primary = Color(primaryInt),
                secondary = Color(secondaryInt),
                background = Color(darkBgInt)
            )
        }.getOrDefault(ArtworkPaletteColors())
    }
