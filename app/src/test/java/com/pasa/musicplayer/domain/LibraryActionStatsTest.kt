package com.pasa.musicplayer.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class LibraryActionStatsTest {
    @Test
    fun eachSongTagAssignmentAndRemovalCounts() {
        val before = mapOf(
            1L to setOf(10L),
            2L to setOf(10L, 11L),
        )
        val after = mapOf(
            1L to setOf(10L, 11L),
            2L to setOf(11L),
            3L to setOf(10L),
        )
        val (assigned, removed) = LibraryActionStats.tagDelta(before, after)
        assertEquals(2, assigned)
        assertEquals(1, removed)
    }

    @Test
    fun unchangedTagsDoNotCount() {
        val tags = mapOf(1L to setOf(10L, 11L))
        val (assigned, removed) = LibraryActionStats.tagDelta(tags, tags)
        assertEquals(0, assigned)
        assertEquals(0, removed)
    }
}
