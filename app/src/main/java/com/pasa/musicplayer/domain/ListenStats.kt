package com.pasa.musicplayer.domain

import java.time.DayOfWeek
import java.time.Instant
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters

data class ListenRecord(
    val atMs: Long,
    val listenedMs: Long,
    val songId: Long,
    val artist: String,
)

data class NamedListenTotal(
    val name: String,
    val listenedMs: Long,
)

data class ListenSummary(
    val listenedMs: Long,
    val artists: List<NamedListenTotal>,
    val tags: List<NamedListenTotal>,
)

object ListenStats {
    const val TOP = 5
    const val KEEP_MS = 40L * 24L * 60L * 60L * 1000L
    const val MIN_SLICE_MS = 1_000L
    const val FLUSH_MS = 15_000L

    fun weekStartMs(nowMs: Long, zone: ZoneId = ZoneId.systemDefault()): Long {
        val date = Instant.ofEpochMilli(nowMs).atZone(zone).toLocalDate()
        val monday = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        return monday.atStartOfDay(zone).toInstant().toEpochMilli()
    }

    fun monthStartMs(nowMs: Long, zone: ZoneId = ZoneId.systemDefault()): Long {
        val date = Instant.ofEpochMilli(nowMs).atZone(zone).toLocalDate().withDayOfMonth(1)
        return date.atStartOfDay(zone).toInstant().toEpochMilli()
    }

    fun prune(records: List<ListenRecord>, nowMs: Long): List<ListenRecord> {
        val from = nowMs - KEEP_MS
        return records.filter { it.atMs >= from && it.listenedMs >= MIN_SLICE_MS }
    }

    fun summarize(
        records: List<ListenRecord>,
        fromMs: Long,
        untilMs: Long,
        tagsOf: (Long) -> List<String>,
    ): ListenSummary {
        val artists = linkedMapOf<String, Long>()
        val tags = linkedMapOf<String, Long>()
        var total = 0L
        records.forEach { record ->
            if (record.atMs < fromMs || record.atMs > untilMs || record.listenedMs < MIN_SLICE_MS) return@forEach
            total += record.listenedMs
            val artist = record.artist.trim()
            if (artist.isNotEmpty()) {
                artists[artist] = (artists[artist] ?: 0L) + record.listenedMs
            }
            tagsOf(record.songId).forEach { tag ->
                val name = tag.trim()
                if (name.isNotEmpty()) {
                    tags[name] = (tags[name] ?: 0L) + record.listenedMs
                }
            }
        }
        return ListenSummary(
            listenedMs = total,
            artists = top(artists),
            tags = top(tags),
        )
    }

    fun encode(records: List<ListenRecord>): String =
        records.joinToString("\n") { record ->
            listOf(
                record.atMs.toString(),
                record.listenedMs.toString(),
                record.songId.toString(),
                record.artist.replace('\t', ' ').replace('\n', ' '),
            ).joinToString("\t")
        }

    fun decode(raw: String): List<ListenRecord> =
        raw.lineSequence().mapNotNull { line ->
            val parts = line.split('\t')
            if (parts.size < 4) return@mapNotNull null
            val atMs = parts[0].toLongOrNull() ?: return@mapNotNull null
            val listenedMs = parts[1].toLongOrNull() ?: return@mapNotNull null
            val songId = parts[2].toLongOrNull() ?: return@mapNotNull null
            ListenRecord(atMs, listenedMs, songId, parts.drop(3).joinToString("\t"))
        }.toList()

    private fun top(values: Map<String, Long>): List<NamedListenTotal> =
        values.entries
            .sortedWith(compareByDescending<Map.Entry<String, Long>> { it.value }.thenBy { it.key.lowercase() })
            .take(TOP)
            .map { NamedListenTotal(it.key, it.value) }
}

object ListCoverSize {
    const val HIDDEN = "hidden"
    const val SMALL = "small"
    const val LARGE = "large"

    fun normalize(raw: String?): String = when (raw) {
        SMALL, LARGE -> raw
        else -> HIDDEN
    }

    fun label(raw: String): String = when (normalize(raw)) {
        SMALL -> "Небольшие"
        LARGE -> "Крупные"
        else -> "Без обложек"
    }
}
