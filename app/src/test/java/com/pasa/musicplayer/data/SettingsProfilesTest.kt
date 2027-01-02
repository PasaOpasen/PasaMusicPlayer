package com.pasa.musicplayer.data

import com.pasa.musicplayer.domain.HomeSections
import com.pasa.musicplayer.domain.KeepScreenMode
import com.pasa.musicplayer.domain.ListCoverSize
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsProfilesTest {
    @Test
    fun unknownProfileFallsBackToBasic() {
        assertEquals(SettingsProfiles.BASIC, SettingsProfiles.normalize(null))
        assertEquals(SettingsProfiles.BASIC, SettingsProfiles.normalize("missing"))
        assertEquals("Базовый", SettingsProfiles.option("missing").title)
    }

    @Test
    fun basicMatchesGlobalDefaults() {
        val basic = SettingsProfiles.defaultsFor(SettingsProfiles.BASIC)
        val global = AppSettings()
        assertEquals(global.showTagsInLists, basic.showTagsInLists)
        assertEquals(global.compactSongRows, basic.compactSongRows)
        assertEquals(global.scanLibraryOnStart, basic.scanLibraryOnStart)
        assertEquals(global.skipSilence, basic.skipSilence)
        assertEquals(global.listCoverSize, basic.listCoverSize)
        assertTrue(basic.hiddenHomeSections.isEmpty())
    }

    @Test
    fun profileWithoutOverridesUsesProfileDefaults() {
        val resolved = SettingsProfiles.resolve(
            stored = AppSettings(),
            profileId = SettingsProfiles.MINIMAL,
            overrides = emptySet(),
        )
        assertEquals(SettingsProfiles.MINIMAL, resolved.settingsProfileId)
        assertTrue(resolved.compactSongRows)
        assertFalse(resolved.marqueeEnabled)
        assertFalse(resolved.showTagsInLists)
        assertFalse(resolved.showRatingInLists)
        assertFalse(resolved.showAlbumInLists)
        assertTrue(HomeSections.WEEK_STATS in resolved.hiddenHomeSections)
        assertTrue(resolved.userSettingKeys.isEmpty())
    }

    @Test
    fun userOverrideSurvivesProfileSwitch() {
        val stored = AppSettings(
            themeId = "coffee",
            compactSongRows = false,
            userSettingKeys = setOf(SettingsProfiles.THEME),
        )
        val resolved = SettingsProfiles.resolve(
            stored = stored,
            profileId = SettingsProfiles.MINIMAL,
            overrides = stored.userSettingKeys,
        )
        assertEquals("coffee", resolved.themeId)
        assertTrue(resolved.compactSongRows)
        assertEquals(setOf(SettingsProfiles.THEME), resolved.userSettingKeys)
    }

    @Test
    fun resetReturnsToCurrentProfileAndKeepsProfileId() {
        val changed = AppSettings(
            settingsProfileId = SettingsProfiles.DETAILED,
            themeId = "coffee",
            compactSongRows = true,
            userSettingKeys = setOf(SettingsProfiles.THEME, SettingsProfiles.COMPACT),
            pinnedQueueIds = listOf(3),
        )
        val reset = changed.resetSettingsTabToDefaults()
        assertEquals(SettingsProfiles.DETAILED, reset.settingsProfileId)
        assertTrue(reset.userSettingKeys.isEmpty())
        assertEquals(AppSettings.DEFAULT_THEME, reset.themeId)
        assertFalse(reset.compactSongRows)
        assertEquals(ListCoverSize.SMALL, reset.listCoverSize)
        assertTrue(reset.showDurationTagsInLists)
        assertTrue(reset.splitMiniPlayerDetails)
        assertEquals(listOf(3), reset.pinnedQueueIds)
    }

    @Test
    fun listeningAndEconomyApplyTheirOwnDefaults() {
        val listening = SettingsProfiles.defaultsFor(SettingsProfiles.LISTENING)
        assertTrue(listening.skipSilence)
        assertTrue(listening.normalizeVolume)
        assertTrue(listening.crossfadeEnabled)
        assertEquals(1_000L, listening.songFadeInMs)
        assertEquals(3_000L, listening.songFadeMs)
        assertEquals(KeepScreenMode.WHILE_PLAYING, listening.keepScreenMode)

        val economy = SettingsProfiles.defaultsFor(SettingsProfiles.ECONOMY)
        assertFalse(economy.scanLibraryOnStart)
        assertFalse(economy.showUnavailableSongs)
        assertTrue(economy.compactSongRows)
        assertFalse(economy.generateSoundCover)
    }
}
