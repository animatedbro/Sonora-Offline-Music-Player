package com.sonora.player.domain.recommendation

import com.sonora.player.data.local.entity.PlayEventEntity
import com.sonora.player.data.local.entity.SongEntity
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.exp
import kotlin.math.ln
import kotlin.random.Random

/**
 * Documented weights and constraints for the on-device Daily Five algorithm.
 */
object RecommendationConfig {
    const val WEIGHT_ARTIST_AFFINITY = 0.30
    const val WEIGHT_GENRE_AFFINITY = 0.25
    const val WEIGHT_SONG_AFFINITY = 0.20
    const val WEIGHT_TIME_OF_DAY_FIT = 0.10
    const val WEIGHT_NOVELTY_BONUS = 0.15

    const val HALF_LIFE_DAYS = 30.0
    const val RECENT_PLAY_PENALTY_HOURS = 48L
    const val RECENT_PLAY_PENALTY = 0.35
    const val SKIP_PENALTY_WEIGHT = 0.25
    const val LIKE_BONUS = 0.35

    const val ROTATION_COUNT = 3
    const val FRESH_FINDS_COUNT = 2
    const val TOTAL_PICKS = 5
    const val MAX_PER_ARTIST = 2
    const val MAX_PER_GENRE = 3
    const val COLD_START_EVENT_THRESHOLD = 50
    const val JITTER_AMPLITUDE = 0.04
}

data class DailyPick(
    val song: SongEntity,
    val score: Double,
    val reason: String,
    val isFreshPick: Boolean
)

class DailyRecommendationEngine {

    fun generateDailyFive(
        allSongs: List<SongEntity>,
        playEvents: List<PlayEventEntity>,
        likedSongIds: Set<Long>,
        recentDailySongIds: Set<Long>,
        date: LocalDate,
        currentHour: Int,
        nowMs: Long = System.currentTimeMillis(),
        seedOffset: Long = 0L
    ): List<DailyPick> {
        if (allSongs.isEmpty()) return emptyList()

        val eligibleSongs = allSongs.filter { it.id !in recentDailySongIds }
            .ifEmpty { allSongs }

        val rng = Random(date.toEpochDay() + seedOffset)

        // Cold start: fewer than 50 play events
        if (playEvents.size < RecommendationConfig.COLD_START_EVENT_THRESHOLD) {
            return generateColdStart(eligibleSongs, likedSongIds, rng)
        }

        val songMap = allSongs.associateBy { it.id }
        val decayLambda = ln(2.0) / RecommendationConfig.HALF_LIFE_DAYS
        val recentCutoffMs = nowMs - RecommendationConfig.RECENT_PLAY_PENALTY_HOURS * 3_600_000L

        // Accumulate per-song decayed stats
        val songRawAffinity = mutableMapOf<Long, Double>()
        val songSkipRatio = mutableMapOf<Long, Pair<Int, Int>>() // (skips, total)
        val songPlayCounts = mutableMapOf<Long, Int>()
        val recentlyPlayedIds = mutableSetOf<Long>()
        val genreHourCounts = mutableMapOf<String, MutableMap<Int, Double>>()
        val totalHourCounts = mutableMapOf<Int, Double>()

        for (event in playEvents) {
            val ageDays = ((nowMs - event.startedAt).coerceAtLeast(0L) / 86_400_000.0)
            val decay = exp(-decayLambda * ageDays)
            val completionRatio = if (event.trackDurationMs > 0) {
                (event.msPlayed.toDouble() / event.trackDurationMs).coerceIn(0.0, 1.2)
            } else 0.0

            val eventScore = if (event.completed) {
                (0.6 + 0.4 * completionRatio) * decay
            } else if (event.skipped) {
                -0.3 * decay
            } else {
                0.25 * completionRatio * decay
            }

            songRawAffinity[event.songId] = (songRawAffinity[event.songId] ?: 0.0) + eventScore
            if (event.completed || event.msPlayed >= 30_000L) {
                songPlayCounts[event.songId] = (songPlayCounts[event.songId] ?: 0) + 1
            }

            val prevPair = songSkipRatio[event.songId] ?: (0 to 0)
            songSkipRatio[event.songId] = (prevPair.first + if (event.skipped) 1 else 0) to (prevPair.second + 1)

            if (event.startedAt >= recentCutoffMs && event.msPlayed >= 15_000L) {
                recentlyPlayedIds.add(event.songId)
            }

            val song = songMap[event.songId]
            if (song != null && event.completed) {
                val hourMap = genreHourCounts.getOrPut(song.genre) { mutableMapOf() }
                hourMap[event.hourOfDay] = (hourMap[event.hourOfDay] ?: 0.0) + decay
                totalHourCounts[event.hourOfDay] = (totalHourCounts[event.hourOfDay] ?: 0.0) + decay
            }
        }

        // Normalize song affinity 0..1
        val normalizedSongAffinity = mutableMapOf<Long, Double>()
        val maxSongRaw = songRawAffinity.values.maxOrNull()?.coerceAtLeast(1.0) ?: 1.0
        for (song in allSongs) {
            val base = ((songRawAffinity[song.id] ?: 0.0) / maxSongRaw).coerceIn(0.0, 1.0)
            val likeBoost = if (song.id in likedSongIds) RecommendationConfig.LIKE_BONUS else 0.0
            normalizedSongAffinity[song.id] = (base + likeBoost).coerceIn(0.0, 1.0)
        }

        // Aggregate artist & genre affinity (0..1)
        val artistRaw = mutableMapOf<String, Double>()
        val genreRaw = mutableMapOf<String, Double>()
        for (song in allSongs) {
            val aff = normalizedSongAffinity[song.id] ?: 0.0
            artistRaw[song.artistName] = (artistRaw[song.artistName] ?: 0.0) + aff
            genreRaw[song.genre] = (genreRaw[song.genre] ?: 0.0) + aff
        }
        val maxArtist = artistRaw.values.maxOrNull()?.coerceAtLeast(0.001) ?: 1.0
        val maxGenre = genreRaw.values.maxOrNull()?.coerceAtLeast(0.001) ?: 1.0
        val artistAffinity = artistRaw.mapValues { (it.value / maxArtist).coerceIn(0.0, 1.0) }
        val genreAffinity = genreRaw.mapValues { (it.value / maxGenre).coerceIn(0.0, 1.0) }

        val topArtist = artistAffinity.maxByOrNull { it.value }?.key
        val totalAtHour = totalHourCounts[currentHour]?.coerceAtLeast(0.001) ?: 1.0

        data class ScoredCandidate(
            val song: SongEntity,
            val score: Double,
            val plays: Int,
            val artistAff: Double,
            val genreAff: Double,
            val timeFit: Double,
            val isFresh: Boolean
        )

        val candidates = eligibleSongs.map { song ->
            val sAff = normalizedSongAffinity[song.id] ?: 0.0
            val aAff = artistAffinity[song.artistName] ?: 0.0
            val gAff = genreAffinity[song.genre] ?: 0.0
            val plays = songPlayCounts[song.id] ?: 0

            val genreAtHour = genreHourCounts[song.genre]?.get(currentHour) ?: 0.0
            val timeFit = (genreAtHour / totalAtHour).coerceIn(0.0, 1.0)

            val isFresh = plays <= 1
            val novelty = if (isFresh) ((aAff * 0.6 + gAff * 0.4)).coerceIn(0.15, 1.0) else 0.0

            val (skips, total) = songSkipRatio[song.id] ?: (0 to 0)
            val skipRate = if (total > 0) skips.toDouble() / total else 0.0
            val skipPenalty = skipRate * RecommendationConfig.SKIP_PENALTY_WEIGHT
            val recentPenalty = if (song.id in recentlyPlayedIds) RecommendationConfig.RECENT_PLAY_PENALTY else 0.0
            val jitter = (rng.nextDouble() - 0.5) * 2.0 * RecommendationConfig.JITTER_AMPLITUDE

            val totalScore = (
                RecommendationConfig.WEIGHT_ARTIST_AFFINITY * aAff +
                RecommendationConfig.WEIGHT_GENRE_AFFINITY * gAff +
                RecommendationConfig.WEIGHT_SONG_AFFINITY * sAff +
                RecommendationConfig.WEIGHT_TIME_OF_DAY_FIT * timeFit +
                RecommendationConfig.WEIGHT_NOVELTY_BONUS * novelty -
                recentPenalty -
                skipPenalty +
                jitter
            ).coerceAtLeast(0.0)

            ScoredCandidate(song, totalScore, plays, aAff, gAff, timeFit, isFresh)
        }.sortedByDescending { it.score }

        val selected = mutableListOf<DailyPick>()
        val artistCounts = mutableMapOf<String, Int>()
        val genreCounts = mutableMapOf<String, Int>()
        val usedIds = mutableSetOf<Long>()

        fun canAdd(song: SongEntity): Boolean {
            if (song.id in usedIds) return false
            if ((artistCounts[song.artistName] ?: 0) >= RecommendationConfig.MAX_PER_ARTIST) return false
            if ((genreCounts[song.genre] ?: 0) >= RecommendationConfig.MAX_PER_GENRE) return false
            return true
        }

        fun recordAdd(c: ScoredCandidate, forceFresh: Boolean) {
            usedIds.add(c.song.id)
            artistCounts[c.song.artistName] = (artistCounts[c.song.artistName] ?: 0) + 1
            genreCounts[c.song.genre] = (genreCounts[c.song.genre] ?: 0) + 1
            val reason = buildReason(c.song, c.plays, c.artistAff, c.timeFit, forceFresh, currentHour, topArtist, likedSongIds)
            selected.add(DailyPick(c.song, c.score, reason, forceFresh))
        }

        // 3 "In your rotation"
        candidates.filter { !it.isFresh }.forEach { c ->
            if (selected.size < RecommendationConfig.ROTATION_COUNT && canAdd(c.song)) {
                recordAdd(c, forceFresh = false)
            }
        }

        // 2 "Fresh finds"
        candidates.filter { it.isFresh }.forEach { c ->
            if (selected.count { it.isFreshPick } < RecommendationConfig.FRESH_FINDS_COUNT && canAdd(c.song)) {
                recordAdd(c, forceFresh = true)
            }
        }

        // Fill up to 5 if library is small or skewed
        candidates.forEach { c ->
            if (selected.size < RecommendationConfig.TOTAL_PICKS && canAdd(c.song)) {
                recordAdd(c, forceFresh = c.isFresh)
            }
        }

        return selected
    }

    private fun buildReason(
        song: SongEntity,
        plays: Int,
        artistAff: Double,
        timeFit: Double,
        isFresh: Boolean,
        currentHour: Int,
        topArtist: String?,
        likedIds: Set<Long>
    ): String {
        return when {
            isFresh && artistAff >= 0.5 -> "A fresh ${song.artistName} pick to explore"
            isFresh -> "A fresh pick from your ${song.genre} collection"
            currentHour >= 21 || currentHour < 5 && timeFit >= 0.25 -> "You love this late at night"
            song.artistName == topArtist -> "Because you've been replaying ${song.artistName}"
            song.id in likedIds -> "One of your liked ${song.genre} favorites"
            plays >= 3 -> "In your heavy rotation lately"
            else -> "Matches your ${song.genre} mood"
        }
    }

    private fun generateColdStart(
        eligibleSongs: List<SongEntity>,
        likedSongIds: Set<Long>,
        rng: Random
    ): List<DailyPick> {
        val recent = eligibleSongs.sortedByDescending { it.dateAdded }.take(8)
        val byGenre = eligibleSongs.groupBy { it.genre }.values.map { it.random(rng) }.shuffled(rng)
        val pool = (recent.take(3) + byGenre).distinctBy { it.id }.shuffled(rng)
        return pool.take(RecommendationConfig.TOTAL_PICKS).mapIndexed { idx, song ->
            val reason = when {
                song.id in likedSongIds -> "From your liked collection"
                idx < 2 -> "Recently added to your library"
                else -> "A fresh ${song.genre} pick from your library"
            }
            DailyPick(song = song, score = 0.5, reason = reason, isFreshPick = idx >= 2)
        }
    }
}
