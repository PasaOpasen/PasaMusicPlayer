package com.pasa.musicplayer.domain

object DurationTags {
    const val UP_TO_1 = "< 1 мин."
    const val OVER_1 = "> 1 мин."
    const val UP_TO_3 = "< 3 мин."
    const val OVER_3 = "> 3 мин."
    const val UP_TO_5 = "< 5 мин."
    const val UP_TO_10 = "< 10 мин."
    const val OVER_5 = "> 5 мин."
    const val OVER_10 = "> 10 мин."

    private val LEGACY = mapOf(
        "до 1 минуты" to UP_TO_1,
        "дольше 1 минуты" to OVER_1,
        "до 3 минут" to UP_TO_3,
        "дольше 3 минут" to OVER_3,
        "до 5 минут" to UP_TO_5,
        "до 10 минут" to UP_TO_10,
        "дольше 5 минут" to OVER_5,
        "дольше 10 минут" to OVER_10,
    )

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
        ALL.any { it.equals(name, ignoreCase = true) } || canonical(name) != name

    fun canonical(name: String): String = LEGACY[name.trim().lowercase()] ?: name

    fun namesFor(durationMs: Long): Set<String> {
        val duration = durationMs.coerceAtLeast(0L)
        val key = (if (duration <= ONE_MINUTE_MS) 1 else 0) or
            (if (duration <= THREE_MINUTES_MS) 2 else 0) or
            (if (duration <= FIVE_MINUTES_MS) 4 else 0) or
            (if (duration <= TEN_MINUTES_MS) 8 else 0)
        return NAME_SETS[key]
    }

    private val NAME_SETS: Array<Set<String>> = Array(16) { key ->
        val tags = linkedSetOf<String>()
        if (key and 1 != 0) tags += UP_TO_1 else tags += OVER_1
        if (key and 2 != 0) tags += UP_TO_3 else tags += OVER_3
        if (key and 4 != 0) tags += UP_TO_5
        if (key and 8 != 0) tags += UP_TO_10
        if (key and 4 == 0) tags += OVER_5
        if (key and 8 == 0) tags += OVER_10
        tags
    }
}
