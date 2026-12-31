package com.pasa.musicplayer.domain

object ArtistGuess {
    fun apply(song: Song, enabled: Boolean): Song {
        if (!enabled || SongLists.isKnownArtist(song.artist)) return song
        val split = split(song.title) ?: return song
        if (!SongLists.isKnownArtist(split.first)) return song
        return song.copy(title = split.second, artist = split.first)
    }

    fun applyAll(songs: List<Song>, enabled: Boolean): List<Song> =
        if (!enabled) songs else songs.map { apply(it, enabled = true) }

    fun split(normalizedTitle: String): Pair<String, String>? {
        val title = normalizedTitle.trim()
        val match = separator.find(title) ?: return null
        val artist = title.substring(0, match.range.first).trim()
        val rest = title.substring(match.range.last + 1).trim()
        if (artist.isEmpty() || rest.isEmpty()) return null
        return artist to rest
    }

    private val separator = Regex("""\s[-–—]\s""")
}
