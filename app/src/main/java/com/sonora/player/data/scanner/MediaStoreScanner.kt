package com.sonora.player.data.scanner

import android.content.ContentUris
import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.provider.DocumentsContract
import android.provider.MediaStore
import com.sonora.player.data.preferences.UserPreferencesRepository
import java.io.FileOutputStream
import com.sonora.player.data.local.dao.SongDao
import com.sonora.player.data.local.entity.AlbumEntity
import com.sonora.player.data.local.entity.ArtistEntity
import com.sonora.player.data.local.entity.GenreEntity
import com.sonora.player.data.local.entity.SongEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.abs

@Singleton
class MediaStoreScanner @Inject constructor(
    @ApplicationContext private val context: Context,
    private val songDao: SongDao,
    private val artworkGenerator: ProceduralArtworkGenerator,
    private val prefsRepo: UserPreferencesRepository
) {
    private val supportedExtensions = setOf("mp3", "m4a", "aac", "flac", "wav", "ogg", "opus", "wma", "alac", "aiff", "eac3", "ec3", "ac3", "dsf", "dff")

    suspend fun scanLibrary(forceFullRescan: Boolean = false): Int = withContext(Dispatchers.IO) {
        val existingById = if (forceFullRescan) emptyMap() else songDao.getAllSongsSync().associateBy { it.id }
        val customAliases = songDao.getGenreAliases()
            .associate { it.rawGenre.lowercase() to it.canonicalGenre }
        val metadataOverrides = songDao.getAllMetadataOverridesSync().associateBy { it.songId }

        val mediaStoreGenres = queryMediaStoreGenreMap()
        val scannedSongs = mutableListOf<SongEntity>()

        val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        } else {
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        }

        val projection = mutableListOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST_ID,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.YEAR,
            MediaStore.Audio.Media.TRACK,
            MediaStore.Audio.Media.DATA,
            MediaStore.Audio.Media.DATE_ADDED,
            MediaStore.Audio.Media.DATE_MODIFIED,
            MediaStore.Audio.Media.SIZE,
            MediaStore.Audio.Media.MIME_TYPE,
            MediaStore.Audio.Media.DISPLAY_NAME
        ).apply {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                add(MediaStore.Audio.Media.GENRE)
            }
        }.toTypedArray()

        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0 OR ${MediaStore.Audio.Media.MIME_TYPE} LIKE 'audio/%'"

        context.contentResolver.query(
            collection,
            projection,
            selection,
            null,
            "${MediaStore.Audio.Media.DATE_ADDED} DESC"
        )?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistIdCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST_ID)
            val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val albumIdCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
            val albumCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val durationCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val yearCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.YEAR)
            val trackCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TRACK)
            val dataCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)
            val dateAddedCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_ADDED)
            val dateModCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_MODIFIED)
            val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.SIZE)
            val mimeCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.MIME_TYPE)
            val displayCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DISPLAY_NAME)
            val genreCol = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                cursor.getColumnIndex(MediaStore.Audio.Media.GENRE)
            } else -1

            while (cursor.moveToNext()) {
                val filePath = cursor.getString(dataCol) ?: ""
                val displayName = cursor.getString(displayCol) ?: File(filePath).name
                val ext = displayName.substringAfterLast('.', "").lowercase()
                if (ext !in supportedExtensions) continue
                if (filePath.isNotEmpty() && !File(filePath).exists()) continue

                val id = cursor.getLong(idCol)
                val dateModified = cursor.getLong(dateModCol)
                val existing = existingById[id]

                val override = metadataOverrides[id]
                // Incremental fast path: skip MMR if file has not been modified
                if (existing != null && existing.dateModified == dateModified) {
                    val base = if (override != null) {
                        existing.copy(
                            title = override.title,
                            artistName = override.artistName,
                            albumName = override.albumName,
                            genre = override.genre,
                            albumArtUri = override.albumArtUri ?: existing.albumArtUri
                        )
                    } else existing
                    val normalizedGenre = GenreNormalizer.normalize(base.genre, customAliases)
                    scannedSongs.add(if (normalizedGenre != base.genre) base.copy(genre = normalizedGenre) else base)
                    continue
                }

                val contentUri = ContentUris.withAppendedId(collection, id)
                val rawTitle = cursor.getString(titleCol)?.trim().orEmpty()
                val title = if (rawTitle.isNotBlank() && !rawTitle.equals("<unknown>", true)) {
                    rawTitle
                } else {
                    displayName.substringBeforeLast('.').ifBlank { "Untitled Track" }
                }

                val rawArtist = cursor.getString(artistCol)?.trim().orEmpty()
                val artistName = if (rawArtist.isNotBlank() && !rawArtist.equals("<unknown>", true)) {
                    rawArtist
                } else "Unknown Artist"

                val rawAlbum = cursor.getString(albumCol)?.trim().orEmpty()
                val albumName = if (rawAlbum.isNotBlank() && !rawAlbum.equals("<unknown>", true)) {
                    rawAlbum
                } else "Unknown Album"

                val albumId = cursor.getLong(albumIdCol)
                val artistId = cursor.getLong(artistIdCol)
                val durationMs = cursor.getLong(durationCol).coerceAtLeast(0L)
                val year = cursor.getInt(yearCol).coerceAtLeast(0)
                val trackNumber = cursor.getInt(trackCol) % 1000
                val dateAdded = cursor.getLong(dateAddedCol)
                val sizeBytes = cursor.getLong(sizeCol)
                val mimeType = cursor.getString(mimeCol) ?: "audio/*"

                // Genre resolution: MediaStore API 30+ -> MediaStore Genres table -> MediaMetadataRetriever -> "Unknown Genre"
                val msGenre = if (genreCol >= 0) cursor.getString(genreCol) else null
                val rawGenre = msGenre?.takeIf { it.isNotBlank() }
                    ?: mediaStoreGenres[id]
                    ?: extractGenreViaRetriever(contentUri)
                val genre = GenreNormalizer.normalize(rawGenre, customAliases)

                val albumArtUri = resolveAlbumArtUri(albumId, contentUri, title)

                val finalTitle = override?.title ?: title
                val finalArtist = override?.artistName ?: artistName
                val finalAlbum = override?.albumName ?: albumName
                val finalGenre = override?.genre ?: genre
                val finalArtUri = override?.albumArtUri ?: albumArtUri
                scannedSongs.add(
                    SongEntity(
                        id = id,
                        title = finalTitle,
                        artistId = artistId,
                        artistName = finalArtist,
                        albumId = albumId,
                        albumName = finalAlbum,
                        genre = finalGenre,
                        durationMs = durationMs,
                        year = year,
                        trackNumber = trackNumber,
                        contentUri = contentUri.toString(),
                        filePath = filePath,
                        albumArtUri = finalArtUri,
                        dateAdded = dateAdded,
                        dateModified = dateModified,
                        sizeBytes = sizeBytes,
                        mimeType = mimeType
                    )
                )
            }
        }

        // Thoroughly scan user-selected custom music folders (including subfolders) for any tracks missed by MediaStore
        val customFolders = prefsRepo.getSnapshot().customMusicFolders
        if (customFolders.isNotEmpty()) {
            val seenPaths = scannedSongs.map { it.filePath.lowercase() }.toMutableSet()
            val seenNameSizes = scannedSongs.map { "${File(it.filePath).name.lowercase()}|${it.sizeBytes}" }.toMutableSet()
            customFolders.forEach { folderUriStr ->
                scanCustomFolderTree(
                    treeUriStr = folderUriStr,
                    seenPaths = seenPaths,
                    seenNameSizes = seenNameSizes,
                    customAliases = customAliases,
                    metadataOverrides = metadataOverrides,
                    outSongs = scannedSongs
                )
            }
        }

        val artists = scannedSongs.groupBy { it.artistName }.map { (name, list) ->
            ArtistEntity(
                id = list.first().artistId,
                name = name,
                songCount = list.size,
                albumCount = list.map { it.albumId }.distinct().size
            )
        }

        val albums = scannedSongs.groupBy { it.albumId }.map { (albumId, list) ->
            val first = list.first()
            AlbumEntity(
                id = albumId,
                title = first.albumName,
                artistId = first.artistId,
                artistName = first.artistName,
                year = list.maxOfOrNull { it.year } ?: 0,
                artUri = first.albumArtUri,
                songCount = list.size
            )
        }

        val genres = scannedSongs.groupBy { it.genre }.map { (genreName, list) ->
            GenreEntity(
                name = genreName,
                songCount = list.size,
                gradientSeed = abs(genreName.hashCode())
            )
        }

        songDao.replaceCatalog(scannedSongs, artists, albums, genres)
        scannedSongs.size
    }

    private fun resolveAlbumArtUri(albumId: Long, songUri: Uri, title: String): String {
        val candidate = ContentUris.withAppendedId(
            Uri.parse("content://media/external/audio/albumart"),
            albumId
        )
        val hasEmbedded = runCatching {
            context.contentResolver.openInputStream(candidate)?.use { it.available() > 0 } ?: false
        }.getOrDefault(false)

        if (hasEmbedded) return candidate.toString()

        // Fallback: check embedded picture via MediaMetadataRetriever
        val hasRetrieverArt = runCatching {
            val mmr = MediaMetadataRetriever()
            mmr.setDataSource(context, songUri)
            val pic = mmr.embeddedPicture
            mmr.release()
            pic != null && pic.isNotEmpty()
        }.getOrDefault(false)

        if (hasRetrieverArt) return candidate.toString()

        // Procedural unique artwork from song title hash
        return artworkGenerator.getOrCreateArtworkUri(title)
    }

    private fun extractGenreViaRetriever(uri: Uri): String? = runCatching {
        val mmr = MediaMetadataRetriever()
        mmr.setDataSource(context, uri)
        val genre = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_GENRE)
        mmr.release()
        genre
    }.getOrNull()

    @Suppress("DEPRECATION")
    private fun queryMediaStoreGenreMap(): Map<Long, String> {
        val result = mutableMapOf<Long, String>()
        runCatching {
            val genresUri = MediaStore.Audio.Genres.EXTERNAL_CONTENT_URI
            context.contentResolver.query(
                genresUri,
                arrayOf(MediaStore.Audio.Genres._ID, MediaStore.Audio.Genres.NAME),
                null,
                null,
                null
            )?.use { genreCursor ->
                val gIdCol = genreCursor.getColumnIndexOrThrow(MediaStore.Audio.Genres._ID)
                val gNameCol = genreCursor.getColumnIndexOrThrow(MediaStore.Audio.Genres.NAME)
                while (genreCursor.moveToNext()) {
                    val genreId = genreCursor.getLong(gIdCol)
                    val genreName = genreCursor.getString(gNameCol) ?: continue
                    val membersUri = MediaStore.Audio.Genres.Members.getContentUri("external", genreId)
                    context.contentResolver.query(
                        membersUri,
                        arrayOf(MediaStore.Audio.Genres.Members.AUDIO_ID),
                        null,
                        null,
                        null
                    )?.use { mCursor ->
                        val aIdCol = mCursor.getColumnIndexOrThrow(MediaStore.Audio.Genres.Members.AUDIO_ID)
                        while (mCursor.moveToNext()) {
                            result.putIfAbsent(mCursor.getLong(aIdCol), genreName)
                        }
                    }
                }
            }
        }
        return result
    }

    private fun scanCustomFolderTree(
        treeUriStr: String,
        seenPaths: MutableSet<String>,
        seenNameSizes: MutableSet<String>,
        customAliases: Map<String, String>,
        metadataOverrides: Map<Long, com.sonora.player.data.local.entity.SongMetadataOverrideEntity>,
        outSongs: MutableList<SongEntity>
    ) {
        val treeUri = runCatching { Uri.parse(treeUriStr) }.getOrNull() ?: return
        val rootDocId = runCatching { DocumentsContract.getTreeDocumentId(treeUri) }.getOrNull() ?: return
        val folderArtDir = File(context.filesDir, "folder_art").apply { mkdirs() }

        val queue = ArrayDeque<String>()
        queue.add(rootDocId)
        val visitedDirs = mutableSetOf<String>()

        while (queue.isNotEmpty()) {
            val dirId = queue.removeFirst()
            if (!visitedDirs.add(dirId)) continue

            val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, dirId)
            val projection = arrayOf(
                DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                DocumentsContract.Document.COLUMN_MIME_TYPE,
                DocumentsContract.Document.COLUMN_SIZE,
                DocumentsContract.Document.COLUMN_LAST_MODIFIED
            )

            runCatching {
                context.contentResolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
                    val idCol = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                    val nameCol = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                    val mimeCol = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_MIME_TYPE)
                    val sizeCol = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_SIZE)
                    val modCol = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_LAST_MODIFIED)

                    while (cursor.moveToNext()) {
                        val docId = cursor.getString(idCol) ?: continue
                        val displayName = cursor.getString(nameCol) ?: continue
                        val mime = cursor.getString(mimeCol) ?: ""
                        val sizeBytes = cursor.getLong(sizeCol).coerceAtLeast(0L)
                        val dateModified = cursor.getLong(modCol).coerceAtLeast(0L) / 1000L

                        if (mime == DocumentsContract.Document.MIME_TYPE_DIR) {
                            queue.add(docId)
                            continue
                        }

                        val ext = displayName.substringAfterLast('.', "").lowercase()
                        val isAudio = mime.startsWith("audio/") || ext in supportedExtensions
                        if (!isAudio) continue

                        val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
                        val docUriStr = docUri.toString()
                        val nameSizeKey = "${displayName.lowercase()}|$sizeBytes"
                        if (docUriStr.lowercase() in seenPaths || (sizeBytes > 0 && nameSizeKey in seenNameSizes)) {
                            continue
                        }

                        val songId = -(abs(docUriStr.hashCode().toLong()) + 10_000L)
                        var title = displayName.substringBeforeLast('.').ifBlank { displayName }
                        var artistName = "Unknown Artist"
                        var albumName = "Unknown Album"
                        var durationMs = 0L
                        var year = 0
                        var trackNum = 0
                        var rawGenre: String? = null
                        var artUri: String? = null

                        val mmr = MediaMetadataRetriever()
                        runCatching {
                            mmr.setDataSource(context, docUri)
                            mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)?.takeIf { it.isNotBlank() }?.let { title = it }
                            mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)?.takeIf { it.isNotBlank() }?.let { artistName = it }
                            mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM)?.takeIf { it.isNotBlank() }?.let { albumName = it }
                            durationMs = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
                            year = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_YEAR)?.take(4)?.toIntOrNull() ?: 0
                            trackNum = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_CD_TRACK_NUMBER)?.substringBefore('/')?.toIntOrNull() ?: 0
                            rawGenre = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_GENRE)
                            val pic = mmr.embeddedPicture
                            if (pic != null && pic.isNotEmpty()) {
                                val artFile = File(folderArtDir, "${abs(songId)}.jpg")
                                if (!artFile.exists()) {
                                    FileOutputStream(artFile).use { it.write(pic) }
                                }
                                artUri = Uri.fromFile(artFile).toString()
                            }
                        }
                        runCatching { mmr.release() }

                        if (durationMs <= 0L) continue

                        val genre = GenreNormalizer.normalize(rawGenre, customAliases)
                        val override = metadataOverrides[songId]
                        val finalTitle = override?.title ?: title
                        val finalArtist = override?.artistName ?: artistName
                        val finalAlbum = override?.albumName ?: albumName
                        val finalGenre = override?.genre ?: genre
                        val finalArt = override?.albumArtUri ?: artUri ?: artworkGenerator.getOrCreateArtworkUri(finalTitle)
                        val artistId = abs(finalArtist.hashCode().toLong()) + 1_000_000L
                        val albumId = abs(finalAlbum.hashCode().toLong()) + 2_000_000L

                        seenPaths.add(docUriStr.lowercase())
                        if (sizeBytes > 0) seenNameSizes.add(nameSizeKey)

                        outSongs.add(
                            SongEntity(
                                id = songId,
                                title = finalTitle,
                                artistId = artistId,
                                artistName = finalArtist,
                                albumId = albumId,
                                albumName = finalAlbum,
                                genre = finalGenre,
                                durationMs = durationMs,
                                year = year,
                                trackNumber = trackNum,
                                contentUri = docUriStr,
                                filePath = docUriStr,
                                albumArtUri = finalArt,
                                dateAdded = System.currentTimeMillis() / 1000L,
                                dateModified = dateModified,
                                sizeBytes = sizeBytes,
                                mimeType = mime.ifBlank { "audio/*" }
                            )
                        )
                    }
                }
            }
        }
    }

}
