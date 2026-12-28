package com.pasa.musicplayer.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeTabTest {
    private val known = setOf("home", "library", "queues")

    @Test
    fun firstLaunchOpensHome() {
        assertTrue(HomeTab.shouldOpenHome(0L, 1_000L))
        assertEquals(
            "home",
            HomeTab.startRoute("library", 0L, 1_000L, known, "library"),
        )
    }

    @Test
    fun shortAbsenceKeepsLastTab() {
        val leftAt = 10_000L
        val now = leftAt + HomeTab.IDLE_MS - 1
        assertFalse(HomeTab.shouldOpenHome(leftAt, now))
        assertEquals(
            "queues",
            HomeTab.startRoute("queues", leftAt, now, known, "library"),
        )
    }

    @Test
    fun returningToRunningAppKeepsTheCurrentTab() {
        val leftAt = 10_000L
        val now = leftAt + HomeTab.IDLE_MS
        assertFalse(HomeTab.openHomeWhenReturning(leftAt, now))
    }

    @Test
    fun threeMinutesAwayOpensHome() {
        val leftAt = 10_000L
        val now = leftAt + HomeTab.IDLE_MS
        assertTrue(HomeTab.shouldOpenHome(leftAt, now))
        assertEquals(
            "home",
            HomeTab.startRoute("queues", leftAt, now, known, "library"),
        )
    }

    @Test
    fun alwaysHomeIgnoresLastTab() {
        val leftAt = 10_000L
        val now = leftAt + 1_000L
        assertEquals(
            "home",
            HomeTab.startRoute("queues", leftAt, now, known, "library", startTabMode = "home"),
        )
    }

    @Test
    fun unknownLastTabFallsBack() {
        val leftAt = 10_000L
        val now = leftAt + 1_000L
        assertEquals(
            "library",
            HomeTab.startRoute("missing", leftAt, now, known, "library"),
        )
    }
}
