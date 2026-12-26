package com.pasa.musicplayer.data

import com.pasa.musicplayer.domain.DurationTags
import com.pasa.musicplayer.domain.LibraryException
import com.pasa.musicplayer.domain.MusicLibrary
import com.pasa.musicplayer.domain.RatingTags
import com.pasa.musicplayer.domain.Song
import com.pasa.musicplayer.domain.SongFilter

object LibraryBackup {
    fun encode(library: MusicLibrary): String {
        val tags = library.tags()
        val songs = library.songs()
        val out = StringBuilder()
        out.append("{\n")
        out.append("  \"format\": 1,\n")
        out.append("  \"tags\": [\n")
        tags.filter { !it.isSystem }.forEachIndexed { index, tag ->
            out.append("    ").append(quote(tag.name))
            out.append(if (index == tags.count { !it.isSystem } - 1) "\n" else ",\n")
        }
        out.append("  ],\n")
        out.append("  \"songs\": [\n")
        songs.forEachIndexed { index, song ->
            val tagNames = library.tagsForSong(song.id)
                .filter { !it.isAutomatic }
                .map { it.name }
            out.append("    {")
            out.append("\"key\": ").append(quote(songKey(song))).append(", ")
            out.append("\"tags\": [")
            out.append(tagNames.joinToString(", ") { quote(it) })
            out.append("]}")
            out.append(if (index == songs.lastIndex) "\n" else ",\n")
        }
        out.append("  ],\n")
        out.append("  \"queues\": [\n")
        val queues = library.queues()
        queues.forEachIndexed { index, queue ->
            val keys = queue.songIds.mapNotNull { id -> library.song(id)?.let(::songKey) }
            out.append("    {")
            out.append("\"name\": ").append(quote(queue.name)).append(", ")
            out.append("\"search\": ").append(queue.isSearchQueue).append(", ")
            out.append("\"recent\": ").append(queue.isRecentQueue).append(", ")
            out.append("\"index\": ").append(queue.currentIndex).append(", ")
            out.append("\"position\": ").append(queue.positionMs).append(", ")
            out.append("\"shuffle\": ").append(queue.shuffleEnabled).append(", ")
            out.append("\"repeat\": ").append(queue.repeatMode).append(", ")
            out.append("\"speed\": ").append(queue.playbackSpeed).append(", ")
            out.append("\"songs\": [")
            out.append(keys.joinToString(", ") { quote(it) })
            out.append("]}")
            out.append(if (index == queues.lastIndex) "\n" else ",\n")
        }
        out.append("  ],\n")
        out.append("  \"stations\": [\n")
        val stations = library.stations()
        stations.forEachIndexed { index, station ->
            out.append("    {")
            out.append("\"name\": ").append(quote(station.name)).append(", ")
            out.append("\"title\": ").append(quote(station.filter.titleQuery)).append(", ")
            out.append("\"min\": ").append(station.filter.minDurationMs ?: "null").append(", ")
            out.append("\"max\": ").append(station.filter.maxDurationMs ?: "null").append(", ")
            out.append("\"minTags\": ").append(station.filter.minUserTagCount ?: "null").append(", ")
            out.append("\"maxTags\": ").append(station.filter.maxUserTagCount ?: "null").append(", ")
            out.append("\"minRating\": ").append(station.filter.minRating ?: "null").append(", ")
            out.append("\"maxRating\": ").append(station.filter.maxRating ?: "null").append(", ")
            out.append("\"any\": ").append(station.filter.matchAnyRequiredTag).append(", ")
            out.append("\"album\": ").append(quote(station.filter.albumQuery)).append(", ")
            out.append("\"maxExclusive\": ").append(station.filter.maxDurationExclusive).append(", ")
            out.append("\"system\": ").append(station.isSystem).append(", ")
            out.append("\"systemKind\": ").append(quote(station.systemKind)).append(", ")
            out.append("\"required\": [")
            out.append(tagNames(library, station.filter.requiredTagIds).joinToString(", ") { quote(it) })
            out.append("], ")
            out.append("\"excluded\": [")
            out.append(tagNames(library, station.filter.excludedTagIds).joinToString(", ") { quote(it) })
            out.append("], ")
            out.append("\"shuffle\": ").append(station.shuffleEnabled).append(", ")
            out.append("\"repeat\": ").append(station.repeatMode).append(", ")
            out.append("\"speed\": ").append(station.playbackSpeed)
            out.append("}")
            out.append(if (index == stations.lastIndex) "\n" else ",\n")
        }
        out.append("  ]\n")
        out.append("}\n")
        return out.toString()
    }

    internal fun parse(text: String): JsonObject {
        val root = JsonParser(text).parseObject()
        if (root.int("format") != 1) {
            throw LibraryException("Этот файл резервной копии не поддерживается")
        }
        return root
    }

    fun restore(library: MusicLibrary, text: String) {
        restore(library, parse(text))
    }

    internal fun restore(library: MusicLibrary, root: JsonObject) {
        root.stringList("tags").forEach { name ->
            if (library.tags().none { it.name.equals(name, ignoreCase = true) }) {
                library.createTag(name)
            }
        }
        val tagsByKey = root.objectList("songs").associate { item ->
            item.string("key") to item.stringList("tags")
        }
        library.songs().forEach { song ->
            library.tagsForSong(song.id)
                .filter { !it.isAutomatic }
                .forEach { library.removeTagFromSong(song.id, it.id) }
            val wanted = tagsByKey[songKey(song)] ?: return@forEach
            wanted.forEach { tagName ->
                val tag = library.tags().firstOrNull { it.name.equals(tagName, ignoreCase = true) }
                if (tag != null && !tag.isAutomatic) {
                    library.addTagToSong(song.id, tag.id)
                }
            }
        }
        library.songs().forEach { song ->
            if (library.tagsForSong(song.id).none { RatingTags.isScoreTag(it.name) }) {
                library.setSongRating(song.id, RatingTags.NONE)
            }
        }
        library.stations().filter { !it.isSystem }.map { it.id }.forEach { library.deleteStation(it) }
        root.objectList("stations").forEach { item ->
            if (item.has("system") && item.bool("system")) return@forEach
            val name = item.string("name").trim()
            if (name.isEmpty() || library.stations().any { it.name.equals(name, ignoreCase = true) }) return@forEach
            if (name.equals(MusicLibrary.RINGTONES_STATION_NAME, ignoreCase = true) ||
                name.equals(MusicLibrary.HIGH_RATING_STATION_NAME, ignoreCase = true)
            ) {
                return@forEach
            }
            val station = library.createStation(name, filterFrom(library, item))
            applyStationModes(library, station.id, item)
        }
        library.ensureSystemStations()
        val backupQueues = root.objectList("queues")
        val searchBackup = backupQueues.firstOrNull { it.bool("search") }
        if (searchBackup != null) {
            val search = library.searchQueue()
            library.replaceQueueSongs(
                search.id,
                resolveSongs(library, searchBackup.stringList("songs")),
                searchBackup.int("index"),
                searchBackup.long("position"),
            )
            applyQueueModes(library, search.id, searchBackup)
        }
        val recentBackup = backupQueues.firstOrNull { it.bool("recent") }
        if (recentBackup != null) {
            val recent = library.recentQueue()
            library.replaceQueueSongs(
                recent.id,
                resolveSongs(library, recentBackup.stringList("songs")),
                recentBackup.int("index"),
                recentBackup.long("position"),
            )
            applyQueueModes(library, recent.id, recentBackup)
        }
        library.queues().filter { !it.isSearchQueue && !it.isRecentQueue }.map { it.id }.forEach { id ->
            if (library.queues().size > 1) library.deleteQueue(id)
        }
        backupQueues.filter { !it.bool("search") && !it.bool("recent") }.forEach { item ->
            val queue = library.createQueue(item.string("name"))
            library.replaceQueueSongs(
                queue.id,
                resolveSongs(library, item.stringList("songs")),
                item.int("index"),
                item.long("position"),
            )
            applyQueueModes(library, queue.id, item)
        }
        if (library.queues().none { !it.isSearchQueue && !it.isRecentQueue }) {
            library.createQueue("Очередь 1")
        }
    }

    fun merge(library: MusicLibrary, text: String) {
        merge(library, parse(text))
    }

    internal fun merge(library: MusicLibrary, root: JsonObject) {
        root.stringList("tags").forEach { name ->
            if (name.isBlank()) return@forEach
            if (library.tags().none { it.name.equals(name, ignoreCase = true) }) {
                library.createTag(name)
            }
        }
        val tagsByKey = root.objectList("songs").associate { item ->
            item.string("key") to item.stringList("tags")
        }
        library.songs().forEach { song ->
            val wanted = tagsByKey[songKey(song)] ?: return@forEach
            val currentRating = library.tagsForSong(song.id).firstOrNull { RatingTags.isScoreTag(it.name) }?.name
            wanted.forEach { tagName ->
                val tag = library.tags().firstOrNull { it.name.equals(tagName, ignoreCase = true) } ?: return@forEach
                if (tag.isAutomatic) return@forEach
                if (RatingTags.isRatingTag(tag.name)) {
                    if (currentRating == null && RatingTags.isScoreTag(tag.name)) {
                        library.setSongRating(song.id, tag.name)
                    }
                    return@forEach
                }
                library.addTagToSong(song.id, tag.id)
            }
        }
        library.songs().forEach { song ->
            if (library.tagsForSong(song.id).none { RatingTags.isScoreTag(it.name) }) {
                library.setSongRating(song.id, RatingTags.NONE)
            }
        }
        root.objectList("stations").forEach { item ->
            val name = item.string("name").trim()
            if (name.isEmpty()) return@forEach
            if (item.has("system") && item.bool("system")) return@forEach
            if (library.stations().any { it.name.equals(name, ignoreCase = true) }) return@forEach
            if (name.equals(MusicLibrary.RINGTONES_STATION_NAME, ignoreCase = true) ||
                name.equals(MusicLibrary.HIGH_RATING_STATION_NAME, ignoreCase = true)
            ) {
                return@forEach
            }
            val station = library.createStation(name, filterFrom(library, item))
            applyStationModes(library, station.id, item)
        }
        val backupQueues = root.objectList("queues")
        backupQueues.filter { !it.bool("search") && !it.bool("recent") }.forEach { item ->
            val name = item.string("name").trim()
            if (name.isEmpty()) return@forEach
            if (library.queues().any { it.name.equals(name, ignoreCase = true) }) return@forEach
            val queue = library.createQueue(name)
            library.replaceQueueSongs(
                queue.id,
                resolveSongs(library, item.stringList("songs")),
                item.int("index"),
                item.long("position"),
            )
            applyQueueModes(library, queue.id, item)
        }
        backupQueues.firstOrNull { it.bool("search") }?.let { searchBackup ->
            val search = library.searchQueue()
            resolveSongs(library, searchBackup.stringList("songs")).forEach { songId ->
                library.enqueue(search.id, songId)
            }
        }
        backupQueues.firstOrNull { it.bool("recent") }?.let { recentBackup ->
            val recent = library.recentQueue()
            resolveSongs(library, recentBackup.stringList("songs")).forEach { songId ->
                library.enqueue(recent.id, songId)
            }
        }
    }

    private fun applyQueueModes(library: MusicLibrary, queueId: Int, item: JsonObject) {
        if (!item.has("shuffle") && !item.has("repeat") && !item.has("speed")) return
        library.setQueuePlaybackModes(
            queueId,
            item.bool("shuffle"),
            item.int("repeat"),
            item.float("speed").takeIf { it > 0f } ?: 1f,
        )
    }

    private fun applyStationModes(library: MusicLibrary, stationId: Long, item: JsonObject) {
        if (!item.has("shuffle") && !item.has("repeat") && !item.has("speed")) return
        library.setStationPlaybackModes(
            stationId,
            item.bool("shuffle"),
            item.int("repeat"),
            item.float("speed").takeIf { it > 0f } ?: 1f,
        )
    }

    fun songKey(song: Song): String =
        song.fingerprint.ifBlank { "meta:${song.title}|${song.artist}|${song.album}|${song.durationMs}" }

    private fun tagNames(library: MusicLibrary, ids: Set<Long>): List<String> =
        ids.mapNotNull { id -> library.tag(id)?.name }

    private fun resolveSongs(library: MusicLibrary, keys: List<String>): List<Long> {
        val byKey = library.songs().associateBy(::songKey)
        return keys.mapNotNull { key -> byKey[key]?.id }
    }

    private fun filterFrom(library: MusicLibrary, item: JsonObject): SongFilter {
        fun ids(names: List<String>): Set<Long> = names.mapNotNull { name ->
            val wanted = DurationTags.canonical(name)
            library.tags().firstOrNull { it.name.equals(wanted, ignoreCase = true) }?.id
        }.toSet()
        return SongFilter(
            titleQuery = item.string("title"),
            minDurationMs = item.longOrNull("min"),
            maxDurationMs = item.longOrNull("max"),
            minUserTagCount = item.intOrNull("minTags"),
            maxUserTagCount = item.intOrNull("maxTags"),
            minRating = item.intOrNull("minRating"),
            maxRating = item.intOrNull("maxRating"),
            matchAnyRequiredTag = item.has("any") && item.bool("any"),
            requiredTagIds = ids(item.stringList("required")),
            excludedTagIds = ids(item.stringList("excluded")),
            albumQuery = item.string("album"),
            maxDurationExclusive = item.has("maxExclusive") && item.bool("maxExclusive"),
        )
    }

    private fun quote(value: String): String = buildString {
        append('"')
        value.forEach { ch ->
            when (ch) {
                '\\' -> append("\\\\")
                '"' -> append("\\\"")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                else -> append(ch)
            }
        }
        append('"')
    }
}

internal class JsonObject(private val values: Map<String, Any?>) {
    fun string(key: String): String = values[key] as? String ?: ""
    fun int(key: String): Int = (values[key] as? Number)?.toInt() ?: 0
    fun long(key: String): Long = (values[key] as? Number)?.toLong() ?: 0L
    fun float(key: String): Float = (values[key] as? Number)?.toFloat() ?: 0f
    fun longOrNull(key: String): Long? = (values[key] as? Number)?.toLong()
    fun intOrNull(key: String): Int? = (values[key] as? Number)?.toInt()
    fun bool(key: String): Boolean = values[key] as? Boolean ?: false
    fun has(key: String): Boolean = values.containsKey(key)
    @Suppress("UNCHECKED_CAST")
    fun stringList(key: String): List<String> = (values[key] as? List<*>)?.mapNotNull { it as? String }.orEmpty()
    @Suppress("UNCHECKED_CAST")
    fun objectList(key: String): List<JsonObject> =
        (values[key] as? List<*>)?.mapNotNull { it as? JsonObject }.orEmpty()
}

internal class JsonParser(private val text: String) {
    private var index = 0

    fun parseObject(): JsonObject {
        val value = parseValue()
        if (value !is JsonObject) throw LibraryException("Не удалось прочитать резервную копию")
        return value
    }

    private fun parseValue(): Any? {
        skipSpace()
        if (index >= text.length) throw LibraryException("Не удалось прочитать резервную копию")
        return when (text[index]) {
            '{' -> parseMap()
            '[' -> parseList()
            '"' -> parseString()
            't' -> parseLiteral("true", true)
            'f' -> parseLiteral("false", false)
            'n' -> parseLiteral("null", null)
            else -> parseNumber()
        }
    }

    private fun parseMap(): JsonObject {
        expect('{')
        val values = linkedMapOf<String, Any?>()
        skipSpace()
        if (peek('}')) {
            index++
            return JsonObject(values)
        }
        while (true) {
            skipSpace()
            val key = parseString()
            skipSpace()
            expect(':')
            values[key] = parseValue()
            skipSpace()
            when {
                peek(',') -> index++
                peek('}') -> {
                    index++
                    return JsonObject(values)
                }
                else -> throw LibraryException("Не удалось прочитать резервную копию")
            }
        }
    }

    private fun parseList(): List<Any?> {
        expect('[')
        val values = mutableListOf<Any?>()
        skipSpace()
        if (peek(']')) {
            index++
            return values
        }
        while (true) {
            values += parseValue()
            skipSpace()
            when {
                peek(',') -> index++
                peek(']') -> {
                    index++
                    return values
                }
                else -> throw LibraryException("Не удалось прочитать резервную копию")
            }
        }
    }

    private fun parseString(): String {
        expect('"')
        val out = StringBuilder()
        while (index < text.length) {
            when (val ch = text[index++]) {
                '"' -> return out.toString()
                '\\' -> {
                    if (index >= text.length) break
                    when (val escaped = text[index++]) {
                        '"', '\\', '/' -> out.append(escaped)
                        'n' -> out.append('\n')
                        'r' -> out.append('\r')
                        't' -> out.append('\t')
                        else -> out.append(escaped)
                    }
                }
                else -> out.append(ch)
            }
        }
        throw LibraryException("Не удалось прочитать резервную копию")
    }

    private fun parseNumber(): Number {
        val start = index
        if (peek('-')) index++
        while (index < text.length && text[index].isDigit()) index++
        var decimal = false
        if (peek('.')) {
            decimal = true
            index++
            while (index < text.length && text[index].isDigit()) index++
        }
        val raw = text.substring(start, index)
        return if (decimal) {
            raw.toDoubleOrNull() ?: throw LibraryException("Не удалось прочитать резервную копию")
        } else {
            raw.toLongOrNull() ?: throw LibraryException("Не удалось прочитать резервную копию")
        }
    }

    private fun parseLiteral(literal: String, value: Any?): Any? {
        if (!text.startsWith(literal, index)) throw LibraryException("Не удалось прочитать резервную копию")
        index += literal.length
        return value
    }

    private fun skipSpace() {
        while (index < text.length && text[index].isWhitespace()) index++
    }

    private fun expect(ch: Char) {
        skipSpace()
        if (!peek(ch)) throw LibraryException("Не удалось прочитать резервную копию")
        index++
    }

    private fun peek(ch: Char): Boolean = index < text.length && text[index] == ch
}
