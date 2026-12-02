package com.sonora.player.data.repository

import com.sonora.player.data.local.dao.PlayEventDao
import com.sonora.player.data.local.dao.SongDao
import com.sonora.player.data.local.entity.MonthlyStatsCacheEntity
import com.sonora.player.data.local.entity.WrappedArchiveEntity
import com.sonora.player.domain.stats.InsightsEngine
import com.sonora.player.domain.stats.MonthlyInsights
import com.sonora.player.domain.stats.WrappedEngine
import com.sonora.player.domain.stats.WrappedReport
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StatsRepository @Inject constructor(
    private val playEventDao: PlayEventDao,
    private val songDao: SongDao
) {
    private val insightsEngine = InsightsEngine()
    private val wrappedEngine = WrappedEngine()
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun getMonthlyInsights(month: YearMonth, forceRefresh: Boolean = false): MonthlyInsights =
        withContext(Dispatchers.IO) {
            val monthKey = month.toString()
            val isCurrentMonth = month == YearMonth.now()
            if (!forceRefresh && !isCurrentMonth) {
                playEventDao.getMonthlyStatsCache(monthKey)?.let { cached ->
                    runCatching { return@withContext json.decodeFromString<MonthlyInsights>(cached.jsonPayload) }
                }
            }

            val zone = ZoneId.systemDefault()
            val startMs = month.atDay(1).atStartOfDay(zone).toInstant().toEpochMilli()
            val endMs = month.plusMonths(1).atDay(1).atStartOfDay(zone).toInstant().toEpochMilli()

            val events = playEventDao.getPlayEventsInRange(startMs, endMs)
            val songsById = songDao.getAllSongsSync().associateBy { it.id }
            val result = insightsEngine.computeMonthlyInsights(month, events, songsById, zone)

            playEventDao.upsertMonthlyStatsCache(
                MonthlyStatsCacheEntity(
                    monthKey = monthKey,
                    jsonPayload = json.encodeToString(result),
                    computedAt = System.currentTimeMillis()
                )
            )
            result
        }

    suspend fun getOrGenerateWrapped(year: Int, forceRefresh: Boolean = false): WrappedReport =
        withContext(Dispatchers.IO) {
            if (!forceRefresh) {
                playEventDao.getWrappedArchive(year)?.let { archived ->
                    runCatching { return@withContext json.decodeFromString<WrappedReport>(archived.jsonPayload) }
                }
            }

            val zone = ZoneId.systemDefault()
            // Covers January 1 to December 1 (inclusive) of that year
            val startMs = LocalDate.of(year, 1, 1).atStartOfDay(zone).toInstant().toEpochMilli()
            val endMs = LocalDate.of(year, 12, 2).atStartOfDay(zone).toInstant().toEpochMilli()

            val events = playEventDao.getPlayEventsInRange(startMs, endMs)
            val songsById = songDao.getAllSongsSync().associateBy { it.id }
            val report = wrappedEngine.computeWrapped(year, events, songsById, zone)

            playEventDao.upsertWrappedArchive(
                WrappedArchiveEntity(
                    year = year,
                    jsonPayload = json.encodeToString(report),
                    generatedAt = System.currentTimeMillis()
                )
            )
            report
        }

    fun observeArchivedWrappedYears(): Flow<List<Int>> =
        playEventDao.observeWrappedArchives().map { list -> list.map { it.year } }

    fun isWrappedUnlockedForYear(year: Int, today: LocalDate = LocalDate.now()): Boolean {
        val unlockDate = LocalDate.of(year, 12, 2)
        return !today.isBefore(unlockDate)
    }
}
