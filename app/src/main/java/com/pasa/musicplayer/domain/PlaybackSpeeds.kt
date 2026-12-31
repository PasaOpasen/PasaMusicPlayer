package com.pasa.musicplayer.domain

object PlaybackSpeeds {
    val ALL: List<Float> = listOf(0.5f, 0.75f, 1f, 1.25f, 1.5f, 2f)

    fun normalize(speed: Float): Float =
        ALL.minBy { kotlin.math.abs(it - speed) }

    fun next(speed: Float): Float {
        val current = normalize(speed)
        val index = ALL.indexOf(current)
        return ALL[(index + 1) % ALL.size]
    }

    fun label(speed: Float): String {
        val value = normalize(speed)
        val text = if (value == value.toInt().toFloat()) {
            value.toInt().toString()
        } else {
            value.toString()
        }
        return "$text×"
    }
}
