package com.sonora.player.data.repository

import android.content.Context
import android.net.Uri
import com.sonora.player.data.local.dao.PlayEventDao
import com.sonora.player.data.local.dao.PlaylistDao
import com.sonora.player.data.local.dao.SongDao
import com.sonora.player.data.local.entity.LikeEntity
import com.sonora.player.data.local.entity.PlayEventEntity
import com.sonora.player.data.local.entity.PlaybackSource
import com.sonora.player.data.local.entity.PlaylistEntity
import com.sonora.player.data.local.entity.PlaylistSongCrossRef
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
data class BackupPlaylist(
    val name: String,
    val createdAt: Long,
    val songIds: List<Long>
)

@Serializable
data class BackupPlayEvent(
    val songId: Long,
    val startedAt: Long,
    val msPlayed: Long,
    val trackDurationMs: Long,
    val completed: Boolean,
    val skipped: Boolean,
    val source: String,
    val hourOfDay: Int,
    val dayOfWeek: Int
)

@Serializable
data class SonoraBackupPayload(
    val version: Int = 1,
    val exportedAt: Long = System.currentTimeMillis(),
    val likedSongIds: List<Long>,
    val playlists: List<BackupPlaylist>,
    val playEvents: List<BackupPlayEvent>
)

@Singleton
class BackupRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val songDao: SongDao,
    private val playlistDao: PlaylistDao,
    private val playEventDao: PlayEventDao
) {
    private val json = Json { prettyPrint = true; ignoreUnknownKeys = true }

    suspend fun exportToUri(uri: Uri): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val likes = songDao.getLikedSongIdsSync()
            val playlists = playlistDao.getAllPlaylistsSync().map { pl ->
                val refs = playlistDao.getPlaylistCrossRefsSync(pl.id)
                BackupPlaylist(pl.name, pl.createdAt, refs.map { it.songId })
            }
            val events = playEventDao.getAllPlayEventsSync().map { e ->
                BackupPlayEvent(
                    songId = e.songId,
                    startedAt = e.startedAt,
                    msPlayed = e.msPlayed,
                    trackDurationMs = e.trackDurationMs,
                    completed = e.completed,
                    skipped = e.skipped,
                    source = e.source.name,
                    hourOfDay = e.hourOfDay,
                    dayOfWeek = e.dayOfWeek
                )
            }
            val payload = SonoraBackupPayload(
                likedSongIds = likes,
                playlists = playlists,
                playEvents = events
            )
            val serialized = json.encodeToString(payload)
            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(serialized.toByteArray(Charsets.UTF_8))
            } ?: error("Unable to open output stream")
            playlists.size + events.size
        }
    }

    suspend fun importFromUri(uri: Uri): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val content = context.contentResolver.openInputStream(uri)?.use {
                it.bufferedReader().readText()
            } ?: error("Unable to open backup file")
            val payload = json.decodeFromString<SonoraBackupPayload>(content)

            payload.likedSongIds.forEach { songDao.likeSong(LikeEntity(songId = it)) }
            payload.playlists.forEach { pl ->
                val id = playlistDao.insertPlaylist(PlaylistEntity(name = pl.name, createdAt = pl.createdAt))
                val refs = pl.songIds.mapIndexed { idx, sId ->
                    PlaylistSongCrossRef(playlistId = id, songId = sId, position = idx)
                }
                playlistDao.upsertPlaylistSongs(refs)
            }
            val events = payload.playEvents.map { e ->
                PlayEventEntity(
                    songId = e.songId,
                    startedAt = e.startedAt,
                    msPlayed = e.msPlayed,
                    trackDurationMs = e.trackDurationMs,
                    completed = e.completed,
                    skipped = e.skipped,
                    source = runCatching { PlaybackSource.valueOf(e.source) }.getOrDefault(PlaybackSource.QUEUE),
                    hourOfDay = e.hourOfDay,
                    dayOfWeek = e.dayOfWeek
                )
            }
            if (events.isNotEmpty()) {
                playEventDao.insertPlayEvents(events)
            }
            payload.playlists.size + events.size
        }
    }
}
