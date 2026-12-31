package com.pasa.musicplayer.domain

object HomeIdle {
    const val DEFAULT_MINUTES = 3
    val OPTIONS_MINUTES: List<Int> = listOf(1, 3, 5, 10, 15, 30)

    fun normalize(minutes: Int): Int =
        OPTIONS_MINUTES.minBy { kotlin.math.abs(it - minutes) }

    fun idleMs(minutes: Int): Long = normalize(minutes) * 60_000L

    fun label(minutes: Int): String {
        val value = normalize(minutes)
        return when (value) {
            1 -> "1 минута"
            3 -> "3 минуты"
            else -> "$value минут"
        }
    }
}
