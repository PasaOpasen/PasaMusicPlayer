package com.pasa.musicplayer.data

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class SessionArtworkTest {
    @Test
    fun songWithoutPicturePublishesPlaceholderInsteadOfPreviousArtwork() {
        val previous = byteArrayOf(1, 2, 3, 4)
        val published = SessionArtwork.bytes(
            embedded = null,
            generateSoundCover = false,
            generated = previous,
        )
        assertArrayEquals(SongArtwork.placeholderBytes(), published)
        assertFalse(published.contentEquals(previous))
    }

    @Test
    fun soundCoverPublishesGeneratedPatternWhenSongHasNoPicture() {
        val generated = byteArrayOf(9, 8, 7, 6)
        val published = SessionArtwork.bytes(
            embedded = null,
            generateSoundCover = true,
            generated = generated,
        )
        assertArrayEquals(generated, published)
    }
}
