package com.pasa.musicplayer.domain

object TagPins {
    fun ordered(tags: List<Tag>, pinnedIds: Collection<Long>): List<Tag> {
        if (pinnedIds.isEmpty()) return tags
        val pinned = pinnedIds.mapNotNull { id -> tags.firstOrNull { it.id == id } }
        val pinnedSet = pinned.map { it.id }.toSet()
        return pinned + tags.filter { it.id !in pinnedSet }
    }
}
