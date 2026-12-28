package com.pasa.musicplayer.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class ListHelpersTest {
    @Test
    fun playbackPlaceUsesOneBasedIndex() {
        assertEquals("2 / 3", PlaybackPlace.label(listOf(1, 2, 3), 2))
        assertEquals("", PlaybackPlace.label(emptyList(), 1))
        assertEquals("", PlaybackPlace.label(listOf(1), 9))
    }

    @Test
    fun libraryChangesCountAddedAndRemovedSongs() {
        val before = listOf(song(1, "aaa"), song(2, "bbb"))
        val after = listOf(song(2, "bbb"), song(3, "ccc"))
        assertEquals(1 to 1, LibraryChanges.counts(before, after))
        assertEquals(0 to 0, LibraryChanges.counts(before, before))
    }

    @Test
    fun letterMarksFollowSortedLabels() {
        assertEquals(
            listOf("#" to 0, "А" to 1, "Б" to 3),
            SongIndex.marks(listOf("1 ночь", "Альфа", "арфа", "Бета")),
        )
    }

    @Test
    fun loudnessPullsQuietAudioAndLimitsBoost() {
        assertEquals(1f, LoudnessGain.multiplier(0f), 0.001f)
        assertEquals(2f, LoudnessGain.multiplier(0.1f), 0.001f)
        assertEquals(0.4f, LoudnessGain.multiplier(1f), 0.001f)
    }

    @Test
    fun recentLimitStaysOnKnownOptions() {
        assertEquals(50, RecentQueueLimit.DEFAULT)
        assertEquals(100, RecentQueueLimit.normalize(100))
        assertEquals(100, RecentQueueLimit.normalize(80))
        assertEquals(20, RecentQueueLimit.normalize(1))
    }

    private fun song(id: Long, fingerprint: String) = Song(
        id = id,
        title = "Song $id",
        artist = "Artist",
        album = "Album",
        durationMs = 1_000L,
        uri = "content://song/$id",
        fingerprint = fingerprint,
    )
}
