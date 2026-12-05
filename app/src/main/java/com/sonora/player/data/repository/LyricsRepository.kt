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

    suspend fun loadEmbeddedLyrics(song: SongEntity): SongLyricsEntity? = withContext(Dispatchers.IO) {
        runCatching {
            val bytes = context.contentResolver.openInputStream(Uri.parse(song.contentUri))?.use { stream ->
                val maxRead = 1024 * 1024 * 2 // Inspect first 2MB for metadata headers
                val buf = ByteArray(65536)
                val out = java.io.ByteArrayOutputStream()
                var total = 0
                while (total < maxRead) {
                    val n = stream.read(buf)
                    if (n <= 0) break
                    out.write(buf, 0, n)
                    total += n
                }
                out.toByteArray()
            } ?: return@runCatching null

            val raw = parseEmbeddedLyricsFromBytes(bytes)?.trim()?.takeIf { it.isNotBlank() } ?: return@runCatching null
            val entity = SongLyricsEntity(
                songId = song.id,
                rawLrc = raw,
                sourceLabel = "Embedded"
            )
            songDao.upsertLyrics(entity)
            entity
        }.getOrNull()
    }

    private fun parseEmbeddedLyricsFromBytes(data: ByteArray): String? {
        if (data.size < 16) return null
        // 1. Check ID3v2 ("ID3") USLT frame
        if (data[0] == 'I'.code.toByte() && data[1] == 'D'.code.toByte() && data[2] == '3'.code.toByte()) {
            val tagSize = ((data[6].toInt() and 0x7F) shl 21) or
                ((data[7].toInt() and 0x7F) shl 14) or
                ((data[8].toInt() and 0x7F) shl 7) or
                (data[9].toInt() and 0x7F)
            var pos = 10
            val limit = minOf(data.size - 10, 10 + tagSize)
            while (pos + 10 < limit) {
                val frameId = String(data, pos, 4, Charsets.ISO_8859_1)
                if (frameId.all { it == '\u0000' }) break
                val frameSize = ((data[pos + 4].toInt() and 0xFF) shl 24) or
                    ((data[pos + 5].toInt() and 0xFF) shl 16) or
                    ((data[pos + 6].toInt() and 0xFF) shl 8) or
                    (data[pos + 7].toInt() and 0xFF)
                if (frameSize <= 0 || pos + 10 + frameSize > data.size) break
                if (frameId == "USLT") {
                    val payloadStart = pos + 10
                    val encoding = data[payloadStart].toInt() and 0xFF
                    // Skip 1 byte encoding + 3 bytes language
                    var textStart = payloadStart + 4
                    val frameEnd = payloadStart + frameSize
                    // Skip content descriptor up to null terminator
                    if (encoding == 1 || encoding == 2) {
                        while (textStart + 1 < frameEnd && !(data[textStart] == 0.toByte() && data[textStart + 1] == 0.toByte())) {
                            textStart += 2
                        }
                        textStart += 2
                    } else {
                        while (textStart < frameEnd && data[textStart] != 0.toByte()) textStart++
                        textStart += 1
                    }
                    if (textStart < frameEnd) {
                        val charset = when (encoding) {
                            1 -> Charsets.UTF_16
                            2 -> Charsets.UTF_16BE
                            3 -> Charsets.UTF_8
                            else -> Charsets.ISO_8859_1
                        }
                        return String(data, textStart, frameEnd - textStart, charset).trim('\u0000', ' ')
                    }
                }
                pos += 10 + frameSize
            }
        }

        // 2. Scan for Vorbis/FLAC "LYRICS=" or "UNSYNCEDLYRICS="
        val text = String(data, Charsets.UTF_8)
        for (marker in listOf("LYRICS=", "UNSYNCEDLYRICS=", "lyrics=", "unsyncedlyrics=")) {
            val idx = text.indexOf(marker)
            if (idx >= 4) {
                val lenIdx = idx - 4
                val commentLen = (data[lenIdx].toInt() and 0xFF) or
                    ((data[lenIdx + 1].toInt() and 0xFF) shl 8) or
                    ((data[lenIdx + 2].toInt() and 0xFF) shl 16) or
                    ((data[lenIdx + 3].toInt() and 0xFF) shl 24)
                if (commentLen in (marker.length + 2)..200_000 && lenIdx + 4 + commentLen <= data.size) {
                    val full = String(data, lenIdx + 4, commentLen, Charsets.UTF_8)
                    return full.substringAfter('=')
                }
            }
        }

        // 3. Scan for MP4/M4A "©lyr" atom
        val lyrMarker = byteArrayOf(0xA9.toByte(), 'l'.code.toByte(), 'y'.code.toByte(), 'r'.code.toByte())
        for (i in 4 until data.size - 24) {
            if (data[i] == lyrMarker[0] && data[i + 1] == lyrMarker[1] && data[i + 2] == lyrMarker[2] && data[i + 3] == lyrMarker[3]) {
                // Look for "data" sub-atom within next 16 bytes
                for (j in i + 4 until minOf(i + 20, data.size - 12)) {
                    if (data[j] == 'd'.code.toByte() && data[j + 1] == 'a'.code.toByte() && data[j + 2] == 't'.code.toByte() && data[j + 3] == 'a'.code.toByte()) {
                        val atomSize = ((data[j - 4].toInt() and 0xFF) shl 24) or
                            ((data[j - 3].toInt() and 0xFF) shl 16) or
                            ((data[j - 2].toInt() and 0xFF) shl 8) or
                            (data[j - 1].toInt() and 0xFF)
                        val strStart = j + 12
                        val strLen = atomSize - 16
                        if (strLen > 0 && strStart + strLen <= data.size) {
                            return String(data, strStart, strLen, Charsets.UTF_8)
                        }
                    }
                }
            }
        }
        return null
    }

}
