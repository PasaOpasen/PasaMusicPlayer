package com.pasa.musicplayer.domain

object FilterPanelGroups {
    const val DURATION = "duration"
    const val RATING = "rating"
    const val USER = "user"
    const val DEFAULT = USER

    private val KNOWN = listOf(DURATION, RATING, USER)

    fun decode(raw: String?): Set<String> {
        if (raw == null) return setOf(USER)
        if (raw.isBlank()) return emptySet()
        return raw.split(',')
            .map { it.trim() }
            .filter { it in KNOWN }
            .toSet()
    }

    fun encode(open: Set<String>): String =
        KNOWN.filter { it in open }.joinToString(",")
}

object SearchFilterUi {
    const val USER_TAG_SEARCH_MIN = 8
    const val SHORTER_THAN_THREE_MINUTES_MS = DurationTags.THREE_MINUTES_MS
    const val RATING_FROM = 7

    fun activeCount(filter: SongFilter): Int {
        var count = 0
        if (filter.minDurationMs != null || filter.maxDurationMs != null) count += 1
        if (filter.minUserTagCount != null || filter.maxUserTagCount != null) count += 1
        if (filter.minRating != null || filter.maxRating != null) count += 1
        if (filter.matchAnyRequiredTag && filter.requiredTagIds.isNotEmpty()) count += 1
        count += filter.requiredTagIds.size
        count += filter.excludedTagIds.size
        return count
    }

    fun badgeText(count: Int): String = if (count > 9) "9+" else count.toString()

    fun durationTagActive(filter: SongFilter, tags: List<Tag>): Boolean {
        val ids = tags.filter { it.isAutomatic }.map { it.id }.toSet()
        return filter.requiredTagIds.any { it in ids } || filter.excludedTagIds.any { it in ids }
    }

    fun ratingTagActive(filter: SongFilter, tags: List<Tag>): Boolean {
        val ids = tags.filter { RatingTags.isRatingTag(it.name) }.map { it.id }.toSet()
        return filter.requiredTagIds.any { it in ids } || filter.excludedTagIds.any { it in ids }
    }

    fun boundsAndTagsHint(durationActive: Boolean, ratingActive: Boolean): String? = when {
        durationActive && ratingActive -> "Границы и выбранные теги действуют вместе."
        durationActive -> "Минуты и теги длительности действуют вместе."
        ratingActive -> "Оценка и теги оценки действуют вместе."
        else -> null
    }

    fun shorterThanThreeMinutes(filter: SongFilter): Boolean =
        filter.maxDurationMs == SHORTER_THAN_THREE_MINUTES_MS

    fun ratingFromSeven(filter: SongFilter): Boolean =
        filter.minRating == RATING_FROM

    fun noUserTags(filter: SongFilter): Boolean =
        filter.minUserTagCount == 0 && filter.maxUserTagCount == 0

    fun orderedUserTags(
        tags: List<Tag>,
        pinnedIds: Collection<Long>,
        recentIds: Collection<Long>,
        counts: Map<Long, Int>,
        bySongCount: Boolean,
        ascending: Boolean,
        query: String,
    ): List<Tag> {
        val needle = query.trim()
        val filtered = tags.filter { needle.isEmpty() || it.name.contains(needle, ignoreCase = true) }
        val sorted = if (bySongCount) {
            filtered.sortedWith(compareBy<Tag> { counts[it.id] ?: 0 }.thenBy { it.name.lowercase() })
        } else {
            filtered.sortedBy { it.name.lowercase() }
        }.let { if (ascending) it else it.reversed() }
        return TagPins.forSongWindow(sorted, pinnedIds, recentIds)
    }

    fun leadUserTags(
        ordered: List<Tag>,
        pinnedIds: Collection<Long>,
        recentIds: Collection<Long>,
    ): List<Tag> {
        val leadIds = pinnedIds.toSet() + recentIds.toSet()
        return ordered.filter { it.id in leadIds }
    }

    fun restUserTags(
        ordered: List<Tag>,
        pinnedIds: Collection<Long>,
        recentIds: Collection<Long>,
    ): List<Tag> {
        val leadIds = pinnedIds.toSet() + recentIds.toSet()
        return ordered.filter { it.id !in leadIds }
    }

    fun letterGroups(tags: List<Tag>): List<Pair<String, List<Tag>>> {
        if (tags.isEmpty()) return emptyList()
        val groups = mutableListOf<Pair<String, MutableList<Tag>>>()
        tags.forEach { tag ->
            val letter = SongIndex.bucket(tag.name)
            val last = groups.lastOrNull()
            if (last == null || last.first != letter) {
                groups += letter to mutableListOf(tag)
            } else {
                last.second += tag
            }
        }
        return groups.map { it.first to it.second.toList() }
    }
}
