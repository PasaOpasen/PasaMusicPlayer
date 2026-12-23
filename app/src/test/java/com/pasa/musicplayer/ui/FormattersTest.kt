package com.pasa.musicplayer.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FormattersTest {
    @Test
    fun formatsSongCountWithTotalDuration() {
        assertEquals("3 песен · 12:00", formatSongCount(3, 12 * 60_000L))
    }

    @Test
    fun formatsMinutesAndSeconds() {
        assertEquals("0:00", formatDuration(0))
        assertEquals("4:05", formatDuration(4 * 60_000L + 5_000L))
        assertEquals("1:01:01", formatDuration(3_661_000L))
    }

    @Test
    fun parsesMinuteBounds() {
        assertEquals(300_000L, parseMinutesToMs("5"))
        assertNull(parseMinutesToMs("1,5"))
        assertNull(parseMinutesToMs("1.5"))
        assertEquals("15", wholeMinuteText("1,5 мин"))
        assertNull(parseMinutesToMs(""))
        assertNull(parseMinutesToMs("abc"))
        assertNull(parseMinutesToMs("-1"))
    }
}
