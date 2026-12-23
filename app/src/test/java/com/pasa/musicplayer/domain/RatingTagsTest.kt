package com.pasa.musicplayer.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RatingTagsTest {
    @Test
    fun containsNoneAndTenRatingsFromOneToTen() {
        assertEquals(
            listOf("нет оценки", "1/10", "2/10", "3/10", "4/10", "5/10", "6/10", "7/10", "8/10", "9/10", "10/10"),
            RatingTags.ALL,
        )
    }

    @Test
    fun recognizesRatingNames() {
        assertTrue(RatingTags.isRatingTag("нет оценки"))
        assertTrue(RatingTags.isRatingTag("1/10"))
        assertTrue(RatingTags.isRatingTag("10/10"))
        assertTrue(RatingTags.isScoreTag("8/10"))
        assertFalse(RatingTags.isScoreTag("нет оценки"))
        assertFalse(RatingTags.isRatingTag("11/10"))
        assertFalse(RatingTags.isRatingTag("до 5 минут"))
    }
}
