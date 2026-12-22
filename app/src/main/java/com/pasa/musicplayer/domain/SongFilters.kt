package com.pasa.musicplayer.domain

object SongFilters {
    fun matches(
        song: Song,
        songTagIds: Set<Long>,
        filter: SongFilter,
    ): Boolean {
        val query = filter.titleQuery.trim()
        if (query.isNotEmpty() && !song.title.contains(query, ignoreCase = true)) {
            return false
        }
        val min = filter.minDurationMs
        if (min != null && song.durationMs < min) {
            return false
        }
        val max = filter.maxDurationMs
        if (max != null && song.durationMs > max) {
            return false
        }
        if (filter.requiredTagIds.isNotEmpty() && !songTagIds.containsAll(filter.requiredTagIds)) {
            return false
        }
        if (filter.excludedTagIds.any { it in songTagIds }) {
            return false
        }
        return true
    }

    fun apply(
        songs: List<Song>,
        tagsBySong: Map<Long, Set<Long>>,
        filter: SongFilter,
    ): List<Song> = songs.filter { song ->
        matches(song, tagsBySong[song.id].orEmpty(), filter)
    }
}
