package com.pasa.musicplayer.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SongFiltersTest {
    private val short = song(1, "Nightfall", 4 * 60_000L)
    private val medium = song(2, "Atmosphere", 7 * 60_000L)
    private val long = song(3, "Night Drive", 12 * 60_000L)
    private val songs = listOf(short, medium, long)

    @Test
    fun titleFilterIsCaseInsensitiveSubstring() {
        val result = SongFilters.apply(songs, emptyMap(), SongFilter(titleQuery = "night"))
        assertEquals(listOf(short, long), result)
    }

    @Test
    fun artistIsPrefixOfTitleAndAlbumIsIgnored() {
        val named = song(4, "Nightcall", 5 * 60_000L, artist = "Kavinsky", album = "OutRun")
        val untitledArtist = song(5, "Solo Track", 5 * 60_000L, artist = "  ", album = "Hidden Album")
        val library = songs + named + untitledArtist

        assertEquals(
            listOf(named),
            SongFilters.apply(library, emptyMap(), SongFilter(titleQuery = "kavinsky")),
        )
        assertEquals(
            listOf(named),
            SongFilters.apply(library, emptyMap(), SongFilter(titleQuery = "sky night")),
        )
        assertEquals(
            emptyList<Song>(),
            SongFilters.apply(library, emptyMap(), SongFilter(titleQuery = "outrun")),
        )
        assertEquals(
            listOf(untitledArtist),
            SongFilters.apply(library, emptyMap(), SongFilter(titleQuery = "solo")),
        )
        assertEquals(
            emptyList<Song>(),
            SongFilters.apply(library, emptyMap(), SongFilter(titleQuery = "hidden album")),
        )
    }

    @Test
    fun durationBoundsAreInclusive() {
        val result = SongFilters.apply(
            songs,
            emptyMap(),
            SongFilter(minDurationMs = 4 * 60_000L, maxDurationMs = 7 * 60_000L),
        )
        assertEquals(listOf(short, medium), result)
    }

    @Test
    fun requiredTagsMustAllMatch() {
        val tags = mapOf(
            1L to setOf(10L, 11L),
            2L to setOf(10L),
            3L to setOf(11L),
        )
        val result = SongFilters.apply(songs, tags, SongFilter(requiredTagIds = setOf(10L, 11L)))
        assertEquals(listOf(short), result)
    }

    @Test
    fun excludedTagsDropMatchingSongs() {
        val tags = mapOf(
            1L to setOf(10L, 11L),
            2L to setOf(10L),
            3L to setOf(11L),
        )
        val result = SongFilters.apply(
            songs,
            tags,
            SongFilter(requiredTagIds = setOf(10L), excludedTagIds = setOf(11L)),
        )
        assertEquals(listOf(medium), result)
    }

    @Test
    fun combinedFilterUsesTitleDurationAndTags() {
        val tags = mapOf(
            1L to setOf(10L),
            2L to setOf(10L),
            3L to setOf(10L),
        )
        val result = SongFilters.apply(
            songs,
            tags,
            SongFilter(
                titleQuery = "atmos",
                minDurationMs = 6 * 60_000L,
                requiredTagIds = setOf(10L),
            ),
        )
        assertEquals(listOf(medium), result)
    }

    @Test
    fun emptyFilterKeepsAllSongs() {
        assertEquals(songs, SongFilters.apply(songs, emptyMap(), SongFilter()))
        assertTrue(SongFilters.matches(short, emptySet(), SongFilter()))
        assertFalse(SongFilters.matches(short, emptySet(), SongFilter(titleQuery = "zzz")))
    }

    private fun song(
        id: Long,
        title: String,
        durationMs: Long,
        artist: String = "Artist",
        album: String = "Album",
    ) = Song(
        id = id,
        title = title,
        artist = artist,
        album = album,
        durationMs = durationMs,
        uri = "content://song/$id",
    )
}
