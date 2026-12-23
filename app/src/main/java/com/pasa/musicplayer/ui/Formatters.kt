package com.pasa.musicplayer.ui

import com.pasa.musicplayer.domain.Song

fun formatSongCount(count: Int, durationMs: Long): String =
    "$count песен · ${formatDuration(durationMs)}"

fun songsDurationMs(songs: Collection<Song>): Long =
    songs.sumOf { it.durationMs }

fun idsDurationMs(ids: Collection<Long>, songs: List<Song>): Long {
    val byId = songs.associateBy { it.id }
    return ids.sumOf { byId[it]?.durationMs ?: 0L }
}

fun formatDuration(durationMs: Long): String {
    val totalSeconds = (durationMs.coerceAtLeast(0L) / 1000L)
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) {
        "%d:%02d:%02d".format(hours, minutes, seconds)
    } else {
        "%d:%02d".format(minutes, seconds)
    }
}

fun parseMinutesToMs(raw: String): Long? {
    val trimmed = raw.trim().replace(',', '.')
    if (trimmed.isEmpty()) return null
    val minutes = trimmed.toDoubleOrNull() ?: return null
    if (minutes < 0) return null
    return (minutes * 60_000.0).toLong()
}
