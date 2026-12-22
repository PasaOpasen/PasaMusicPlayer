package com.pasa.musicplayer.domain

object DurationTags {
    const val UP_TO_1 = "до 1 минуты"
    const val OVER_1 = "дольше 1 минуты"
    const val UP_TO_3 = "до 3 минут"
    const val OVER_3 = "дольше 3 минут"
    const val UP_TO_5 = "до 5 минут"
    const val UP_TO_10 = "до 10 минут"
    const val OVER_5 = "дольше 5 минут"
    const val OVER_10 = "дольше 10 минут"

    const val ONE_MINUTE_MS = 60_000L
    const val THREE_MINUTES_MS = 3 * 60_000L
    const val FIVE_MINUTES_MS = 5 * 60_000L
    const val TEN_MINUTES_MS = 10 * 60_000L

    val ALL: List<String> = listOf(
        UP_TO_1,
        OVER_1,
        UP_TO_3,
        OVER_3,
        UP_TO_5,
        UP_TO_10,
        OVER_5,
        OVER_10,
    )

    fun isDurationTag(name: String): Boolean =
        ALL.any { it.equals(name, ignoreCase = true) }

    fun namesFor(durationMs: Long): Set<String> {
        val duration = durationMs.coerceAtLeast(0L)
        val tags = linkedSetOf<String>()
        if (duration <= ONE_MINUTE_MS) tags += UP_TO_1
        if (duration > ONE_MINUTE_MS) tags += OVER_1
        if (duration <= THREE_MINUTES_MS) tags += UP_TO_3
        if (duration > THREE_MINUTES_MS) tags += OVER_3
        if (duration <= FIVE_MINUTES_MS) tags += UP_TO_5
        if (duration <= TEN_MINUTES_MS) tags += UP_TO_10
        if (duration > FIVE_MINUTES_MS) tags += OVER_5
        if (duration > TEN_MINUTES_MS) tags += OVER_10
        return tags
    }
}
