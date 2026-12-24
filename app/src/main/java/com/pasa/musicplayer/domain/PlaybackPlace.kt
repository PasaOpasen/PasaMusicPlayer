package com.pasa.musicplayer.domain

object PlaybackPlace {
    fun label(songIds: List<Long>, songId: Long?): String {
        if (songId == null || songIds.isEmpty()) return ""
        val index = songIds.indexOf(songId)
        if (index < 0) return ""
        return "${index + 1} / ${songIds.size}"
    }
}

object SongIndex {
    fun marks(labels: List<String>): List<Pair<String, Int>> {
        val marks = mutableListOf<Pair<String, Int>>()
        var previous = ""
        labels.forEachIndexed { index, label ->
            val bucket = bucket(label)
            if (bucket != previous) {
                marks += bucket to index
                previous = bucket
            }
        }
        return marks
    }

    fun bucket(label: String): String {
        val character = label.trim().firstOrNull() ?: return "#"
        return if (character.isLetter()) character.uppercaseChar().toString() else "#"
    }
}

object RecentQueueLimit {
    val OPTIONS = listOf(20, 50, 100, 200, 500)
    const val DEFAULT = 100

    fun normalize(value: Int): Int = OPTIONS.minBy { kotlin.math.abs(it - value) }
}

object LoudnessGain {
    const val TARGET_RMS = 0.2f

    fun multiplier(rms: Float): Float {
        if (!rms.isFinite() || rms < 0.01f) return 1f
        return (TARGET_RMS / rms).coerceIn(0.4f, 2.5f)
    }
}
