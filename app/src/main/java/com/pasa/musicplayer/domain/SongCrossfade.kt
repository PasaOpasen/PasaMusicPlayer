package com.pasa.musicplayer.domain

object SongCrossfade {
    const val DEFAULT_MS = 5_000L

    fun mix(elapsedMs: Long, fadeMs: Long): Pair<Float, Float> {
        if (fadeMs <= 0L) return 0f to 1f
        val progress = (elapsedMs.coerceAtLeast(0L).toFloat() / fadeMs.toFloat()).coerceIn(0f, 1f)
        return (1f - progress) to progress
    }

    fun canOverlap(
        enabled: Boolean,
        fadeMs: Long,
        gapMs: Long,
        timerPausesAtEnd: Boolean,
        repeatOne: Boolean,
        hasNext: Boolean,
        isPlaying: Boolean,
    ): Boolean = enabled &&
        fadeMs > 0L &&
        gapMs <= 0L &&
        !timerPausesAtEnd &&
        !repeatOne &&
        hasNext &&
        isPlaying

    fun inWindow(remainingMs: Long, fadeMs: Long): Boolean =
        fadeMs > 0L && remainingMs in 1..fadeMs
}
