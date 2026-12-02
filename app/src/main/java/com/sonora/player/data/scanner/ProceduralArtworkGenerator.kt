package com.sonora.player.data.scanner

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.abs
import kotlin.random.Random

/**
 * Generates deterministic, gallery-inspired procedural artwork PNGs from a song title hash
 * whenever an audio file has no embedded album art.
 */
@Singleton
class ProceduralArtworkGenerator @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val cacheDir: File by lazy {
        File(context.cacheDir, "artwork").apply { mkdirs() }
    }

    private val palettePairs = listOf(
        intArrayOf(0xFF1A1826.toInt(), 0xFFFF8A73.toInt(), 0xFF9B8CFF.toInt()),
        intArrayOf(0xFF141B24.toInt(), 0xFF77C9A4.toInt(), 0xFF5D8BF4.toInt()),
        intArrayOf(0xFF231720.toInt(), 0xFFF3A6B8.toInt(), 0xFFFF8A73.toInt()),
        intArrayOf(0xFF171625.toInt(), 0xFF9B8CFF.toInt(), 0xFF6BC5D2.toInt()),
        intArrayOf(0xFF221D1A.toInt(), 0xFFE8A87C.toInt(), 0xFFC38D9E.toInt()),
        intArrayOf(0xFF161D1C.toInt(), 0xFF81B29A.toInt(), 0xFFF2CC8F.toInt())
    )

    fun getOrCreateArtworkUri(seedKey: String): String {
        val safeHash = abs(seedKey.hashCode())
        val file = File(cacheDir, "art_$safeHash.png")
        if (file.exists() && file.length() > 0L) {
            return file.toURI().toString()
        }

        val size = 512
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val rng = Random(seedKey.hashCode().toLong())
        val colors = palettePairs[safeHash % palettePairs.size]

        // Base linear gradient
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, size.toFloat(), size.toFloat(),
                colors[0], blendColor(colors[0], colors[2], 0.35f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, size.toFloat(), size.toFloat(), bgPaint)

        // Soft glowing gradient mesh orbs
        repeat(3) { idx ->
            val cx = rng.nextFloat() * size
            val cy = rng.nextFloat() * size
            val radius = size * (0.45f + rng.nextFloat() * 0.45f)
            val orbColor = colors[1 + (idx % 2)]
            val orbPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    cx, cy, radius,
                    intArrayOf(withAlpha(orbColor, 165), withAlpha(orbColor, 0)),
                    floatArrayOf(0f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawCircle(cx, cy, radius, orbPaint)
        }

        // Minimalist geometric rings / vinyl motif
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2.5f
            color = Color.argb(65, 255, 255, 255)
        }
        val ringCenterX = size * (0.35f + rng.nextFloat() * 0.3f)
        val ringCenterY = size * (0.35f + rng.nextFloat() * 0.3f)
        val baseRadius = size * 0.18f
        for (i in 0..3) {
            canvas.drawCircle(ringCenterX, ringCenterY, baseRadius + i * 32f, strokePaint)
        }

        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 90, out)
        }
        bitmap.recycle()
        return file.toURI().toString()
    }

    private fun withAlpha(color: Int, alpha: Int): Int =
        Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color))

    private fun blendColor(c1: Int, c2: Int, ratio: Float): Int {
        val inv = 1f - ratio
        val r = (Color.red(c1) * inv + Color.red(c2) * ratio).toInt()
        val g = (Color.green(c1) * inv + Color.green(c2) * ratio).toInt()
        val b = (Color.blue(c1) * inv + Color.blue(c2) * ratio).toInt()
        return Color.rgb(r, g, b)
    }
}
