package com.pasa.musicplayer.domain

object ListFontSize {
    const val SMALL = "small"
    const val NORMAL = "normal"
    const val LARGE = "large"
    const val DEFAULT = NORMAL

    val OPTIONS: List<String> = listOf(SMALL, NORMAL, LARGE)

    fun normalize(value: String?): String = when (value) {
        SMALL, LARGE -> value
        else -> NORMAL
    }

    fun label(value: String): String = when (normalize(value)) {
        SMALL -> "Мелкий"
        LARGE -> "Крупный"
        else -> "Обычный"
    }

    fun scale(value: String): Float = when (normalize(value)) {
        SMALL -> 0.9f
        LARGE -> 1.15f
        else -> 1f
    }
}
