package com.pasa.musicplayer.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RecentListenTest {
    @Test
    fun defaultThresholdIsFiveSeconds() {
        assertEquals(5, RecentListen.DEFAULT_SECONDS)
        assertFalse(RecentListen.reached(4_999L, RecentListen.DEFAULT_SECONDS))
        assertTrue(RecentListen.reached(5_000L, RecentListen.DEFAULT_SECONDS))
    }

    @Test
    fun zeroCountsImmediatelyAndNegativeBecomesZero() {
        assertEquals(0, RecentListen.normalize(-3))
        assertTrue(RecentListen.reached(0L, 0))
        assertEquals(0, RecentListen.parseSeconds("0"))
    }

    @Test
    fun parseAcceptsWholeSecondsOnly() {
        assertEquals(12, RecentListen.parseSeconds("12"))
        assertNull(RecentListen.parseSeconds(""))
        assertNull(RecentListen.parseSeconds("1.5"))
        assertNull(RecentListen.parseSeconds("пять"))
    }
}
