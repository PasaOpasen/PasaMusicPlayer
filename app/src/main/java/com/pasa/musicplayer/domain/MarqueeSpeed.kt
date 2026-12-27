package com.pasa.musicplayer.domain

object MarqueeSpeed {
    const val SLOW = "slow"
    const val NORMAL = "normal"
    const val FAST = "fast"
    const val DEFAULT = NORMAL

    val OPTIONS: List<String> = listOf(SLOW, NORMAL, FAST)

    fun normalize(value: String?): String = when (value) {
        SLOW, FAST -> value
        else -> NORMAL
    }

    fun label(value: String): String = when (normalize(value)) {
        SLOW -> "Медленная"
        FAST -> "Быстрая"
        else -> "Обычная"
    }

    fun velocityDp(value: String): Float = when (normalize(value)) {
        SLOW -> 18f
        FAST -> 54f
        else -> 30f
    }
}
