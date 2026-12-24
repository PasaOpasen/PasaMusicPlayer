package com.pasa.musicplayer.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaylistEditTest {
    @Test
    fun addingASongKeepsTheExistingOrder() {
        val current = listOf("a", "b", "c")
        val target = listOf("a", "b", "c", "d")
        val ops = PlaylistEdit.ops(current, target)
        requireNotNull(ops)
        assertEquals(target, PlaylistEdit.apply(current, ops))
        assertTrue(ops.single() is PlaylistEdit.Op.Insert)
    }

    @Test
    fun removingAnotherSongDoesNotTouchTheRest() {
        val current = listOf("a", "b", "c")
        val target = listOf("a", "c")
        val ops = PlaylistEdit.ops(current, target)
        requireNotNull(ops)
        assertEquals(target, PlaylistEdit.apply(current, ops))
        assertEquals(listOf(PlaylistEdit.Op.Remove(1)), ops)
    }

    @Test
    fun removingTheCurrentSongLeavesTheFollowingSongs() {
        val current = listOf("a", "b", "c")
        val target = listOf("a", "c")
        assertEquals(target, PlaylistEdit.apply(current, PlaylistEdit.ops(current, target)!!))
    }

    @Test
    fun restoringASongPutsItBackAndKeepsTheCurrentSong() {
        val current = listOf("a", "c")
        val target = listOf("a", "b", "c")
        val ops = PlaylistEdit.ops(current, target)
        requireNotNull(ops)
        assertEquals(target, PlaylistEdit.apply(current, ops))
    }

    @Test
    fun replacingTheQueueKeepsSharedSongsInTheNewOrder() {
        val current = listOf("a", "b", "c", "d")
        val target = listOf("d", "c", "e")
        val ops = PlaylistEdit.ops(current, target)
        requireNotNull(ops)
        assertEquals(target, PlaylistEdit.apply(current, ops))
    }

    @Test
    fun duplicateSongsFallBackToAFullReload() {
        assertNull(PlaylistEdit.ops(listOf("a", "a"), listOf("a")))
        assertNull(PlaylistEdit.ops(listOf("a"), listOf("a", "a")))
    }

    @Test
    fun shuffleKeepsTheSameSongsAndCanReorderAroundTheCurrentOne() {
        val current = listOf("a", "b", "c", "d")
        val target = listOf("c", "a", "d", "b")
        assertTrue(PlaylistEdit.sameMembers(current, target))
        assertEquals(listOf("c", "a") to listOf("b"), PlaylistEdit.reorderAround(target, "d"))
        assertTrue(PlaylistEdit.ops(current, target)!!.size > 1)
    }
}
