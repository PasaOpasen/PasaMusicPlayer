package com.pasa.musicplayer.domain

object SongLists {
    fun songsForIds(ids: List<Long>, songs: List<Song>): List<Song> {
        if (ids.isEmpty() || songs.isEmpty()) return emptyList()
        val byId = songs.associateBy { it.id }
        val direct = ArrayList<Song>(ids.size)
        var missing = false
        for (id in ids) {
            val song = byId[id]
            if (song == null) {
                missing = true
                break
            }
            direct += song
        }
        if (!missing) return direct
        val byMediaStoreId = songs
            .filter { it.mediaStoreId != 0L }
            .groupBy { it.mediaStoreId }
        return ids.mapNotNull { id ->
            byId[id] ?: byMediaStoreId[id]?.singleOrNull()
        }
    }

    fun songsInQueueOrder(songs: List<Song>, queueIds: List<Long>): List<Song> {
        if (songs.isEmpty() || queueIds.isEmpty()) return songs
        val byId = songs.associateBy { it.id }
        val ordered = ArrayList<Song>(songs.size)
        val seen = HashSet<Long>()
        queueIds.forEach { id ->
            val song = byId[id] ?: return@forEach
            if (seen.add(id)) ordered += song
        }
        songs.forEach { song ->
            if (song.id !in seen) ordered += song
        }
        return ordered
    }

    fun followsSearchSort(
        songs: List<Song>,
        key: SongSortKey,
        ascending: Boolean,
        ratingOf: (Song) -> Int = { 0 },
    ): Boolean {
        if (songs.size < 2) return true
        for (index in 0 until songs.lastIndex) {
            val compared = compareSearchSort(songs[index], songs[index + 1], key, ratingOf)
            if (ascending && compared > 0) return false
            if (!ascending && compared < 0) return false
        }
        return true
    }

    private fun compareSearchSort(
        left: Song,
        right: Song,
        key: SongSortKey,
        ratingOf: (Song) -> Int,
    ): Int {
        val primary = when (key) {
            SongSortKey.TITLE -> 0
            SongSortKey.ARTIST -> left.artist.lowercase().compareTo(right.artist.lowercase())
            SongSortKey.ALBUM -> left.album.lowercase().compareTo(right.album.lowercase())
            SongSortKey.DURATION -> left.durationMs.compareTo(right.durationMs)
            SongSortKey.RATING -> ratingOf(left).compareTo(ratingOf(right))
            SongSortKey.DATE_ADDED -> left.dateAddedMs.compareTo(right.dateAddedMs)
        }
        if (primary != 0) return primary
        return left.title.lowercase().compareTo(right.title.lowercase())
    }

    fun taggedSongs(
        songs: List<Song>,
        songTags: Map<Long, List<Tag>>,
        tagId: Long,
    ): List<Song> = songs.filter { song ->
        songTags[song.id].orEmpty().any { it.id == tagId }
    }

    const val UNKNOWN_ARTIST = "Без исполнителя"
    const val UNKNOWN_ALBUM = "Без альбома"

    fun artistName(song: Song): String = song.artist.trim().ifBlank { UNKNOWN_ARTIST }

    fun isKnownArtist(artist: String): Boolean {
        val name = artist.trim()
        if (name.isEmpty()) return false
        val normalized = name.lowercase()
        return normalized != "unknown" &&
            normalized != "<unknown>" &&
            normalized != "unknown artist" &&
            normalized != "неизвестно" &&
            normalized != "неизвестный" &&
            normalized != "неизвестный исполнитель"
    }

    fun isKnownAlbum(album: String): Boolean {
        if (album.isBlank()) return false
        val normalized = album.trim().lowercase()
        return normalized != "<unknown>" &&
            normalized != "unknown" &&
            normalized != "неизвестно" &&
            normalized != "неизвестный альбом"
    }

    fun albumName(song: Song): String =
        song.album.trim().takeIf { isKnownAlbum(it) } ?: UNKNOWN_ALBUM

    fun albumGroups(songs: List<Song>): Map<String, List<Song>> {
        val groups = linkedMapOf<String, MutableList<Song>>()
        val labels = mutableMapOf<String, String>()
        songs.forEach { song ->
            val label = albumName(song)
            val key = label.lowercase()
            labels.putIfAbsent(key, label)
            groups.getOrPut(key) { mutableListOf() }.add(song)
        }
        return groups.entries.associate { (key, group) -> labels.getValue(key) to group }
    }

    fun albumArtist(songs: List<Song>): String {
        val known = songs.map { it.artist.trim() }.filter { isKnownArtist(it) }
        if (known.isEmpty()) return UNKNOWN_ARTIST
        return known.groupingBy { it.lowercase() }.eachCount().maxBy { it.value }.key.let { key ->
            known.first { it.equals(key, ignoreCase = true) }
        }
    }

    fun albumYear(songs: List<Song>): Int {
        val years = songs.map { it.year }.filter { it > 0 }
        if (years.isEmpty()) return 0
        val top = years.groupingBy { it }.eachCount().maxBy { it.value }.key
        return top
    }

    fun songsOfAlbum(songs: List<Song>, album: String): List<Song> {
        val name = album.trim()
        if (name.isEmpty()) return emptyList()
        return songs.filter { albumName(it).equals(name, ignoreCase = true) }
    }

    fun artistGroups(songs: List<Song>): Map<String, List<Song>> {
        val groups = linkedMapOf<String, MutableList<Song>>()
        val labels = mutableMapOf<String, String>()
        songs.forEach { song ->
            val label = artistName(song)
            val key = label.lowercase()
            labels.putIfAbsent(key, label)
            groups.getOrPut(key) { mutableListOf() }.add(song)
        }
        return groups.entries.associate { (key, group) -> labels.getValue(key) to group }
    }

    fun songsOfArtist(songs: List<Song>, artist: String): List<Song> {
        val name = artist.trim()
        if (name.isEmpty()) return emptyList()
        return songs.filter { artistName(it).equals(name, ignoreCase = true) }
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
        val artists = artistGroups(search).mapValues { (_, group) ->
            displaySongs(group, showUnavailable, unavailableIds)
        }
        val albums = albumGroups(search).mapValues { (_, group) ->
            displaySongs(group, showUnavailable, unavailableIds)
        }
        val folders = search.map { Folders.normalize(it.folder) }.filter { it.isNotEmpty() }.distinct()
        val folderSongs = (listOf("") + folders).associateWith { folder ->
            displaySongs(folderSongs(songs, folder, recursive = true), showUnavailable, unavailableIds)
        }
        return VisibleSongLists(
            search = search,
            tags = tags,
            artists = artists,
            albums = albums,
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
    val artists: Map<String, List<Song>> = emptyMap(),
    val albums: Map<String, List<Song>> = emptyMap(),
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
        artists.forEach { (artist, songs) ->
            if (songs.isEmpty()) missing += "artist:$artist"
        }
        if (search.isNotEmpty() && artists.values.flatten().map { it.id }.toSet() != search.map { it.id }.toSet()) {
            missing += "artists"
        }
        albums.forEach { (album, songs) ->
            if (songs.isEmpty()) missing += "album:$album"
        }
        if (search.isNotEmpty() && albums.values.flatten().map { it.id }.toSet() != search.map { it.id }.toSet()) {
            missing += "albums"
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
