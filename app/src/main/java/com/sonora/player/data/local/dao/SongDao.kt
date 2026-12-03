package com.sonora.player.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.sonora.player.data.local.entity.AlbumEntity
import com.sonora.player.data.local.entity.ArtistEntity
import com.sonora.player.data.local.entity.GenreAliasEntity
import com.sonora.player.data.local.entity.GenreEntity
import com.sonora.player.data.local.entity.HiddenSongEntity
import com.sonora.player.data.local.entity.LikeEntity
import com.sonora.player.data.local.entity.RecentSearchEntity
import com.sonora.player.data.local.entity.SongEntity
import com.sonora.player.data.local.entity.SongLyricsEntity
import com.sonora.player.data.local.entity.SongMetadataOverrideEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SongDao {

    @Query("""
        SELECT s.* FROM songs s
        WHERE s.id NOT IN (SELECT songId FROM hidden_songs)
        AND s.durationMs >= :minDurationMs
        ORDER BY s.title COLLATE NOCASE ASC
    """)
    fun observeVisibleSongs(minDurationMs: Long): Flow<List<SongEntity>>

    @Query("""
        SELECT s.* FROM songs s
        WHERE s.id NOT IN (SELECT songId FROM hidden_songs)
        AND s.durationMs >= :minDurationMs
    """)
    suspend fun getVisibleSongsSync(minDurationMs: Long): List<SongEntity>

    @Query("SELECT * FROM songs")
    suspend fun getAllSongsSync(): List<SongEntity>

    @Query("SELECT * FROM songs WHERE id = :songId LIMIT 1")
    suspend fun getSongById(songId: Long): SongEntity?

    @Query("SELECT * FROM songs WHERE id IN (:ids)")
    suspend fun getSongsByIds(ids: List<Long>): List<SongEntity>

    @Query("""
        SELECT s.* FROM songs s
        WHERE s.id NOT IN (SELECT songId FROM hidden_songs)
        AND s.durationMs >= :minDurationMs
        ORDER BY s.dateAdded DESC
        LIMIT :limit
    """)
    fun observeRecentlyAdded(minDurationMs: Long, limit: Int): Flow<List<SongEntity>>

    @Query("SELECT * FROM songs WHERE artistName = :artistName AND id NOT IN (SELECT songId FROM hidden_songs) ORDER BY albumName, trackNumber")
    fun observeSongsByArtist(artistName: String): Flow<List<SongEntity>>

    @Query("SELECT * FROM songs WHERE albumId = :albumId AND id NOT IN (SELECT songId FROM hidden_songs) ORDER BY trackNumber, title")
    fun observeSongsByAlbum(albumId: Long): Flow<List<SongEntity>>

    @Query("SELECT * FROM songs WHERE genre = :genre AND id NOT IN (SELECT songId FROM hidden_songs) ORDER BY title COLLATE NOCASE ASC")
    fun observeSongsByGenre(genre: String): Flow<List<SongEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSongs(songs: List<SongEntity>)

    @Query("DELETE FROM songs WHERE id NOT IN (:activeIds)")
    suspend fun deleteMissingSongs(activeIds: List<Long>)

    @Query("DELETE FROM songs")
    suspend fun deleteAllSongs()

    // Artists, Albums, Genres
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertArtists(artists: List<ArtistEntity>)

    @Query("DELETE FROM artists")
    suspend fun clearArtists()

    @Query("SELECT * FROM artists ORDER BY name COLLATE NOCASE ASC")
    fun observeArtists(): Flow<List<ArtistEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAlbums(albums: List<AlbumEntity>)

    @Query("DELETE FROM albums")
    suspend fun clearAlbums()

    @Query("SELECT * FROM albums ORDER BY title COLLATE NOCASE ASC")
    fun observeAlbums(): Flow<List<AlbumEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGenres(genres: List<GenreEntity>)

    @Query("DELETE FROM genres")
    suspend fun clearGenres()

    @Query("SELECT * FROM genres ORDER BY songCount DESC, name COLLATE NOCASE ASC")
    fun observeGenres(): Flow<List<GenreEntity>>

    @Query("SELECT * FROM genre_aliases")
    suspend fun getGenreAliases(): List<GenreAliasEntity>

    @Query("SELECT * FROM genre_aliases")
    fun observeGenreAliases(): Flow<List<GenreAliasEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGenreAlias(alias: GenreAliasEntity)

    @Query("UPDATE songs SET genre = :newGenre WHERE genre = :oldGenre")
    suspend fun renameGenreInSongs(oldGenre: String, newGenre: String)

    // Likes
    @Query("SELECT songId FROM likes")
    fun observeLikedSongIds(): Flow<List<Long>>

    @Query("SELECT songId FROM likes")
    suspend fun getLikedSongIdsSync(): List<Long>

    @Query("SELECT EXISTS(SELECT 1 FROM likes WHERE songId = :songId)")
    suspend fun isLiked(songId: Long): Boolean

    @Query("""
        SELECT s.* FROM songs s
        INNER JOIN likes l ON s.id = l.songId
        WHERE s.id NOT IN (SELECT songId FROM hidden_songs)
        ORDER BY l.likedAt DESC
    """)
    fun observeLikedSongs(): Flow<List<SongEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun likeSong(like: LikeEntity)

    @Query("DELETE FROM likes WHERE songId = :songId")
    suspend fun unlikeSong(songId: Long)

    // Hidden songs
    @Query("SELECT s.* FROM songs s INNER JOIN hidden_songs h ON s.id = h.songId ORDER BY h.hiddenAt DESC")
    fun observeHiddenSongs(): Flow<List<SongEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun hideSong(hidden: HiddenSongEntity)

    @Query("DELETE FROM hidden_songs WHERE songId = :songId")
    suspend fun unhideSong(songId: Long)

    @Query("SELECT songId FROM hidden_songs")
    suspend fun getHiddenSongIdsSync(): List<Long>

    // Recent searches
    @Query("SELECT * FROM recent_searches ORDER BY searchedAt DESC LIMIT 12")
    fun observeRecentSearches(): Flow<List<RecentSearchEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveRecentSearch(entry: RecentSearchEntity)

    @Query("DELETE FROM recent_searches")
    suspend fun clearRecentSearches()

    // Metadata Overrides (permanent edits)
    @Query("SELECT * FROM song_metadata_overrides")
    suspend fun getAllMetadataOverridesSync(): List<SongMetadataOverrideEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMetadataOverride(override: SongMetadataOverrideEntity)

    @Query("UPDATE songs SET title = :title, artistName = :artistName, albumName = :albumName, genre = :genre, albumArtUri = COALESCE(:albumArtUri, albumArtUri) WHERE id = :songId")
    suspend fun updateSongMetadata(songId: Long, title: String, artistName: String, albumName: String, genre: String, albumArtUri: String?)

    // Lyrics
    @Query("SELECT * FROM song_lyrics WHERE songId = :songId LIMIT 1")
    fun observeLyrics(songId: Long): Flow<SongLyricsEntity?>

    @Query("SELECT * FROM song_lyrics WHERE songId = :songId LIMIT 1")
    suspend fun getLyricsSync(songId: Long): SongLyricsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLyrics(lyrics: SongLyricsEntity)

    @Query("DELETE FROM song_lyrics WHERE songId = :songId")
    suspend fun deleteLyrics(songId: Long)

    @Transaction
    suspend fun replaceCatalog(
        songs: List<SongEntity>,
        artists: List<ArtistEntity>,
        albums: List<AlbumEntity>,
        genres: List<GenreEntity>
    ) {
        if (songs.isEmpty()) {
            deleteAllSongs()
        } else {
            upsertSongs(songs)
            deleteMissingSongs(songs.map { it.id })
        }
        clearArtists()
        upsertArtists(artists)
        clearAlbums()
        upsertAlbums(albums)
        clearGenres()
        upsertGenres(genres)
    }
}
