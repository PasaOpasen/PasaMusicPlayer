package com.pasa.musicplayer.data

import com.pasa.musicplayer.domain.MusicLibrary
import com.pasa.musicplayer.domain.Song
import com.pasa.musicplayer.domain.SongFilter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LibraryBackupTest {
    @Test
    fun backupRoundTripRestoresTagsQueuesAndStations() {
        val source = MusicLibrary()
        val song = Song(
            id = 1,
            title = "Night",
            artist = "Artist",
            album = "Album",
            durationMs = 120_000L,
            uri = "content://song/1",
            fingerprint = "abc123fingerprint0001",
        )
        source.replaceSongs(listOf(song))
        val storedId = source.songs().single().id
        val tag = source.createTag("ночь")
        source.addTagToSong(storedId, tag.id)
        source.setSongRating(storedId, "9/10")
        val queue = source.createQueue("Вечер")
        source.replaceQueueSongs(queue.id, listOf(storedId))
        source.createStation("Ночные", SongFilter(requiredTagIds = setOf(tag.id)))

        val encoded = LibraryBackup.encode(source)
        val restored = MusicLibrary()
        restored.replaceSongs(listOf(song.copy(id = 7, mediaStoreId = 7)))
        LibraryBackup.restore(restored, encoded)

        val restoredSong = restored.songs().single()
        assertTrue(restored.tagsForSong(restoredSong.id).any { it.name == "ночь" })
        assertTrue(restored.tagsForSong(restoredSong.id).any { it.name == "9/10" })
        assertTrue(restored.tagsForSong(restoredSong.id).none { it.name == "нет оценки" })
        assertEquals(listOf(restoredSong.id), restored.queues().first { it.name == "Вечер" }.songIds)
        assertEquals("Ночные", restored.stations().single().name)
        assertTrue(restored.stations().single().songIds.contains(restoredSong.id))
    }
}
