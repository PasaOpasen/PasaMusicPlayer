package com.pasa.musicplayer.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class PlaylistOrderTest {
    private data class Item(val name: String, val count: Int, val durationMs: Long, val pinned: Boolean)

    private val items = listOf(
        Item("Бета", 2, 20_000L, pinned = true),
        Item("Альфа", 5, 10_000L, pinned = true),
        Item("Гамма", 1, 40_000L, pinned = false),
        Item("Дельта", 4, 30_000L, pinned = false),
    )

    @Test
    fun savedOrderStaysUnchanged() {
        assertEquals(
            items,
            PlaylistOrder.sorted(
                items,
                PlaylistSort.SAVED,
                ascending = true,
                pinned = { it.pinned },
                name = { it.name },
                count = { it.count },
                durationMs = { it.durationMs },
            ),
        )
    }

    @Test
    fun nameSortKeepsPinnedAboveTheRest() {
        val sorted = PlaylistOrder.sorted(
            items,
            PlaylistSort.NAME,
            ascending = true,
            pinned = { it.pinned },
            name = { it.name },
            count = { it.count },
            durationMs = { it.durationMs },
        )
        assertEquals(listOf("Альфа", "Бета", "Гамма", "Дельта"), sorted.map { it.name })
    }

    @Test
    fun countSortDescendingKeepsPinnedGroupSeparate() {
        val sorted = PlaylistOrder.sorted(
            items,
            PlaylistSort.COUNT,
            ascending = false,
            pinned = { it.pinned },
            name = { it.name },
            count = { it.count },
            durationMs = { it.durationMs },
        )
        assertEquals(listOf("Альфа", "Бета", "Дельта", "Гамма"), sorted.map { it.name })
    }
}
