package com.sonora.player.domain.lyrics

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.DocumentsContract
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import javax.inject.Inject
import javax.inject.Singleton

data class LrcMassProgress(
    val isRunning: Boolean = false,
    val scanned: Int = 0,
    val total: Int = 0,
    val downloaded: Int = 0,
    val skipped: Int = 0,
    val failed: Int = 0,
    val currentFile: String = "",
    val summary: String? = null
)

@Singleton
class LrclibMassDownloader @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val _progress = MutableStateFlow(LrcMassProgress())
    val progress: StateFlow<LrcMassProgress> = _progress.asStateFlow()

    private val audioExtensions = setOf("mp3", "m4a", "aac", "flac", "wav", "ogg", "opus", "wma", "alac", "eac3", "ac3")

    private data class AudioTarget(
        val parentDocId: String,
        val fileUri: Uri,
        val displayName: String,
        val baseName: String
    )

    suspend fun downloadForDirectory(treeUri: Uri) = withContext(Dispatchers.IO) {
        if (_progress.value.isRunning) return@withContext
        _progress.value = LrcMassProgress(isRunning = true, currentFile = "Scanning directory…")

        val rootDocId = runCatching { DocumentsContract.getTreeDocumentId(treeUri) }.getOrNull()
        if (rootDocId == null) {
            _progress.value = LrcMassProgress(isRunning = false, summary = "Could not open selected folder.")
            return@withContext
        }

        val audioTargets = mutableListOf<AudioTarget>()
        val existingLrcKeys = mutableSetOf<String>() // "parentDocId|baseNameLower"

        val queue = ArrayDeque<String>()
        queue.add(rootDocId)
        val visited = mutableSetOf<String>()

        while (queue.isNotEmpty()) {
            val dirId = queue.removeFirst()
            if (!visited.add(dirId)) continue

            val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, dirId)
            val projection = arrayOf(
                DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                DocumentsContract.Document.COLUMN_MIME_TYPE
            )
            runCatching {
                context.contentResolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
                    val idCol = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                    val nameCol = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                    val mimeCol = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_MIME_TYPE)

                    while (cursor.moveToNext()) {
                        val docId = cursor.getString(idCol) ?: continue
                        val name = cursor.getString(nameCol) ?: continue
                        val mime = cursor.getString(mimeCol) ?: ""

                        if (mime == DocumentsContract.Document.MIME_TYPE_DIR) {
                            queue.add(docId)
                        } else {
                            val ext = name.substringAfterLast('.', "").lowercase()
                            val base = name.substringBeforeLast('.')
                            if (ext == "lrc") {
                                existingLrcKeys.add("$dirId|${base.lowercase()}")
                            } else if (mime.startsWith("audio/") || ext in audioExtensions) {
                                val fileUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
                                audioTargets.add(AudioTarget(dirId, fileUri, name, base))
                            }
                        }
                    }
                }
            }
        }

        var downloaded = 0
        var skipped = 0
        var failed = 0
        val total = audioTargets.size

        audioTargets.forEachIndexed { idx, target ->
            _progress.value = LrcMassProgress(
                isRunning = true,
                scanned = idx + 1,
                total = total,
                downloaded = downloaded,
                skipped = skipped,
                failed = failed,
                currentFile = target.displayName
            )

            if ("${target.parentDocId}|${target.baseName.lowercase()}" in existingLrcKeys) {
                skipped++
                return@forEachIndexed
            }

            val meta = extractTags(target.fileUri, target.baseName)
            val lrcText = fetchFromLrclib(meta.title, meta.artist, meta.album, meta.durationSec)
            if (lrcText.isNullOrBlank()) {
                failed++
                return@forEachIndexed
            }

            val saved = saveLrcInSameDirectory(treeUri, target.parentDocId, "${target.baseName}.lrc", lrcText)
            if (saved) {
                downloaded++
                existingLrcKeys.add("${target.parentDocId}|${target.baseName.lowercase()}")
            } else {
                failed++
            }
        }

        _progress.value = LrcMassProgress(
            isRunning = false,
            scanned = total,
            total = total,
            downloaded = downloaded,
            skipped = skipped,
            failed = failed,
            currentFile = "",
            summary = "Done: $downloaded downloaded · $skipped already existed · $failed not found"
        )
    }

    private data class TrackMeta(val title: String, val artist: String, val album: String, val durationSec: Int)

    private fun extractTags(uri: Uri, fallbackName: String): TrackMeta {
        var title = fallbackName
        var artist = ""
        var album = ""
        var durationSec = 0
        val mmr = MediaMetadataRetriever()
        runCatching {
            mmr.setDataSource(context, uri)
            mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)?.takeIf { it.isNotBlank() }?.let { title = it }
            mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)?.takeIf { it.isNotBlank() }?.let { artist = it }
            mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM)?.takeIf { it.isNotBlank() }?.let { album = it }
            val ms = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
            durationSec = (ms / 1000L).toInt()
        }
        runCatching { mmr.release() }
        if (artist.isBlank() && " - " in fallbackName) {
            artist = fallbackName.substringBefore(" - ").trim()
            title = fallbackName.substringAfter(" - ").trim()
        }
        return TrackMeta(title.trim(), artist.trim(), album.trim(), durationSec)
    }

    suspend fun fetchSyncedOnlyForSong(title: String, artist: String, album: String, durationMs: Long): String? = withContext(Dispatchers.IO) {
        val durSec = (durationMs / 1000L).toInt()
        val raw = fetchFromLrclib(title, artist, album, durSec) ?: return@withContext null
        // Only return if it actually has synced timestamps
        if (Regex("""\[\d{1,3}:\d{2}""").containsMatchIn(raw)) raw else null
    }

    private fun cleanTitle(raw: String): String =
        raw.replace(Regex("""\s*[\(\[].*?[\)\]]"""), "").trim().ifBlank { raw }

    private fun fetchFromLrclib(title: String, artist: String, album: String, durationSec: Int): String? {
        val candidates = listOf(title, cleanTitle(title)).distinct().filter { it.isNotBlank() }

        // 1. Try exact /api/get with duration matching (original title, then cleaned title)
        if (artist.isNotBlank()) {
            for (t in candidates) {
                val urlStr = buildString {
                    append("https://lrclib.net/api/get?track_name=")
                    append(URLEncoder.encode(t, "UTF-8"))
                    append("&artist_name=")
                    append(URLEncoder.encode(artist, "UTF-8"))
                    if (album.isNotBlank() && t == title) {
                        append("&album_name=")
                        append(URLEncoder.encode(album, "UTF-8"))
                    }
                    if (durationSec > 0) {
                        append("&duration=")
                        append(durationSec)
                    }
                }
                val obj = httpGetJsonObject(urlStr)
                val synced = obj?.optString("syncedLyrics")?.takeIf { it.isNotBlank() && it != "null" }
                val plain = obj?.optString("plainLyrics")?.takeIf { it.isNotBlank() && it != "null" }
                if (synced != null) return synced
                if (plain != null) return plain
            }
        }

        // 2. Fallback to /api/search, picking the synced result closest to actual track duration
        val cleanT = candidates.lastOrNull() ?: title
        val query = listOf(artist, cleanT).filter { it.isNotBlank() }.joinToString(" ")
        if (query.isBlank()) return null
        val searchUrl = "https://lrclib.net/api/search?q=" + URLEncoder.encode(query, "UTF-8")
        val arr = httpGetJsonArray(searchUrl) ?: return null

        var bestSynced: String? = null
        var bestDiff = Double.MAX_VALUE
        for (i in 0 until arr.length()) {
            val item = arr.optJSONObject(i) ?: continue
            val synced = item.optString("syncedLyrics").takeIf { it.isNotBlank() && it != "null" } ?: continue
            val itemDur = item.optDouble("duration", -1.0)
            val diff = if (durationSec > 0 && itemDur > 0) kotlin.math.abs(itemDur - durationSec) else 0.0
            if (diff < bestDiff) {
                bestDiff = diff
                bestSynced = synced
            }
        }
        if (bestSynced != null && (durationSec <= 0 || bestDiff <= 8.0)) return bestSynced
        if (bestSynced != null) return bestSynced

        for (i in 0 until arr.length()) {
            val item = arr.optJSONObject(i) ?: continue
            val plain = item.optString("plainLyrics").takeIf { it.isNotBlank() && it != "null" }
            if (plain != null) return plain
        }
        return null
    }

    private fun httpGetJsonObject(urlStr: String): JSONObject? = runCatching {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 8000
            readTimeout = 8000
            setRequestProperty("User-Agent", "Sonora/1.1.0 (https://github.com/animatedbro/Sonora-Offline-Music-Player)")
        }
        try {
            if (conn.responseCode != 200) return@runCatching null
            val body = conn.inputStream.bufferedReader(Charsets.UTF_8).readText()
            JSONObject(body)
        } finally {
            conn.disconnect()
        }
    }.getOrNull()

    private fun httpGetJsonArray(urlStr: String): JSONArray? = runCatching {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 8000
            readTimeout = 8000
            setRequestProperty("User-Agent", "Sonora/1.1.0 (https://github.com/animatedbro/Sonora-Offline-Music-Player)")
        }
        try {
            if (conn.responseCode != 200) return@runCatching null
            val body = conn.inputStream.bufferedReader(Charsets.UTF_8).readText()
            JSONArray(body)
        } finally {
            conn.disconnect()
        }
    }.getOrNull()

    private fun saveLrcInSameDirectory(treeUri: Uri, parentDocId: String, fileName: String, content: String): Boolean = runCatching {
        val parentUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, parentDocId)
        val createdUri = DocumentsContract.createDocument(
            context.contentResolver,
            parentUri,
            "application/octet-stream",
            fileName
        ) ?: return@runCatching false

        context.contentResolver.openOutputStream(createdUri)?.use { out ->
            out.write(content.toByteArray(Charsets.UTF_8))
            out.flush()
        } ?: return@runCatching false
        true
    }.getOrDefault(false)
}
