package com.pasa.musicplayer.data

import android.net.Uri
import com.pasa.musicplayer.domain.Folders
import com.pasa.musicplayer.domain.LibraryException
import com.pasa.musicplayer.domain.LibrarySnapshot
import com.pasa.musicplayer.domain.ScanRules
import com.pasa.musicplayer.domain.MusicLibrary
import com.pasa.musicplayer.domain.PlaybackKind
import com.pasa.musicplayer.domain.PlaybackQueue
import com.pasa.musicplayer.domain.Playlist
import com.pasa.musicplayer.domain.QueueSetOp
import com.pasa.musicplayer.domain.Song
import com.pasa.musicplayer.domain.SongFilter
import com.pasa.musicplayer.domain.SongSortKey
import com.pasa.musicplayer.domain.Station
import com.pasa.musicplayer.domain.Tag
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

data class PlaybackLists(
    val queues: List<PlaybackQueue>,
    val stations: List<Station>,
    val activeQueueId: Int,
    val activeStationId: Long?,
    val playbackKind: PlaybackKind,
)

data class ScanOutcome(
    val songs: List<Song>,
    val keptExistingLibrary: Boolean,
    val missingFingerprints: Int,
    val addedSongs: Int = 0,
    val removedSongs: Int = 0,
    val scannedCount: Int = 0,
)

class LibraryRepository(
    private val dao: LibraryDao,
    private val scanner: MediaStoreScanner,
    private val sidecarReader: FolderSidecarReader,
) {
    private val mutex = Mutex()
    private val library = MusicLibrary()
    private var loaded = false
    private var lastScan: List<Song> = emptyList()
    private var playbackModesSeeded: String = ""

    suspend fun load() = mutex.withLock {
        if (loaded) return
        withContext(Dispatchers.IO) {
            val snapshot = readSnapshot()
            if (snapshot != null) {
                library.restore(snapshot)
            }
        }
        persistLocked()
        loaded = true
    }

    suspend fun rescan(
        excludedFolders: Set<String> = emptySet(),
        onProgress: (String) -> Unit = {},
    ): ScanOutcome = mutate {
        onProgress("Сканирую аудиофайлы на устройстве…")
        val previous = library.songs()
        val scanned = withContext(Dispatchers.IO) { scanner.scan(previous, onProgress) }
        if (ScanRules.keepExistingLibrary(previous.size, scanned.size)) {
            library.setExcludedFolders(excludedFolders)
            library.stations().forEach { library.refreshStation(it.id) }
            onProgress(
                if (scanned.isEmpty()) {
                    "Файлы не найдены, сохранённая библиотека оставлена"
                } else {
                    "Сканирование нашло слишком мало песен, сохранённая библиотека оставлена"
                },
            )
            return@mutate ScanOutcome(
                songs = library.songs(),
                keptExistingLibrary = true,
                missingFingerprints = library.songs().count { it.fingerprint.isBlank() },
                scannedCount = scanned.size,
            )
        }
        lastScan = scanned
        library.setExcludedFolders(excludedFolders)
        onProgress("Обновляю теги, очереди и станции…")
        library.replaceSongs(scanned)
        val (added, removed) = com.pasa.musicplayer.domain.LibraryChanges.counts(previous, library.songs())
        library.stations().forEach { library.refreshStation(it.id) }
        onProgress("Читаю теги из папок…")
        importSidecars(sidecarReader.readBesideSongs(library.songs()))
        ScanOutcome(
            songs = library.songs(),
            keptExistingLibrary = false,
            missingFingerprints = library.songs().count { it.fingerprint.isBlank() },
            addedSongs = added,
            removedSongs = removed,
            scannedCount = scanned.size,
        )
    }

    fun knownLibraryFolders(excludedFolders: Set<String>): List<String> {
        val source = lastScan.ifEmpty { library.songs() }
        return Folders.libraryFolders(source, excludedFolders)
    }

    suspend fun applyExcludedFolders(excludedFolders: Set<String>) = mutate {
        library.setExcludedFolders(excludedFolders)
        library.stations().forEach { library.refreshStation(it.id) }
    }

    suspend fun importTagsFromFolder(folder: String): Int = mutate {
        val text = withContext(Dispatchers.IO) { sidecarReader.readFolder(folder) } ?: return@mutate 0
        FolderSongTags.apply(library, text, library.songsInFolder(folder, recursive = true))
    }

    suspend fun importTagsFromTree(treeUri: android.net.Uri): Int = mutate {
        val text = withContext(Dispatchers.IO) { sidecarReader.readTree(treeUri) }
            ?: throw LibraryException("В папке нет файла с тегами песен")
        val applied = FolderSongTags.apply(library, text)
        if (applied == 0 && FolderSongTags.decode(text).isEmpty()) {
            throw LibraryException("Файл с тегами песен не прочитан")
        }
        applied
    }

    private fun importSidecars(texts: List<String>) {
        texts.forEach { text ->
            runCatching { FolderSongTags.apply(library, text) }
        }
    }

    suspend fun snapshot(): LibrarySnapshot = mutex.withLock { library.snapshot() }

    suspend fun playbackLists(): PlaybackLists = mutex.withLock {
        PlaybackLists(
            queues = library.queues(),
            stations = library.stations(),
            activeQueueId = library.activeQueueId,
            activeStationId = library.activeStationId,
            playbackKind = library.playbackKind,
        )
    }

    suspend fun exportBackup(): String = mutex.withLock { LibraryBackup.encode(library) }

    suspend fun importBackup(text: String) = mutex.withLock {
        val before = library.snapshot()
        try {
            LibraryBackup.restore(library, text)
            persistLocked()
        } catch (error: Throwable) {
            library.restore(before)
            persistLocked()
            throw error
        }
    }

    suspend fun mergeBackup(text: String) = mutex.withLock {
        val parsed = LibraryBackup.parse(text)
        val before = library.snapshot()
        try {
            LibraryBackup.merge(library, parsed)
            persistLocked()
        } catch (error: Throwable) {
            library.restore(before)
            persistLocked()
            throw error
        }
    }

    suspend fun seedPlaybackModesIfNeeded(shuffleEnabled: Boolean, repeatMode: Int, playbackSpeed: Float) =
        mutex.withLock {
            if (playbackModesSeeded == "1") return@withLock
            library.seedPlaybackModes(shuffleEnabled, repeatMode, playbackSpeed)
            playbackModesSeeded = "1"
            persistLocked()
        }

    suspend fun setQueuePlaybackModes(
        queueId: Int,
        shuffleEnabled: Boolean,
        repeatMode: Int,
        playbackSpeed: Float,
    ) = mutateQueue(queueId) {
        library.setQueuePlaybackModes(queueId, shuffleEnabled, repeatMode, playbackSpeed)
    }

    suspend fun setStationPlaybackModes(
        stationId: Long,
        shuffleEnabled: Boolean,
        repeatMode: Int,
        playbackSpeed: Float,
    ) = mutateStation(stationId) {
        library.setStationPlaybackModes(stationId, shuffleEnabled, repeatMode, playbackSpeed)
    }

    suspend fun createTag(name: String) = mutate { library.createTag(name) }
    suspend fun renameTag(tagId: Long, name: String) = mutate { library.renameTag(tagId, name) }
    suspend fun deleteTag(tagId: Long) = mutate { library.deleteTag(tagId) }
    suspend fun addTagToSong(songId: Long, tagId: Long) = mutateSongs(listOf(songId)) {
        library.addTagToSong(songId, tagId)
    }
    suspend fun setSongRating(songId: Long, ratingName: String?) = mutateSongs(listOf(songId)) {
        library.setSongRating(songId, ratingName)
    }
    suspend fun removeTagFromSong(songId: Long, tagId: Long) = mutateSongs(listOf(songId)) {
        library.removeTagFromSong(songId, tagId)
    }
    suspend fun addTagToFolder(folder: String, tagId: Long, recursive: Boolean) = mutex.withLock {
        library.addTagToFolder(folder, tagId, recursive)
        persistSongTagsLocked(library.songsInFolder(folder, recursive).map { it.id })
    }
    suspend fun addTagsToFolder(folder: String, tagIds: Collection<Long>, recursive: Boolean) = mutex.withLock {
        library.addTagsToFolder(folder, tagIds, recursive)
        persistSongTagsLocked(library.songsInFolder(folder, recursive).map { it.id })
    }
    suspend fun addTagsToSongs(songIds: Collection<Long>, tagIds: Collection<Long>) = mutateSongs(songIds) {
        library.addTagsToSongs(songIds, tagIds)
    }
    suspend fun removeTagsFromSongs(songIds: Collection<Long>, tagIds: Collection<Long>) = mutateSongs(songIds) {
        library.removeTagsFromSongs(songIds, tagIds)
    }
    suspend fun removeTagsFromFolder(folder: String, tagIds: Collection<Long>, recursive: Boolean) = mutex.withLock {
        library.removeTagsFromFolder(folder, tagIds, recursive)
        persistSongTagsLocked(library.songsInFolder(folder, recursive).map { it.id })
    }

    suspend fun createPlaylist(name: String) = mutate { library.createPlaylist(name) }
    suspend fun renamePlaylist(id: Long, name: String) = mutate { library.renamePlaylist(id, name) }
    suspend fun deletePlaylist(id: Long) = mutate { library.deletePlaylist(id) }
    suspend fun addSongToPlaylist(playlistId: Long, songId: Long) = mutate {
        library.addSongToPlaylist(playlistId, songId)
    }
    suspend fun removeSongFromPlaylist(playlistId: Long, songId: Long) = mutate {
        library.removeSongFromPlaylist(playlistId, songId)
    }
    suspend fun songsInPlaylist(playlistId: Long) = mutex.withLock { library.songsInPlaylist(playlistId) }

    suspend fun createQueue(name: String) = mutate { library.createQueue(name) }
    suspend fun deleteQueue(queueId: Int) = mutate { library.deleteQueue(queueId) }
    suspend fun renameQueue(queueId: Int, name: String) = mutate { library.renameQueue(queueId, name) }
    suspend fun copyQueue(queueId: Int, name: String) = mutate { library.copyQueue(queueId, name) }
    suspend fun searchQueueId(): Int = mutex.withLock { library.searchQueue().id }

    suspend fun rememberPlayed(
        songId: Long,
        limit: Int,
        keepPlayback: Boolean,
        playingSongId: Long? = null,
    ): Boolean = mutex.withLock {
        val changed = library.rememberPlayed(songId, limit, keepPlayback, playingSongId)
        if (changed) persistLocked()
        changed
    }

    suspend fun trimRecentQueue(limit: Int) = mutate { library.trimRecentQueue(limit) }

    suspend fun mergeUserTags(keepId: Long, dropId: Long) = mutate { library.mergeUserTags(keepId, dropId) }
    suspend fun replaceQueueSongs(
        queueId: Int,
        songIds: List<Long>,
        startIndex: Int,
        positionMs: Long = 0L,
    ) = mutateQueue(queueId) { library.replaceQueueSongs(queueId, songIds, startIndex, positionMs) }
    suspend fun enqueue(queueId: Int, songId: Long): Boolean = mutateQueue(queueId) {
        library.enqueue(queueId, songId)
    }
    suspend fun playNext(queueId: Int, songId: Long): Boolean = mutateQueue(queueId) {
        library.playNext(queueId, songId)
    }
    suspend fun playNextStation(stationId: Long, songId: Long): Boolean = mutateStation(stationId) {
        library.playNextStation(stationId, songId)
    }
    suspend fun removeFromQueue(queueId: Int, songId: Long) = mutateQueue(queueId) {
        library.removeFromQueue(queueId, songId)
    }
    suspend fun restoreQueueSong(
        queueId: Int,
        songId: Long,
        index: Int,
        wasCurrent: Boolean,
        positionMs: Long,
    ) = mutateQueue(queueId) {
        library.restoreQueueSong(queueId, songId, index, wasCurrent, positionMs)
    }
    suspend fun moveQueueSong(queueId: Int, fromIndex: Int, toIndex: Int) = mutateQueue(queueId) {
        library.moveQueueSong(queueId, fromIndex, toIndex)
    }
    suspend fun clearQueue(queueId: Int) = mutateQueue(queueId) { library.clearQueue(queueId) }
    suspend fun shuffleQueue(queueId: Int, playingSongId: Long? = null) = mutateQueue(queueId) {
        library.shuffleQueue(queueId, playingSongId)
    }
    suspend fun sortQueue(queueId: Int, key: SongSortKey, ascending: Boolean) = mutateQueue(queueId) {
        library.sortQueue(queueId, key, ascending)
    }
    suspend fun moveQueue(fromIndex: Int, toIndex: Int) = mutate {
        library.moveQueue(fromIndex, toIndex)
    }
    suspend fun reorderQueues(orderedIds: List<Int>) = mutate { library.reorderQueues(orderedIds) }
    suspend fun combineQueues(leftId: Int, rightId: Int, op: QueueSetOp, resultName: String) = mutate {
        library.combineQueues(leftId, rightId, op, resultName)
    }
    suspend fun exportSongsToQueue(queueId: Int, songIds: List<Long>, replace: Boolean) = mutateQueue(queueId) {
        library.exportSongsToQueue(queueId, songIds, replace)
    }
    suspend fun savePlaybackProgress(queueId: Int, currentIndex: Int, positionMs: Long) = mutex.withLock {
        library.savePlaybackProgress(queueId, currentIndex, positionMs)
        val queue = library.queue(queueId)
        withContext(Dispatchers.IO) {
            dao.updateQueueProgress(queue.id, queue.currentIndex, queue.positionMs)
        }
    }
    suspend fun saveActiveProgress(
        currentIndex: Int,
        positionMs: Long,
        playingSongId: Long? = null,
    ) = mutex.withLock {
        library.saveActiveProgress(currentIndex, positionMs, playingSongId)
        persistActiveProgressLocked()
    }
    suspend fun switchQueue(targetQueueId: Int, currentIndex: Int, positionMs: Long) = mutate {
        library.switchQueue(targetQueueId, currentIndex, positionMs)
    }

    suspend fun createStation(name: String, filter: SongFilter) = mutate { library.createStation(name, filter) }
    suspend fun copyStation(stationId: Long, name: String) = mutate { library.copyStation(stationId, name) }
    suspend fun moveStation(fromIndex: Int, toIndex: Int) = mutate { library.moveStation(fromIndex, toIndex) }
    suspend fun reorderStations(orderedIds: List<Long>) = mutate { library.reorderStations(orderedIds) }
    suspend fun renameStation(stationId: Long, name: String) = mutate { library.renameStation(stationId, name) }
    suspend fun updateStationFilter(stationId: Long, filter: SongFilter) = mutateStation(stationId) {
        library.updateStationFilter(stationId, filter)
    }
    suspend fun deleteStation(stationId: Long) = mutate { library.deleteStation(stationId) }
    suspend fun refreshStation(stationId: Long) = mutateStation(stationId) { library.refreshStation(stationId) }
    suspend fun shuffleStation(stationId: Long, playingSongId: Long? = null) = mutateStation(stationId) {
        library.shuffleStation(stationId, playingSongId)
    }
    suspend fun sortStation(stationId: Long, key: SongSortKey, ascending: Boolean) = mutateStation(stationId) {
        library.sortStation(stationId, key, ascending)
    }
    suspend fun switchStation(stationId: Long, currentIndex: Int, positionMs: Long) = mutate {
        library.switchStation(stationId, currentIndex, positionMs)
    }
    suspend fun saveStationProgress(stationId: Long, currentIndex: Int, positionMs: Long) = mutex.withLock {
        library.saveStationProgress(stationId, currentIndex, positionMs)
        val station = library.station(stationId)
        withContext(Dispatchers.IO) {
            dao.updateStationProgress(station.id, station.currentIndex, station.positionMs)
        }
    }

    private suspend fun <T> mutate(block: suspend () -> T): T = mutex.withLock {
        val result = block()
        persistLocked()
        result
    }

    private suspend fun <T> mutateQueue(queueId: Int, block: suspend () -> T): T = mutex.withLock {
        val result = block()
        persistQueueLocked(queueId)
        result
    }

    private suspend fun <T> mutateStation(stationId: Long, block: suspend () -> T): T = mutex.withLock {
        val result = block()
        persistStationLocked(stationId)
        result
    }

    private suspend fun <T> mutateSongs(songIds: Collection<Long>, block: suspend () -> T): T = mutex.withLock {
        val result = block()
        persistSongTagsLocked(songIds)
        result
    }

    private suspend fun persistLocked() {
        val snapshot = library.snapshot()
        withContext(Dispatchers.IO) { writeSnapshot(snapshot) }
    }

    private suspend fun persistQueueLocked(queueId: Int) {
        val queue = library.queue(queueId)
        val sortOrder = library.queues().indexOfFirst { it.id == queueId }.coerceAtLeast(0)
        withContext(Dispatchers.IO) {
            dao.replaceQueueSongs(
                queue = QueueEntity(
                    id = queue.id,
                    name = queue.name,
                    currentIndex = queue.currentIndex,
                    positionMs = queue.positionMs,
                    isSearchQueue = queue.isSearchQueue,
                    sortOrder = sortOrder,
                    isRecentQueue = queue.isRecentQueue,
                    shuffleEnabled = queue.shuffleEnabled,
                    repeatMode = queue.repeatMode,
                    playbackSpeed = queue.playbackSpeed,
                ),
                songs = queue.songIds.mapIndexed { index, songId -> QueueSongEntity(queue.id, songId, index) },
            )
        }
    }

    private suspend fun persistStationLocked(stationId: Long) {
        val station = library.station(stationId)
        withContext(Dispatchers.IO) {
            dao.replaceStationSongs(
                station = stationEntity(
                    station,
                    library.stations().indexOfFirst { it.id == stationId }.coerceAtLeast(0),
                ),
                songs = station.songIds.mapIndexed { index, songId ->
                    StationSongEntity(station.id, songId, index)
                },
            )
        }
    }

    private suspend fun persistSongTagsLocked(songIds: Collection<Long>) {
        val ids = songIds.distinct()
        if (ids.isEmpty()) return
        val tags = ids.flatMap { songId ->
            library.tagIdsForSong(songId).map { tagId -> SongTagEntity(songId, tagId) }
        }
        withContext(Dispatchers.IO) { dao.replaceSongTags(ids, tags) }
    }

    private fun stationEntity(station: Station, sortOrder: Int): StationEntity = StationEntity(
        id = station.id,
        name = station.name,
        titleQuery = station.filter.titleQuery,
        minDurationMs = station.filter.minDurationMs,
        maxDurationMs = station.filter.maxDurationMs,
        minUserTagCount = station.filter.minUserTagCount,
        maxUserTagCount = station.filter.maxUserTagCount,
        minRating = station.filter.minRating,
        maxRating = station.filter.maxRating,
        matchAnyRequiredTag = station.filter.matchAnyRequiredTag,
        requiredTagIds = station.filter.requiredTagIds.joinToString(","),
        excludedTagIds = station.filter.excludedTagIds.joinToString(","),
        albumQuery = station.filter.albumQuery,
        currentIndex = station.currentIndex,
        positionMs = station.positionMs,
        sortOrder = sortOrder,
        shuffleEnabled = station.shuffleEnabled,
        repeatMode = station.repeatMode,
        playbackSpeed = station.playbackSpeed,
        isSystem = station.isSystem,
        systemKind = station.systemKind,
        maxDurationExclusive = station.filter.maxDurationExclusive,
    )

    private fun encodeCopyPaths(paths: List<String>): String = paths.joinToString("\n")

    private fun decodeCopyPaths(raw: String): List<String> =
        raw.split('\n').map { it.trim() }.filter { it.isNotEmpty() }

    private suspend fun persistActiveProgressLocked() {
        when (library.playbackKind) {
            PlaybackKind.QUEUE -> {
                val queue = library.activeQueue()
                withContext(Dispatchers.IO) {
                    dao.updateQueueProgress(queue.id, queue.currentIndex, queue.positionMs)
                }
            }
            PlaybackKind.STATION -> {
                val station = library.activeStation() ?: return
                withContext(Dispatchers.IO) {
                    dao.updateStationProgress(station.id, station.currentIndex, station.positionMs)
                }
            }
        }
    }

    private suspend fun readSnapshot(): LibrarySnapshot? {
        val songs = dao.songs()
        val tags = dao.tags()
        val queues = dao.queues()
        if (songs.isEmpty() && tags.isEmpty() && queues.isEmpty()) {
            return null
        }
        val songTags = dao.songTags().groupBy({ it.songId }, { it.tagId }).mapValues { it.value.toSet() }
        val playlistSongs = dao.playlistSongs()
            .groupBy { it.playlistId }
            .mapValues { entry -> entry.value.sortedBy { it.position }.map { it.songId } }
        val queueSongs = dao.queueSongs()
            .groupBy { it.queueId }
            .mapValues { entry -> entry.value.sortedBy { it.position }.map { it.songId } }
        val stationSongs = dao.stationSongs()
            .groupBy { it.stationId }
            .mapValues { entry -> entry.value.sortedBy { it.position }.map { it.songId } }
        val meta = dao.meta().associate { it.key to it.value }
        playbackModesSeeded = meta["playbackModesSeeded"].orEmpty()
        val playbackKind = runCatching {
            PlaybackKind.valueOf(meta["playbackKind"] ?: PlaybackKind.QUEUE.name)
        }.getOrDefault(PlaybackKind.QUEUE)
        return LibrarySnapshot(
            songs = songs.map {
                Song(
                    id = it.id,
                    title = it.title,
                    artist = it.artist,
                    album = it.album,
                    durationMs = it.durationMs,
                    uri = it.uri,
                    path = it.path,
                    folder = it.folder,
                    mediaStoreId = if (it.mediaStoreId != 0L) it.mediaStoreId else it.id,
                    fingerprint = it.fingerprint,
                    sizeBytes = it.sizeBytes,
                    dateAddedMs = it.dateAddedMs,
                    dateModifiedMs = it.dateModifiedMs,
                    copyPaths = decodeCopyPaths(it.copyPaths),
                )
            },
            tags = tags.map { Tag(it.id, it.name, it.isSystem) },
            songTags = songTags,
            playlists = dao.playlists().map { Playlist(it.id, it.name) },
            playlistSongs = playlistSongs,
            queues = queues.sortedBy { it.sortOrder }.map { stored ->
                PlaybackQueue(
                    id = stored.id,
                    name = stored.name,
                    songIds = queueSongs[stored.id].orEmpty(),
                    currentIndex = stored.currentIndex,
                    positionMs = stored.positionMs,
                    isSearchQueue = stored.isSearchQueue,
                    isRecentQueue = stored.isRecentQueue,
                    shuffleEnabled = stored.shuffleEnabled,
                    repeatMode = stored.repeatMode.coerceIn(0, 2),
                    playbackSpeed = stored.playbackSpeed,
                )
            },
            stations = dao.stations().sortedBy { it.sortOrder }.map { stored ->
                Station(
                    id = stored.id,
                    name = stored.name,
                    filter = SongFilter(
                        titleQuery = stored.titleQuery,
                        minDurationMs = stored.minDurationMs,
                        maxDurationMs = stored.maxDurationMs,
                        minUserTagCount = stored.minUserTagCount,
                        maxUserTagCount = stored.maxUserTagCount,
                        minRating = stored.minRating,
                        maxRating = stored.maxRating,
                        matchAnyRequiredTag = stored.matchAnyRequiredTag,
                        requiredTagIds = stored.requiredTagIds.split(',')
                            .mapNotNull { it.toLongOrNull() }
                            .toSet(),
                        excludedTagIds = stored.excludedTagIds.split(',')
                            .mapNotNull { it.toLongOrNull() }
                            .toSet(),
                        albumQuery = stored.albumQuery,
                        maxDurationExclusive = stored.maxDurationExclusive,
                    ),
                    songIds = stationSongs[stored.id].orEmpty(),
                    currentIndex = stored.currentIndex,
                    positionMs = stored.positionMs,
                    shuffleEnabled = stored.shuffleEnabled,
                    repeatMode = stored.repeatMode.coerceIn(0, 2),
                    playbackSpeed = stored.playbackSpeed,
                    isSystem = stored.isSystem,
                    systemKind = stored.systemKind,
                )
            },
            activeQueueId = meta["activeQueueId"]?.toIntOrNull() ?: 0,
            activeStationId = meta["activeStationId"]?.toLongOrNull(),
            playbackKind = playbackKind,
            nextTagId = meta["nextTagId"]?.toLongOrNull() ?: ((tags.maxOfOrNull { it.id } ?: 0L) + 1L),
            nextPlaylistId = meta["nextPlaylistId"]?.toLongOrNull()
                ?: ((dao.playlists().maxOfOrNull { it.id } ?: 0L) + 1L),
            nextQueueId = meta["nextQueueId"]?.toIntOrNull()
                ?: ((queues.maxOfOrNull { it.id } ?: -1) + 1),
            nextStationId = meta["nextStationId"]?.toLongOrNull()
                ?: ((dao.stations().maxOfOrNull { it.id } ?: 0L) + 1L),
        )
    }

    private suspend fun writeSnapshot(snapshot: LibrarySnapshot) {
        dao.replaceAll(
            songs = snapshot.songs.map {
                SongEntity(
                    id = it.id,
                    title = it.title,
                    artist = it.artist,
                    album = it.album,
                    durationMs = it.durationMs,
                    uri = it.uri,
                    path = it.path,
                    folder = it.folder,
                    mediaStoreId = it.mediaStoreId,
                    fingerprint = it.fingerprint,
                    sizeBytes = it.sizeBytes,
                    dateAddedMs = it.dateAddedMs,
                    dateModifiedMs = it.dateModifiedMs,
                    copyPaths = encodeCopyPaths(it.allPaths()),
                )
            },
            tags = snapshot.tags.map { TagEntity(it.id, it.name, it.isSystem) },
            songTags = snapshot.songTags.flatMap { (songId, tagIds) ->
                tagIds.map { SongTagEntity(songId, it) }
            },
            playlists = snapshot.playlists.map { PlaylistEntity(it.id, it.name) },
            playlistSongs = snapshot.playlistSongs.flatMap { (playlistId, songIds) ->
                songIds.mapIndexed { index, songId -> PlaylistSongEntity(playlistId, songId, index) }
            },
            queues = snapshot.queues.mapIndexed { index, it ->
                QueueEntity(
                    id = it.id,
                    name = it.name,
                    currentIndex = it.currentIndex,
                    positionMs = it.positionMs,
                    isSearchQueue = it.isSearchQueue,
                    sortOrder = index,
                    isRecentQueue = it.isRecentQueue,
                    shuffleEnabled = it.shuffleEnabled,
                    repeatMode = it.repeatMode,
                    playbackSpeed = it.playbackSpeed,
                )
            },
            queueSongs = snapshot.queues.flatMap { queue ->
                queue.songIds.mapIndexed { index, songId -> QueueSongEntity(queue.id, songId, index) }
            },
            stations = snapshot.stations.mapIndexed { index, station -> stationEntity(station, index) },
            stationSongs = snapshot.stations.flatMap { station ->
                station.songIds.mapIndexed { index, songId ->
                    StationSongEntity(station.id, songId, index)
                }
            },
            meta = listOf(
                MetaEntity("activeQueueId", snapshot.activeQueueId.toString()),
                MetaEntity("activeStationId", snapshot.activeStationId?.toString().orEmpty()),
                MetaEntity("playbackKind", snapshot.playbackKind.name),
                MetaEntity("nextTagId", snapshot.nextTagId.toString()),
                MetaEntity("nextPlaylistId", snapshot.nextPlaylistId.toString()),
                MetaEntity("nextQueueId", snapshot.nextQueueId.toString()),
                MetaEntity("nextStationId", snapshot.nextStationId.toString()),
                MetaEntity("playbackModesSeeded", playbackModesSeeded),
            ),
        )
    }
}
