package com.pasa.musicplayer.domain

object SongGap {
    val OPTIONS_MS: List<Long> = listOf(0L, 500L, 1_000L, 2_000L, 3_000L)

    fun normalize(ms: Long): Long = OPTIONS_MS.minBy { kotlin.math.abs(it - ms) }

    fun label(ms: Long): String = when (normalize(ms)) {
        0L -> "Отсутствует"
        500L -> "0,5 секунды"
        1_000L -> "1 секунда"
        2_000L -> "2 секунды"
        else -> "3 секунды"
    }
}

fun displaySongs(songs: List<Song>, showUnavailable: Boolean, unavailableIds: Set<Long>): List<Song> =
    if (showUnavailable) songs else songs.filter { it.id !in unavailableIds }
