package com.pasa.musicplayer.domain

object SongEndFade {
    const val DEFAULT_MS = 2_000L

    fun volume(durationMs: Long, positionMs: Long, fadeMs: Long): Float {
        if (durationMs <= 0L) return 1f
        val remaining = (durationMs - positionMs).coerceAtLeast(0L)
        return SleepTimer.fadeVolume(remaining, fadeMs)
    }

    fun combined(timerVolume: Float, songVolume: Float): Float =
        minOf(timerVolume, songVolume).coerceIn(0f, 1f)

    fun combined(timerVolume: Float, startVolume: Float, endVolume: Float): Float =
        minOf(timerVolume, startVolume, endVolume).coerceIn(0f, 1f)
}
