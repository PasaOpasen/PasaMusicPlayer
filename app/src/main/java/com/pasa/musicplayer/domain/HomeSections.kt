package com.pasa.musicplayer.domain

object HomeSections {
    const val LAST_SONG = "last_song"
    const val PLAY_ACTIONS = "play_actions"
    const val TIMER = "timer"
    const val LAST_SEARCH = "last_search"
    const val LIBRARY = "library"
    const val WEEK_STATS = "week_stats"
    const val MONTH_STATS = "month_stats"
    const val UNAVAILABLE = "unavailable"
    const val PINNED_QUEUES = "pinned_queues"
    const val PINNED_STATIONS = "pinned_stations"
    const val HIGH_RATED = "high_rated"
    const val UNRATED = "unrated"
    const val PINNED_TAGS = "pinned_tags"
    const val RECENT_TAGS = "recent_tags"
    const val RECENT_ALBUMS = "recent_albums"
    const val RECENT_ARTISTS = "recent_artists"
    const val RECENT_SONGS = "recent_songs"
    const val ADDED_SONGS = "added_songs"

    val ALL: List<Pair<String, String>> = listOf(
        LAST_SONG to "Последняя песня",
        PLAY_ACTIONS to "Перемешать всё и случайная песня",
        TIMER to "Таймер",
        LAST_SEARCH to "Последний поиск",
        LIBRARY to "Библиотека",
        WEEK_STATS to "Статистика за неделю",
        MONTH_STATS to "Статистика за месяц",
        UNAVAILABLE to "Недоступные песни",
        PINNED_QUEUES to "Закреплённые очереди",
        PINNED_STATIONS to "Закреплённые станции",
        HIGH_RATED to "Песни с высокой оценкой",
        UNRATED to "Песни без оценки",
        PINNED_TAGS to "Закреплённые теги",
        RECENT_TAGS to "Недавно использованные теги",
        RECENT_ALBUMS to "Недавно открытые альбомы",
        RECENT_ARTISTS to "Недавно открытые исполнители",
        RECENT_SONGS to "Недавно прослушанные",
        ADDED_SONGS to "Недавно добавленные",
    )

    fun visible(hidden: Set<String>, id: String): Boolean = id !in hidden

    fun encode(hidden: Set<String>): String =
        ALL.map { it.first }.filter { it in hidden }.joinToString(",")

    fun decode(raw: String?): Set<String> {
        val known = ALL.map { it.first }.toSet()
        return raw.orEmpty().split(',').map { it.trim() }.filter { it in known }.toSet()
    }
}
