package com.pasa.musicplayer.data

import android.net.Uri
import com.pasa.musicplayer.domain.Folders
import com.pasa.musicplayer.domain.LibraryException
import com.pasa.musicplayer.domain.LibraryScan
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
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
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

data class ScanRead(
    val previous: List<Song>,
    val epoch: Int,
    val scanned: List<Song>,
    val stamps: List<SidecarStamp>,
    val sidecarTexts: List<String>?,
)

data class ScanOutcome(
    val songs: List<Song>,
    val keptExistingLibrary: Boolean,
    val missingFingerprints: Int,
    val addedSongs: Int = 0,
    val removedSongs: Int = 0,
    val scannedCount: Int = 0,
    val unchanged: Boolean = false,
    val songsUnchanged: Boolean = false,
    val availabilityIds: Set<Long> = emptySet(),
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
    private var persisted: LibrarySnapshot? = null
    private var persistedModes: String = ""
    private var sidecarStamps: List<SidecarStamp>? = null
    @Volatile
    private var libraryEpoch = 0

    fun currentEpoch(): Int = libraryEpoch
    private var loadedSnapshot: LibrarySnapshot? = null

    suspend fun load(onProgress: (String) -> Unit = {}): LibrarySnapshot = mutex.withLock {
        if (loaded) return loadedSnapshot ?: library.snapshot()
        val loadStarted = StartupTrace.startedAt()
        onProgress("Читаю сохранённую библиотеку…")
        val fromDb = withContext(Dispatchers.IO) {
            val readStarted = StartupTrace.startedAt()
            val snapshot = readSnapshot(onProgress)
            StartupTrace.duration("чтение таблиц", readStarted)
            if (snapshot != null) {
                val restoreStarted = StartupTrace.startedAt()
                library.restore(snapshot, refreshStations = false, onProgress = onProgress)
                StartupTrace.duration("восстановление библиотеки", restoreStarted)
            }
            snapshot
        }
        StartupTrace.duration("чтение базы", loadStarted)
        persisted = fromDb ?: emptySnapshot()
        persistedModes = if (fromDb == null) "" else playbackModesSeeded
        val snapshotStarted = StartupTrace.startedAt()
        val restored = withContext(Dispatchers.Default) { library.snapshot() }
        StartupTrace.duration("снимок после чтения", snapshotStarted)
        val compareStarted = StartupTrace.startedAt()
        val unchanged = fromDb != null && withContext(Dispatchers.Default) { restored == fromDb }
        StartupTrace.duration("сверка библиотеки", compareStarted)
        if (!unchanged) {
            onProgress("Сохраняю изменения библиотеки…")
            val persistStarted = StartupTrace.startedAt()
            persistLocked()
            StartupTrace.duration("сохранение после чтения", persistStarted)
        } else {
            persisted = restored
        }
        loaded = true
        loadedSnapshot = if (fromDb != null && persisted != null) persisted else restored
        return loadedSnapshot!!
    }

    suspend fun readScan(
        excludedFolders: Set<String> = emptySet(),
        onProgress: (String) -> Unit = {},
    ): ScanRead {
        val previous: List<Song>
        val stampsBefore: List<SidecarStamp>?
        val epoch: Int
        mutex.withLock {
            previous = library.songs()
            stampsBefore = sidecarStamps
            epoch = libraryEpoch
        }
        onProgress("Сканирую аудиофайлы на устройстве…")
        val scanned = withContext(Dispatchers.IO) { scanner.scan(previous, excludedFolders, onProgress) }
        val sidecarSongs = if (ScanRules.keepExistingLibrary(previous, scanned, excludedFolders)) {
            LibraryScan.includedSongs(previous, excludedFolders)
        } else {
            LibraryScan.includedSongs(scanned, excludedFolders)
        }
        val (stamps, sidecarTexts) = withContext(Dispatchers.IO) {
            sidecarReader.readIfChanged(sidecarSongs, stampsBefore)
        }
        return ScanRead(previous, epoch, scanned, stamps, sidecarTexts)
    }

    suspend fun applyScan(
        read: ScanRead,
        excludedFolders: Set<String> = emptySet(),
        onProgress: (String) -> Unit = {},
    ): ScanOutcome {
        val previous = read.previous
        val epoch = read.epoch
        val scanned = read.scanned
        val stamps = read.stamps
        val sidecarTexts = read.sidecarTexts
        val outcome = withContext(Dispatchers.Default) {
            mutex.withLock {
                if (epoch != libraryEpoch) {
                    return@withLock ScanOutcome(
                        songs = library.songs(),
                        keptExistingLibrary = true,
                        missingFingerprints = LibraryScan.includedSongs(library.songs(), excludedFolders)
                            .count { it.fingerprint.isBlank() },
                        scannedCount = scanned.size,
                        unchanged = true,
                        songsUnchanged = true,
                    )
                }
                val before = library.snapshot()
                val foldersChanged = library.setExcludedFolders(excludedFolders)
                if (ScanRules.keepExistingLibrary(previous, scanned, excludedFolders)) {
                    if (foldersChanged) {
                        library.stations().forEach { library.refreshStation(it.id) }
                    }
                    onProgress(
                        if (scanned.isEmpty()) {
                            "Файлы не найдены, сохранённая библиотека оставлена"
                        } else {
                            "Сканирование нашло слишком мало песен, сохранённая библиотека оставлена"
                        },
                    )
                    return@withLock ScanOutcome(
                        songs = library.songs(),
                        keptExistingLibrary = true,
                        missingFingerprints = LibraryScan.includedSongs(library.songs(), excludedFolders)
                            .count { it.fingerprint.isBlank() },
                        scannedCount = scanned.size,
                        unchanged = library.snapshot() == before,
                        songsUnchanged = library.songs() == before.songs && library.snapshot().songTags == before.songTags,
                    )
                }
                lastScan = scanned
                onProgress("Обновляю теги, очереди и станции…")
                val included = LibraryScan.includedSongs(scanned, excludedFolders)
                val changed = library.replaceSongs(included) + library.syncExcludedListedSongs(scanned, excludedFolders)
                val (added, removed) = com.pasa.musicplayer.domain.LibraryChanges.counts(previous, library.songs())
                val tagsBeforeSidecar = library.snapshot().songTags
                sidecarStamps = stamps
                if (sidecarTexts != null) {
                    onProgress("Читаю теги из папок…")
                    importSidecars(sidecarTexts)
                }
                val tagChanged = library.snapshot().songTags.filter { (songId, tags) ->
                    tagsBeforeSidecar[songId].orEmpty() != tags
                }.keys
                val affectedSongs = changed + tagChanged
                if (foldersChanged) {
                    library.stations().forEach { library.refreshStation(it.id) }
                } else {
                    library.stationsAffectedBy(affectedSongs).forEach { library.refreshStation(it) }
                }
                val afterSongs = library.songs()
                val presentIds = com.pasa.musicplayer.domain.LibraryScan.presentSongIds(afterSongs, scanned)
                val availabilityIds = afterSongs.map { it.id }.filter { it in changed || it !in presentIds }.toSet()
                ScanOutcome(
                    songs = afterSongs,
                    keptExistingLibrary = false,
                    missingFingerprints = LibraryScan.includedSongs(afterSongs, excludedFolders)
                        .count { it.fingerprint.isBlank() },
                    addedSongs = added,
                    removedSongs = removed,
                    scannedCount = scanned.size,
                    unchanged = library.snapshot() == before,
                    songsUnchanged = afterSongs == before.songs && library.snapshot().songTags == before.songTags,
                    availabilityIds = availabilityIds,
                )
            }
        }
        if (!outcome.unchanged || outcome.keptExistingLibrary) {
            persistOutsideLock()
            mutex.withLock { loadedSnapshot = library.snapshot() }
        }
        return outcome
    }

    fun knownLibraryFolderSongs(): List<Song> = lastScan.ifEmpty { library.songs() }

    fun knownLibraryFolders(excludedFolders: Set<String>): List<String> {
        return Folders.libraryFolders(knownLibraryFolderSongs(), excludedFolders)
    }

    suspend fun applyStartupLibraryView(
        excludedFolders: Set<String>,
        guessArtistFromTitle: Boolean,
        showOriginalTitles: Boolean,
        minLibraryDurationMs: Long,
    ) = mutex.withLock {
        library.setExcludedFolders(excludedFolders)
        library.setGuessArtistFromTitle(guessArtistFromTitle)
        library.setShowOriginalTitles(showOriginalTitles)
        library.setMinLibraryDurationMs(minLibraryDurationMs)
    }

    suspend fun applyExcludedFolders(excludedFolders: Set<String>) = mutate {
        if (library.setExcludedFolders(excludedFolders)) {
            withContext(Dispatchers.Default) {
                library.stations().forEach { library.refreshStation(it.id) }
            }
        }
    }

    suspend fun applyGuessArtistFromTitle(enabled: Boolean) = mutate {
        if (library.setGuessArtistFromTitle(enabled)) {
            library.stations().forEach { library.refreshStation(it.id) }
        }
    }

    suspend fun applyShowOriginalTitles(enabled: Boolean) = mutate {
        if (library.setShowOriginalTitles(enabled)) {
            library.stations().forEach { library.refreshStation(it.id) }
        }
    }

    suspend fun applyMinLibraryDurationMs(durationMs: Long) = mutate {
        if (library.setMinLibraryDurationMs(durationMs)) {
            library.stations().forEach { library.refreshStation(it.id) }
        }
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

    suspend fun snapshot(): LibrarySnapshot {
        val started = android.os.SystemClock.elapsedRealtime()
        return mutex.withLock {
            PerfLog.noteWait("база", android.os.SystemClock.elapsedRealtime() - started)
            withContext(Dispatchers.Default) { library.snapshot() }.also { loadedSnapshot = it }
        }
    }

    fun cachedSnapshot(): LibrarySnapshot? = loadedSnapshot

    suspend fun playbackLists(): PlaybackLists = mutex.withLock {
        PlaybackLists(
            queues = library.queues(),
            stations = library.stations(),
            activeQueueId = library.activeQueueId,
            activeStationId = library.activeStationId,
            playbackKind = library.playbackKind,
        )
    }

    suspend fun exportBackup(settings: AppSettings? = null): String =
        mutex.withLock { LibraryBackup.encode(library, settings) }

    fun settingsFromBackup(text: String): AppSettings? = LibraryBackup.settingsOf(text)

    suspend fun resetDatabase() = mutex.withLock {
        library.resetDatabase()
        libraryEpoch += 1
        lastScan = library.songs()
        playbackModesSeeded = ""
        sidecarStamps = withContext(Dispatchers.IO) { sidecarReader.stamps(library.songs()) }
        persistLocked()
        loadedSnapshot = library.snapshot()
    }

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
        persisted = library.snapshot()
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

    suspend fun setUnavailableSongIds(ids: Set<Long>): Boolean = mutex.withLock {
        val changed = library.setUnavailableSongIds(ids)
        if (changed) {
            library.stations().filter { it.filter.unavailableOnly }.forEach { persistStationLocked(it.id) }
        }
        changed
    }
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
        persisted = library.snapshot()
    }

    private suspend fun <T> mutate(block: suspend () -> T): T = mutex.withLock {
        libraryEpoch += 1
        val result = block()
        persistLocked()
        result
    }

    private suspend fun <T> mutateQueue(queueId: Int, block: suspend () -> T): T = mutex.withLock {
        libraryEpoch += 1
        val result = block()
        persistQueueLocked(queueId)
        result
    }

    private suspend fun <T> mutateStation(stationId: Long, block: suspend () -> T): T = mutex.withLock {
        libraryEpoch += 1
        val result = block()
        persistStationLocked(stationId)
        result
    }

    private suspend fun <T> mutateSongs(songIds: Collection<Long>, block: suspend () -> T): T = mutex.withLock {
        libraryEpoch += 1
        val result = block()
        persistSongTagsLocked(songIds)
        result
    }

    private suspend fun persistOutsideLock() {
        while (true) {
            val snapshot: com.pasa.musicplayer.domain.LibrarySnapshot
            val before: com.pasa.musicplayer.domain.LibrarySnapshot
            val modesBefore: String
            val modesAfter: String
            val epoch: Int
            mutex.withLock {
                snapshot = library.snapshot()
                before = persisted ?: emptySnapshot()
                modesBefore = persistedModes
                modesAfter = playbackModesSeeded
                epoch = libraryEpoch
            }
            val diff = withContext(Dispatchers.Default) {
                libraryDiff(before, snapshot, modesBefore, modesAfter)
            }
            val written = mutex.withLock {
                if (libraryEpoch != epoch || library.snapshot() != snapshot) return@withLock false
                if (!diff.isEmpty()) {
                    withContext(Dispatchers.IO) { dao.applyLibraryDiff(diff) }
                }
                persisted = snapshot
                persistedModes = modesAfter
                loadedSnapshot = snapshot
                true
            }
            if (written) return
        }
    }

    private suspend fun persistLocked() {
        val snapshot = withContext(Dispatchers.Default) { library.snapshot() }
        val before = persisted ?: emptySnapshot()
        val diff = withContext(Dispatchers.Default) {
            libraryDiff(before, snapshot, persistedModes, playbackModesSeeded)
        }
        if (!diff.isEmpty()) {
            withContext(Dispatchers.IO) { dao.applyLibraryDiff(diff) }
        }
        persisted = snapshot
        persistedModes = playbackModesSeeded
        loadedSnapshot = snapshot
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
        persisted = library.snapshot()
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
        persisted = library.snapshot()
    }

    private suspend fun persistSongTagsLocked(songIds: Collection<Long>) {
        val ids = songIds.distinct()
        if (ids.isEmpty()) return
        val tags = ids.flatMap { songId ->
            library.tagIdsForSong(songId).map { tagId -> SongTagEntity(songId, tagId) }
        }
        withContext(Dispatchers.IO) { dao.replaceSongTags(ids, tags) }
        persisted = library.snapshot()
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
        unavailableOnly = station.filter.unavailableOnly,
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
        persisted = library.snapshot()
    }

    private suspend fun readSnapshot(onProgress: (String) -> Unit = {}): LibrarySnapshot? = coroutineScope {
        onProgress("Читаю песни…")
        val songsDeferred = async { dao.songs() }
        val tagsDeferred = async { dao.tags() }
        val queuesDeferred = async { dao.queues() }
        val songTagsDeferred = async { dao.songTags() }
        val playlistSongsDeferred = async { dao.playlistSongs() }
        val queueSongsDeferred = async { dao.queueSongs() }
        val stationSongsDeferred = async { dao.stationSongs() }
        val stationsDeferred = async { dao.stations() }
        val playlistsDeferred = async { dao.playlists() }
        val metaDeferred = async { dao.meta() }
        val songs = songsDeferred.await()
        onProgress(
            if (songs.isEmpty()) "Читаю теги…" else "Читаю теги: ${songs.size} песен…",
        )
        val tags = tagsDeferred.await()
        onProgress("Читаю очереди и станции…")
        val queues = queuesDeferred.await()
        if (songs.isEmpty() && tags.isEmpty() && queues.isEmpty()) {
            return@coroutineScope null
        }
        onProgress("Читаю связи тегов…")
        val songTags = songTagsDeferred.await().groupBy({ it.songId }, { it.tagId }).mapValues { it.value.toSet() }
        onProgress("Читаю списки очередей…")
        val playlists = playlistsDeferred.await()
        val playlistSongs = playlistSongsDeferred.await()
            .groupBy { it.playlistId }
            .mapValues { entry -> entry.value.sortedBy { it.position }.map { it.songId } }
        val queueSongs = queueSongsDeferred.await()
            .groupBy { it.queueId }
            .mapValues { entry -> entry.value.sortedBy { it.position }.map { it.songId } }
        onProgress("Читаю списки станций…")
        val stationSongs = stationSongsDeferred.await()
            .groupBy { it.stationId }
            .mapValues { entry -> entry.value.sortedBy { it.position }.map { it.songId } }
        val stations = stationsDeferred.await()
        val meta = metaDeferred.await().associate { it.key to it.value }
        playbackModesSeeded = meta["playbackModesSeeded"].orEmpty()
        val playbackKind = runCatching {
            PlaybackKind.valueOf(meta["playbackKind"] ?: PlaybackKind.QUEUE.name)
        }.getOrDefault(PlaybackKind.QUEUE)
        LibrarySnapshot(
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
                    originalTitle = it.originalTitle,
                    mimeType = it.mimeType,
                    year = it.year,
                    genre = it.genre,
                    bitrateKbps = it.bitrateKbps,
                )
            },
            tags = tags.map { Tag(it.id, it.name, it.isSystem) },
            songTags = songTags,
            playlists = playlists.map { Playlist(it.id, it.name) },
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
            stations = stations.sortedBy { it.sortOrder }.map { stored ->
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
                        unavailableOnly = stored.unavailableOnly,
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
                ?: ((playlists.maxOfOrNull { it.id } ?: 0L) + 1L),
            nextQueueId = meta["nextQueueId"]?.toIntOrNull()
                ?: ((queues.maxOfOrNull { it.id } ?: -1) + 1),
            nextStationId = meta["nextStationId"]?.toLongOrNull()
                ?: ((stations.maxOfOrNull { it.id } ?: 0L) + 1L),
        )
    }

    private fun emptySnapshot(): LibrarySnapshot = LibrarySnapshot(
        songs = emptyList(),
        tags = emptyList(),
        songTags = emptyMap(),
        playlists = emptyList(),
        playlistSongs = emptyMap(),
        queues = emptyList(),
        stations = emptyList(),
        activeQueueId = 0,
        activeStationId = null,
        playbackKind = PlaybackKind.QUEUE,
        nextTagId = 1L,
        nextPlaylistId = 1L,
        nextQueueId = 0,
        nextStationId = 1L,
    )

    private fun songEntity(song: Song): SongEntity = SongEntity(
        id = song.id,
        title = song.title,
        artist = song.artist,
        album = song.album,
        durationMs = song.durationMs,
        uri = song.uri,
        path = song.path,
        folder = song.folder,
        mediaStoreId = song.mediaStoreId,
        fingerprint = song.fingerprint,
        sizeBytes = song.sizeBytes,
        dateAddedMs = song.dateAddedMs,
        dateModifiedMs = song.dateModifiedMs,
        copyPaths = encodeCopyPaths(song.allPaths()),
        originalTitle = song.originalTitle,
        mimeType = song.mimeType,
        year = song.year,
        genre = song.genre,
        bitrateKbps = song.bitrateKbps,
    )

    private fun queueEntity(queue: PlaybackQueue, sortOrder: Int): QueueEntity = QueueEntity(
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
    )

    private fun metaOf(snapshot: LibrarySnapshot, modes: String): List<MetaEntity> = listOf(
        MetaEntity("activeQueueId", snapshot.activeQueueId.toString()),
        MetaEntity("activeStationId", snapshot.activeStationId?.toString().orEmpty()),
        MetaEntity("playbackKind", snapshot.playbackKind.name),
        MetaEntity("nextTagId", snapshot.nextTagId.toString()),
        MetaEntity("nextPlaylistId", snapshot.nextPlaylistId.toString()),
        MetaEntity("nextQueueId", snapshot.nextQueueId.toString()),
        MetaEntity("nextStationId", snapshot.nextStationId.toString()),
        MetaEntity("playbackModesSeeded", modes),
    )

    private fun libraryDiff(
        before: LibrarySnapshot,
        after: LibrarySnapshot,
        beforeModes: String,
        afterModes: String,
    ): LibraryDiff {
        val beforeSongs = before.songs.associateBy { it.id }
        val afterSongs = after.songs.associateBy { it.id }
        val deleteSongIds = (beforeSongs.keys - afterSongs.keys).toList()
        val upsertSongs = after.songs.filter { beforeSongs[it.id] != it }.map(::songEntity)
        val beforeTags = before.tags.associateBy { it.id }
        val afterTags = after.tags.associateBy { it.id }
        val deleteTagIds = (beforeTags.keys - afterTags.keys).toList()
        val upsertTags = after.tags.filter { beforeTags[it.id] != it }.map { TagEntity(it.id, it.name, it.isSystem) }
        val tagSongIds = (before.songTags.keys + after.songTags.keys + deleteSongIds).distinct()
        val replaceTagSongIds = tagSongIds.filter { songId ->
            songId in deleteSongIds || before.songTags[songId].orEmpty() != after.songTags[songId].orEmpty()
        }
        val upsertSongTags = replaceTagSongIds.flatMap { songId ->
            if (songId in afterSongs) {
                after.songTags[songId].orEmpty().map { tagId -> SongTagEntity(songId, tagId) }
            } else {
                emptyList()
            }
        }
        val replacePlaylists = before.playlists != after.playlists || before.playlistSongs != after.playlistSongs
        val beforeQueues = before.queues.withIndex().associate { it.value.id to it }
        val deleteQueueIds = before.queues.map { it.id }.filter { id -> after.queues.none { it.id == id } }
        val changedQueues = after.queues.mapIndexedNotNull { index, queue ->
            val old = beforeQueues[queue.id]
            if (old == null || old.index != index || old.value != queue) queue to index else null
        }
        val beforeStations = before.stations.withIndex().associate { it.value.id to it }
        val deleteStationIds = before.stations.map { it.id }.filter { id -> after.stations.none { it.id == id } }
        val changedStations = after.stations.mapIndexedNotNull { index, station ->
            val old = beforeStations[station.id]
            if (old == null || old.index != index || old.value != station) station to index else null
        }
        val meta = if (metaOf(before, beforeModes) != metaOf(after, afterModes)) metaOf(after, afterModes) else emptyList()
        return LibraryDiff(
            deleteSongIds = deleteSongIds,
            upsertSongs = upsertSongs,
            deleteTagIds = deleteTagIds,
            upsertTags = upsertTags,
            replaceTagSongIds = replaceTagSongIds,
            upsertSongTags = upsertSongTags,
            replacePlaylists = replacePlaylists,
            playlists = if (replacePlaylists) after.playlists.map { PlaylistEntity(it.id, it.name) } else emptyList(),
            playlistSongs = if (replacePlaylists) {
                after.playlistSongs.flatMap { (playlistId, songIds) ->
                    songIds.mapIndexed { index, songId -> PlaylistSongEntity(playlistId, songId, index) }
                }
            } else {
                emptyList()
            },
            deleteQueueIds = deleteQueueIds,
            queues = changedQueues.map { (queue, index) -> queueEntity(queue, index) },
            queueSongs = changedQueues.flatMap { (queue, _) ->
                queue.songIds.mapIndexed { index, songId -> QueueSongEntity(queue.id, songId, index) }
            },
            deleteStationIds = deleteStationIds,
            stations = changedStations.map { (station, index) -> stationEntity(station, index) },
            stationSongs = changedStations.flatMap { (station, _) ->
                station.songIds.mapIndexed { index, songId -> StationSongEntity(station.id, songId, index) }
            },
            meta = meta,
        )
    }
}
