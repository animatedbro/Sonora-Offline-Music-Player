package com.sonora.player.domain.stats

import com.sonora.player.data.local.entity.PlayEventEntity
import com.sonora.player.data.local.entity.SongEntity
import kotlinx.serialization.Serializable
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

@Serializable
data class RankedSongStat(
    val songId: Long,
    val title: String,
    val artistName: String,
    val artUri: String?,
    val playCount: Int,
    val minutesListened: Int,
    val score: Double
)

@Serializable
data class RankedArtistStat(
    val artistName: String,
    val artUri: String?,
    val playCount: Int,
    val minutesListened: Int,
    val score: Double
)

@Serializable
data class RankedGenreStat(
    val genre: String,
    val playCount: Int,
    val minutesListened: Int,
    val score: Double
)

@Serializable
data class MonthlyInsights(
    val monthKey: String,
    val totalMinutes: Int,
    val uniqueSongsCount: Int,
    val mostActiveDayLabel: String,
    val peakListeningHour: Int,
    val topSongs: List<RankedSongStat>,
    val topArtists: List<RankedArtistStat>,
    val topGenres: List<RankedGenreStat>
)

class InsightsEngine {

    fun computeMonthlyInsights(
        month: YearMonth,
        eventsInMonth: List<PlayEventEntity>,
        songsById: Map<Long, SongEntity>,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): MonthlyInsights {
        // Filter qualified plays (30s+ or >=50% of track) and non-skips for ranking
        val qualifiedEvents = eventsInMonth.filter { isQualified(it) }

        val totalMs = qualifiedEvents.sumOf { it.msPlayed }
        val totalMinutes = (totalMs / 60_000L).toInt()
        val uniqueSongs = qualifiedEvents.map { it.songId }.distinct().size

        // Most active day
        val byDay = qualifiedEvents.groupBy {
            Instant.ofEpochMilli(it.startedAt).atZone(zoneId).toLocalDate()
        }
        val mostActiveDate: LocalDate? = byDay.maxByOrNull { (_, list) -> list.sumOf { it.msPlayed } }?.key
        val mostActiveDayLabel = mostActiveDate?.let { "${it.dayOfWeek.name.lowercase().replaceFirstChar { c -> c.uppercase() }}, ${it.month.name.take(3).lowercase().replaceFirstChar { c -> c.uppercase() }} ${it.dayOfMonth}" } ?: "—"

        // Peak hour
        val peakHour = qualifiedEvents.groupBy { it.hourOfDay }
            .maxByOrNull { (_, list) -> list.sumOf { it.msPlayed } }?.key ?: 20

        // Song ranking: 60% listening time + 40% qualified play count (normalized)
        val songAgg = qualifiedEvents.groupBy { it.songId }.mapValues { (_, list) ->
            list.size to list.sumOf { it.msPlayed }
        }
        val maxSongMs = songAgg.values.maxOfOrNull { it.second }?.coerceAtLeast(1L)?.toDouble() ?: 1.0
        val maxSongPlays = songAgg.values.maxOfOrNull { it.first }?.coerceAtLeast(1)?.toDouble() ?: 1.0

        val topSongs = songAgg.entries.mapNotNull { (songId, pair) ->
            val song = songsById[songId] ?: return@mapNotNull null
            val (plays, ms) = pair
            val score = 0.60 * (ms / maxSongMs) + 0.40 * (plays / maxSongPlays)
            RankedSongStat(
                songId = songId,
                title = song.title,
                artistName = song.artistName,
                artUri = song.albumArtUri,
                playCount = plays,
                minutesListened = (ms / 60_000L).toInt().coerceAtLeast(1),
                score = score
            )
        }.sortedByDescending { it.score }.take(5)

        // Artist ranking
        val artistEvents = qualifiedEvents.mapNotNull { e ->
            songsById[e.songId]?.let { it to e }
        }
        val artistAgg = artistEvents.groupBy { it.first.artistName }.mapValues { (_, list) ->
            list.size to list.sumOf { it.second.msPlayed }
        }
        val maxArtistMs = artistAgg.values.maxOfOrNull { it.second }?.coerceAtLeast(1L)?.toDouble() ?: 1.0
        val maxArtistPlays = artistAgg.values.maxOfOrNull { it.first }?.coerceAtLeast(1)?.toDouble() ?: 1.0

        val topArtists = artistAgg.entries.map { (artist, pair) ->
            val (plays, ms) = pair
            val artUri = artistEvents.firstOrNull { it.first.artistName == artist }?.first?.albumArtUri
            val score = 0.60 * (ms / maxArtistMs) + 0.40 * (plays / maxArtistPlays)
            RankedArtistStat(
                artistName = artist,
                artUri = artUri,
                playCount = plays,
                minutesListened = (ms / 60_000L).toInt().coerceAtLeast(1),
                score = score
            )
        }.sortedByDescending { it.score }.take(5)

        // Genre ranking
        val genreAgg = artistEvents.groupBy { it.first.genre }.mapValues { (_, list) ->
            list.size to list.sumOf { it.second.msPlayed }
        }
        val maxGenreMs = genreAgg.values.maxOfOrNull { it.second }?.coerceAtLeast(1L)?.toDouble() ?: 1.0
        val maxGenrePlays = genreAgg.values.maxOfOrNull { it.first }?.coerceAtLeast(1)?.toDouble() ?: 1.0

        val topGenres = genreAgg.entries.map { (genre, pair) ->
            val (plays, ms) = pair
            val score = 0.60 * (ms / maxGenreMs) + 0.40 * (plays / maxGenrePlays)
            RankedGenreStat(
                genre = genre,
                playCount = plays,
                minutesListened = (ms / 60_000L).toInt().coerceAtLeast(1),
                score = score
            )
        }.sortedByDescending { it.score }.take(5)

        return MonthlyInsights(
            monthKey = month.toString(),
            totalMinutes = totalMinutes,
            uniqueSongsCount = uniqueSongs,
            mostActiveDayLabel = mostActiveDayLabel,
            peakListeningHour = peakHour,
            topSongs = topSongs,
            topArtists = topArtists,
            topGenres = topGenres
        )
    }

    fun isQualified(event: PlayEventEntity): Boolean {
        if (event.skipped && event.msPlayed < 30_000L) return false
        val halfTrack = if (event.trackDurationMs > 0) event.trackDurationMs / 2L else 30_000L
        return event.completed || event.msPlayed >= minOf(30_000L, halfTrack)
    }
}
