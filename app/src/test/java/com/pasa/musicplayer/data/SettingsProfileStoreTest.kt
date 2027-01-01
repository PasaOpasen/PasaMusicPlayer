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
        assertTrue(saved.userSettingKeys.isEmpty())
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
        assertFalse(restored.skipSilence)
    }
}
