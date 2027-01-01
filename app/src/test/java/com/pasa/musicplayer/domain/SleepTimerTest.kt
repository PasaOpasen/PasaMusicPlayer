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
        assertTrue(SleepTimerState(10L, durationMinutes = 5, rememberedMinutes = 5).canRestart)
        assertTrue(SleepTimerState(rememberedMinutes = 5).canRestart)
        assertFalse(SleepTimerState(10L, clockHour = 7, clockMinute = 5).canRestart)
        assertFalse(SleepTimerState().canRestart)
        assertEquals(TimerSignal.NONE, TimerSignal.fromId(null))
        assertEquals(TimerSignal.BELL, TimerSignal.fromId("bell"))
        assertEquals(TimerSignal.SOFT, TimerSignal.choice(TimerSignal.NONE))
        assertEquals(TimerSignal.BELL, TimerSignal.choice(TimerSignal.BELL))
        assertFalse(TimerSignal.tones.contains(TimerSignal.NONE))
        assertEquals(8, TimerSignal.tones.size)
    }

    @Test
    fun fadeUsesTheChosenDurationAndAfterSongHasItsOwnLabel() {
        assertEquals(listOf(0L, 1_000L, 2_000L, 3_000L, 5_000L, 10_000L, 15_000L), SleepTimer.FADE_OPTIONS_MS)
        assertEquals(5_000L, SleepTimer.normalizeFadeMs(4_200L))
        assertEquals(1f, SleepTimer.fadeVolume(5_000L, 5_000L))
        assertEquals(0.5f, SleepTimer.fadeVolume(2_500L, 5_000L))
        assertEquals(0f, SleepTimer.fadeVolume(0L, 5_000L))
        assertEquals(1f, SleepTimer.fadeVolume(0L, 0L))
        assertEquals("5 секунд", SleepTimer.fadeLabel(5_000L))
        assertEquals("0 секунд", SleepTimer.fadeLabel(0L))
        val afterSong = SleepTimerState(stopAfterSong = true)
        assertTrue(afterSong.active)
        assertFalse(afterSong.canRestart)
        assertEquals("после песни", SleepTimer.shortLabel(afterSong, 0L))
    }

    private fun millis(year: Int, month: Int, day: Int, hour: Int, minute: Int): Long =
        LocalDateTime.of(year, month, day, hour, minute).atZone(zone).toInstant().toEpochMilli()
}
