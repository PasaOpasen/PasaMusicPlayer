package com.pasa.musicplayer.data

import android.content.Context
import com.pasa.musicplayer.domain.BackupReminder
import com.pasa.musicplayer.domain.BackupReminderCounters
import com.pasa.musicplayer.domain.ChangelogRules
import com.pasa.musicplayer.domain.IntroRules
import com.pasa.musicplayer.domain.ListenRecord
import com.pasa.musicplayer.domain.ListenStats
import com.pasa.musicplayer.domain.ListCoverSize
import com.pasa.musicplayer.domain.RecentQueueLimit
import com.pasa.musicplayer.domain.SleepTimer
import com.pasa.musicplayer.domain.SongEndFade
import com.pasa.musicplayer.domain.SongFilter
import com.pasa.musicplayer.domain.SongGap
import com.pasa.musicplayer.domain.TimerSignal
import java.util.concurrent.CopyOnWriteArrayList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class AppSettings(
    val themeId: String = AppSettings.DEFAULT_THEME,
    val showTagsInLists: Boolean = true,
    val showDurationTagsInLists: Boolean = false,
    val showRatingInLists: Boolean = true,
    val showAlbumInLists: Boolean = true,
    val compactSongRows: Boolean = false,
    val listCoverSize: String = ListCoverSize.HIDDEN,
    val keepScreenMode: String = com.pasa.musicplayer.domain.KeepScreenMode.OFF,
    val scanLibraryOnStart: Boolean = true,
    val stopPlaybackOnClose: Boolean = false,
    val assignCreatedTagToOpenSong: Boolean = true,
    val timerSignal: TimerSignal = TimerSignal.NONE,
    val timerSignalChoice: TimerSignal = TimerSignal.DEFAULT_CHOICE,
    val timerFadeMs: Long = SleepTimer.DEFAULT_FADE_MS,
    val songFadeMs: Long = SongEndFade.DEFAULT_MS,
    val songFadeInMs: Long = com.pasa.musicplayer.domain.SongStartFade.DEFAULT_MS,
    val pinnedTagIds: List<Long> = emptyList(),
    val lastSeenVersion: String = "",
    val lastTab: String = "library",
    val lastLeftAtMs: Long = 0L,
    val shuffleEnabled: Boolean = false,
    val repeatMode: Int = 0,
    val playbackSpeed: Float = 1f,
    val songGapMs: Long = 0L,
    val showUnavailableSongs: Boolean = true,
    val searchSortKey: String = "",
    val searchSortAscending: Boolean = true,
    val skipSilence: Boolean = false,
    val excludedLibraryFolders: Set<String> = emptySet(),
    val showRemainingTime: Boolean = false,
    val normalizeVolume: Boolean = false,
    val generateSoundCover: Boolean = false,
    val recentQueueLimit: Int = RecentQueueLimit.DEFAULT,
    val savedTitleQuery: String = "",
    val savedMinDurationMs: Long = -1L,
    val savedMaxDurationMs: Long = -1L,
    val savedMinUserTagCount: Int = -1,
    val savedMaxUserTagCount: Int = -1,
    val savedMinRating: Int = -1,
    val savedMaxRating: Int = -1,
    val savedMatchAnyRequiredTag: Boolean = false,
    val pinnedQueueIds: List<Int> = emptyList(),
    val builtInQueuesPinned: Boolean = false,
    val pinnedStationIds: List<Long> = emptyList(),
    val builtInStationsPinned: Boolean = false,
    val lastOpenedFolder: String = "",
    val savedRequiredTagIds: Set<Long> = emptySet(),
    val savedExcludedTagIds: Set<Long> = emptySet(),
    val crossfadeEnabled: Boolean = false,
    val crossfadeMs: Long = com.pasa.musicplayer.domain.SongCrossfade.DEFAULT_MS,
    val introSeen: Boolean = false,
    val seenIntroText: String = "",
    val recentTagIds: List<Long> = emptyList(),
    val recentAlbumNames: List<String> = emptyList(),
    val recentArtistNames: List<String> = emptyList(),
    val tagsCreated: Int = 0,
    val tagsAssigned: Int = 0,
    val tagsRemoved: Int = 0,
    val queuesCreated: Int = 0,
    val queuesDeleted: Int = 0,
    val stationsCreated: Int = 0,
    val backupReminderEnabled: Boolean = true,
    val backupReminderTagsCreated: Boolean = true,
    val backupReminderTagsAssigned: Boolean = true,
    val backupReminderTagsRemoved: Boolean = true,
    val backupReminderQueuesCreated: Boolean = true,
    val backupReminderQueuesDeleted: Boolean = true,
    val backupReminderPending: Boolean = false,
    val backupCheckpointTagsCreated: Int = 0,
    val backupCheckpointTagsAssigned: Int = 0,
    val backupCheckpointTagsRemoved: Int = 0,
    val backupCheckpointQueuesCreated: Int = 0,
    val backupCheckpointQueuesDeleted: Int = 0,
    val startTabMode: String = com.pasa.musicplayer.domain.StartTabMode.LAST,
    val hiddenHomeSections: Set<String> = emptySet(),
    val marqueeEnabled: Boolean = true,
    val marqueeSpeed: String = com.pasa.musicplayer.domain.MarqueeSpeed.DEFAULT,
    val listFontSize: String = com.pasa.musicplayer.domain.ListFontSize.DEFAULT,
    val showSongPathInLists: Boolean = false,
    val showAlbumInOtherLists: Boolean = false,
    val guessArtistFromTitle: Boolean = true,
    val showMiniPlayerCover: Boolean = false,
    val pauseOnWiredDisconnect: Boolean = true,
    val pauseOnBluetoothDisconnect: Boolean = true,
    val resumeOnOutputReconnect: Boolean = true,
    val resumePlaybackOnStart: Boolean = false,
    val recentMinListenSec: Int = com.pasa.musicplayer.domain.RecentListen.DEFAULT_SECONDS,
    val playOnBluetoothConnect: Boolean = false,
    val confirmQueueShuffle: Boolean = false,
    val highlightMiniPlayerOnSongChange: Boolean = true,
    val miniPreviousRestartMs: Long = com.pasa.musicplayer.domain.PreviousRestart.MINI_DEFAULT_MS,
    val playerPreviousRestartMs: Long = com.pasa.musicplayer.domain.PreviousRestart.PLAYER_DEFAULT_MS,
    val filterOpenGroups: String = com.pasa.musicplayer.domain.FilterPanelGroups.DEFAULT,
    val filterUserTagSortByCount: Boolean = false,
    val filterUserTagSortAscending: Boolean = true,
    val minLibraryDurationSec: Int = com.pasa.musicplayer.domain.LibraryMinDuration.DEFAULT_SECONDS,
    val showOriginalTitles: Boolean = false,
    val audioFocusMode: String = com.pasa.musicplayer.domain.AudioFocusMode.DEFAULT,
    val showMiniRemainingTime: Boolean = false,
    val showMiniNextSong: Boolean = false,
    val splitMiniPlayerDetails: Boolean = false,
    val volumeKeysSkipWhenScreenOff: Boolean = false,
    val homeIdleMinutes: Int = com.pasa.musicplayer.domain.HomeIdle.DEFAULT_MINUTES,
    val hiddenTabs: Set<String> = emptySet(),
    val showListRemainingTime: Boolean = false,
    val showSongDetails: Boolean = false,
    val hapticFeedback: Boolean = false,
    val showSoundCoverInMiniPlayer: Boolean = true,
    val pauseOnBackground: Boolean = false,
    val cyclicBottomTabs: Boolean = true,
    val timerSignalVolume: String = com.pasa.musicplayer.domain.TimerSignalVolume.DEFAULT,
    val setupSeen: Boolean = false,
    val settingsProfileId: String = SettingsProfiles.DEFAULT,
    val userSettingKeys: Set<String> = emptySet(),
) {
    fun savedFilter(knownTagIds: Set<Long>): SongFilter = SongFilter(
        titleQuery = savedTitleQuery,
        minDurationMs = savedMinDurationMs.takeIf { it >= 0L },
        maxDurationMs = savedMaxDurationMs.takeIf { it >= 0L },
        minUserTagCount = savedMinUserTagCount.takeIf { it >= 0 },
        maxUserTagCount = savedMaxUserTagCount.takeIf { it >= 0 },
        minRating = savedMinRating.takeIf { it in 1..10 },
        maxRating = savedMaxRating.takeIf { it in 1..10 },
        matchAnyRequiredTag = savedMatchAnyRequiredTag,
        requiredTagIds = savedRequiredTagIds.intersect(knownTagIds),
        excludedTagIds = savedExcludedTagIds.intersect(knownTagIds),
    )

    fun resetSettingsTabToDefaults(): AppSettings {
        val profileId = SettingsProfiles.normalize(settingsProfileId)
        return SettingsProfiles.resolve(
            stored = copy(
                settingsProfileId = profileId,
                userSettingKeys = emptySet(),
                excludedLibraryFolders = emptySet(),
            ),
            profileId = profileId,
            overrides = emptySet(),
        )
    }

    companion object {
        const val DEFAULT_THEME = "system"
    }
}

class SettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    private val _settings = MutableStateFlow(read())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()
    private val _listenRecords = MutableStateFlow(readListens())
    val listenRecords: StateFlow<List<ListenRecord>> = _listenRecords.asStateFlow()
    private val observers = CopyOnWriteArrayList<(AppSettings) -> Unit>()

    fun addObserver(observer: (AppSettings) -> Unit) {
        observers += observer
    }

    fun removeObserver(observer: (AppSettings) -> Unit) {
        observers -= observer
    }

    fun setSettingsProfile(profileId: String) = update { current ->
        SettingsProfiles.resolve(
            stored = current,
            profileId = SettingsProfiles.normalize(profileId),
            overrides = current.userSettingKeys,
        )
    }

    fun setTheme(themeId: String) = updateUser(SettingsProfiles.THEME) { it.copy(themeId = themeId) }

    fun setShowTagsInLists(enabled: Boolean) = updateUser(SettingsProfiles.TAGS) { it.copy(showTagsInLists = enabled) }

    fun setShowDurationTagsInLists(enabled: Boolean) = updateUser(SettingsProfiles.DURATION_TAGS) {
        it.copy(showDurationTagsInLists = enabled)
    }

    fun setShowRatingInLists(enabled: Boolean) = updateUser(SettingsProfiles.RATING) { it.copy(showRatingInLists = enabled) }

    fun setShowAlbumInLists(enabled: Boolean) = updateUser(SettingsProfiles.ALBUM) { it.copy(showAlbumInLists = enabled) }

    fun setCompactSongRows(enabled: Boolean) = updateUser(SettingsProfiles.COMPACT) { it.copy(compactSongRows = enabled) }

    fun setListCoverSize(size: String) = updateUser(SettingsProfiles.COVER_SIZE) {
        it.copy(listCoverSize = ListCoverSize.normalize(size))
    }

    fun addListen(songId: Long, artist: String, listenedMs: Long, atMs: Long) {
        if (listenedMs < ListenStats.MIN_SLICE_MS) return
        val next = ListenStats.prune(
            _listenRecords.value + ListenRecord(atMs, listenedMs, songId, artist.trim()),
            atMs,
        )
        prefs.edit().putString(KEY_LISTENS, ListenStats.encode(next)).apply()
        _listenRecords.value = next
    }

    fun setKeepScreenMode(mode: String) = updateUser(SettingsProfiles.SCREEN_MODE) {
        it.copy(keepScreenMode = com.pasa.musicplayer.domain.KeepScreenMode.normalize(mode))
    }

    fun setScanLibraryOnStart(enabled: Boolean) = updateUser(SettingsProfiles.SCAN) {
        it.copy(scanLibraryOnStart = enabled)
    }

    fun setStopPlaybackOnClose(enabled: Boolean) = updateUser(SettingsProfiles.STOP_ON_CLOSE) {
        it.copy(stopPlaybackOnClose = enabled)
    }

    fun setAssignCreatedTagToOpenSong(enabled: Boolean) = updateUser(SettingsProfiles.ASSIGN_TAG) {
        it.copy(assignCreatedTagToOpenSong = enabled)
    }

    fun setTimerSignal(signal: TimerSignal) = update {
        if (signal == TimerSignal.NONE) {
            it.copy(timerSignal = TimerSignal.NONE)
        } else {
            it.copy(timerSignal = signal, timerSignalChoice = signal)
        }
    }

    fun setTimerSignalEnabled(enabled: Boolean) = update {
        it.copy(timerSignal = if (enabled) TimerSignal.choice(it.timerSignalChoice) else TimerSignal.NONE)
    }

    fun setTimerFadeMs(ms: Long) = updateUser(SettingsProfiles.TIMER_FADE) {
        it.copy(timerFadeMs = SleepTimer.normalizeFadeMs(ms))
    }

    fun setSongFadeMs(ms: Long) = updateUser(SettingsProfiles.SONG_FADE) {
        it.copy(songFadeMs = SleepTimer.normalizeFadeMs(ms))
    }

    fun setSongFadeInMs(ms: Long) = updateUser(SettingsProfiles.SONG_FADE_IN) {
        it.copy(songFadeInMs = SleepTimer.normalizeFadeMs(ms))
    }

    fun setCrossfadeEnabled(enabled: Boolean) = updateUser(SettingsProfiles.CROSSFADE) {
        it.copy(crossfadeEnabled = enabled)
    }

    fun setCrossfadeMs(ms: Long) = updateUser(SettingsProfiles.CROSSFADE_MS) {
        it.copy(crossfadeMs = SleepTimer.normalizeFadeMs(ms))
    }

    fun setIntroSeen(text: String) = update { it.copy(introSeen = true, seenIntroText = text) }

    fun rememberIntroTextIfAlreadySeen(currentText: String) {
        val current = _settings.value
        if (!IntroRules.shouldRememberWithoutShowing(
                currentText,
                current.seenIntroText,
                current.introSeen,
            )
        ) {
            return
        }
        setIntroSeen(currentText)
    }

    fun noteRecentTag(tagId: Long) = update { current ->
        val next = (listOf(tagId) + current.recentTagIds.filter { it != tagId }).take(12)
        current.copy(recentTagIds = next)
    }

    fun noteRecentAlbum(name: String) = update { current ->
        current.copy(recentAlbumNames = com.pasa.musicplayer.domain.HomeFeed.rememberName(current.recentAlbumNames, name))
    }

    fun noteRecentArtist(name: String) = update { current ->
        current.copy(recentArtistNames = com.pasa.musicplayer.domain.HomeFeed.rememberName(current.recentArtistNames, name))
    }

    fun addLibraryActions(
        tagsCreated: Int = 0,
        tagsAssigned: Int = 0,
        tagsRemoved: Int = 0,
        queuesCreated: Int = 0,
        queuesDeleted: Int = 0,
        stationsCreated: Int = 0,
    ) = update { current ->
        val next = current.copy(
            tagsCreated = com.pasa.musicplayer.domain.LibraryActionStats.plus(current.tagsCreated, tagsCreated),
            tagsAssigned = com.pasa.musicplayer.domain.LibraryActionStats.plus(current.tagsAssigned, tagsAssigned),
            tagsRemoved = com.pasa.musicplayer.domain.LibraryActionStats.plus(current.tagsRemoved, tagsRemoved),
            queuesCreated = com.pasa.musicplayer.domain.LibraryActionStats.plus(current.queuesCreated, queuesCreated),
            queuesDeleted = com.pasa.musicplayer.domain.LibraryActionStats.plus(current.queuesDeleted, queuesDeleted),
            stationsCreated = com.pasa.musicplayer.domain.LibraryActionStats.plus(current.stationsCreated, stationsCreated),
        )
        next.applyBackupReminder(BackupReminder.afterActions(next.backupReminderCounters()))
    }

    fun setBackupReminderEnabled(enabled: Boolean) = updateUser(SettingsProfiles.BACKUP) {
        it.copy(backupReminderEnabled = enabled)
    }

    fun setBackupReminderTagsCreated(enabled: Boolean) = updateUser(SettingsProfiles.BACKUP_CREATED) {
        it.copy(backupReminderTagsCreated = enabled)
    }

    fun setBackupReminderTagsAssigned(enabled: Boolean) = updateUser(SettingsProfiles.BACKUP_ASSIGNED) {
        it.copy(backupReminderTagsAssigned = enabled)
    }

    fun setBackupReminderTagsRemoved(enabled: Boolean) = updateUser(SettingsProfiles.BACKUP_REMOVED) {
        it.copy(backupReminderTagsRemoved = enabled)
    }

    fun setBackupReminderQueuesCreated(enabled: Boolean) = updateUser(SettingsProfiles.BACKUP_QUEUES) {
        it.copy(backupReminderQueuesCreated = enabled)
    }

    fun setBackupReminderQueuesDeleted(enabled: Boolean) = updateUser(SettingsProfiles.BACKUP_DELETED) {
        it.copy(backupReminderQueuesDeleted = enabled)
    }

    fun acknowledgeBackupReminder() = update { current ->
        current.applyBackupReminder(BackupReminder.acknowledge(current.backupReminderCounters()))
    }

    private fun AppSettings.backupReminderCounters() = BackupReminderCounters(
        enabled = backupReminderEnabled,
        tagsCreatedEnabled = backupReminderTagsCreated,
        tagsAssignedEnabled = backupReminderTagsAssigned,
        tagsRemovedEnabled = backupReminderTagsRemoved,
        queuesCreatedEnabled = backupReminderQueuesCreated,
        queuesDeletedEnabled = backupReminderQueuesDeleted,
        pending = backupReminderPending,
        tagsCreated = tagsCreated,
        tagsAssigned = tagsAssigned,
        tagsRemoved = tagsRemoved,
        queuesCreated = queuesCreated,
        queuesDeleted = queuesDeleted,
        checkpointTagsCreated = backupCheckpointTagsCreated,
        checkpointTagsAssigned = backupCheckpointTagsAssigned,
        checkpointTagsRemoved = backupCheckpointTagsRemoved,
        checkpointQueuesCreated = backupCheckpointQueuesCreated,
        checkpointQueuesDeleted = backupCheckpointQueuesDeleted,
    )

    private fun AppSettings.applyBackupReminder(reminder: BackupReminderCounters) = copy(
        backupReminderPending = reminder.pending,
        backupCheckpointTagsCreated = reminder.checkpointTagsCreated,
        backupCheckpointTagsAssigned = reminder.checkpointTagsAssigned,
        backupCheckpointTagsRemoved = reminder.checkpointTagsRemoved,
        backupCheckpointQueuesCreated = reminder.checkpointQueuesCreated,
        backupCheckpointQueuesDeleted = reminder.checkpointQueuesDeleted,
    )

    fun setQueuePinned(queueId: Int, pinned: Boolean) = update { current ->
        val next = current.pinnedQueueIds.toMutableList()
        next.remove(queueId)
        if (pinned) next.add(0, queueId)
        current.copy(pinnedQueueIds = next)
    }

    fun pinBuiltInQueues(queueIds: List<Int>) = update { current ->
        if (current.builtInQueuesPinned) return@update current
        val next = (queueIds + current.pinnedQueueIds).distinct()
        current.copy(pinnedQueueIds = next, builtInQueuesPinned = true)
    }

    fun setStationPinned(stationId: Long, pinned: Boolean) = update { current ->
        val next = current.pinnedStationIds.toMutableList()
        next.remove(stationId)
        if (pinned) next.add(0, stationId)
        current.copy(pinnedStationIds = next)
    }

    fun pinBuiltInStations(stationIds: List<Long>) = update { current ->
        if (current.builtInStationsPinned) return@update current
        val next = (stationIds + current.pinnedStationIds).distinct()
        current.copy(pinnedStationIds = next, builtInStationsPinned = true)
    }

    fun setLastOpenedFolder(folder: String) = update {
        it.copy(lastOpenedFolder = com.pasa.musicplayer.domain.Folders.normalize(folder))
    }

    fun setTagPinned(tagId: Long, pinned: Boolean) = update { current ->
        val next = current.pinnedTagIds.toMutableList()
        next.remove(tagId)
        if (pinned) next.add(0, tagId)
        current.copy(pinnedTagIds = next)
    }

    fun setLastSeenVersion(version: String) = update { it.copy(lastSeenVersion = version) }

    fun rememberVersionIfFirstInstall(currentVersion: String, firstInstall: Boolean) {
        val current = _settings.value
        if (!ChangelogRules.shouldRememberWithoutShowing(
                currentVersion,
                current.lastSeenVersion,
                firstInstall,
            )
        ) {
            return
        }
        setLastSeenVersion(currentVersion)
    }

    fun setLastTab(tab: String) = update { it.copy(lastTab = tab) }

    fun setLastLeftAt(ms: Long) = update { it.copy(lastLeftAtMs = ms) }

    fun setShuffleEnabled(enabled: Boolean) = update { it.copy(shuffleEnabled = enabled) }

    fun setRepeatMode(mode: Int) = update { it.copy(repeatMode = mode) }

    fun setPlaybackSpeed(speed: Float) = update {
        it.copy(playbackSpeed = com.pasa.musicplayer.domain.PlaybackSpeeds.normalize(speed))
    }

    fun setSongGapMs(ms: Long) = updateUser(SettingsProfiles.GAP) { it.copy(songGapMs = SongGap.normalize(ms)) }

    fun setShowUnavailableSongs(enabled: Boolean) = updateUser(SettingsProfiles.UNAVAILABLE) {
        it.copy(showUnavailableSongs = enabled)
    }

    fun setSearchSort(key: String, ascending: Boolean) = update {
        it.copy(searchSortKey = key, searchSortAscending = ascending)
    }

    fun setSkipSilence(enabled: Boolean) = updateUser(SettingsProfiles.SILENCE) { it.copy(skipSilence = enabled) }

    fun setShowRemainingTime(enabled: Boolean) = update { it.copy(showRemainingTime = enabled) }

    fun setNormalizeVolume(enabled: Boolean) = updateUser(SettingsProfiles.NORMALIZE) {
        it.copy(normalizeVolume = enabled)
    }

    fun setGenerateSoundCover(enabled: Boolean) = updateUser(SettingsProfiles.SOUND_COVER) {
        it.copy(generateSoundCover = enabled)
    }

    fun setRecentQueueLimit(limit: Int) = updateUser(SettingsProfiles.RECENT) {
        it.copy(recentQueueLimit = RecentQueueLimit.normalize(limit))
    }

    fun setSavedSearch(filter: SongFilter) = update {
        it.copy(
            savedTitleQuery = filter.titleQuery,
            savedMinDurationMs = filter.minDurationMs ?: -1L,
            savedMaxDurationMs = filter.maxDurationMs ?: -1L,
            savedMinUserTagCount = filter.minUserTagCount ?: -1,
            savedMaxUserTagCount = filter.maxUserTagCount ?: -1,
            savedMinRating = filter.minRating ?: -1,
            savedMaxRating = filter.maxRating ?: -1,
            savedMatchAnyRequiredTag = filter.matchAnyRequiredTag,
            savedRequiredTagIds = filter.requiredTagIds,
            savedExcludedTagIds = filter.excludedTagIds,
        )
    }

    fun setLibraryFolderIncluded(folder: String, included: Boolean) = update { current ->
        val path = com.pasa.musicplayer.domain.Folders.normalize(folder)
        if (path.isEmpty()) return@update current
        val next = current.excludedLibraryFolders.toMutableSet()
        if (included) next.remove(path) else next.add(path)
        current.copy(excludedLibraryFolders = next)
    }

    fun resetSettingsTabToDefaults() = update { it.resetSettingsTabToDefaults() }

    fun setStartTabMode(mode: String) = updateUser(SettingsProfiles.START_TAB) {
        it.copy(startTabMode = com.pasa.musicplayer.domain.StartTabMode.normalize(mode))
    }

    fun setHomeSectionVisible(id: String, visible: Boolean) = updateUser(SettingsProfiles.HOME) { current ->
        val next = current.hiddenHomeSections.toMutableSet()
        if (visible) next.remove(id) else next.add(id)
        current.copy(hiddenHomeSections = com.pasa.musicplayer.domain.HomeSections.decode(next.joinToString(",")))
    }

    fun setMarqueeEnabled(enabled: Boolean) = updateUser(SettingsProfiles.MARQUEE) { it.copy(marqueeEnabled = enabled) }

    fun setMarqueeSpeed(speed: String) = updateUser(SettingsProfiles.MARQUEE_SPEED) {
        it.copy(marqueeSpeed = com.pasa.musicplayer.domain.MarqueeSpeed.normalize(speed))
    }

    fun setListFontSize(size: String) = updateUser(SettingsProfiles.FONT) {
        it.copy(listFontSize = com.pasa.musicplayer.domain.ListFontSize.normalize(size))
    }

    fun setShowSongPathInLists(enabled: Boolean) = updateUser(SettingsProfiles.PATH) {
        it.copy(showSongPathInLists = enabled)
    }

    fun setShowAlbumInOtherLists(enabled: Boolean) = updateUser(SettingsProfiles.ALBUM_OTHER) {
        it.copy(showAlbumInOtherLists = enabled)
    }

    fun setGuessArtistFromTitle(enabled: Boolean) = updateUser(SettingsProfiles.GUESS) {
        it.copy(guessArtistFromTitle = enabled)
    }

    fun setShowMiniPlayerCover(enabled: Boolean) = updateUser(SettingsProfiles.MINI_COVER) {
        it.copy(showMiniPlayerCover = enabled)
    }

    fun setPauseOnWiredDisconnect(enabled: Boolean) = updateUser(SettingsProfiles.PAUSE_WIRED) {
        it.copy(pauseOnWiredDisconnect = enabled)
    }

    fun setPauseOnBluetoothDisconnect(enabled: Boolean) = updateUser(SettingsProfiles.PAUSE_BLUETOOTH) {
        it.copy(pauseOnBluetoothDisconnect = enabled)
    }

    fun setResumeOnOutputReconnect(enabled: Boolean) = updateUser(SettingsProfiles.RESUME) {
        it.copy(resumeOnOutputReconnect = enabled)
    }

    fun setResumePlaybackOnStart(enabled: Boolean) = updateUser(SettingsProfiles.RESUME_ON_START) {
        it.copy(resumePlaybackOnStart = enabled)
    }

    fun setRecentMinListenSec(seconds: Int) = updateUser(SettingsProfiles.RECENT_MIN) {
        it.copy(recentMinListenSec = com.pasa.musicplayer.domain.RecentListen.normalize(seconds))
    }

    fun setPlayOnBluetoothConnect(enabled: Boolean) = updateUser(SettingsProfiles.PLAY_BLUETOOTH) {
        it.copy(playOnBluetoothConnect = enabled)
    }

    fun restoreSetting(key: String) = update { current ->
        if (key == "excludedLibraryFolders") {
            current.copy(excludedLibraryFolders = emptySet())
        } else {
            val overrides = current.userSettingKeys - key
            SettingsProfiles.resolve(
                stored = current.copy(userSettingKeys = overrides),
                overrides = overrides,
            )
        }
    }

    fun setConfirmQueueShuffle(enabled: Boolean) = updateUser(SettingsProfiles.CONFIRM_SHUFFLE) {
        it.copy(confirmQueueShuffle = enabled)
    }

    fun setHighlightMiniPlayerOnSongChange(enabled: Boolean) = updateUser(SettingsProfiles.HIGHLIGHT) {
        it.copy(highlightMiniPlayerOnSongChange = enabled)
    }

    fun setMiniPreviousRestartMs(ms: Long) = updateUser(SettingsProfiles.MINI_PREVIOUS) {
        it.copy(
            miniPreviousRestartMs = com.pasa.musicplayer.domain.PreviousRestart.normalize(
                ms,
                com.pasa.musicplayer.domain.PreviousRestart.MINI_DEFAULT_MS,
            ),
        )
    }

    fun setPlayerPreviousRestartMs(ms: Long) = updateUser(SettingsProfiles.PLAYER_PREVIOUS) {
        it.copy(
            playerPreviousRestartMs = com.pasa.musicplayer.domain.PreviousRestart.normalize(
                ms,
                com.pasa.musicplayer.domain.PreviousRestart.PLAYER_DEFAULT_MS,
            ),
        )
    }

    fun setFilterOpenGroups(open: Set<String>) = update {
        it.copy(filterOpenGroups = com.pasa.musicplayer.domain.FilterPanelGroups.encode(open))
    }

    fun setFilterUserTagSort(byCount: Boolean, ascending: Boolean) = update {
        it.copy(filterUserTagSortByCount = byCount, filterUserTagSortAscending = ascending)
    }

    fun setMinLibraryDurationSec(seconds: Int) = updateUser(SettingsProfiles.MIN_DURATION) {
        it.copy(minLibraryDurationSec = com.pasa.musicplayer.domain.LibraryMinDuration.normalize(seconds))
    }

    fun setShowOriginalTitles(enabled: Boolean) = updateUser(SettingsProfiles.ORIGINAL_TITLES) {
        it.copy(showOriginalTitles = enabled)
    }

    fun setAudioFocusMode(mode: String) = updateUser(SettingsProfiles.FOCUS) {
        it.copy(audioFocusMode = com.pasa.musicplayer.domain.AudioFocusMode.normalize(mode))
    }

    fun setShowMiniRemainingTime(enabled: Boolean) = updateUser(SettingsProfiles.MINI_REMAINING) {
        it.copy(showMiniRemainingTime = enabled)
    }

    fun setShowMiniNextSong(enabled: Boolean) = updateUser(SettingsProfiles.MINI_NEXT) {
        it.copy(showMiniNextSong = enabled)
    }

    fun setSplitMiniPlayerDetails(enabled: Boolean) = updateUser(SettingsProfiles.MINI_SPLIT) {
        it.copy(splitMiniPlayerDetails = enabled)
    }

    fun setVolumeKeysSkipWhenScreenOff(enabled: Boolean) = updateUser(SettingsProfiles.VOLUME_SKIP) {
        it.copy(volumeKeysSkipWhenScreenOff = enabled)
    }

    fun setHomeIdleMinutes(minutes: Int) = updateUser(SettingsProfiles.HOME_IDLE) {
        it.copy(homeIdleMinutes = com.pasa.musicplayer.domain.HomeIdle.normalize(minutes))
    }

    fun setTabVisible(route: String, visible: Boolean) {
        if (!com.pasa.musicplayer.domain.HiddenTabs.canHide(route)) return
        updateUser(SettingsProfiles.HIDDEN_TABS) { current ->
            val next = current.hiddenTabs.toMutableSet()
            if (visible) next.remove(route) else next.add(route)
            current.copy(hiddenTabs = com.pasa.musicplayer.domain.HiddenTabs.decode(next.joinToString(",")))
        }
    }

    fun setShowListRemainingTime(enabled: Boolean) = updateUser(SettingsProfiles.LIST_REMAINING) {
        it.copy(showListRemainingTime = enabled)
    }

    fun setShowSongDetails(enabled: Boolean) = updateUser(SettingsProfiles.DETAILS) {
        it.copy(showSongDetails = enabled)
    }

    fun setHapticFeedback(enabled: Boolean) = updateUser(SettingsProfiles.HAPTIC) {
        it.copy(hapticFeedback = enabled)
    }

    fun setShowSoundCoverInMiniPlayer(enabled: Boolean) = updateUser(SettingsProfiles.MINI_SOUND_COVER) {
        it.copy(showSoundCoverInMiniPlayer = enabled)
    }

    fun setPauseOnBackground(enabled: Boolean) = updateUser(SettingsProfiles.PAUSE_BACKGROUND) {
        it.copy(pauseOnBackground = enabled)
    }

    fun setCyclicBottomTabs(enabled: Boolean) = updateUser(SettingsProfiles.CYCLIC_TABS) {
        it.copy(cyclicBottomTabs = enabled)
    }

    fun setTimerSignalVolume(volume: String) = update {
        it.copy(timerSignalVolume = com.pasa.musicplayer.domain.TimerSignalVolume.normalize(volume))
    }

    fun replayIntro() = update { it.copy(introSeen = false, seenIntroText = "") }

    fun setSetupSeen(seen: Boolean = true) = update { it.copy(setupSeen = seen) }

    fun applyTabSettings(from: AppSettings) = update { current ->
        val profileId = SettingsProfiles.normalize(from.settingsProfileId)
        val overrides = from.userSettingKeys
        SettingsProfiles.resolve(
            stored = current.copy(
                themeId = from.themeId,
                showTagsInLists = from.showTagsInLists,
                showDurationTagsInLists = from.showDurationTagsInLists,
                showRatingInLists = from.showRatingInLists,
                showAlbumInLists = from.showAlbumInLists,
                compactSongRows = from.compactSongRows,
                listCoverSize = from.listCoverSize,
                keepScreenMode = from.keepScreenMode,
                scanLibraryOnStart = from.scanLibraryOnStart,
                stopPlaybackOnClose = from.stopPlaybackOnClose,
                assignCreatedTagToOpenSong = from.assignCreatedTagToOpenSong,
                timerFadeMs = from.timerFadeMs,
                songFadeMs = from.songFadeMs,
                songFadeInMs = from.songFadeInMs,
                songGapMs = from.songGapMs,
                showUnavailableSongs = from.showUnavailableSongs,
                skipSilence = from.skipSilence,
                excludedLibraryFolders = from.excludedLibraryFolders,
                normalizeVolume = from.normalizeVolume,
                generateSoundCover = from.generateSoundCover,
                recentQueueLimit = from.recentQueueLimit,
                crossfadeEnabled = from.crossfadeEnabled,
                crossfadeMs = from.crossfadeMs,
                backupReminderEnabled = from.backupReminderEnabled,
                backupReminderTagsCreated = from.backupReminderTagsCreated,
                backupReminderTagsAssigned = from.backupReminderTagsAssigned,
                backupReminderTagsRemoved = from.backupReminderTagsRemoved,
                backupReminderQueuesCreated = from.backupReminderQueuesCreated,
                backupReminderQueuesDeleted = from.backupReminderQueuesDeleted,
                startTabMode = from.startTabMode,
                hiddenHomeSections = from.hiddenHomeSections,
                marqueeEnabled = from.marqueeEnabled,
                marqueeSpeed = from.marqueeSpeed,
                listFontSize = from.listFontSize,
                showSongPathInLists = from.showSongPathInLists,
                showAlbumInOtherLists = from.showAlbumInOtherLists,
                guessArtistFromTitle = from.guessArtistFromTitle,
                showMiniPlayerCover = from.showMiniPlayerCover,
                pauseOnWiredDisconnect = from.pauseOnWiredDisconnect,
                pauseOnBluetoothDisconnect = from.pauseOnBluetoothDisconnect,
                resumeOnOutputReconnect = from.resumeOnOutputReconnect,
                resumePlaybackOnStart = from.resumePlaybackOnStart,
                recentMinListenSec = from.recentMinListenSec,
                playOnBluetoothConnect = from.playOnBluetoothConnect,
                confirmQueueShuffle = from.confirmQueueShuffle,
                highlightMiniPlayerOnSongChange = from.highlightMiniPlayerOnSongChange,
                miniPreviousRestartMs = from.miniPreviousRestartMs,
                playerPreviousRestartMs = from.playerPreviousRestartMs,
                minLibraryDurationSec = from.minLibraryDurationSec,
                showOriginalTitles = from.showOriginalTitles,
                audioFocusMode = from.audioFocusMode,
                showMiniRemainingTime = from.showMiniRemainingTime,
                showMiniNextSong = from.showMiniNextSong,
                splitMiniPlayerDetails = from.splitMiniPlayerDetails,
                volumeKeysSkipWhenScreenOff = from.volumeKeysSkipWhenScreenOff,
                homeIdleMinutes = from.homeIdleMinutes,
                hiddenTabs = from.hiddenTabs,
                showListRemainingTime = from.showListRemainingTime,
                showSongDetails = from.showSongDetails,
                hapticFeedback = from.hapticFeedback,
                showSoundCoverInMiniPlayer = from.showSoundCoverInMiniPlayer,
                pauseOnBackground = from.pauseOnBackground,
                cyclicBottomTabs = from.cyclicBottomTabs,
                settingsProfileId = profileId,
                userSettingKeys = overrides,
            ),
            profileId = profileId,
            overrides = overrides,
        )
    }

    fun clearListenStats() {
        prefs.edit().putString(KEY_LISTENS, "").apply()
        _listenRecords.value = emptyList()
    }

    private fun updateUser(key: String, transform: (AppSettings) -> AppSettings) = update { current ->
        transform(current).copy(userSettingKeys = current.userSettingKeys + key)
    }

    private fun update(transform: (AppSettings) -> AppSettings) {
        val next = transform(_settings.value)
        prefs.edit()
            .putString(KEY_THEME, next.themeId)
            .putBoolean(KEY_TAGS, next.showTagsInLists)
            .putBoolean(KEY_DURATION_TAGS, next.showDurationTagsInLists)
            .putBoolean(KEY_RATING_TAGS, next.showRatingInLists)
            .putBoolean(KEY_ALBUM, next.showAlbumInLists)
            .putBoolean(KEY_COMPACT, next.compactSongRows)
            .putString(KEY_COVER_SIZE, next.listCoverSize)
            .putString(KEY_SCREEN_MODE, next.keepScreenMode)
            .putBoolean(KEY_SCAN, next.scanLibraryOnStart)
            .putBoolean(KEY_STOP_ON_CLOSE, next.stopPlaybackOnClose)
            .putBoolean(KEY_ASSIGN_CREATED_TAG, next.assignCreatedTagToOpenSong)
            .putString(KEY_TIMER_SIGNAL, next.timerSignal.id)
            .putString(KEY_TIMER_SIGNAL_CHOICE, next.timerSignalChoice.id)
            .putLong(KEY_TIMER_FADE, next.timerFadeMs)
            .putLong(KEY_SONG_FADE, next.songFadeMs)
            .putLong(KEY_SONG_FADE_IN, next.songFadeInMs)
            .putString(KEY_PINNED_TAGS, next.pinnedTagIds.joinToString(","))
            .putString(KEY_SEEN_VERSION, next.lastSeenVersion)
            .putString(KEY_LAST_TAB, next.lastTab)
            .putLong(KEY_LAST_LEFT, next.lastLeftAtMs)
            .putBoolean(KEY_SHUFFLE, next.shuffleEnabled)
            .putInt(KEY_REPEAT, next.repeatMode)
            .putFloat(KEY_SPEED, next.playbackSpeed)
            .putLong(KEY_GAP, next.songGapMs)
            .putBoolean(KEY_SHOW_UNAVAILABLE, next.showUnavailableSongs)
            .putString(KEY_SEARCH_SORT, next.searchSortKey)
            .putBoolean(KEY_SEARCH_SORT_ASC, next.searchSortAscending)
            .putBoolean(KEY_SKIP_SILENCE, next.skipSilence)
            .putStringSet(KEY_EXCLUDED_FOLDERS, next.excludedLibraryFolders)
            .putBoolean(KEY_REMAINING_TIME, next.showRemainingTime)
            .putBoolean(KEY_NORMALIZE, next.normalizeVolume)
            .putBoolean(KEY_SOUND_COVER, next.generateSoundCover)
            .putInt(KEY_RECENT_LIMIT, next.recentQueueLimit)
            .putString(KEY_SEARCH_TITLE, next.savedTitleQuery)
            .putLong(KEY_SEARCH_MIN, next.savedMinDurationMs)
            .putLong(KEY_SEARCH_MAX, next.savedMaxDurationMs)
            .putInt(KEY_SEARCH_MIN_TAGS, next.savedMinUserTagCount)
            .putInt(KEY_SEARCH_MAX_TAGS, next.savedMaxUserTagCount)
            .putInt(KEY_SEARCH_MIN_RATING, next.savedMinRating)
            .putInt(KEY_SEARCH_MAX_RATING, next.savedMaxRating)
            .putBoolean(KEY_SEARCH_ANY_TAG, next.savedMatchAnyRequiredTag)
            .putString(KEY_PINNED_QUEUES, next.pinnedQueueIds.joinToString(","))
            .putBoolean(KEY_BUILT_IN_QUEUES_PINNED, next.builtInQueuesPinned)
            .putString(KEY_PINNED_STATIONS, next.pinnedStationIds.joinToString(","))
            .putBoolean(KEY_BUILT_IN_STATIONS_PINNED, next.builtInStationsPinned)
            .putString(KEY_LAST_FOLDER, next.lastOpenedFolder)
            .putStringSet(KEY_SEARCH_REQUIRED, next.savedRequiredTagIds.map { it.toString() }.toSet())
            .putStringSet(KEY_SEARCH_EXCLUDED, next.savedExcludedTagIds.map { it.toString() }.toSet())
            .putBoolean(KEY_CROSSFADE, next.crossfadeEnabled)
            .putLong(KEY_CROSSFADE_MS, next.crossfadeMs)
            .putBoolean(KEY_INTRO_SEEN, next.introSeen)
            .putString(KEY_SEEN_INTRO_TEXT, next.seenIntroText)
            .putString(KEY_RECENT_TAGS, next.recentTagIds.joinToString(","))
            .putString(KEY_RECENT_ALBUMS, com.pasa.musicplayer.domain.HomeFeed.encodeNames(next.recentAlbumNames))
            .putString(KEY_RECENT_ARTISTS, com.pasa.musicplayer.domain.HomeFeed.encodeNames(next.recentArtistNames))
            .putInt(KEY_TAGS_CREATED, next.tagsCreated)
            .putInt(KEY_TAGS_ASSIGNED, next.tagsAssigned)
            .putInt(KEY_TAGS_REMOVED, next.tagsRemoved)
            .putInt(KEY_QUEUES_CREATED, next.queuesCreated)
            .putInt(KEY_QUEUES_DELETED, next.queuesDeleted)
            .putInt(KEY_STATIONS_CREATED, next.stationsCreated)
            .putBoolean(KEY_BACKUP_REMINDER, next.backupReminderEnabled)
            .putBoolean(KEY_BACKUP_REMINDER_TAGS_CREATED, next.backupReminderTagsCreated)
            .putBoolean(KEY_BACKUP_REMINDER_TAGS_ASSIGNED, next.backupReminderTagsAssigned)
            .putBoolean(KEY_BACKUP_REMINDER_TAGS_REMOVED, next.backupReminderTagsRemoved)
            .putBoolean(KEY_BACKUP_REMINDER_QUEUES_CREATED, next.backupReminderQueuesCreated)
            .putBoolean(KEY_BACKUP_REMINDER_QUEUES_DELETED, next.backupReminderQueuesDeleted)
            .putBoolean(KEY_BACKUP_REMINDER_PENDING, next.backupReminderPending)
            .putInt(KEY_BACKUP_CHECKPOINT_TAGS_CREATED, next.backupCheckpointTagsCreated)
            .putInt(KEY_BACKUP_CHECKPOINT_TAGS_ASSIGNED, next.backupCheckpointTagsAssigned)
            .putInt(KEY_BACKUP_CHECKPOINT_TAGS_REMOVED, next.backupCheckpointTagsRemoved)
            .putInt(KEY_BACKUP_CHECKPOINT_QUEUES_CREATED, next.backupCheckpointQueuesCreated)
            .putInt(KEY_BACKUP_CHECKPOINT_QUEUES_DELETED, next.backupCheckpointQueuesDeleted)
            .putString(KEY_START_TAB, next.startTabMode)
            .putString(KEY_HIDDEN_HOME, com.pasa.musicplayer.domain.HomeSections.encode(next.hiddenHomeSections))
            .putBoolean(KEY_MARQUEE, next.marqueeEnabled)
            .putString(KEY_MARQUEE_SPEED, next.marqueeSpeed)
            .putString(KEY_LIST_FONT, next.listFontSize)
            .putBoolean(KEY_SONG_PATH, next.showSongPathInLists)
            .putBoolean(KEY_ALBUM_OTHER, next.showAlbumInOtherLists)
            .putBoolean(KEY_GUESS_ARTIST, next.guessArtistFromTitle)
            .putBoolean(KEY_MINI_COVER, next.showMiniPlayerCover)
            .putBoolean(KEY_PAUSE_WIRED, next.pauseOnWiredDisconnect)
            .putBoolean(KEY_PAUSE_BLUETOOTH, next.pauseOnBluetoothDisconnect)
            .putBoolean(KEY_RESUME_RECONNECT, next.resumeOnOutputReconnect)
            .putBoolean(KEY_RESUME_ON_START, next.resumePlaybackOnStart)
            .putInt(KEY_RECENT_MIN, next.recentMinListenSec)
            .putBoolean(KEY_PLAY_BLUETOOTH, next.playOnBluetoothConnect)
            .putBoolean(KEY_CONFIRM_SHUFFLE, next.confirmQueueShuffle)
            .putBoolean(KEY_MINI_HIGHLIGHT, next.highlightMiniPlayerOnSongChange)
            .putLong(KEY_MINI_PREVIOUS, next.miniPreviousRestartMs)
            .putLong(KEY_PLAYER_PREVIOUS, next.playerPreviousRestartMs)
            .putString(KEY_FILTER_OPEN_GROUPS, next.filterOpenGroups)
            .putBoolean(KEY_FILTER_USER_TAG_SORT_COUNT, next.filterUserTagSortByCount)
            .putBoolean(KEY_FILTER_USER_TAG_SORT_ASC, next.filterUserTagSortAscending)
            .putInt(KEY_MIN_LIBRARY_DURATION, next.minLibraryDurationSec)
            .putBoolean(KEY_ORIGINAL_TITLES, next.showOriginalTitles)
            .putString(KEY_AUDIO_FOCUS, next.audioFocusMode)
            .putBoolean(KEY_MINI_REMAINING, next.showMiniRemainingTime)
            .putBoolean(KEY_MINI_NEXT, next.showMiniNextSong)
            .putBoolean(KEY_MINI_SPLIT, next.splitMiniPlayerDetails)
            .putBoolean(KEY_VOLUME_SKIP, next.volumeKeysSkipWhenScreenOff)
            .putInt(KEY_HOME_IDLE, next.homeIdleMinutes)
            .putString(KEY_HIDDEN_TABS, com.pasa.musicplayer.domain.HiddenTabs.encode(next.hiddenTabs))
            .putBoolean(KEY_LIST_REMAINING, next.showListRemainingTime)
            .putBoolean(KEY_SONG_DETAILS, next.showSongDetails)
            .putBoolean(KEY_HAPTIC, next.hapticFeedback)
            .putBoolean(KEY_MINI_SOUND_COVER, next.showSoundCoverInMiniPlayer)
            .putBoolean(KEY_PAUSE_BACKGROUND, next.pauseOnBackground)
            .putBoolean(KEY_CYCLIC_TABS, next.cyclicBottomTabs)
            .putString(KEY_TIMER_SIGNAL_VOLUME, next.timerSignalVolume)
            .putBoolean(KEY_SETUP_SEEN, next.setupSeen)
            .putString(KEY_PROFILE, SettingsProfiles.normalize(next.settingsProfileId))
            .putString(KEY_OVERRIDES, SettingsProfiles.encodeOverrides(next.userSettingKeys))
            .apply()
        _settings.update { next }
        observers.forEach { it(next) }
    }

    private fun read(): AppSettings {
        val stored = readStored()
        val profileId = if (prefs.contains(KEY_PROFILE)) {
            SettingsProfiles.normalize(prefs.getString(KEY_PROFILE, SettingsProfiles.DEFAULT))
        } else {
            SettingsProfiles.DEFAULT
        }
        val overrides = when {
            prefs.contains(KEY_OVERRIDES) -> SettingsProfiles.decodeOverrides(prefs.getString(KEY_OVERRIDES, ""))
            prefs.contains(KEY_PROFILE) -> emptySet()
            prefs.all.isNotEmpty() -> SettingsProfiles.PROFILE_KEYS
            else -> emptySet()
        }
        return SettingsProfiles.resolve(stored, profileId, overrides)
    }

    private fun readStored(): AppSettings = AppSettings(
        themeId = prefs.getString(KEY_THEME, AppSettings.DEFAULT_THEME) ?: AppSettings.DEFAULT_THEME,
        showTagsInLists = prefs.getBoolean(KEY_TAGS, true),
        showDurationTagsInLists = prefs.getBoolean(KEY_DURATION_TAGS, false),
        showRatingInLists = prefs.getBoolean(KEY_RATING_TAGS, true),
        showAlbumInLists = prefs.getBoolean(KEY_ALBUM, true),
        compactSongRows = prefs.getBoolean(KEY_COMPACT, false),
        listCoverSize = ListCoverSize.normalize(prefs.getString(KEY_COVER_SIZE, ListCoverSize.HIDDEN)),
        keepScreenMode = prefs.getString(KEY_SCREEN_MODE, null)?.let {
            com.pasa.musicplayer.domain.KeepScreenMode.normalize(it)
        } ?: com.pasa.musicplayer.domain.KeepScreenMode.fromLegacy(prefs.getBoolean(KEY_SCREEN, false)),
        scanLibraryOnStart = prefs.getBoolean(KEY_SCAN, true),
        stopPlaybackOnClose = prefs.getBoolean(KEY_STOP_ON_CLOSE, false),
        assignCreatedTagToOpenSong = prefs.getBoolean(KEY_ASSIGN_CREATED_TAG, true),
        timerSignal = TimerSignal.fromId(prefs.getString(KEY_TIMER_SIGNAL, TimerSignal.NONE.id)),
        timerSignalChoice = TimerSignal.choice(
            TimerSignal.fromId(
                prefs.getString(KEY_TIMER_SIGNAL_CHOICE, null)
                    ?: prefs.getString(KEY_TIMER_SIGNAL, TimerSignal.DEFAULT_CHOICE.id),
            ),
        ),
        timerFadeMs = SleepTimer.normalizeFadeMs(prefs.getLong(KEY_TIMER_FADE, SleepTimer.DEFAULT_FADE_MS)),
        songFadeMs = SleepTimer.normalizeFadeMs(prefs.getLong(KEY_SONG_FADE, SongEndFade.DEFAULT_MS)),
        songFadeInMs = SleepTimer.normalizeFadeMs(
            prefs.getLong(KEY_SONG_FADE_IN, com.pasa.musicplayer.domain.SongStartFade.DEFAULT_MS),
        ),
        pinnedTagIds = prefs.getString(KEY_PINNED_TAGS, "").orEmpty()
            .split(',')
            .mapNotNull { it.toLongOrNull() },
        lastSeenVersion = prefs.getString(KEY_SEEN_VERSION, "").orEmpty(),
        lastTab = prefs.getString(KEY_LAST_TAB, "library").orEmpty().ifBlank { "library" },
        lastLeftAtMs = prefs.getLong(KEY_LAST_LEFT, 0L),
        shuffleEnabled = prefs.getBoolean(KEY_SHUFFLE, false),
        repeatMode = prefs.getInt(KEY_REPEAT, 0).coerceIn(0, 2),
        playbackSpeed = com.pasa.musicplayer.domain.PlaybackSpeeds.normalize(prefs.getFloat(KEY_SPEED, 1f)),
        songGapMs = SongGap.normalize(prefs.getLong(KEY_GAP, 0L)),
        showUnavailableSongs = prefs.getBoolean(KEY_SHOW_UNAVAILABLE, true),
        searchSortKey = prefs.getString(KEY_SEARCH_SORT, "").orEmpty(),
        searchSortAscending = prefs.getBoolean(KEY_SEARCH_SORT_ASC, true),
        skipSilence = prefs.getBoolean(KEY_SKIP_SILENCE, false),
        excludedLibraryFolders = prefs.getStringSet(KEY_EXCLUDED_FOLDERS, emptySet()).orEmpty()
            .map { com.pasa.musicplayer.domain.Folders.normalize(it) }
            .filter { it.isNotEmpty() }
            .toSet(),
        showRemainingTime = prefs.getBoolean(KEY_REMAINING_TIME, false),
        normalizeVolume = prefs.getBoolean(KEY_NORMALIZE, false),
        generateSoundCover = prefs.getBoolean(KEY_SOUND_COVER, false),
        recentQueueLimit = RecentQueueLimit.normalize(prefs.getInt(KEY_RECENT_LIMIT, RecentQueueLimit.DEFAULT)),
        savedTitleQuery = prefs.getString(KEY_SEARCH_TITLE, "").orEmpty(),
        savedMinDurationMs = prefs.getLong(KEY_SEARCH_MIN, -1L),
        savedMaxDurationMs = prefs.getLong(KEY_SEARCH_MAX, -1L),
        savedMinUserTagCount = prefs.getInt(KEY_SEARCH_MIN_TAGS, -1),
        savedMaxUserTagCount = prefs.getInt(KEY_SEARCH_MAX_TAGS, -1),
        savedMinRating = prefs.getInt(KEY_SEARCH_MIN_RATING, -1),
        savedMaxRating = prefs.getInt(KEY_SEARCH_MAX_RATING, -1),
        savedMatchAnyRequiredTag = prefs.getBoolean(KEY_SEARCH_ANY_TAG, false),
        pinnedQueueIds = prefs.getString(KEY_PINNED_QUEUES, "").orEmpty()
            .split(',')
            .mapNotNull { it.toIntOrNull() },
        builtInQueuesPinned = prefs.getBoolean(KEY_BUILT_IN_QUEUES_PINNED, false),
        pinnedStationIds = prefs.getString(KEY_PINNED_STATIONS, "").orEmpty()
            .split(',')
            .mapNotNull { it.toLongOrNull() },
        builtInStationsPinned = prefs.getBoolean(KEY_BUILT_IN_STATIONS_PINNED, false),
        lastOpenedFolder = com.pasa.musicplayer.domain.Folders.normalize(
            prefs.getString(KEY_LAST_FOLDER, "").orEmpty(),
        ),
        savedRequiredTagIds = longSet(prefs.getStringSet(KEY_SEARCH_REQUIRED, emptySet())),
        savedExcludedTagIds = longSet(prefs.getStringSet(KEY_SEARCH_EXCLUDED, emptySet())),
        crossfadeEnabled = prefs.getBoolean(KEY_CROSSFADE, false),
        crossfadeMs = SleepTimer.normalizeFadeMs(
            prefs.getLong(KEY_CROSSFADE_MS, com.pasa.musicplayer.domain.SongCrossfade.DEFAULT_MS),
        ),
        introSeen = prefs.getBoolean(KEY_INTRO_SEEN, false),
        seenIntroText = prefs.getString(KEY_SEEN_INTRO_TEXT, "").orEmpty(),
        recentTagIds = prefs.getString(KEY_RECENT_TAGS, "").orEmpty()
            .split(',')
            .mapNotNull { it.toLongOrNull() },
        recentAlbumNames = com.pasa.musicplayer.domain.HomeFeed.decodeNames(
            prefs.getString(KEY_RECENT_ALBUMS, "").orEmpty(),
        ),
        recentArtistNames = com.pasa.musicplayer.domain.HomeFeed.decodeNames(
            prefs.getString(KEY_RECENT_ARTISTS, "").orEmpty(),
        ),
        tagsCreated = prefs.getInt(KEY_TAGS_CREATED, 0).coerceAtLeast(0),
        tagsAssigned = prefs.getInt(KEY_TAGS_ASSIGNED, 0).coerceAtLeast(0),
        tagsRemoved = prefs.getInt(KEY_TAGS_REMOVED, 0).coerceAtLeast(0),
        queuesCreated = prefs.getInt(KEY_QUEUES_CREATED, 0).coerceAtLeast(0),
        queuesDeleted = prefs.getInt(KEY_QUEUES_DELETED, 0).coerceAtLeast(0),
        stationsCreated = prefs.getInt(KEY_STATIONS_CREATED, 0).coerceAtLeast(0),
        backupReminderEnabled = prefs.getBoolean(KEY_BACKUP_REMINDER, true),
        backupReminderTagsCreated = prefs.getBoolean(KEY_BACKUP_REMINDER_TAGS_CREATED, true),
        backupReminderTagsAssigned = prefs.getBoolean(KEY_BACKUP_REMINDER_TAGS_ASSIGNED, true),
        backupReminderTagsRemoved = prefs.getBoolean(KEY_BACKUP_REMINDER_TAGS_REMOVED, true),
        backupReminderQueuesCreated = prefs.getBoolean(KEY_BACKUP_REMINDER_QUEUES_CREATED, true),
        backupReminderQueuesDeleted = prefs.getBoolean(KEY_BACKUP_REMINDER_QUEUES_DELETED, true),
        backupReminderPending = prefs.getBoolean(KEY_BACKUP_REMINDER_PENDING, false),
        backupCheckpointTagsCreated = prefs.getInt(KEY_BACKUP_CHECKPOINT_TAGS_CREATED, 0).coerceAtLeast(0),
        backupCheckpointTagsAssigned = prefs.getInt(KEY_BACKUP_CHECKPOINT_TAGS_ASSIGNED, 0).coerceAtLeast(0),
        backupCheckpointTagsRemoved = prefs.getInt(KEY_BACKUP_CHECKPOINT_TAGS_REMOVED, 0).coerceAtLeast(0),
        backupCheckpointQueuesCreated = prefs.getInt(KEY_BACKUP_CHECKPOINT_QUEUES_CREATED, 0).coerceAtLeast(0),
        backupCheckpointQueuesDeleted = prefs.getInt(KEY_BACKUP_CHECKPOINT_QUEUES_DELETED, 0).coerceAtLeast(0),
        startTabMode = com.pasa.musicplayer.domain.StartTabMode.normalize(prefs.getString(KEY_START_TAB, com.pasa.musicplayer.domain.StartTabMode.LAST)),
        hiddenHomeSections = com.pasa.musicplayer.domain.HomeSections.decode(prefs.getString(KEY_HIDDEN_HOME, "")),
        marqueeEnabled = prefs.getBoolean(KEY_MARQUEE, true),
        marqueeSpeed = com.pasa.musicplayer.domain.MarqueeSpeed.normalize(prefs.getString(KEY_MARQUEE_SPEED, com.pasa.musicplayer.domain.MarqueeSpeed.DEFAULT)),
        listFontSize = com.pasa.musicplayer.domain.ListFontSize.normalize(prefs.getString(KEY_LIST_FONT, com.pasa.musicplayer.domain.ListFontSize.DEFAULT)),
        showSongPathInLists = prefs.getBoolean(KEY_SONG_PATH, false),
        showAlbumInOtherLists = prefs.getBoolean(KEY_ALBUM_OTHER, false),
        guessArtistFromTitle = prefs.getBoolean(KEY_GUESS_ARTIST, true),
        showMiniPlayerCover = prefs.getBoolean(KEY_MINI_COVER, false),
        pauseOnWiredDisconnect = prefs.getBoolean(KEY_PAUSE_WIRED, true),
        pauseOnBluetoothDisconnect = prefs.getBoolean(KEY_PAUSE_BLUETOOTH, true),
        resumeOnOutputReconnect = prefs.getBoolean(KEY_RESUME_RECONNECT, true),
        resumePlaybackOnStart = prefs.getBoolean(KEY_RESUME_ON_START, false),
        recentMinListenSec = com.pasa.musicplayer.domain.RecentListen.normalize(
            prefs.getInt(KEY_RECENT_MIN, com.pasa.musicplayer.domain.RecentListen.DEFAULT_SECONDS),
        ),
        playOnBluetoothConnect = prefs.getBoolean(KEY_PLAY_BLUETOOTH, false),
        confirmQueueShuffle = prefs.getBoolean(KEY_CONFIRM_SHUFFLE, false),
        highlightMiniPlayerOnSongChange = prefs.getBoolean(KEY_MINI_HIGHLIGHT, true),
        miniPreviousRestartMs = com.pasa.musicplayer.domain.PreviousRestart.normalize(
            prefs.getLong(KEY_MINI_PREVIOUS, com.pasa.musicplayer.domain.PreviousRestart.MINI_DEFAULT_MS),
            com.pasa.musicplayer.domain.PreviousRestart.MINI_DEFAULT_MS,
        ),
        playerPreviousRestartMs = com.pasa.musicplayer.domain.PreviousRestart.normalize(
            prefs.getLong(KEY_PLAYER_PREVIOUS, com.pasa.musicplayer.domain.PreviousRestart.PLAYER_DEFAULT_MS),
            com.pasa.musicplayer.domain.PreviousRestart.PLAYER_DEFAULT_MS,
        ),
        filterOpenGroups = prefs.getString(
            KEY_FILTER_OPEN_GROUPS,
            com.pasa.musicplayer.domain.FilterPanelGroups.DEFAULT,
        ) ?: com.pasa.musicplayer.domain.FilterPanelGroups.DEFAULT,
        filterUserTagSortByCount = prefs.getBoolean(KEY_FILTER_USER_TAG_SORT_COUNT, false),
        filterUserTagSortAscending = prefs.getBoolean(KEY_FILTER_USER_TAG_SORT_ASC, true),
        minLibraryDurationSec = com.pasa.musicplayer.domain.LibraryMinDuration.normalize(
            prefs.getInt(KEY_MIN_LIBRARY_DURATION, com.pasa.musicplayer.domain.LibraryMinDuration.DEFAULT_SECONDS),
        ),
        showOriginalTitles = prefs.getBoolean(KEY_ORIGINAL_TITLES, false),
        audioFocusMode = com.pasa.musicplayer.domain.AudioFocusMode.normalize(
            prefs.getString(KEY_AUDIO_FOCUS, com.pasa.musicplayer.domain.AudioFocusMode.DEFAULT),
        ),
        showMiniRemainingTime = prefs.getBoolean(KEY_MINI_REMAINING, false),
        showMiniNextSong = prefs.getBoolean(KEY_MINI_NEXT, false),
        splitMiniPlayerDetails = prefs.getBoolean(KEY_MINI_SPLIT, false),
        volumeKeysSkipWhenScreenOff = prefs.getBoolean(KEY_VOLUME_SKIP, false),
        homeIdleMinutes = com.pasa.musicplayer.domain.HomeIdle.normalize(
            prefs.getInt(KEY_HOME_IDLE, com.pasa.musicplayer.domain.HomeIdle.DEFAULT_MINUTES),
        ),
        hiddenTabs = com.pasa.musicplayer.domain.HiddenTabs.decode(prefs.getString(KEY_HIDDEN_TABS, "")),
        showListRemainingTime = prefs.getBoolean(KEY_LIST_REMAINING, false),
        showSongDetails = prefs.getBoolean(KEY_SONG_DETAILS, false),
        hapticFeedback = prefs.getBoolean(KEY_HAPTIC, false),
        showSoundCoverInMiniPlayer = prefs.getBoolean(KEY_MINI_SOUND_COVER, true),
        pauseOnBackground = prefs.getBoolean(KEY_PAUSE_BACKGROUND, false),
        cyclicBottomTabs = prefs.getBoolean(KEY_CYCLIC_TABS, true),
        timerSignalVolume = com.pasa.musicplayer.domain.TimerSignalVolume.normalize(
            prefs.getString(KEY_TIMER_SIGNAL_VOLUME, com.pasa.musicplayer.domain.TimerSignalVolume.DEFAULT),
        ),
        setupSeen = prefs.getBoolean(KEY_SETUP_SEEN, false),
        settingsProfileId = SettingsProfiles.normalize(prefs.getString(KEY_PROFILE, SettingsProfiles.DEFAULT)),
        userSettingKeys = SettingsProfiles.decodeOverrides(prefs.getString(KEY_OVERRIDES, "")),
    )

    private fun longSet(values: Set<String>?): Set<Long> =
        values.orEmpty().mapNotNull { it.toLongOrNull() }.toSet()

    private fun readListens(): List<ListenRecord> =
        ListenStats.prune(
            ListenStats.decode(prefs.getString(KEY_LISTENS, "").orEmpty()),
            System.currentTimeMillis(),
        )

    companion object {
        private const val PREFS = "pasa_settings"
        private const val KEY_THEME = "themeId"
        private const val KEY_TAGS = "showTagsInLists"
        private const val KEY_DURATION_TAGS = "showDurationTagsInLists"
        private const val KEY_RATING_TAGS = "showRatingInLists"
        private const val KEY_ALBUM = "showAlbumInLists"
        private const val KEY_COMPACT = "compactSongRows"
        private const val KEY_COVER_SIZE = "listCoverSize"
        private const val KEY_LISTENS = "listenRecords"
        private const val KEY_SCREEN = "keepScreenOnWhilePlaying"
        private const val KEY_SCREEN_MODE = "keepScreenMode"
        private const val KEY_SCAN = "scanLibraryOnStart"
        private const val KEY_STOP_ON_CLOSE = "stopPlaybackOnClose"
        private const val KEY_ASSIGN_CREATED_TAG = "assignCreatedTagToOpenSong"
        private const val KEY_TIMER_SIGNAL = "timerSignal"
        private const val KEY_TIMER_SIGNAL_CHOICE = "timerSignalChoice"
        private const val KEY_TIMER_FADE = "timerFadeMs"
        private const val KEY_SONG_FADE = "songFadeMs"
        private const val KEY_SONG_FADE_IN = "songFadeInMs"
        private const val KEY_PINNED_TAGS = "pinnedTagIds"
        private const val KEY_SEEN_VERSION = "lastSeenVersion"
        private const val KEY_LAST_TAB = "lastTab"
        private const val KEY_LAST_LEFT = "lastLeftAtMs"
        private const val KEY_SHUFFLE = "shuffleEnabled"
        private const val KEY_REPEAT = "repeatMode"
        private const val KEY_SPEED = "playbackSpeed"
        private const val KEY_GAP = "songGapMs"
        private const val KEY_SHOW_UNAVAILABLE = "showUnavailableSongs"
        private const val KEY_SEARCH_SORT = "searchSortKey"
        private const val KEY_SEARCH_SORT_ASC = "searchSortAscending"
        private const val KEY_SKIP_SILENCE = "skipSilence"
        private const val KEY_EXCLUDED_FOLDERS = "excludedLibraryFolders"
        private const val KEY_REMAINING_TIME = "showRemainingTime"
        private const val KEY_NORMALIZE = "normalizeVolume"
        private const val KEY_SOUND_COVER = "generateSoundCover"
        private const val KEY_RECENT_LIMIT = "recentQueueLimit"
        private const val KEY_SEARCH_TITLE = "savedTitleQuery"
        private const val KEY_SEARCH_MIN = "savedMinDurationMs"
        private const val KEY_SEARCH_MAX = "savedMaxDurationMs"
        private const val KEY_SEARCH_MIN_TAGS = "savedMinUserTagCount"
        private const val KEY_SEARCH_MAX_TAGS = "savedMaxUserTagCount"
        private const val KEY_SEARCH_MIN_RATING = "savedMinRating"
        private const val KEY_SEARCH_MAX_RATING = "savedMaxRating"
        private const val KEY_SEARCH_ANY_TAG = "savedMatchAnyRequiredTag"
        private const val KEY_PINNED_QUEUES = "pinnedQueueIds"
        private const val KEY_BUILT_IN_QUEUES_PINNED = "builtInQueuesPinned"
        private const val KEY_PINNED_STATIONS = "pinnedStationIds"
        private const val KEY_BUILT_IN_STATIONS_PINNED = "builtInStationsPinned"
        private const val KEY_LAST_FOLDER = "lastOpenedFolder"
        private const val KEY_SEARCH_REQUIRED = "savedRequiredTagIds"
        private const val KEY_SEARCH_EXCLUDED = "savedExcludedTagIds"
        private const val KEY_CROSSFADE = "crossfadeEnabled"
        private const val KEY_CROSSFADE_MS = "crossfadeMs"
        private const val KEY_INTRO_SEEN = "introSeen"
        private const val KEY_SEEN_INTRO_TEXT = "seenIntroText"
        private const val KEY_RECENT_TAGS = "recentTagIds"
        private const val KEY_RECENT_ALBUMS = "recentAlbumNames"
        private const val KEY_RECENT_ARTISTS = "recentArtistNames"
        private const val KEY_TAGS_CREATED = "tagsCreated"
        private const val KEY_TAGS_ASSIGNED = "tagsAssigned"
        private const val KEY_TAGS_REMOVED = "tagsRemoved"
        private const val KEY_QUEUES_CREATED = "queuesCreated"
        private const val KEY_QUEUES_DELETED = "queuesDeleted"
        private const val KEY_STATIONS_CREATED = "stationsCreated"
        private const val KEY_BACKUP_REMINDER = "backupReminderEnabled"
        private const val KEY_BACKUP_REMINDER_TAGS_CREATED = "backupReminderTagsCreated"
        private const val KEY_BACKUP_REMINDER_TAGS_ASSIGNED = "backupReminderTagsAssigned"
        private const val KEY_BACKUP_REMINDER_TAGS_REMOVED = "backupReminderTagsRemoved"
        private const val KEY_BACKUP_REMINDER_QUEUES_CREATED = "backupReminderQueuesCreated"
        private const val KEY_BACKUP_REMINDER_QUEUES_DELETED = "backupReminderQueuesDeleted"
        private const val KEY_BACKUP_REMINDER_PENDING = "backupReminderPending"
        private const val KEY_BACKUP_CHECKPOINT_TAGS_CREATED = "backupCheckpointTagsCreated"
        private const val KEY_BACKUP_CHECKPOINT_TAGS_ASSIGNED = "backupCheckpointTagsAssigned"
        private const val KEY_BACKUP_CHECKPOINT_TAGS_REMOVED = "backupCheckpointTagsRemoved"
        private const val KEY_BACKUP_CHECKPOINT_QUEUES_CREATED = "backupCheckpointQueuesCreated"
        private const val KEY_BACKUP_CHECKPOINT_QUEUES_DELETED = "backupCheckpointQueuesDeleted"
        private const val KEY_START_TAB = "startTabMode"
        private const val KEY_HIDDEN_HOME = "hiddenHomeSections"
        private const val KEY_MARQUEE = "marqueeEnabled"
        private const val KEY_MARQUEE_SPEED = "marqueeSpeed"
        private const val KEY_LIST_FONT = "listFontSize"
        private const val KEY_SONG_PATH = "showSongPathInLists"
        private const val KEY_ALBUM_OTHER = "showAlbumInOtherLists"
        private const val KEY_GUESS_ARTIST = "guessArtistFromTitle"
        private const val KEY_MINI_COVER = "showMiniPlayerCover"
        private const val KEY_PAUSE_WIRED = "pauseOnWiredDisconnect"
        private const val KEY_PAUSE_BLUETOOTH = "pauseOnBluetoothDisconnect"
        private const val KEY_RESUME_RECONNECT = "resumeOnOutputReconnect"
        private const val KEY_RESUME_ON_START = "resumePlaybackOnStart"
        private const val KEY_RECENT_MIN = "recentMinListenSec"
        private const val KEY_PLAY_BLUETOOTH = "playOnBluetoothConnect"
        private const val KEY_CONFIRM_SHUFFLE = "confirmQueueShuffle"
        private const val KEY_MINI_HIGHLIGHT = "highlightMiniPlayerOnSongChange"
        private const val KEY_MINI_PREVIOUS = "miniPreviousRestartMs"
        private const val KEY_PLAYER_PREVIOUS = "playerPreviousRestartMs"
        private const val KEY_FILTER_OPEN_GROUPS = "filterOpenGroups"
        private const val KEY_FILTER_USER_TAG_SORT_COUNT = "filterUserTagSortByCount"
        private const val KEY_FILTER_USER_TAG_SORT_ASC = "filterUserTagSortAscending"
        private const val KEY_MIN_LIBRARY_DURATION = "minLibraryDurationSec"
        private const val KEY_ORIGINAL_TITLES = "showOriginalTitles"
        private const val KEY_AUDIO_FOCUS = "audioFocusMode"
        private const val KEY_MINI_REMAINING = "showMiniRemainingTime"
        private const val KEY_MINI_NEXT = "showMiniNextSong"
        private const val KEY_MINI_SPLIT = "splitMiniPlayerDetails"
        private const val KEY_VOLUME_SKIP = "volumeKeysSkipWhenScreenOff"
        private const val KEY_HOME_IDLE = "homeIdleMinutes"
        private const val KEY_HIDDEN_TABS = "hiddenTabs"
        private const val KEY_LIST_REMAINING = "showListRemainingTime"
        private const val KEY_SONG_DETAILS = "showSongDetails"
        private const val KEY_HAPTIC = "hapticFeedback"
        private const val KEY_MINI_SOUND_COVER = "showSoundCoverInMiniPlayer"
        private const val KEY_PAUSE_BACKGROUND = "pauseOnBackground"
        private const val KEY_CYCLIC_TABS = "cyclicBottomTabs"
        private const val KEY_TIMER_SIGNAL_VOLUME = "timerSignalVolume"
        private const val KEY_SETUP_SEEN = "setupSeen"
        private const val KEY_PROFILE = "settingsProfileId"
        private const val KEY_OVERRIDES = "userSettingKeys"
    }
}
