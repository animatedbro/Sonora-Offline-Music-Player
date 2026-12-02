package com.sonora.player.playback

import com.sonora.player.data.local.dao.PlayEventDao
import com.sonora.player.data.local.entity.PlayEventEntity
import com.sonora.player.data.local.entity.PlaybackSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlayEventLogger @Inject constructor(
    private val playEventDao: PlayEventDao
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var activeSongId: Long? = null
    private var activeTrackDurationMs: Long = 0L
    private var activeSource: PlaybackSource = PlaybackSource.QUEUE
    private var sessionStartedAtMs: Long = 0L
    private var accumulatedPlayMs: Long = 0L
    private var resumeWallClockMs: Long? = null

    @Synchronized
    fun onTrackStarted(songId: Long, durationMs: Long, source: PlaybackSource, isPlaying: Boolean, forceNewSession: Boolean = false) {
        if (activeSongId != null && (activeSongId != songId || forceNewSession)) {
            flushInternal(skipped = !forceNewSession)
        }
        if (activeSongId != songId || forceNewSession) {
            activeSongId = songId
            activeTrackDurationMs = durationMs.coerceAtLeast(1L)
            activeSource = source
            sessionStartedAtMs = System.currentTimeMillis()
            accumulatedPlayMs = 0L
            resumeWallClockMs = if (isPlaying) System.currentTimeMillis() else null
        }
    }

    @Synchronized
    fun onIsPlayingChanged(isPlaying: Boolean) {
        val now = System.currentTimeMillis()
        if (isPlaying) {
            if (resumeWallClockMs == null) resumeWallClockMs = now
        } else {
            resumeWallClockMs?.let { start ->
                accumulatedPlayMs += (now - start).coerceAtLeast(0L)
            }
            resumeWallClockMs = null
        }
    }

    @Synchronized
    fun onTrackCompleted() {
        flushInternal(skipped = false)
    }

    @Synchronized
    fun onTrackStoppedOrSwiped() {
        flushInternal(skipped = true)
    }

    private fun flushInternal(skipped: Boolean) {
        val songId = activeSongId ?: return
        val now = System.currentTimeMillis()
        resumeWallClockMs?.let { start ->
            accumulatedPlayMs += (now - start).coerceAtLeast(0L)
        }
        resumeWallClockMs = null

        val played = accumulatedPlayMs.coerceAtMost(activeTrackDurationMs * 2)
        val duration = activeTrackDurationMs
        activeSongId = null
        accumulatedPlayMs = 0L

        if (played < 1500L) return // Ignore accidental sub-1.5s taps

        val qualified = !skipped || played >= 30_000L || (duration > 0L && played >= duration / 2L)
        val isSkip = skipped && !qualified

        val zoned = Instant.ofEpochMilli(sessionStartedAtMs).atZone(ZoneId.systemDefault())
        val entity = PlayEventEntity(
            songId = songId,
            startedAt = sessionStartedAtMs,
            msPlayed = played,
            trackDurationMs = duration,
            completed = qualified,
            skipped = isSkip,
            source = activeSource,
            hourOfDay = zoned.hour,
            dayOfWeek = zoned.dayOfWeek.value
        )
        scope.launch {
            playEventDao.insertPlayEvent(entity)
        }
    }
}
