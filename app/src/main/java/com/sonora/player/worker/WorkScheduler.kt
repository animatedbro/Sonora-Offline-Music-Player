package com.sonora.player.worker

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WorkScheduler @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun scheduleAll() {
        scheduleDailyRecommendations()
        scheduleWrappedUnlock()
    }

    fun scheduleDailyRecommendations() {
        val now = LocalDateTime.now()
        val nextMidnight = LocalDate.now().plusDays(1).atTime(LocalTime.MIDNIGHT)
        val initialDelayMinutes = Duration.between(now, nextMidnight).toMinutes().coerceAtLeast(1L)

        val request = PeriodicWorkRequestBuilder<DailyRecommendationWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(initialDelayMinutes, TimeUnit.MINUTES)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "sonora_daily_five",
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    fun scheduleWrappedUnlock() {
        val now = LocalDateTime.now()
        val thisYearDec2 = LocalDate.of(now.year, 12, 2).atStartOfDay()
        val target = if (now.isBefore(thisYearDec2)) thisYearDec2 else LocalDate.of(now.year + 1, 12, 2).atStartOfDay()
        val delayMs = Duration.between(now, target).toMillis().coerceAtLeast(10_000L)

        val request = OneTimeWorkRequestBuilder<WrappedUnlockWorker>()
            .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            "sonora_wrapped_unlock",
            ExistingWorkPolicy.REPLACE,
            request
        )
    }
}
