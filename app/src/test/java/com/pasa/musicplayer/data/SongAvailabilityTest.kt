package com.pasa.musicplayer.data

import com.pasa.musicplayer.domain.Song
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class SongAvailabilityTest {
    @Test
    fun filePathIsCheckedWithoutOpeningTheSong() {
        val file = File.createTempFile("pasa-song", ".mp3")
        try {
            val song = song(1, file.absolutePath)
            assertTrue(SongAvailability.isAvailable(song))
            assertTrue(file.delete())
            assertFalse(SongAvailability.isAvailable(song))
        } finally {
            file.delete()
        }
    }

    @Test
    fun laterScanRechecksOnlyRequestedSongs() {
        val kept = File.createTempFile("pasa-kept", ".mp3")
        val gone = File.createTempFile("pasa-gone", ".mp3")
        try {
            val first = song(1, kept.absolutePath)
            val second = song(2, gone.absolutePath)
            assertTrue(gone.delete())
            val previous = setOf(1L)
            val missing = SongAvailability.unavailableIds(
                songs = listOf(first, second),
                previous = previous,
                checkIds = setOf(2L),
            )
            assertEquals(setOf(1L, 2L), missing)
            val unchanged = SongAvailability.unavailableIds(
                songs = listOf(first, second),
                previous = missing,
                checkIds = emptySet(),
            )
            assertEquals(missing, unchanged)
        } finally {
            kept.delete()
            gone.delete()
        }
    }

    private fun song(id: Long, path: String) = Song(
        id = id,
        title = "Song $id",
        artist = "Artist",
        album = "Album",
        durationMs = 1_000L,
        uri = "content://song/$id",
        path = path,
    )
}
