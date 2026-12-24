package com.pasa.musicplayer.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "songs")
data class SongEntity(
    @PrimaryKey val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val uri: String,
    val path: String,
    val folder: String,
    val mediaStoreId: Long,
    val fingerprint: String,
    val sizeBytes: Long,
    val dateAddedMs: Long = 0L,
)

@Entity(tableName = "tags")
data class TagEntity(
    @PrimaryKey val id: Long,
    val name: String,
    val isSystem: Boolean,
)

@Entity(tableName = "song_tags", primaryKeys = ["songId", "tagId"])
data class SongTagEntity(
    val songId: Long,
    val tagId: Long,
)

@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey val id: Long,
    val name: String,
)

@Entity(tableName = "playlist_songs", primaryKeys = ["playlistId", "songId"])
data class PlaylistSongEntity(
    val playlistId: Long,
    val songId: Long,
    val position: Int,
)

@Entity(tableName = "queues")
data class QueueEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val currentIndex: Int,
    val positionMs: Long,
    val isSearchQueue: Boolean = false,
    val sortOrder: Int = 0,
    val isRecentQueue: Boolean = false,
)

@Entity(tableName = "queue_songs", primaryKeys = ["queueId", "position"])
data class QueueSongEntity(
    val queueId: Int,
    val songId: Long,
    val position: Int,
)

@Entity(tableName = "stations")
data class StationEntity(
    @PrimaryKey val id: Long,
    val name: String,
    val titleQuery: String,
    val minDurationMs: Long?,
    val maxDurationMs: Long?,
    val requiredTagIds: String,
    val excludedTagIds: String = "",
    val currentIndex: Int,
    val positionMs: Long,
)

@Entity(tableName = "station_songs", primaryKeys = ["stationId", "position"])
data class StationSongEntity(
    val stationId: Long,
    val songId: Long,
    val position: Int,
)

@Entity(tableName = "meta")
data class MetaEntity(
    @PrimaryKey val key: String,
    val value: String,
)
