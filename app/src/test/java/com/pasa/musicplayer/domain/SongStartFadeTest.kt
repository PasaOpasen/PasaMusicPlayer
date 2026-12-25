package com.pasa.musicplayer.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class SongStartFadeTest {
    @Test
    fun fadeInStartsQuietAndReachesFullVolume() {
        assertEquals(0L, SongStartFade.DEFAULT_MS)
        assertEquals(1f, SongStartFade.volume(0L, 0L))
        assertEquals(0f, SongStartFade.volume(0L, 2_000L))
        assertEquals(0.5f, SongStartFade.volume(1_000L, 2_000L))
        assertEquals(1f, SongStartFade.volume(2_000L, 2_000L))
        assertEquals(0.25f, SongEndFade.combined(1f, 0.25f, 0.8f))
    }
}
