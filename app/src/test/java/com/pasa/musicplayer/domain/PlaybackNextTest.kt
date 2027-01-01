package com.pasa.musicplayer.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PlaybackNextTest {
    private val ids = listOf(1L, 2L, 3L)

    @Test
    fun plainOrderUsesTheFollowingSong() {
        assertEquals(2L, PlaybackNext.nextSongId(ids, 1L))
        assertEquals(3L, PlaybackNext.nextSongId(ids, 2L))
    }

    @Test
    fun shuffleOrderUsesThePlayerOrder() {
        val shuffled = listOf(3L, 1L, 2L)
        assertEquals(1L, PlaybackNext.nextSongId(ids, 3L, shuffleOrder = shuffled))
        assertEquals(2L, PlaybackNext.nextSongId(ids, 1L, shuffleOrder = shuffled))
    }

    @Test
    fun repeatAllWrapsAndRepeatOffStops() {
        assertEquals(1L, PlaybackNext.nextSongId(ids, 3L, repeatMode = PlaybackNext.REPEAT_ALL))
        assertNull(PlaybackNext.nextSongId(ids, 3L, repeatMode = PlaybackNext.REPEAT_OFF))
        val shuffled = listOf(2L, 3L, 1L)
        assertEquals(
            2L,
            PlaybackNext.nextSongId(
                ids,
                1L,
                shuffleOrder = shuffled,
                repeatMode = PlaybackNext.REPEAT_ALL,
            ),
        )
        assertNull(
            PlaybackNext.nextSongId(
                ids,
                1L,
                shuffleOrder = shuffled,
                repeatMode = PlaybackNext.REPEAT_ONE,
            ),
        )
    }
}
