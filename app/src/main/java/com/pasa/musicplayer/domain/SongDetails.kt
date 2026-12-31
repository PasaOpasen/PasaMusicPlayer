package com.pasa.musicplayer.domain

object SongDetails {
    fun formatLabel(mimeType: String, path: String): String {
        val mime = mimeType.trim().lowercase()
        val fromMime = when {
            mime.contains("mpeg") || mime.contains("mp3") -> "MP3"
            mime.contains("flac") -> "FLAC"
            mime.contains("mp4") || mime.contains("m4a") || mime.contains("aac") -> "AAC"
            mime.contains("ogg") || mime.contains("vorbis") -> "OGG"
            mime.contains("opus") -> "OPUS"
            mime.contains("wav") -> "WAV"
            mime.isNotEmpty() -> mime.substringAfter('/').uppercase()
            else -> ""
        }
        if (fromMime.isNotEmpty()) return fromMime
        val ext = path.substringAfterLast('.', "").trim()
        return ext.uppercase()
    }

    fun bitrateKbps(sizeBytes: Long, durationMs: Long, stored: Int = 0): Int {
        if (stored > 0) return stored
        if (sizeBytes <= 0L || durationMs <= 0L) return 0
        return ((sizeBytes * 8L) / durationMs).toInt().coerceAtLeast(1)
    }

    fun line(song: Song): String {
        val parts = buildList {
            val format = formatLabel(song.mimeType, song.path)
            if (format.isNotEmpty()) add(format)
            val bitrate = bitrateKbps(song.sizeBytes, song.durationMs, song.bitrateKbps)
            if (bitrate > 0) add("$bitrate кбит/с")
            if (song.year > 0) add(song.year.toString())
            val genre = song.genre.trim()
            if (genre.isNotEmpty()) add(genre)
        }
        return parts.joinToString(" · ")
    }
}
