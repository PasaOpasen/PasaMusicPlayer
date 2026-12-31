package com.pasa.musicplayer.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class TagPinsTest {
    @Test
    fun pinnedTagsStayFirstInPinOrder() {
        val tags = listOf(
            Tag(1, "день", isSystem = false),
            Tag(2, "ночь", isSystem = false),
            Tag(3, "утро", isSystem = false),
        )
        assertEquals(listOf(3L, 1L, 2L), TagPins.ordered(tags, listOf(3, 1)).map { it.id })
        assertEquals(tags, TagPins.ordered(tags, emptyList()))
    }

    @Test
    fun songWindowKeepsPinnedThenRecentUserTags() {
        val tags = listOf(
            Tag(1, "день", isSystem = false),
            Tag(2, "ночь", isSystem = false),
            Tag(3, "утро", isSystem = false),
            Tag(4, "вечер", isSystem = false),
        )
        assertEquals(
            listOf(3L, 4L, 1L, 2L),
            TagPins.forSongWindow(tags, pinnedIds = listOf(3), recentIds = listOf(4, 3, 1)).map { it.id },
        )
    }

    @Test
    fun songWindowLabelMarksPinnedAndRecentTags() {
        val pinned = Tag(3, "утро", isSystem = false)
        val recent = Tag(4, "вечер", isSystem = false)
        val plain = Tag(1, "день", isSystem = false)
        assertEquals("★ утро", TagPins.songWindowLabel(pinned, pinnedIds = listOf(3), recentIds = listOf(4, 3)))
        assertEquals("◷ вечер", TagPins.songWindowLabel(recent, pinnedIds = listOf(3), recentIds = listOf(4, 3)))
        assertEquals("день", TagPins.songWindowLabel(plain, pinnedIds = listOf(3), recentIds = listOf(4, 3)))
    }

    @Test
    fun pinnedItemsStayFirstWithoutLosingTheRest() {
        val items = listOf("a", "b", "c")
        assertEquals(listOf("c", "a", "b"), PinOrder.first(items, listOf("c")) { it })
        assertEquals(items, PinOrder.first(items, emptyList()) { it })
    }
}
