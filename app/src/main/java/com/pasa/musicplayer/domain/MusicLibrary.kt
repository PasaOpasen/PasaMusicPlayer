package com.pasa.musicplayer.domain

class MusicLibrary {
    private val songs = linkedMapOf<Long, Song>()
    private val tags = linkedMapOf<Long, Tag>()
    private val songTags = mutableMapOf<Long, MutableSet<Long>>()
    private val playlists = linkedMapOf<Long, Playlist>()
    private val playlistSongs = mutableMapOf<Long, MutableList<Long>>()
    private val queues = MutableList(QUEUE_COUNT) { index ->
        PlaybackQueue(id = index, name = defaultQueueName(index))
    }

    var activeQueueId: Int = 0
        private set

    private var nextTagId: Long = 1L
    private var nextPlaylistId: Long = 1L

    init {
        seedDefaultTags()
    }

    fun songs(): List<Song> = songs.values.toList()

    fun song(id: Long): Song? = songs[id]

    fun tags(): List<Tag> = tags.values.sortedWith(TAG_ORDER)

    fun tag(id: Long): Tag? = tags[id]

    fun tagsForSong(songId: Long): List<Tag> =
        songTags[songId].orEmpty().mapNotNull { tags[it] }.sortedWith(TAG_ORDER)

    fun tagIdsForSong(songId: Long): Set<Long> = songTags[songId].orEmpty().toSet()

    fun playlists(): List<Playlist> = playlists.values.toList()

    fun playlist(id: Long): Playlist? = playlists[id]

    fun songsInPlaylist(playlistId: Long): List<Song> =
        playlistSongs[playlistId].orEmpty().mapNotNull { songs[it] }

    fun queues(): List<PlaybackQueue> = queues.toList()

    fun queue(id: Int): PlaybackQueue = queues[requireQueueId(id)]

    fun activeQueue(): PlaybackQueue = queue(activeQueueId)

    fun replaceSongs(scanned: List<Song>) {
        val incoming = scanned.associateBy { it.id }
        val removed = songs.keys - incoming.keys
        songs.clear()
        songs.putAll(incoming)
        removed.forEach { songId ->
            songTags.remove(songId)
            playlistSongs.values.forEach { it.removeAll { id -> id == songId } }
        }
        queues.indices.forEach { index ->
            val queue = queues[index]
            val kept = queue.songIds.filter { it in songs }
            val newIndex = when {
                kept.isEmpty() -> 0
                queue.currentIndex >= kept.size -> kept.lastIndex
                else -> {
                    val currentId = queue.songIds.getOrNull(queue.currentIndex)
                    kept.indexOf(currentId).takeIf { it >= 0 } ?: 0
                }
            }
            queues[index] = queue.copy(
                songIds = kept,
                currentIndex = newIndex,
                positionMs = if (kept.isEmpty()) 0L else queue.positionMs,
            )
        }
        songs.keys.forEach { songId ->
            songTags.getOrPut(songId) { mutableSetOf() }
            applyAutoDurationTags(songId)
        }
    }

    fun createTag(rawName: String): Tag {
        val name = normalizeName(rawName, "тега")
        if (DurationTags.isDurationTag(name) || RatingTags.isRatingTag(name)) {
            throw LibraryException("Системный тег «$name» уже существует")
        }
        tags.values.firstOrNull { it.name.equals(name, ignoreCase = true) }?.let {
            throw LibraryException("Тег «${it.name}» уже создан")
        }
        val tag = Tag(id = nextTagId++, name = name, isSystem = false)
        tags[tag.id] = tag
        return tag
    }

    fun renameTag(tagId: Long, rawName: String) {
        val tag = tags[tagId] ?: throw LibraryException("Тег не найден")
        if (tag.isSystem) {
            throw LibraryException("Системный тег нельзя переименовать")
        }
        val name = normalizeName(rawName, "тега")
        if (DurationTags.isDurationTag(name) || RatingTags.isRatingTag(name)) {
            throw LibraryException("Системный тег «$name» уже существует")
        }
        tags.values.firstOrNull { it.id != tagId && it.name.equals(name, ignoreCase = true) }?.let {
            throw LibraryException("Тег «${it.name}» уже создан")
        }
        tags[tagId] = tag.copy(name = name)
    }

    fun deleteTag(tagId: Long) {
        val tag = tags[tagId] ?: throw LibraryException("Тег не найден")
        if (tag.isSystem) {
            throw LibraryException("Системный тег нельзя удалить")
        }
        tags.remove(tagId)
        songTags.values.forEach { it.remove(tagId) }
    }

    fun songsWithTag(tagId: Long): List<Song> {
        if (tagId !in tags) throw LibraryException("Тег не найден")
        return songs.values.filter { song -> tagId in songTags[song.id].orEmpty() }
    }

    fun addTagToSong(songId: Long, tagId: Long) {
        requireSong(songId)
        val tag = tags[tagId] ?: throw LibraryException("Тег не найден")
        if (tag.isAutomatic) {
            throw LibraryException("Системные теги длительности назначаются автоматически")
        }
        songTags.getOrPut(songId) { mutableSetOf() }.add(tagId)
    }

    fun removeTagFromSong(songId: Long, tagId: Long) {
        requireSong(songId)
        val tag = tags[tagId] ?: throw LibraryException("Тег не найден")
        if (tag.isAutomatic) {
            throw LibraryException("Системный тег нельзя снять вручную")
        }
        songTags[songId]?.remove(tagId)
    }

    fun createPlaylist(rawName: String): Playlist {
        val name = normalizeName(rawName, "плейлиста")
        playlists.values.firstOrNull { it.name.equals(name, ignoreCase = true) }?.let {
            throw LibraryException("Плейлист «${it.name}» уже существует")
        }
        val playlist = Playlist(id = nextPlaylistId++, name = name)
        playlists[playlist.id] = playlist
        playlistSongs[playlist.id] = mutableListOf()
        return playlist
    }

    fun renamePlaylist(playlistId: Long, rawName: String) {
        val playlist = playlists[playlistId] ?: throw LibraryException("Плейлист не найден")
        val name = normalizeName(rawName, "плейлиста")
        playlists.values.firstOrNull {
            it.id != playlistId && it.name.equals(name, ignoreCase = true)
        }?.let {
            throw LibraryException("Плейлист «${it.name}» уже существует")
        }
        playlists[playlistId] = playlist.copy(name = name)
    }

    fun deletePlaylist(playlistId: Long) {
        if (playlists.remove(playlistId) == null) {
            throw LibraryException("Плейлист не найден")
        }
        playlistSongs.remove(playlistId)
    }

    fun addSongToPlaylist(playlistId: Long, songId: Long) {
        requirePlaylist(playlistId)
        requireSong(songId)
        val list = playlistSongs.getOrPut(playlistId) { mutableListOf() }
        if (songId !in list) {
            list += songId
        }
    }

    fun removeSongFromPlaylist(playlistId: Long, songId: Long) {
        requirePlaylist(playlistId)
        playlistSongs[playlistId]?.remove(songId)
    }

    fun filterSongs(filter: SongFilter): List<Song> =
        SongFilters.apply(songs(), songTags.mapValues { it.value.toSet() }, filter)

    fun renameQueue(queueId: Int, rawName: String) {
        val id = requireQueueId(queueId)
        val name = normalizeName(rawName, "очереди")
        queues.forEachIndexed { index, queue ->
            if (index != id && queue.name.equals(name, ignoreCase = true)) {
                throw LibraryException("Очередь «${queue.name}» уже существует")
            }
        }
        queues[id] = queues[id].copy(name = name)
    }

    fun replaceQueueSongs(queueId: Int, songIds: List<Long>, startIndex: Int = 0, positionMs: Long = 0L) {
        val id = requireQueueId(queueId)
        val valid = songIds.filter { it in songs }.distinct()
        val index = if (valid.isEmpty()) 0 else startIndex.coerceIn(0, valid.lastIndex)
        queues[id] = queues[id].copy(
            songIds = valid,
            currentIndex = index,
            positionMs = if (valid.isEmpty()) 0L else positionMs.coerceAtLeast(0L),
        )
    }

    fun enqueue(queueId: Int, songId: Long) {
        requireSong(songId)
        val id = requireQueueId(queueId)
        val queue = queues[id]
        if (songId in queue.songIds) return
        queues[id] = queue.copy(songIds = queue.songIds + songId)
    }

    fun removeFromQueue(queueId: Int, songId: Long) {
        val id = requireQueueId(queueId)
        val queue = queues[id]
        val currentId = queue.songIds.getOrNull(queue.currentIndex)
        val kept = queue.songIds.filter { it != songId }
        val newIndex = when {
            kept.isEmpty() -> 0
            currentId == songId -> queue.currentIndex.coerceAtMost(kept.lastIndex)
            else -> kept.indexOf(currentId).takeIf { it >= 0 } ?: 0
        }
        queues[id] = queue.copy(
            songIds = kept,
            currentIndex = newIndex,
            positionMs = if (currentId == songId) 0L else queue.positionMs,
        )
    }

    fun clearQueue(queueId: Int) {
        val id = requireQueueId(queueId)
        queues[id] = queues[id].copy(songIds = emptyList(), currentIndex = 0, positionMs = 0L)
    }

    fun shuffleQueue(queueId: Int) {
        val id = requireQueueId(queueId)
        val queue = queues[id]
        if (queue.songIds.size < 2) return
        val currentId = queue.songIds.getOrNull(queue.currentIndex)
        val shuffled = queue.songIds.shuffled()
        val newIndex = currentId?.let { shuffled.indexOf(it) }?.takeIf { it >= 0 } ?: 0
        queues[id] = queue.copy(songIds = shuffled, currentIndex = newIndex)
    }

    fun exportSongsToQueue(queueId: Int, songIds: List<Long>, replace: Boolean) {
        val id = requireQueueId(queueId)
        val valid = songIds.filter { it in songs }.distinct()
        if (replace) {
            replaceQueueSongs(id, valid, startIndex = 0, positionMs = 0L)
            return
        }
        valid.forEach { enqueue(id, it) }
    }

    fun savePlaybackProgress(queueId: Int, currentIndex: Int, positionMs: Long) {
        val id = requireQueueId(queueId)
        val queue = queues[id]
        if (queue.songIds.isEmpty()) {
            queues[id] = queue.copy(currentIndex = 0, positionMs = 0L)
            return
        }
        queues[id] = queue.copy(
            currentIndex = currentIndex.coerceIn(0, queue.songIds.lastIndex),
            positionMs = positionMs.coerceAtLeast(0L),
        )
    }

    fun switchQueue(targetQueueId: Int, currentIndex: Int, positionMs: Long): PlaybackQueue {
        savePlaybackProgress(activeQueueId, currentIndex, positionMs)
        activeQueueId = requireQueueId(targetQueueId)
        return activeQueue()
    }

    fun snapshot(): LibrarySnapshot = LibrarySnapshot(
        songs = songs(),
        tags = tags.values.toList(),
        songTags = songTags.mapValues { it.value.toSet() },
        playlists = playlists(),
        playlistSongs = playlistSongs.mapValues { it.value.toList() },
        queues = queues(),
        activeQueueId = activeQueueId,
        nextTagId = nextTagId,
        nextPlaylistId = nextPlaylistId,
    )

    fun restore(snapshot: LibrarySnapshot) {
        songs.clear()
        tags.clear()
        songTags.clear()
        playlists.clear()
        playlistSongs.clear()

        snapshot.songs.forEach { songs[it.id] = it }
        snapshot.tags.forEach { tags[it.id] = it }
        snapshot.songTags.forEach { (songId, tagIds) ->
            songTags[songId] = tagIds.toMutableSet()
        }
        snapshot.playlists.forEach { playlists[it.id] = it }
        snapshot.playlists.forEach { playlist ->
            playlistSongs[playlist.id] = snapshot.playlistSongs[playlist.id].orEmpty().toMutableList()
        }
        snapshot.queues.forEach { queue ->
            if (queue.id in 0 until QUEUE_COUNT) {
                queues[queue.id] = queue
            }
        }
        activeQueueId = snapshot.activeQueueId.coerceIn(0, QUEUE_COUNT - 1)
        nextTagId = snapshot.nextTagId
        nextPlaylistId = snapshot.nextPlaylistId

        seedDefaultTags()
        songs.keys.forEach { applyAutoDurationTags(it) }
    }

    private fun seedDefaultTags() {
        (DurationTags.ALL + RatingTags.ALL).forEach { name ->
            if (tags.values.none { it.name.equals(name, ignoreCase = true) }) {
                val tag = Tag(id = nextTagId++, name = name, isSystem = true)
                tags[tag.id] = tag
            } else {
                val existing = tags.values.first { it.name.equals(name, ignoreCase = true) }
                if (!existing.isSystem) {
                    tags[existing.id] = existing.copy(isSystem = true, name = name)
                }
            }
        }
    }

    private fun applyAutoDurationTags(songId: Long) {
        val song = songs[songId] ?: return
        val assigned = songTags.getOrPut(songId) { mutableSetOf() }
        val durationIds = tags.values.filter { it.isAutomatic }.associateBy { it.name }
        durationIds.values.forEach { assigned.remove(it.id) }
        DurationTags.namesFor(song.durationMs).forEach { name ->
            durationIds[name]?.let { assigned += it.id }
        }
    }

    private fun requireSong(songId: Long) {
        if (songId !in songs) throw LibraryException("Песня не найдена")
    }

    private fun requirePlaylist(playlistId: Long) {
        if (playlistId !in playlists) throw LibraryException("Плейлист не найден")
    }

    private fun requireQueueId(queueId: Int): Int {
        if (queueId !in 0 until QUEUE_COUNT) {
            throw LibraryException("Очередь должна быть от 1 до $QUEUE_COUNT")
        }
        return queueId
    }

    companion object {
        const val QUEUE_COUNT = 10

        private val TAG_ORDER = compareBy<Tag> { tag ->
            when {
                tag.isAutomatic -> 0
                RatingTags.isRatingTag(tag.name) -> 1
                else -> 2
            }
        }.thenBy { tag ->
            when {
                tag.isAutomatic -> DurationTags.ALL.indexOf(tag.name).takeIf { it >= 0 } ?: 99
                RatingTags.isRatingTag(tag.name) -> RatingTags.sortKey(tag.name)
                else -> 0
            }
        }.thenBy { it.name.lowercase() }

        fun sortTags(items: Collection<Tag>): List<Tag> = items.sortedWith(TAG_ORDER)

        fun defaultQueueName(index: Int): String = "Очередь ${index + 1}"

        fun normalizeName(rawName: String, kind: String): String {
            val name = rawName.trim()
            if (name.isEmpty()) {
                throw LibraryException("Имя $kind не может быть пустым")
            }
            if (name.length > 64) {
                throw LibraryException("Имя $kind слишком длинное")
            }
            return name
        }
    }
}
