package com.pasa.musicplayer.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KeepScreenModeTest {
    @Test
    fun offNeverKeepsTheScreen() {
        assertFalse(KeepScreenMode.shouldKeep(KeepScreenMode.OFF, playing = true, nowMs = 1L, holdUntilMs = 2L))
    }

    @Test
    fun whileOpenKeepsTheScreenEvenWhenPaused() {
        assertTrue(KeepScreenMode.shouldKeep(KeepScreenMode.WHILE_OPEN, playing = false, nowMs = 1L, holdUntilMs = 0L))
    }

    @Test
    fun whilePlayingHoldsTenSecondsAfterTheSongStops() {
        val stoppedAt = 20_000L
        val holdUntil = stoppedAt + KeepScreenMode.AFTER_STOP_MS
        assertTrue(
            KeepScreenMode.shouldKeep(
                KeepScreenMode.WHILE_PLAYING,
                playing = false,
                nowMs = holdUntil - 1L,
                holdUntilMs = holdUntil,
            ),
        )
        assertFalse(
            KeepScreenMode.shouldKeep(
                KeepScreenMode.WHILE_PLAYING,
                playing = false,
                nowMs = holdUntil,
                holdUntilMs = holdUntil,
            ),
        )
        assertTrue(
            KeepScreenMode.shouldKeep(
                KeepScreenMode.WHILE_PLAYING,
                playing = true,
                nowMs = holdUntil + 1L,
                holdUntilMs = 0L,
            ),
        )
    }

    @Test
    fun legacySwitchMapsToWhilePlaying() {
        assertEquals(KeepScreenMode.WHILE_PLAYING, KeepScreenMode.fromLegacy(true))
        assertEquals(KeepScreenMode.OFF, KeepScreenMode.fromLegacy(false))
        assertEquals("Пока играет песня", KeepScreenMode.label(KeepScreenMode.WHILE_PLAYING))
        assertEquals("Пока открыто приложение", KeepScreenMode.label(KeepScreenMode.WHILE_OPEN))
        assertEquals("Отключено", KeepScreenMode.label(KeepScreenMode.OFF))
    }
}
