package com.pasa.musicplayer.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FoldersTest {
    private val songs = listOf(
        song(1, "Music/Rock"),
        song(2, "Music/Rock/Live"),
        song(3, "Music/Jazz"),
    )

    @Test
    fun listsChildFoldersAndRecursiveSongs() {
        assertEquals(listOf("Music"), Folders.childFolders(songs, ""))
        assertEquals(listOf("Music/Jazz", "Music/Rock"), Folders.childFolders(songs, "Music"))
        assertEquals(listOf(1L, 2L), Folders.songsIn(songs, "Music/Rock", recursive = true).map { it.id })
        assertEquals(listOf(1L), Folders.songsIn(songs, "Music/Rock", recursive = false).map { it.id })
        assertTrue(Folders.isInside("Music/Rock/Live", "Music/Rock", recursive = true))
        assertFalse(Folders.isInside("Music/Jazz", "Music/Rock", recursive = true))
        assertEquals("Music/Rock/Live", Folders.normalize("Music/Rock/Live"))
        assertEquals("Live", Folders.name("Music/Rock/Live"))
        assertEquals(
            listOf("Папки" to "", "Music" to "Music", "Rock" to "Music/Rock", "Live" to "Music/Rock/Live"),
            Folders.crumbs("Music/Rock/Live"),
        )
    }

    @Test
    fun excludedFolderHidesItselfAndNestedSongs() {
        val excluded = setOf("Music/Rock")
        assertEquals(listOf(3L), Folders.librarySongs(songs, excluded).map { it.id })
        assertFalse(Folders.folderIncluded("Music/Rock/Live", excluded))
        assertTrue(Folders.folderIncluded("Music/Jazz", excluded))
        assertEquals(
            listOf("Music", "Music/Jazz", "Music/Rock", "Music/Rock/Live"),
            Folders.libraryFolders(songs, excluded),
        )
        assertEquals(listOf("Music"), Folders.searchFolders(songs, "mus"))
        assertEquals(listOf("Music/Jazz"), Folders.searchFolders(songs, "jazz"))
        assertEquals(
            listOf("Music", "Music/Jazz", "Music/Rock", "Music/Rock/Live"),
            Folders.libraryFolders(songs, setOf("Music/Empty")),
        )
        assertEquals(0 to 3, Folders.songCounts(songs, "Music"))
        assertEquals(1 to 2, Folders.songCounts(songs, "Music/Rock"))
        assertEquals("3 песен", Folders.settingsCountLabel(3, 3))
        assertEquals("1 здесь · 2 с вложенными", Folders.settingsCountLabel(1, 2))
        val counts = Folders.folderSongCounts(songs)
        Folders.libraryFolders(songs).forEach { folder ->
            assertEquals(Folders.songCounts(songs, folder), counts[folder])
        }
        assertEquals(Folders.libraryFolders(songs), counts.keys.sortedBy { it.lowercase() })
    }

    @Test
    fun foldersWithoutSongsAreOmitted() {
        assertEquals(
            listOf("Music", "Music/Jazz", "Music/Rock", "Music/Rock/Live"),
            Folders.libraryFolders(songs),
        )
        assertFalse(Folders.libraryFolders(songs).contains("Music/Empty"))
        assertEquals(emptyList<String>(), Folders.libraryFolders(emptyList(), setOf("Music/Empty")))
    }

    @Test
    fun sortsFoldersAndShowsDirectAndNestedCounts() {
        assertEquals(
            listOf("Music/Jazz", "Music/Rock"),
            Folders.sortFolders(listOf("Music/Rock", "Music/Jazz"), songs, FolderSortKey.NAME, true),
        )
        assertEquals(
            listOf("Music/Rock", "Music/Jazz"),
            Folders.sortFolders(listOf("Music/Jazz", "Music/Rock"), songs, FolderSortKey.SONG_COUNT, false),
        )
        assertEquals("2 песен · 0:02", Folders.countsLabel(2, 2, 2_000L))
        assertEquals("1 здесь · 2 с вложенными · 0:02", Folders.countsLabel(1, 2, 2_000L))
    }

    @Test
    fun sortsFolderSongsByNameUnlessDurationIsSelected() {
        val tracks = listOf(
            song(1, "Music", title = "Zebra", durationMs = 1_000L),
            song(2, "Music", title = "Alpha", durationMs = 3_000L),
            song(3, "Music", title = "Middle", durationMs = 2_000L),
        )
        assertEquals(
            listOf("Alpha", "Middle", "Zebra"),
            Folders.sortSongs(tracks, FolderSortKey.NAME, true).map { it.title },
        )
        assertEquals(
            listOf("Alpha", "Middle", "Zebra"),
            Folders.sortSongs(tracks, FolderSortKey.SONG_COUNT, true).map { it.title },
        )
        assertEquals(
            listOf("Zebra", "Middle", "Alpha"),
            Folders.sortSongs(tracks, FolderSortKey.SONG_COUNT, false).map { it.title },
        )
        assertEquals(
            listOf("Zebra", "Middle", "Alpha"),
            Folders.sortSongs(tracks, FolderSortKey.DURATION, true).map { it.title },
        )
        assertEquals(
            listOf("Alpha", "Middle", "Zebra"),
            Folders.sortSongs(tracks, FolderSortKey.DURATION, false).map { it.title },
        )
    }

    private fun song(
        id: Long,
        folder: String,
        title: String = "Song $id",
        durationMs: Long = 1_000L,
    ) = Song(
        id = id,
        title = title,
        artist = "Artist",
        album = "Album",
        durationMs = durationMs,
        uri = "content://song/$id",
        folder = folder,
    )
}
