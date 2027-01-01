package com.pasa.musicplayer.domain

enum class PlaylistSort {
    SAVED,
    NAME,
    COUNT,
    DURATION,
}

object PlaylistOrder {
    fun <T> sorted(
        items: List<T>,
        sort: PlaylistSort,
        ascending: Boolean,
        pinned: (T) -> Boolean,
        name: (T) -> String,
        count: (T) -> Int,
        durationMs: (T) -> Long,
    ): List<T> {
        if (sort == PlaylistSort.SAVED) return items
        val pins = items.filter(pinned)
        val rest = items.filterNot(pinned)
        return order(pins, sort, ascending, name, count, durationMs) +
            order(rest, sort, ascending, name, count, durationMs)
    }

    private fun <T> order(
        items: List<T>,
        sort: PlaylistSort,
        ascending: Boolean,
        name: (T) -> String,
        count: (T) -> Int,
        durationMs: (T) -> Long,
    ): List<T> {
        val ordered = when (sort) {
            PlaylistSort.NAME -> items.sortedBy { name(it).lowercase() }
            PlaylistSort.COUNT -> items.sortedBy { count(it) }
            PlaylistSort.DURATION -> items.sortedBy { durationMs(it) }
            PlaylistSort.SAVED -> items
        }
        return if (ascending) ordered else ordered.asReversed()
    }
}
