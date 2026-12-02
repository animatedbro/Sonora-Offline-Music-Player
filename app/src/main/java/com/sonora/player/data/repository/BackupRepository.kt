package com.sonora.player.data.repository

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.sonora.player.data.local.dao.PlayEventDao
import com.sonora.player.data.local.dao.PlaylistDao
import com.sonora.player.data.local.dao.SongDao
import com.sonora.player.data.local.entity.LikeEntity
import com.sonora.player.data.local.entity.PlayEventEntity
import com.sonora.player.data.local.entity.PlaybackSource
import com.sonora.player.data.local.entity.PlaylistEntity
import com.sonora.player.data.local.entity.PlaylistSongCrossRef
import com.sonora.player.data.local.entity.WrappedArchiveEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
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
data class BackupWrappedArchive(
    val year: Int,
    val jsonPayload: String,
    val generatedAt: Long
)

@Serializable
data class SonoraBackupPayload(
    val version: Int = 2,
    val exportedAt: Long = System.currentTimeMillis(),
    val likedSongIds: List<Long>,
    val playlists: List<BackupPlaylist>,
    val playEvents: List<BackupPlayEvent>,
    val wrappedArchives: List<BackupWrappedArchive> = emptyList()
)

@Singleton
class BackupRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val songDao: SongDao,
    private val playlistDao: PlaylistDao,
    private val playEventDao: PlayEventDao
) {
    private val json = Json { prettyPrint = true; ignoreUnknownKeys = true }
    private val autoBackupFileName = "sonora_auto_backup.json"

    private suspend fun buildSerializedPayload(): Pair<String, Int> {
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
        val wrapped = playEventDao.observeWrappedArchives().first().map {
            BackupWrappedArchive(it.year, it.jsonPayload, it.generatedAt)
        }
        val payload = SonoraBackupPayload(
            likedSongIds = likes,
            playlists = playlists,
            playEvents = events,
            wrappedArchives = wrapped
        )
        return json.encodeToString(payload) to (playlists.size + events.size + wrapped.size)
    }

    suspend fun exportToUri(uri: Uri): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val (serialized, count) = buildSerializedPayload()
            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(serialized.toByteArray(Charsets.UTF_8))
            } ?: error("Unable to open output stream")
            count
        }
    }

    suspend fun importFromUri(uri: Uri): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val content = context.contentResolver.openInputStream(uri)?.use {
                it.bufferedReader().readText()
            } ?: error("Unable to open backup file")
            restoreFromJson(content)
        }
    }

    /**
     * Automatically mirrors listening history, likes, playlists, and Wrapped archives to
     * Documents/Sonora/sonora_auto_backup.json so data survives an uninstall + reinstall.
     */
    suspend fun autoMirrorToPublicDocuments() = withContext(Dispatchers.IO) {
        runCatching {
            val (serialized, count) = buildSerializedPayload()
            if (count == 0) return@runCatching
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val resolver = context.contentResolver
                val collection = MediaStore.Files.getContentUri("external")
                val relativePath = "${Environment.DIRECTORY_DOCUMENTS}/Sonora"
                // Delete existing mirror if owned by app
                resolver.delete(
                    collection,
                    "${MediaStore.MediaColumns.DISPLAY_NAME} = ? AND ${MediaStore.MediaColumns.RELATIVE_PATH} LIKE ?",
                    arrayOf(autoBackupFileName, "%Sonora%")
                )
                val values = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, autoBackupFileName)
                    put(MediaStore.MediaColumns.MIME_TYPE, "application/json")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, relativePath)
                }
                val uri = resolver.insert(collection, values)
                if (uri != null) {
                    resolver.openOutputStream(uri)?.use { it.write(serialized.toByteArray(Charsets.UTF_8)) }
                }
            } else {
                val dir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS), "Sonora")
                dir.mkdirs()
                File(dir, autoBackupFileName).writeText(serialized, Charsets.UTF_8)
            }
        }
    }

    /**
     * Restores automatically from Documents/Sonora/sonora_auto_backup.json if the database is empty
     * after a fresh install.
     */
    suspend fun tryAutoRestoreIfDatabaseEmpty(): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            if (playEventDao.getTotalPlayEventCount() > 0) return@runCatching false
            val jsonContent = readAutoBackupJson() ?: return@runCatching false
            restoreFromJson(jsonContent) > 0
        }.getOrDefault(false)
    }

    private fun readAutoBackupJson(): String? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val resolver = context.contentResolver
            val collection = MediaStore.Files.getContentUri("external")
            resolver.query(
                collection,
                arrayOf(MediaStore.MediaColumns._ID),
                "${MediaStore.MediaColumns.DISPLAY_NAME} = ?",
                arrayOf(autoBackupFileName),
                "${MediaStore.MediaColumns.DATE_MODIFIED} DESC"
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val id = cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.MediaColumns._ID))
                    val uri = Uri.withAppendedPath(collection, id.toString())
                    return resolver.openInputStream(uri)?.use { it.bufferedReader().readText() }
                }
            }
        }
        val legacy = File(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS),
            "Sonora/$autoBackupFileName"
        )
        return if (legacy.exists() && legacy.canRead()) legacy.readText(Charsets.UTF_8) else null
    }

    private suspend fun restoreFromJson(content: String): Int {
        val payload = json.decodeFromString<SonoraBackupPayload>(content)
        payload.likedSongIds.forEach { songDao.likeSong(LikeEntity(songId = it)) }
        val existingPlaylistNames = playlistDao.getAllPlaylistsSync().map { it.name }.toSet()
        payload.playlists.forEach { pl ->
            if (pl.name !in existingPlaylistNames) {
                val id = playlistDao.insertPlaylist(PlaylistEntity(name = pl.name, createdAt = pl.createdAt))
                val refs = pl.songIds.mapIndexed { idx, sId ->
                    PlaylistSongCrossRef(playlistId = id, songId = sId, position = idx)
                }
                playlistDao.upsertPlaylistSongs(refs)
            }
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
        if (events.isNotEmpty() && playEventDao.getTotalPlayEventCount() == 0) {
            playEventDao.insertPlayEvents(events)
        }
        payload.wrappedArchives.forEach { w ->
            playEventDao.upsertWrappedArchive(WrappedArchiveEntity(w.year, w.jsonPayload, w.generatedAt))
        }
        return payload.playlists.size + events.size + payload.wrappedArchives.size
    }
}
