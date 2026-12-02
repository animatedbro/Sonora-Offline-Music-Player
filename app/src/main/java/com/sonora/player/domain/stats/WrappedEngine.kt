package com.sonora.player.domain.stats

import com.sonora.player.data.local.entity.PlayEventEntity
import com.sonora.player.data.local.entity.SongEntity
import kotlinx.serialization.Serializable
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

@Serializable
data class WrappedPersonality(
    val title: String,
    val description: String
)

@Serializable
data class WrappedReport(
    val year: Int,
    val totalMinutes: Int,
    val equivalentDays: Double,
    val topGenre: String,
    val topArtists: List<RankedArtistStat>,
    val topSongs: List<RankedSongStat>,
    val topGenres: List<RankedGenreStat>,
    val busiestDayLabel: String,
    val busiestDayMinutes: Int,
    val longestStreakDays: Int,
    val uniqueSongsCount: Int,
    val uniqueArtistsCount: Int,
    val personality: WrappedPersonality
)

class WrappedEngine {

    private val insightsEngine = InsightsEngine()

    fun computeWrapped(
        year: Int,
        eventsInYear: List<PlayEventEntity>,
        songsById: Map<Long, SongEntity>,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): WrappedReport {
        val qualified = eventsInYear.filter { insightsEngine.isQualified(it) }
        val totalMs = qualified.sumOf { it.msPlayed }
        val totalMinutes = (totalMs / 60_000L).toInt()
        val equivalentDays = (totalMinutes / 1440.0)

        // Reuse weighted ranking logic via InsightsEngine
        val songAgg = qualified.groupBy { it.songId }.mapValues { (_, l) -> l.size to l.sumOf { it.msPlayed } }
        val maxSongMs = songAgg.values.maxOfOrNull { it.second }?.coerceAtLeast(1L)?.toDouble() ?: 1.0
        val maxSongPlays = songAgg.values.maxOfOrNull { it.first }?.coerceAtLeast(1)?.toDouble() ?: 1.0

        val topSongs = songAgg.entries.mapNotNull { (id, pair) ->
            val song = songsById[id] ?: return@mapNotNull null
            val score = 0.60 * (pair.second / maxSongMs) + 0.40 * (pair.first / maxSongPlays)
            RankedSongStat(id, song.title, song.artistName, song.albumArtUri, pair.first, (pair.second / 60_000L).toInt().coerceAtLeast(1), score)
        }.sortedByDescending { it.score }.take(5)

        val paired = qualified.mapNotNull { e -> songsById[e.songId]?.let { it to e } }
        val artistAgg = paired.groupBy { it.first.artistName }.mapValues { (_, l) -> l.size to l.sumOf { it.second.msPlayed } }
        val maxArtMs = artistAgg.values.maxOfOrNull { it.second }?.coerceAtLeast(1L)?.toDouble() ?: 1.0
        val maxArtPlays = artistAgg.values.maxOfOrNull { it.first }?.coerceAtLeast(1)?.toDouble() ?: 1.0

        val topArtists = artistAgg.entries.map { (name, pair) ->
            val artUri = paired.firstOrNull { it.first.artistName == name }?.first?.albumArtUri
            val score = 0.60 * (pair.second / maxArtMs) + 0.40 * (pair.first / maxArtPlays)
            RankedArtistStat(name, artUri, pair.first, (pair.second / 60_000L).toInt().coerceAtLeast(1), score)
        }.sortedByDescending { it.score }.take(5)

        val genreAgg = paired.groupBy { it.first.genre }.mapValues { (_, l) -> l.size to l.sumOf { it.second.msPlayed } }
        val maxGenMs = genreAgg.values.maxOfOrNull { it.second }?.coerceAtLeast(1L)?.toDouble() ?: 1.0
        val maxGenPlays = genreAgg.values.maxOfOrNull { it.first }?.coerceAtLeast(1)?.toDouble() ?: 1.0

        val topGenres = genreAgg.entries.map { (genre, pair) ->
            val score = 0.60 * (pair.second / maxGenMs) + 0.40 * (pair.first / maxGenPlays)
            RankedGenreStat(genre, pair.first, (pair.second / 60_000L).toInt().coerceAtLeast(1), score)
        }.sortedByDescending { it.score }.take(5)

        val byDay = qualified.groupBy { Instant.ofEpochMilli(it.startedAt).atZone(zoneId).toLocalDate() }
        val busiestEntry = byDay.maxByOrNull { (_, l) -> l.sumOf { it.msPlayed } }
        val busiestDayLabel = busiestEntry?.key?.let {
            "${it.month.name.take(3).lowercase().replaceFirstChar { c -> c.uppercase() }} ${it.dayOfMonth}"
        } ?: "—"
        val busiestDayMinutes = ((busiestEntry?.value?.sumOf { it.msPlayed } ?: 0L) / 60_000L).toInt()

        val sortedDates = byDay.keys.sorted()
        var longestStreak = if (sortedDates.isNotEmpty()) 1 else 0
        var currentStreak = 1
        for (i in 1 until sortedDates.size) {
            if (ChronoUnit.DAYS.between(sortedDates[i - 1], sortedDates[i]) == 1L) {
                currentStreak++
                if (currentStreak > longestStreak) longestStreak = currentStreak
            } else {
                currentStreak = 1
            }
        }

        val uniqueSongs = qualified.map { it.songId }.distinct().size
        val uniqueArtists = paired.map { it.first.artistName }.distinct().size
        val personality = determinePersonality(qualified, uniqueSongs, paired.map { it.first.genre }.distinct().size)

        return WrappedReport(
            year = year,
            totalMinutes = totalMinutes,
            equivalentDays = (equivalentDays * 10).toInt() / 10.0,
            topGenre = topGenres.firstOrNull()?.genre ?: "Eclectic",
            topArtists = topArtists,
            topSongs = topSongs,
            topGenres = topGenres,
            busiestDayLabel = busiestDayLabel,
            busiestDayMinutes = busiestDayMinutes,
            longestStreakDays = longestStreak,
            uniqueSongsCount = uniqueSongs,
            uniqueArtistsCount = uniqueArtists,
            personality = personality
        )
    }

    private fun determinePersonality(
        qualified: List<PlayEventEntity>,
        uniqueSongs: Int,
        uniqueGenres: Int
    ): WrappedPersonality {
        if (qualified.isEmpty()) {
            return WrappedPersonality(
                "The Quiet Curator",
                "Your library is poised and waiting for its next chapter."
            )
        }
        val lateNightRatio = qualified.count { it.hourOfDay >= 21 || it.hourOfDay < 5 }.toDouble() / qualified.size
        val morningRatio = qualified.count { it.hourOfDay in 5..10 }.toDouble() / qualified.size
        val repeatRatio = qualified.size.toDouble() / uniqueSongs.coerceAtLeast(1)

        return when {
            lateNightRatio >= 0.38 -> WrappedPersonality(
                "The Night Owl",
                "Your best listening happens after dark when the world slows down."
            )
            repeatRatio >= 3.2 -> WrappedPersonality(
                "The Repeat Offender",
                "When a track hits right, you live inside it on loop."
            )
            uniqueGenres >= 6 -> WrappedPersonality(
                "The Explorer",
                "You wander effortlessly across $uniqueGenres different genres."
            )
            morningRatio >= 0.35 -> WrappedPersonality(
                "The Sunrise Listener",
                "You set the tone early, starting your mornings with music."
            )
            else -> WrappedPersonality(
                "The Deep Listener",
                "Thoughtful, steady, and tuned in to every detail of your collection."
            )
        }
    }
}
