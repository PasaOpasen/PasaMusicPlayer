package com.pasa.musicplayer.domain

object RatingTags {
    const val NONE = "нет оценки"

    val SCORES: List<String> = (1..10).map { "$it/10" }

    val ALL: List<String> = listOf(NONE) + SCORES

    fun isRatingTag(name: String): Boolean =
        name.equals(NONE, ignoreCase = true) || score(name) != null

    fun isScoreTag(name: String): Boolean = score(name) != null

    fun score(name: String): Int? {
        if (name.length < 3 || !name.endsWith("/10", ignoreCase = true)) return null
        val value = name.substringBefore("/").toIntOrNull() ?: return null
        return value.takeIf { it in 1..10 }
    }

    fun sortKey(name: String): Int =
        if (name.equals(NONE, ignoreCase = true)) {
            0
        } else {
            name.substringBefore("/").toIntOrNull() ?: Int.MAX_VALUE
        }
}
