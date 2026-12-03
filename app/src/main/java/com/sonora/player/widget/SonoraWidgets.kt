package com.sonora.player.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.KeyEvent
import android.widget.RemoteViews
import com.sonora.player.MainActivity
import com.sonora.player.R

object SonoraWidgetUpdater {
    const val ACTION_TOGGLE_PLAY = "com.sonora.player.widget.TOGGLE_PLAY"
    const val ACTION_NEXT = "com.sonora.player.widget.NEXT"
    const val ACTION_PREV = "com.sonora.player.widget.PREV"

    private var lastTitle: String = "Sonora"
    private var lastArtist: String = "Offline Library"
    private var lastPlaying: Boolean = false

    fun updateAll(context: Context, title: String, artist: String, isPlaying: Boolean) {
        lastTitle = title.ifBlank { "Sonora" }
        lastArtist = artist.ifBlank { "Offline Library" }
        lastPlaying = isPlaying

        val mgr = AppWidgetManager.getInstance(context)
        val openPending = PendingIntent.getActivity(
            context, 0, Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val playPending = actionPending(context, ACTION_TOGGLE_PLAY, 101)
        val nextPending = actionPending(context, ACTION_NEXT, 102)
        val prevPending = actionPending(context, ACTION_PREV, 103)
        val playLabel = if (isPlaying) "Pause" else "Play"

        // 1. Compact Player Widget
        mgr.getAppWidgetIds(ComponentName(context, SonoraCompactWidgetProvider::class.java)).forEach { id ->
            val views = RemoteViews(context.packageName, R.layout.widget_compact_player).apply {
                setTextViewText(R.id.widget_title, lastTitle)
                setTextViewText(R.id.widget_artist, lastArtist)
                setTextViewText(R.id.widget_btn_play, playLabel)
                setOnClickPendingIntent(R.id.widget_root, openPending)
                setOnClickPendingIntent(R.id.widget_btn_play, playPending)
                setOnClickPendingIntent(R.id.widget_btn_next, nextPending)
            }
            mgr.updateAppWidget(id, views)
        }

        // 2. Gallery Card Widget
        mgr.getAppWidgetIds(ComponentName(context, SonoraCardWidgetProvider::class.java)).forEach { id ->
            val views = RemoteViews(context.packageName, R.layout.widget_gallery_card).apply {
                setTextViewText(R.id.widget_title, lastTitle)
                setTextViewText(R.id.widget_artist, lastArtist)
                setTextViewText(R.id.widget_btn_play, playLabel)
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

        // 4. Vinyl Mini Widget
        mgr.getAppWidgetIds(ComponentName(context, SonoraStatsWidgetProvider::class.java)).forEach { id ->
            val views = RemoteViews(context.packageName, R.layout.widget_vinyl_stats).apply {
                setTextViewText(R.id.widget_title, lastTitle)
                setTextViewText(R.id.widget_btn_play, playLabel)
                setOnClickPendingIntent(R.id.widget_root, openPending)
                setOnClickPendingIntent(R.id.widget_btn_play, playPending)
            }
            mgr.updateAppWidget(id, views)
        }
    }

    fun refreshFromCache(context: Context) {
        updateAll(context, lastTitle, lastArtist, lastPlaying)
    }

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
