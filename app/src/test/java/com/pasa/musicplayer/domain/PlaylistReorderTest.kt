package com.pasa.musicplayer.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PlaylistReorderTest {
    @Test
    fun movesPlayingSongToFrontWithoutChangingTheSet() {
        val moves = PlaylistReorder.moves(
            currentIds = listOf("a", "b", "c", "d"),
            targetIds = listOf("c", "a", "d", "b"),
        )
        requireNotNull(moves)
        val order = mutableListOf("a", "b", "c", "d")
        moves.forEach { (from, to) ->
            val item = order.removeAt(from)
            order.add(to, item)
        }
        assertEquals(listOf("c", "a", "d", "b"), order)
    }

    @Test
    fun differentSongsCannotBeReorderedInPlace() {
        assertNull(
            PlaylistReorder.moves(
                currentIds = listOf("a", "b"),
                targetIds = listOf("a", "c"),
            ),
        )
    }
}
