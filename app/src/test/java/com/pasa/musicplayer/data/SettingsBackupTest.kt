package com.pasa.musicplayer.data

import com.pasa.musicplayer.domain.AudioFocusMode
import com.pasa.musicplayer.domain.HomeSections
import com.pasa.musicplayer.domain.KeepScreenMode
import com.pasa.musicplayer.domain.ListCoverSize
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsBackupTest {
    @Test
    fun roundTripKeepsTabSettings() {
        val source = AppSettings(
            themeId = "coffee",
            showTagsInLists = false,
            showDurationTagsInLists = true,
            showRatingInLists = false,
            showAlbumInLists = false,
            compactSongRows = true,
            listCoverSize = ListCoverSize.LARGE,
            keepScreenMode = KeepScreenMode.WHILE_OPEN,
            scanLibraryOnStart = false,
            stopPlaybackOnClose = true,
            assignCreatedTagToOpenSong = false,
            timerFadeMs = 1_000L,
            songFadeMs = 3_000L,
            songFadeInMs = 5_000L,
            songGapMs = 2_000L,
            showUnavailableSongs = false,
            skipSilence = true,
            excludedLibraryFolders = setOf("Music/Off"),
            normalizeVolume = true,
            generateSoundCover = true,
            recentQueueLimit = 20,
            crossfadeEnabled = true,
            crossfadeMs = 10_000L,
            backupReminderEnabled = false,
            backupReminderTagsCreated = false,
            backupReminderTagsAssigned = false,
            backupReminderTagsRemoved = false,
            backupReminderQueuesCreated = false,
            backupReminderQueuesDeleted = false,
            startTabMode = "home",
            hiddenHomeSections = setOf(HomeSections.WEEK_STATS),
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
            recentMinListenSec = 9,
            playOnBluetoothConnect = true,
            confirmQueueShuffle = true,
            highlightMiniPlayerOnSongChange = false,
            miniPreviousRestartMs = 30_000L,
            playerPreviousRestartMs = 20_000L,
            minLibraryDurationSec = 12,
            showOriginalTitles = true,
            audioFocusMode = AudioFocusMode.PAUSE,
            showMiniRemainingTime = true,
            showMiniNextSong = true,
            splitMiniPlayerDetails = true,
            volumeKeysSkipWhenScreenOff = true,
            homeIdleMinutes = 10,
            hiddenTabs = setOf("stations", "tags"),
            showListRemainingTime = true,
            showSongDetails = true,
            hapticFeedback = true,
            showSoundCoverInMiniPlayer = false,
            pauseOnBackground = true,
            cyclicBottomTabs = false,
            timerSignalVolume = "loud",
            settingsProfileId = SettingsProfiles.LISTENING,
            userSettingKeys = setOf(SettingsProfiles.THEME, SettingsProfiles.SILENCE),
            pinnedQueueIds = listOf(4),
            savedTitleQuery = "night",
            lastTab = "queues",
        )
        val restored = SettingsBackup.decode(
            com.pasa.musicplayer.data.backupJson(SettingsBackup.encode(source)),
        ) ?: error("Настройки не прочитались")
        assertEquals("coffee", restored.themeId)
        assertFalse(restored.showTagsInLists)
        assertTrue(restored.showDurationTagsInLists)
        assertFalse(restored.showRatingInLists)
        assertFalse(restored.showAlbumInLists)
        assertTrue(restored.compactSongRows)
        assertEquals(ListCoverSize.LARGE, restored.listCoverSize)
        assertEquals(KeepScreenMode.WHILE_OPEN, restored.keepScreenMode)
        assertFalse(restored.scanLibraryOnStart)
        assertTrue(restored.stopPlaybackOnClose)
        assertFalse(restored.assignCreatedTagToOpenSong)
        assertEquals(1_000L, restored.timerFadeMs)
        assertEquals(3_000L, restored.songFadeMs)
        assertEquals(5_000L, restored.songFadeInMs)
        assertEquals(2_000L, restored.songGapMs)
        assertFalse(restored.showUnavailableSongs)
        assertTrue(restored.skipSilence)
        assertEquals(setOf("Music/Off"), restored.excludedLibraryFolders)
        assertTrue(restored.normalizeVolume)
        assertTrue(restored.generateSoundCover)
        assertEquals(20, restored.recentQueueLimit)
        assertTrue(restored.crossfadeEnabled)
        assertEquals(10_000L, restored.crossfadeMs)
        assertFalse(restored.backupReminderEnabled)
        assertFalse(restored.backupReminderTagsCreated)
        assertFalse(restored.backupReminderTagsAssigned)
        assertFalse(restored.backupReminderTagsRemoved)
        assertFalse(restored.backupReminderQueuesCreated)
        assertFalse(restored.backupReminderQueuesDeleted)
        assertEquals("home", restored.startTabMode)
        assertEquals(setOf(HomeSections.WEEK_STATS), restored.hiddenHomeSections)
        assertFalse(restored.marqueeEnabled)
        assertEquals("fast", restored.marqueeSpeed)
        assertEquals("large", restored.listFontSize)
        assertTrue(restored.showSongPathInLists)
        assertTrue(restored.showAlbumInOtherLists)
        assertFalse(restored.guessArtistFromTitle)
        assertTrue(restored.showMiniPlayerCover)
        assertFalse(restored.pauseOnWiredDisconnect)
        assertFalse(restored.pauseOnBluetoothDisconnect)
        assertFalse(restored.resumeOnOutputReconnect)
        assertTrue(restored.resumePlaybackOnStart)
        assertEquals(9, restored.recentMinListenSec)
        assertTrue(restored.playOnBluetoothConnect)
        assertTrue(restored.confirmQueueShuffle)
        assertFalse(restored.highlightMiniPlayerOnSongChange)
        assertEquals(30_000L, restored.miniPreviousRestartMs)
        assertEquals(20_000L, restored.playerPreviousRestartMs)
        assertEquals(12, restored.minLibraryDurationSec)
        assertTrue(restored.showOriginalTitles)
        assertEquals(AudioFocusMode.PAUSE, restored.audioFocusMode)
        assertTrue(restored.showMiniRemainingTime)
        assertTrue(restored.showMiniNextSong)
        assertTrue(restored.splitMiniPlayerDetails)
        assertTrue(restored.volumeKeysSkipWhenScreenOff)
        assertEquals(10, restored.homeIdleMinutes)
        assertEquals(setOf("stations", "tags"), restored.hiddenTabs)
        assertTrue(restored.showListRemainingTime)
        assertTrue(restored.showSongDetails)
        assertTrue(restored.hapticFeedback)
        assertFalse(restored.showSoundCoverInMiniPlayer)
        assertTrue(restored.pauseOnBackground)
        assertFalse(restored.cyclicBottomTabs)
        assertEquals("normal", restored.timerSignalVolume)
        assertTrue(restored.pinnedQueueIds.isEmpty())
        assertEquals("", restored.savedTitleQuery)
        assertEquals("library", restored.lastTab)
        assertEquals(SettingsProfiles.LISTENING, restored.settingsProfileId)
        assertEquals(setOf(SettingsProfiles.THEME, SettingsProfiles.SILENCE), restored.userSettingKeys)
    }

    @Test
    fun missingSettingsStayEmpty() {
        assertNull(SettingsBackup.decode(null))
    }

    @Test
    fun oldBackupWithoutSplitLinesKeepsThemOff() {
        val encoded = SettingsBackup.encode(AppSettings(splitMiniPlayerDetails = true))
        val withoutKey = encoded.replace("\"miniSplit\": true, ", "")
        val restored = SettingsBackup.decode(backupJson(withoutKey)) ?: error("Настройки не прочитались")
        assertFalse(restored.splitMiniPlayerDetails)
    }
}

private fun backupJson(text: String) = JsonParser(text).parseObject()
