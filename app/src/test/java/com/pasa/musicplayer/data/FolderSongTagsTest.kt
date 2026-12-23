package com.pasa.musicplayer.data

import com.pasa.musicplayer.domain.MusicLibrary
import com.pasa.musicplayer.domain.Song
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FolderSongTagsTest {
    @Test
    fun exportedTagsLoadOntoMatchingSong() {
        val source = MusicLibrary()
        val song = song(1, "Night", "abc")
        source.replaceSongs(listOf(song))
        val stored = source.songs().single()
        val tag = source.createTag("ночь")
        source.addTagToSong(stored.id, tag.id)
        source.setSongRating(stored.id, "8/10")

        val encoded = FolderSongTags.encode(
            songs = source.songs(),
            fileNames = mapOf(stored.id to "001 - Artist - Night.mp3"),
        ) { current ->
            source.tagsForSong(current.id).filter { !it.isAutomatic }.map { it.name }
        }

        val restored = MusicLibrary()
        restored.replaceSongs(listOf(song.copy(id = 9, mediaStoreId = 9, fingerprint = "abc")))
        val applied = FolderSongTags.apply(restored, encoded)

        val restoredSong = restored.songs().single()
        assertEquals(1, applied)
        assertTrue(restored.tagsForSong(restoredSong.id).any { it.name == "ночь" })
        assertTrue(restored.tagsForSong(restoredSong.id).any { it.name == "8/10" })
    }

    @Test
    fun brokenFileMissingSongAndBadTagsDoNotBreakLibrary() {
        val library = MusicLibrary()
        val song = song(1, "Keep", "keep-fingerprint")
        library.replaceSongs(listOf(song))
        val storedId = library.songs().single().id
        val existing = library.createTag("своё")
        library.addTagToSong(storedId, existing.id)
        library.setSongRating(storedId, "4/10")

        assertEquals(0, FolderSongTags.apply(library, "{not json"))
        assertEquals(0, FolderSongTags.apply(library, """{"format": 99, "songs": []}"""))

        val mixed = """
            {
              "format": 1,
              "songs": [
                {
                  "fingerprint": "missing",
                  "file": "gone.mp3",
                  "title": "Gone",
                  "artist": "Nobody",
                  "album": "",
                  "durationMs": 1000,
                  "tags": ["призрак"]
                },
                {
                  "fingerprint": "keep-fingerprint",
                  "file": "keep.mp3",
                  "title": "Keep",
                  "artist": "Artist",
                  "album": "Album",
                  "durationMs": 120000,
                  "tags": ["", "до 1 минуты", "11/10", "  ночь  ", "${"x".repeat(80)}"]
                }
              ]
            }
        """.trimIndent()

        val applied = FolderSongTags.apply(library, mixed)
        val tags = library.tagsForSong(storedId).map { it.name }
        assertEquals(1, applied)
        assertTrue(tags.contains("своё"))
        assertTrue(tags.contains("ночь"))
        assertTrue(tags.contains("4/10"))
        assertTrue(tags.none { it == "призрак" })
        assertTrue(library.tags().none { it.name == "11/10" })
        assertTrue(library.songs().any { it.id == storedId })
    }

    private fun song(id: Long, title: String, fingerprint: String) = Song(
        id = id,
        title = title,
        artist = "Artist",
        album = "Album",
        durationMs = 120_000L,
        uri = "content://song/$id",
        path = "/music/$title.mp3",
        folder = "/music",
        mediaStoreId = id,
        fingerprint = fingerprint,
    )
}
