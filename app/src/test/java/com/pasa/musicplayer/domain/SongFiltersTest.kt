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
        val result = SongFilters.apply(songs, emptyMap(), SongFilter(titleQuery = "night"), emptySet())
        assertEquals(listOf(short, long), result)
    }

    @Test
    fun artistIsPrefixOfTitleAndAlbumIsIgnored() {
        val named = song(4, "Nightcall", 5 * 60_000L, artist = "Kavinsky", album = "OutRun")
        val untitledArtist = song(5, "Solo Track", 5 * 60_000L, artist = "  ", album = "Hidden Album")
        val library = songs + named + untitledArtist

        assertEquals(
            listOf(named),
            SongFilters.apply(library, emptyMap(), SongFilter(titleQuery = "kavinsky"), emptySet()),
        )
        assertEquals(
            listOf(named),
            SongFilters.apply(library, emptyMap(), SongFilter(titleQuery = "sky night"), emptySet()),
        )
        assertEquals(
            emptyList<Song>(),
            SongFilters.apply(library, emptyMap(), SongFilter(titleQuery = "outrun"), emptySet()),
        )
        assertEquals(
            listOf(untitledArtist),
            SongFilters.apply(library, emptyMap(), SongFilter(titleQuery = "solo"), emptySet()),
        )
        assertEquals(
            emptyList<Song>(),
            SongFilters.apply(library, emptyMap(), SongFilter(titleQuery = "hidden album"), emptySet()),
        )
    }

    @Test
    fun durationBoundsAreInclusive() {
        val result = SongFilters.apply(
            songs,
            emptyMap(),
            SongFilter(minDurationMs = 4 * 60_000L, maxDurationMs = 7 * 60_000L),
            emptySet(),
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
        val result = SongFilters.apply(songs, tags, SongFilter(requiredTagIds = setOf(10L, 11L)), setOf(10L, 11L))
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
            setOf(10L, 11L),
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
            setOf(10L),
        )
        assertEquals(listOf(medium), result)
    }

    @Test
    fun emptyFilterKeepsAllSongs() {
        assertEquals(songs, SongFilters.apply(songs, emptyMap(), SongFilter(), emptySet()))
        assertTrue(SongFilters.matches(short, emptySet(), SongFilter(), emptySet()))
        assertFalse(SongFilters.matches(short, emptySet(), SongFilter(titleQuery = "zzz"), emptySet()))
    }

    @Test
    fun userTagCountBoundsAreInclusiveAndIgnoreRatingsAndDuration() {
        val userTags = setOf(10L, 11L)
        val tags = mapOf(
            1L to setOf(10L, 90L, 91L),
            2L to setOf(10L, 11L, 90L),
            3L to setOf(90L, 91L),
        )
        assertEquals(
            listOf(short, medium),
            SongFilters.apply(
                songs,
                tags,
                SongFilter(minUserTagCount = 1, maxUserTagCount = 2),
                userTags,
            ),
        )
        assertEquals(
            listOf(short),
            SongFilters.apply(songs, tags, SongFilter(minUserTagCount = 1, maxUserTagCount = 1), userTags),
        )
        assertEquals(
            listOf(long),
            SongFilters.apply(songs, tags, SongFilter(maxUserTagCount = 0), userTags),
        )
        assertEquals(
            songs,
            SongFilters.apply(songs, tags, SongFilter(), userTags),
        )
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
