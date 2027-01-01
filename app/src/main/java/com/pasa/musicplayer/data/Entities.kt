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
    val dateModifiedMs: Long = 0L,
    val copyPaths: String = "",
    val originalTitle: String = "",
    val mimeType: String = "",
    val year: Int = 0,
    val genre: String = "",
    val bitrateKbps: Int = 0,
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
    val shuffleEnabled: Boolean = false,
    val repeatMode: Int = 0,
    val playbackSpeed: Float = 1f,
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
    val minUserTagCount: Int? = null,
    val maxUserTagCount: Int? = null,
    val minRating: Int? = null,
    val maxRating: Int? = null,
    val matchAnyRequiredTag: Boolean = false,
    val requiredTagIds: String,
    val excludedTagIds: String = "",
    val albumQuery: String = "",
    val currentIndex: Int,
    val positionMs: Long,
    val sortOrder: Int = 0,
    val shuffleEnabled: Boolean = false,
    val repeatMode: Int = 0,
    val playbackSpeed: Float = 1f,
    val isSystem: Boolean = false,
    val systemKind: String = "",
    val maxDurationExclusive: Boolean = false,
    val unavailableOnly: Boolean = false,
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
