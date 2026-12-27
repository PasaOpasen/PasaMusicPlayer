package com.pasa.musicplayer.domain

object StartTabMode {
    const val LAST = "last"
    const val HOME = "home"

    fun normalize(value: String?): String = if (value == HOME) HOME else LAST

    fun label(value: String): String = when (normalize(value)) {
        HOME -> "Всегда «Главное»"
        else -> "Последняя вкладка"
    }
}
