package com.pasa.musicplayer.domain

object TimerSignalVolume {
    const val QUIET = "quiet"
    const val NORMAL = "normal"
    const val LOUD = "loud"
    const val DEFAULT = NORMAL

    val OPTIONS: List<String> = listOf(QUIET, NORMAL, LOUD)

    fun normalize(value: String?): String = when (value) {
        QUIET, LOUD -> value
        else -> NORMAL
    }

    fun label(value: String): String = when (normalize(value)) {
        QUIET -> "Тихий"
        LOUD -> "Громкий"
        else -> "Обычный"
    }

    fun amplitude(value: String): Double = when (normalize(value)) {
        QUIET -> 0.10
        LOUD -> 0.40
        else -> 0.22
    }
}
