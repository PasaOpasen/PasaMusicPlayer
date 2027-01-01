package com.pasa.musicplayer.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class VolumeKeySkipTest {
    @Test
    fun volumeUpGoesToTheNextSongAndVolumeDownGoesToThePrevious() {
        assertEquals(VolumeKeySkip.NEXT, VolumeKeySkip.direction(heldVolume = 5, newVolume = 6))
        assertEquals(VolumeKeySkip.PREVIOUS, VolumeKeySkip.direction(heldVolume = 5, newVolume = 4))
        assertEquals(VolumeKeySkip.NONE, VolumeKeySkip.direction(heldVolume = 5, newVolume = 5))
    }

    @Test
    fun heldVolumeStaysAwayFromTheEdgesSoBothKeysStillChangeIt() {
        assertEquals(1, VolumeKeySkip.holdVolume(current = 0, max = 15))
        assertEquals(14, VolumeKeySkip.holdVolume(current = 15, max = 15))
        assertEquals(7, VolumeKeySkip.holdVolume(current = 7, max = 15))
    }
}
