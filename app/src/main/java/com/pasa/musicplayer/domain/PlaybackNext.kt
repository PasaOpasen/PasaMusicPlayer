package com.pasa.musicplayer.domain

object PlaybackNext {
    const val REPEAT_OFF = 0
    const val REPEAT_ONE = 1
    const val REPEAT_ALL = 2

    fun nextSongId(
        songIds: List<Long>,
        currentSongId: Long?,
        shuffleOrder: List<Long>? = null,
        repeatMode: Int = REPEAT_OFF,
    ): Long? {
        if (songIds.isEmpty() || currentSongId == null) return null
        val order = shuffleOrder?.takeIf { it.isNotEmpty() } ?: songIds
        val index = order.indexOf(currentSongId)
        if (index < 0) return null
        val nextIndex = index + 1
        if (nextIndex < order.size) return order[nextIndex]
        return if (repeatMode == REPEAT_ALL) order.firstOrNull() else null
    }
}
