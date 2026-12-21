package com.pasa.musicplayer.domain

data class Song(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val uri: String,
)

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
)

data class SongFilter(
    val titleQuery: String = "",
    val minDurationMs: Long? = null,
    val maxDurationMs: Long? = null,
    val requiredTagIds: Set<Long> = emptySet(),
)

data class LibrarySnapshot(
    val songs: List<Song>,
    val tags: List<Tag>,
    val songTags: Map<Long, Set<Long>>,
    val playlists: List<Playlist>,
    val playlistSongs: Map<Long, List<Long>>,
    val queues: List<PlaybackQueue>,
    val activeQueueId: Int,
    val nextTagId: Long,
    val nextPlaylistId: Long,
)

class LibraryException(message: String) : IllegalArgumentException(message)
