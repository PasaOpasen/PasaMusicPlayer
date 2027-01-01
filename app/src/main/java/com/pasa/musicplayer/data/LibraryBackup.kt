package com.pasa.musicplayer.data

import com.pasa.musicplayer.domain.DurationTags
import com.pasa.musicplayer.domain.LibraryException
import com.pasa.musicplayer.domain.MusicLibrary
import com.pasa.musicplayer.domain.RatingTags
import com.pasa.musicplayer.domain.Song
import com.pasa.musicplayer.domain.SongFilter

object LibraryBackup {
    private const val FORMAT_V1 = 1
    private const val FORMAT_V2 = 2
    private const val FORMAT_V3 = 3

    fun encode(library: MusicLibrary, settings: AppSettings? = null): String {
        val songs = library.songs()
        val indexById = songs.mapIndexed { index, song -> song.id to index }.toMap()
        val tagsByName = linkedMapOf<String, MutableList<Int>>()
        library.tags()
            .filter { !it.isSystem && !it.isAutomatic && !RatingTags.isRatingTag(it.name) }
            .forEach { tagsByName[it.name] = mutableListOf() }
        songs.forEachIndexed { index, song ->
            library.tagsForSong(song.id).forEach { tag ->
                if (tag.isAutomatic || tag.name.equals(RatingTags.NONE, ignoreCase = true)) return@forEach
                if (RatingTags.isScoreTag(tag.name) || (!tag.isSystem && !tag.isAutomatic)) {
                    tagsByName.getOrPut(tag.name) { mutableListOf() }.add(index)
                }
            }
        }
        val out = StringBuilder()
        out.append("{\n")
        out.append("  \"format\": ").append(if (settings == null) FORMAT_V2 else FORMAT_V3).append(",\n")
        out.append("  \"songs\": [\n")
        songs.forEachIndexed { index, song ->
            out.append("    ").append(quote(songKey(song)))
            out.append(if (index == songs.lastIndex) "\n" else ",\n")
        }
        out.append("  ],\n")
        out.append("  \"tags\": {\n")
        val tagEntries = tagsByName.entries.toList()
        tagEntries.forEachIndexed { index, (name, indices) ->
            out.append("    ").append(quote(name)).append(": [")
            out.append(indices.joinToString(", "))
            out.append("]")
            out.append(if (index == tagEntries.lastIndex) "\n" else ",\n")
        }
        out.append("  },\n")
        out.append("  \"queues\": [\n")
        val queues = library.queues()
        queues.forEachIndexed { index, queue ->
            val songIndices = queue.songIds.mapNotNull { id -> indexById[id] }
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
            out.append(songIndices.joinToString(", "))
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
            out.append("\"unavailable\": ").append(station.filter.unavailableOnly).append(", ")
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
        out.append("  ]")
        if (settings != null) {
            out.append(",\n")
            out.append("  \"settings\": ").append(SettingsBackup.encode(settings)).append("\n")
        } else {
            out.append("\n")
        }
        out.append("}\n")
        return out.toString()
    }

    internal fun parse(text: String): JsonObject {
        val root = JsonParser(text).parseObject()
        val format = root.int("format")
        if (format != FORMAT_V1 && format != FORMAT_V2 && format != FORMAT_V3) {
            throw LibraryException("Этот файл резервной копии не поддерживается")
        }
        return root
    }

    fun settingsOf(text: String): AppSettings? = SettingsBackup.decode(parse(text).obj("settings"))

    fun restore(library: MusicLibrary, text: String) {
        val parsed = parse(text)
        val before = library.snapshot()
        try {
            restore(library, parsed)
        } catch (error: Throwable) {
            library.restore(before)
            throw error
        }
    }

    internal fun restore(library: MusicLibrary, root: JsonObject) {
        val backup = decode(root)
        backup.userTags.forEach { name ->
            if (library.tags().none { it.name.equals(name, ignoreCase = true) }) {
                library.createTag(name)
            }
        }
        library.songs().forEach { song ->
            library.tagsForSong(song.id)
                .filter { !it.isAutomatic }
                .forEach { library.removeTagFromSong(song.id, it.id) }
            val wanted = backup.tagsByKey[songKey(song)] ?: return@forEach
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
        backup.stations.forEach { item ->
            if (item.has("system") && item.bool("system")) return@forEach
            val name = item.string("name").trim()
            if (name.isEmpty() || library.stations().any { it.name.equals(name, ignoreCase = true) }) return@forEach
            if (MusicLibrary.isSystemStationName(name)) return@forEach
            val station = library.createStation(name, filterFrom(library, item))
            applyStationModes(library, station.id, item)
        }
        library.ensureSystemStations()
        val searchBackup = backup.queues.firstOrNull { it.item.bool("search") }
        if (searchBackup != null) {
            val search = library.searchQueue()
            library.replaceQueueSongs(
                search.id,
                resolveSongs(library, searchBackup.songKeys),
                searchBackup.item.int("index"),
                searchBackup.item.long("position"),
            )
            applyQueueModes(library, search.id, searchBackup.item)
        }
        val recentBackup = backup.queues.firstOrNull { it.item.bool("recent") }
        if (recentBackup != null) {
            val recent = library.recentQueue()
            library.replaceQueueSongs(
                recent.id,
                resolveSongs(library, recentBackup.songKeys),
                recentBackup.item.int("index"),
                recentBackup.item.long("position"),
            )
            applyQueueModes(library, recent.id, recentBackup.item)
        }
        library.queues().filter { !it.isSearchQueue && !it.isRecentQueue }.map { it.id }.forEach { id ->
            if (library.queues().size > 1) library.deleteQueue(id)
        }
        backup.queues.filter { !it.item.bool("search") && !it.item.bool("recent") }.forEach { queueBackup ->
            val queue = library.createQueue(queueBackup.item.string("name"))
            library.replaceQueueSongs(
                queue.id,
                resolveSongs(library, queueBackup.songKeys),
                queueBackup.item.int("index"),
                queueBackup.item.long("position"),
            )
            applyQueueModes(library, queue.id, queueBackup.item)
        }
        if (library.queues().none { !it.isSearchQueue && !it.isRecentQueue }) {
            library.createQueue("Очередь 1")
        }
    }

    fun merge(library: MusicLibrary, text: String) {
        merge(library, parse(text))
    }

    internal fun merge(library: MusicLibrary, root: JsonObject) {
        val backup = decode(root)
        backup.userTags.forEach { name ->
            if (name.isBlank()) return@forEach
            if (library.tags().none { it.name.equals(name, ignoreCase = true) }) {
                library.createTag(name)
            }
        }
        library.songs().forEach { song ->
            val wanted = backup.tagsByKey[songKey(song)] ?: return@forEach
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
        backup.stations.forEach { item ->
            val name = item.string("name").trim()
            if (name.isEmpty()) return@forEach
            if (item.has("system") && item.bool("system")) return@forEach
            if (library.stations().any { it.name.equals(name, ignoreCase = true) }) return@forEach
            if (MusicLibrary.isSystemStationName(name)) return@forEach
            val station = library.createStation(name, filterFrom(library, item))
            applyStationModes(library, station.id, item)
        }
        backup.queues.filter { !it.item.bool("search") && !it.item.bool("recent") }.forEach { queueBackup ->
            val name = queueBackup.item.string("name").trim()
            if (name.isEmpty()) return@forEach
            if (library.queues().any { it.name.equals(name, ignoreCase = true) }) return@forEach
            val queue = library.createQueue(name)
            library.replaceQueueSongs(
                queue.id,
                resolveSongs(library, queueBackup.songKeys),
                queueBackup.item.int("index"),
                queueBackup.item.long("position"),
            )
            applyQueueModes(library, queue.id, queueBackup.item)
        }
        backup.queues.firstOrNull { it.item.bool("search") }?.let { searchBackup ->
            val search = library.searchQueue()
            resolveSongs(library, searchBackup.songKeys).forEach { songId ->
                library.enqueue(search.id, songId)
            }
        }
        backup.queues.firstOrNull { it.item.bool("recent") }?.let { recentBackup ->
            val recent = library.recentQueue()
            resolveSongs(library, recentBackup.songKeys).forEach { songId ->
                library.enqueue(recent.id, songId)
            }
        }
    }

    private fun decode(root: JsonObject): DecodedBackup = when (root.int("format")) {
        FORMAT_V1 -> decodeFormat1(root)
        FORMAT_V2, FORMAT_V3 -> decodeFormat2(root)
        else -> throw LibraryException("Этот файл резервной копии не поддерживается")
    }

    private fun decodeFormat1(root: JsonObject): DecodedBackup {
        val tagsByKey = root.objectList("songs").associate { item ->
            item.string("key") to item.stringList("tags")
        }
        return DecodedBackup(
            userTags = root.stringList("tags"),
            tagsByKey = tagsByKey,
            queues = root.objectList("queues").map { item ->
                DecodedQueue(item, item.stringList("songs"))
            },
            stations = root.objectList("stations"),
        )
    }

    private fun decodeFormat2(root: JsonObject): DecodedBackup {
        if (!root.isList("songs") || root.obj("tags") == null) {
            throw LibraryException("Не удалось прочитать резервную копию")
        }
        val keys = root.stringList("songs")
        val tagsObject = root.obj("tags") ?: throw LibraryException("Не удалось прочитать резервную копию")
        val tagsByKey = keys.associateWith { mutableListOf<String>() }.toMutableMap()
        val userTags = mutableListOf<String>()
        tagsObject.keys().forEach { name ->
            if (name.isBlank()) return@forEach
            if (DurationTags.isDurationTag(name) || name.equals(RatingTags.NONE, ignoreCase = true)) {
                return@forEach
            }
            if (!RatingTags.isRatingTag(name)) {
                userTags += name
            }
            tagsObject.intList(name).forEach { index ->
                val key = keys.getOrNull(index) ?: return@forEach
                tagsByKey.getOrPut(key) { mutableListOf() }.add(name)
            }
        }
        return DecodedBackup(
            userTags = userTags,
            tagsByKey = tagsByKey.mapValues { it.value.toList() },
            queues = root.objectList("queues").map { item ->
                DecodedQueue(item, item.intList("songs").mapNotNull { index -> keys.getOrNull(index) })
            },
            stations = root.objectList("stations"),
        )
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
            unavailableOnly = item.has("unavailable") && item.bool("unavailable"),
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

    private data class DecodedBackup(
        val userTags: List<String>,
        val tagsByKey: Map<String, List<String>>,
        val queues: List<DecodedQueue>,
        val stations: List<JsonObject>,
    )

    private data class DecodedQueue(
        val item: JsonObject,
        val songKeys: List<String>,
    )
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
    fun isList(key: String): Boolean = values[key] is List<*>
    fun obj(key: String): JsonObject? = values[key] as? JsonObject
    fun keys(): Set<String> = values.keys
    @Suppress("UNCHECKED_CAST")
    fun stringList(key: String): List<String> = (values[key] as? List<*>)?.mapNotNull { it as? String }.orEmpty()
    fun intList(key: String): List<Int> = (values[key] as? List<*>)?.mapNotNull { (it as? Number)?.toInt() }.orEmpty()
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
