package com.pasa.musicplayer.data

import com.pasa.musicplayer.domain.DurationTags
import com.pasa.musicplayer.domain.MusicLibrary
import com.pasa.musicplayer.domain.RatingTags
import com.pasa.musicplayer.domain.Song

data class FolderSongRecord(
    val fingerprint: String,
    val fileName: String,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val tags: List<String>,
)

object FolderSongTags {
    const val FILE_NAME = "pasa-music-songs.json"
    private const val FORMAT = 1
    private const val MAX_TAG_LENGTH = 64

    fun encode(
        songs: List<Song>,
        fileNames: Map<Long, String> = emptyMap(),
        tagsForSong: (Song) -> List<String>,
    ): String {
        val out = StringBuilder()
        out.append("{\n")
        out.append("  \"format\": ").append(FORMAT).append(",\n")
        out.append("  \"songs\": [\n")
        songs.forEachIndexed { index, song ->
            val tags = tagsForSong(song).map { it.trim() }.filter { it.isNotEmpty() }.distinct()
            val fileName = fileNames[song.id]
                ?: song.path.substringAfterLast('/').ifBlank { song.title }
            out.append("    {")
            out.append("\"fingerprint\": ").append(quote(song.fingerprint)).append(", ")
            out.append("\"file\": ").append(quote(fileName)).append(", ")
            out.append("\"title\": ").append(quote(song.title)).append(", ")
            out.append("\"artist\": ").append(quote(song.artist)).append(", ")
            out.append("\"album\": ").append(quote(song.album)).append(", ")
            out.append("\"durationMs\": ").append(song.durationMs).append(", ")
            out.append("\"tags\": [")
            out.append(tags.joinToString(", ") { quote(it) })
            out.append("]}")
            out.append(if (index == songs.lastIndex) "\n" else ",\n")
        }
        out.append("  ]\n")
        out.append("}\n")
        return out.toString()
    }

    fun decode(text: String): List<FolderSongRecord> {
        val root = runCatching { JsonParser(text).parseObject() }.getOrNull() ?: return emptyList()
        if (root.int("format") != FORMAT) return emptyList()
        return root.objectList("songs").mapNotNull { item ->
            runCatching {
                FolderSongRecord(
                    fingerprint = item.string("fingerprint").trim(),
                    fileName = item.string("file").trim(),
                    title = item.string("title").trim(),
                    artist = item.string("artist").trim(),
                    album = item.string("album").trim(),
                    durationMs = item.long("durationMs").coerceAtLeast(0L),
                    tags = item.stringList("tags").map { it.trim() }.filter { it.isNotEmpty() },
                )
            }.getOrNull()
        }
    }

    fun apply(library: MusicLibrary, text: String, songsInScope: List<Song>? = null): Int {
        val records = decode(text)
        if (records.isEmpty()) return 0
        val pool = songsInScope ?: library.songs()
        var applied = 0
        records.forEach { record ->
            val song = matchSong(pool, record) ?: return@forEach
            if (applyTags(library, song.id, record.tags)) {
                applied += 1
            }
        }
        return applied
    }

    private fun matchSong(songs: List<Song>, record: FolderSongRecord): Song? {
        if (record.fingerprint.isNotBlank()) {
            songs.firstOrNull { it.fingerprint == record.fingerprint }?.let { return it }
        }
        if (record.fileName.isNotBlank()) {
            val byFile = songs.filter { song ->
                song.path.substringAfterLast('/').equals(record.fileName, ignoreCase = true) ||
                    song.uri.substringAfterLast('/').equals(record.fileName, ignoreCase = true)
            }
            if (byFile.size == 1) return byFile.single()
        }
        if (record.title.isBlank()) return null
        val byMeta = songs.filter { song ->
            song.title.equals(record.title, ignoreCase = true) &&
                (record.artist.isBlank() || song.artist.equals(record.artist, ignoreCase = true)) &&
                (record.durationMs <= 0L || song.durationMs == record.durationMs)
        }
        return byMeta.singleOrNull()
    }

    private fun applyTags(library: MusicLibrary, songId: Long, tags: List<String>): Boolean {
        var changed = false
        val ratings = tags.filter { RatingTags.isRatingTag(it) }
        val score = ratings.firstOrNull { RatingTags.isScoreTag(it) }
        val rating = score ?: ratings.firstOrNull { it.equals(RatingTags.NONE, ignoreCase = true) }
        if (rating != null) {
            runCatching {
                library.setSongRating(songId, rating)
                changed = true
            }
        }
        tags.forEach { raw ->
            val name = raw.trim()
            if (name.isEmpty() || name.length > MAX_TAG_LENGTH) return@forEach
            if (DurationTags.isDurationTag(name) || RatingTags.isRatingTag(name)) return@forEach
            if (name.matches(Regex("""\d+\s*/\s*10"""))) return@forEach
            runCatching {
                val existing = library.tags().firstOrNull { it.name.equals(name, ignoreCase = true) }
                val tag = existing ?: library.createTag(name)
                if (!tag.isAutomatic && !RatingTags.isRatingTag(tag.name)) {
                    library.addTagToSong(songId, tag.id)
                    changed = true
                }
            }
        }
        return changed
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
                else -> if (ch.code < 0x20) append("\\u%04x".format(ch.code)) else append(ch)
            }
        }
        append('"')
    }
}
