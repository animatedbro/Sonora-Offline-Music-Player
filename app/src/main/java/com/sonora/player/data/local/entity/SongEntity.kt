package com.sonora.player.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "songs",
    indices = [
        Index(value = ["title"]),
        Index(value = ["artistName"]),
        Index(value = ["albumId"]),
        Index(value = ["genre"]),
        Index(value = ["dateAdded"])
    ]
)
data class SongEntity(
    @PrimaryKey val id: Long,
    val title: String,
    val artistId: Long,
    val artistName: String,
    val albumId: Long,
    val albumName: String,
    val genre: String,
    val durationMs: Long,
    val year: Int,
    val trackNumber: Int,
    val contentUri: String,
    val filePath: String,
    val albumArtUri: String?,
    val dateAdded: Long,
    val dateModified: Long,
    val sizeBytes: Long,
    val mimeType: String
)
