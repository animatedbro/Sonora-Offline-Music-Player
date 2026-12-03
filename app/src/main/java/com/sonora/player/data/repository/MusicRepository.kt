package com.sonora.player.data.repository

import com.sonora.player.data.local.dao.PlayEventDao
import com.sonora.player.data.local.dao.SongDao
import com.sonora.player.data.local.entity.AlbumEntity
import com.sonora.player.data.local.entity.ArtistEntity
import com.sonora.player.data.local.entity.GenreAliasEntity
import com.sonora.player.data.local.entity.GenreEntity
import com.sonora.player.data.local.entity.HiddenSongEntity
import com.sonora.player.data.local.entity.LikeEntity
import com.sonora.player.data.local.entity.RecentSearchEntity
import com.sonora.player.data.local.entity.SongEntity
import com.sonora.player.data.local.entity.SongMetadataOverrideEntity
import com.sonora.player.data.preferences.UserPreferencesRepository
import com.sonora.player.data.scanner.MediaStoreScanner
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MusicRepository @Inject constructor(
    private val songDao: SongDao,
    private val playEventDao: PlayEventDao,
    private val prefs: UserPreferencesRepository,
    private val scanner: MediaStoreScanner
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeVisibleSongs(): Flow<List<SongEntity>> =
        prefs.preferences.flatMapLatest { p ->
            songDao.observeVisibleSongs(p.minDurationSec * 1000L)
        }

    suspend fun getVisibleSongsSync(): List<SongEntity> {
        val minMs = prefs.getSnapshot().minDurationSec * 1000L
        return songDao.getVisibleSongsSync(minMs)
    }

    suspend fun getSongById(songId: Long): SongEntity? = songDao.getSongById(songId)

    suspend fun getSongsByIds(ids: List<Long>): List<SongEntity> =
        if (ids.isEmpty()) emptyList() else songDao.getSongsByIds(ids)

    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeRecentlyAdded(limit: Int = 15): Flow<List<SongEntity>> =
        prefs.preferences.flatMapLatest { p ->
            songDao.observeRecentlyAdded(p.minDurationSec * 1000L, limit)
        }

    fun observeRecentlyPlayed(limit: Int = 12): Flow<List<SongEntity>> =
        playEventDao.observeRecentlyPlayedSongs(limit)

    fun observePlayCounts(): Flow<Map<Long, Int>> =
        playEventDao.observeSongPlayCounts().map { list -> list.associate { it.songId to it.playCount } }

    fun observeLikedSongIds(): Flow<Set<Long>> =
        songDao.observeLikedSongIds().map { it.toSet() }

    fun observeLikedSongs(): Flow<List<SongEntity>> = songDao.observeLikedSongs()

    fun observeArtists(): Flow<List<ArtistEntity>> = songDao.observeArtists()

    fun observeAlbums(): Flow<List<AlbumEntity>> = songDao.observeAlbums()

    fun observeGenres(): Flow<List<GenreEntity>> = songDao.observeGenres()

    fun observeSongsByArtist(artistName: String): Flow<List<SongEntity>> =
        songDao.observeSongsByArtist(artistName)

    fun observeSongsByAlbum(albumId: Long): Flow<List<SongEntity>> =
        songDao.observeSongsByAlbum(albumId)

    fun observeSongsByGenre(genre: String): Flow<List<SongEntity>> =
        songDao.observeSongsByGenre(genre)

    fun observeHiddenSongs(): Flow<List<SongEntity>> = songDao.observeHiddenSongs()

    fun observeRecentSearches(): Flow<List<String>> =
        songDao.observeRecentSearches().map { list -> list.map { it.query } }

    suspend fun toggleLike(songId: Long) {
        if (songDao.isLiked(songId)) {
            songDao.unlikeSong(songId)
        } else {
            songDao.likeSong(LikeEntity(songId = songId))
        }
    }

    suspend fun setLiked(songId: Long, liked: Boolean) {
        if (liked) songDao.likeSong(LikeEntity(songId = songId))
        else songDao.unlikeSong(songId)
    }

    suspend fun hideSong(songId: Long) = songDao.hideSong(HiddenSongEntity(songId = songId))

    suspend fun unhideSong(songId: Long) = songDao.unhideSong(songId)

    suspend fun updateSongMetadata(
        songId: Long,
        title: String,
        artistName: String,
        albumName: String,
        genre: String,
        albumArtUri: String? = null
    ) {
        val cleanTitle = title.trim().ifBlank { "Untitled Track" }
        val cleanArtist = artistName.trim().ifBlank { "Unknown Artist" }
        val cleanAlbum = albumName.trim().ifBlank { "Unknown Album" }
        val cleanGenre = genre.trim().ifBlank { "Unknown Genre" }
        songDao.upsertMetadataOverride(
            SongMetadataOverrideEntity(
                songId = songId,
                title = cleanTitle,
                artistName = cleanArtist,
                albumName = cleanAlbum,
                genre = cleanGenre,
                albumArtUri = albumArtUri
            )
        )
        songDao.updateSongMetadata(songId, cleanTitle, cleanArtist, cleanAlbum, cleanGenre, albumArtUri)
        scanner.scanLibrary(forceFullRescan = false)
    }

    suspend fun mergeOrRenameGenre(oldGenre: String, newGenre: String) {
        val trimmed = newGenre.trim()
        if (trimmed.isBlank() || oldGenre == trimmed) return
        songDao.upsertGenreAlias(GenreAliasEntity(rawGenre = oldGenre.lowercase(), canonicalGenre = trimmed))
        songDao.renameGenreInSongs(oldGenre, trimmed)
        scanner.scanLibrary(forceFullRescan = false)
    }

    suspend fun saveSearchQuery(query: String) {
        val trimmed = query.trim()
        if (trimmed.isNotBlank()) {
            songDao.saveRecentSearch(RecentSearchEntity(query = trimmed))
        }
    }

    suspend fun clearRecentSearches() = songDao.clearRecentSearches()

    suspend fun scanLibrary(forceFullRescan: Boolean = false): Int =
        scanner.scanLibrary(forceFullRescan = forceFullRescan)

    suspend fun clearListeningHistory() {
        playEventDao.clearAllPlayEvents()
        playEventDao.clearMonthlyStatsCache()
    }
}
