package com.pasa.musicplayer.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class SongGapTest {
    @Test
    fun gapOptionsStayOnTheAllowedSteps() {
        assertEquals(listOf(0L, 500L, 1_000L, 2_000L, 3_000L), SongGap.OPTIONS_MS)
        assertEquals(0L, SongGap.normalize(-1L))
        assertEquals(500L, SongGap.normalize(400L))
        assertEquals(1_000L, SongGap.normalize(900L))
        assertEquals(3_000L, SongGap.normalize(9_000L))
    }

    @Test
    fun gapLabelsAndHiddenUnavailableSongs() {
        assertEquals("Отсутствует", SongGap.label(0L))
        assertEquals("0,5 секунды", SongGap.label(500L))
        assertEquals("1 секунда", SongGap.label(1_000L))
        assertEquals("2 секунды", SongGap.label(2_000L))
        assertEquals("3 секунды", SongGap.label(3_000L))
        val songs = listOf(song(1), song(2), song(3))
        assertEquals(listOf(1L, 3L), displaySongs(songs, false, setOf(2L)).map { it.id })
        assertEquals(songs, displaySongs(songs, true, setOf(2L)))
    }

    private fun song(id: Long) = Song(
        id = id,
        title = "Song $id",
        artist = "Artist",
        album = "",
        durationMs = 1_000L,
        uri = "file://$id",
    )
}
