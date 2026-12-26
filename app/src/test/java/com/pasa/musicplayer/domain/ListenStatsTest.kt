package com.pasa.musicplayer.domain

import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ListenStatsTest {
    private val zone = ZoneId.of("UTC")

    @Test
    fun weekStartsOnMondayAndMonthStartsOnTheFirst() {
        val now = ZonedDateTime.of(2026, 12, 25, 15, 0, 0, 0, zone).toInstant().toEpochMilli()
        val week = ListenStats.weekStartMs(now, zone)
        val month = ListenStats.monthStartMs(now, zone)
        assertEquals(
            ZonedDateTime.of(2026, 12, 21, 0, 0, 0, 0, zone).toInstant().toEpochMilli(),
            week,
        )
        assertEquals(
            ZonedDateTime.of(2026, 12, 1, 0, 0, 0, 0, zone).toInstant().toEpochMilli(),
            month,
        )
    }

    @Test
    fun summaryCountsTimeArtistsAndTagsInsideThePeriod() {
        val now = 1_000_000L
        val records = listOf(
            ListenRecord(now - 1_000L, 30_000L, 1L, "Ogan"),
            ListenRecord(now - 2_000L, 10_000L, 2L, "Ogan"),
            ListenRecord(now - 3_000L, 20_000L, 3L, "Nova"),
            ListenRecord(now - 90_000L, 50_000L, 1L, "Ogan"),
            ListenRecord(now - 500L, 200L, 1L, "Ogan"),
        )
        val summary = ListenStats.summarize(records, now - 10_000L, now) { songId ->
            when (songId) {
                1L, 2L -> listOf("вечер")
                else -> listOf("ночь")
            }
        }
        assertEquals(60_000L, summary.listenedMs)
        assertEquals(listOf("Ogan", "Nova"), summary.artists.map { it.name })
        assertEquals(40_000L, summary.artists.first().listenedMs)
        assertEquals(listOf("вечер", "ночь"), summary.tags.map { it.name })
        assertEquals(40_000L, summary.tags.first().listenedMs)
    }

    @Test
    fun monthSummaryDiffersWhenAnyListenDataChanged() {
        val week = ListenSummary(
            listenedMs = 60_000L,
            artists = listOf(NamedListenTotal("Ogan", 60_000L)),
            tags = listOf(NamedListenTotal("вечер", 60_000L)),
        )
        val sameMonth = week.copy()
        val longerMonth = week.copy(listenedMs = 90_000L)
        assertEquals(week, sameMonth)
        assertTrue(week != longerMonth)
        assertTrue(week != week.copy(artists = listOf(NamedListenTotal("Nova", 60_000L))))
        assertTrue(week != week.copy(tags = emptyList()))
    }

    @Test
    fun recordsSurviveEncodeAndOldOnesAreDropped() {
        val now = 5_000_000_000L
        val kept = ListenRecord(now - 1_000L, 4_000L, 8L, "Ogan")
        val old = ListenRecord(now - ListenStats.KEEP_MS - 1L, 4_000L, 9L, "Nova")
        val decoded = ListenStats.decode(ListenStats.encode(listOf(kept, old)))
        assertEquals(listOf(kept, old), decoded)
        assertEquals(listOf(kept), ListenStats.prune(decoded, now))
        assertTrue(ListenStats.decode("broken").isEmpty())
    }
}
