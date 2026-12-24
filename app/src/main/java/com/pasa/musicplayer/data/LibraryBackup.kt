package com.pasa.musicplayer.data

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
            out.append("\"required\": [")
            out.append(tagNames(library, station.filter.requiredTagIds).joinToString(", ") { quote(it) })
            out.append("], ")
            out.append("\"excluded\": [")
            out.append(tagNames(library, station.filter.excludedTagIds).joinToString(", ") { quote(it) })
            out.append("]}")
            out.append(if (index == stations.lastIndex) "\n" else ",\n")
        }
        out.append("  ]\n")
        out.append("}\n")
        return out.toString()
    }

    fun restore(library: MusicLibrary, text: String) {
        val root = JsonParser(text).parseObject()
        if (root.int("format") != 1) {
            throw LibraryException("Этот файл резервной копии не поддерживается")
        }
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
        library.stations().map { it.id }.forEach { library.deleteStation(it) }
        root.objectList("stations").forEach { item ->
            val station = library.createStation(item.string("name"), filterFrom(library, item))
            library.updateStationFilter(station.id, filterFrom(library, item))
        }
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
        }
        if (library.queues().none { !it.isSearchQueue && !it.isRecentQueue }) {
            library.createQueue("Очередь 1")
        }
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
            library.tags().firstOrNull { it.name.equals(name, ignoreCase = true) }?.id
        }.toSet()
        return SongFilter(
            titleQuery = item.string("title"),
            minDurationMs = item.longOrNull("min"),
            maxDurationMs = item.longOrNull("max"),
            requiredTagIds = ids(item.stringList("required")),
            excludedTagIds = ids(item.stringList("excluded")),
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
    fun longOrNull(key: String): Long? = (values[key] as? Number)?.toLong()
    fun bool(key: String): Boolean = values[key] as? Boolean ?: false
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
        val raw = text.substring(start, index)
        return raw.toLongOrNull() ?: throw LibraryException("Не удалось прочитать резервную копию")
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
