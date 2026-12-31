package com.pasa.musicplayer.domain

object RemainingListen {
    fun remainingMs(
        songs: List<Song>,
        currentSongId: Long?,
        positionMs: Long,
    ): Long? {
        if (currentSongId == null || songs.isEmpty()) return null
        val index = songs.indexOfFirst { it.id == currentSongId }
        if (index < 0) return null
        val current = songs[index]
        val leftInSong = (current.durationMs - positionMs).coerceAtLeast(0L)
        val rest = songs.drop(index + 1).sumOf { it.durationMs }
        return leftInSong + rest
    }
}
