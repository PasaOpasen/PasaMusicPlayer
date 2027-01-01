package com.pasa.musicplayer.ui

import com.pasa.musicplayer.domain.RemainingListen
import com.pasa.musicplayer.domain.Song
import com.pasa.musicplayer.domain.SongLists

fun formatSongCount(count: Int, durationMs: Long): String =
    "$count песен · ${formatDuration(durationMs)}"

fun formatListSummary(
    songs: List<Song>,
    currentSongId: Long?,
    positionMs: Long,
    showRemaining: Boolean,
): String {
    val base = formatSongCount(songs.size, songsDurationMs(songs))
    if (!showRemaining) return base
    val remaining = RemainingListen.remainingMs(songs, currentSongId, positionMs) ?: return base
    return "$base · осталось ${formatDuration(remaining)}"
}

fun songsDurationMs(songs: Collection<Song>): Long =
    songs.sumOf { it.durationMs }

fun idsDurationMs(ids: Collection<Long>, songs: List<Song>): Long =
    SongLists.songsForIds(ids.toList(), songs).sumOf { it.durationMs }

fun idsDurationMs(ids: Collection<Long>, songsById: Map<Long, Song>): Long =
    ids.sumOf { id -> songsById[id]?.durationMs ?: 0L }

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

fun wholeMinuteText(raw: String): String = raw.filter { it.isDigit() }

fun parseMinutesToMs(raw: String): Long? {
    val trimmed = raw.trim()
    if (trimmed.isEmpty() || trimmed.any { !it.isDigit() }) return null
    val minutes = trimmed.toLongOrNull() ?: return null
    return minutes * 60_000L
}

fun parseUserTagCount(raw: String): Int? {
    val trimmed = raw.trim()
    if (trimmed.isEmpty() || trimmed.any { !it.isDigit() }) return null
    return trimmed.toIntOrNull()
}

fun ratingBoundText(raw: String): String {
    val digits = raw.filter { it.isDigit() }.take(2)
    val value = digits.toIntOrNull() ?: return ""
    return when {
        value <= 0 -> ""
        value > 10 -> "10"
        else -> value.toString()
    }
}

fun parseRatingBound(raw: String): Int? = ratingBoundText(raw).toIntOrNull()

fun formatFileSize(bytes: Long): String {
    if (bytes <= 0L) return ""
    val kilobytes = bytes / 1024.0
    return if (kilobytes >= 1024.0) {
        "%.1f МБ".format(kilobytes / 1024.0).replace('.', ',')
    } else {
        "${kilobytes.toInt().coerceAtLeast(1)} КБ"
    }
}
