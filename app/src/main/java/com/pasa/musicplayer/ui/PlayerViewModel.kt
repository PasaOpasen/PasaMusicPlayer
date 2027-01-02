package com.pasa.musicplayer.ui

import android.app.Application
import android.content.ComponentName
import android.content.Intent
import android.database.ContentObserver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import com.pasa.musicplayer.PasaMusicApp
import com.pasa.musicplayer.data.AppSettings
import com.pasa.musicplayer.data.LibraryRepository
import com.pasa.musicplayer.data.MediaStoreGeneration
import com.pasa.musicplayer.data.PlaybackLists
import com.pasa.musicplayer.data.SessionArtwork
import com.pasa.musicplayer.data.SongArtwork
import com.pasa.musicplayer.data.SongAvailability
import com.pasa.musicplayer.data.SongLoudness
import com.pasa.musicplayer.data.SongSoundCover
import com.pasa.musicplayer.data.StartupTrace
import com.pasa.musicplayer.data.UiIdle
import com.pasa.musicplayer.domain.PlaybackNext
import com.pasa.musicplayer.domain.PlaybackPlace
import com.pasa.musicplayer.playback.PlaybackGain
import com.pasa.musicplayer.domain.ArtistGuess
import com.pasa.musicplayer.domain.BackupProgress
import com.pasa.musicplayer.domain.DurationTags
import com.pasa.musicplayer.domain.LibraryException
import com.pasa.musicplayer.domain.LibrarySnapshot
import com.pasa.musicplayer.domain.ListenStats
import com.pasa.musicplayer.domain.MusicLibrary
import com.pasa.musicplayer.domain.Folders
import com.pasa.musicplayer.domain.PlaybackKind
import com.pasa.musicplayer.domain.PlaybackRecovery
import com.pasa.musicplayer.domain.PlaybackSpeeds
import com.pasa.musicplayer.domain.SkipAvailability
import com.pasa.musicplayer.domain.SleepTimerState
import com.pasa.musicplayer.domain.TimerSignal
import com.pasa.musicplayer.domain.stationUpdateMessage
import com.pasa.musicplayer.domain.PlaybackQueue
import com.pasa.musicplayer.domain.Playlist
import com.pasa.musicplayer.domain.PlaylistEdit
import com.pasa.musicplayer.domain.QueueSetOp
import com.pasa.musicplayer.domain.RatingTags
import com.pasa.musicplayer.domain.RecentListen
import com.pasa.musicplayer.domain.Song
import com.pasa.musicplayer.domain.SongFilter
import com.pasa.musicplayer.domain.SongFilters
import com.pasa.musicplayer.domain.SongLists
import com.pasa.musicplayer.domain.SongSortKey
import com.pasa.musicplayer.domain.displaySongs
import com.pasa.musicplayer.domain.Station
import com.pasa.musicplayer.domain.Tag
import com.pasa.musicplayer.playback.PlaybackService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.yield

data class PlayerUiState(
    val permissionGranted: Boolean = false,
    val loading: Boolean = true,
    val listsReady: Boolean = false,
    val scanning: Boolean = false,
    val loadingStatus: String = "Читаю сохранённую библиотеку…",
    val backupBusy: Boolean = false,
    val songs: List<Song> = emptyList(),
    val visibleSongs: List<Song> = emptyList(),
    val tags: List<Tag> = emptyList(),
    val songTags: Map<Long, List<Tag>> = emptyMap(),
    val playlists: List<Playlist> = emptyList(),
    val playlistSongs: Map<Long, List<Song>> = emptyMap(),
    val queues: List<PlaybackQueue> = emptyList(),
    val stations: List<Station> = emptyList(),
    val activeQueueId: Int = 0,
    val activeStationId: Long? = null,
    val playbackKind: PlaybackKind = PlaybackKind.QUEUE,
    val filter: SongFilter = SongFilter(),
    val searchSortKey: SongSortKey? = null,
    val searchSortAscending: Boolean = true,
    val searchShuffled: Boolean = false,
    val searchOrder: List<Long> = emptyList(),
    val currentSong: Song? = null,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val shuffleEnabled: Boolean = false,
    val repeatMode: Int = Player.REPEAT_MODE_OFF,
    val hasPreviousSong: Boolean = false,
    val hasNextSong: Boolean = false,
    val nextSong: Song? = null,
    val sleepTimer: SleepTimerState = SleepTimerState(),
    val timerNowMs: Long = 0L,
    val artwork: Bitmap? = null,
    val message: String? = null,
    val queueUndo: List<QueueUndo> = emptyList(),
    val queueShuffleUndo: QueueShuffleUndo? = null,
    val unavailableSongIds: Set<Long> = emptySet(),
    val playbackSpeed: Float = 1f,
    val listEnded: Boolean = false,
    val libraryFolders: List<String> = emptyList(),
    val libraryFolderSongCounts: Map<String, Pair<Int, Int>> = emptyMap(),
    val playbackPlace: String = "",
    val tagUndo: TagUndo? = null,
    val lastLibraryAdded: Int = 0,
    val lastLibraryRemoved: Int = 0,
)

data class PlaybackClock(
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val isPlaying: Boolean = false,
)

data class ScanUiState(
    val loading: Boolean = true,
    val listsReady: Boolean = false,
    val scanning: Boolean = false,
    val loadingStatus: String = "Читаю сохранённую библиотеку…",
    val backupBusy: Boolean = false,
)

data class ScanProgress(
    val running: Boolean = false,
    val status: String = "",
) {
    companion object {
        val Idle = ScanProgress()
        val IdleFlow: StateFlow<ScanProgress> = MutableStateFlow(Idle).asStateFlow()
    }
}

data class QueueUndo(
    val queueId: Int,
    val songId: Long,
    val index: Int,
    val wasCurrent: Boolean,
    val positionMs: Long,
)

private data class LoadedCore(
    val librarySongs: List<Song>,
    val tags: List<Tag>,
    val tagsBySong: Map<Long, List<Tag>>,
    val queues: List<PlaybackQueue>,
    val stations: List<Station>,
    val activeQueueId: Int,
    val activeStationId: Long?,
    val playbackKind: PlaybackKind,
    val currentSong: Song?,
    val positionMs: Long,
    val songIds: List<Long>,
)

private data class BuiltLibrary(
    val snapshot: com.pasa.musicplayer.domain.LibrarySnapshot,
    val tags: List<Tag> = emptyList(),
    val tagsBySong: Map<Long, List<Tag>>,
    val playlistSongs: Map<Long, List<Song>>,
    val librarySongs: List<Song> = emptyList(),
    val visibleSongs: List<Song> = emptyList(),
    val libraryFolders: List<String> = emptyList(),
    val libraryFolderSongCounts: Map<String, Pair<Int, Int>> = emptyMap(),
    val followSearchQueue: Boolean = false,
    val followSearchQueueShuffled: Boolean = false,
)

data class QueueShuffleUndo(
    val queueId: Int,
    val songIds: List<Long>,
    val currentIndex: Int,
    val positionMs: Long,
)

data class TagChange(
    val songId: Long,
    val tagId: Long,
)

data class TagUndo(
    val added: List<TagChange>,
    val removed: List<TagChange>,
)

class PlayerViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as PasaMusicApp
    private val repository: LibraryRepository = app.repository

    private val _state = MutableStateFlow(PlayerUiState())
    val state: StateFlow<PlayerUiState> = _state.asStateFlow()
    val libraryUi: StateFlow<PlayerUiState> = _state
        .map { current ->
            current.copy(
                unavailableSongIds = emptySet(),
                scanning = false,
                loadingStatus = "",
                timerNowMs = 0L,
            )
        }
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.Eagerly, PlayerUiState())
    val scanUi: StateFlow<ScanUiState> = _state
        .map { current ->
            ScanUiState(
                loading = current.loading,
                listsReady = current.listsReady,
                scanning = current.scanning,
                loadingStatus = current.loadingStatus,
                backupBusy = current.backupBusy,
            )
        }
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.Eagerly, ScanUiState())
    val unavailableIds: StateFlow<Set<Long>> = _state
        .map { it.unavailableSongIds }
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())
    private val _clock = MutableStateFlow(PlaybackClock())
    val clock: StateFlow<PlaybackClock> = _clock.asStateFlow()
    private val _scanProgress = MutableStateFlow(ScanProgress.Idle)
    val scanProgress: StateFlow<ScanProgress> = _scanProgress.asStateFlow()
    private suspend inline fun <T> withPlayerOps(block: suspend () -> T): T {
        val started = android.os.SystemClock.elapsedRealtime()
        return playerOps.withLock {
            com.pasa.musicplayer.data.PerfLog.noteWait("плеер", android.os.SystemClock.elapsedRealtime() - started)
            block()
        }
    }

    private val scanMutex = Mutex()
    private var scanRunning = false
    private var scanAgain = false
    private var scanAgainForce = false
    private var scannedGeneration: String? = null
    private var availabilityChecked = false
    private var folderListSource: List<com.pasa.musicplayer.domain.Song>? = null
    private var cachedLibraryFolders: List<String> = emptyList()
    private var cachedLibraryFolderCounts: Map<String, Pair<Int, Int>> = emptyMap()
    private var playerQueueApplied = false
    private var filterApplyGeneration = 0
    private val playerOps = Mutex()
    private val shareOps = Mutex()
    private var seeking = false
    private var lastPlayerSeekAt = 0L

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var controller: MediaController? = null
    private var controllerClosed = false
    private var connectingController = false
    private var controllerConnectRetries = 0
    private var queueApplyReconnects = 0
    private var controllerGeneration = 0
    private var progressJob: Job? = null
    private var applyingQueue = false
    private var publishingArtwork = false
    private var artworkSongId: Long? = null
    private var artworkJob: Job? = null
    private var soundCoverPrefetchJob: Job? = null
    private var playbackErrorCount = 0
    private var libraryLoaded = false
    private var playerSongIds: List<String>? = null
    private var availabilityJob: Job? = null
    private var mediaObserver: ContentObserver? = null
    private var mediaScanJob: Job? = null
    private var lastNotedSongId: Long? = null
    private var recentPlaybackSongId: Long? = null
    private var recentListenSongId: Long? = null
    private var recentListenMs: Long = 0L
    private var recentListenTickAt: Long = 0L
    private var sessionStartHandled = false
    private var listenSongId: Long? = null
    private var listenArtist: String = ""
    private var listenAccumulatedMs: Long = 0L
    private var listenTickAt: Long = 0L
    private var listenLastFlushAt: Long = 0L
    private var loudnessJob: Job? = null
    private var loudnessSongId: Long? = null

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            if (isPlaying) {
                playbackErrorCount = 0
            }
            _state.update { it.copy(isPlaying = isPlaying) }
            syncClock()
            trackListening()
            trackRecentListen()
            if (!isPlaying && !applyingQueue) {
                persistProgressAsync()
            }
        }

        override fun onPlayerError(error: PlaybackException) {
            val player = controller ?: return
            playbackErrorCount += 1
            val skip = PlaybackRecovery.shouldSkipToNext(
                errorCount = playbackErrorCount,
                itemCount = player.mediaItemCount,
                hasNext = player.hasNextMediaItem(),
            )
            if (skip) {
                showMessage("Песня недоступна, открываю следующую")
                player.seekToNextMediaItem()
                player.prepare()
                player.play()
            } else {
                showMessage("Не удалось воспроизвести песню")
                player.pause()
            }
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            val newSongId = mediaItem?.mediaId?.toLongOrNull()
            val completedSongId = recentPlaybackSongId
            if (newSongId != null) recentPlaybackSongId = newSongId
            if (controllerClosed || applyingQueue || publishingArtwork) return
            if (
                reason == Player.MEDIA_ITEM_TRANSITION_REASON_PLAYLIST_CHANGED &&
                mediaItem?.mediaId != null &&
                mediaItem.mediaId == _state.value.currentSong?.id?.toString()
            ) {
                return
            }
            val player = controller ?: return
            if (player.mediaItemCount == 0 || newSongId == null) return
            viewModelScope.launch {
                if (controllerClosed) return@launch
                repository.saveActiveProgress(
                    currentIndex = player.currentMediaItemIndex,
                    positionMs = player.currentPosition,
                    playingSongId = newSongId,
                )
                syncNowPlaying()
                if (
                    completedSongId != null &&
                    (
                        reason == Player.MEDIA_ITEM_TRANSITION_REASON_AUTO ||
                            reason == Player.MEDIA_ITEM_TRANSITION_REASON_REPEAT
                        )
                ) {
                    noteRecentCompleted(completedSongId)
                    noteFinishedListen(completedSongId)
                }
                trackRecentListen()
            }
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            if (playbackState == Player.STATE_ENDED && !applyingQueue) {
                persistProgressAsync()
                recentPlaybackSongId?.let {
                    noteRecentCompleted(it)
                    noteFinishedListen(it)
                }
                val player = controller
                if (player != null && player.repeatMode == Player.REPEAT_MODE_OFF) {
                    _state.update {
                        it.copy(
                            message = "Список закончился",
                            queueUndo = emptyList(),
                            listEnded = true,
                        )
                    }
                }
            }
            syncNowPlaying()
        }

        override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
            _state.update { it.copy(shuffleEnabled = shuffleModeEnabled) }
            syncNowPlaying()
        }

        override fun onRepeatModeChanged(repeatMode: Int) {
            _state.update { it.copy(repeatMode = repeatMode) }
            syncNowPlaying()
        }
    }

    init {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, listsReady = false, loadingStatus = "Читаю сохранённую библиотеку…") }
            val loadedSnapshot = repository.load { status ->
                _state.update { it.copy(loadingStatus = status) }
            }
            val loadedSettings = app.settings.settings.value
            repository.seedPlaybackModesIfNeeded(
                loadedSettings.shuffleEnabled,
                loadedSettings.repeatMode,
                loadedSettings.playbackSpeed,
            )
            withContext(Dispatchers.Default) {
                repository.applyStartupLibraryView(
                    excludedFolders = app.settings.settings.value.excludedLibraryFolders,
                    guessArtistFromTitle = app.settings.settings.value.guessArtistFromTitle,
                    showOriginalTitles = app.settings.settings.value.showOriginalTitles,
                    minLibraryDurationMs = com.pasa.musicplayer.domain.LibraryMinDuration.minDurationMs(
                        app.settings.settings.value.minLibraryDurationSec,
                    ),
                )
            }
            val savedSort = SongSortKey.entries.firstOrNull {
                it.name == app.settings.settings.value.searchSortKey
            }
            if (savedSort != null) {
                _state.update {
                    it.copy(
                        searchSortKey = savedSort,
                        searchSortAscending = app.settings.settings.value.searchSortAscending,
                    )
                }
            }
            val snapshot = repository.cachedSnapshot() ?: loadedSnapshot
            val knownTags = snapshot.tags.map { it.id }.toSet()
            _state.update { it.copy(filter = app.settings.settings.value.savedFilter(knownTags)) }
            publishLoadedCore(snapshot)
            pinBuiltInQueuesIfNeeded()
            pinBuiltInStationsIfNeeded()
            libraryLoaded = true
            restoreSessionIfReady()
            _state.update {
                it.copy(
                    loading = false,
                    playbackSpeed = app.settings.settings.value.playbackSpeed,
                    loadingStatus = if (it.songs.isEmpty()) {
                        "Сохранённая библиотека пуста, можно сканировать файлы"
                    } else {
                        "Загружено песен: ${it.songs.size}"
                    },
                )
            }
            StartupTrace.mark("главное")
            _state.update { it.copy(loadingStatus = "Собираю списки…") }
            val listsStarted = StartupTrace.startedAt()
            refreshLibrary()
            StartupTrace.duration("сборка списков", listsStarted)
            viewModelScope.launch {
                delay(2_000)
                refreshAvailability(waitForIdle = true)
            }
        }
        if (connectPlaybackForTest) connectController()
        startProgressLoop()
        viewModelScope.launch {
            app.sleepTimer.state.collect { timer ->
                _state.update { it.copy(sleepTimer = timer) }
            }
        }
        viewModelScope.launch {
            app.sleepTimer.events.collect { message ->
                showMessage(message)
            }
        }
    }

    fun startSleepTimerMinutes(minutes: Int) {
        app.sleepTimer.startMinutes(minutes)
    }

    fun startSleepTimerClock(hour: Int, minute: Int) {
        app.sleepTimer.startClock(hour, minute)
    }

    fun startSleepTimerAfterSong() {
        app.sleepTimer.startAfterSong()
    }

    fun restartSleepTimer() {
        app.sleepTimer.restart()
    }

    fun cancelSleepTimer() {
        app.sleepTimer.cancel()
    }

    fun setTimerSignal(signal: TimerSignal) {
        app.settings.setTimerSignal(signal)
    }

    fun setTimerSignalEnabled(enabled: Boolean) {
        app.settings.setTimerSignalEnabled(enabled)
    }

    fun setTimerSignalVolume(volume: String) {
        app.settings.setTimerSignalVolume(volume)
    }

    fun previewTimerSignal(signal: TimerSignal) {
        com.pasa.musicplayer.playback.TimerSignals.play(
            signal,
            com.pasa.musicplayer.domain.TimerSignalVolume.amplitude(
                app.settings.settings.value.timerSignalVolume,
            ),
        )
    }

    fun onPermissionResult(granted: Boolean) {
        _state.update { it.copy(permissionGranted = granted) }
        if (granted) {
            watchMediaStore()
            scheduleMediaScan()
        }
    }

    fun onAppVisible() {
        if (_state.value.permissionGranted) {
            watchMediaStore()
            scheduleMediaScan()
        }
    }

    fun rescan() {
        requestScan(force = true)
    }

    private fun requestScan(force: Boolean) {
        viewModelScope.launch {
            val start = scanMutex.withLock {
                if (scanRunning) {
                    scanAgain = true
                    if (force) scanAgainForce = true
                    false
                } else {
                    scanRunning = true
                    true
                }
            }
            if (!start) return@launch
            var nextForce = force
            try {
                while (true) {
                    runScan(nextForce)
                    val again = scanMutex.withLock {
                        if (scanAgain) {
                            scanAgain = false
                            val queuedForce = scanAgainForce
                            scanAgainForce = false
                            queuedForce
                        } else {
                            scanRunning = false
                            null
                        }
                    } ?: break
                    nextForce = again
                }
            } catch (cancelled: CancellationException) {
                scanMutex.withLock {
                    scanRunning = false
                    scanAgain = false
                    scanAgainForce = false
                }
                throw cancelled
            }
        }
    }

    private suspend fun runScan(force: Boolean) {
        if (!_state.value.permissionGranted) return
        if (!force) UiIdle.awaitQuiet()
        val generation = withContext(Dispatchers.IO) { MediaStoreGeneration.read(app) }
        if (!force && generation.isNotBlank() && generation == scannedGeneration) return
        _state.update { it.copy(scanning = true) }
        com.pasa.musicplayer.data.PerfLog.scanning = true
        com.pasa.musicplayer.data.PerfLog.userAction = if (force) "обновление библиотеки" else "фоновое сканирование"
        val scanStarted = StartupTrace.startedAt()
        _scanProgress.value = ScanProgress(running = true, status = "Сканирую аудиофайлы на устройстве…")
        val outcome = runCatching {
            val excludedFolders = app.settings.settings.value.excludedLibraryFolders
            val read = repository.readScan(excludedFolders) { status ->
                _scanProgress.value = ScanProgress(running = true, status = status)
            }
            if (!force) UiIdle.awaitQuiet()
            repository.applyScan(read, excludedFolders) { status ->
                _scanProgress.value = ScanProgress(running = true, status = status)
            }
        }.onFailure { showError(it) }.getOrNull()
        if (outcome != null && !outcome.unchanged) {
            if (!force) UiIdle.awaitQuiet()
            if (outcome.songsUnchanged) refreshPlaybackLists() else refreshLibrary()
            refreshAvailability(outcome.availabilityIds, waitForIdle = !force)
        }
        val notice = buildList {
            if (outcome?.keptExistingLibrary == true) {
                if (outcome.scannedCount == 0) {
                    add("Сканирование не нашло файлов, библиотека сохранена")
                } else {
                    add("Сканирование нашло слишком мало песен, библиотека сохранена")
                }
            } else if (outcome != null && (outcome.addedSongs > 0 || outcome.removedSongs > 0)) {
                add("Добавлено песен: ${outcome.addedSongs}, убрано песен: ${outcome.removedSongs}")
            }
            val missing = outcome?.missingFingerprints ?: 0
            if (missing > 0) {
                add("Не удалось прочитать $missing песен, повторю при следующем сканировании")
            }
        }.joinToString(". ")
        if (notice.isNotBlank()) showMessage(notice)
        if (outcome != null) {
            scannedGeneration = generation
            _state.update {
                it.copy(
                    lastLibraryAdded = outcome.addedSongs,
                    lastLibraryRemoved = outcome.removedSongs,
                )
            }
        }
        _state.update { it.copy(scanning = false) }
        com.pasa.musicplayer.data.PerfLog.scanning = false
        StartupTrace.duration("сканирование", scanStarted)
        _scanProgress.value = ScanProgress.Idle
    }

    fun setSkipSilence(enabled: Boolean) {
        app.settings.setSkipSilence(enabled)
    }

    fun setNormalizeVolume(enabled: Boolean) {
        app.settings.setNormalizeVolume(enabled)
        updateLoudness(_state.value.currentSong)
    }

    fun setGenerateSoundCover(enabled: Boolean) {
        app.settings.setGenerateSoundCover(enabled)
        artworkSongId = null
        loadArtwork(_state.value.currentSong)
        prefetchSoundCovers()
    }

    fun setShowRemainingTime(enabled: Boolean) {
        app.settings.setShowRemainingTime(enabled)
    }

    fun setRecentQueueLimit(limit: Int) {
        app.settings.setRecentQueueLimit(limit)
        viewModelScope.launch {
            runCatching { repository.trimRecentQueue(app.settings.settings.value.recentQueueLimit) }
                .onFailure { showError(it) }
            withPlayerOps { refreshLibrary() }
            val recent = _state.value.queues.firstOrNull { it.isRecentQueue }
            if (
                recent != null &&
                _state.value.playbackKind == PlaybackKind.QUEUE &&
                _state.value.activeQueueId == recent.id
            ) {
                applyActivePlaybackToPlayer(play = _state.value.isPlaying)
            }
        }
    }

    fun mergeUserTags(keepId: Long, dropId: Long) = mutate {
        val before = userTagSnapshot()
        repository.mergeUserTags(keepId, dropId)
        noteUserTagDelta(before, userTagSnapshot())
    }

    fun setGuessArtistFromTitle(enabled: Boolean) {
        app.settings.setGuessArtistFromTitle(enabled)
        viewModelScope.launch {
            runCatching {
                repository.applyGuessArtistFromTitle(enabled)
            }.onFailure { showError(it) }
            withPlayerOps {
                refreshLibrary()
                refreshPlayerMetadata()
            }
        }
    }

    fun setShowOriginalTitles(enabled: Boolean) {
        app.settings.setShowOriginalTitles(enabled)
        viewModelScope.launch {
            runCatching {
                repository.applyShowOriginalTitles(enabled)
            }.onFailure { showError(it) }
            withPlayerOps {
                refreshLibrary()
                refreshPlayerMetadata()
            }
        }
    }

    fun setMinLibraryDurationSec(seconds: Int) {
        app.settings.setMinLibraryDurationSec(seconds)
        viewModelScope.launch {
            _state.update { it.copy(scanning = true, loadingStatus = "Обновляю библиотеку…") }
            runCatching {
                repository.applyMinLibraryDurationMs(
                    com.pasa.musicplayer.domain.LibraryMinDuration.minDurationMs(
                        app.settings.settings.value.minLibraryDurationSec,
                    ),
                )
            }.onFailure { showError(it) }
            withPlayerOps { refreshLibrary() }
            _state.update { it.copy(scanning = false) }
        }
    }

    fun pauseIfPlaying() {
        val player = controller ?: return
        if (player.isPlaying) runCatching { player.pause() }
    }

    fun setLibraryFolderIncluded(folder: String, included: Boolean) {
        app.settings.setLibraryFolderIncluded(folder, included)
        viewModelScope.launch {
            runCatching {
                repository.applyExcludedFolders(app.settings.settings.value.excludedLibraryFolders)
            }.onFailure { showError(it) }
            withPlayerOps { refreshLibrary() }
            if (included) requestScan(force = true)
        }
    }

    fun setSettingsProfile(profileId: String) {
        val before = app.settings.settings.value
        app.settings.setSettingsProfile(profileId)
        applyResolvedSettingsSideEffects(before, app.settings.settings.value, doneMessage = null)
    }

    fun resetSettingsTab() {
        val before = app.settings.settings.value
        app.settings.resetSettingsTabToDefaults()
        applyResolvedSettingsSideEffects(before, app.settings.settings.value, doneMessage = "Настройки сброшены")
    }

    private fun foldersWereReenabled(before: Set<String>, after: Set<String>): Boolean {
        val next = after.map(Folders::normalize).toSet()
        return before.map(Folders::normalize).any { it.isNotEmpty() && it !in next }
    }

    private fun applyResolvedSettingsSideEffects(
        before: AppSettings,
        after: AppSettings,
        doneMessage: String?,
    ) {
        updateLoudness(_state.value.currentSong)
        artworkSongId = null
        loadArtwork(_state.value.currentSong)
        prefetchSoundCovers()
        viewModelScope.launch {
            val foldersChanged = before.excludedLibraryFolders != after.excludedLibraryFolders
            val recentLimitChanged = before.recentQueueLimit != after.recentQueueLimit
            val guessChanged = before.guessArtistFromTitle != after.guessArtistFromTitle
            val titlesChanged = before.showOriginalTitles != after.showOriginalTitles
            val durationChanged = before.minLibraryDurationSec != after.minLibraryDurationSec
            if (foldersChanged || recentLimitChanged || guessChanged || titlesChanged || durationChanged) {
                if (foldersChanged || durationChanged) {
                    if (durationChanged) {
                        _state.update { it.copy(scanning = true, loadingStatus = "Обновляю библиотеку…") }
                    }
                    runCatching {
                        repository.applyExcludedFolders(after.excludedLibraryFolders)
                        repository.applyMinLibraryDurationMs(
                            com.pasa.musicplayer.domain.LibraryMinDuration.minDurationMs(after.minLibraryDurationSec),
                        )
                    }.onFailure { showError(it) }
                }
                if (guessChanged || titlesChanged) {
                    runCatching {
                        repository.applyGuessArtistFromTitle(after.guessArtistFromTitle)
                        repository.applyShowOriginalTitles(after.showOriginalTitles)
                    }.onFailure { showError(it) }
                }
                if (recentLimitChanged) {
                    runCatching { repository.trimRecentQueue(after.recentQueueLimit) }
                        .onFailure { showError(it) }
                }
                withPlayerOps {
                    refreshLibrary()
                    if (guessChanged || titlesChanged) refreshPlayerMetadata()
                }
                if (durationChanged) refreshAvailability()
                if (durationChanged) {
                    _state.update { it.copy(scanning = false) }
                }
                if (foldersChanged && foldersWereReenabled(before.excludedLibraryFolders, after.excludedLibraryFolders)) {
                    requestScan(force = true)
                }
                val recent = _state.value.queues.firstOrNull { it.isRecentQueue }
                if (
                    recentLimitChanged &&
                    recent != null &&
                    _state.value.playbackKind == PlaybackKind.QUEUE &&
                    _state.value.activeQueueId == recent.id
                ) {
                    applyActivePlaybackToPlayer(play = _state.value.isPlaying)
                }
            }
            if (doneMessage != null) showMessage(doneMessage)
        }
    }

    fun updateTitleQuery(query: String) {
        UiIdle.touch()
        _state.update { it.copy(filter = it.filter.copy(titleQuery = query)) }
        rememberSearch()
        applyFilter()
    }

    fun updateDurationBounds(minMs: Long?, maxMs: Long?) {
        _state.update { it.copy(filter = it.filter.copy(minDurationMs = minMs, maxDurationMs = maxMs)) }
        rememberSearch()
        applyFilter()
    }

    fun updateUserTagBounds(minCount: Int?, maxCount: Int?) {
        _state.update {
            it.copy(filter = it.filter.copy(minUserTagCount = minCount, maxUserTagCount = maxCount))
        }
        rememberSearch()
        applyFilter()
    }

    fun updateRatingBounds(minScore: Int?, maxScore: Int?) {
        _state.update { it.copy(filter = it.filter.copy(minRating = minScore, maxRating = maxScore)) }
        rememberSearch()
        applyFilter()
    }

    fun setMatchAnyRequiredTag(enabled: Boolean) {
        _state.update { it.copy(filter = it.filter.copy(matchAnyRequiredTag = enabled)) }
        rememberSearch()
        applyFilter()
    }

    fun setQueuePinned(queueId: Int, pinned: Boolean) {
        app.settings.setQueuePinned(queueId, pinned)
    }

    private fun pinBuiltInQueuesIfNeeded() {
        val queues = _state.value.queues
        app.settings.pinBuiltInQueues(queues.filter(MusicLibrary::isBuiltInQueue).map { it.id })
    }

    private fun pinBuiltInStationsIfNeeded() {
        val stations = _state.value.stations
        app.settings.pinBuiltInStations(stations.filter(MusicLibrary::defaultPinnedSystemStation).map { it.id })
    }

    fun setStationPinned(stationId: Long, pinned: Boolean) {
        app.settings.setStationPinned(stationId, pinned)
    }

    fun setLastOpenedFolder(folder: String) {
        app.settings.setLastOpenedFolder(folder)
    }

    fun reorderQueues(orderedIds: List<Int>) = mutate { repository.reorderQueues(orderedIds) }

    fun reorderStations(orderedIds: List<Long>) = mutate { repository.reorderStations(orderedIds) }

    fun toggleFilterTag(tagId: Long) {
        _state.update { current ->
            val required = current.filter.requiredTagIds.toMutableSet()
            val excluded = current.filter.excludedTagIds.toMutableSet()
            when (tagId) {
                in required -> {
                    required.remove(tagId)
                    excluded.add(tagId)
                }
                in excluded -> excluded.remove(tagId)
                else -> required.add(tagId)
            }
            current.copy(filter = current.filter.copy(requiredTagIds = required, excludedTagIds = excluded))
        }
        rememberSearch()
        applyFilter()
    }

    fun clearFilters() {
        _state.update { it.copy(filter = SongFilter()) }
        rememberSearch()
        applyFilter()
    }

    fun clearDurationAndTags() {
        _state.update {
            it.copy(
                filter = it.filter.copy(
                    minDurationMs = null,
                    maxDurationMs = null,
                    minUserTagCount = null,
                    maxUserTagCount = null,
                    minRating = null,
                    maxRating = null,
                    matchAnyRequiredTag = false,
                    requiredTagIds = emptySet(),
                    excludedTagIds = emptySet(),
                ),
            )
        }
        rememberSearch()
        applyFilter()
    }

    fun clearFilterTag(tagId: Long) {
        _state.update { current ->
            current.copy(
                filter = current.filter.copy(
                    requiredTagIds = current.filter.requiredTagIds - tagId,
                    excludedTagIds = current.filter.excludedTagIds - tagId,
                ),
            )
        }
        rememberSearch()
        applyFilter()
    }

    fun clearDurationBounds() {
        _state.update {
            it.copy(filter = it.filter.copy(minDurationMs = null, maxDurationMs = null))
        }
        rememberSearch()
        applyFilter()
    }

    fun clearRatingBounds() {
        _state.update {
            it.copy(filter = it.filter.copy(minRating = null, maxRating = null))
        }
        rememberSearch()
        applyFilter()
    }

    fun clearTagFilters() {
        _state.update {
            it.copy(
                filter = it.filter.copy(
                    minUserTagCount = null,
                    maxUserTagCount = null,
                    matchAnyRequiredTag = false,
                    requiredTagIds = emptySet(),
                    excludedTagIds = emptySet(),
                ),
            )
        }
        rememberSearch()
        applyFilter()
    }

    fun setFilterOpenGroups(open: Set<String>) {
        app.settings.setFilterOpenGroups(open)
    }

    fun setFilterUserTagSort(byCount: Boolean, ascending: Boolean) {
        app.settings.setFilterUserTagSort(byCount, ascending)
    }

    fun shuffleSearch() {
        val shuffled = shuffledVisibleSearch()
        _state.update {
            it.copy(
                visibleSongs = shuffled,
                searchShuffled = true,
                searchSortKey = null,
                searchOrder = shuffled.map { song -> song.id },
            )
        }
        syncSearchQueueIfPlaying()
    }

    fun sortSearch(key: SongSortKey, ascending: Boolean) {
        val sorted = MusicLibrary.sortSongs(
            _state.value.visibleSongs,
            key,
            ascending,
            ratingOf = { song -> ratingOf(_state.value.songTags[song.id].orEmpty()) },
        )
        _state.update {
            it.copy(
                visibleSongs = sorted,
                searchShuffled = false,
                searchSortKey = key,
                searchSortAscending = ascending,
                searchOrder = sorted.map { song -> song.id },
            )
        }
        app.settings.setSearchSort(key.name, ascending)
        syncSearchQueueIfPlaying()
    }

    private fun shuffledVisibleSearch(): List<Song> {
        val settings = app.settings.settings.value
        val visible = _state.value.visibleSongs
        val shown = displaySongs(visible, settings.showUnavailableSongs, _state.value.unavailableSongIds)
        val shuffledShown = MusicLibrary.shuffleSongs(shown, _state.value.currentSong?.id)
        if (shown.size == visible.size) return shuffledShown
        val shownIds = shown.map { it.id }.toSet()
        return shuffledShown + visible.filter { it.id !in shownIds }
    }

    fun createTag(name: String) = mutate {
        repository.createTag(name)
        app.settings.addLibraryActions(tagsCreated = 1)
    }

    fun createTagForSong(songId: Long, name: String, assignToSong: Boolean) {
        if (name.isBlank()) return
        viewModelScope.launch {
            withPlayerOps {
                runCatching {
                    val before = userTagSnapshot()
                    val tag = repository.createTag(name)
                    app.settings.addLibraryActions(tagsCreated = 1)
                    if (assignToSong) {
                        repository.addTagToSong(songId, tag.id)
                        app.settings.noteRecentTag(tag.id)
                        val after = userTagSnapshot()
                        noteUserTagDelta(before, after)
                        offerTagUndo(
                            tagUndoOf(before.tags, after.tags, listOf(songId)),
                            "Тег назначен",
                        )
                    }
                }.onFailure { showError(it) }
                refreshLibrary()
            }
        }
    }

    fun renameTag(tagId: Long, name: String) = mutate { repository.renameTag(tagId, name) }

    fun deleteTag(tagId: Long) = mutate {
        val before = userTagSnapshot()
        repository.deleteTag(tagId)
        noteUserTagDelta(before, userTagSnapshot())
    }

    fun songsWithTag(tagId: Long): List<Song> =
        _state.value.songs.filter { song ->
            _state.value.songTags[song.id].orEmpty().any { it.id == tagId }
        }

    fun importTagsFromFolder(folder: String) {
        viewModelScope.launch {
            runCatching { repository.importTagsFromFolder(folder) }
                .onSuccess { applied ->
                    if (applied > 0) {
                        withPlayerOps { refreshLibrary() }
                        showMessage("Загружены теги для песен: $applied")
                    }
                }
        }
    }

    fun importTagsFromTree(treeUri: Uri) {
        viewModelScope.launch {
            runCatching {
                takeTreePermission(treeUri)
                repository.importTagsFromTree(treeUri)
            }.onSuccess { applied ->
                withPlayerOps { refreshLibrary() }
                showMessage("Загружены теги для песен: $applied")
            }.onFailure { showError(it) }
        }
    }

    fun addTagToSong(songId: Long, tagId: Long) = mutate {
        val before = userTagSnapshot()
        repository.addTagToSong(songId, tagId)
        if (tagId in before.userIds) app.settings.noteRecentTag(tagId)
        val after = userTagSnapshot()
        noteUserTagDelta(before, after)
        val undo = tagUndoOf(before.tags, after.tags, listOf(songId))
        if (undo != null) offerTagUndo(undo, "Тег назначен")
    }

    fun setSongRating(songId: Long, ratingName: String?) = mutate {
        repository.setSongRating(songId, ratingName)
    }

    fun setTagPinned(tagId: Long, pinned: Boolean) {
        app.settings.setTagPinned(tagId, pinned)
    }

    fun addTagToFolder(folder: String, tagId: Long, recursive: Boolean) =
        addTagsToFolder(folder, listOf(tagId), recursive)

    fun addTagsToFolder(folder: String, tagIds: Collection<Long>, recursive: Boolean) = mutate {
        val songIds = folderSongIds(folder, recursive)
        val before = userTagSnapshot()
        repository.addTagsToFolder(folder, tagIds, recursive)
        noteRecentUserTags(tagIds, before.userIds)
        val after = userTagSnapshot()
        noteUserTagDelta(before, after)
        offerTagUndo(tagUndoOf(before.tags, after.tags, songIds), "Теги назначены файлам папки")
    }

    fun addTagsToSongs(songIds: Collection<Long>, tagIds: Collection<Long>) = mutate {
        val before = userTagSnapshot()
        repository.addTagsToSongs(songIds, tagIds)
        noteRecentUserTags(tagIds, before.userIds)
        val after = userTagSnapshot()
        noteUserTagDelta(before, after)
        offerTagUndo(tagUndoOf(before.tags, after.tags, songIds), "Теги назначены выбранным песням")
    }

    fun removeTagsFromSongs(songIds: Collection<Long>, tagIds: Collection<Long>) = mutate {
        val before = userTagSnapshot()
        repository.removeTagsFromSongs(songIds, tagIds)
        val after = userTagSnapshot()
        noteUserTagDelta(before, after)
        offerTagUndo(tagUndoOf(before.tags, after.tags, songIds), "Теги сняты с выбранных песен")
    }

    fun removeTagsFromFolder(folder: String, tagIds: Collection<Long>, recursive: Boolean) = mutate {
        val songIds = folderSongIds(folder, recursive)
        val before = userTagSnapshot()
        repository.removeTagsFromFolder(folder, tagIds, recursive)
        val after = userTagSnapshot()
        noteUserTagDelta(before, after)
        offerTagUndo(tagUndoOf(before.tags, after.tags, songIds), "Теги сняты с файлов папки")
    }

    fun songsInFolder(folder: String, recursive: Boolean): List<Song> =
        Folders.songsIn(_state.value.songs, folder, recursive)

    fun childFolders(folder: String): List<String> =
        Folders.childFolders(_state.value.songs, folder)

    fun removeTagFromSong(songId: Long, tagId: Long) = mutate {
        val before = userTagSnapshot()
        repository.removeTagFromSong(songId, tagId)
        val after = userTagSnapshot()
        noteUserTagDelta(before, after)
        val undo = tagUndoOf(before.tags, after.tags, listOf(songId))
        if (undo != null) offerTagUndo(undo, "Тег снят")
    }

    fun undoTagChange() = mutate {
        val undo = _state.value.tagUndo ?: return@mutate
        val before = userTagSnapshot()
        undo.added.forEach { change ->
            runCatching { repository.removeTagFromSong(change.songId, change.tagId) }
        }
        undo.removed.forEach { change ->
            runCatching { repository.addTagToSong(change.songId, change.tagId) }
        }
        noteUserTagDelta(before, userTagSnapshot())
        _state.update { it.copy(tagUndo = null) }
        showMessage("Теги возвращены")
    }

    fun discardTagUndo() {
        _state.update { it.copy(tagUndo = null, message = null) }
    }

    fun createPlaylist(name: String) = mutate { repository.createPlaylist(name) }

    fun renamePlaylist(id: Long, name: String) = mutate { repository.renamePlaylist(id, name) }

    fun deletePlaylist(id: Long) = mutate { repository.deletePlaylist(id) }

    fun addSongToPlaylist(playlistId: Long, songId: Long) = mutate {
        repository.addSongToPlaylist(playlistId, songId)
    }

    fun removeSongFromPlaylist(playlistId: Long, songId: Long) = mutate {
        repository.removeSongFromPlaylist(playlistId, songId)
    }

    fun createQueue(name: String, onCreated: ((PlaybackQueue) -> Unit)? = null) {
        viewModelScope.launch {
            runCatching { repository.createQueue(name) }
                .onSuccess { queue ->
                    app.settings.addLibraryActions(queuesCreated = 1)
                    onCreated?.invoke(queue)
                }
                .onFailure { showError(it) }
            withPlayerOps { refreshLibrary() }
        }
    }

    fun deleteQueue(queueId: Int) = mutate {
        val wasActive = _state.value.playbackKind == PlaybackKind.QUEUE &&
            queueId == _state.value.activeQueueId
        persistProgressNow()
        repository.deleteQueue(queueId)
        app.settings.addLibraryActions(queuesDeleted = 1)
        if (wasActive) {
            applyActivePlaybackToPlayer(play = false)
        }
    }

    fun renameQueue(queueId: Int, name: String) = mutate { repository.renameQueue(queueId, name) }

    fun copyQueue(queueId: Int, name: String) = mutate {
        val copy = repository.copyQueue(queueId, name)
        app.settings.addLibraryActions(queuesCreated = 1)
        showMessage("Создана копия «${copy.name}»")
    }

    fun copyStation(stationId: Long, name: String) = mutate {
        val copy = repository.copyStation(stationId, name)
        app.settings.addLibraryActions(stationsCreated = 1)
        showMessage("Создана копия «${copy.name}»")
    }

    fun moveStation(fromIndex: Int, toIndex: Int) = mutate {
        repository.moveStation(fromIndex, toIndex)
    }

    fun updateQueueFromSearch(queueId: Int) = mutatePlayback {
        val queue = _state.value.queues.firstOrNull { it.id == queueId }
            ?: throw LibraryException("Очередь не найдена")
        if (queue.isSearchQueue) {
            throw LibraryException("Очередь поиска обновляется при выборе песни")
        }
        val ids = _state.value.visibleSongs.map { it.id }
        if (ids.isEmpty()) {
            throw LibraryException("Нет песен для обновления очереди")
        }
        persistProgressNow()
        repository.exportSongsToQueue(queueId, ids, replace = true)
        if (queueId == _state.value.activeQueueId && _state.value.playbackKind == PlaybackKind.QUEUE) {
            applyActivePlaybackToPlayer(play = _state.value.isPlaying)
        }
        showMessage("Очередь «${queue.name}» обновлена текущим поиском")
    }

    fun sortQueue(queueId: Int, key: SongSortKey, ascending: Boolean) = mutatePlayback {
        persistProgressNow()
        repository.sortQueue(queueId, key, ascending)
        if (_state.value.playbackKind == PlaybackKind.QUEUE && queueId == _state.value.activeQueueId) {
            keepPlaybackOnListOrder()
            applyActivePlaybackToPlayer(play = _state.value.isPlaying)
        }
    }

    fun refreshStation(stationId: Long) = mutatePlayback {
        persistProgressNow()
        repository.refreshStation(stationId)
        if (_state.value.playbackKind == PlaybackKind.STATION && stationId == _state.value.activeStationId) {
            applyActivePlaybackToPlayer(play = _state.value.isPlaying)
        }
    }

    fun combineQueues(leftId: Int, rightId: Int, op: QueueSetOp, resultName: String) = mutate {
        repository.combineQueues(leftId, rightId, op, resultName)
        app.settings.addLibraryActions(queuesCreated = 1)
        showMessage("Создана очередь «$resultName»")
    }

    fun createStation(name: String) = mutate {
        repository.createStation(name, _state.value.filter)
        app.settings.addLibraryActions(stationsCreated = 1)
        showMessage("Станция сохраняет текущие параметры поиска")
    }

    fun createStationFromTag(tagId: Long, name: String) = mutate {
        repository.createStation(name, SongFilter(requiredTagIds = setOf(tagId)))
        app.settings.addLibraryActions(stationsCreated = 1)
        showMessage("Станция сохраняет песни с этим тегом")
    }

    fun createStationFromAlbum(album: String, name: String) = mutate {
        repository.createStation(name, SongFilter(albumQuery = album.trim()))
        app.settings.addLibraryActions(stationsCreated = 1)
        showMessage("Станция сохраняет песни этого альбома")
    }

    fun moveQueue(fromIndex: Int, toIndex: Int) = mutate {
        repository.moveQueue(fromIndex, toIndex)
    }

    fun renameStation(stationId: Long, name: String) = mutate { repository.renameStation(stationId, name) }

    fun updateStationFilter(stationId: Long, filter: SongFilter) = mutatePlayback {
        persistProgressNow()
        repository.updateStationFilter(stationId, filter)
        if (_state.value.playbackKind == PlaybackKind.STATION && stationId == _state.value.activeStationId) {
            applyActivePlaybackToPlayer(play = _state.value.isPlaying)
        }
        showMessage("Параметры станции обновлены")
    }

    fun deleteStation(stationId: Long) = mutate {
        val wasActive = _state.value.playbackKind == PlaybackKind.STATION &&
            stationId == _state.value.activeStationId
        persistProgressNow()
        repository.deleteStation(stationId)
        if (wasActive) {
            applyActivePlaybackToPlayer(play = false)
        }
    }

    internal fun replaceStateForTest(next: PlayerUiState) {
        _state.value = next
    }

    internal fun syncNowPlayingForTest() {
        syncNowPlaying()
    }

    internal fun setClockForTest(positionMs: Long, durationMs: Long = 125_000L, playing: Boolean = true) {
        publishClock(positionMs, durationMs, playing)
        _state.update { it.copy(positionMs = positionMs, durationMs = durationMs, isPlaying = playing) }
    }

    internal var skipStationRefreshForTest: Boolean = false

    companion object {
        internal var connectPlaybackForTest: Boolean = true
    }

    fun openStation(stationId: Long) {
        if (skipStationRefreshForTest) return
        viewModelScope.launch {
            withPlayerOps {
                persistProgressNow()
                val before = repository.snapshot().stations.firstOrNull { it.id == stationId }?.songIds.orEmpty()
                val after = repository.refreshStation(stationId)
                refreshLibrary()
                val beforeIds = before.toSet()
                val afterIds = after.songIds.toSet()
                val added = after.songIds.count { it !in beforeIds }
                val removed = before.count { it !in afterIds }
                stationUpdateMessage(added, removed)?.let(::showMessage)
                val state = _state.value
                if (
                    (added > 0 || removed > 0) &&
                    state.playbackKind == PlaybackKind.STATION &&
                    state.activeStationId == stationId
                ) {
                    applyActivePlaybackToPlayer(play = state.isPlaying)
                }
            }
        }
    }

    fun playStation(stationId: Long) {
        viewModelScope.launch {
            withPlayerOps {
                val station = _state.value.stations.firstOrNull { it.id == stationId }
                if (station == null || station.songIds.isEmpty()) {
                    showMessage("В станции нет песен")
                    return@withPlayerOps
                }
                persistProgressNow()
                val player = controller
                repository.switchStation(
                    stationId,
                    player?.currentMediaItemIndex ?: 0,
                    player?.currentPosition ?: 0L,
                )
                refreshLibrary()
                applyActivePlaybackToPlayer(play = true)
            }
        }
    }

    fun playStationSong(stationId: Long, songId: Long) {
        viewModelScope.launch {
            withPlayerOps {
                persistProgressNow()
                val player = controller
                repository.switchStation(
                    stationId,
                    player?.currentMediaItemIndex ?: 0,
                    player?.currentPosition ?: 0L,
                )
                val station = repository.snapshot().stations.first { it.id == stationId }
                val index = station.songIds.indexOf(songId).coerceAtLeast(0)
                repository.saveStationProgress(stationId, index, 0L)
                refreshLibrary()
                applyActivePlaybackToPlayer(play = true)
            }
        }
    }

    fun shuffleStation(stationId: Long) = mutatePlayback {
        persistProgressNow()
        repository.shuffleStation(stationId, _state.value.currentSong?.id)
        if (_state.value.playbackKind == PlaybackKind.STATION && stationId == _state.value.activeStationId) {
            keepPlaybackOnListOrder()
            applyActivePlaybackToPlayer(play = _state.value.isPlaying)
        }
    }

    fun sortStation(stationId: Long, key: SongSortKey, ascending: Boolean) = mutatePlayback {
        persistProgressNow()
        repository.sortStation(stationId, key, ascending)
        if (_state.value.playbackKind == PlaybackKind.STATION && stationId == _state.value.activeStationId) {
            keepPlaybackOnListOrder()
            applyActivePlaybackToPlayer(play = _state.value.isPlaying)
        }
    }

    fun exportQueueToDisk(queueId: Int, treeUri: Uri) {
        viewModelScope.launch {
            runCatching {
                persistProgressNow()
                val snapshot = repository.snapshot()
                val queue = snapshot.queues.first { it.id == queueId }
                val songs = shownSongs(SongLists.songsForIds(queue.songIds, snapshot.songs))
                takeTreePermission(treeUri)
                val copied = withContext(Dispatchers.IO) {
                    app.exporter.export(treeUri, queue.name, songs, snapshotTags(snapshot, songs))
                }
                showMessage("Скопировано файлов: $copied, теги записаны в папку")
            }.onFailure { showError(it) }
        }
    }

    fun exportBackup(uri: Uri) {
        viewModelScope.launch {
            runCatching {
                val text = repository.exportBackup(app.settings.settings.value)
                withContext(Dispatchers.IO) {
                    app.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { writer ->
                        writer.write(text)
                    } ?: throw LibraryException("Не удалось записать резервную копию")
                }
                showMessage("Резервная копия сохранена")
            }.onFailure { showError(it) }
        }
    }

    fun shareBackup() {
        viewModelScope.launch {
            if (!shareOps.tryLock()) return@launch
            try {
                val text = repository.exportBackup(app.settings.settings.value)
                withContext(Dispatchers.IO) {
                    app.sharer.shareBackup(text)
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Throwable) {
                showError(error)
            } finally {
                shareOps.unlock()
            }
        }
    }

    fun mergeBackup(uri: Uri) {
        runBackup(uri, BackupProgress.MERGING, "Резервная копия объединена с текущей базой") { text ->
            repository.mergeBackup(text)
        }
    }

    fun resetDatabase() {
        viewModelScope.launch {
            withPlayerOps {
                _state.update { it.copy(backupBusy = true, loadingStatus = "Сбрасываю базу…") }
                try {
                    runCatching {
                        persistProgressNow()
                        repository.resetDatabase()
                        val loadedSettings = app.settings.settings.value
                        repository.seedPlaybackModesIfNeeded(
                            loadedSettings.shuffleEnabled,
                            loadedSettings.repeatMode,
                            loadedSettings.playbackSpeed,
                        )
                        refreshLibrary()
                        applyPlayerPreferences()
                        applyActivePlaybackToPlayer(play = false)
                        _state.update {
                            it.copy(
                                queueUndo = emptyList(),
                                queueShuffleUndo = null,
                                tagUndo = null,
                                listEnded = false,
                            )
                        }
                        showMessage("База сброшена")
                    }.onFailure { showError(it) }
                } finally {
                    _state.update { it.copy(backupBusy = false) }
                }
            }
        }
    }

    fun restoreSettingsBackup(uri: Uri) {
        viewModelScope.launch {
            runCatching {
                val text = withContext(Dispatchers.IO) {
                    app.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                        ?: throw LibraryException("Не удалось прочитать резервную копию")
                }
                val restored = repository.settingsFromBackup(text)
                    ?: throw LibraryException("В этой копии нет настроек")
                val before = app.settings.settings.value
                app.settings.applyTabSettings(restored)
                val after = app.settings.settings.value
                if (before.guessArtistFromTitle != after.guessArtistFromTitle) {
                    repository.applyGuessArtistFromTitle(after.guessArtistFromTitle)
                }
                if (before.showOriginalTitles != after.showOriginalTitles) {
                    repository.applyShowOriginalTitles(after.showOriginalTitles)
                }
                if (
                    before.excludedLibraryFolders != after.excludedLibraryFolders ||
                    before.minLibraryDurationSec != after.minLibraryDurationSec
                ) {
                    repository.applyExcludedFolders(after.excludedLibraryFolders)
                    repository.applyMinLibraryDurationMs(
                        com.pasa.musicplayer.domain.LibraryMinDuration.minDurationMs(after.minLibraryDurationSec),
                    )
                }
                if (before.recentQueueLimit != after.recentQueueLimit) {
                    repository.trimRecentQueue(after.recentQueueLimit)
                }
                withPlayerOps {
                    refreshLibrary()
                    refreshPlayerMetadata()
                }
                if (foldersWereReenabled(before.excludedLibraryFolders, after.excludedLibraryFolders)) {
                    requestScan(force = true)
                }
                if (before.generateSoundCover != after.generateSoundCover) {
                    artworkSongId = null
                    loadArtwork(_state.value.currentSong)
                    prefetchSoundCovers()
                }
                showMessage("Настройки восстановлены из копии")
            }.onFailure { showError(it) }
        }
    }

    fun importBackup(uri: Uri) {
        runBackup(uri, BackupProgress.RESTORING, "Резервная копия восстановлена") { text ->
            repository.importBackup(text)
        }
    }

    private fun runBackup(
        uri: Uri,
        applyLabel: String,
        doneMessage: String,
        apply: suspend (String) -> Unit,
    ) {
        viewModelScope.launch {
            withPlayerOps {
                _state.update { it.copy(backupBusy = true, loadingStatus = BackupProgress.READING) }
                try {
                    runCatching {
                        persistProgressNow()
                        val text = withContext(Dispatchers.IO) {
                            app.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                                ?: throw LibraryException("Не удалось прочитать резервную копию")
                        }
                        _state.update { it.copy(loadingStatus = applyLabel) }
                        apply(text)
                        _state.update { it.copy(loadingStatus = BackupProgress.REFRESHING) }
                        refreshLibrary()
                        applyPlayerPreferences()
                        applyActivePlaybackToPlayer(play = false)
                        showMessage(doneMessage)
                    }.onFailure { showError(it) }
                } finally {
                    _state.update { it.copy(backupBusy = false) }
                }
            }
        }
    }

    fun exportSearchToDisk(treeUri: Uri) {
        viewModelScope.launch {
            runCatching {
                val snapshot = repository.snapshot()
                val shown = displaySongs(
                    _state.value.visibleSongs,
                    app.settings.settings.value.showUnavailableSongs,
                    _state.value.unavailableSongIds,
                )
                val songs = shownSongs(SongLists.songsForIds(shown.map { it.id }, snapshot.songs))
                takeTreePermission(treeUri)
                val copied = withContext(Dispatchers.IO) {
                    app.exporter.export(treeUri, "Текущий поиск песен", songs, snapshotTags(snapshot, songs))
                }
                showMessage("Скопировано файлов: $copied, теги записаны в папку")
            }.onFailure { showError(it) }
        }
    }

    fun exportStationToDisk(stationId: Long, treeUri: Uri) {
        viewModelScope.launch {
            runCatching {
                persistProgressNow()
                val snapshot = repository.snapshot()
                val station = snapshot.stations.first { it.id == stationId }
                val songs = shownSongs(SongLists.songsForIds(station.songIds, snapshot.songs))
                takeTreePermission(treeUri)
                val copied = withContext(Dispatchers.IO) {
                    app.exporter.export(treeUri, station.name, songs, snapshotTags(snapshot, songs))
                }
                showMessage("Скопировано файлов: $copied, теги записаны в папку")
            }.onFailure { showError(it) }
        }
    }

    fun enqueue(songId: Long) = mutatePlayback {
        val queueId = _state.value.activeQueueId
        val queue = repository.snapshot().queues.firstOrNull { it.id == queueId }
        if (queue != null && songId in queue.songIds) {
            showMessage("Песня уже есть в очереди «${queue.name}»")
            return@mutatePlayback
        }
        persistProgressNow()
        if (!repository.enqueue(queueId, songId)) {
            showMessage("Песня уже есть в очереди «${queue?.name ?: "очередь"}»")
            return@mutatePlayback
        }
        applyActivePlaybackToPlayer(play = _state.value.isPlaying)
    }

    fun enqueueTo(queueId: Int, songId: Long) = mutatePlayback {
        val queue = repository.snapshot().queues.firstOrNull { it.id == queueId }
        if (!repository.enqueue(queueId, songId)) {
            showMessage("Песня уже есть в очереди «${queue?.name ?: "очередь"}»")
        }
    }

    fun removeFromQueue(queueId: Int, songId: Long) = mutatePlayback {
        val queue = repository.snapshot().queues.firstOrNull { it.id == queueId } ?: return@mutatePlayback
        val index = queue.songIds.indexOf(songId)
        if (index < 0) return@mutatePlayback
        val wasCurrent = queue.songIds.getOrNull(queue.currentIndex) == songId
        persistProgressNow()
        repository.removeFromQueue(queueId, songId)
        if (queueId == _state.value.activeQueueId && _state.value.playbackKind == PlaybackKind.QUEUE) {
            applyActivePlaybackToPlayer(play = _state.value.isPlaying)
        }
        _state.update {
            it.copy(
                message = "Песня убрана из очереди",
                queueUndo = it.queueUndo + QueueUndo(queueId, songId, index, wasCurrent, queue.positionMs),
                listEnded = false,
            )
        }
    }

    fun undoQueueRemoval() {
        val undo = _state.value.queueUndo.lastOrNull() ?: return
        viewModelScope.launch {
            withPlayerOps {
                runCatching {
                    repository.restoreQueueSong(
                        undo.queueId,
                        undo.songId,
                        undo.index,
                        undo.wasCurrent,
                        undo.positionMs,
                    )
                    refreshPlaybackLists()
                    if (
                        undo.queueId == _state.value.activeQueueId &&
                        _state.value.playbackKind == PlaybackKind.QUEUE
                    ) {
                        applyActivePlaybackToPlayer(play = _state.value.isPlaying)
                    }
                }.onFailure { showError(it) }
                _state.update { current ->
                    val remaining = current.queueUndo.dropLast(1)
                    current.copy(
                        queueUndo = remaining,
                        message = if (remaining.isEmpty()) null else "Песня убрана из очереди",
                    )
                }
            }
        }
    }

    fun discardQueueUndo() {
        _state.update { current ->
            val remaining = current.queueUndo.dropLast(1)
            current.copy(
                queueUndo = remaining,
                message = if (remaining.isEmpty()) null else "Песня убрана из очереди",
            )
        }
    }

    fun restartEndedList() {
        if (!_state.value.listEnded) return
        viewModelScope.launch {
            withPlayerOps {
                val snapshot = repository.snapshot()
                if (snapshot.playbackKind == PlaybackKind.STATION) {
                    val stationId = snapshot.activeStationId ?: return@withPlayerOps
                    repository.saveStationProgress(stationId, 0, 0L)
                } else {
                    repository.savePlaybackProgress(snapshot.activeQueueId, 0, 0L)
                }
                refreshLibrary()
                applyActivePlaybackToPlayer(play = true)
                _state.update { it.copy(listEnded = false, message = null) }
            }
        }
    }

    fun discardListEnded() {
        _state.update { it.copy(listEnded = false) }
    }

    fun playNext(songId: Long) = mutatePlayback {
        persistProgressNow()
        val state = _state.value
        val changed = if (state.playbackKind == PlaybackKind.STATION && state.activeStationId != null) {
            repository.playNextStation(state.activeStationId, songId)
        } else {
            repository.playNext(state.activeQueueId, songId)
        }
        if (!changed) {
            showMessage("Эта песня уже играет или уже стоит следующей")
            return@mutatePlayback
        }
        applyActivePlaybackToPlayer(play = state.isPlaying)
        showMessage("Песня будет играть следующей")
    }

    fun moveQueueSong(queueId: Int, fromIndex: Int, toIndex: Int) = mutatePlayback {
        persistProgressNow()
        repository.moveQueueSong(queueId, fromIndex, toIndex)
        if (queueId == _state.value.activeQueueId && _state.value.playbackKind == PlaybackKind.QUEUE) {
            applyActivePlaybackToPlayer(play = _state.value.isPlaying)
        }
    }

    fun clearQueue(queueId: Int) = mutatePlayback {
        repository.clearQueue(queueId)
        if (queueId == _state.value.activeQueueId && _state.value.playbackKind == PlaybackKind.QUEUE) {
            applyActivePlaybackToPlayer(play = false)
        }
    }

    fun shuffleQueue(queueId: Int) = mutatePlayback {
        persistProgressNow()
        val before = repository.snapshot().queues.firstOrNull { it.id == queueId }
        repository.shuffleQueue(queueId, _state.value.currentSong?.id)
        if (queueId == _state.value.activeQueueId && _state.value.playbackKind == PlaybackKind.QUEUE) {
            keepPlaybackOnListOrder()
            applyActivePlaybackToPlayer(play = _state.value.isPlaying)
        }
        if (before != null && before.songIds.size > 1) {
            _state.update {
                it.copy(
                    queueShuffleUndo = QueueShuffleUndo(
                        queueId = before.id,
                        songIds = before.songIds,
                        currentIndex = before.currentIndex,
                        positionMs = before.positionMs,
                    ),
                    queueUndo = emptyList(),
                    message = "Очередь перемешана",
                    listEnded = false,
                )
            }
        }
    }

    fun undoQueueShuffle() {
        val undo = _state.value.queueShuffleUndo ?: return
        viewModelScope.launch {
            withPlayerOps {
                runCatching {
                    persistProgressNow()
                    repository.replaceQueueSongs(
                        queueId = undo.queueId,
                        songIds = undo.songIds,
                        startIndex = undo.currentIndex,
                        positionMs = undo.positionMs,
                    )
                    refreshPlaybackLists()
                    if (
                        undo.queueId == _state.value.activeQueueId &&
                        _state.value.playbackKind == PlaybackKind.QUEUE
                    ) {
                        applyActivePlaybackToPlayer(play = _state.value.isPlaying)
                    }
                }.onFailure { showError(it) }
                _state.update { it.copy(queueShuffleUndo = null, message = null) }
            }
        }
    }

    fun discardQueueShuffleUndo() {
        _state.update { it.copy(queueShuffleUndo = null) }
    }

    fun exportVisibleSongsToQueue(queueId: Int, replace: Boolean) = mutatePlayback {
        val ids = _state.value.visibleSongs.map { it.id }
        if (ids.isEmpty()) {
            throw LibraryException("Нет песен для экспорта")
        }
        val already = if (replace) {
            0
        } else {
            val present = repository.snapshot().queues.firstOrNull { it.id == queueId }?.songIds.orEmpty().toSet()
            ids.count { it in present }
        }
        repository.exportSongsToQueue(queueId, ids, replace)
        if (queueId == _state.value.activeQueueId && _state.value.playbackKind == PlaybackKind.QUEUE) {
            applyActivePlaybackToPlayer(play = _state.value.isPlaying)
        }
        showMessage(queueExportMessage(replace, already, ids.size, fromSearch = true))
    }

    fun exportSongsToQueue(queueId: Int, songs: List<Song>, replace: Boolean) = mutatePlayback {
        val ids = songs.map { it.id }
        if (ids.isEmpty()) {
            throw LibraryException("Нет песен для экспорта")
        }
        val already = if (replace) {
            0
        } else {
            val present = repository.snapshot().queues.firstOrNull { it.id == queueId }?.songIds.orEmpty().toSet()
            ids.count { it in present }
        }
        repository.exportSongsToQueue(queueId, ids, replace)
        if (queueId == _state.value.activeQueueId && _state.value.playbackKind == PlaybackKind.QUEUE) {
            applyActivePlaybackToPlayer(play = _state.value.isPlaying)
        }
        showMessage(queueExportMessage(replace, already, ids.size, fromSearch = false))
    }

    fun shuffleAllLibrary() {
        val songs = displaySongs(
            _state.value.songs,
            app.settings.settings.value.showUnavailableSongs,
            _state.value.unavailableSongIds,
        )
        if (songs.isEmpty()) {
            showMessage("Нет песен")
            return
        }
        val shuffled = MusicLibrary.shuffleSongs(songs, _state.value.currentSong?.id)
        playSongs(shuffled, shuffled.first().id, followListOrder = true)
    }

    fun playRandomSong() {
        val songs = displaySongs(
            _state.value.songs,
            app.settings.settings.value.showUnavailableSongs,
            _state.value.unavailableSongIds,
        )
        if (songs.isEmpty()) {
            showMessage("Нет песен")
            return
        }
        playSongs(songs, songs.random().id)
    }

    fun enableShuffle() {
        val player = controller ?: return
        if (player.shuffleModeEnabled) return
        if (!player.isCommandAvailable(Player.COMMAND_SET_SHUFFLE_MODE)) return
        runCatching { player.shuffleModeEnabled = true }.getOrElse { return }
        val applied = player.shuffleModeEnabled
        app.settings.setShuffleEnabled(applied)
        persistActivePlaybackModes(shuffleEnabled = applied)
        _state.update { it.copy(shuffleEnabled = applied) }
        syncNowPlaying()
        if (applied) showMessage("Случайный порядок включён")
    }

    fun playSongs(songs: List<Song>, startSongId: Long, followListOrder: Boolean = false) {
        viewModelScope.launch {
            withPlayerOps {
            val ids = songs.map { it.id }
            val startIndex = ids.indexOf(startSongId).coerceAtLeast(0)
            persistProgressNow()
            val searchQueueId = repository.searchQueueId()
            val player = controller
            repository.switchQueue(
                searchQueueId,
                player?.currentMediaItemIndex ?: 0,
                player?.currentPosition ?: 0L,
            )
            repository.replaceQueueSongs(
                queueId = searchQueueId,
                songIds = ids,
                startIndex = startIndex,
                positionMs = 0L,
            )
            refreshPlaybackLists()
            val searchIds = displaySongs(
                _state.value.visibleSongs,
                app.settings.settings.value.showUnavailableSongs,
                _state.value.unavailableSongIds,
            ).map { it.id }
            if (followListOrder || (_state.value.searchShuffled && ids == searchIds)) {
                keepPlaybackOnListOrder()
            }
            applyActivePlaybackToPlayer(play = true)
            }
        }
    }

    fun playPlaylist(playlistId: Long) {
        viewModelScope.launch {
            val songs = repository.songsInPlaylist(playlistId)
            if (songs.isEmpty()) {
                showMessage("Плейлист пуст")
                return@launch
            }
            playSongs(songs, songs.first().id)
        }
    }

    fun playQueue(queueId: Int) {
        viewModelScope.launch {
            withPlayerOps {
            val queue = _state.value.queues.firstOrNull { it.id == queueId }
            if (queue == null || queue.songIds.isEmpty()) {
                showMessage("В очереди нет песен")
                return@withPlayerOps
            }
            persistProgressNow()
            val player = controller
            val index = player?.currentMediaItemIndex ?: _state.value.queues
                .firstOrNull { it.id == _state.value.activeQueueId }?.currentIndex ?: 0
            val position = player?.currentPosition ?: _state.value.positionMs
            repository.switchQueue(queueId, index, position)
            refreshLibrary()
            applyActivePlaybackToPlayer(play = true)
            }
        }
    }

    fun playQueueSong(queueId: Int, songId: Long) {
        viewModelScope.launch {
            withPlayerOps {
            persistProgressNow()
            if (queueId != _state.value.activeQueueId || _state.value.playbackKind != PlaybackKind.QUEUE) {
                val player = controller
                repository.switchQueue(
                    queueId,
                    player?.currentMediaItemIndex ?: 0,
                    player?.currentPosition ?: 0L,
                )
            }
            val queue = repository.snapshot().queues.first { it.id == queueId }
            val index = queue.songIds.indexOf(songId).coerceAtLeast(0)
            repository.savePlaybackProgress(queueId, index, 0L)
            refreshLibrary()
            applyActivePlaybackToPlayer(play = true)
            }
        }
    }

    fun togglePlayPause() {
        val player = controller ?: return
        if (player.mediaItemCount == 0) {
            viewModelScope.launch {
                withPlayerOps { applyActivePlaybackToPlayer(play = true) }
            }
            return
        }
        runCatching { if (player.isPlaying) player.pause() else player.play() }
    }

    fun skipNext() {
        val player = controller
        val hasNext = player?.hasNextMediaItem() ?: _state.value.hasNextSong
        if (!SkipAvailability.canSkipNext(hasNext)) {
            showMessage("Следующей песни нет")
            return
        }
        if (player == null) return
        runCatching { player.seekToNextMediaItem() }
        persistProgressAsync()
    }

    fun skipPrevious() {
        skipToPreviousOrStart(app.settings.settings.value.playerPreviousRestartMs)
    }

    fun skipPreviousFromMiniPlayer() {
        skipToPreviousOrStart(app.settings.settings.value.miniPreviousRestartMs)
    }

    private fun skipToPreviousOrStart(restartAfterMs: Long) {
        val player = controller
        val position = player?.currentPosition ?: _clock.value.positionMs
        val hasPrevious = player?.hasPreviousMediaItem() ?: _state.value.hasPreviousSong
        if (com.pasa.musicplayer.domain.PreviousRestart.shouldRestart(position, restartAfterMs)) {
            if (player != null) runCatching { player.seekTo(0) }
        } else if (!hasPrevious) {
            showMessage("Предыдущей песни нет")
            return
        } else if (player != null) {
            runCatching { player.seekToPreviousMediaItem() }
        } else {
            return
        }
        persistProgressAsync()
    }

    fun previewSeek(positionMs: Long) {
        val player = controller ?: return
        val duration = player.duration.takeIf { it > 0 } ?: _clock.value.durationMs
        val target = positionMs.coerceIn(0L, duration.coerceAtLeast(0L))
        seeking = true
        publishClock(target, duration, player.isPlaying)
        val now = System.currentTimeMillis()
        if (now - lastPlayerSeekAt < 120L) return
        lastPlayerSeekAt = now
        runCatching { player.seekTo(target) }
    }

    fun finishSeek() {
        if (!seeking) return
        val target = _clock.value.positionMs
        seeking = false
        lastPlayerSeekAt = 0L
        runCatching { controller?.seekTo(target) }
        persistProgressAsync()
        syncClock()
    }

    fun seekTo(positionMs: Long) {
        previewSeek(positionMs)
        finishSeek()
    }

    fun seekBy(deltaMs: Long) {
        val player = controller ?: return
        val duration = player.duration.takeIf { it > 0 } ?: Long.MAX_VALUE
        val target = (player.currentPosition + deltaMs).coerceIn(0L, duration)
        runCatching { player.seekTo(target) }
        persistProgressAsync()
        syncNowPlaying()
    }

    fun toggleShuffle() {
        val player = controller
        if (player == null) {
            showMessage("Плеер ещё не готов")
            return
        }
        if (!player.isCommandAvailable(Player.COMMAND_SET_SHUFFLE_MODE)) {
            showMessage("Случайный порядок сейчас недоступен")
            return
        }
        val enabled = !player.shuffleModeEnabled
        runCatching { player.shuffleModeEnabled = enabled }.getOrElse { return }
        val applied = player.shuffleModeEnabled
        app.settings.setShuffleEnabled(applied)
        persistActivePlaybackModes(shuffleEnabled = applied)
        _state.update { it.copy(shuffleEnabled = applied) }
        syncNowPlaying()
        showMessage(
            if (applied) "Случайный порядок включён" else "Случайный порядок выключен",
        )
    }

    fun cycleRepeatMode() {
        val player = controller ?: return
        val next = when (player.repeatMode) {
            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
            else -> Player.REPEAT_MODE_OFF
        }
        runCatching { player.repeatMode = next }.getOrElse { return }
        app.settings.setRepeatMode(player.repeatMode)
        persistActivePlaybackModes(repeatMode = player.repeatMode)
        _state.update { it.copy(repeatMode = player.repeatMode) }
        syncNowPlaying()
        showMessage(
            when (next) {
                Player.REPEAT_MODE_ALL -> "Повтор всей текущей очереди"
                Player.REPEAT_MODE_ONE -> "Повтор одной песни"
                else -> "Повтор выключен"
            },
        )
    }

    fun setPlaybackSpeed(speed: Float) {
        val next = PlaybackSpeeds.normalize(speed)
        val player = controller
        if (player != null) {
            runCatching { player.setPlaybackSpeed(next) }.getOrElse { return }
        }
        app.settings.setPlaybackSpeed(next)
        persistActivePlaybackModes(playbackSpeed = next)
        _state.update { it.copy(playbackSpeed = next) }
    }

    fun shareSong(song: Song) {
        viewModelScope.launch {
            if (!shareOps.tryLock()) return@launch
            try {
                val tags = _state.value.songTags[song.id].orEmpty()
                val prepared = withContext(Dispatchers.IO) {
                    app.sharer.prepare(song, tags)
                }
                app.sharer.launch(prepared)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Throwable) {
                showError(error)
            } finally {
                shareOps.unlock()
            }
        }
    }

    fun consumeMessage() {
        _state.update { it.copy(message = null) }
    }

    fun flushPlaybackProgress() {
        if (controllerClosed) return
        val player = controller ?: return
        if (player.mediaItemCount == 0) return
        val index = player.currentMediaItemIndex.coerceAtLeast(0)
        val position = player.currentPosition.coerceAtLeast(0L)
        val songId = player.currentMediaItem?.mediaId?.toLongOrNull()
        runBlocking(Dispatchers.IO) {
            withTimeoutOrNull(1_000) {
                runCatching { repository.saveActiveProgress(index, position, songId) }
            }
        }
    }

    fun shutdownForClose() {
        flushPlaybackProgress()
        controllerClosed = true
        controller?.removeListener(playerListener)
        runCatching {
            controller?.pause()
            controller?.stop()
            controller?.clearMediaItems()
        }
        controllerFuture?.let { MediaController.releaseFuture(it) }
        controller = null
        controllerFuture = null
        connectingController = false
        _state.update { it.copy(isPlaying = false) }
    }

    override fun onCleared() {
        trackListening()
        flushPlaybackProgress()
        progressJob?.cancel()
        availabilityJob?.cancel()
        mediaScanJob?.cancel()
        mediaObserver?.let { app.contentResolver.unregisterContentObserver(it) }
        mediaObserver = null
        controllerClosed = true
        controller?.removeListener(playerListener)
        controllerFuture?.let { MediaController.releaseFuture(it) }
        super.onCleared()
    }

    private fun connectController() {
        if (controllerClosed || connectingController) return
        connectingController = true
        val generation = ++controllerGeneration
        val context = getApplication<Application>()
        val token = SessionToken(context, ComponentName(context, PlaybackService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        controllerFuture = future
        future.addListener(
            {
                if (generation != controllerGeneration || controllerClosed) {
                    runCatching { future.get() }.getOrNull()?.release()
                    return@addListener
                }
                connectingController = false
                val mediaController = runCatching { future.get() }.getOrNull()
                if (mediaController == null) {
                    showMessage("Не удалось подключиться к плееру")
                    if (controllerConnectRetries < 1) {
                        controllerConnectRetries += 1
                        connectController()
                    }
                    return@addListener
                }
                controllerConnectRetries = 0
                controller = mediaController
                mediaController.addListener(playerListener)
                applyPlayerPreferences()
                StartupTrace.mark("плеер")
                restoreSessionIfReady()
            },
            MoreExecutors.directExecutor(),
        )
    }

    private fun reconnectController() {
        if (controllerClosed) return
        controllerGeneration += 1
        connectingController = false
        val old = controller
        controller = null
        old?.removeListener(playerListener)
        runCatching { old?.release() }
        controllerFuture?.let { MediaController.releaseFuture(it) }
        controllerFuture = null
        connectController()
    }

    private fun onQueueApplyFailed() {
        showMessage("Не удалось передать очередь плееру")
        if (queueApplyReconnects >= 1) return
        queueApplyReconnects += 1
        viewModelScope.launch { reconnectController() }
    }

    private fun startProgressLoop() {
        progressJob = viewModelScope.launch {
            while (isActive) {
                delay(500)
                app.sleepTimer.check()
                syncClock()
                trackListening()
                trackRecentListen()
            }
        }
        viewModelScope.launch {
            while (isActive) {
                delay(4_000)
                persistProgressNow()
            }
        }
    }

    private fun persistProgressAsync() {
        viewModelScope.launch { persistProgressNow() }
    }

    private suspend fun persistProgressNow() {
        if (controllerClosed || applyingQueue) return
        val player = controller ?: return
        if (player.mediaItemCount == 0) return
        val songId = player.currentMediaItem?.mediaId?.toLongOrNull() ?: return
        repository.saveActiveProgress(
            currentIndex = player.currentMediaItemIndex.coerceAtLeast(0),
            positionMs = player.currentPosition.coerceAtLeast(0L),
            playingSongId = songId,
        )
        val lists = repository.playbackLists()
        _state.update { current ->
            if (samePlaybackLists(current.queues, lists.queues, current.stations, lists.stations)) {
                current
            } else {
                current.copy(
                    queues = lists.queues,
                    stations = lists.stations,
                )
            }
        }
    }

    private fun samePlaybackLists(
        queues: List<PlaybackQueue>,
        nextQueues: List<PlaybackQueue>,
        stations: List<Station>,
        nextStations: List<Station>,
    ): Boolean {
        if (queues.size != nextQueues.size || stations.size != nextStations.size) return false
        val queuesSame = queues.indices.all { index ->
            val before = queues[index]
            val after = nextQueues[index]
            before.copy(positionMs = 0L) == after.copy(positionMs = 0L)
        }
        val stationsSame = stations.indices.all { index ->
            val before = stations[index]
            val after = nextStations[index]
            before.copy(positionMs = 0L) == after.copy(positionMs = 0L)
        }
        return queuesSame && stationsSame
    }

    private fun takeTreePermission(treeUri: Uri) {
        val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
        runCatching {
            app.contentResolver.takePersistableUriPermission(treeUri, flags)
        }
    }

    private suspend fun applyActivePlaybackToPlayer(play: Boolean) {
        val applyStarted = android.os.SystemClock.elapsedRealtime()
        val player = controller ?: return
        val lists = repository.playbackLists()
        val songIds = if (lists.playbackKind == PlaybackKind.STATION) {
            lists.stations.firstOrNull { it.id == lists.activeStationId }?.songIds.orEmpty()
        } else {
            lists.queues.first { it.id == lists.activeQueueId }.songIds
        }
        val currentIndex = if (lists.playbackKind == PlaybackKind.STATION) {
            lists.stations.firstOrNull { it.id == lists.activeStationId }?.currentIndex ?: 0
        } else {
            lists.queues.first { it.id == lists.activeQueueId }.currentIndex
        }
        val positionMs = if (lists.playbackKind == PlaybackKind.STATION) {
            lists.stations.firstOrNull { it.id == lists.activeStationId }?.positionMs ?: 0L
        } else {
            lists.queues.first { it.id == lists.activeQueueId }.positionMs
        }
        val songsById = _state.value.songs.associateBy { it.id }
        val targetIds = SongLists.songsForIds(songIds, _state.value.songs).map { it.id.toString() }
        applyingQueue = true
        var synced = false
        var failed = false
        try {
            if (targetIds.isEmpty()) {
                artworkSongId = null
                artworkJob?.cancel()
                playerSongIds = emptyList()
                runCatching {
                    player.stop()
                    player.clearMediaItems()
                }.onFailure { failed = true }
            } else {
                val syncedNow = runCatching { syncPlayingQueue(player, targetIds, songsById) }
                    .getOrElse {
                        failed = true
                        false
                    }
                if (syncedNow) {
                    synced = true
                    val index = currentIndex.coerceIn(0, targetIds.lastIndex)
                    runCatching {
                        if (player.currentMediaItem?.mediaId != targetIds[index]) {
                            player.seekTo(index, positionMs)
                        }
                        if (play && !player.isPlaying) player.play()
                    }.onFailure { failed = true }
                } else if (!failed) {
                    artworkSongId = null
                    artworkJob?.cancel()
                    val itemsStarted = android.os.SystemClock.elapsedRealtime()
                    val items = mediaItemsFor(targetIds, songsById)
                    com.pasa.musicplayer.data.PerfLog.write(
                        "элементы очереди собраны за ${android.os.SystemClock.elapsedRealtime() - itemsStarted} мс",
                    )
                    val index = currentIndex.coerceIn(0, items.lastIndex)
                    val setStarted = android.os.SystemClock.elapsedRealtime()
                    runCatching {
                        player.setMediaItems(items, index, positionMs)
                        player.prepare()
                        if (play) player.play() else player.pause()
                        playerSongIds = targetIds
                    }.onFailure { failed = true }
                    com.pasa.musicplayer.data.PerfLog.write(
                        "плеер принял очередь за ${android.os.SystemClock.elapsedRealtime() - setStarted} мс",
                    )
                }
            }
        } finally {
            applyingQueue = false
        }
        if (failed) {
            onQueueApplyFailed()
        } else {
            queueApplyReconnects = 0
            if (synced) {
                persistProgressNow()
            }
        }
        playerQueueApplied = true
        applyPlayerPreferences(lists)
        syncNowPlaying()
        StartupTrace.mark("очередь плеера")
        com.pasa.musicplayer.data.PerfLog.write(
            "очередь применена за ${android.os.SystemClock.elapsedRealtime() - applyStarted} мс",
        )
    }

    private fun restoreSessionIfReady() {
        if (!libraryLoaded || controller == null) return
        viewModelScope.launch {
            withPlayerOps {
                applyPlayerPreferences()
                val play = !sessionStartHandled && app.settings.settings.value.resumePlaybackOnStart
                applyActivePlaybackToPlayer(play = play)
                sessionStartHandled = true
            }
        }
    }

    private fun applyPlayerPreferences(lists: PlaybackLists? = null) {
        val player = controller ?: return
        val modes = lists?.let(::modesFrom) ?: activePlaybackModes()
        runCatching {
            player.shuffleModeEnabled = modes.shuffleEnabled
            player.repeatMode = modes.repeatMode
            player.setPlaybackSpeed(modes.playbackSpeed)
        }
        _state.update {
            it.copy(
                shuffleEnabled = modes.shuffleEnabled,
                repeatMode = modes.repeatMode,
                playbackSpeed = modes.playbackSpeed,
            )
        }
    }

    private data class PlaybackModes(
        val shuffleEnabled: Boolean,
        val repeatMode: Int,
        val playbackSpeed: Float,
    )

    private fun activePlaybackModes(): PlaybackModes {
        val state = _state.value
        return modesFrom(
            PlaybackLists(
                queues = state.queues,
                stations = state.stations,
                activeQueueId = state.activeQueueId,
                activeStationId = state.activeStationId,
                playbackKind = state.playbackKind,
            ),
        )
    }

    private fun modesFrom(lists: PlaybackLists): PlaybackModes {
        return if (lists.playbackKind == PlaybackKind.STATION) {
            val station = lists.stations.firstOrNull { it.id == lists.activeStationId }
            PlaybackModes(
                shuffleEnabled = station?.shuffleEnabled ?: app.settings.settings.value.shuffleEnabled,
                repeatMode = station?.repeatMode ?: app.settings.settings.value.repeatMode,
                playbackSpeed = station?.playbackSpeed ?: app.settings.settings.value.playbackSpeed,
            )
        } else {
            val queue = lists.queues.firstOrNull { it.id == lists.activeQueueId }
            PlaybackModes(
                shuffleEnabled = queue?.shuffleEnabled ?: app.settings.settings.value.shuffleEnabled,
                repeatMode = queue?.repeatMode ?: app.settings.settings.value.repeatMode,
                playbackSpeed = queue?.playbackSpeed ?: app.settings.settings.value.playbackSpeed,
            )
        }
    }

    private suspend fun keepPlaybackOnListOrder() {
        val lists = repository.playbackLists()
        val modes = modesFrom(lists)
        val player = controller
        if (modes.shuffleEnabled) {
            if (lists.playbackKind == PlaybackKind.STATION) {
                val stationId = lists.activeStationId ?: return
                repository.setStationPlaybackModes(stationId, false, modes.repeatMode, modes.playbackSpeed)
            } else {
                repository.setQueuePlaybackModes(lists.activeQueueId, false, modes.repeatMode, modes.playbackSpeed)
            }
        }
        if (player != null && player.isCommandAvailable(Player.COMMAND_SET_SHUFFLE_MODE)) {
            runCatching { player.shuffleModeEnabled = false }
        }
        app.settings.setShuffleEnabled(false)
        _state.update { it.copy(shuffleEnabled = false) }
    }

    private fun persistActivePlaybackModes(
        shuffleEnabled: Boolean? = null,
        repeatMode: Int? = null,
        playbackSpeed: Float? = null,
    ) {
        viewModelScope.launch {
            val lists = repository.playbackLists()
            val current = modesFrom(lists)
            val nextShuffle = shuffleEnabled ?: current.shuffleEnabled
            val nextRepeat = repeatMode ?: current.repeatMode
            val nextSpeed = playbackSpeed ?: current.playbackSpeed
            runCatching {
                if (lists.playbackKind == PlaybackKind.STATION) {
                    val stationId = lists.activeStationId ?: return@runCatching
                    repository.setStationPlaybackModes(stationId, nextShuffle, nextRepeat, nextSpeed)
                } else {
                    repository.setQueuePlaybackModes(
                        lists.activeQueueId,
                        nextShuffle,
                        nextRepeat,
                        nextSpeed,
                    )
                }
                refreshLibrary()
            }
        }
    }

    private fun refreshAvailability(checkIds: Set<Long>? = null, waitForIdle: Boolean = false) {
        availabilityJob?.cancel()
        val songs = _state.value.songs
        val previous = _state.value.unavailableSongIds
        val ids = if (!availabilityChecked) null else checkIds
        availabilityJob = viewModelScope.launch {
            if (waitForIdle) UiIdle.awaitQuiet()
            val missing = withContext(Dispatchers.IO) {
                SongAvailability.unavailableIds(songs, previous, ids)
            }
            availabilityChecked = true
            val changed = runCatching { repository.setUnavailableSongIds(missing) }.getOrDefault(false)
            _state.update { it.copy(unavailableSongIds = missing) }
            if (changed) refreshLibrary()
            StartupTrace.mark("проверка файлов")
        }
    }

    private fun watchMediaStore() {
        if (mediaObserver != null) return
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                scheduleMediaScan()
            }
        }
        app.contentResolver.registerContentObserver(
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
            true,
            observer,
        )
        mediaObserver = observer
    }

    private fun scheduleMediaScan() {
        mediaScanJob?.cancel()
        mediaScanJob = viewModelScope.launch {
            delay(1_500)
            while (!_state.value.listsReady) delay(200)
            if (_state.value.permissionGranted) {
                requestScan(force = false)
            }
        }
    }

    private suspend fun syncPlayingQueue(
        player: Player,
        targetIds: List<String>,
        songsById: Map<Long, Song>,
    ): Boolean {
        if (player.playbackState == Player.STATE_IDLE || player.mediaItemCount == 0) return false
        if (!player.isCommandAvailable(Player.COMMAND_CHANGE_MEDIA_ITEMS)) return false
        val currentIds = currentPlayerIds(player)
        if (currentIds == targetIds) {
            playerSongIds = targetIds
            return true
        }
        try {
            val synced = if (PlaylistEdit.sameMembers(currentIds, targetIds)) {
                if (targetIds.size > 48) {
                    reorderKeepingCurrent(player, targetIds, songsById)
                } else {
                    reorderByMoves(player, targetIds) || reorderKeepingCurrent(player, targetIds, songsById)
                }
            } else {
                applyPlaylistOps(player, currentIds, targetIds, songsById)
            }
            if (!synced) return false
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Throwable) {
            playerSongIds = null
            return false
        }
        if (player.mediaItemCount != targetIds.size) {
            playerSongIds = null
            return false
        }
        playerSongIds = targetIds
        return true
    }

    private fun currentPlayerIds(player: Player): List<String> {
        val cached = playerSongIds
        if (cached != null && cached.size == player.mediaItemCount) return cached
        return (0 until player.mediaItemCount).map { player.getMediaItemAt(it).mediaId }
    }

    private suspend fun reorderByMoves(player: Player, targetIds: List<String>): Boolean {
        val currentId = player.currentMediaItem?.mediaId ?: return false
        if (player.mediaItemCount != targetIds.size) return false
        for (index in targetIds.indices) {
            if (player.getMediaItemAt(index).mediaId == targetIds[index]) continue
            var from = index + 1
            while (from < player.mediaItemCount && player.getMediaItemAt(from).mediaId != targetIds[index]) {
                from += 1
            }
            if (from >= player.mediaItemCount) return false
            player.moveMediaItem(from, index)
            if (index % 24 == 23) yield()
        }
        val actual = (0 until player.mediaItemCount).map { player.getMediaItemAt(it).mediaId }
        return actual == targetIds && player.currentMediaItem?.mediaId == currentId
    }

    private suspend fun reorderKeepingCurrent(
        player: Player,
        targetIds: List<String>,
        songsById: Map<Long, Song>,
    ): Boolean {
        val currentId = player.currentMediaItem?.mediaId ?: return false
        val around = PlaylistEdit.reorderAround(targetIds, currentId) ?: return false
        val before = mediaItemsFor(around.first, songsById)
        val after = mediaItemsFor(around.second, songsById)
        if (before.size != around.first.size || after.size != around.second.size) return false
        if (player.currentMediaItem?.mediaId != currentId) return false
        val currentIndex = player.currentMediaItemIndex
        if (currentIndex < 0) return false
        if (currentIndex + 1 < player.mediaItemCount) {
            player.removeMediaItems(currentIndex + 1, player.mediaItemCount)
        }
        if (currentIndex > 0) {
            player.removeMediaItems(0, currentIndex)
        }
        if (before.isNotEmpty()) player.addMediaItems(0, before)
        if (after.isNotEmpty()) player.addMediaItems(after)
        return player.mediaItemCount == targetIds.size && player.currentMediaItem?.mediaId == currentId
    }

    private suspend fun applyPlaylistOps(
        player: Player,
        currentIds: List<String>,
        targetIds: List<String>,
        songsById: Map<Long, Song>,
    ): Boolean {
        val ops = PlaylistEdit.ops(currentIds, targetIds) ?: return false
        if (ops.size > 48) return false
        ops.forEachIndexed { index, op ->
            when (op) {
                is PlaylistEdit.Op.Remove -> player.removeMediaItem(op.index)
                is PlaylistEdit.Op.Insert -> {
                    val song = songsById[op.mediaId.toLong()] ?: return false
                    player.addMediaItem(op.index, mediaItem(song))
                }
                is PlaylistEdit.Op.Move -> player.moveMediaItem(op.from, op.to)
            }
            if (index % 24 == 23) yield()
        }
        return true
    }

    private fun syncNowPlaying() {
        val player = controller
        if (!playerQueueApplied && (player == null || player.mediaItemCount == 0)) {
            _state.update { state ->
                val song = state.currentSong?.let { current ->
                    state.songs.firstOrNull { it.id == current.id } ?: current
                }
                state.copy(
                    currentSong = song,
                    isPlaying = false,
                    durationMs = song?.durationMs ?: state.durationMs,
                    nextSong = if (state.shuffleEnabled) null else nextSongFromList(song?.id, state),
                    sleepTimer = app.sleepTimer.state.value,
                    timerNowMs = System.currentTimeMillis(),
                    playbackPlace = playbackPlace(song?.id, player),
                )
            }
            syncClock()
            loadArtwork(_state.value.currentSong)
            prefetchSoundCovers()
            return
        }
        val songId = player?.currentMediaItem?.mediaId?.toLongOrNull()
        val song = _state.value.songs.firstOrNull { it.id == songId }
        val nextSong = nextSongFromPlayer(player, songId, _state.value)
        _state.update {
            it.copy(
                currentSong = song,
                isPlaying = player?.isPlaying == true,
                positionMs = player?.currentPosition?.coerceAtLeast(0L) ?: it.positionMs,
                durationMs = player?.duration?.takeIf { duration -> duration > 0 } ?: song?.durationMs ?: 0L,
                shuffleEnabled = player?.shuffleModeEnabled == true,
                repeatMode = player?.repeatMode ?: it.repeatMode,
                hasPreviousSong = player?.hasPreviousMediaItem() == true,
                hasNextSong = player?.hasNextMediaItem() == true,
                nextSong = nextSong,
                sleepTimer = app.sleepTimer.state.value,
                timerNowMs = System.currentTimeMillis(),
                playbackPlace = playbackPlace(song?.id, player),
            )
        }
        syncClock()
        loadArtwork(song)
        prefetchSoundCovers()
        updateLoudness(song)
        trackListening()
    }

    private fun trackListening(now: Long = System.currentTimeMillis()) {
        if (applyingQueue) return
        val player = controller
        val playing = player?.isPlaying == true
        val songId = player?.currentMediaItem?.mediaId?.toLongOrNull()
        val song = _state.value.songs.firstOrNull { it.id == songId }
        if (listenSongId != null && listenSongId != songId) {
            flushListen(now, keepSong = false)
        }
        if (playing && song != null) {
            if (listenSongId != song.id) {
                listenSongId = song.id
                listenArtist = song.artist
                listenAccumulatedMs = 0L
                listenTickAt = now
                listenLastFlushAt = now
            } else if (listenTickAt > 0L) {
                listenAccumulatedMs += (now - listenTickAt).coerceAtLeast(0L)
                listenTickAt = now
            } else {
                listenTickAt = now
            }
            if (now - listenLastFlushAt >= ListenStats.FLUSH_MS) {
                flushListen(now, keepSong = true)
            }
        } else {
            if (listenTickAt > 0L && listenSongId != null) {
                listenAccumulatedMs += (now - listenTickAt).coerceAtLeast(0L)
            }
            listenTickAt = 0L
            flushListen(now, keepSong = false)
        }
    }

    private fun flushListen(now: Long, keepSong: Boolean) {
        val songId = listenSongId ?: return
        val listened = listenAccumulatedMs
        val artist = listenArtist
        listenAccumulatedMs = 0L
        listenLastFlushAt = now
        if (!keepSong) {
            listenSongId = null
            listenArtist = ""
            listenTickAt = 0L
        }
        if (listened >= ListenStats.MIN_SLICE_MS) {
            app.settings.addListen(songId, artist, listened, now)
        }
    }

    private fun nextSongFromPlayer(player: Player?, songId: Long?, state: PlayerUiState): Song? {
        if (player != null && player.mediaItemCount > 0) {
            val nextIndex = player.nextMediaItemIndex
            if (nextIndex != C.INDEX_UNSET && nextIndex < player.mediaItemCount) {
                val nextId = player.getMediaItemAt(nextIndex).mediaId.toLongOrNull()
                return state.songs.firstOrNull { it.id == nextId }
            }
            if (!player.shuffleModeEnabled) {
                val ids = (0 until player.mediaItemCount).mapNotNull { index ->
                    player.getMediaItemAt(index).mediaId.toLongOrNull()
                }
                return songById(
                    PlaybackNext.nextSongId(ids, songId, repeatMode = player.repeatMode),
                    state.songs,
                )
            }
            return null
        }
        if (state.shuffleEnabled) return null
        return nextSongFromList(songId, state)
    }

    private fun nextSongFromList(songId: Long?, state: PlayerUiState): Song? {
        val ids = if (state.playbackKind == PlaybackKind.STATION) {
            state.stations.firstOrNull { it.id == state.activeStationId }?.songIds.orEmpty()
        } else {
            state.queues.firstOrNull { it.id == state.activeQueueId }?.songIds.orEmpty()
        }
        return songById(
            PlaybackNext.nextSongId(ids, songId, repeatMode = state.repeatMode),
            state.songs,
        )
    }

    private fun songById(songId: Long?, songs: List<Song>): Song? =
        songId?.let { id -> songs.firstOrNull { it.id == id } }

    private fun playbackPlace(songId: Long?, player: Player?): String {
        val index = player?.currentMediaItemIndex ?: -1
        val count = player?.mediaItemCount ?: 0
        if (index in 0 until count && player?.currentMediaItem?.mediaId == songId?.toString()) {
            return "${index + 1} / $count"
        }
        val state = _state.value
        val ids = if (state.playbackKind == PlaybackKind.STATION) {
            state.stations.firstOrNull { it.id == state.activeStationId }?.songIds.orEmpty()
        } else {
            state.queues.firstOrNull { it.id == state.activeQueueId }?.songIds.orEmpty()
        }
        return PlaybackPlace.label(ids, songId)
    }

    private fun rememberSearch() {
        app.settings.setSavedSearch(_state.value.filter)
    }

    private fun trackRecentListen(now: Long = System.currentTimeMillis()) {
        if (applyingQueue) return
        val player = controller
        val playing = player?.isPlaying == true
        val songId = player?.currentMediaItem?.mediaId?.toLongOrNull()
        if (recentListenSongId != null && recentListenSongId != songId) {
            recentListenSongId = songId
            recentListenMs = 0L
            recentListenTickAt = if (playing) now else 0L
        }
        if (playing && songId != null) {
            if (recentListenSongId != songId) {
                recentListenSongId = songId
                recentListenMs = 0L
                recentListenTickAt = now
            } else if (recentListenTickAt > 0L) {
                recentListenMs += (now - recentListenTickAt).coerceAtLeast(0L)
                recentListenTickAt = now
            } else {
                recentListenTickAt = now
            }
            if (RecentListen.reached(recentListenMs, app.settings.settings.value.recentMinListenSec)) {
                notePlayed()
            }
        } else {
            if (recentListenTickAt > 0L && recentListenSongId != null) {
                recentListenMs += (now - recentListenTickAt).coerceAtLeast(0L)
            }
            recentListenTickAt = 0L
        }
    }

    private fun noteFinishedListen(songId: Long) {
        notePlayed(songId)
    }

    private fun notePlayed(songId: Long? = null) {
        if (applyingQueue || publishingArtwork) return
        val id = songId ?: controller?.currentMediaItem?.mediaId?.toLongOrNull() ?: return
        recentPlaybackSongId = id
        if (playingRecentQueue()) return
        if (id == lastNotedSongId) return
        lastNotedSongId = id
        viewModelScope.launch {
            val changed = runCatching {
                repository.rememberPlayed(id, app.settings.settings.value.recentQueueLimit, keepPlayback = false)
            }.getOrDefault(false)
            if (!changed) return@launch
            refreshPlaybackLists()
        }
    }

    private fun noteRecentCompleted(songId: Long) {
        if (applyingQueue || publishingArtwork) return
        if (!playingRecentQueue()) return
        viewModelScope.launch {
            val playingSongId = controller?.currentMediaItem?.mediaId?.toLongOrNull()
            val changed = runCatching {
                repository.rememberPlayed(
                    songId,
                    app.settings.settings.value.recentQueueLimit,
                    keepPlayback = true,
                    playingSongId = playingSongId,
                )
            }.getOrDefault(false)
            if (!changed) return@launch
            refreshPlaybackLists()
        }
    }

    private fun playingRecentQueue(): Boolean {
        val state = _state.value
        val recent = state.queues.firstOrNull { it.isRecentQueue } ?: return false
        return state.playbackKind == PlaybackKind.QUEUE && state.activeQueueId == recent.id
    }

    private fun updateLoudness(song: Song?) {
        val enabled = app.settings.settings.value.normalizeVolume
        PlaybackGain.enabled = enabled
        if (!enabled || song == null) {
            PlaybackGain.multiplier = 1f
            loudnessSongId = null
            loudnessJob?.cancel()
            return
        }
        if (song.id == loudnessSongId) return
        loudnessSongId = song.id
        PlaybackGain.multiplier = 1f
        loudnessJob?.cancel()
        loudnessJob = viewModelScope.launch(Dispatchers.IO) {
            val gain = SongLoudness.multiplier(app, song.uri, song.fingerprint)
            if (_state.value.currentSong?.id == song.id && app.settings.settings.value.normalizeVolume) {
                PlaybackGain.multiplier = gain
            }
        }
    }

    private fun syncClock() {
        if (seeking) return
        val player = controller
        val song = _state.value.currentSong
        val position = player?.currentPosition?.coerceAtLeast(0L) ?: _state.value.positionMs
        val duration = player?.duration?.takeIf { it > 0 } ?: song?.durationMs ?: 0L
        val playing = player?.isPlaying == true
        publishClock(position, duration, playing)
    }

    private fun publishClock(positionMs: Long, durationMs: Long, isPlaying: Boolean) {
        val next = PlaybackClock(positionMs, durationMs, isPlaying)
        if (_clock.value != next) _clock.value = next
    }

    private fun loadArtwork(song: Song?) {
        if (song == null) {
            artworkSongId = null
            artworkJob?.cancel()
            _state.update { it.copy(artwork = null) }
            return
        }
        if (artworkSongId == song.id) return
        artworkSongId = song.id
        artworkJob?.cancel()
        _state.update { it.copy(artwork = null) }
        artworkJob = viewModelScope.launch {
            val embedded = withContext(Dispatchers.IO) { SongArtwork.bytes(app, song) }
            if (artworkSongId != song.id) return@launch
            if (embedded != null) {
                val bitmap = withContext(Dispatchers.IO) {
                    BitmapFactory.decodeByteArray(embedded, 0, embedded.size)
                }
                if (artworkSongId != song.id) return@launch
                _state.update { it.copy(artwork = bitmap) }
                publishSessionArtwork(song, SessionArtwork.bytes(embedded, generateSoundCover = false, generated = null))
                prefetchSoundCovers()
                return@launch
            }
            publishSessionArtwork(
                song,
                SessionArtwork.bytes(embedded = null, generateSoundCover = false, generated = null),
            )
            if (!app.settings.settings.value.generateSoundCover) return@launch
            if (SongSoundCover.cachedFeatures(app, song) == null) {
                val preview = withContext(Dispatchers.IO) { SongSoundCover.preview(song) }
                if (artworkSongId != song.id) return@launch
                _state.update { it.copy(artwork = preview) }
                val previewBytes = withContext(Dispatchers.IO) { SongSoundCover.bytes(preview) }
                if (artworkSongId != song.id) return@launch
                publishSessionArtwork(
                    song,
                    SessionArtwork.bytes(embedded = null, generateSoundCover = true, generated = previewBytes),
                )
            }
            val generated = withContext(Dispatchers.IO) { SongSoundCover.bitmap(app, song) }
            if (artworkSongId != song.id) return@launch
            if (generated == null) return@launch
            val bytes = withContext(Dispatchers.IO) { SongSoundCover.bytes(generated) }
            if (artworkSongId != song.id) return@launch
            _state.update { it.copy(artwork = generated) }
            publishSessionArtwork(
                song,
                SessionArtwork.bytes(embedded = null, generateSoundCover = true, generated = bytes),
            )
            prefetchSoundCovers()
        }
    }

    private fun prefetchSoundCovers() {
        if (!app.settings.settings.value.generateSoundCover) return
        val current = _state.value.currentSong
        val next = _state.value.nextSong
        soundCoverPrefetchJob?.cancel()
        soundCoverPrefetchJob = viewModelScope.launch(Dispatchers.IO) {
            listOfNotNull(current, next).distinctBy { it.id }.forEach { song ->
                val embedded = SongArtwork.bytes(app, song)
                if (embedded != null) return@forEach
                SongSoundCover.features(app, song)
            }
        }
    }

    private fun shownSongs(songs: List<Song>): List<Song> {
        val settings = app.settings.settings.value
        return com.pasa.musicplayer.domain.ShownSongs.applyAll(
            songs,
            settings.guessArtistFromTitle,
            settings.showOriginalTitles,
        )
    }

    private fun refreshPlayerMetadata() {
        val player = controller ?: return
        val songsById = _state.value.songs.associateBy { it.id }
        for (index in 0 until player.mediaItemCount) {
            val item = player.getMediaItemAt(index)
            val song = item.mediaId.toLongOrNull()?.let(songsById::get) ?: continue
            if (
                item.mediaMetadata.title?.toString() == song.title &&
                item.mediaMetadata.artist?.toString() == song.artist
            ) {
                continue
            }
            val metadata = item.mediaMetadata.buildUpon()
                .setTitle(song.title)
                .setArtist(song.artist)
                .setAlbumTitle(song.album)
                .build()
            runCatching {
                player.replaceMediaItem(index, item.buildUpon().setMediaMetadata(metadata).build())
            }
        }
    }

    private suspend fun mediaItemsFor(
        ids: List<String>,
        songsById: Map<Long, Song>,
    ): List<MediaItem> = withContext(Dispatchers.IO) {
        ids.mapNotNull { id -> songsById[id.toLong()]?.let(::mediaItem) }
    }

    private fun mediaItem(song: Song): MediaItem =
        MediaItem.Builder()
            .setMediaId(song.id.toString())
            .setUri(Uri.parse(song.uri))
            .setMimeType(song.mimeType.takeIf { it.isNotBlank() })
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(song.title)
                    .setArtist(song.artist)
                    .setAlbumTitle(song.album)
                    .build(),
            )
            .build()

    private fun publishSessionArtwork(song: Song, bytes: ByteArray) {
        val player = controller ?: return
        val index = player.currentMediaItemIndex
        if (index < 0 || index >= player.mediaItemCount) return
        val item = player.getMediaItemAt(index)
        if (item.mediaId != song.id.toString()) return
        val current = item.mediaMetadata.artworkData
        if (current != null && current.contentEquals(bytes)) return
        publishingArtwork = true
        try {
            runCatching { player.replaceMediaItem(
                index,
                item.buildUpon()
                    .setMediaMetadata(
                        item.mediaMetadata.buildUpon()
                            .setArtworkData(bytes, MediaMetadata.PICTURE_TYPE_FRONT_COVER)
                            .build(),
                    )
                    .build(),
            )
        }
        } finally {
            publishingArtwork = false
        }
    }

    private fun mutate(block: suspend () -> Unit) {
        viewModelScope.launch {
            withPlayerOps {
                runCatching { block() }.onFailure { showError(it) }
                refreshLibrary()
            }
        }
    }

    private fun mutatePlayback(block: suspend () -> Unit) {
        viewModelScope.launch {
            withPlayerOps {
                runCatching { block() }.onFailure { showError(it) }
                refreshPlaybackLists()
            }
        }
    }

    private suspend fun refreshLibrary() {
        while (true) {
        val epoch = repository.currentEpoch()
        val snapshotStarted = StartupTrace.startedAt()
        val snapshot = repository.snapshot()
        StartupTrace.duration("снимок библиотеки", snapshotStarted)
        val currentSettings = app.settings.settings.value
        val excluded = currentSettings.excludedLibraryFolders
        val minDurationMs = com.pasa.musicplayer.domain.LibraryMinDuration.minDurationMs(
            currentSettings.minLibraryDurationSec,
        )
        val current = _state.value
        val built = withContext(Dispatchers.Default) {
            val foldersStarted = StartupTrace.startedAt()
            val folderSongs = repository.knownLibraryFolderSongs()
            val folders: List<String>
            val folderSongCounts: Map<String, Pair<Int, Int>>
            if (folderSongs === folderListSource) {
                folders = cachedLibraryFolders
                folderSongCounts = cachedLibraryFolderCounts
            } else {
                folderSongCounts = Folders.folderSongCounts(folderSongs)
                folders = folderSongCounts.keys.sortedBy { it.lowercase() }
                folderListSource = folderSongs
                cachedLibraryFolders = folders
                cachedLibraryFolderCounts = folderSongCounts
            }
            StartupTrace.duration("папки библиотеки", foldersStarted)
            val tagsById = snapshot.tags.associateBy { it.id }
            val shownStarted = StartupTrace.startedAt()
            val shownSnapshotSongs = shownSongs(snapshot.songs)
            StartupTrace.duration("показ названий", shownStarted)
            val songsById = shownSnapshotSongs.associateBy { it.id }
            val tagsStarted = StartupTrace.startedAt()
            val tagsBySong = HashMap<Long, List<Tag>>(snapshot.songs.size)
            snapshot.songs.forEach { song ->
                val ids = snapshot.songTags[song.id].orEmpty()
                val songTags = ArrayList<Tag>(ids.size)
                ids.forEach { tagId -> tagsById[tagId]?.let(songTags::add) }
                tagsBySong[song.id] = MusicLibrary.sortSongTags(songTags)
            }
            StartupTrace.duration("теги песен", tagsStarted)
            val playlistSongs = snapshot.playlists.associate { playlist ->
                playlist.id to snapshot.playlistSongs[playlist.id].orEmpty().mapNotNull { songId ->
                    songsById[songId]
                }
            }
            val librarySongs = Folders.librarySongs(shownSnapshotSongs, excluded, minDurationMs)
            val filterStarted = StartupTrace.startedAt()
            val filtered = SongFilters.apply(
                librarySongs,
                snapshot.songTags,
                current.filter,
                SongFilters.userTagIds(snapshot.tags),
                SongFilters.ratingScores(snapshot.tags),
            )
            val filteredVisible = orderSearchSongs(filtered, current, tagsBySong)
            val searchQueue = snapshot.queues.firstOrNull { it.isSearchQueue }
            val followSearchQueue = snapshot.playbackKind == PlaybackKind.QUEUE &&
                searchQueue != null &&
                snapshot.activeQueueId == searchQueue.id
            val visible = searchQueue
                ?.takeIf { followSearchQueue }
                ?.let { queue -> SongLists.songsInQueueOrder(filteredVisible, queue.songIds) }
                ?: filteredVisible
            val sortKey = current.searchSortKey
            val followSearchQueueShuffled = followSearchQueue && if (sortKey != null) {
                !SongLists.followsSearchSort(
                    visible,
                    sortKey,
                    current.searchSortAscending,
                    ratingOf = { song -> ratingOf(tagsBySong[song.id].orEmpty()) },
                )
            } else {
                visible.map { it.id } != filtered.map { it.id }
            }
            StartupTrace.duration("фильтр поиска", filterStarted)
            BuiltLibrary(
                snapshot = snapshot,
                tags = MusicLibrary.sortTags(snapshot.tags),
                tagsBySong = tagsBySong,
                playlistSongs = playlistSongs,
                librarySongs = librarySongs,
                visibleSongs = visible,
                libraryFolders = folders,
                libraryFolderSongCounts = folderSongCounts,
                followSearchQueue = followSearchQueue,
                followSearchQueueShuffled = followSearchQueueShuffled,
            )
        }
        if (repository.currentEpoch() != epoch) continue
        _state.update { state ->
            state.copy(
                songs = built.librarySongs,
                tags = built.tags,
                songTags = built.tagsBySong,
                playlists = built.snapshot.playlists,
                playlistSongs = built.playlistSongs,
                queues = built.snapshot.queues,
                stations = built.snapshot.stations,
                activeQueueId = built.snapshot.activeQueueId,
                activeStationId = built.snapshot.activeStationId,
                playbackKind = built.snapshot.playbackKind,
                visibleSongs = built.visibleSongs,
                searchOrder = built.visibleSongs.map { it.id },
                searchShuffled = if (built.followSearchQueue) {
                    built.followSearchQueueShuffled
                } else {
                    state.searchShuffled
                },
                libraryFolders = if (built.libraryFolders == state.libraryFolders) {
                    state.libraryFolders
                } else {
                    built.libraryFolders
                },
                libraryFolderSongCounts = if (built.libraryFolderSongCounts == state.libraryFolderSongCounts) {
                    state.libraryFolderSongCounts
                } else {
                    built.libraryFolderSongCounts
                },
                listsReady = true,
            )
        }
        if (repository.currentEpoch() != epoch) continue
        syncNowPlaying()
        return
        }
    }

    private suspend fun publishLoadedCore(snapshot: LibrarySnapshot) {
        val currentSettings = app.settings.settings.value
        val excluded = currentSettings.excludedLibraryFolders
        val minDurationMs = com.pasa.musicplayer.domain.LibraryMinDuration.minDurationMs(
            currentSettings.minLibraryDurationSec,
        )
        val built = withContext(Dispatchers.Default) {
            val tagsById = snapshot.tags.associateBy { it.id }
            val tagsBySong = HashMap<Long, List<Tag>>(snapshot.songs.size)
            snapshot.songs.forEach { song ->
                val ids = snapshot.songTags[song.id].orEmpty()
                val songTags = ArrayList<Tag>(ids.size)
                ids.forEach { tagId -> tagsById[tagId]?.let(songTags::add) }
                tagsBySong[song.id] = MusicLibrary.sortSongTags(songTags)
            }
            val librarySongs = Folders.librarySongs(shownSongs(snapshot.songs), excluded, minDurationMs)
            val songsById = librarySongs.associateBy { it.id }
            val currentIndex: Int
            val positionMs: Long
            val songIds: List<Long>
            if (snapshot.playbackKind == PlaybackKind.STATION) {
                val station = snapshot.stations.firstOrNull { it.id == snapshot.activeStationId }
                songIds = station?.songIds.orEmpty()
                currentIndex = station?.currentIndex ?: 0
                positionMs = station?.positionMs ?: 0L
            } else {
                val queue = snapshot.queues.firstOrNull { it.id == snapshot.activeQueueId }
                songIds = queue?.songIds.orEmpty()
                currentIndex = queue?.currentIndex ?: 0
                positionMs = queue?.positionMs ?: 0L
            }
            val currentSong = songIds.getOrNull(currentIndex)?.let(songsById::get)
                ?: songIds.firstNotNullOfOrNull(songsById::get)
            LoadedCore(
                librarySongs = librarySongs,
                tags = MusicLibrary.sortTags(snapshot.tags),
                tagsBySong = tagsBySong,
                queues = snapshot.queues,
                stations = snapshot.stations,
                activeQueueId = snapshot.activeQueueId,
                activeStationId = snapshot.activeStationId,
                playbackKind = snapshot.playbackKind,
                currentSong = currentSong,
                positionMs = positionMs,
                songIds = songIds,
            )
        }
        _state.update {
            it.copy(
                songs = built.librarySongs,
                tags = built.tags,
                songTags = built.tagsBySong,
                queues = built.queues,
                stations = built.stations,
                activeQueueId = built.activeQueueId,
                activeStationId = built.activeStationId,
                playbackKind = built.playbackKind,
                currentSong = built.currentSong,
                positionMs = built.positionMs,
                durationMs = built.currentSong?.durationMs ?: 0L,
                playbackPlace = PlaybackPlace.label(built.songIds, built.currentSong?.id),
            )
        }
    }

    private suspend fun refreshPlaybackLists() {
        val lists = repository.playbackLists()
        _state.update { current ->
            current.copy(
                queues = lists.queues,
                stations = lists.stations,
                activeQueueId = lists.activeQueueId,
                activeStationId = lists.activeStationId,
                playbackKind = lists.playbackKind,
            )
        }
        syncNowPlaying()
    }

    private fun applyFilter() {
        val generation = ++filterApplyGeneration
        viewModelScope.launch {
            val current = _state.value
            val ordered = withContext(Dispatchers.Default) {
                orderSearchSongs(
                    SongFilters.apply(
                        current.songs,
                        current.songTags.mapValues { entry -> entry.value.map { it.id }.toSet() },
                        current.filter,
                        SongFilters.userTagIds(current.tags),
                        SongFilters.ratingScores(current.tags),
                    ),
                    current,
                )
            }
            if (generation != filterApplyGeneration) return@launch
            _state.update { state ->
                state.copy(
                    visibleSongs = ordered,
                    searchOrder = ordered.map { it.id },
                )
            }
        }
    }

    private fun queueExportMessage(
        replace: Boolean,
        already: Int,
        total: Int,
        fromSearch: Boolean,
    ): String = when {
        replace && fromSearch -> "Очередь заменена результатами поиска"
        replace -> "Очередь заменена"
        already >= total && total > 0 -> "Эти песни уже есть в очереди"
        already > 0 -> "Добавлены новые песни. Уже были в очереди: $already"
        else -> "Песни добавлены в очередь"
    }

    private fun snapshotTags(
        snapshot: com.pasa.musicplayer.domain.LibrarySnapshot,
        songs: List<Song>,
    ): (Song) -> List<String> {
        val names = snapshot.tags.associate { it.id to it.name }
        val bySong = songs.associate { song ->
            song.id to snapshot.songTags[song.id].orEmpty().mapNotNull { names[it] }
                .filter { !DurationTags.isDurationTag(it) }
        }
        return { song -> bySong[song.id].orEmpty() }
    }

    private fun ratingOf(tags: List<Tag>): Int {
        val name = tags.firstOrNull { RatingTags.isRatingTag(it.name) }?.name ?: RatingTags.NONE
        return RatingTags.sortKey(name)
    }

    private fun sortedSearchSongs(
        filtered: List<Song>,
        state: PlayerUiState,
        tagsBySong: Map<Long, List<Tag>> = state.songTags,
    ): List<Song> {
        val key = state.searchSortKey ?: return filtered
        return MusicLibrary.sortSongs(
            filtered,
            key,
            state.searchSortAscending,
            ratingOf = { song -> ratingOf(tagsBySong[song.id].orEmpty()) },
        )
    }

    private fun orderSearchSongs(
        filtered: List<Song>,
        state: PlayerUiState,
        tagsBySong: Map<Long, List<Tag>> = state.songTags,
    ): List<Song> {
        return when {
            state.searchShuffled -> {
                val byId = filtered.associateBy { it.id }
                val kept = state.searchOrder.mapNotNull { byId[it] }
                val keptIds = kept.map { it.id }.toSet()
                kept + filtered.filter { it.id !in keptIds }
            }
            else -> sortedSearchSongs(filtered, state, tagsBySong)
        }
    }

    private fun syncSearchQueueIfPlaying() {
        viewModelScope.launch {
            withPlayerOps {
            val searchId = repository.searchQueueId()
            if (_state.value.playbackKind != PlaybackKind.QUEUE || _state.value.activeQueueId != searchId) {
                return@withPlayerOps
            }
            persistProgressNow()
            val currentId = _state.value.currentSong?.id
            val ids = displaySongs(
                _state.value.visibleSongs,
                app.settings.settings.value.showUnavailableSongs,
                _state.value.unavailableSongIds,
            ).map { it.id }
            if (ids.isEmpty()) return@withPlayerOps
            val index = currentId?.let { ids.indexOf(it) }?.takeIf { it >= 0 } ?: 0
            val position = if (currentId != null && currentId in ids) {
                controller?.currentPosition?.coerceAtLeast(0L) ?: _clock.value.positionMs
            } else {
                0L
            }
            repository.replaceQueueSongs(searchId, ids, index, position)
            keepPlaybackOnListOrder()
            refreshPlaybackLists()
            applyActivePlaybackToPlayer(play = _state.value.isPlaying)
            }
        }
    }

    private fun showError(error: Throwable) {
        com.pasa.musicplayer.data.PerfLog.songCount = _state.value.songs.size
        com.pasa.musicplayer.data.PerfLog.writeCrash("ошибка", error)
        val text = if (error is LibraryException) error.message else error.message
        showMessage(text ?: "Ошибка")
    }

    fun showNotice(text: String) = showMessage(text)

    private fun showMessage(text: String) {
        _state.update {
            it.copy(
                message = text,
                queueUndo = emptyList(),
                queueShuffleUndo = null,
                listEnded = false,
                tagUndo = null,
            )
        }
    }

    private data class UserTagSnapshot(
        val tags: Map<Long, Set<Long>>,
        val userIds: Set<Long>,
    )

    private suspend fun userTagSnapshot(): UserTagSnapshot {
        val snap = repository.snapshot()
        val userIds = snap.tags
            .filter { !it.isAutomatic && !RatingTags.isRatingTag(it.name) }
            .map { it.id }
            .toSet()
        return UserTagSnapshot(
            tags = snap.songs.associate { song ->
                song.id to snap.songTags[song.id].orEmpty().intersect(userIds)
            },
            userIds = userIds,
        )
    }

    private suspend fun folderSongIds(folder: String, recursive: Boolean): List<Long> =
        Folders.songsIn(repository.snapshot().songs, folder, recursive).map { it.id }

    private fun noteRecentUserTags(tagIds: Collection<Long>, userIds: Set<Long>) {
        tagIds.filter { it in userIds }.forEach { app.settings.noteRecentTag(it) }
    }

    private fun noteUserTagDelta(before: UserTagSnapshot, after: UserTagSnapshot) {
        val (assigned, removed) = com.pasa.musicplayer.domain.LibraryActionStats.tagDelta(
            before.tags,
            after.tags,
        )
        if (assigned == 0 && removed == 0) return
        app.settings.addLibraryActions(tagsAssigned = assigned, tagsRemoved = removed)
    }

    private fun tagUndoOf(
        before: Map<Long, Set<Long>>,
        after: Map<Long, Set<Long>>,
        songIds: Collection<Long>,
    ): TagUndo? {
        val added = mutableListOf<TagChange>()
        val removed = mutableListOf<TagChange>()
        songIds.distinct().forEach { songId ->
            val old = before[songId].orEmpty()
            val next = after[songId].orEmpty()
            (next - old).forEach { added += TagChange(songId, it) }
            (old - next).forEach { removed += TagChange(songId, it) }
        }
        if (added.isEmpty() && removed.isEmpty()) return null
        return TagUndo(added, removed)
    }

    private fun offerTagUndo(undo: TagUndo?, message: String) {
        _state.update {
            it.copy(
                message = message,
                tagUndo = undo,
                queueUndo = emptyList(),
                queueShuffleUndo = null,
                listEnded = false,
            )
        }
    }
}
