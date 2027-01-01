package com.pasa.musicplayer.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UiSettingsTest {
    @Test
    fun hiddenHomeSectionsRoundTrip() {
        val hidden = setOf(HomeSections.WEEK_STATS, HomeSections.RECENT_ALBUMS)
        assertEquals(hidden, HomeSections.decode(HomeSections.encode(hidden)))
        assertFalse(HomeSections.visible(hidden, HomeSections.WEEK_STATS))
        assertTrue(HomeSections.visible(hidden, HomeSections.LIBRARY))
    }

    @Test
    fun previousRestartZeroNeverRestartsCurrentSong() {
        assertFalse(PreviousRestart.shouldRestart(12_000L, 0L))
        assertTrue(PreviousRestart.shouldRestart(12_000L, 10_000L))
        assertEquals(10_000L, PreviousRestart.normalize(7_000L, PreviousRestart.MINI_DEFAULT_MS))
        assertEquals(0L, PreviousRestart.normalize(0L, PreviousRestart.PLAYER_DEFAULT_MS))
        assertTrue(PreviousRestart.behaviorHint().contains("начинает её сначала"))
        assertTrue(PreviousRestart.behaviorHint().contains("предыдущая песня"))
    }

    @Test
    fun outputDisconnectPausesByDeviceKind() {
        assertEquals(OutputDisconnect.Kind.WIRED, OutputDisconnect.kind(OutputDisconnect.TYPE_WIRED_HEADPHONES))
        assertEquals(OutputDisconnect.Kind.BLUETOOTH, OutputDisconnect.kind(OutputDisconnect.TYPE_BLUETOOTH_A2DP))
        assertTrue(OutputDisconnect.shouldPause(OutputDisconnect.Kind.WIRED, pauseWired = true, pauseBluetooth = false))
        assertFalse(OutputDisconnect.shouldPause(OutputDisconnect.Kind.BLUETOOTH, pauseWired = true, pauseBluetooth = false))
        assertTrue(OutputDisconnect.shouldPause(OutputDisconnect.Kind.OTHER, pauseWired = false, pauseBluetooth = true))
    }
}
