package com.pasa.musicplayer.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DurationTagsTest {
    @Test
    fun zeroDurationGetsShortTags() {
        assertEquals(
            setOf(
                DurationTags.UP_TO_1,
                DurationTags.UP_TO_3,
                DurationTags.UP_TO_5,
                DurationTags.UP_TO_10,
            ),
            DurationTags.namesFor(0),
        )
    }

    @Test
    fun exactlyFiveMinutesIsUpToFiveAndUpToTen() {
        val tags = DurationTags.namesFor(DurationTags.FIVE_MINUTES_MS)
        assertEquals(
            setOf(
                DurationTags.OVER_1,
                DurationTags.OVER_3,
                DurationTags.UP_TO_5,
                DurationTags.UP_TO_10,
            ),
            tags,
        )
        assertFalse(DurationTags.OVER_5 in tags)
    }

    @Test
    fun justOverFiveMinutesIsOverFiveAndUpToTen() {
        val tags = DurationTags.namesFor(DurationTags.FIVE_MINUTES_MS + 1)
        assertEquals(
            setOf(
                DurationTags.OVER_1,
                DurationTags.OVER_3,
                DurationTags.UP_TO_10,
                DurationTags.OVER_5,
            ),
            tags,
        )
    }

    @Test
    fun exactlyTenMinutesIsUpToTenAndOverFive() {
        val tags = DurationTags.namesFor(DurationTags.TEN_MINUTES_MS)
        assertEquals(
            setOf(
                DurationTags.OVER_1,
                DurationTags.OVER_3,
                DurationTags.OVER_5,
                DurationTags.UP_TO_10,
            ),
            tags,
        )
        assertFalse(DurationTags.OVER_10 in tags)
    }

    @Test
    fun overTenMinutesGetsLongTags() {
        val tags = DurationTags.namesFor(DurationTags.TEN_MINUTES_MS + 1)
        assertEquals(
            setOf(
                DurationTags.OVER_1,
                DurationTags.OVER_3,
                DurationTags.OVER_5,
                DurationTags.OVER_10,
            ),
            tags,
        )
        assertTrue(DurationTags.OVER_10 in tags)
    }

    @Test
    fun oneAndThreeMinuteBounds() {
        assertTrue(DurationTags.UP_TO_1 in DurationTags.namesFor(DurationTags.ONE_MINUTE_MS))
        assertTrue(DurationTags.OVER_1 in DurationTags.namesFor(DurationTags.ONE_MINUTE_MS + 1))
        assertTrue(DurationTags.UP_TO_3 in DurationTags.namesFor(DurationTags.THREE_MINUTES_MS))
        assertTrue(DurationTags.OVER_3 in DurationTags.namesFor(DurationTags.THREE_MINUTES_MS + 1))
    }

    @Test
    fun negativeDurationTreatedAsZero() {
        assertEquals(DurationTags.namesFor(0), DurationTags.namesFor(-50))
    }

    @Test
    fun legacyNamesStillCountAsDurationTags() {
        assertEquals("< 3 мин.", DurationTags.canonical("до 3 минут"))
        assertEquals("> 3 мин.", DurationTags.canonical("дольше 3 минут"))
        assertTrue(DurationTags.isDurationTag("до 5 минут"))
        assertTrue(DurationTags.isDurationTag("> 10 мин."))
        assertFalse(DurationTags.isDurationTag("вечер"))
    }
}
