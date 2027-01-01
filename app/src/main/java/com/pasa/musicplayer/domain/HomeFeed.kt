package com.pasa.musicplayer.domain

object HomeFeed {
    const val SHORT_LIST = 5
    const val RECENT_LIMIT = 8
    private const val NAME_SEPARATOR = '\u001f'

    fun rememberName(current: List<String>, name: String, limit: Int = RECENT_LIMIT): List<String> {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return current
        return (listOf(trimmed) + current.filter { !it.equals(trimmed, ignoreCase = true) }).take(limit)
    }

    fun encodeNames(names: List<String>): String = names.joinToString(NAME_SEPARATOR.toString())

    fun decodeNames(raw: String): List<String> =
        raw.split(NAME_SEPARATOR).map { it.trim() }.filter { it.isNotEmpty() }

    fun ratingScore(tags: List<Tag>): Int? =
        tags.firstNotNullOfOrNull { RatingTags.score(it.name) }

    fun highRatedSongs(
        songs: List<Song>,
        songTags: Map<Long, List<Tag>>,
        minScore: Int = MusicLibrary.HIGH_RATING_MIN,
        limit: Int = Int.MAX_VALUE,
    ): List<Song> {
        if (limit <= 0) return emptyList()
        val found = ArrayList<Song>(limit.coerceAtMost(songs.size))
        for (song in songs) {
            val score = ratingScore(songTags[song.id].orEmpty())
            if (score != null && score >= minScore) {
                found += song
                if (found.size >= limit) break
            }
        }
        return found
    }

    fun unratedSongs(
        songs: List<Song>,
        songTags: Map<Long, List<Tag>>,
        limit: Int = Int.MAX_VALUE,
    ): List<Song> {
        if (limit <= 0) return emptyList()
        val found = ArrayList<Song>(limit.coerceAtMost(songs.size))
        for (song in songs) {
            if (ratingScore(songTags[song.id].orEmpty()) == null) {
                found += song
                if (found.size >= limit) break
            }
        }
        return found
    }

    fun newestSongs(songs: List<Song>, limit: Int): List<Song> {
        if (limit <= 0 || songs.isEmpty()) return emptyList()
        if (songs.size <= limit) return songs.sortedByDescending { it.dateAddedMs }
        val best = ArrayList<Song>(limit)
        for (song in songs) {
            if (best.size < limit) {
                best += song
                if (best.size == limit) best.sortByDescending { it.dateAddedMs }
                continue
            }
            if (song.dateAddedMs <= best.last().dateAddedMs) continue
            best[best.lastIndex] = song
            best.sortByDescending { it.dateAddedMs }
        }
        if (best.size < limit) best.sortByDescending { it.dateAddedMs }
        return best
    }

    fun libraryUpdateLines(added: Int, removed: Int): List<String> {
        if (added <= 0 && removed <= 0) return emptyList()
        return listOf(
            "Добавлено песен: $added",
            "Убрано песен: $removed",
        )
    }

    fun lastSearchLabel(filter: SongFilter, tags: List<Tag>): String {
        val name = SongFilters.suggestedStationName(filter, tags)
        return if (name == "Новая станция") "Все песни" else name
    }
}
