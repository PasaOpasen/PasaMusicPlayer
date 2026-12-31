package com.pasa.musicplayer.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class PlaybackSpeedsTest {
    @Test
    fun nextCyclesThroughTheSixSpeeds() {
        assertEquals(0.75f, PlaybackSpeeds.next(0.5f))
        assertEquals(1f, PlaybackSpeeds.next(0.75f))
        assertEquals(1.25f, PlaybackSpeeds.next(1f))
        assertEquals(1.5f, PlaybackSpeeds.next(1.25f))
        assertEquals(2f, PlaybackSpeeds.next(1.5f))
        assertEquals(0.5f, PlaybackSpeeds.next(2f))
    }

    @Test
    fun unknownSpeedSnapsToTheNearestAllowedValue() {
        assertEquals(1f, PlaybackSpeeds.normalize(1.1f))
        assertEquals("0.5×", PlaybackSpeeds.label(0.5f))
        assertEquals("0.75×", PlaybackSpeeds.label(0.75f))
        assertEquals("1×", PlaybackSpeeds.label(1f))
        assertEquals("1.5×", PlaybackSpeeds.label(1.5f))
        assertEquals("2×", PlaybackSpeeds.label(2f))
    }
}
