package com.pasa.musicplayer.domain

object AudioFocusMode {
    const val PAUSE = "pause"
    const val DUCK = "duck"
    const val KEEP = "keep"
    const val DEFAULT = DUCK
    const val DUCK_VOLUME = 0.2f

    val OPTIONS: List<String> = listOf(PAUSE, DUCK, KEEP)

    fun normalize(value: String?): String = when (value) {
        PAUSE, KEEP -> value
        else -> DUCK
    }

    fun label(value: String): String = when (normalize(value)) {
        PAUSE -> "Пауза"
        KEEP -> "Не менять звучание"
        else -> "Тихое приглушение"
    }
}
