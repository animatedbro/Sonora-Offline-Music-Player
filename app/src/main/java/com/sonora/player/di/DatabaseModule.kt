package com.sonora.player.di

import android.content.Context
import androidx.room.Room
import com.sonora.player.data.local.SonoraDatabase
import com.sonora.player.data.local.dao.PlayEventDao
import com.sonora.player.data.local.dao.PlaylistDao
import com.sonora.player.data.local.dao.SongDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): SonoraDatabase =
        Room.databaseBuilder(
            context,
            SonoraDatabase::class.java,
            "sonora_offline.db"
        ).fallbackToDestructiveMigration().build()

    @Provides
    fun provideSongDao(db: SonoraDatabase): SongDao = db.songDao()

    @Provides
    fun providePlaylistDao(db: SonoraDatabase): PlaylistDao = db.playlistDao()

    @Provides
    fun providePlayEventDao(db: SonoraDatabase): PlayEventDao = db.playEventDao()
}
