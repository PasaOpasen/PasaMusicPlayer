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

    @Test
    fun parsesRatingBoundsAndFileSize() {
        assertEquals("7", ratingBoundText("7"))
        assertEquals("10", ratingBoundText("15"))
        assertEquals("", ratingBoundText("0"))
        assertEquals(8, parseRatingBound("8"))
        assertNull(parseRatingBound(""))
        assertEquals("512 КБ", formatFileSize(512 * 1024L))
        assertEquals("1,5 МБ", formatFileSize((1.5 * 1024 * 1024).toLong()))
        assertEquals("", formatFileSize(0))
    }

    @Test
    fun listSummaryAddsRemainingTimeOnlyWhenAsked() {
        val songs = listOf(
            com.pasa.musicplayer.domain.Song(1, "A", "Artist", "Album", 60_000L, "content://1"),
            com.pasa.musicplayer.domain.Song(2, "B", "Artist", "Album", 30_000L, "content://2"),
        )
        assertEquals("2 песен · 1:30", formatListSummary(songs, 1L, 10_000L, false))
        assertEquals("2 песен · 1:30 · осталось 1:20", formatListSummary(songs, 1L, 10_000L, true))
        assertEquals("2 песен · 1:30", formatListSummary(songs, 9L, 10_000L, true))
    }
}
