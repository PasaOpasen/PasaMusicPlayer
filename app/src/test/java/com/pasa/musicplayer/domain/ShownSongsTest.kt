package com.pasa.musicplayer.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class ShownSongsTest {
    private val song = Song(
        id = 1,
        title = "Band - Night",
        artist = "",
        album = "Album",
        durationMs = 120_000L,
        uri = "content://song/1",
        originalTitle = "Band - Night (Official Video)",
    )

    @Test
    fun cleanedTitleStaysWhenOriginalTitlesAreOff() {
        val shown = ShownSongs.apply(song, guessArtistFromTitle = true, showOriginalTitles = false)
        assertEquals("Night", shown.title)
        assertEquals("Band", shown.artist)
    }

    @Test
    fun originalTitleReturnsAfterArtistGuess() {
        val shown = ShownSongs.apply(song, guessArtistFromTitle = true, showOriginalTitles = true)
        assertEquals("Band - Night (Official Video)", shown.title)
        assertEquals("Band", shown.artist)
    }
}
