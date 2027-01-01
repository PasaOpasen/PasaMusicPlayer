package com.pasa.musicplayer.domain

data class Song(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val uri: String,
    val path: String = "",
    val folder: String = "",
    val mediaStoreId: Long = id,
    val fingerprint: String = "",
    val sizeBytes: Long = 0L,
    val dateAddedMs: Long = 0L,
    val dateModifiedMs: Long = 0L,
    val copyPaths: List<String> = emptyList(),
    val originalTitle: String = "",
    val mimeType: String = "",
    val year: Int = 0,
    val genre: String = "",
    val bitrateKbps: Int = 0,
) {
    fun allPaths(): List<String> =
        (listOf(path) + copyPaths).map { it.trim() }.filter { it.isNotEmpty() }.distinct()
}

data class Tag(
    val id: Long,
    val name: String,
    val isSystem: Boolean,
) {
    val isAutomatic: Boolean
        get() = DurationTags.isDurationTag(name)
}

data class Playlist(
    val id: Long,
    val name: String,
)

data class PlaybackQueue(
    val id: Int,
    val name: String,
    val songIds: List<Long> = emptyList(),
    val currentIndex: Int = 0,
    val positionMs: Long = 0L,
    val isSearchQueue: Boolean = false,
    val isRecentQueue: Boolean = false,
    val shuffleEnabled: Boolean = false,
    val repeatMode: Int = 0,
    val playbackSpeed: Float = 1f,
)

data class SongFilter(
    val titleQuery: String = "",
    val minDurationMs: Long? = null,
    val maxDurationMs: Long? = null,
    val minUserTagCount: Int? = null,
    val maxUserTagCount: Int? = null,
    val minRating: Int? = null,
    val maxRating: Int? = null,
    val matchAnyRequiredTag: Boolean = false,
    val requiredTagIds: Set<Long> = emptySet(),
    val excludedTagIds: Set<Long> = emptySet(),
    val albumQuery: String = "",
    val maxDurationExclusive: Boolean = false,
    val unavailableOnly: Boolean = false,
)

data class Station(
    val id: Long,
    val name: String,
    val filter: SongFilter,
    val songIds: List<Long> = emptyList(),
    val currentIndex: Int = 0,
    val positionMs: Long = 0L,
    val shuffleEnabled: Boolean = false,
    val repeatMode: Int = 0,
    val playbackSpeed: Float = 1f,
    val isSystem: Boolean = false,
    val systemKind: String = "",
)

enum class PlaybackKind { QUEUE, STATION }

enum class QueueSetOp { UNION, DIFFERENCE, INTERSECTION, SYMMETRIC_DIFFERENCE }

enum class SongSortKey { TITLE, ARTIST, ALBUM, DURATION, RATING, DATE_ADDED }

enum class TagSortKey { NAME, SONG_COUNT }

data class LibrarySnapshot(
    val songs: List<Song>,
    val tags: List<Tag>,
    val songTags: Map<Long, Set<Long>>,
    val playlists: List<Playlist>,
    val playlistSongs: Map<Long, List<Long>>,
    val queues: List<PlaybackQueue>,
    val stations: List<Station>,
    val activeQueueId: Int,
    val activeStationId: Long?,
    val playbackKind: PlaybackKind,
    val nextTagId: Long,
    val nextPlaylistId: Long,
    val nextQueueId: Int,
    val nextStationId: Long,
)

class LibraryException(message: String) : IllegalArgumentException(message)
