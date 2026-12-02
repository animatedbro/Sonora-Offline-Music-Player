package com.sonora.player.worker

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.sonora.player.MainActivity
import com.sonora.player.R
import com.sonora.player.SonoraApplication
import com.sonora.player.data.repository.StatsRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.time.LocalDate

@HiltWorker
class WrappedUnlockWorker @AssistedInject constructor(
    @Assisted private val appContext: Context,
    @Assisted params: WorkerParameters,
    private val statsRepository: StatsRepository,
    private val workScheduler: WorkScheduler
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val year = LocalDate.now().year
        runCatching {
            statsRepository.getOrGenerateWrapped(year, forceRefresh = true)
        }
        sendNotification(year)
        // Schedule next year's December 2nd unlock
        workScheduler.scheduleWrappedUnlock()
        return Result.success()
    }

    private fun sendNotification(year: Int) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(appContext, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        val intent = Intent(appContext, MainActivity::class.java).apply {
            putExtra("open_wrapped_year", year)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            appContext,
            year,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val notification = NotificationCompat.Builder(appContext, SonoraApplication.CHANNEL_WRAPPED)
            .setSmallIcon(R.drawable.ic_launcher_monochrome)
            .setContentTitle(appContext.getString(R.string.wrapped_notification_title))
            .setContentText(appContext.getString(R.string.wrapped_notification_body))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(appContext).notify(2026 + year, notification)
    }
}
