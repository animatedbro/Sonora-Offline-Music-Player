package com.sonora.player.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.sonora.player.data.local.entity.DailyRecommendationEntity
import com.sonora.player.data.local.entity.MonthlyStatsCacheEntity
import com.sonora.player.data.local.entity.PlayEventEntity
import com.sonora.player.data.local.entity.SongEntity
import com.sonora.player.data.local.entity.WrappedArchiveEntity
import kotlinx.coroutines.flow.Flow

data class SongPlayCountTuple(
    val songId: Long,
    val playCount: Int
)

@Dao
interface PlayEventDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlayEvent(event: PlayEventEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlayEvents(events: List<PlayEventEntity>)

    @Query("SELECT * FROM play_events ORDER BY startedAt DESC")
    suspend fun getAllPlayEventsSync(): List<PlayEventEntity>

    @Query("SELECT COUNT(*) FROM play_events")
    suspend fun getTotalPlayEventCount(): Int

    @Query("SELECT * FROM play_events WHERE startedAt >= :startMs AND startedAt < :endMs ORDER BY startedAt ASC")
    suspend fun getPlayEventsInRange(startMs: Long, endMs: Long): List<PlayEventEntity>

    @Query("SELECT * FROM play_events WHERE startedAt >= :sinceMs ORDER BY startedAt DESC")
    suspend fun getPlayEventsSince(sinceMs: Long): List<PlayEventEntity>

    @Query("DELETE FROM play_events")
    suspend fun clearAllPlayEvents()

    @Query("DELETE FROM monthly_stats_cache")
    suspend fun clearMonthlyStatsCache()

    // Jump back in: most recently played distinct songs
    @Query("""
        SELECT s.* FROM songs s
        INNER JOIN (
            SELECT songId, MAX(startedAt) AS lastPlayed
            FROM play_events
            WHERE msPlayed >= 5000
            GROUP BY songId
        ) pe ON s.id = pe.songId
        WHERE s.id NOT IN (SELECT songId FROM hidden_songs)
        ORDER BY pe.lastPlayed DESC
        LIMIT :limit
    """)
    fun observeRecentlyPlayedSongs(limit: Int): Flow<List<SongEntity>>

    // Qualified play counts per song (all time)
    @Query("""
        SELECT songId, COUNT(*) AS playCount
        FROM play_events
        WHERE completed = 1 OR msPlayed >= 30000 OR (trackDurationMs > 0 AND msPlayed >= trackDurationMs / 2)
        GROUP BY songId
    """)
    fun observeSongPlayCounts(): Flow<List<SongPlayCountTuple>>

    // Smart auto-playlists
    @Query("""
        SELECT s.* FROM songs s
        INNER JOIN (
            SELECT songId, COUNT(*) AS cnt
            FROM play_events
            WHERE completed = 1 OR msPlayed >= 30000
            GROUP BY songId
        ) pe ON s.id = pe.songId
        WHERE s.id NOT IN (SELECT songId FROM hidden_songs)
        ORDER BY pe.cnt DESC
        LIMIT :limit
    """)
    fun observeMostPlayedSongs(limit: Int): Flow<List<SongEntity>>

    @Query("""
        SELECT s.* FROM songs s
        INNER JOIN (
            SELECT songId, COUNT(*) AS cnt
            FROM play_events
            WHERE startedAt >= :sinceMs AND (completed = 1 OR msPlayed >= 30000)
            GROUP BY songId
        ) pe ON s.id = pe.songId
        WHERE s.id NOT IN (SELECT songId FROM hidden_songs)
        ORDER BY pe.cnt DESC
        LIMIT :limit
    """)
    fun observeOnRepeatSongs(sinceMs: Long, limit: Int): Flow<List<SongEntity>>

    @Query("""
        SELECT s.* FROM songs s
        WHERE s.id NOT IN (SELECT songId FROM hidden_songs)
        AND s.id NOT IN (
            SELECT DISTINCT songId FROM play_events WHERE completed = 1 OR msPlayed >= 30000
        )
        ORDER BY s.dateAdded DESC
    """)
    fun observeNeverPlayedSongs(): Flow<List<SongEntity>>

    @Query("""
        SELECT s.* FROM songs s
        INNER JOIN (
            SELECT songId, COUNT(*) AS cnt
            FROM play_events
            WHERE (hourOfDay >= 21 OR hourOfDay < 5) AND msPlayed >= 30000
            GROUP BY songId
        ) pe ON s.id = pe.songId
        WHERE s.id NOT IN (SELECT songId FROM hidden_songs)
        ORDER BY pe.cnt DESC
        LIMIT :limit
    """)
    fun observeLateNightSongs(limit: Int): Flow<List<SongEntity>>

    // Daily Five & Daily Pack
    @Query("SELECT * FROM daily_recommendations WHERE dateKey = :dateKey AND isPack = :isPack ORDER BY position ASC")
    fun observeDailyRecommendations(dateKey: String, isPack: Boolean = false): Flow<List<DailyRecommendationEntity>>

    @Query("SELECT * FROM daily_recommendations WHERE dateKey = :dateKey AND isPack = :isPack ORDER BY position ASC")
    suspend fun getDailyRecommendationsSync(dateKey: String, isPack: Boolean = false): List<DailyRecommendationEntity>

    @Query("SELECT DISTINCT songId FROM daily_recommendations WHERE dateKey >= :sinceDateKey")
    suspend fun getRecentDailyRecommendedSongIds(sinceDateKey: String): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyRecommendations(items: List<DailyRecommendationEntity>)

    @Query("DELETE FROM daily_recommendations WHERE dateKey = :dateKey AND isPack = :isPack")
    suspend fun deleteDailyRecommendationsForDate(dateKey: String, isPack: Boolean = false)

    // Monthly stats cache
    @Query("SELECT * FROM monthly_stats_cache WHERE monthKey = :monthKey LIMIT 1")
    suspend fun getMonthlyStatsCache(monthKey: String): MonthlyStatsCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMonthlyStatsCache(cache: MonthlyStatsCacheEntity)

    // Wrapped Archive
    @Query("SELECT * FROM wrapped_archive ORDER BY year DESC")
    fun observeWrappedArchives(): Flow<List<WrappedArchiveEntity>>

    @Query("SELECT * FROM wrapped_archive WHERE year = :year LIMIT 1")
    suspend fun getWrappedArchive(year: Int): WrappedArchiveEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWrappedArchive(archive: WrappedArchiveEntity)
}
