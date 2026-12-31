package com.pasa.musicplayer.domain

object LibraryMinDuration {
    const val DEFAULT_SECONDS = 0

    fun parseSeconds(raw: String): Int? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty() || trimmed.any { !it.isDigit() }) return null
        return trimmed.toIntOrNull()?.coerceAtLeast(0)
    }

    fun normalize(seconds: Int): Int = seconds.coerceAtLeast(0)

    fun minDurationMs(seconds: Int): Long = normalize(seconds) * 1_000L

    fun included(durationMs: Long, minSeconds: Int): Boolean =
        durationMs >= minDurationMs(minSeconds)
}
