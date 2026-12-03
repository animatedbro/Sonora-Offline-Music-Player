package com.sonora.player.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import android.graphics.Shader
import android.net.Uri
import android.view.KeyEvent
import android.widget.RemoteViews
import com.sonora.player.MainActivity
import com.sonora.player.R
import kotlin.random.Random

object SonoraWidgetUpdater {
    const val ACTION_TOGGLE_PLAY = "com.sonora.player.widget.TOGGLE_PLAY"
    const val ACTION_NEXT = "com.sonora.player.widget.NEXT"
    const val ACTION_PREV = "com.sonora.player.widget.PREV"

    private var lastTitle: String = "Sonora"
    private var lastArtist: String = "Offline Library"
    private var lastPlaying: Boolean = false
    private var lastArtUri: String? = null

    fun updateAll(
        context: Context,
        title: String,
        artist: String,
        isPlaying: Boolean,
        artUri: String? = lastArtUri
    ) {
        lastTitle = title.ifBlank { "Sonora" }
        lastArtist = artist.ifBlank { "Offline Library" }
        lastPlaying = isPlaying
        lastArtUri = artUri

        val mgr = AppWidgetManager.getInstance(context)
        val openPending = PendingIntent.getActivity(
            context, 0, Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val playPending = actionPending(context, ACTION_TOGGLE_PLAY, 101)
        val nextPending = actionPending(context, ACTION_NEXT, 102)
        val prevPending = actionPending(context, ACTION_PREV, 103)
        val playIcon = if (isPlaying) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play

        val artBmp = loadCircularArtBitmap(context, artUri)
        val vizBmp = renderBubblyVisualizerBitmap(isPlaying)

        // 1. Compact Bubbly Player Widget
        mgr.getAppWidgetIds(ComponentName(context, SonoraCompactWidgetProvider::class.java)).forEach { id ->
            val views = RemoteViews(context.packageName, R.layout.widget_compact_player).apply {
                setTextViewText(R.id.widget_title, lastTitle)
                setTextViewText(R.id.widget_artist, lastArtist)
                setImageViewResource(R.id.widget_btn_play, playIcon)
                setImageViewBitmap(R.id.widget_visualizer, vizBmp)
                if (artBmp != null) setImageViewBitmap(R.id.widget_artwork, artBmp)
                setOnClickPendingIntent(R.id.widget_root, openPending)
                setOnClickPendingIntent(R.id.widget_btn_play, playPending)
                setOnClickPendingIntent(R.id.widget_btn_next, nextPending)
            }
            mgr.updateAppWidget(id, views)
        }

        // 2. Gallery Bubbly Card Widget
        mgr.getAppWidgetIds(ComponentName(context, SonoraCardWidgetProvider::class.java)).forEach { id ->
            val views = RemoteViews(context.packageName, R.layout.widget_gallery_card).apply {
                setTextViewText(R.id.widget_title, lastTitle)
                setTextViewText(R.id.widget_artist, lastArtist)
                setImageViewResource(R.id.widget_btn_play, playIcon)
                setImageViewBitmap(R.id.widget_visualizer, vizBmp)
                if (artBmp != null) setImageViewBitmap(R.id.widget_artwork, artBmp)
                setOnClickPendingIntent(R.id.widget_root, openPending)
                setOnClickPendingIntent(R.id.widget_btn_prev, prevPending)
                setOnClickPendingIntent(R.id.widget_btn_play, playPending)
                setOnClickPendingIntent(R.id.widget_btn_next, nextPending)
            }
            mgr.updateAppWidget(id, views)
        }

        // 3. Daily Five Widget
        mgr.getAppWidgetIds(ComponentName(context, SonoraDailyFiveWidgetProvider::class.java)).forEach { id ->
            val views = RemoteViews(context.packageName, R.layout.widget_daily_five).apply {
                setTextViewText(R.id.widget_daily_pick, "Today's curated 5-track mix · $lastTitle")
                setOnClickPendingIntent(R.id.widget_root, openPending)
                setOnClickPendingIntent(R.id.widget_btn_open_daily, openPending)
            }
            mgr.updateAppWidget(id, views)
        }

        // 4. Vinyl Bubbly Mini Widget
        mgr.getAppWidgetIds(ComponentName(context, SonoraStatsWidgetProvider::class.java)).forEach { id ->
            val views = RemoteViews(context.packageName, R.layout.widget_vinyl_stats).apply {
                setTextViewText(R.id.widget_title, lastTitle)
                setImageViewResource(R.id.widget_btn_play, playIcon)
                setImageViewBitmap(R.id.widget_visualizer, vizBmp)
                if (artBmp != null) setImageViewBitmap(R.id.widget_artwork, artBmp)
                setOnClickPendingIntent(R.id.widget_root, openPending)
                setOnClickPendingIntent(R.id.widget_btn_play, playPending)
            }
            mgr.updateAppWidget(id, views)
        }
    }

    fun refreshFromCache(context: Context) {
        updateAll(context, lastTitle, lastArtist, lastPlaying, lastArtUri)
    }

    private fun renderBubblyVisualizerBitmap(isPlaying: Boolean): Bitmap {
        val w = 160
        val h = 72
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, w.toFloat(), 0f,
                0xFFFF8A73.toInt(), 0xFF9B8CFF.toInt(),
                Shader.TileMode.CLAMP
            )
        }
        val bars = 8
        val barW = 10f
        val gap = (w - bars * barW) / (bars + 1)
        val rng = Random(System.currentTimeMillis() / 250L)
        for (i in 0 until bars) {
            val frac = if (isPlaying) 0.3f + rng.nextFloat() * 0.7f else 0.25f
            val barH = h * frac
            val left = gap + i * (barW + gap)
            val top = (h - barH) / 2f
            canvas.drawRoundRect(RectF(left, top, left + barW, top + barH), barW / 2f, barW / 2f, paint)
        }
        return bmp
    }

    private fun loadCircularArtBitmap(context: Context, artUri: String?): Bitmap? = runCatching {
        if (artUri.isNullOrBlank()) return null
        val opts = BitmapFactory.Options().apply { inSampleSize = 4 }
        val raw = context.contentResolver.openInputStream(Uri.parse(artUri))?.use {
            BitmapFactory.decodeStream(it, null, opts)
        } ?: return null
        val size = 128
        val scaled = Bitmap.createScaledBitmap(raw, size, size, true)
        if (raw != scaled) raw.recycle()
        val out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        canvas.drawCircle(size / 2f, size / 2f, size / 2f, paint)
        paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
        canvas.drawBitmap(scaled, 0f, 0f, paint)
        scaled.recycle()
        out
    }.getOrNull()

    private fun actionPending(context: Context, action: String, reqCode: Int): PendingIntent {
        val intent = Intent(context, SonoraWidgetActionReceiver::class.java).apply { this.action = action }
        return PendingIntent.getBroadcast(
            context, reqCode, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }
}

class SonoraWidgetActionReceiver : android.content.BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val keyCode = when (intent.action) {
            SonoraWidgetUpdater.ACTION_TOGGLE_PLAY -> KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE
            SonoraWidgetUpdater.ACTION_NEXT -> KeyEvent.KEYCODE_MEDIA_NEXT
            SonoraWidgetUpdater.ACTION_PREV -> KeyEvent.KEYCODE_MEDIA_PREVIOUS
            else -> return
        }
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as android.media.AudioManager
        audioManager.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
        audioManager.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
    }
}

class SonoraCompactWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        SonoraWidgetUpdater.refreshFromCache(context)
    }
}

class SonoraCardWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        SonoraWidgetUpdater.refreshFromCache(context)
    }
}

class SonoraDailyFiveWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        SonoraWidgetUpdater.refreshFromCache(context)
    }
}

class SonoraStatsWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        SonoraWidgetUpdater.refreshFromCache(context)
    }
}
