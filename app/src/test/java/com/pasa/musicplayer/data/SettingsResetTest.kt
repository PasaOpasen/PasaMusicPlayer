package com.pasa.musicplayer.data

import androidx.test.core.app.ApplicationProvider
import com.pasa.musicplayer.PasaMusicApp
import com.pasa.musicplayer.data.SettingsProfiles
import com.pasa.musicplayer.domain.ListCoverSize
import com.pasa.musicplayer.domain.RecentQueueLimit
import com.pasa.musicplayer.domain.SleepTimer
import com.pasa.musicplayer.domain.SongCrossfade
import com.pasa.musicplayer.domain.SongEndFade
import com.pasa.musicplayer.domain.SongFilter
import com.pasa.musicplayer.domain.SongStartFade
import com.pasa.musicplayer.domain.TimerSignal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = PasaMusicApp::class)
class SettingsResetTest {
    @Test
    fun resetRestoresSettingsTabDefaultsAndKeepsPinsSearchAndStats() {
        val changed = AppSettings(
            themeId = "coffee",
            showTagsInLists = false,
            showDurationTagsInLists = true,
            showRatingInLists = false,
            showAlbumInLists = false,
            compactSongRows = true,
            listCoverSize = ListCoverSize.LARGE,
            keepScreenMode = com.pasa.musicplayer.domain.KeepScreenMode.WHILE_OPEN,
            scanLibraryOnStart = false,
            stopPlaybackOnClose = true,
            assignCreatedTagToOpenSong = false,
            timerSignal = TimerSignal.BELL,
            timerFadeMs = 0L,
            songFadeMs = 0L,
            songFadeInMs = 5_000L,
            pinnedTagIds = listOf(11L, 12L),
            lastSeenVersion = "0.26.0",
            lastTab = "queues",
            lastLeftAtMs = 1234L,
            shuffleEnabled = true,
            repeatMode = 2,
            playbackSpeed = 1.5f,
            songGapMs = 2_000L,
            showUnavailableSongs = false,
            searchSortKey = "title",
            searchSortAscending = false,
            skipSilence = true,
            excludedLibraryFolders = setOf("Music/Off"),
            showRemainingTime = true,
            normalizeVolume = true,
            generateSoundCover = true,
            recentQueueLimit = 20,
            savedTitleQuery = "night",
            savedMinDurationMs = 60_000L,
            savedMatchAnyRequiredTag = true,
            pinnedQueueIds = listOf(3, 4),
            builtInQueuesPinned = true,
            pinnedStationIds = listOf(8L),
            builtInStationsPinned = true,
            lastOpenedFolder = "Music/Rock",
            savedRequiredTagIds = setOf(11L),
            savedExcludedTagIds = setOf(12L),
            crossfadeEnabled = true,
            crossfadeMs = 10_000L,
            introSeen = true,
            seenIntroText = "intro",
            recentTagIds = listOf(11L),
            recentAlbumNames = listOf("Album"),
            recentArtistNames = listOf("Artist"),
            tagsCreated = 7,
            tagsAssigned = 9,
            tagsRemoved = 2,
            queuesCreated = 3,
            queuesDeleted = 1,
            stationsCreated = 4,
            startTabMode = "home",
            hiddenHomeSections = setOf("week_stats"),
            marqueeEnabled = false,
            marqueeSpeed = "fast",
            listFontSize = "large",
            showSongPathInLists = true,
            showAlbumInOtherLists = true,
            guessArtistFromTitle = false,
            showMiniPlayerCover = true,
            pauseOnWiredDisconnect = false,
            pauseOnBluetoothDisconnect = false,
            resumeOnOutputReconnect = false,
            resumePlaybackOnStart = true,
            recentMinListenSec = 12,
            playOnBluetoothConnect = true,
            confirmQueueShuffle = true,
            highlightMiniPlayerOnSongChange = false,
            miniPreviousRestartMs = 30_000L,
            playerPreviousRestartMs = 20_000L,
            filterOpenGroups = "duration,rating",
            filterUserTagSortByCount = true,
            filterUserTagSortAscending = false,
            backupReminderEnabled = false,
            backupReminderTagsCreated = false,
            backupReminderTagsAssigned = false,
            backupReminderTagsRemoved = false,
            backupReminderQueuesCreated = false,
            backupReminderQueuesDeleted = false,
            backupReminderPending = true,
            backupCheckpointTagsCreated = 5,
            backupCheckpointTagsAssigned = 25,
            backupCheckpointTagsRemoved = 25,
            backupCheckpointQueuesCreated = 5,
            backupCheckpointQueuesDeleted = 5,
            minLibraryDurationSec = 20,
            showOriginalTitles = true,
            audioFocusMode = "pause",
            showMiniRemainingTime = true,
            showMiniNextSong = true,
            splitMiniPlayerDetails = true,
            volumeKeysSkipWhenScreenOff = true,
            homeIdleMinutes = 10,
            hiddenTabs = setOf("stations"),
            showListRemainingTime = true,
            showSongDetails = true,
            hapticFeedback = true,
            showSoundCoverInMiniPlayer = false,
            pauseOnBackground = true,
            cyclicBottomTabs = false,
            timerSignalVolume = "loud",
            setupSeen = true,
        )

        val reset = changed.resetSettingsTabToDefaults()

        assertEquals(AppSettings.DEFAULT_THEME, reset.themeId)
        assertTrue(reset.showTagsInLists)
        assertFalse(reset.showDurationTagsInLists)
        assertTrue(reset.showRatingInLists)
        assertTrue(reset.showAlbumInLists)
        assertFalse(reset.compactSongRows)
        assertEquals(ListCoverSize.HIDDEN, reset.listCoverSize)
        assertEquals(com.pasa.musicplayer.domain.KeepScreenMode.OFF, reset.keepScreenMode)
        assertTrue(reset.scanLibraryOnStart)
        assertFalse(reset.stopPlaybackOnClose)
        assertTrue(reset.assignCreatedTagToOpenSong)
        assertEquals(SleepTimer.DEFAULT_FADE_MS, reset.timerFadeMs)
        assertEquals(SongEndFade.DEFAULT_MS, reset.songFadeMs)
        assertEquals(SongStartFade.DEFAULT_MS, reset.songFadeInMs)
        assertEquals(0L, reset.songGapMs)
        assertTrue(reset.showUnavailableSongs)
        assertFalse(reset.skipSilence)
        assertTrue(reset.excludedLibraryFolders.isEmpty())
        assertFalse(reset.normalizeVolume)
        assertFalse(reset.generateSoundCover)
        assertEquals(RecentQueueLimit.DEFAULT, reset.recentQueueLimit)
        assertFalse(reset.crossfadeEnabled)
        assertEquals(SongCrossfade.DEFAULT_MS, reset.crossfadeMs)
        assertTrue(reset.backupReminderEnabled)
        assertTrue(reset.backupReminderTagsCreated)
        assertTrue(reset.backupReminderTagsAssigned)
        assertTrue(reset.backupReminderTagsRemoved)
        assertTrue(reset.backupReminderQueuesCreated)
        assertTrue(reset.backupReminderQueuesDeleted)
        assertEquals("last", reset.startTabMode)
        assertTrue(reset.hiddenHomeSections.isEmpty())
        assertTrue(reset.marqueeEnabled)
        assertEquals("normal", reset.marqueeSpeed)
        assertEquals("normal", reset.listFontSize)
        assertFalse(reset.showSongPathInLists)
        assertFalse(reset.showAlbumInOtherLists)
        assertTrue(reset.guessArtistFromTitle)
        assertFalse(reset.showMiniPlayerCover)
        assertTrue(reset.pauseOnWiredDisconnect)
        assertTrue(reset.pauseOnBluetoothDisconnect)
        assertTrue(reset.resumeOnOutputReconnect)
        assertFalse(reset.resumePlaybackOnStart)
        assertEquals(5, reset.recentMinListenSec)
        assertFalse(reset.playOnBluetoothConnect)
        assertFalse(reset.confirmQueueShuffle)
        assertTrue(reset.highlightMiniPlayerOnSongChange)
        assertEquals(10_000L, reset.miniPreviousRestartMs)
        assertEquals(3_000L, reset.playerPreviousRestartMs)
        assertEquals(0, reset.minLibraryDurationSec)
        assertFalse(reset.showOriginalTitles)
        assertEquals("duck", reset.audioFocusMode)
        assertFalse(reset.showMiniRemainingTime)
        assertFalse(reset.showMiniNextSong)
        assertFalse(reset.splitMiniPlayerDetails)
        assertFalse(reset.volumeKeysSkipWhenScreenOff)
        assertEquals(3, reset.homeIdleMinutes)
        assertTrue(reset.hiddenTabs.isEmpty())
        assertFalse(reset.showListRemainingTime)
        assertFalse(reset.showSongDetails)
        assertFalse(reset.hapticFeedback)
        assertTrue(reset.showSoundCoverInMiniPlayer)
        assertFalse(reset.pauseOnBackground)
        assertTrue(reset.cyclicBottomTabs)
        assertEquals("loud", reset.timerSignalVolume)
        assertEquals(SettingsProfiles.DEFAULT, reset.settingsProfileId)
        assertTrue(reset.userSettingKeys.isEmpty())

        assertEquals(listOf(11L, 12L), reset.pinnedTagIds)
        assertEquals(listOf(3, 4), reset.pinnedQueueIds)
        assertTrue(reset.builtInQueuesPinned)
        assertEquals(listOf(8L), reset.pinnedStationIds)
        assertTrue(reset.builtInStationsPinned)
        assertEquals("0.26.0", reset.lastSeenVersion)
        assertEquals("queues", reset.lastTab)
        assertEquals(1234L, reset.lastLeftAtMs)
        assertTrue(reset.shuffleEnabled)
        assertEquals(2, reset.repeatMode)
        assertEquals(1.5f, reset.playbackSpeed)
        assertEquals("title", reset.searchSortKey)
        assertFalse(reset.searchSortAscending)
        assertEquals("night", reset.savedTitleQuery)
        assertEquals("duration,rating", reset.filterOpenGroups)
        assertTrue(reset.filterUserTagSortByCount)
        assertFalse(reset.filterUserTagSortAscending)
        assertEquals(60_000L, reset.savedMinDurationMs)
        assertTrue(reset.savedMatchAnyRequiredTag)
        assertEquals(setOf(11L), reset.savedRequiredTagIds)
        assertEquals(setOf(12L), reset.savedExcludedTagIds)
        assertEquals("Music/Rock", reset.lastOpenedFolder)
        assertTrue(reset.introSeen)
        assertEquals("intro", reset.seenIntroText)
        assertTrue(reset.setupSeen)
        assertEquals(listOf(11L), reset.recentTagIds)
        assertEquals(listOf("Album"), reset.recentAlbumNames)
        assertEquals(listOf("Artist"), reset.recentArtistNames)
        assertEquals(7, reset.tagsCreated)
        assertEquals(9, reset.tagsAssigned)
        assertEquals(2, reset.tagsRemoved)
        assertEquals(3, reset.queuesCreated)
        assertEquals(1, reset.queuesDeleted)
        assertEquals(4, reset.stationsCreated)
        assertTrue(reset.backupReminderPending)
        assertEquals(5, reset.backupCheckpointTagsCreated)
        assertEquals(TimerSignal.BELL, reset.timerSignal)
        assertTrue(reset.showRemainingTime)
    }

    @Test
    fun storeResetPersistsDefaultsAndKeepsQueuePins() {
        val app = ApplicationProvider.getApplicationContext<PasaMusicApp>()
        val store = SettingsStore(app)
        store.setKeepScreenMode(com.pasa.musicplayer.domain.KeepScreenMode.WHILE_OPEN)
        store.setTheme("coffee")
        store.setShowTagsInLists(false)
        store.setCompactSongRows(true)
        store.setSongGapMs(2_000L)
        store.setSkipSilence(true)
        store.setLibraryFolderIncluded("Music/Off", included = false)
        store.setRecentQueueLimit(20)
        store.setResumePlaybackOnStart(true)
        store.setRecentMinListenSec(8)
        store.setPlayOnBluetoothConnect(true)
        store.setBackupReminderEnabled(false)
        store.setQueuePinned(7, pinned = true)
        store.setStationPinned(9L, pinned = true)
        store.setTagPinned(11L, pinned = true)
        store.setSavedSearch(SongFilter(titleQuery = "night"))
        store.setFilterOpenGroups(setOf("duration"))
        store.setFilterUserTagSort(byCount = true, ascending = false)
        store.setLastOpenedFolder("Music/Rock")
        store.addLibraryActions(tagsCreated = 2)
        val beforeReset = store.settings.value

        store.resetSettingsTabToDefaults()

        val restored = SettingsStore(app).settings.value
        assertEquals(com.pasa.musicplayer.domain.KeepScreenMode.OFF, restored.keepScreenMode)
        assertEquals(AppSettings.DEFAULT_THEME, restored.themeId)
        assertTrue(restored.showTagsInLists)
        assertFalse(restored.compactSongRows)
        assertEquals(0L, restored.songGapMs)
        assertFalse(restored.skipSilence)
        assertTrue(restored.excludedLibraryFolders.isEmpty())
        assertEquals(RecentQueueLimit.DEFAULT, restored.recentQueueLimit)
        assertFalse(restored.resumePlaybackOnStart)
        assertEquals(5, restored.recentMinListenSec)
        assertFalse(restored.playOnBluetoothConnect)
        assertTrue(restored.backupReminderEnabled)
        assertEquals(beforeReset.pinnedQueueIds, restored.pinnedQueueIds)
        assertEquals(beforeReset.pinnedStationIds, restored.pinnedStationIds)
        assertEquals(beforeReset.pinnedTagIds, restored.pinnedTagIds)
        assertEquals("night", restored.savedTitleQuery)
        assertEquals("duration", restored.filterOpenGroups)
        assertTrue(restored.filterUserTagSortByCount)
        assertFalse(restored.filterUserTagSortAscending)
        assertEquals("Music/Rock", restored.lastOpenedFolder)
        assertEquals(beforeReset.tagsCreated, restored.tagsCreated)
        assertTrue(restored.pinnedQueueIds.contains(7))
        assertTrue(restored.pinnedStationIds.contains(9L))
        assertTrue(restored.pinnedTagIds.contains(11L))
    }

    @Test
    fun newerTabSettingsPersistAndResetToDefaults() {
        val app = ApplicationProvider.getApplicationContext<PasaMusicApp>()
        val store = SettingsStore(app)
        store.setShowMiniNextSong(true)
        store.setSplitMiniPlayerDetails(true)
        store.setShowMiniRemainingTime(true)
        store.setShowMiniPlayerCover(true)
        store.setShowSoundCoverInMiniPlayer(false)
        store.setGenerateSoundCover(true)
        store.setSongFadeInMs(5_000L)
        store.setSongFadeMs(0L)
        store.setCrossfadeEnabled(true)
        store.setSkipSilence(true)
        store.setNormalizeVolume(true)
        store.setTabVisible("stations", visible = false)
        store.setTabVisible("home", visible = false)
        store.setPauseOnBackground(true)
        store.setCyclicBottomTabs(false)
        store.setHapticFeedback(true)
        store.setTimerSignalVolume("loud")
        store.setHomeIdleMinutes(15)
        store.setAudioFocusMode("pause")
        store.setShowOriginalTitles(true)
        store.setGuessArtistFromTitle(false)
        store.setMinLibraryDurationSec(8)
        store.setQueuePinned(3, pinned = true)
        store.setSetupSeen()

        val saved = SettingsStore(app).settings.value
        assertTrue(saved.setupSeen)
        assertTrue(saved.showMiniNextSong)
        assertTrue(saved.splitMiniPlayerDetails)
        assertTrue(saved.showMiniRemainingTime)
        assertTrue(saved.showMiniPlayerCover)
        assertFalse(saved.showSoundCoverInMiniPlayer)
        assertTrue(saved.generateSoundCover)
        assertEquals(5_000L, saved.songFadeInMs)
        assertEquals(0L, saved.songFadeMs)
        assertTrue(saved.crossfadeEnabled)
        assertTrue(saved.skipSilence)
        assertTrue(saved.normalizeVolume)
        assertEquals(setOf("stations"), saved.hiddenTabs)
        assertTrue(saved.pauseOnBackground)
        assertFalse(saved.cyclicBottomTabs)
        assertTrue(saved.hapticFeedback)
        assertEquals("loud", saved.timerSignalVolume)
        assertEquals(15, saved.homeIdleMinutes)
        assertEquals("pause", saved.audioFocusMode)
        assertTrue(saved.showOriginalTitles)
        assertFalse(saved.guessArtistFromTitle)
        assertEquals(8, saved.minLibraryDurationSec)
        assertTrue(saved.pinnedQueueIds.contains(3))

        store.resetSettingsTabToDefaults()
        val reset = SettingsStore(app).settings.value
        assertFalse(reset.showMiniNextSong)
        assertFalse(reset.splitMiniPlayerDetails)
        assertFalse(reset.showMiniRemainingTime)
        assertFalse(reset.showMiniPlayerCover)
        assertTrue(reset.showSoundCoverInMiniPlayer)
        assertFalse(reset.generateSoundCover)
        assertEquals(0L, reset.songFadeInMs)
        assertEquals(SongEndFade.DEFAULT_MS, reset.songFadeMs)
        assertFalse(reset.crossfadeEnabled)
        assertFalse(reset.skipSilence)
        assertFalse(reset.normalizeVolume)
        assertTrue(reset.hiddenTabs.isEmpty())
        assertFalse(reset.pauseOnBackground)
        assertTrue(reset.cyclicBottomTabs)
        assertFalse(reset.hapticFeedback)
        assertEquals("loud", reset.timerSignalVolume)
        assertEquals(3, reset.homeIdleMinutes)
        assertEquals("duck", reset.audioFocusMode)
        assertFalse(reset.showOriginalTitles)
        assertTrue(reset.guessArtistFromTitle)
        assertEquals(0, reset.minLibraryDurationSec)
        assertTrue(reset.pinnedQueueIds.contains(3))
    }

    @Test
    fun timerSignalSettingsPersistAndStayAfterSettingsReset() {
        val app = ApplicationProvider.getApplicationContext<PasaMusicApp>()
        val store = SettingsStore(app)
        store.setTimerSignalEnabled(true)
        store.setTimerSignal(TimerSignal.BELL)
        store.setTimerSignalVolume("loud")

        val saved = SettingsStore(app).settings.value
        assertEquals(TimerSignal.BELL, saved.timerSignal)
        assertEquals(TimerSignal.BELL, saved.timerSignalChoice)
        assertEquals("loud", saved.timerSignalVolume)

        store.setTimerSignalEnabled(false)
        val disabled = SettingsStore(app).settings.value
        assertEquals(TimerSignal.NONE, disabled.timerSignal)
        assertEquals(TimerSignal.BELL, disabled.timerSignalChoice)
        assertEquals("loud", disabled.timerSignalVolume)

        store.resetSettingsTabToDefaults()
        val reset = SettingsStore(app).settings.value
        assertEquals(TimerSignal.NONE, reset.timerSignal)
        assertEquals(TimerSignal.BELL, reset.timerSignalChoice)
        assertEquals("loud", reset.timerSignalVolume)
    }

    @Test
    fun restoreSettingDropsOneUserChangeAndKeepsTheRest() {
        val app = ApplicationProvider.getApplicationContext<PasaMusicApp>()
        val store = SettingsStore(app)
        store.setResumePlaybackOnStart(true)
        store.setPlayOnBluetoothConnect(true)
        store.restoreSetting(SettingsProfiles.RESUME_ON_START)
        val saved = SettingsStore(app).settings.value
        assertFalse(saved.resumePlaybackOnStart)
        assertTrue(saved.playOnBluetoothConnect)
        assertFalse(saved.userSettingKeys.contains(SettingsProfiles.RESUME_ON_START))
        assertTrue(saved.userSettingKeys.contains(SettingsProfiles.PLAY_BLUETOOTH))
    }
}
