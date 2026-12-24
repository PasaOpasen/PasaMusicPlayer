package com.pasa.musicplayer.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime
import java.time.ZoneId

class SleepTimerTest {
    private val zone = ZoneId.of("UTC")

    @Test
    fun presetsIncludeOneAndTwoMinutes() {
        assertEquals(listOf(1, 2, 3, 5, 10, 20, 30, 40, 60, 90), SleepTimer.PRESET_MINUTES)
    }

    @Test
    fun minuteTimerEndsAfterTheChosenInterval() {
        assertEquals(120_000L, SleepTimer.endAtFromMinutes(0L, 2))
    }

    @Test
    fun clockTimeLaterTodayStaysToday() {
        val now = millis(2026, 12, 24, 8, 0)
        val end = SleepTimer.endAtFromClock(now, 9, 30, zone)
        assertEquals(millis(2026, 12, 24, 9, 30), end)
    }

    @Test
    fun clockTimeAlreadyPassedMovesToTomorrow() {
        val now = millis(2026, 12, 24, 8, 0)
        val end = SleepTimer.endAtFromClock(now, 7, 30, zone)
        assertEquals(millis(2026, 12, 25, 7, 30), end)
    }

    @Test
    fun remainingLabelRoundsUpAndRestartOnlyWorksForMinutes() {
        assertEquals("1:01", SleepTimer.formatRemaining(60_001L))
        assertEquals("до 7:05", SleepTimer.shortLabel(SleepTimerState(10L, clockHour = 7, clockMinute = 5), 0L))
        assertTrue(SleepTimerState(10L, durationMinutes = 5).canRestart)
        assertFalse(SleepTimerState(10L, clockHour = 7, clockMinute = 5).canRestart)
        assertEquals(TimerSignal.NONE, TimerSignal.fromId(null))
        assertEquals(TimerSignal.BELL, TimerSignal.fromId("bell"))
    }

    @Test
    fun fadeStartsInTheLastTenSecondsAndAfterSongHasItsOwnLabel() {
        assertEquals(1f, SleepTimer.fadeVolume(10_000L))
        assertEquals(0.5f, SleepTimer.fadeVolume(5_000L))
        assertEquals(0f, SleepTimer.fadeVolume(0L))
        val afterSong = SleepTimerState(stopAfterSong = true)
        assertTrue(afterSong.active)
        assertFalse(afterSong.canRestart)
        assertEquals("после песни", SleepTimer.shortLabel(afterSong, 0L))
    }

    private fun millis(year: Int, month: Int, day: Int, hour: Int, minute: Int): Long =
        LocalDateTime.of(year, month, day, hour, minute).atZone(zone).toInstant().toEpochMilli()
}
