package com.pasa.musicplayer.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class HomeFeedTest {
    @Test
    fun recentNamesMoveOpenedItemFirst() {
        assertEquals(
            listOf("Кино", "Аквариум"),
            HomeFeed.rememberName(listOf("Аквариум", "Кино"), "Кино"),
        )
    }

    @Test
    fun namesSurviveEncodeAndDecode() {
        val names = listOf("Кино, лучшее", "Ночь")
        assertEquals(names, HomeFeed.decodeNames(HomeFeed.encodeNames(names)))
    }

    @Test
    fun highRatedAndUnratedSplitByScore() {
        val high = Song(1, "A", "X", "", 1_000, "u1")
        val plain = Song(2, "B", "X", "", 1_000, "u2")
        val tags = mapOf(
            1L to listOf(Tag(10, "8/10", isSystem = true)),
            2L to listOf(Tag(11, RatingTags.NONE, isSystem = true)),
        )
        assertEquals(listOf(high), HomeFeed.highRatedSongs(listOf(high, plain), tags))
        assertEquals(listOf(plain), HomeFeed.unratedSongs(listOf(high, plain), tags))
        assertEquals(listOf(high), HomeFeed.highRatedSongs(listOf(high, plain), tags, limit = 1))
        assertEquals(
            listOf(30L, 20L),
            HomeFeed.newestSongs(
                listOf(
                    high.copy(dateAddedMs = 10),
                    plain.copy(dateAddedMs = 30),
                    high.copy(id = 3, dateAddedMs = 20),
                ),
                limit = 2,
            ).map { it.dateAddedMs },
        )
    }

    @Test
    fun libraryUpdateLinesHideZeroChange() {
        assertEquals(emptyList<String>(), HomeFeed.libraryUpdateLines(0, 0))
        assertEquals(
            listOf("Добавлено песен: 2", "Убрано песен: 1"),
            HomeFeed.libraryUpdateLines(2, 1),
        )
    }

    @Test
    fun emptySearchLabelIsAllSongs() {
        assertEquals("Все песни", HomeFeed.lastSearchLabel(SongFilter(), emptyList()))
        assertEquals("ночь", HomeFeed.lastSearchLabel(SongFilter(titleQuery = "ночь"), emptyList()))
    }
}
