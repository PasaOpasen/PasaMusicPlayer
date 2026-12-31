package com.pasa.musicplayer.domain

object HiddenTabs {
    const val HOME = "home"
    const val LIBRARY = "library"
    const val QUEUES = "queues"
    const val STATIONS = "stations"
    const val TAGS = "tags"
    const val ARTISTS = "artists"
    const val ALBUMS = "albums"
    const val FOLDERS = "folders"

    val REQUIRED: Set<String> = setOf(HOME, LIBRARY, QUEUES)

    val HIDEABLE: List<Pair<String, String>> = listOf(
        STATIONS to "Станции",
        TAGS to "Теги",
        ARTISTS to "Исполнители",
        ALBUMS to "Альбомы",
        FOLDERS to "Папки",
    )

    fun canHide(route: String): Boolean = route !in REQUIRED && HIDEABLE.any { it.first == route }

    fun visible(hidden: Set<String>, route: String): Boolean =
        route in REQUIRED || route !in decode(encode(hidden))

    fun encode(hidden: Set<String>): String =
        HIDEABLE.map { it.first }.filter { it in hidden }.joinToString(",")

    fun decode(raw: String?): Set<String> {
        val known = HIDEABLE.map { it.first }.toSet()
        return raw.orEmpty().split(',').map { it.trim() }.filter { it in known }.toSet()
    }
}
