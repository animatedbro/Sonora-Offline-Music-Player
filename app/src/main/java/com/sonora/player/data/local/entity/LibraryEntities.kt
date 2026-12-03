package com.sonora.player.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "artists",
    indices = [Index(value = ["name"])]
)
data class ArtistEntity(
    @PrimaryKey val id: Long,
    val name: String,
    val songCount: Int,
    val albumCount: Int
)

@Entity(
    tableName = "albums",
    indices = [Index(value = ["title"]), Index(value = ["artistName"])]
)
data class AlbumEntity(
    @PrimaryKey val id: Long,
    val title: String,
    val artistId: Long,
    val artistName: String,
    val year: Int,
    val artUri: String?,
    val songCount: Int
)

@Entity(tableName = "genres")
data class GenreEntity(
    @PrimaryKey val name: String,
    val songCount: Int,
    val gradientSeed: Int
)

@Entity(tableName = "genre_aliases")
data class GenreAliasEntity(
    @PrimaryKey val rawGenre: String,
    val canonicalGenre: String
)

@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String = "",
    val coverArtUri: String? = null,
    val gradientIndex: Int = 0,
    val useCollageCover: Boolean = true,
    val headerStyle: String = "BUBBLY_HERO",
    val browseStyle: String = "BUBBLY_CARDS",
    val iconStyle: String = "COLLAGE_4",
    val motionStyle: String = "BOKEH_DRIFT",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "playlist_songs",
    primaryKeys = ["playlistId", "songId"],
    foreignKeys = [
        ForeignKey(
            entity = PlaylistEntity::class,
            parentColumns = ["id"],
            childColumns = ["playlistId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["playlistId", "position"]), Index(value = ["songId"])]
)
data class PlaylistSongCrossRef(
    val playlistId: Long,
    val songId: Long,
    val position: Int,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "likes")
data class LikeEntity(
    @PrimaryKey val songId: Long,
    val likedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "hidden_songs")
data class HiddenSongEntity(
    @PrimaryKey val songId: Long,
    val hiddenAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "recent_searches")
data class RecentSearchEntity(
    @PrimaryKey val query: String,
    val searchedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "song_lyrics")
data class SongLyricsEntity(
    @PrimaryKey val songId: Long,
    val rawLrc: String,
    val sourceLabel: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "song_metadata_overrides")
data class SongMetadataOverrideEntity(
    @PrimaryKey val songId: Long,
    val title: String,
    val artistName: String,
    val albumName: String,
    val genre: String,
    val albumArtUri: String? = null,
    val updatedAt: Long = System.currentTimeMillis()
)
