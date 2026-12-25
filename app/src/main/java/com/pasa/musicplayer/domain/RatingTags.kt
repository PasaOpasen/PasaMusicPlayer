package com.pasa.musicplayer.domain

object RatingTags {
    const val NONE = "нет оценки"

    val SCORES: List<String> = (1..10).map { "$it/10" }

    val ALL: List<String> = listOf(NONE) + SCORES

    fun isRatingTag(name: String): Boolean =
        ALL.any { it.equals(name, ignoreCase = true) }

    fun isScoreTag(name: String): Boolean =
        SCORES.any { it.equals(name, ignoreCase = true) }

    fun score(name: String): Int? =
        name.substringBefore("/").toIntOrNull()?.takeIf { isScoreTag(name) }

    fun sortKey(name: String): Int =
        if (name.equals(NONE, ignoreCase = true)) {
            0
        } else {
            name.substringBefore("/").toIntOrNull() ?: Int.MAX_VALUE
        }
}
