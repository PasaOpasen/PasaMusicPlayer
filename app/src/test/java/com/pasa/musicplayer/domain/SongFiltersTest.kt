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
    fun unknownArtistIsIgnoredByTitleSearch() {
        val unknown = song(6, "Night Window", 5 * 60_000L, artist = "unknown")
        val taggedUnknown = song(7, "Solo Light", 5 * 60_000L, artist = "<unknown>")
        val unnamed = song(8, "Quiet Room", 5 * 60_000L, artist = "  ")
        val titledUnknown = song(9, "Unknown Song", 5 * 60_000L, artist = "unknown")
        val named = song(10, "Nightcall", 5 * 60_000L, artist = "Kavinsky")
        val library = listOf(unknown, taggedUnknown, unnamed, titledUnknown, named)

        assertEquals(
            listOf(titledUnknown),
            SongFilters.apply(library, emptyMap(), SongFilter(titleQuery = "un"), emptySet()),
        )
        assertEquals(
            listOf(titledUnknown),
            SongFilters.apply(library, emptyMap(), SongFilter(titleQuery = "unknown"), emptySet()),
        )
        assertEquals(
            listOf(unknown),
            SongFilters.apply(library, emptyMap(), SongFilter(titleQuery = "night window"), emptySet()),
        )
        assertEquals(
            listOf(named),
            SongFilters.apply(library, emptyMap(), SongFilter(titleQuery = "kavinsky"), emptySet()),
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
    fun exclusiveMaxDurationKeepsOnlyShorterSongs() {
        val ringtone = song(4, "Ring", 14_999L)
        val exact = song(5, "Exact", 15_000L)
        val result = SongFilters.apply(
            listOf(ringtone, exact, short),
            emptyMap(),
            SongFilter(maxDurationMs = 15_000L, maxDurationExclusive = true),
            emptySet(),
        )
        assertEquals(listOf(ringtone), result)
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

    @Test
    fun ratingRangeIsInclusiveAndSkipsSongsWithoutScore() {
        val scores = mapOf(70L to 7, 90L to 9, 100L to 10)
        val tags = mapOf(
            1L to setOf(70L),
            2L to setOf(90L),
            3L to emptySet(),
        )
        assertEquals(
            listOf(short, medium),
            SongFilters.apply(
                songs,
                tags,
                SongFilter(minRating = 7, maxRating = 9),
                emptySet(),
                scores,
            ),
        )
        assertEquals(
            listOf(medium),
            SongFilters.apply(songs, tags, SongFilter(minRating = 8), emptySet(), scores),
        )
        assertEquals(
            songs,
            SongFilters.apply(songs, tags, SongFilter(), emptySet(), scores),
        )
    }

    @Test
    fun matchAnyRequiredTagKeepsSongsWithAtLeastOneSelectedTag() {
        val tags = mapOf(
            1L to setOf(10L),
            2L to setOf(11L),
            3L to setOf(10L, 11L),
        )
        assertEquals(
            listOf(short, medium, long),
            SongFilters.apply(
                songs,
                tags,
                SongFilter(requiredTagIds = setOf(10L, 11L), matchAnyRequiredTag = true),
                setOf(10L, 11L),
            ),
        )
        assertEquals(
            listOf(long),
            SongFilters.apply(
                songs,
                tags,
                SongFilter(requiredTagIds = setOf(10L, 11L)),
                setOf(10L, 11L),
            ),
        )
        assertEquals(
            listOf(short),
            SongFilters.apply(
                songs,
                tags,
                SongFilter(
                    requiredTagIds = setOf(10L, 11L),
                    excludedTagIds = setOf(11L),
                    matchAnyRequiredTag = true,
                ),
                setOf(10L, 11L),
            ),
        )
    }

    @Test
    fun albumQueryKeepsOnlyThatAlbumIncludingUnknown() {
        val named = song(4, "Nightcall", 5 * 60_000L, album = "OutRun")
        val other = song(5, "Other", 5 * 60_000L, album = "Drive")
        val unknown = song(6, "Loose", 5 * 60_000L, album = "")
        val library = listOf(named, other, unknown)

        assertEquals(
            listOf(named),
            SongFilters.apply(library, emptyMap(), SongFilter(albumQuery = "outrun"), emptySet()),
        )
        assertEquals(
            listOf(unknown),
            SongFilters.apply(library, emptyMap(), SongFilter(albumQuery = SongLists.UNKNOWN_ALBUM), emptySet()),
        )
        assertEquals(
            library,
            SongFilters.apply(library, emptyMap(), SongFilter(), emptySet()),
        )
    }

    @Test
    fun suggestedStationNameUsesSearchParameters() {
        val tags = listOf(
            Tag(10, "ночь", isSystem = false),
            Tag(11, "день", isSystem = false),
        )
        assertEquals("Новая станция", SongFilters.suggestedStationName(SongFilter(), tags))
        assertEquals("OutRun", SongFilters.suggestedStationName(SongFilter(albumQuery = "OutRun"), tags))
        assertEquals(
            "drive, от 7/10, ночь или день",
            SongFilters.suggestedStationName(
                SongFilter(
                    titleQuery = "drive",
                    minRating = 7,
                    requiredTagIds = setOf(10L, 11L),
                    matchAnyRequiredTag = true,
                ),
                tags,
            ),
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
