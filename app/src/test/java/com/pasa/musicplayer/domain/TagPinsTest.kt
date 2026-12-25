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
    fun pinnedItemsStayFirstWithoutLosingTheRest() {
        val items = listOf("a", "b", "c")
        assertEquals(listOf("c", "a", "b"), PinOrder.first(items, listOf("c")) { it })
        assertEquals(items, PinOrder.first(items, emptyList()) { it })
    }
}
