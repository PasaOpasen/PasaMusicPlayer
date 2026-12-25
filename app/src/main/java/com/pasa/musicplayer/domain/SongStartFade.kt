package com.pasa.musicplayer.domain

object SongStartFade {
    const val DEFAULT_MS = 0L

    fun volume(positionMs: Long, fadeMs: Long): Float {
        if (fadeMs <= 0L) return 1f
        val position = positionMs.coerceAtLeast(0L)
        if (position >= fadeMs) return 1f
        return (position.toFloat() / fadeMs.toFloat()).coerceIn(0f, 1f)
    }
}
