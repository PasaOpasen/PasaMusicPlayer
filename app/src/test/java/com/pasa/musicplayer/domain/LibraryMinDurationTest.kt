package com.pasa.musicplayer.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LibraryMinDurationTest {
    @Test
    fun parsesWholeSecondsFromZero() {
        assertEquals(0, LibraryMinDuration.parseSeconds("0"))
        assertEquals(15, LibraryMinDuration.parseSeconds("15"))
        assertNull(LibraryMinDuration.parseSeconds(""))
        assertNull(LibraryMinDuration.parseSeconds("1.5"))
        assertNull(LibraryMinDuration.parseSeconds("-1"))
    }

    @Test
    fun shorterSongsStayOutOfTheLibraryFilter() {
        assertTrue(LibraryMinDuration.included(0L, 0))
        assertFalse(LibraryMinDuration.included(14_000L, 15))
        assertTrue(LibraryMinDuration.included(15_000L, 15))
        assertEquals(15_000L, LibraryMinDuration.minDurationMs(15))
    }
}
