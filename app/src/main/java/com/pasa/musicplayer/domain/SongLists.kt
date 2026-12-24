package com.pasa.musicplayer.domain

object SongLists {
    fun songsForIds(ids: List<Long>, songs: List<Song>): List<Song> {
        if (ids.isEmpty() || songs.isEmpty()) return emptyList()
        val byId = songs.associateBy { it.id }
        val byMediaStoreId = songs
            .filter { it.mediaStoreId != 0L }
            .groupBy { it.mediaStoreId }
        return ids.mapNotNull { id ->
            byId[id] ?: byMediaStoreId[id]?.singleOrNull()
        }
    }

    fun taggedSongs(
        songs: List<Song>,
        songTags: Map<Long, List<Tag>>,
        tagId: Long,
    ): List<Song> = songs.filter { song ->
        songTags[song.id].orEmpty().any { it.id == tagId }
    }

    fun folderSongs(songs: List<Song>, folder: String, recursive: Boolean): List<Song> =
        Folders.songsIn(songs, folder, recursive)

    fun childFolders(songs: List<Song>, folder: String): List<String> =
        Folders.childFolders(songs, folder)

    fun visibleLists(
        songs: List<Song>,
        songTags: Map<Long, List<Tag>>,
        queues: List<PlaybackQueue>,
        stations: List<Station>,
        showUnavailable: Boolean = true,
        unavailableIds: Set<Long> = emptySet(),
    ): VisibleSongLists {
        val search = displaySongs(songs, showUnavailable, unavailableIds)
        val tags = songTags.values.flatten().map { it.id }.distinct().associateWith { tagId ->
            displaySongs(taggedSongs(songs, songTags, tagId), showUnavailable, unavailableIds)
        }
        val queueSongs = queues.associate { queue ->
            queue.id to displaySongs(songsForIds(queue.songIds, songs), showUnavailable, unavailableIds)
        }
        val stationSongs = stations.associate { station ->
            station.id to displaySongs(songsForIds(station.songIds, songs), showUnavailable, unavailableIds)
        }
        val folders = search.map { Folders.normalize(it.folder) }.filter { it.isNotEmpty() }.distinct()
        val folderSongs = (listOf("") + folders).associateWith { folder ->
            displaySongs(folderSongs(songs, folder, recursive = true), showUnavailable, unavailableIds)
        }
        return VisibleSongLists(
            search = search,
            tags = tags,
            queues = queueSongs,
            stations = stationSongs,
            folders = folderSongs,
            queueIds = queues.associate { it.id to it.songIds },
            stationIds = stations.associate { it.id to it.songIds },
            assignedTagIds = songTags.values.flatten().map { it.id }.toSet(),
            librarySongCount = songs.size,
        )
    }
}

data class VisibleSongLists(
    val search: List<Song>,
    val tags: Map<Long, List<Song>>,
    val queues: Map<Int, List<Song>>,
    val stations: Map<Long, List<Song>>,
    val folders: Map<String, List<Song>>,
    val queueIds: Map<Int, List<Long>> = emptyMap(),
    val stationIds: Map<Long, List<Long>> = emptyMap(),
    val assignedTagIds: Set<Long> = emptySet(),
    val librarySongCount: Int = search.size,
) {
    fun missingNonEmptyLists(): List<String> {
        if (librarySongCount == 0) return emptyList()
        val missing = mutableListOf<String>()
        if (search.isEmpty()) missing += "search"
        assignedTagIds.forEach { tagId ->
            if (tags[tagId].isNullOrEmpty()) missing += "tag:$tagId"
        }
        queueIds.forEach { (queueId, ids) ->
            if (ids.isNotEmpty() && queues[queueId].isNullOrEmpty()) missing += "queue:$queueId"
        }
        stationIds.forEach { (stationId, ids) ->
            if (ids.isNotEmpty() && stations[stationId].isNullOrEmpty()) missing += "station:$stationId"
        }
        folders.forEach { (folder, songs) ->
            if (songs.isEmpty()) missing += "folder:${folder.ifEmpty { "/" }}"
        }
        return missing
    }
}
