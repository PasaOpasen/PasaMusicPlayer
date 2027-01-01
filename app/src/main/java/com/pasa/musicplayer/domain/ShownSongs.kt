package com.pasa.musicplayer.domain

object ShownSongs {
    fun apply(
        song: Song,
        guessArtistFromTitle: Boolean,
        showOriginalTitles: Boolean,
    ): Song {
        val guessed = ArtistGuess.apply(song, guessArtistFromTitle)
        if (!showOriginalTitles) return guessed
        val original = song.originalTitle.trim().ifBlank { song.title }
        return guessed.copy(title = original)
    }

    fun applyAll(
        songs: List<Song>,
        guessArtistFromTitle: Boolean,
        showOriginalTitles: Boolean,
    ): List<Song> {
        if (!guessArtistFromTitle && !showOriginalTitles) return songs
        var changed = false
        val shown = ArrayList<Song>(songs.size)
        songs.forEach { song ->
            val next = apply(song, guessArtistFromTitle, showOriginalTitles)
            if (next !== song) changed = true
            shown += next
        }
        return if (changed) shown else songs
    }
}
