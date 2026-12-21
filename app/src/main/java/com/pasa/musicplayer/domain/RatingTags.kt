package com.pasa.musicplayer.domain

object RatingTags {
    val ALL: List<String> = (1..10).map { "$it/10" }

    fun isRatingTag(name: String): Boolean =
        ALL.any { it.equals(name, ignoreCase = true) }

    fun sortKey(name: String): Int =
        name.substringBefore("/").toIntOrNull() ?: Int.MAX_VALUE
}
