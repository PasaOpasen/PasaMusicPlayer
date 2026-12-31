package com.pasa.musicplayer.data

import com.pasa.musicplayer.domain.AudioFocusMode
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
            minLibraryDurationSec = 12,
            showOriginalTitles = true,
            audioFocusMode = AudioFocusMode.PAUSE,
            hiddenTabs = setOf("stations", "tags"),
            hapticFeedback = true,
            showSoundCoverInMiniPlayer = false,
            pauseOnBackground = true,
            timerSignalVolume = "loud",
        )
        val restored = SettingsBackup.decode(
            com.pasa.musicplayer.data.backupJson(SettingsBackup.encode(source)),
        ) ?: error("Настройки не прочитались")
        assertEquals("coffee", restored.themeId)
        assertEquals(12, restored.minLibraryDurationSec)
        assertTrue(restored.showOriginalTitles)
        assertEquals(AudioFocusMode.PAUSE, restored.audioFocusMode)
        assertEquals(setOf("stations", "tags"), restored.hiddenTabs)
        assertTrue(restored.hapticFeedback)
        assertFalse(restored.showSoundCoverInMiniPlayer)
        assertTrue(restored.pauseOnBackground)
        assertEquals("loud", restored.timerSignalVolume)
    }

    @Test
    fun missingSettingsStayEmpty() {
        assertNull(SettingsBackup.decode(null))
    }
}

private fun backupJson(text: String) = JsonParser(text).parseObject()
