package com.sonora.player.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.sonora.player.data.repository.DailyRecommendationRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class DailyRecommendationWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val dailyRepo: DailyRecommendationRepository
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        return runCatching {
            dailyRepo.ensureTodayGenerated(forceRegenerate = true)
            Result.success()
        }.getOrElse { Result.retry() }
    }
}
