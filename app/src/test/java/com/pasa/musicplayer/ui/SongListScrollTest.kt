package com.pasa.musicplayer.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SongListScrollTest {
    @Test
    fun fullyVisibleSongNeedsNoShift() {
        assertTrue(SongListScroll.fullyVisible(0, 80, 0, 400))
        assertTrue(SongListScroll.fullyVisible(120, 80, 0, 400))
        assertEquals(0, SongListScroll.deltaToReveal(120, 80, 0, 400))
    }

    @Test
    fun clippedSongShiftsJustEnoughToBecomeFullyVisible() {
        assertFalse(SongListScroll.fullyVisible(-20, 80, 0, 400))
        assertEquals(-20, SongListScroll.deltaToReveal(-20, 80, 0, 400))
        assertFalse(SongListScroll.fullyVisible(360, 80, 0, 400))
        assertEquals(40, SongListScroll.deltaToReveal(360, 80, 0, 400))
    }

    @Test
    fun jumpPlacesSongNearTheMiddle() {
        assertEquals(160, SongListScroll.centerShift(400, 80))
        assertEquals(0, SongListScroll.centerShift(80, 80))
        assertEquals(0, SongListScroll.centerShift(60, 80))
    }
}
