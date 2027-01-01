package com.pasa.musicplayer.domain

object RecentListen {
    const val DEFAULT_SECONDS = 5

    fun normalize(seconds: Int): Int = seconds.coerceAtLeast(0)

    fun parseSeconds(raw: String): Int? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty() || trimmed.any { !it.isDigit() }) return null
        return trimmed.toIntOrNull()?.let(::normalize)
    }

    fun thresholdMs(seconds: Int): Long = normalize(seconds) * 1_000L

    fun reached(listenedMs: Long, seconds: Int): Boolean =
        listenedMs >= thresholdMs(seconds)
}
