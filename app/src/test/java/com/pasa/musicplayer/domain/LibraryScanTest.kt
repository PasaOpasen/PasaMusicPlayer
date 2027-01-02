package com.pasa.musicplayer.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LibraryScanTest {
    @Test
    fun progressIsReportedEveryFiftyFilesAndAtTheEnd() {
        assertFalse(LibraryScan.reportProgress(1, 300))
        assertFalse(LibraryScan.reportProgress(49, 300))
        assertTrue(LibraryScan.reportProgress(50, 300))
        assertTrue(LibraryScan.reportProgress(100, 300))
        assertTrue(LibraryScan.reportProgress(300, 300))
        assertFalse(LibraryScan.reportProgress(0, 0))
    }

    @Test
    fun copiesShareOneKeyWhenSizeDateAndDurationMatch() {
        assertEquals(
            LibraryScan.copyKey(10, 20, 30),
            LibraryScan.copyKey(10, 20, 30),
        )
        assertFalse(LibraryScan.copyKey(10, 20, 30) == LibraryScan.copyKey(10, 20, 31))
    }

    @Test
    fun disabledFoldersAreListedButNotHashed() {
        val songs = listOf(
            song(1, mediaStoreId = 1, fingerprint = "a").copy(folder = "Music/Keep"),
            song(2, mediaStoreId = 2, fingerprint = "").copy(folder = "Music/Off/Live"),
        )
        assertTrue(LibraryScan.needsFingerprint("Music/Keep", setOf("Music/Off")))
        assertFalse(LibraryScan.needsFingerprint("Music/Off", setOf("Music/Off")))
        assertFalse(LibraryScan.needsFingerprint("Music/Off/Live", setOf("Music/Off")))
        assertEquals(listOf(1L), LibraryScan.includedSongs(songs, setOf("Music/Off")).map { it.id })
    }

    @Test
    fun presentSongIdsMatchByMediaStoreIdOrFingerprint() {
        val kept = song(1, mediaStoreId = 11, fingerprint = "aaa")
        val moved = song(2, mediaStoreId = 99, fingerprint = "bbb")
        val missing = song(3, mediaStoreId = 33, fingerprint = "ccc")
        val scanned = listOf(
            song(11, mediaStoreId = 11, fingerprint = "aaa"),
            song(22, mediaStoreId = 22, fingerprint = "bbb"),
        )
        assertEquals(
            setOf(1L, 2L),
            LibraryScan.presentSongIds(listOf(kept, moved, missing), scanned),
        )
    }

    private fun song(id: Long, mediaStoreId: Long, fingerprint: String) = Song(
        id = id,
        title = "Song $id",
        artist = "Artist",
        album = "Album",
        durationMs = 60_000L,
        uri = "content://song/$id",
        mediaStoreId = mediaStoreId,
        fingerprint = fingerprint,
    )
}
