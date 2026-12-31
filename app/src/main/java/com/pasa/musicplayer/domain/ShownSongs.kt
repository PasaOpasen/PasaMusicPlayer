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
    ): List<Song> = songs.map { apply(it, guessArtistFromTitle, showOriginalTitles) }
}
