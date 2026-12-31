package com.pasa.musicplayer.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class SongDetailsTest {
    @Test
    fun lineJoinsKnownDetails() {
        val song = Song(
            id = 1,
            title = "Night",
            artist = "Artist",
            album = "Album",
            durationMs = 120_000L,
            uri = "content://song/1",
            path = "/Music/night.mp3",
            sizeBytes = 1_920_000L,
            mimeType = "audio/mpeg",
            year = 1999,
            genre = "Rock",
        )
        assertEquals("MP3 · 128 кбит/с · 1999 · Rock", SongDetails.line(song))
    }
}
