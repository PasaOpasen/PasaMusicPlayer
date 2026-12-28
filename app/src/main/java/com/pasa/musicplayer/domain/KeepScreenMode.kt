package com.pasa.musicplayer.domain

object KeepScreenMode {
    const val OFF = "off"
    const val WHILE_PLAYING = "while_playing"
    const val WHILE_OPEN = "while_open"
    const val AFTER_STOP_MS = 10_000L

    val OPTIONS = listOf(OFF, WHILE_PLAYING, WHILE_OPEN)

    fun normalize(value: String?): String = when (value) {
        WHILE_PLAYING, WHILE_OPEN -> value
        else -> OFF
    }

    fun fromLegacy(keepWhilePlaying: Boolean): String =
        if (keepWhilePlaying) WHILE_PLAYING else OFF

    fun label(value: String): String = when (normalize(value)) {
        WHILE_PLAYING -> "Пока играет песня"
        WHILE_OPEN -> "Пока открыто приложение"
        else -> "Отключено"
    }

    fun shouldKeep(
        mode: String,
        playing: Boolean,
        nowMs: Long,
        holdUntilMs: Long,
    ): Boolean = when (normalize(mode)) {
        WHILE_OPEN -> true
        WHILE_PLAYING -> playing || (holdUntilMs > 0L && nowMs < holdUntilMs)
        else -> false
    }
}
