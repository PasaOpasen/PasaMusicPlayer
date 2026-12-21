package com.pasa.musicplayer.domain

object DurationTags {
    const val UP_TO_5 = "до 5 минут"
    const val UP_TO_10 = "до 10 минут"
    const val OVER_5 = "дольше 5 минут"
    const val OVER_10 = "дольше 10 минут"

    const val FIVE_MINUTES_MS = 5 * 60_000L
    const val TEN_MINUTES_MS = 10 * 60_000L

    val ALL: List<String> = listOf(UP_TO_5, UP_TO_10, OVER_5, OVER_10)

    fun isDurationTag(name: String): Boolean =
        ALL.any { it.equals(name, ignoreCase = true) }

    fun namesFor(durationMs: Long): Set<String> {
        val duration = durationMs.coerceAtLeast(0L)
        val tags = linkedSetOf<String>()
        if (duration <= FIVE_MINUTES_MS) tags += UP_TO_5
        if (duration <= TEN_MINUTES_MS) tags += UP_TO_10
        if (duration > FIVE_MINUTES_MS) tags += OVER_5
        if (duration > TEN_MINUTES_MS) tags += OVER_10
        return tags
    }
}
