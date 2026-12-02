package com.sonora.player.data.repository

import com.sonora.player.data.local.dao.PlayEventDao
import com.sonora.player.data.local.dao.SongDao
import com.sonora.player.data.local.entity.DailyRecommendationEntity
import com.sonora.player.data.local.entity.SongEntity
import com.sonora.player.data.preferences.UserPreferencesRepository
import com.sonora.player.domain.recommendation.DailyRecommendationEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.LocalTime
import javax.inject.Inject
import javax.inject.Singleton

data class DailyFiveItem(
    val song: SongEntity,
    val reason: String,
    val isFreshPick: Boolean
)

@Singleton
class DailyRecommendationRepository @Inject constructor(
    private val songDao: SongDao,
    private val playEventDao: PlayEventDao,
    private val prefs: UserPreferencesRepository
) {
    private val engine = DailyRecommendationEngine()

    fun observeTodayDailyFive(): Flow<List<DailyFiveItem>> {
        val todayKey = LocalDate.now().toString()
        return combine(
            playEventDao.observeDailyRecommendations(todayKey),
            songDao.observeVisibleSongs(0L)
        ) { recs, songs ->
            val map = songs.associateBy { it.id }
            recs.mapNotNull { rec ->
                map[rec.songId]?.let { song ->
                    DailyFiveItem(song = song, reason = rec.reason, isFreshPick = rec.isFreshPick)
                }
            }
        }
    }

    suspend fun ensureTodayGenerated(forceRegenerate: Boolean = false) = withContext(Dispatchers.IO) {
        val today = LocalDate.now()
        val todayKey = today.toString()
        if (!forceRegenerate && playEventDao.getDailyRecommendationsSync(todayKey).isNotEmpty()) {
            return@withContext
        }

        val minDurationMs = prefs.getSnapshot().minDurationSec * 1000L
        val allSongs = songDao.getVisibleSongsSync(minDurationMs)
        if (allSongs.isEmpty()) return@withContext

        val events = playEventDao.getAllPlayEventsSync()
        val likedIds = songDao.getLikedSongIdsSync().toSet()
        val sevenDaysAgoKey = today.minusDays(7).toString()
        val recentRecIds = playEventDao.getRecentDailyRecommendedSongIds(sevenDaysAgoKey).toSet()

        val picks = engine.generateDailyFive(
            allSongs = allSongs,
            playEvents = events,
            likedSongIds = likedIds,
            recentDailySongIds = recentRecIds,
            date = today,
            currentHour = LocalTime.now().hour
        )

        playEventDao.deleteDailyRecommendationsForDate(todayKey)
        playEventDao.insertDailyRecommendations(
            picks.mapIndexed { idx, pick ->
                DailyRecommendationEntity(
                    dateKey = todayKey,
                    position = idx,
                    songId = pick.song.id,
                    reason = pick.reason,
                    score = pick.score,
                    isFreshPick = pick.isFreshPick
                )
            }
        )
    }
}
