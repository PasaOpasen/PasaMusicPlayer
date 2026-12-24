package com.pasa.musicplayer.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class SongEndFadeTest {
    @Test
    fun defaultFadeIsTwoSecondsAndUsesTheSameStepsAsTheTimer() {
        assertEquals(2_000L, SongEndFade.DEFAULT_MS)
        assertEquals(SleepTimer.FADE_OPTIONS_MS, listOf(0L, 1_000L, 2_000L, 3_000L, 5_000L, 10_000L, 15_000L))
        assertEquals(1f, SongEndFade.volume(10_000L, 8_000L, 2_000L))
        assertEquals(0.5f, SongEndFade.volume(10_000L, 9_000L, 2_000L))
        assertEquals(0f, SongEndFade.volume(10_000L, 10_000L, 2_000L))
        assertEquals(1f, SongEndFade.volume(10_000L, 9_000L, 0L))
        assertEquals(1f, SongEndFade.volume(0L, 0L, 2_000L))
        assertEquals(0.25f, SongEndFade.combined(0.25f, 0.8f))
        assertEquals(0.4f, SongEndFade.combined(1f, 0.4f))
    }
}
