package com.pasa.musicplayer.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RemainingListenTest {
    private val songs = listOf(
        song(1, 60_000L),
        song(2, 30_000L),
        song(3, 10_000L),
    )

    @Test
    fun remainingIncludesCurrentLeftoverAndLaterSongs() {
        assertEquals(75_000L, RemainingListen.remainingMs(songs, 1L, 25_000L))
        assertEquals(10_000L, RemainingListen.remainingMs(songs, 3L, 0L))
    }

    @Test
    fun remainingIsMissingWhenCurrentSongIsNotInTheList() {
        assertNull(RemainingListen.remainingMs(songs, 9L, 0L))
        assertNull(RemainingListen.remainingMs(songs, null, 0L))
    }

    private fun song(id: Long, durationMs: Long) = Song(
        id = id,
        title = "Song $id",
        artist = "Artist",
        album = "Album",
        durationMs = durationMs,
        uri = "content://song/$id",
    )
}
