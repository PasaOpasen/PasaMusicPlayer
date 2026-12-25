package com.pasa.musicplayer.domain

object SongFilters {
    fun matches(
        song: Song,
        songTagIds: Set<Long>,
        filter: SongFilter,
        userTagIds: Set<Long>,
    ): Boolean {
        val query = filter.titleQuery.trim()
        if (query.isNotEmpty() && !searchText(song).contains(query, ignoreCase = true)) {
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
        val userTagCount = songTagIds.count { it in userTagIds }
        val minUserTags = filter.minUserTagCount ?: 0
        val maxUserTags = filter.maxUserTagCount ?: userTagIds.size
        if (userTagCount < minUserTags || userTagCount > maxUserTags) {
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
        userTagIds: Set<Long>,
    ): List<Song> = songs.filter { song ->
        matches(song, tagsBySong[song.id].orEmpty(), filter, userTagIds)
    }

    fun userTagIds(tags: Iterable<Tag>): Set<Long> =
        tags.filter { !it.isAutomatic && !RatingTags.isRatingTag(it.name) }.mapTo(mutableSetOf()) { it.id }

    fun searchText(song: Song): String {
        val artist = song.artist.trim()
        return if (artist.isEmpty()) song.title else "$artist ${song.title}"
    }
}
