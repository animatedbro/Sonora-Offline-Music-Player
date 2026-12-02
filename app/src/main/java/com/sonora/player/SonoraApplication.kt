package com.sonora.player

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.sonora.player.worker.WorkScheduler
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class SonoraApplication : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var workScheduler: WorkScheduler

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
        workScheduler.scheduleAll()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java)
            val playbackChannel = NotificationChannel(
                CHANNEL_PLAYBACK,
                "Music Playback",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Controls for currently playing music"
                setShowBadge(false)
            }
            val wrappedChannel = NotificationChannel(
                CHANNEL_WRAPPED,
                "Sonora Wrapped",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Annual listening recap notification"
            }
            manager.createNotificationChannel(playbackChannel)
            manager.createNotificationChannel(wrappedChannel)
        }
    }

    companion object {
        const val CHANNEL_PLAYBACK = "sonora_playback"
        const val CHANNEL_WRAPPED = "sonora_wrapped"
    }
}
