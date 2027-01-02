package com.pasa.musicplayer.domain

class MusicLibrary {
    private val songs = linkedMapOf<Long, Song>()
    private val tags = linkedMapOf<Long, Tag>()
    private val songTags = mutableMapOf<Long, MutableSet<Long>>()
    private val playlists = linkedMapOf<Long, Playlist>()
    private val playlistSongs = mutableMapOf<Long, MutableList<Long>>()
    private val queues = linkedMapOf<Int, PlaybackQueue>()
    private val stations = linkedMapOf<Long, Station>()

    var activeQueueId: Int = 0
        private set
    var activeStationId: Long? = null
        private set
    var playbackKind: PlaybackKind = PlaybackKind.QUEUE
        private set

    private var nextTagId: Long = 1L
    private var nextPlaylistId: Long = 1L
    private var nextQueueId: Int = 0
    private var nextStationId: Long = 1L
    private var excludedFolders: Set<String> = emptySet()
    private var guessArtistFromTitle: Boolean = true
    private var showOriginalTitles: Boolean = false
    private var minLibraryDurationMs: Long = 0L
    private var unavailableSongIds: Set<Long> = emptySet()
    private var filterCacheDirty = true
    private var cachedLibrarySongs: List<Song> = emptyList()
    private var cachedShownLibrarySongs: List<Song> = emptyList()
    private var cachedShownById: Map<Long, Song> = emptyMap()
    private var cachedSongTagSets: Map<Long, Set<Long>> = emptyMap()
    private var cachedUserTagIds: Set<Long> = emptySet()
    private var cachedRatingScores: Map<Long, Int> = emptyMap()
    private var cachedSongsByTag: Map<Long, Set<Long>> = emptyMap()

    init {
        seedDefaultTags()
        seedDefaultQueues()
        ensureSystemStations()
    }

    fun songs(): List<Song> = songs.values.toList()

    fun librarySongs(): List<Song> = Folders.librarySongs(songs(), excludedFolders, minLibraryDurationMs)

    fun setExcludedFolders(folders: Set<String>): Boolean {
        val next = folders.map(Folders::normalize).filter { it.isNotEmpty() }.toSet()
        if (next == excludedFolders) return false
        excludedFolders = next
        markLibraryChanged()
        return true
    }

    fun setGuessArtistFromTitle(enabled: Boolean): Boolean {
        if (guessArtistFromTitle == enabled) return false
        guessArtistFromTitle = enabled
        markLibraryChanged()
        return true
    }

    fun setShowOriginalTitles(enabled: Boolean): Boolean {
        if (showOriginalTitles == enabled) return false
        showOriginalTitles = enabled
        markLibraryChanged()
        return true
    }

    fun setMinLibraryDurationMs(durationMs: Long): Boolean {
        val next = durationMs.coerceAtLeast(0L)
        if (minLibraryDurationMs == next) return false
        minLibraryDurationMs = next
        markLibraryChanged()
        return true
    }

    fun shownSong(song: Song): Song = ShownSongs.apply(song, guessArtistFromTitle, showOriginalTitles)

    fun song(id: Long): Song? = songs[id]

    fun tags(): List<Tag> = tags.values.sortedWith(TAG_ORDER)

    fun tag(id: Long): Tag? = tags[id]

    fun tagsForSong(songId: Long): List<Tag> =
        songTags[songId].orEmpty().mapNotNull { tags[it] }.sortedWith(SONG_TAG_ORDER)

    fun tagIdsForSong(songId: Long): Set<Long> = songTags[songId].orEmpty().toSet()

    fun playlists(): List<Playlist> = playlists.values.toList()

    fun playlist(id: Long): Playlist? = playlists[id]

    fun songsInPlaylist(playlistId: Long): List<Song> =
        playlistSongs[playlistId].orEmpty().mapNotNull { songs[it] }

    fun queues(): List<PlaybackQueue> = queues.values.toList()

    fun reorderQueues(orderedIds: List<Int>) {
        val current = queues.values.toList()
        val byId = current.associateBy { it.id }
        val known = orderedIds.filter { it in byId }
        val next = known.map { byId.getValue(it) } + current.filter { it.id !in known.toSet() }
        queues.clear()
        next.forEach { queues[it.id] = it }
    }

    fun reorderStations(orderedIds: List<Long>) {
        val current = stations.values.toList()
        val byId = current.associateBy { it.id }
        val known = orderedIds.filter { it in byId }
        val next = known.map { byId.getValue(it) } + current.filter { it.id !in known.toSet() }
        stations.clear()
        next.forEach { stations[it.id] = it }
    }

    fun moveQueue(fromIndex: Int, toIndex: Int) {
        val ordered = queues.values.toMutableList()
        if (fromIndex !in ordered.indices || toIndex !in ordered.indices || fromIndex == toIndex) return
        val moved = ordered.removeAt(fromIndex)
        ordered.add(toIndex, moved)
        queues.clear()
        ordered.forEach { queues[it.id] = it }
    }

    fun queue(id: Int): PlaybackQueue = queues[requireQueueId(id)] ?: throw LibraryException("Очередь не найдена")

    fun searchQueue(): PlaybackQueue =
        queues.values.firstOrNull { it.isSearchQueue } ?: throw LibraryException("Очередь поиска не найдена")

    fun recentQueue(): PlaybackQueue =
        queues.values.firstOrNull { it.isRecentQueue } ?: throw LibraryException("Очередь недавних песен не найдена")

    fun activeQueue(): PlaybackQueue = queue(activeQueueId)

    fun stations(): List<Station> = stations.values.toList()

    fun moveStation(fromIndex: Int, toIndex: Int) {
        val ordered = stations.values.toMutableList()
        if (fromIndex !in ordered.indices || toIndex !in ordered.indices || fromIndex == toIndex) return
        val moved = ordered.removeAt(fromIndex)
        ordered.add(toIndex, moved)
        stations.clear()
        ordered.forEach { stations[it.id] = it }
    }

    fun station(id: Long): Station = stations[id] ?: throw LibraryException("Станция не найдена")

    fun activeStation(): Station? = activeStationId?.let { stations[it] }

    fun activeSongIds(): List<Long> = when (playbackKind) {
        PlaybackKind.QUEUE -> activeQueue().songIds
        PlaybackKind.STATION -> activeStation()?.songIds.orEmpty()
    }

    fun activeIndex(): Int = when (playbackKind) {
        PlaybackKind.QUEUE -> activeQueue().currentIndex
        PlaybackKind.STATION -> activeStation()?.currentIndex ?: 0
    }

    fun activePositionMs(): Long = when (playbackKind) {
        PlaybackKind.QUEUE -> activeQueue().positionMs
        PlaybackKind.STATION -> activeStation()?.positionMs ?: 0L
    }

    fun replaceSongs(scanned: List<Song>): Set<Long> {
        markLibraryChanged()
        val songsBefore = songs.toMap()
        val tagsBefore = songTags.mapValues { it.value.toSet() }
        val previous = songs.values.toList()
        val incoming = uniquifySongs(collapseIdenticalSongs(scanned.map { identifySong(it) })).associateBy { it.id }
        val byFingerprint = HashMap<String, Song>(incoming.size)
        val byMediaStoreId = HashMap<Long, Song>(incoming.size)
        incoming.values.forEach { song ->
            if (song.fingerprint.isNotBlank()) byFingerprint.putIfAbsent(song.fingerprint, song)
            if (song.mediaStoreId != 0L) byMediaStoreId.putIfAbsent(song.mediaStoreId, song)
        }
        val idRemap = mutableMapOf<Long, Long>()
        previous.forEach { old ->
            val match = when {
                old.fingerprint.isNotBlank() -> byFingerprint[old.fingerprint]
                else -> null
            } ?: old.mediaStoreId.takeIf { it != 0L }?.let(byMediaStoreId::get)
                ?: incoming[old.id]
                ?: incoming[old.mediaStoreId]
                ?: byMediaStoreId[old.id]
            if (match != null) idRemap[old.id] = match.id
        }
        remapSongIds(idRemap)
        val missing = songs.values.filter { it.id !in incoming.keys }
        songs.clear()
        songs.putAll(incoming)
        missing.forEach { song ->
            if (song.id !in songs) songs[song.id] = song
        }
        songs.keys.forEach { songId ->
            songTags.getOrPut(songId) { mutableSetOf() }
            applyAutoDurationTags(songId)
            applyMissingRating(songId)
        }
        shareTagsByFingerprint()
        repairUnresolvedSongIds()
        markLibraryChanged()
        val changed = mutableSetOf<Long>()
        val afterIds = songs.keys
        changed += songsBefore.keys - afterIds
        changed += afterIds - songsBefore.keys
        (songsBefore.keys intersect afterIds).forEach { id ->
            if (songsBefore[id] != songs[id] || tagsBefore[id].orEmpty() != songTags[id].orEmpty()) {
                changed += id
            }
        }
        return changed
    }

    fun syncExcludedListedSongs(listed: List<Song>, excludedFolders: Set<String>): Set<Long> {
        if (excludedFolders.isEmpty()) return emptySet()
        val byMediaStoreId = songs.values
            .filter { it.mediaStoreId != 0L }
            .associateBy { it.mediaStoreId }
        val changed = mutableSetOf<Long>()
        listed.forEach { listedSong ->
            if (!Folders.isExcluded(listedSong.folder, excludedFolders)) return@forEach
            val mediaStoreId = if (listedSong.mediaStoreId != 0L) listedSong.mediaStoreId else listedSong.id
            val existing = byMediaStoreId[mediaStoreId] ?: return@forEach
            val next = existing.copy(
                uri = listedSong.uri.ifBlank { existing.uri },
                path = listedSong.path.ifBlank { existing.path },
                folder = listedSong.folder.ifBlank { existing.folder },
                sizeBytes = listedSong.sizeBytes.takeIf { it > 0L } ?: existing.sizeBytes,
                dateModifiedMs = listedSong.dateModifiedMs.takeIf { it > 0L } ?: existing.dateModifiedMs,
            )
            if (next != existing) {
                songs[existing.id] = next
                changed += existing.id
            }
        }
        if (changed.isNotEmpty()) markLibraryChanged()
        return changed
    }

    fun stationsAffectedBy(changedSongIds: Set<Long>): List<Long> {
        if (changedSongIds.isEmpty()) return emptyList()
        ensureFilterCache()
        val changedSongs = changedSongIds.mapNotNull { cachedShownById[it] ?: songs[it]?.let(::shownSong) }
        return stations.values.mapNotNull { station ->
            val listed = station.songIds.any { it in changedSongIds }
            val matches = changedSongs.any { song ->
                SongFilters.matches(
                    song,
                    cachedSongTagSets[song.id].orEmpty(),
                    station.filter,
                    cachedUserTagIds,
                    cachedRatingScores,
                )
            }
            if (listed || matches) station.id else null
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
        markLibraryChanged()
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
        markLibraryChanged()
        stations.keys.toList().forEach { id ->
            val filter = stations.getValue(id).filter
            if (tagId in filter.requiredTagIds || tagId in filter.excludedTagIds) {
                refreshStation(id)
            }
        }
    }

    fun mergeUserTags(keepId: Long, dropId: Long) {
        if (keepId == dropId) throw LibraryException("Выберите два разных тега")
        val keep = userTag(keepId)
        userTag(dropId)
        songTags.values.forEach { ids ->
            if (dropId in ids) {
                ids.remove(dropId)
                ids.add(keep.id)
            }
        }
        markLibraryChanged()
        stations.keys.toList().forEach { id ->
            val station = stations.getValue(id)
            val required = station.filter.requiredTagIds.toMutableSet()
            val excluded = station.filter.excludedTagIds.toMutableSet()
            var changed = false
            if (dropId in required) {
                required.remove(dropId)
                required.add(keep.id)
                changed = true
            }
            if (dropId in excluded) {
                excluded.remove(dropId)
                if (keep.id !in required) excluded.add(keep.id)
                changed = true
            }
            if (changed) {
                stations[id] = station.copy(
                    filter = station.filter.copy(requiredTagIds = required, excludedTagIds = excluded),
                )
                refreshStation(id)
            }
        }
        tags.remove(dropId)
        markLibraryChanged()
    }

    private fun userTag(tagId: Long): Tag {
        val tag = tags[tagId] ?: throw LibraryException("Тег не найден")
        if (tag.isSystem || tag.isAutomatic || RatingTags.isRatingTag(tag.name)) {
            throw LibraryException("Можно объединять только свои теги")
        }
        return tag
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
        if (RatingTags.isRatingTag(tag.name)) {
            setSongRating(songId, tag.name)
            return
        }
        songTags.getOrPut(songId) { mutableSetOf() }.add(tagId)
        markLibraryChanged()
    }

    fun removeTagFromSong(songId: Long, tagId: Long) {
        requireSong(songId)
        val tag = tags[tagId] ?: throw LibraryException("Тег не найден")
        if (tag.isAutomatic) {
            throw LibraryException("Системный тег нельзя снять вручную")
        }
        if (RatingTags.isRatingTag(tag.name)) {
            if (RatingTags.isScoreTag(tag.name)) {
                songTags[songId]?.remove(tagId)
            }
            applyMissingRating(songId)
            markLibraryChanged()
            return
        }
        songTags[songId]?.remove(tagId)
        markLibraryChanged()
    }

    fun setSongRating(songId: Long, ratingName: String?) {
        requireSong(songId)
        if (ratingName != null && !RatingTags.isRatingTag(ratingName)) {
            throw LibraryException("Неизвестная оценка")
        }
        val assigned = songTags.getOrPut(songId) { mutableSetOf() }
        tags.values.filter { RatingTags.isRatingTag(it.name) }.forEach { assigned.remove(it.id) }
        if (ratingName != null && RatingTags.isScoreTag(ratingName)) {
            val tag = tags.values.firstOrNull { it.name.equals(ratingName, ignoreCase = true) }
                ?: throw LibraryException("Оценка не найдена")
            assigned += tag.id
        }
        applyMissingRating(songId)
        markLibraryChanged()
    }

    fun songsInFolder(folder: String, recursive: Boolean): List<Song> =
        Folders.songsIn(songs(), folder, recursive)

    fun addTagToFolder(folder: String, tagId: Long, recursive: Boolean) {
        addTagsToFolder(folder, listOf(tagId), recursive)
    }

    fun addTagsToFolder(folder: String, tagIds: Collection<Long>, recursive: Boolean) {
        val targets = songsInFolder(folder, recursive)
        if (targets.isEmpty()) throw LibraryException("В папке нет аудиофайлов")
        addTagsToSongs(targets.map { it.id }, tagIds)
    }

    fun addTagsToSongs(songIds: Collection<Long>, tagIds: Collection<Long>) {
        if (songIds.isEmpty()) throw LibraryException("Нет песен для тегирования")
        if (tagIds.isEmpty()) throw LibraryException("Не выбран ни один тег")
        songIds.forEach { songId ->
            tagIds.forEach { tagId -> addTagToSong(songId, tagId) }
        }
    }

    fun removeTagsFromSongs(songIds: Collection<Long>, tagIds: Collection<Long>) {
        if (songIds.isEmpty()) throw LibraryException("Нет песен для снятия тегов")
        if (tagIds.isEmpty()) throw LibraryException("Не выбран ни один тег")
        songIds.forEach { songId ->
            tagIds.forEach { tagId -> removeTagFromSong(songId, tagId) }
        }
    }

    fun removeTagsFromFolder(folder: String, tagIds: Collection<Long>, recursive: Boolean) {
        val targets = songsInFolder(folder, recursive)
        if (targets.isEmpty()) throw LibraryException("В папке нет аудиофайлов")
        removeTagsFromSongs(targets.map { it.id }, tagIds)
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

    fun filterSongs(filter: SongFilter): List<Song> {
        ensureFilterCache()
        val candidates = candidateSongIds(filter)
        val matchedIds = if (candidates == null) {
            SongFilters.apply(
                cachedShownLibrarySongs,
                cachedSongTagSets,
                filter,
                cachedUserTagIds,
                cachedRatingScores,
            ).mapTo(HashSet()) { it.id }
        } else {
            candidates.mapNotNullTo(HashSet()) { id ->
                val song = cachedShownById[id] ?: return@mapNotNullTo null
                id.takeIf {
                    SongFilters.matches(
                        song,
                        cachedSongTagSets[id].orEmpty(),
                        filter,
                        cachedUserTagIds,
                        cachedRatingScores,
                    )
                }
            }
        }
        val matched = cachedLibrarySongs.filter { it.id in matchedIds }
        return if (filter.unavailableOnly) {
            matched.filter { it.id in unavailableSongIds }
        } else {
            matched
        }
    }

    fun setUnavailableSongIds(ids: Set<Long>): Boolean {
        if (unavailableSongIds == ids) return false
        unavailableSongIds = ids
        stations.values.filter { it.filter.unavailableOnly }.forEach { refreshStation(it.id) }
        return true
    }

    fun createQueue(rawName: String): PlaybackQueue {
        val name = uniqueQueueName(rawName)
        val queue = PlaybackQueue(id = nextQueueId++, name = name)
        queues[queue.id] = queue
        return queue
    }

    fun deleteQueue(queueId: Int) {
        val id = requireQueueId(queueId)
        if (queue(id).isSearchQueue) {
            throw LibraryException("Очередь «$SEARCH_QUEUE_NAME» нельзя удалить")
        }
        if (queue(id).isRecentQueue) {
            throw LibraryException("Очередь «$RECENT_QUEUE_NAME» нельзя удалить")
        }
        if (queues.size <= 1) {
            throw LibraryException("Нельзя удалить последнюю очередь")
        }
        queues.remove(id)
        if (activeQueueId == id) {
            activeQueueId = queues.keys.first()
            if (playbackKind == PlaybackKind.QUEUE) {
                playbackKind = PlaybackKind.QUEUE
            }
        }
    }

    fun renameQueue(queueId: Int, rawName: String) {
        val id = requireQueueId(queueId)
        if (queue(id).isSearchQueue) {
            throw LibraryException("Очередь «$SEARCH_QUEUE_NAME» нельзя переименовать")
        }
        if (queue(id).isRecentQueue) {
            throw LibraryException("Очередь «$RECENT_QUEUE_NAME» нельзя переименовать")
        }
        val name = normalizeName(rawName, "очереди")
        if (name.equals(SEARCH_QUEUE_NAME, ignoreCase = true)) {
            throw LibraryException("Имя «$SEARCH_QUEUE_NAME» занято системной очередью")
        }
        if (name.equals(RECENT_QUEUE_NAME, ignoreCase = true)) {
            throw LibraryException("Имя «$RECENT_QUEUE_NAME» занято системной очередью")
        }
        queues.values.firstOrNull { it.id != id && it.name.equals(name, ignoreCase = true) }?.let {
            throw LibraryException("Очередь «${it.name}» уже существует")
        }
        queues[id] = queue(id).copy(name = name)
    }

    fun copyQueue(queueId: Int, rawName: String): PlaybackQueue {
        val source = queue(requireQueueId(queueId))
        val copy = createQueue(rawName)
        queues[copy.id] = copy.copy(
            songIds = source.songIds,
            currentIndex = source.currentIndex,
            positionMs = source.positionMs,
            shuffleEnabled = source.shuffleEnabled,
            repeatMode = source.repeatMode,
            playbackSpeed = source.playbackSpeed,
        )
        return queue(copy.id)
    }

    fun setQueuePlaybackModes(
        queueId: Int,
        shuffleEnabled: Boolean,
        repeatMode: Int,
        playbackSpeed: Float,
    ) {
        val id = requireQueueId(queueId)
        queues[id] = queue(id).copy(
            shuffleEnabled = shuffleEnabled,
            repeatMode = repeatMode.coerceIn(0, 2),
            playbackSpeed = PlaybackSpeeds.normalize(playbackSpeed),
        )
    }

    fun replaceQueueSongs(queueId: Int, songIds: List<Long>, startIndex: Int = 0, positionMs: Long = 0L) {
        val id = requireQueueId(queueId)
        queues[id] = withSongs(queue(id), songIds, startIndex, positionMs)
    }

    fun enqueue(queueId: Int, songId: Long): Boolean {
        requireSong(songId)
        val id = requireQueueId(queueId)
        val queue = queue(id)
        if (songId in queue.songIds) return false
        queues[id] = queue.copy(songIds = queue.songIds + songId)
        return true
    }

    fun playNext(queueId: Int, songId: Long): Boolean {
        requireSong(songId)
        val id = requireQueueId(queueId)
        val queue = queue(id)
        val updated = insertAfterCurrent(queue.songIds, queue.currentIndex, songId) ?: return false
        queues[id] = queue.copy(songIds = updated.first, currentIndex = updated.second)
        return true
    }

    fun playNextStation(stationId: Long, songId: Long): Boolean {
        requireSong(songId)
        val station = station(stationId)
        val updated = insertAfterCurrent(station.songIds, station.currentIndex, songId) ?: return false
        stations[stationId] = station.copy(songIds = updated.first, currentIndex = updated.second)
        return true
    }

    private fun insertAfterCurrent(
        songIds: List<Long>,
        currentIndex: Int,
        songId: Long,
    ): Pair<List<Long>, Int>? {
        val currentId = songIds.getOrNull(currentIndex)
        if (songId == currentId) return null
        if (songIds.getOrNull(currentIndex + 1) == songId) return null
        val ids = songIds.toMutableList()
        val existing = ids.indexOf(songId)
        if (existing >= 0) ids.removeAt(existing)
        val keptCurrent = currentId?.let { ids.indexOf(it) }?.takeIf { it >= 0 } ?: 0
        val insertAt = if (ids.isEmpty()) 0 else (keptCurrent + 1).coerceAtMost(ids.size)
        ids.add(insertAt, songId)
        val newCurrent = if (ids.size == 1) 0 else keptCurrent
        return ids to newCurrent
    }

    fun removeFromQueue(queueId: Int, songId: Long) {
        val id = requireQueueId(queueId)
        queues[id] = removeSong(queue(id), songId)
    }

    fun restoreQueueSong(
        queueId: Int,
        songId: Long,
        index: Int,
        wasCurrent: Boolean,
        positionMs: Long,
    ) {
        requireSong(songId)
        val id = requireQueueId(queueId)
        val queue = queue(id)
        if (songId in queue.songIds) return
        val ids = queue.songIds.toMutableList()
        ids.add(index.coerceIn(0, ids.size), songId)
        val currentId = if (wasCurrent) songId else queue.songIds.getOrNull(queue.currentIndex)
        val newIndex = currentId?.let { ids.indexOf(it) }?.takeIf { it >= 0 } ?: 0
        queues[id] = queue.copy(
            songIds = ids,
            currentIndex = newIndex,
            positionMs = if (wasCurrent) positionMs.coerceAtLeast(0L) else queue.positionMs,
        )
    }

    fun moveQueueSong(queueId: Int, fromIndex: Int, toIndex: Int) {
        val id = requireQueueId(queueId)
        val queue = queue(id)
        if (fromIndex !in queue.songIds.indices || toIndex !in queue.songIds.indices || fromIndex == toIndex) {
            return
        }
        val ids = queue.songIds.toMutableList()
        val songId = ids.removeAt(fromIndex)
        ids.add(toIndex, songId)
        val currentSongId = queue.songIds.getOrNull(queue.currentIndex)
        val currentIndex = currentSongId?.let { ids.indexOf(it) }?.takeIf { it >= 0 } ?: 0
        queues[id] = queue.copy(songIds = ids, currentIndex = currentIndex)
    }

    fun rememberPlayed(
        songId: Long,
        limit: Int,
        keepPlayback: Boolean,
        playingSongId: Long? = null,
    ): Boolean {
        requireSong(songId)
        val queue = recentQueue()
        val capped = RecentQueueLimit.normalize(limit)
        if (queue.songIds.firstOrNull() == songId && queue.songIds.size <= capped) return false
        val ids = (listOf(songId) + queue.songIds.filter { it != songId }).take(capped)
        val currentId = if (keepPlayback) {
            playingSongId ?: queue.songIds.getOrNull(queue.currentIndex)
        } else {
            songId
        }
        val index = currentId?.let { ids.indexOf(it) }?.takeIf { it >= 0 } ?: 0
        queues[queue.id] = queue.copy(
            songIds = ids,
            currentIndex = index,
            positionMs = if (keepPlayback) queue.positionMs else 0L,
        )
        return true
    }

    fun trimRecentQueue(limit: Int) {
        val queue = recentQueue()
        val capped = RecentQueueLimit.normalize(limit)
        if (queue.songIds.size <= capped) return
        val ids = queue.songIds.take(capped)
        val currentId = queue.songIds.getOrNull(queue.currentIndex)
        val index = currentId?.let { ids.indexOf(it) }?.takeIf { it >= 0 } ?: 0
        queues[queue.id] = queue.copy(songIds = ids, currentIndex = index)
    }

    fun clearQueue(queueId: Int) {
        val id = requireQueueId(queueId)
        queues[id] = queue(id).copy(songIds = emptyList(), currentIndex = 0, positionMs = 0L)
    }

    fun shuffleQueue(queueId: Int, playingSongId: Long? = null) {
        val id = requireQueueId(queueId)
        queues[id] = shuffleTrack(queue(id), playingSongId)
    }

    fun sortQueue(queueId: Int, key: SongSortKey, ascending: Boolean) {
        val id = requireQueueId(queueId)
        queues[id] = sortTrack(queue(id), key, ascending)
    }

    fun combineQueues(leftId: Int, rightId: Int, op: QueueSetOp, resultName: String): PlaybackQueue {
        val left = queue(requireQueueId(leftId)).songIds
        val right = queue(requireQueueId(rightId)).songIds
        val rightSet = right.toSet()
        val leftSet = left.toSet()
        val result = when (op) {
            QueueSetOp.UNION -> left + right.filter { it !in leftSet }
            QueueSetOp.DIFFERENCE -> left.filter { it !in rightSet }
            QueueSetOp.INTERSECTION -> left.filter { it in rightSet }
            QueueSetOp.SYMMETRIC_DIFFERENCE ->
                left.filter { it !in rightSet } + right.filter { it !in leftSet }
        }
        val queue = createQueue(resultName)
        replaceQueueSongs(queue.id, result)
        return queue(queue.id)
    }

    fun exportSongsToQueue(queueId: Int, songIds: List<Long>, replace: Boolean) {
        val id = requireQueueId(queueId)
        val valid = resolvedSongIds(songIds)
        if (replace) {
            replaceQueueSongs(id, valid, startIndex = 0, positionMs = 0L)
            return
        }
        valid.forEach { enqueue(id, it) }
    }

    fun createStation(rawName: String, filter: SongFilter): Station {
        val name = uniqueStationName(rawName)
        val station = Station(id = nextStationId++, name = name, filter = filter)
        stations[station.id] = station
        refreshStation(station.id)
        return station(station.id)
    }

    fun copyStation(stationId: Long, rawName: String): Station {
        val source = station(stationId)
        val copy = createStation(rawName, source.filter)
        stations[copy.id] = station(copy.id).copy(
            songIds = source.songIds,
            currentIndex = source.currentIndex,
            positionMs = source.positionMs,
            shuffleEnabled = source.shuffleEnabled,
            repeatMode = source.repeatMode,
            playbackSpeed = source.playbackSpeed,
        )
        return station(copy.id)
    }

    fun setStationPlaybackModes(
        stationId: Long,
        shuffleEnabled: Boolean,
        repeatMode: Int,
        playbackSpeed: Float,
    ) {
        val station = station(stationId)
        stations[stationId] = station.copy(
            shuffleEnabled = shuffleEnabled,
            repeatMode = repeatMode.coerceIn(0, 2),
            playbackSpeed = PlaybackSpeeds.normalize(playbackSpeed),
        )
    }

    fun seedPlaybackModes(shuffleEnabled: Boolean, repeatMode: Int, playbackSpeed: Float) {
        val speed = PlaybackSpeeds.normalize(playbackSpeed)
        val repeat = repeatMode.coerceIn(0, 2)
        queues.keys.toList().forEach { id ->
            queues[id] = queue(id).copy(
                shuffleEnabled = shuffleEnabled,
                repeatMode = repeat,
                playbackSpeed = speed,
            )
        }
        stations.keys.toList().forEach { id ->
            stations[id] = station(id).copy(
                shuffleEnabled = shuffleEnabled,
                repeatMode = repeat,
                playbackSpeed = speed,
            )
        }
    }

    fun updateStationFilter(stationId: Long, filter: SongFilter): Station {
        val station = station(stationId)
        if (station.isSystem) {
            throw LibraryException("Параметры системной станции нельзя изменить")
        }
        stations[stationId] = station.copy(filter = filter)
        return refreshStation(stationId)
    }

    fun renameStation(stationId: Long, rawName: String) {
        val station = station(stationId)
        if (station.isSystem) {
            throw LibraryException("Станцию «${station.name}» нельзя переименовать")
        }
        val name = uniqueStationName(rawName, ignoreId = stationId)
        stations[stationId] = station.copy(name = name)
    }

    fun deleteStation(stationId: Long) {
        val station = stations[stationId] ?: throw LibraryException("Станция не найдена")
        if (station.isSystem) {
            throw LibraryException("Станцию «${station.name}» нельзя удалить")
        }
        stations.remove(stationId)
        if (activeStationId == stationId) {
            activeStationId = null
            playbackKind = PlaybackKind.QUEUE
        }
    }

    fun refreshStation(stationId: Long): Station {
        val station = station(stationId)
        val matching = filterSongs(station.filter)
        val matchingIds = matching.map { it.id }.toSet()
        val kept = station.songIds.filter { it in matchingIds }
        val appended = matching.map { it.id }.filter { it !in kept }
        val updated = pruneStation(station.copy(songIds = kept + appended))
        stations[stationId] = updated
        return updated
    }

    fun shuffleStation(stationId: Long, playingSongId: Long? = null) {
        val station = station(stationId)
        val shuffled = shuffleIds(station.songIds, station.currentIndex, playingSongId)
        stations[stationId] = station.copy(songIds = shuffled.first, currentIndex = shuffled.second)
    }

    fun sortStation(stationId: Long, key: SongSortKey, ascending: Boolean) {
        val station = station(stationId)
        val sorted = sortIds(station.songIds, station.currentIndex, key, ascending)
        stations[stationId] = station.copy(songIds = sorted.first, currentIndex = sorted.second)
    }

    fun savePlaybackProgress(queueId: Int, currentIndex: Int, positionMs: Long) {
        val id = requireQueueId(queueId)
        queues[id] = saveProgress(queue(id), currentIndex, positionMs)
    }

    fun saveStationProgress(stationId: Long, currentIndex: Int, positionMs: Long) {
        val station = station(stationId)
        stations[stationId] = saveStationProgress(station, currentIndex, positionMs)
    }

    fun saveActiveProgress(currentIndex: Int, positionMs: Long, playingSongId: Long? = null) {
        val resolved = playingSongId?.let { id ->
            val ids = when (playbackKind) {
                PlaybackKind.QUEUE -> queues[activeQueueId]?.songIds
                PlaybackKind.STATION -> activeStationId?.let { stations[it]?.songIds }
            }
            ids?.indexOf(id)?.takeIf { it >= 0 }
        } ?: currentIndex
        when (playbackKind) {
            PlaybackKind.QUEUE -> savePlaybackProgress(activeQueueId, resolved, positionMs)
            PlaybackKind.STATION -> activeStationId?.let { saveStationProgress(it, resolved, positionMs) }
        }
    }

    fun switchQueue(targetQueueId: Int, currentIndex: Int, positionMs: Long): PlaybackQueue {
        saveActiveProgress(currentIndex, positionMs)
        activeQueueId = requireQueueId(targetQueueId)
        playbackKind = PlaybackKind.QUEUE
        return activeQueue()
    }

    fun switchStation(stationId: Long, currentIndex: Int, positionMs: Long): Station {
        saveActiveProgress(currentIndex, positionMs)
        refreshStation(stationId)
        activeStationId = stationId
        playbackKind = PlaybackKind.STATION
        return station(stationId)
    }

    fun snapshot(): LibrarySnapshot = LibrarySnapshot(
        songs = songs(),
        tags = tags.values.toList(),
        songTags = songTags.mapValues { it.value.toSet() },
        playlists = playlists(),
        playlistSongs = playlistSongs.mapValues { it.value.toList() },
        queues = queues(),
        stations = stations(),
        activeQueueId = activeQueueId,
        activeStationId = activeStationId,
        playbackKind = playbackKind,
        nextTagId = nextTagId,
        nextPlaylistId = nextPlaylistId,
        nextQueueId = nextQueueId,
        nextStationId = nextStationId,
    )

    fun resetDatabase() {
        markLibraryChanged()
        tags.clear()
        songTags.clear()
        playlists.clear()
        playlistSongs.clear()
        queues.clear()
        nextTagId = 1L
        nextPlaylistId = 1L
        nextQueueId = 0
        activeQueueId = 0
        activeStationId = null
        playbackKind = PlaybackKind.QUEUE
        seedDefaultTags()
        val durationTags = durationTagsByName()
        val ratingTags = ratingTags()
        songs.keys.forEach { songId ->
            songTags[songId] = mutableSetOf()
            applyAutoDurationTags(songId, durationTags)
            applyMissingRating(songId, ratingTags)
        }
        seedDefaultQueues()
        stations.keys.toList().forEach { stationId ->
            if (!stations.getValue(stationId).isSystem) {
                stations.remove(stationId)
            }
        }
        stations.keys.toList().forEach { stationId ->
            val station = stations.getValue(stationId)
            stations[stationId] = station.copy(
                songIds = emptyList(),
                currentIndex = 0,
                positionMs = 0L,
                shuffleEnabled = false,
                repeatMode = 0,
                playbackSpeed = 1f,
            )
        }
        nextStationId = maxOf(nextStationId, (stations.keys.maxOrNull() ?: 0L) + 1L)
        ensureSystemStations()
        markLibraryChanged()
    }

    fun restore(
        snapshot: LibrarySnapshot,
        refreshStations: Boolean = true,
        onProgress: (String) -> Unit = {},
    ) {
        onProgress(
            if (snapshot.songs.isEmpty()) {
                "Восстанавливаю сохранённую библиотеку…"
            } else {
                "Восстанавливаю ${snapshot.songs.size} песен…"
            },
        )
        markLibraryChanged()
        songs.clear()
        tags.clear()
        songTags.clear()
        playlists.clear()
        playlistSongs.clear()
        queues.clear()
        stations.clear()

        snapshot.songs.forEach { song ->
            val restored = if (song.mediaStoreId == 0L) song.copy(mediaStoreId = song.id) else song
            songs[restored.id] = restored
        }
        snapshot.tags.forEach { tags[it.id] = it }
        snapshot.songTags.forEach { (songId, tagIds) ->
            songTags[songId] = tagIds.toMutableSet()
        }
        snapshot.playlists.forEach { playlists[it.id] = it }
        snapshot.playlists.forEach { playlist ->
            playlistSongs[playlist.id] = snapshot.playlistSongs[playlist.id].orEmpty().toMutableList()
        }
        snapshot.queues.forEach { queue -> queues[queue.id] = queue }
        snapshot.stations.forEach { station -> stations[station.id] = station }
        if (queues.isEmpty()) seedDefaultQueues()
        ensureSearchQueue()
        ensureRecentQueue()
        activeQueueId = if (snapshot.activeQueueId in queues) snapshot.activeQueueId else queues.keys.first()
        activeStationId = snapshot.activeStationId?.takeIf { it in stations }
        playbackKind = if (snapshot.playbackKind == PlaybackKind.STATION && activeStationId != null) {
            PlaybackKind.STATION
        } else {
            PlaybackKind.QUEUE
        }
        nextTagId = snapshot.nextTagId
        nextPlaylistId = snapshot.nextPlaylistId
        nextQueueId = maxOf(snapshot.nextQueueId, (queues.keys.maxOrNull() ?: -1) + 1)
        nextStationId = maxOf(snapshot.nextStationId, (stations.keys.maxOrNull() ?: 0L) + 1L)

        seedDefaultTags()
        onProgress("Назначаю оценки и теги длительности…")
        val durationTags = durationTagsByName()
        val durationTagIds = durationTags.values.mapTo(HashSet()) { it.id }
        val ratingTags = ratingTags()
        songs.keys.forEach {
            applyAutoDurationTags(it, durationTags, durationTagIds)
            applyMissingRating(it, ratingTags)
        }
        ensureSystemStations(refreshExisting = refreshStations)
        nextStationId = maxOf(nextStationId, (stations.keys.maxOrNull() ?: 0L) + 1L)
        if (refreshStations) {
            val stationIds = stations.keys.toList()
            stationIds.forEachIndexed { index, stationId ->
                if (index == 0 || index == stationIds.lastIndex || index % 4 == 0) {
                    onProgress("Обновляю станции: ${index + 1} из ${stationIds.size}")
                }
                refreshStation(stationId)
            }
        }
        repairUnresolvedSongIds()
        markLibraryChanged()
    }

    private fun seedDefaultTags() {
        migrateLegacyDurationTags()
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

    private fun migrateLegacyDurationTags() {
        tags.values.toList().forEach { tag ->
            val current = DurationTags.canonical(tag.name)
            if (current == tag.name) return@forEach
            val existing = tags.values.firstOrNull { it.name.equals(current, ignoreCase = true) }
            if (existing == null || existing.id == tag.id) {
                tags[tag.id] = tag.copy(name = current, isSystem = true)
                return@forEach
            }
            songTags.values.forEach { ids ->
                if (tag.id in ids) {
                    ids.remove(tag.id)
                    ids += existing.id
                }
            }
            stations.keys.toList().forEach { stationId ->
                val station = stations.getValue(stationId)
                val filter = station.filter
                if (tag.id !in filter.requiredTagIds && tag.id !in filter.excludedTagIds) return@forEach
                stations[stationId] = station.copy(
                    filter = filter.copy(
                        requiredTagIds = filter.requiredTagIds.map { if (it == tag.id) existing.id else it }.toSet(),
                        excludedTagIds = filter.excludedTagIds.map { if (it == tag.id) existing.id else it }.toSet(),
                    ),
                )
            }
            tags.remove(tag.id)
        }
    }

    private fun seedDefaultQueues() {
        if (queues.isNotEmpty()) return
        repeat(DEFAULT_QUEUE_COUNT) { index ->
            queues[index] = PlaybackQueue(id = index, name = defaultQueueName(index))
        }
        nextQueueId = DEFAULT_QUEUE_COUNT
        activeQueueId = 0
        ensureSearchQueue()
        ensureRecentQueue()
    }

    private fun ensureSearchQueue() {
        val marked = queues.values.filter { it.isSearchQueue }
        val named = queues.values.firstOrNull { it.name.equals(SEARCH_QUEUE_NAME, ignoreCase = true) }
        val keep = marked.firstOrNull() ?: named
        if (keep == null) {
            val queue = PlaybackQueue(id = nextQueueId++, name = SEARCH_QUEUE_NAME, isSearchQueue = true)
            queues[queue.id] = queue
            return
        }
        queues[keep.id] = keep.copy(name = SEARCH_QUEUE_NAME, isSearchQueue = true)
        queues.keys.toList().forEach { id ->
            if (id != keep.id && queues.getValue(id).isSearchQueue) {
                queues[id] = queues.getValue(id).copy(isSearchQueue = false)
            }
        }
    }

    private fun ensureRecentQueue() {
        val marked = queues.values.filter { it.isRecentQueue }
        val named = queues.values.firstOrNull { it.name.equals(RECENT_QUEUE_NAME, ignoreCase = true) }
        val keep = marked.firstOrNull() ?: named
        if (keep == null) {
            val queue = PlaybackQueue(id = nextQueueId++, name = RECENT_QUEUE_NAME, isRecentQueue = true)
            queues[queue.id] = queue
            return
        }
        queues[keep.id] = keep.copy(name = RECENT_QUEUE_NAME, isRecentQueue = true)
        queues.keys.toList().forEach { id ->
            if (id != keep.id && queues.getValue(id).isRecentQueue) {
                queues[id] = queues.getValue(id).copy(isRecentQueue = false)
            }
        }
    }

    private fun collapseIdenticalSongs(items: List<Song>): List<Song> {
        val result = mutableListOf<Song>()
        val indexByFingerprint = mutableMapOf<String, Int>()
        items.forEach { song ->
            val normalized = song.copy(copyPaths = song.allPaths())
            if (song.fingerprint.isBlank()) {
                result += normalized
                return@forEach
            }
            val existing = indexByFingerprint[song.fingerprint]
            if (existing == null) {
                indexByFingerprint[song.fingerprint] = result.size
                result += normalized
            } else {
                val kept = result[existing]
                result[existing] = kept.copy(copyPaths = (kept.allPaths() + normalized.allPaths()).distinct())
            }
        }
        return result
    }

    private fun uniquifySongs(items: List<Song>): List<Song> {
        val used = mutableSetOf<Long>()
        return items.map { song ->
            var id = song.id
            if (id == 0L || id in used) {
                id = song.mediaStoreId
            }
            while (id == 0L || id in used) {
                id += 1
            }
            used += id
            if (id == song.id) song else song.copy(id = id)
        }
    }

    private fun shareTagsByFingerprint() {
        songs.values
            .filter { it.fingerprint.isNotBlank() }
            .groupBy { it.fingerprint }
            .values
            .forEach { group ->
                if (group.size < 2) return@forEach
                val shared = group.flatMap { songTags[it.id].orEmpty() }.toMutableSet()
                group.forEach { song ->
                    songTags[song.id] = shared.toMutableSet()
                    applyAutoDurationTags(song.id)
                    applyMissingRating(song.id)
                }
            }
    }

    private fun identifySong(song: Song): Song {
        val mediaStoreId = if (song.mediaStoreId != 0L) song.mediaStoreId else song.id
        if (song.fingerprint.isBlank()) {
            return song.copy(mediaStoreId = mediaStoreId)
        }
        return song.copy(
            id = SongFingerprint.stableId(song.fingerprint),
            mediaStoreId = mediaStoreId,
        )
    }

    private fun remapSongIds(idRemap: Map<Long, Long>) {
        if (idRemap.isEmpty() || idRemap.all { it.key == it.value }) return
        val remappedTags = mutableMapOf<Long, MutableSet<Long>>()
        songTags.forEach { (songId, tagIds) ->
            val nextId = idRemap[songId] ?: songId
            remappedTags.getOrPut(nextId) { mutableSetOf() }.addAll(tagIds)
        }
        songTags.clear()
        songTags.putAll(remappedTags)
        playlistSongs.keys.toList().forEach { playlistId ->
            playlistSongs[playlistId] = playlistSongs.getValue(playlistId)
                .map { idRemap[it] ?: it }
                .distinct()
                .toMutableList()
        }
        queues.keys.toList().forEach { queueId ->
            val queue = queues.getValue(queueId)
            queues[queueId] = queue.copy(songIds = queue.songIds.map { idRemap[it] ?: it }.distinct())
        }
        stations.keys.toList().forEach { stationId ->
            val station = stations.getValue(stationId)
            stations[stationId] = station.copy(songIds = station.songIds.map { idRemap[it] ?: it }.distinct())
        }
        val remappedSongs = linkedMapOf<Long, Song>()
        songs.values.forEach { song ->
            val nextId = idRemap[song.id] ?: song.id
            remappedSongs[nextId] = song.copy(id = nextId)
        }
        songs.clear()
        songs.putAll(remappedSongs)
    }

    private fun durationTagsByName(): Map<String, Tag> =
        tags.values.filter { it.isAutomatic }.associateBy { it.name }

    private fun ratingTags(): List<Tag> = tags.values.filter { RatingTags.isRatingTag(it.name) }

    private fun applyAutoDurationTags(
        songId: Long,
        durationIds: Map<String, Tag> = durationTagsByName(),
        durationTagIds: Set<Long> = durationIds.values.mapTo(HashSet()) { it.id },
    ) {
        val song = songs[songId] ?: return
        val assigned = songTags.getOrPut(songId) { mutableSetOf() }
        var wantedCount = 0
        var missingWanted = false
        DurationTags.namesFor(song.durationMs).forEach { name ->
            val id = durationIds[name]?.id ?: return@forEach
            wantedCount++
            if (id !in assigned) missingWanted = true
        }
        var currentCount = 0
        assigned.forEach { id -> if (id in durationTagIds) currentCount++ }
        if (!missingWanted && currentCount == wantedCount) return
        val wanted = DurationTags.namesFor(song.durationMs).mapNotNullTo(HashSet()) { name ->
            durationIds[name]?.id
        }
        assigned.removeAll(durationTagIds)
        assigned.addAll(wanted)
    }

    private fun applyMissingRating(
        songId: Long,
        ratingTags: List<Tag> = ratingTags(),
    ) {
        val assigned = songTags.getOrPut(songId) { mutableSetOf() }
        val none = ratingTags.firstOrNull { it.name.equals(RatingTags.NONE, ignoreCase = true) } ?: return
        val scores = ratingTags.mapNotNull { tag ->
            tag.id.takeIf { RatingTags.isScoreTag(tag.name) && tag.id in assigned }
        }
        if (scores.size == 1 && none.id !in assigned) return
        if (scores.isEmpty() && none.id in assigned) return
        if (scores.isNotEmpty()) {
            assigned.remove(none.id)
            scores.drop(1).forEach { assigned.remove(it) }
        } else {
            assigned += none.id
        }
    }

    private fun resolveSongId(id: Long): Long? {
        if (id in songs) return id
        val matches = songs.values.filter { song ->
            song.mediaStoreId != 0L && (song.mediaStoreId == id || song.id == id)
        }
        return matches.singleOrNull()?.id
    }

    private fun resolvedSongIds(ids: List<Long>): List<Long> =
        ids.mapNotNull(::resolveSongId).distinct()

    private fun repairUnresolvedSongIds() {
        val known = songs.keys
        val listsResolved = queues.values.all { queue -> queue.songIds.all { it in known } } &&
            stations.values.all { station -> station.songIds.all { it in known } } &&
            playlistSongs.values.all { ids -> ids.all { it in known } } &&
            songTags.keys.all { it in known }
        if (listsResolved) return
        queues.keys.toList().forEach { queueId ->
            val queue = queues.getValue(queueId)
            val repaired = resolvedSongIds(queue.songIds)
            if (repaired != queue.songIds) {
                queues[queueId] = pruneTrackList(queue.copy(songIds = repaired), songs.keys)
            }
        }
        stations.keys.toList().forEach { stationId ->
            val station = stations.getValue(stationId)
            val repaired = resolvedSongIds(station.songIds)
            if (repaired != station.songIds) {
                stations[stationId] = pruneStation(station.copy(songIds = repaired))
            }
        }
        playlistSongs.keys.toList().forEach { playlistId ->
            val repaired = resolvedSongIds(playlistSongs.getValue(playlistId))
            playlistSongs[playlistId] = repaired.toMutableList()
        }
        val remappedTags = mutableMapOf<Long, MutableSet<Long>>()
        songTags.forEach { (songId, tagIds) ->
            val nextId = resolveSongId(songId) ?: return@forEach
            remappedTags.getOrPut(nextId) { mutableSetOf() }.addAll(tagIds)
        }
        if (remappedTags.keys != songTags.keys) {
            songTags.clear()
            songTags.putAll(remappedTags)
        }
    }

    private fun pruneTrackList(queue: PlaybackQueue, existing: Set<Long>): PlaybackQueue {
        val kept = resolvedSongIds(queue.songIds).filter { it in existing }
        val currentId = queue.songIds.getOrNull(queue.currentIndex)?.let(::resolveSongId)
        val newIndex = when {
            kept.isEmpty() -> 0
            else -> kept.indexOf(currentId).takeIf { it >= 0 } ?: queue.currentIndex.coerceAtMost(kept.lastIndex)
        }
        return queue.copy(
            songIds = kept,
            currentIndex = newIndex,
            positionMs = if (kept.isEmpty()) 0L else queue.positionMs,
        )
    }

    private fun pruneStation(station: Station): Station {
        val kept = resolvedSongIds(station.songIds).filter { it in songs }
        val currentId = station.songIds.getOrNull(station.currentIndex)?.let(::resolveSongId)
        val newIndex = when {
            kept.isEmpty() -> 0
            else -> kept.indexOf(currentId).takeIf { it >= 0 } ?: station.currentIndex.coerceAtMost(kept.lastIndex)
        }
        return station.copy(
            songIds = kept,
            currentIndex = newIndex,
            positionMs = if (kept.isEmpty()) 0L else station.positionMs,
        )
    }

    private fun withSongs(
        queue: PlaybackQueue,
        songIds: List<Long>,
        startIndex: Int,
        positionMs: Long,
    ): PlaybackQueue {
        val valid = resolvedSongIds(songIds)
        val index = if (valid.isEmpty()) 0 else startIndex.coerceIn(0, valid.lastIndex)
        return queue.copy(
            songIds = valid,
            currentIndex = index,
            positionMs = if (valid.isEmpty()) 0L else positionMs.coerceAtLeast(0L),
        )
    }

    private fun removeSong(queue: PlaybackQueue, songId: Long): PlaybackQueue {
        val currentId = queue.songIds.getOrNull(queue.currentIndex)
        val kept = queue.songIds.filter { it != songId }
        val newIndex = when {
            kept.isEmpty() -> 0
            currentId == songId -> queue.currentIndex.coerceAtMost(kept.lastIndex)
            else -> kept.indexOf(currentId).takeIf { it >= 0 } ?: 0
        }
        return queue.copy(
            songIds = kept,
            currentIndex = newIndex,
            positionMs = if (currentId == songId) 0L else queue.positionMs,
        )
    }

    private fun shuffleTrack(queue: PlaybackQueue, playingSongId: Long?): PlaybackQueue {
        val shuffled = shuffleIds(queue.songIds, queue.currentIndex, playingSongId)
        return queue.copy(songIds = shuffled.first, currentIndex = shuffled.second)
    }

    private fun sortTrack(queue: PlaybackQueue, key: SongSortKey, ascending: Boolean): PlaybackQueue {
        val sorted = sortIds(queue.songIds, queue.currentIndex, key, ascending)
        return queue.copy(songIds = sorted.first, currentIndex = sorted.second)
    }

    private fun shuffleIds(
        songIds: List<Long>,
        currentIndex: Int,
        playingSongId: Long?,
    ): Pair<List<Long>, Int> {
        if (songIds.size < 2) return songIds to currentIndex
        val currentId = songIds.getOrNull(currentIndex)
        val shuffled = songIds.shuffled().toMutableList()
        if (playingSongId != null) {
            val playingIndex = shuffled.indexOf(playingSongId)
            if (playingIndex > 0) {
                shuffled.removeAt(playingIndex)
                shuffled.add(0, playingSongId)
            }
        }
        val newIndex = currentId?.let { shuffled.indexOf(it) }?.takeIf { it >= 0 } ?: 0
        return shuffled to newIndex
    }

    private fun sortIds(
        songIds: List<Long>,
        currentIndex: Int,
        key: SongSortKey,
        ascending: Boolean,
    ): Pair<List<Long>, Int> {
        val currentId = songIds.getOrNull(currentIndex)
        val titleTie = compareBy<Long> { id -> songs[id]?.let(::shownSong)?.title?.lowercase().orEmpty() }
        val comparator = when (key) {
            SongSortKey.TITLE -> titleTie
            SongSortKey.ARTIST -> compareBy<Long> { id ->
                songs[id]?.let(::shownSong)?.artist?.lowercase().orEmpty()
            }.then(titleTie)
            SongSortKey.ALBUM -> compareBy<Long> { id -> songs[id]?.album?.lowercase().orEmpty() }.then(titleTie)
            SongSortKey.DURATION -> compareBy<Long> { id -> songs[id]?.durationMs ?: 0L }.then(titleTie)
            SongSortKey.RATING -> compareBy<Long> { id -> ratingScore(id) }.then(titleTie)
            SongSortKey.DATE_ADDED -> compareBy<Long> { id -> songs[id]?.dateAddedMs ?: 0L }.then(titleTie)
        }
        val sorted = if (ascending) songIds.sortedWith(comparator) else songIds.sortedWith(comparator.reversed())
        val newIndex = currentId?.let { sorted.indexOf(it) }?.takeIf { it >= 0 } ?: 0
        return sorted to newIndex
    }

    private fun saveProgress(queue: PlaybackQueue, currentIndex: Int, positionMs: Long): PlaybackQueue {
        if (queue.songIds.isEmpty()) return queue.copy(currentIndex = 0, positionMs = 0L)
        return queue.copy(
            currentIndex = currentIndex.coerceIn(0, queue.songIds.lastIndex),
            positionMs = positionMs.coerceAtLeast(0L),
        )
    }

    private fun saveStationProgress(station: Station, currentIndex: Int, positionMs: Long): Station {
        if (station.songIds.isEmpty()) return station.copy(currentIndex = 0, positionMs = 0L)
        return station.copy(
            currentIndex = currentIndex.coerceIn(0, station.songIds.lastIndex),
            positionMs = positionMs.coerceAtLeast(0L),
        )
    }

    private fun uniqueQueueName(rawName: String): String {
        val name = normalizeName(rawName, "очереди")
        if (name.equals(SEARCH_QUEUE_NAME, ignoreCase = true)) {
            throw LibraryException("Имя «$SEARCH_QUEUE_NAME» занято системной очередью")
        }
        if (name.equals(RECENT_QUEUE_NAME, ignoreCase = true)) {
            throw LibraryException("Имя «$RECENT_QUEUE_NAME» занято системной очередью")
        }
        queues.values.firstOrNull { it.name.equals(name, ignoreCase = true) }?.let {
            throw LibraryException("Очередь «${it.name}» уже существует")
        }
        return name
    }

    fun ensureSystemStations(refreshExisting: Boolean = true) {
        SYSTEM_STATIONS.forEach { spec ->
            val existing = stations.values.firstOrNull { it.systemKind == spec.kind }
                ?: stations.values.firstOrNull { it.isSystem && it.name.equals(spec.name, ignoreCase = true) }
            val filter = spec.filter(this)
            if (existing != null) {
                val filterChanged = existing.filter != filter ||
                    existing.name != spec.name ||
                    !existing.isSystem ||
                    existing.systemKind != spec.kind
                stations[existing.id] = existing.copy(
                    name = spec.name,
                    filter = filter,
                    isSystem = true,
                    systemKind = spec.kind,
                )
                if (refreshExisting || filterChanged) refreshStation(existing.id)
                return@forEach
            }
            stations.values.firstOrNull { it.name.equals(spec.name, ignoreCase = true) }?.let { occupant ->
                stations[occupant.id] = occupant.copy(name = unusedStationName("${spec.name} (своя)"))
            }
            val station = Station(
                id = nextStationId++,
                name = spec.name,
                filter = filter,
                isSystem = true,
                systemKind = spec.kind,
            )
            stations[station.id] = station
            refreshStation(station.id)
        }
    }

    fun systemStation(kind: String): Station =
        stations.values.firstOrNull { it.systemKind == kind }
            ?: throw LibraryException("Системная станция не найдена")

    private fun uniqueStationName(rawName: String, ignoreId: Long? = null): String {
        val name = normalizeName(rawName, "станции")
        if (isReservedStationName(name)) {
            throw LibraryException("Имя «$name» занято системной станцией")
        }
        stations.values.firstOrNull {
            it.id != ignoreId && it.name.equals(name, ignoreCase = true)
        }?.let {
            throw LibraryException("Станция «${it.name}» уже существует")
        }
        return name
    }

    private fun unusedStationName(base: String): String {
        val normalized = normalizeName(base, "станции")
        if (stations.values.none { it.name.equals(normalized, ignoreCase = true) } && !isReservedStationName(normalized)) {
            return normalized
        }
        var index = 2
        while (true) {
            val candidate = "$normalized $index"
            if (stations.values.none { it.name.equals(candidate, ignoreCase = true) } && !isReservedStationName(candidate)) {
                return candidate
            }
            index++
        }
    }

    private fun isReservedStationName(name: String): Boolean = isSystemStationName(name)

    private fun ratingScore(songId: Long): Int {
        val name = tagsForSong(songId).firstOrNull { RatingTags.isRatingTag(it.name) }?.name
        return RatingTags.sortKey(name ?: RatingTags.NONE)
    }

    private fun requireSong(songId: Long) {
        if (songId !in songs) throw LibraryException("Песня не найдена")
    }

    private fun requirePlaylist(playlistId: Long) {
        if (playlistId !in playlists) throw LibraryException("Плейлист не найден")
    }

    private fun requireQueueId(queueId: Int): Int {
        if (queueId !in queues) throw LibraryException("Очередь не найдена")
        return queueId
    }

    companion object {
        const val DEFAULT_QUEUE_COUNT = 5
        const val SEARCH_QUEUE_NAME = "Текущий поиск песен"
        const val RECENT_QUEUE_NAME = "Недавно прослушанные"
        const val RINGTONES_STATION_NAME = "Рингтоны"
        const val HIGH_RATING_STATION_NAME = "Песни с высокой оценкой"
        const val UNRATED_STATION_NAME = "Песни без оценки"
        const val NO_USER_TAGS_STATION_NAME = "Песни без пользовательских тегов"
        const val UNAVAILABLE_STATION_NAME = "Недоступные песни"
        const val SYSTEM_STATION_RINGTONES = "ringtones"
        const val SYSTEM_STATION_HIGH_RATING = "highRating"
        const val SYSTEM_STATION_UNRATED = "unrated"
        const val SYSTEM_STATION_NO_USER_TAGS = "noUserTags"
        const val SYSTEM_STATION_UNAVAILABLE = "unavailable"
        const val RINGTONE_MAX_DURATION_MS = 15_000L
        const val HIGH_RATING_MIN = 7

        private data class SystemStationSpec(
            val kind: String,
            val name: String,
            val filter: (MusicLibrary) -> SongFilter,
        )

        private val SYSTEM_STATIONS = listOf(
            SystemStationSpec(
                kind = SYSTEM_STATION_RINGTONES,
                name = RINGTONES_STATION_NAME,
                filter = {
                    SongFilter(
                        maxDurationMs = RINGTONE_MAX_DURATION_MS,
                        maxDurationExclusive = true,
                    )
                },
            ),
            SystemStationSpec(
                kind = SYSTEM_STATION_HIGH_RATING,
                name = HIGH_RATING_STATION_NAME,
                filter = { SongFilter(minRating = HIGH_RATING_MIN) },
            ),
            SystemStationSpec(
                kind = SYSTEM_STATION_UNRATED,
                name = UNRATED_STATION_NAME,
                filter = { library ->
                    val tagId = library.tags().first { it.name.equals(RatingTags.NONE, ignoreCase = true) }.id
                    SongFilter(requiredTagIds = setOf(tagId))
                },
            ),
            SystemStationSpec(
                kind = SYSTEM_STATION_NO_USER_TAGS,
                name = NO_USER_TAGS_STATION_NAME,
                filter = { SongFilter(minUserTagCount = 0, maxUserTagCount = 0) },
            ),
            SystemStationSpec(
                kind = SYSTEM_STATION_UNAVAILABLE,
                name = UNAVAILABLE_STATION_NAME,
                filter = { SongFilter(unavailableOnly = true) },
            ),
        )

        fun isSystemStationName(name: String): Boolean =
            SYSTEM_STATIONS.any { it.name.equals(name, ignoreCase = true) }

        fun isBuiltInStation(station: Station): Boolean = station.isSystem

        fun defaultPinnedSystemStation(station: Station): Boolean =
            station.systemKind == SYSTEM_STATION_HIGH_RATING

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

        fun sortSongTags(items: Collection<Tag>): List<Tag> {
            if (items.size <= 1) return items.toList()
            return items.sortedWith(SONG_TAG_ORDER)
        }

        fun shuffleSongs(items: List<Song>, playingSongId: Long?): List<Song> {
            if (items.size < 2) return items
            val shuffled = items.shuffled().toMutableList()
            if (playingSongId != null) {
                val playingIndex = shuffled.indexOfFirst { it.id == playingSongId }
                if (playingIndex > 0) {
                    val playing = shuffled.removeAt(playingIndex)
                    shuffled.add(0, playing)
                }
            }
            return shuffled
        }

        private val SONG_TAG_ORDER = compareBy<Tag> { tag ->
            when {
                RatingTags.isRatingTag(tag.name) -> 0
                !tag.isAutomatic -> 1
                else -> 2
            }
        }.thenBy { tag ->
            when {
                RatingTags.isRatingTag(tag.name) -> RatingTags.sortKey(tag.name)
                tag.isAutomatic -> DurationTags.ALL.indexOf(tag.name).takeIf { it >= 0 } ?: 99
                else -> 0
            }
        }.thenBy { it.name.lowercase() }

        fun sortSongs(
            items: List<Song>,
            key: SongSortKey,
            ascending: Boolean,
            ratingOf: (Song) -> Int = { 0 },
        ): List<Song> {
            val titleTie = compareBy<Song> { it.title.lowercase() }
            val comparator = when (key) {
                SongSortKey.TITLE -> titleTie
                SongSortKey.ARTIST -> compareBy<Song> { it.artist.lowercase() }.then(titleTie)
                SongSortKey.ALBUM -> compareBy<Song> { it.album.lowercase() }.then(titleTie)
                SongSortKey.DURATION -> compareBy<Song> { it.durationMs }.then(titleTie)
                SongSortKey.RATING -> compareBy<Song>(ratingOf).then(titleTie)
                SongSortKey.DATE_ADDED -> compareBy<Song> { it.dateAddedMs }.then(titleTie)
            }
            return if (ascending) items.sortedWith(comparator) else items.sortedWith(comparator.reversed())
        }

        fun songsByArtist(items: List<Song>, artist: String): List<Song> =
            SongLists.songsOfArtist(items, artist)

        fun songsByAlbum(items: List<Song>, album: String): List<Song> =
            SongLists.songsOfAlbum(items, album)

        fun defaultQueueName(index: Int): String = "Очередь ${index + 1}"

        fun isBuiltInQueue(queue: PlaybackQueue): Boolean =
            queue.isSearchQueue || queue.isRecentQueue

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

    private fun markLibraryChanged() {
        filterCacheDirty = true
    }

    private fun ensureFilterCache() {
        if (!filterCacheDirty) return
        cachedLibrarySongs = librarySongs()
        cachedShownLibrarySongs = cachedLibrarySongs.map(::shownSong)
        cachedShownById = cachedShownLibrarySongs.associateBy { it.id }
        cachedSongTagSets = songTags.mapValues { it.value.toSet() }
        cachedUserTagIds = SongFilters.userTagIds(tags())
        cachedRatingScores = SongFilters.ratingScores(tags())
        val byTag = HashMap<Long, MutableSet<Long>>()
        cachedSongTagSets.forEach { (songId, tagIds) ->
            tagIds.forEach { tagId ->
                byTag.getOrPut(tagId) { mutableSetOf() }.add(songId)
            }
        }
        cachedSongsByTag = byTag
        filterCacheDirty = false
    }

    private fun candidateSongIds(filter: SongFilter): Set<Long>? {
        if (filter.requiredTagIds.isEmpty() && filter.excludedTagIds.isEmpty()) return null
        val libraryIds = cachedLibrarySongs.mapTo(HashSet(cachedLibrarySongs.size)) { it.id }
        val ids: MutableSet<Long> = if (filter.requiredTagIds.isEmpty()) {
            libraryIds.toMutableSet()
        } else if (filter.matchAnyRequiredTag) {
            filter.requiredTagIds.flatMapTo(HashSet()) { cachedSongsByTag[it].orEmpty() }
        } else {
            val first = filter.requiredTagIds.first()
            val acc = cachedSongsByTag[first].orEmpty().toMutableSet()
            filter.requiredTagIds.drop(1).forEach { tagId ->
                acc.retainAll(cachedSongsByTag[tagId].orEmpty())
            }
            acc
        }
        if (filter.excludedTagIds.isNotEmpty()) {
            filter.excludedTagIds.forEach { tagId ->
                ids.removeAll(cachedSongsByTag[tagId].orEmpty())
            }
        }
        ids.retainAll(libraryIds)
        return ids
    }
}
