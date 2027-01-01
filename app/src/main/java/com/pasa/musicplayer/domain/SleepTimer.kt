package com.pasa.musicplayer.domain

import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime

data class SleepTimerState(
    val endAtMs: Long = 0L,
    val durationMinutes: Int? = null,
    val clockHour: Int? = null,
    val clockMinute: Int? = null,
    val stopAfterSong: Boolean = false,
    val rememberedMinutes: Int? = null,
) {
    val active: Boolean get() = endAtMs > 0L || stopAfterSong
    val canRestart: Boolean get() = rememberedMinutes != null
}

enum class TimerSignal(val id: String, val title: String) {
    NONE("none", "Без сигнала"),
    SOFT("soft", "Мягкий тон"),
    DOUBLE("double", "Двойной тон"),
    RISING("rising", "Восходящие три ноты"),
    FALLING("falling", "Нисходящие три ноты"),
    BELL("bell", "Колокольчик"),
    DROP("drop", "Капля"),
    PULSE("pulse", "Тихий пульс"),
    LULLABY("lullaby", "Короткая колыбельная"),
    ;

    companion object {
        val DEFAULT_CHOICE: TimerSignal = SOFT
        val tones: List<TimerSignal> = entries.filter { it != NONE }

        fun fromId(id: String?): TimerSignal =
            entries.firstOrNull { it.id == id } ?: NONE

        fun choice(signal: TimerSignal): TimerSignal =
            if (signal == NONE) DEFAULT_CHOICE else signal
    }
}

object SleepTimer {
    const val DEFAULT_FADE_MS = 5_000L
    val FADE_OPTIONS_MS: List<Long> = listOf(0L, 1_000L, 2_000L, 3_000L, 5_000L, 10_000L, 15_000L)
    val PRESET_MINUTES: List<Int> = listOf(1, 2, 3, 5, 10, 20, 30, 40, 60, 90)

    fun normalizeFadeMs(ms: Long): Long = FADE_OPTIONS_MS.minBy { kotlin.math.abs(it - ms) }

    fun fadeLabel(ms: Long): String = when (normalizeFadeMs(ms)) {
        0L -> "0 секунд"
        1_000L -> "1 секунда"
        2_000L -> "2 секунды"
        3_000L -> "3 секунды"
        5_000L -> "5 секунд"
        10_000L -> "10 секунд"
        else -> "15 секунд"
    }

    fun fadeVolume(remainingMs: Long, fadeMs: Long = DEFAULT_FADE_MS): Float {
        val fade = normalizeFadeMs(fadeMs)
        if (fade <= 0L || remainingMs >= fade) return 1f
        if (remainingMs <= 0L) return 0f
        return (remainingMs.toFloat() / fade.toFloat()).coerceIn(0f, 1f)
    }

    fun endAtFromMinutes(nowMs: Long, minutes: Int): Long {
        require(minutes in PRESET_MINUTES)
        return nowMs + minutes * 60_000L
    }

    fun endAtFromClock(
        nowMs: Long,
        hour: Int,
        minute: Int,
        zone: ZoneId = ZoneId.systemDefault(),
    ): Long {
        require(hour in 0..23 && minute in 0..59)
        val now = Instant.ofEpochMilli(nowMs).atZone(zone)
        var target = now.withHour(hour).withMinute(minute).withSecond(0).withNano(0)
        if (!target.isAfter(now)) {
            target = target.plusDays(1)
        }
        return target.toInstant().toEpochMilli()
    }

    fun remainingMs(endAtMs: Long, nowMs: Long): Long = (endAtMs - nowMs).coerceAtLeast(0L)

    fun formatRemaining(remainingMs: Long): String {
        val totalSeconds = ((remainingMs.coerceAtLeast(0L) + 999L) / 1000L)
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60
        return if (hours > 0) {
            "%d:%02d:%02d".format(hours, minutes, seconds)
        } else {
            "%d:%02d".format(minutes, seconds)
        }
    }

    fun clockLabel(hour: Int, minute: Int): String = "%d:%02d".format(hour, minute)

    fun shortLabel(state: SleepTimerState, nowMs: Long): String? {
        if (!state.active) return null
        if (state.stopAfterSong) return "после песни"
        val hour = state.clockHour
        val minute = state.clockMinute
        return if (hour != null && minute != null) {
            "до ${clockLabel(hour, minute)}"
        } else {
            formatRemaining(remainingMs(state.endAtMs, nowMs))
        }
    }

    fun isValidClock(hour: Int, minute: Int): Boolean = hour in 0..23 && minute in 0..59

    fun zoneNow(nowMs: Long, zone: ZoneId = ZoneId.systemDefault()): ZonedDateTime =
        Instant.ofEpochMilli(nowMs).atZone(zone)
}
