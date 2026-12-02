package com.sonora.player.data.repository

import android.content.Context
import android.content.ContentValues
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.sonora.player.data.local.dao.SongDao
import com.sonora.player.data.local.entity.SongEntity
import com.sonora.player.data.local.entity.SongLyricsEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LyricsRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val songDao: SongDao
) {
    fun observeLyrics(songId: Long): Flow<SongLyricsEntity?> = songDao.observeLyrics(songId)

    suspend fun loadFromLocalLrcFile(song: SongEntity): Result<SongLyricsEntity> = withContext(Dispatchers.IO) {
        runCatching {
            val audioFile = File(song.filePath)
            val parent = audioFile.parentFile
            val baseName = audioFile.nameWithoutExtension
            val candidate = if (parent != null && baseName.isNotBlank()) {
                File(parent, "$baseName.lrc")
            } else null

            val lrcFile = candidate?.takeIf { it.exists() && it.canRead() }
                ?: error("No matching .lrc file found next to ${audioFile.name}")

            val content = lrcFile.readText(Charsets.UTF_8)
            val entity = SongLyricsEntity(
                songId = song.id,
                rawLrc = content,
                sourceLabel = lrcFile.name
            )
            songDao.upsertLyrics(entity)
            entity
        }
    }

    suspend fun importLrcFromUri(songId: Long, uri: Uri): Result<SongLyricsEntity> = withContext(Dispatchers.IO) {
        runCatching {
            val content = context.contentResolver.openInputStream(uri)?.use {
                it.bufferedReader(Charsets.UTF_8).readText()
            } ?: error("Could not read selected .lrc file")

            val entity = SongLyricsEntity(
                songId = songId,
                rawLrc = content,
                sourceLabel = "Imported .lrc"
            )
            songDao.upsertLyrics(entity)
            entity
        }
    }

    suspend fun saveTypedLrc(song: SongEntity, rawLrc: String): Result<SongLyricsEntity> = withContext(Dispatchers.IO) {
        runCatching {
            val safeName = song.title.replace(Regex("[^a-zA-Z0-9._ -]"), "_").ifBlank { "song_${song.id}" }
            val fileName = "$safeName.lrc"

            // Save a real .lrc file under Documents/Sonora/Lyrics
            runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val resolver = context.contentResolver
                    val collection = MediaStore.Files.getContentUri("external")
                    resolver.delete(
                        collection,
                        "${MediaStore.MediaColumns.DISPLAY_NAME} = ? AND ${MediaStore.MediaColumns.RELATIVE_PATH} LIKE ?",
                        arrayOf(fileName, "%Sonora/Lyrics%")
                    )
                    val values = ContentValues().apply {
                        put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                        put(MediaStore.MediaColumns.MIME_TYPE, "text/plain")
                        put(MediaStore.MediaColumns.RELATIVE_PATH, "${Environment.DIRECTORY_DOCUMENTS}/Sonora/Lyrics")
                    }
                    resolver.insert(collection, values)?.let { uri ->
                        resolver.openOutputStream(uri)?.use { it.write(rawLrc.toByteArray(Charsets.UTF_8)) }
                    }
                } else {
                    val dir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS), "Sonora/Lyrics")
                    dir.mkdirs()
                    File(dir, fileName).writeText(rawLrc, Charsets.UTF_8)
                }
            }

            val entity = SongLyricsEntity(
                songId = song.id,
                rawLrc = rawLrc,
                sourceLabel = fileName
            )
            songDao.upsertLyrics(entity)
            entity
        }
    }

    suspend fun clearLyrics(songId: Long) {
        songDao.deleteLyrics(songId)
    }
}
