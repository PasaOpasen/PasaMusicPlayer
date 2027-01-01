package com.pasa.musicplayer.domain

object PreviousRestart {
    const val MINI_DEFAULT_MS = 10_000L
    const val PLAYER_DEFAULT_MS = 3_000L
    val OPTIONS_MS: List<Long> = listOf(0L, 3_000L, 5_000L, 10_000L, 20_000L, 30_000L)

    fun normalize(ms: Long, fallback: Long): Long =
        OPTIONS_MS.firstOrNull { it == ms } ?: fallback

    fun shouldRestart(positionMs: Long, restartAfterMs: Long): Boolean =
        restartAfterMs > 0L && positionMs > restartAfterMs

    fun label(ms: Long): String = when (ms) {
        0L -> "Сразу к предыдущей"
        3_000L -> "3 секунды"
        5_000L -> "5 секунд"
        10_000L -> "10 секунд"
        20_000L -> "20 секунд"
        30_000L -> "30 секунд"
        else -> label(normalize(ms, PLAYER_DEFAULT_MS))
    }

    fun behaviorHint(): String =
        "Если текущая песня играет дольше выбранного времени, кнопка начинает её сначала. " +
            "Если играет меньше, открывается предыдущая песня. " +
            "«Сразу к предыдущей» всегда открывает предыдущую песню."
}
