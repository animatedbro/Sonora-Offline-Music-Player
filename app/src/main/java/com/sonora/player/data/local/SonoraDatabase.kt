package com.sonora.player.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.sonora.player.data.local.dao.PlayEventDao
import com.sonora.player.data.local.dao.PlaylistDao
import com.sonora.player.data.local.dao.SongDao
import com.sonora.player.data.local.entity.AlbumEntity
import com.sonora.player.data.local.entity.ArtistEntity
import com.sonora.player.data.local.entity.DailyRecommendationEntity
import com.sonora.player.data.local.entity.GenreAliasEntity
import com.sonora.player.data.local.entity.GenreEntity
import com.sonora.player.data.local.entity.HiddenSongEntity
import com.sonora.player.data.local.entity.LikeEntity
import com.sonora.player.data.local.entity.MonthlyStatsCacheEntity
import com.sonora.player.data.local.entity.PlayEventEntity
import com.sonora.player.data.local.entity.PlaybackSource
import com.sonora.player.data.local.entity.PlaylistEntity
import com.sonora.player.data.local.entity.PlaylistSongCrossRef
import com.sonora.player.data.local.entity.RecentSearchEntity
import com.sonora.player.data.local.entity.SongEntity
import com.sonora.player.data.local.entity.SongLyricsEntity
import com.sonora.player.data.local.entity.SongMetadataOverrideEntity
import com.sonora.player.data.local.entity.WrappedArchiveEntity

class SonoraConverters {
    @TypeConverter
    fun fromPlaybackSource(source: PlaybackSource): String = source.name

    @TypeConverter
    fun toPlaybackSource(value: String): PlaybackSource =
        runCatching { PlaybackSource.valueOf(value) }.getOrDefault(PlaybackSource.QUEUE)
}

@Database(
    entities = [
        SongEntity::class,
        SongLyricsEntity::class,
        SongMetadataOverrideEntity::class,
        ArtistEntity::class,
        AlbumEntity::class,
        GenreEntity::class,
        GenreAliasEntity::class,
        PlaylistEntity::class,
        PlaylistSongCrossRef::class,
        LikeEntity::class,
        HiddenSongEntity::class,
        RecentSearchEntity::class,
        PlayEventEntity::class,
        DailyRecommendationEntity::class,
        MonthlyStatsCacheEntity::class,
        WrappedArchiveEntity::class
    ],
    version = 6,
    exportSchema = true
)
@TypeConverters(SonoraConverters::class)
abstract class SonoraDatabase : RoomDatabase() {
    abstract fun songDao(): SongDao
    abstract fun playlistDao(): PlaylistDao
    abstract fun playEventDao(): PlayEventDao
}
