package com.pasa.musicplayer.data

import androidx.test.core.app.ApplicationProvider
import com.pasa.musicplayer.PasaMusicApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = PasaMusicApp::class)
class SettingsProfileStoreTest {
    @Test
    fun profileAndOverridesPersistAcrossRestarts() {
        val app = ApplicationProvider.getApplicationContext<PasaMusicApp>()
        val store = SettingsStore(app)
        store.resetSettingsTabToDefaults()
        store.setSettingsProfile(SettingsProfiles.BASIC)
        store.setTheme("coffee")
        store.setSettingsProfile(SettingsProfiles.MINIMAL)

        val switched = SettingsStore(app).settings.value
        assertEquals(SettingsProfiles.MINIMAL, switched.settingsProfileId)
        assertEquals("coffee", switched.themeId)
        assertTrue(switched.compactSongRows)
        assertFalse(switched.showTagsInLists)
        assertTrue(SettingsProfiles.THEME in switched.userSettingKeys)

        store.resetSettingsTabToDefaults()
        val reset = SettingsStore(app).settings.value
        assertEquals(SettingsProfiles.MINIMAL, reset.settingsProfileId)
        assertEquals(AppSettings.DEFAULT_THEME, reset.themeId)
        assertTrue(reset.compactSongRows)
        assertTrue(reset.userSettingKeys.isEmpty())
    }

    @Test
    fun listeningProfileAppliesSkipSilenceOnFreshStore() {
        val app = ApplicationProvider.getApplicationContext<PasaMusicApp>()
        val store = SettingsStore(app)
        store.resetSettingsTabToDefaults()
        store.setSettingsProfile(SettingsProfiles.LISTENING)

        val saved = SettingsStore(app).settings.value
        assertEquals(SettingsProfiles.LISTENING, saved.settingsProfileId)
        assertTrue(saved.skipSilence)
        assertTrue(saved.normalizeVolume)
        assertFalse(saved.splitMiniPlayerDetails)
        assertTrue(saved.userSettingKeys.isEmpty())
    }

    @Test
    fun detailedProfileTurnsSplitLinesOnAndKeepsThemAfterRestart() {
        val app = ApplicationProvider.getApplicationContext<PasaMusicApp>()
        val store = SettingsStore(app)
        store.resetSettingsTabToDefaults()
        store.setSettingsProfile(SettingsProfiles.BASIC)
        assertFalse(store.settings.value.splitMiniPlayerDetails)

        store.setSettingsProfile(SettingsProfiles.DETAILED)
        val switched = SettingsStore(app).settings.value
        assertEquals(SettingsProfiles.DETAILED, switched.settingsProfileId)
        assertTrue(switched.splitMiniPlayerDetails)
        assertTrue(switched.userSettingKeys.isEmpty())

        store.setSplitMiniPlayerDetails(false)
        val overridden = SettingsStore(app).settings.value
        assertFalse(overridden.splitMiniPlayerDetails)
        assertTrue(SettingsProfiles.MINI_SPLIT in overridden.userSettingKeys)

        store.resetSettingsTabToDefaults()
        val reset = SettingsStore(app).settings.value
        assertEquals(SettingsProfiles.DETAILED, reset.settingsProfileId)
        assertTrue(reset.splitMiniPlayerDetails)
        assertTrue(reset.userSettingKeys.isEmpty())
    }

    @Test
    fun restoreAppliesSavedProfileAndOverrides() {
        val app = ApplicationProvider.getApplicationContext<PasaMusicApp>()
        val store = SettingsStore(app)
        store.resetSettingsTabToDefaults()
        store.applyTabSettings(
            AppSettings(
                settingsProfileId = SettingsProfiles.DETAILED,
                themeId = "coffee",
                userSettingKeys = setOf(SettingsProfiles.THEME),
                skipSilence = false,
            ),
        )

        val restored = SettingsStore(app).settings.value
        assertEquals(SettingsProfiles.DETAILED, restored.settingsProfileId)
        assertEquals("coffee", restored.themeId)
        assertEquals(setOf(SettingsProfiles.THEME), restored.userSettingKeys)
        assertTrue(restored.showDurationTagsInLists)
        assertTrue(restored.splitMiniPlayerDetails)
        assertFalse(restored.skipSilence)
    }
}
