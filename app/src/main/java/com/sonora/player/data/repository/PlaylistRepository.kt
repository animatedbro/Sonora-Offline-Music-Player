package com.sonora.player.data.repository

import com.sonora.player.data.local.dao.PlayEventDao
import com.sonora.player.data.local.dao.PlaylistDao
import com.sonora.player.data.local.entity.PlaylistEntity
import com.sonora.player.data.local.entity.PlaylistSongCrossRef
import com.sonora.player.data.local.entity.SongEntity
import kotlinx.coroutines.flow.Flow
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

enum class SmartPlaylistType(val title: String, val subtitle: String) {
    MOST_PLAYED("Most Played", "Your all-time heavy rotation"),
    RECENTLY_PLAYED("Recently Played", "Where you left off"),
    ON_REPEAT("On Repeat", "Obsessions from the last 30 days"),
    NEVER_PLAYED("Never Played", "Uncharted corners of your library"),
    LATE_NIGHT("Late Night", "Tracks you spin after 9 PM")
}

@Singleton
class PlaylistRepository @Inject constructor(
    private val playlistDao: PlaylistDao,
    private val playEventDao: PlayEventDao
) {
    fun observePlaylists(): Flow<List<PlaylistEntity>> = playlistDao.observeAllPlaylists()

    fun observePlaylist(playlistId: Long): Flow<PlaylistEntity?> = playlistDao.observePlaylist(playlistId)

    fun observePlaylistSongs(playlistId: Long): Flow<List<SongEntity>> =
        playlistDao.observePlaylistSongs(playlistId)

    fun observeSmartPlaylistSongs(type: SmartPlaylistType): Flow<List<SongEntity>> = when (type) {
        SmartPlaylistType.MOST_PLAYED -> playEventDao.observeMostPlayedSongs(50)
        SmartPlaylistType.RECENTLY_PLAYED -> playEventDao.observeRecentlyPlayedSongs(50)
        SmartPlaylistType.ON_REPEAT -> {
            val since = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(30)
            playEventDao.observeOnRepeatSongs(since, 50)
        }
        SmartPlaylistType.NEVER_PLAYED -> playEventDao.observeNeverPlayedSongs()
        SmartPlaylistType.LATE_NIGHT -> playEventDao.observeLateNightSongs(50)
    }

    suspend fun createPlaylist(name: String): Long =
        playlistDao.insertPlaylist(PlaylistEntity(name = name.trim()))

    suspend fun createCustomPlaylist(
        name: String,
        description: String,
        coverArtUri: String?,
        gradientIndex: Int,
        useCollageCover: Boolean
    ): Long = playlistDao.insertPlaylist(
        PlaylistEntity(
            name = name.trim(),
            description = description.trim(),
            coverArtUri = coverArtUri,
            gradientIndex = gradientIndex,
            useCollageCover = useCollageCover
        )
    )

    suspend fun addSongsToPlaylist(playlistId: Long, songIds: List<Long>) {
        var nextPos = playlistDao.getNextPosition(playlistId)
        val refs = songIds.map { sId ->
            PlaylistSongCrossRef(playlistId = playlistId, songId = sId, position = nextPos++)
        }
        if (refs.isNotEmpty()) playlistDao.upsertPlaylistSongs(refs)
    }

    suspend fun updatePlaylistCustomization(
        playlistId: Long,
        name: String,
        description: String,
        coverArtUri: String?,
        gradientIndex: Int,
        useCollageCover: Boolean,
        headerStyle: String = "BUBBLY_HERO",
        browseStyle: String = "BUBBLY_CARDS",
        iconStyle: String = "COLLAGE_4",
        motionStyle: String = "BOKEH_DRIFT"
    ) {
        playlistDao.updatePlaylistCustomization(
            playlistId = playlistId,
            name = name.trim().ifBlank { "Playlist" },
            description = description.trim(),
            coverArtUri = coverArtUri,
            gradientIndex = gradientIndex,
            useCollageCover = useCollageCover,
            headerStyle = headerStyle,
            browseStyle = browseStyle,
            iconStyle = iconStyle,
            motionStyle = motionStyle
        )
    }

    suspend fun renamePlaylist(playlistId: Long, newName: String) {
        if (newName.isNotBlank()) playlistDao.renamePlaylist(playlistId, newName.trim())
    }

    suspend fun deletePlaylist(playlistId: Long) = playlistDao.deletePlaylist(playlistId)

    suspend fun addSongToPlaylist(playlistId: Long, songId: Long) {
        val pos = playlistDao.getNextPosition(playlistId)
        playlistDao.upsertPlaylistSong(
            PlaylistSongCrossRef(playlistId = playlistId, songId = songId, position = pos)
        )
    }

    suspend fun removeSongFromPlaylist(playlistId: Long, songId: Long) =
        playlistDao.removeSongFromPlaylist(playlistId, songId)

    suspend fun reorderPlaylist(playlistId: Long, orderedSongIds: List<Long>) =
        playlistDao.replacePlaylistOrder(playlistId, orderedSongIds)
}
