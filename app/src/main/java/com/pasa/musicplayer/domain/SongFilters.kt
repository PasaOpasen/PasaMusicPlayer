package com.pasa.musicplayer.domain

object SongFilters {
    fun matches(
        song: Song,
        songTagIds: Set<Long>,
        filter: SongFilter,
        userTagIds: Set<Long>,
        ratingScores: Map<Long, Int> = emptyMap(),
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
        if (max != null) {
            val tooLong = if (filter.maxDurationExclusive) {
                song.durationMs >= max
            } else {
                song.durationMs > max
            }
            if (tooLong) return false
        }
        val userTagCount = songTagIds.count { it in userTagIds }
        val minUserTags = filter.minUserTagCount ?: 0
        val maxUserTags = filter.maxUserTagCount ?: userTagIds.size
        if (userTagCount < minUserTags || userTagCount > maxUserTags) {
            return false
        }
        val minRating = filter.minRating
        val maxRating = filter.maxRating
        if (minRating != null || maxRating != null) {
            val score = songTagIds.firstNotNullOfOrNull { ratingScores[it] }
            if (score == null || (minRating != null && score < minRating) || (maxRating != null && score > maxRating)) {
                return false
            }
        }
        if (filter.requiredTagIds.isNotEmpty()) {
            val matched = if (filter.matchAnyRequiredTag) {
                filter.requiredTagIds.any { it in songTagIds }
            } else {
                songTagIds.containsAll(filter.requiredTagIds)
            }
            if (!matched) return false
        }
        if (filter.excludedTagIds.any { it in songTagIds }) {
            return false
        }
        val albumQuery = filter.albumQuery.trim()
        if (albumQuery.isNotEmpty() && !SongLists.albumName(song).equals(albumQuery, ignoreCase = true)) {
            return false
        }
        return true
    }

    fun apply(
        songs: List<Song>,
        tagsBySong: Map<Long, Set<Long>>,
        filter: SongFilter,
        userTagIds: Set<Long>,
        ratingScores: Map<Long, Int> = emptyMap(),
    ): List<Song> = songs.filter { song ->
        matches(song, tagsBySong[song.id].orEmpty(), filter, userTagIds, ratingScores)
    }

    fun userTagIds(tags: Iterable<Tag>): Set<Long> =
        tags.filter { !it.isAutomatic && !RatingTags.isRatingTag(it.name) }.mapTo(mutableSetOf()) { it.id }

    fun ratingScores(tags: Iterable<Tag>): Map<Long, Int> =
        tags.mapNotNull { tag -> RatingTags.score(tag.name)?.let { tag.id to it } }.toMap()

    fun suggestedStationName(filter: SongFilter, tags: List<Tag>): String {
        val names = tags.associate { it.id to it.name }
        val parts = buildList {
            if (filter.titleQuery.isNotBlank()) add(filter.titleQuery.trim())
            if (filter.albumQuery.isNotBlank()) add(filter.albumQuery.trim())
            filter.minDurationMs?.let { add("от ${it / 60_000L} мин") }
            filter.maxDurationMs?.let { max ->
                add(
                    if (filter.maxDurationExclusive) {
                        if (max % 60_000L == 0L) "короче ${max / 60_000L} мин" else "короче ${max / 1000L} с"
                    } else {
                        "до ${max / 60_000L} мин"
                    },
                )
            }
            filter.minUserTagCount?.let { add("от $it тегов") }
            filter.maxUserTagCount?.let { add("до $it тегов") }
            filter.minRating?.let { add("от $it/10") }
            filter.maxRating?.let { add("до $it/10") }
            val required = filter.requiredTagIds.mapNotNull { names[it] }
            if (required.isNotEmpty()) {
                add(if (filter.matchAnyRequiredTag) required.joinToString(" или ") else required.joinToString(" + "))
            }
            val excluded = filter.excludedTagIds.mapNotNull { names[it] }
            if (excluded.isNotEmpty()) add("без " + excluded.joinToString(", "))
        }
        return parts.joinToString(", ").ifBlank { "Новая станция" }.take(80)
    }

    fun searchText(song: Song): String {
        val artist = song.artist.trim()
        return if (!SongLists.isKnownArtist(artist)) song.title else "$artist ${song.title}"
    }
}
