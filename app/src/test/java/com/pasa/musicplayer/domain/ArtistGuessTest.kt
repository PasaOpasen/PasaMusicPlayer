package com.pasa.musicplayer.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ArtistGuessTest {
    @Test
    fun splitsNormalizedTitleOnDashAndRelatedSigns() {
        assertEquals("Ogan" to "Night Drive", ArtistGuess.split("Ogan - Night Drive"))
        assertEquals("Ogan" to "Night Drive", ArtistGuess.split("Ogan – Night Drive"))
        assertEquals("Ogan" to "Night Drive", ArtistGuess.split("Ogan — Night Drive"))
        assertEquals("AC-DC" to "Thunderstruck", ArtistGuess.split("AC-DC - Thunderstruck"))
        assertEquals("DaniLeigh, G-Eazy" to "Cravin", ArtistGuess.split("DaniLeigh, G-Eazy - Cravin"))
        assertEquals("HOYO-MiX" to "Fontaine", ArtistGuess.split("HOYO-MiX - Fontaine"))
        assertEquals("Би-2" to "Шамбала", ArtistGuess.split("Би-2 - Шамбала"))
        assertEquals(
            "Nxxkz, -Prey, Silo, MC Gw" to "BREGA DO LOVE (SLOWED)",
            ArtistGuess.split("Nxxkz, -Prey, Silo, MC Gw - BREGA DO LOVE (SLOWED)"),
        )
        assertNull(ArtistGuess.split("Night Drive"))
        assertNull(ArtistGuess.split(" - Night Drive"))
        assertNull(ArtistGuess.split("Ogan - "))
        assertNull(ArtistGuess.split("Ogan- Night Drive"))
        assertNull(ArtistGuess.split("AC-DC"))
    }

    @Test
    fun guessesArtistOnlyForUnknownArtistWhenEnabled() {
        val unknown = song("Ogan - Night Drive", artist = "unknown")
        val guessed = ArtistGuess.apply(unknown, enabled = true)
        assertEquals("Night Drive", guessed.title)
        assertEquals("Ogan", guessed.artist)

        val known = song("Ogan - Night Drive", artist = "Ogan")
        assertEquals(known, ArtistGuess.apply(known, enabled = true))
        assertEquals(unknown, ArtistGuess.apply(unknown, enabled = false))

        val stillUnknown = song("unknown - Night Drive", artist = "")
        assertEquals(stillUnknown, ArtistGuess.apply(stillUnknown, enabled = true))
    }

    private fun song(title: String, artist: String) = Song(
        id = 1,
        title = title,
        artist = artist,
        album = "Album",
        durationMs = 60_000L,
        uri = "content://song/1",
    )
}
