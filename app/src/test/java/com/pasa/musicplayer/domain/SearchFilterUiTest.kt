package com.pasa.musicplayer.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchFilterUiTest {
    @Test
    fun activeCountIgnoresTitleAndCountsPanelParameters() {
        val filter = SongFilter(
            titleQuery = "night",
            maxDurationMs = 180_000L,
            minRating = 7,
            matchAnyRequiredTag = true,
            requiredTagIds = setOf(1L, 2L),
            excludedTagIds = setOf(3L),
        )
        assertEquals(6, SearchFilterUi.activeCount(filter))
        assertEquals(0, SearchFilterUi.activeCount(SongFilter(titleQuery = "night")))
        assertEquals("9+", SearchFilterUi.badgeText(12))
    }

    @Test
    fun userTagsKeepPinnedThenRecentThenSortedRest() {
        val tags = listOf(
            Tag(1, "день", isSystem = false),
            Tag(2, "ночь", isSystem = false),
            Tag(3, "утро", isSystem = false),
            Tag(4, "вечер", isSystem = false),
        )
        val ordered = SearchFilterUi.orderedUserTags(
            tags = tags,
            pinnedIds = listOf(3),
            recentIds = listOf(4, 3),
            counts = mapOf(1L to 1, 2L to 8, 3L to 2, 4L to 3),
            bySongCount = false,
            ascending = true,
            query = "",
        )
        assertEquals(listOf(3L, 4L, 1L, 2L), ordered.map { it.id })
        assertEquals(
            listOf(3L, 4L),
            SearchFilterUi.leadUserTags(ordered, listOf(3), listOf(4, 3)).map { it.id },
        )
        assertEquals(
            listOf("Д" to listOf(1L), "Н" to listOf(2L)),
            SearchFilterUi.letterGroups(
                SearchFilterUi.restUserTags(ordered, listOf(3), listOf(4, 3)),
            ).map { group -> group.first to group.second.map { it.id } },
        )
    }

    @Test
    fun userTagSearchAndSongCountSortStayInsideTheRest() {
        val tags = listOf(
            Tag(1, "день", isSystem = false),
            Tag(2, "ночь", isSystem = false),
            Tag(3, "утро", isSystem = false),
        )
        val ordered = SearchFilterUi.orderedUserTags(
            tags = tags,
            pinnedIds = emptyList(),
            recentIds = emptyList(),
            counts = mapOf(1L to 1, 2L to 8, 3L to 2),
            bySongCount = true,
            ascending = false,
            query = "н",
        )
        assertEquals(listOf(2L, 1L), ordered.map { it.id })
    }

    @Test
    fun presetsAndBoundHintsMatchExistingFields() {
        assertTrue(SearchFilterUi.shorterThanThreeMinutes(SongFilter(maxDurationMs = 180_000L)))
        assertTrue(SearchFilterUi.ratingFromSeven(SongFilter(minRating = 7)))
        assertTrue(SearchFilterUi.noUserTags(SongFilter(minUserTagCount = 0, maxUserTagCount = 0)))
        assertFalse(SearchFilterUi.noUserTags(SongFilter()))
        assertEquals(
            "Минуты и теги длительности действуют вместе.",
            SearchFilterUi.boundsAndTagsHint(durationActive = true, ratingActive = false),
        )
        assertNull(SearchFilterUi.boundsAndTagsHint(durationActive = false, ratingActive = false))
    }

    @Test
    fun openFilterGroupsRoundTripAndDefaultToUserTags() {
        assertEquals(setOf(FilterPanelGroups.USER), FilterPanelGroups.decode(null))
        assertEquals(emptySet<String>(), FilterPanelGroups.decode(""))
        val open = setOf(FilterPanelGroups.DURATION, FilterPanelGroups.USER)
        assertEquals(open, FilterPanelGroups.decode(FilterPanelGroups.encode(open)))
    }
}
