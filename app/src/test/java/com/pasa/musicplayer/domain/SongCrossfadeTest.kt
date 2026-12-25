package com.pasa.musicplayer.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SongCrossfadeTest {
    @Test
    fun mixMovesFromOutgoingToIncoming() {
        assertEquals(1f to 0f, SongCrossfade.mix(0L, 5_000L))
        assertEquals(0.5f to 0.5f, SongCrossfade.mix(2_500L, 5_000L))
        assertEquals(0f to 1f, SongCrossfade.mix(5_000L, 5_000L))
        assertEquals(0f to 1f, SongCrossfade.mix(100L, 0L))
    }

    @Test
    fun overlapStartsOnlyWhenOptionIsOnAndJoinIsClean() {
        assertTrue(
            SongCrossfade.canOverlap(
                enabled = true,
                fadeMs = 5_000L,
                gapMs = 0L,
                timerPausesAtEnd = false,
                repeatOne = false,
                hasNext = true,
                isPlaying = true,
            ),
        )
        assertFalse(
            SongCrossfade.canOverlap(
                enabled = false,
                fadeMs = 5_000L,
                gapMs = 0L,
                timerPausesAtEnd = false,
                repeatOne = false,
                hasNext = true,
                isPlaying = true,
            ),
        )
        assertFalse(
            SongCrossfade.canOverlap(
                enabled = true,
                fadeMs = 5_000L,
                gapMs = 1_000L,
                timerPausesAtEnd = false,
                repeatOne = false,
                hasNext = true,
                isPlaying = true,
            ),
        )
        assertFalse(
            SongCrossfade.canOverlap(
                enabled = true,
                fadeMs = 5_000L,
                gapMs = 0L,
                timerPausesAtEnd = true,
                repeatOne = false,
                hasNext = true,
                isPlaying = true,
            ),
        )
        assertFalse(
            SongCrossfade.canOverlap(
                enabled = true,
                fadeMs = 5_000L,
                gapMs = 0L,
                timerPausesAtEnd = false,
                repeatOne = true,
                hasNext = true,
                isPlaying = true,
            ),
        )
        assertTrue(SongCrossfade.inWindow(4_000L, 5_000L))
        assertFalse(SongCrossfade.inWindow(6_000L, 5_000L))
        assertFalse(SongCrossfade.inWindow(0L, 5_000L))
    }
}
