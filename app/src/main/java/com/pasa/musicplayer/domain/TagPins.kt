package com.pasa.musicplayer.domain

object PinOrder {
    fun <T, I> first(items: List<T>, pinnedIds: Collection<I>, id: (T) -> I): List<T> {
        if (pinnedIds.isEmpty()) return items
        val pinnedSet = pinnedIds.toSet()
        val pinned = pinnedIds.mapNotNull { pin -> items.firstOrNull { id(it) == pin } }
        return pinned + items.filter { id(it) !in pinnedSet }
    }
}

object TagPins {
    fun ordered(tags: List<Tag>, pinnedIds: Collection<Long>): List<Tag> {
        if (pinnedIds.isEmpty()) return tags
        val pinned = pinnedIds.mapNotNull { id -> tags.firstOrNull { it.id == id } }
        val pinnedSet = pinned.map { it.id }.toSet()
        return pinned + tags.filter { it.id !in pinnedSet }
    }

    fun forSongWindow(
        tags: List<Tag>,
        pinnedIds: Collection<Long>,
        recentIds: Collection<Long>,
    ): List<Tag> {
        val pinned = pinnedIds.mapNotNull { id -> tags.firstOrNull { it.id == id } }
        val pinnedSet = pinned.map { it.id }.toSet()
        val recent = recentIds.mapNotNull { id -> tags.firstOrNull { it.id == id } }
            .filter { it.id !in pinnedSet }
        val used = pinnedSet + recent.map { it.id }
        return pinned + recent + tags.filter { it.id !in used }
    }

    const val PINNED_MARK = "★"
    const val RECENT_MARK = "◷"

    fun songWindowLabel(
        tag: Tag,
        pinnedIds: Collection<Long>,
        recentIds: Collection<Long>,
    ): String {
        val mark = when (tag.id) {
            in pinnedIds -> PINNED_MARK
            in recentIds -> RECENT_MARK
            else -> return tag.name
        }
        return "$mark ${tag.name}"
    }
}
