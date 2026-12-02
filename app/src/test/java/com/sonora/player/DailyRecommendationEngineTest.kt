package com.sonora.player

import com.sonora.player.data.local.entity.PlayEventEntity
import com.sonora.player.data.local.entity.PlaybackSource
import com.sonora.player.data.local.entity.SongEntity
import com.sonora.player.domain.recommendation.DailyRecommendationEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class DailyRecommendationEngineTest {

    private val engine = DailyRecommendationEngine()

    private fun song(id: Long, artist: String, genre: String): SongEntity = SongEntity(
        id = id,
        title = "Track $id",
        artistId = artist.hashCode().toLong(),
        artistName = artist,
        albumId = id,
        albumName = "Album $id",
        genre = genre,
        durationMs = 200_000L,
        year = 2024,
        trackNumber = 1,
        contentUri = "content://media/external/audio/media/$id",
        filePath = "/music/$id.mp3",
        albumArtUri = null,
        dateAdded = 1_700_000_000L + id,
        dateModified = 1_700_000_000L,
        sizeBytes = 5_000_000L,
        mimeType = "audio/mpeg"
    )

    @Test
    fun `cold start returns 5 diverse songs when under 50 play events`() {
        val songs = (1L..20L).map { song(it, "Artist ${it % 6}", "Genre ${it % 4}") }
        val picks = engine.generateDailyFive(
            allSongs = songs,
            playEvents = emptyList(),
            likedSongIds = setOf(1L, 5L),
            recentDailySongIds = emptySet(),
            date = LocalDate.of(2026, 6, 15),
            currentHour = 14
        )
        assertEquals(5, picks.size)
        assertEquals(5, picks.map { it.song.id }.distinct().size)
    }

    @Test
    fun `respects diversity caps and excludes recent 7 days`() {
        val songs = (1L..30L).map { song(it, "Artist ${it % 5}", "Genre ${it % 3}") }
        val now = 1_780_000_000_000L
        val events = (0 until 60).map { idx ->
            PlayEventEntity(
                id = idx.toLong(),
                songId = ((idx % 10) + 1).toLong(),
                startedAt = now - (idx + 72L) * 3_600_000L,
                msPlayed = 180_000L,
                trackDurationMs = 200_000L,
                completed = true,
                skipped = false,
                source = PlaybackSource.QUEUE,
                hourOfDay = 21,
                dayOfWeek = 5
            )
        }
        val excluded = setOf(1L, 2L, 3L)
        val picks = engine.generateDailyFive(
            allSongs = songs,
            playEvents = events,
            likedSongIds = setOf(4L, 5L),
            recentDailySongIds = excluded,
            date = LocalDate.of(2026, 6, 15),
            currentHour = 21,
            nowMs = now
        )
        assertEquals(5, picks.size)
        assertTrue(picks.none { it.song.id in excluded })
        val maxArtistCount = picks.groupBy { it.song.artistName }.maxOf { it.value.size }
        assertTrue(maxArtistCount <= 2)
    }
}
