package com.sonora.player.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

enum class PlaybackSource {
    REELS,
    QUEUE,
    DAILY_FIVE,
    PLAYLIST,
    SEARCH,
    WRAPPED
}

@Entity(
    tableName = "play_events",
    indices = [
        Index(value = ["songId", "startedAt"]),
        Index(value = ["startedAt"]),
        Index(value = ["completed", "startedAt"])
    ]
)
data class PlayEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val songId: Long,
    val startedAt: Long,
    val msPlayed: Long,
    val trackDurationMs: Long,
    val completed: Boolean,
    val skipped: Boolean,
    val source: PlaybackSource,
    val hourOfDay: Int,
    val dayOfWeek: Int
)

@Entity(
    tableName = "daily_recommendations",
    primaryKeys = ["dateKey", "isPack", "position"],
    indices = [Index(value = ["dateKey", "isPack"]), Index(value = ["songId"])]
)
data class DailyRecommendationEntity(
    val dateKey: String,
    val isPack: Boolean = false,
    val position: Int,
    val songId: Long,
    val reason: String,
    val score: Double,
    val isFreshPick: Boolean
)

@Entity(tableName = "monthly_stats_cache")
data class MonthlyStatsCacheEntity(
    @PrimaryKey val monthKey: String, // e.g. "2026-11"
    val jsonPayload: String,
    val computedAt: Long
)

@Entity(tableName = "wrapped_archive")
data class WrappedArchiveEntity(
    @PrimaryKey val year: Int,
    val jsonPayload: String,
    val generatedAt: Long
)
