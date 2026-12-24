package com.pasa.musicplayer.domain

object SongShareText {
    fun message(tags: List<Tag>, latestReleaseUrl: String): String {
        val lines = mutableListOf<String>()
        tags.firstOrNull { RatingTags.isScoreTag(it.name) }?.name?.let { rating ->
            lines += "Оцениваю эту песню на $rating"
        }
        val userTags = tags
            .filter { !it.isAutomatic && !RatingTags.isRatingTag(it.name) }
            .map { it.name }
            .sortedBy { it.lowercase() }
        if (userTags.isNotEmpty()) {
            lines += "Теги: ${userTags.joinToString(", ")}"
        }
        lines += "Слушаю через PasaMusicPlayer"
        lines += latestReleaseUrl
        return lines.joinToString("\n")
    }
}
