package com.pasa.musicplayer.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SongListsTest {
    private val rock = song(11, mediaStoreId = 1, folder = "Music/Rock", title = "Rock")
    private val jazz = song(22, mediaStoreId = 2, folder = "Music/Jazz", title = "Jazz")
    private val live = song(33, mediaStoreId = 3, folder = "Music/Rock/Live", title = "Live")

    @Test
    fun albumArtistAndYearUseTheMostCommonKnownValues() {
        val songs = listOf(
            rock.copy(artist = "Кино", year = 1988),
            jazz.copy(artist = "Кино", year = 1990),
            live.copy(artist = "unknown", year = 1988),
        )
        assertEquals("Кино", SongLists.albumArtist(songs))
        assertEquals(1988, SongLists.albumYear(songs))
        assertEquals(SongLists.UNKNOWN_ARTIST, SongLists.albumArtist(listOf(live.copy(artist = "unknown"))))
        assertEquals(0, SongLists.albumYear(listOf(live.copy(year = 0))))
    }

    @Test
    fun filledLibraryKeepsSongsVisibleInEveryList() {
        val library = MusicLibrary()
        library.replaceSongs(listOf(rock, jazz, live))
        val tag = library.createTag("вечер")
        library.songs().forEach { library.addTagToSong(it.id, tag.id) }
        library.replaceQueueSongs(0, library.songs().map { it.id })
        val station = library.createStation("Все", SongFilter())
        library.refreshStation(station.id)

        val snapshot = library.snapshot()
        val tagsBySong = snapshot.songs.associate { song ->
            song.id to library.tagsForSong(song.id)
        }
        val lists = SongLists.visibleLists(
            songs = snapshot.songs,
            songTags = tagsBySong,
            queues = snapshot.queues,
            stations = snapshot.stations,
        )

        assertEquals(3, lists.search.size)
        assertEquals(3, lists.tags.getValue(tag.id).size)
        assertEquals(3, lists.artists.getValue("Artist").size)
        assertEquals(3, lists.albums.getValue("Album").size)
        assertEquals(3, lists.queues.getValue(0).size)
        assertEquals(3, lists.stations.getValue(station.id).size)
        assertEquals(3, lists.folders.getValue("").size)
        assertEquals(2, lists.folders.getValue("Music/Rock").size)
        assertEquals(emptyList<String>(), lists.missingNonEmptyLists())
    }

    @Test
    fun unknownAlbumsShareOneGroupAndKnownAlbumsStayVisible() {
        val unnamed = rock.copy(id = 44, album = "")
        val unknown = jazz.copy(id = 55, album = "<unknown>")
        val named = live.copy(album = "Night Songs")
        val groups = SongLists.albumGroups(listOf(unnamed, unknown, named))
        assertEquals(setOf(SongLists.UNKNOWN_ALBUM, "Night Songs"), groups.keys)
        assertEquals(listOf(44L, 55L), groups.getValue(SongLists.UNKNOWN_ALBUM).map { it.id })
        assertEquals(listOf(named), SongLists.songsOfAlbum(listOf(unnamed, unknown, named), "night songs"))
        val lists = SongLists.visibleLists(
            songs = listOf(unnamed, unknown, named),
            songTags = emptyMap(),
            queues = emptyList(),
            stations = emptyList(),
        )
        assertEquals(3, lists.albums.values.flatten().map { it.id }.toSet().size)
        assertEquals(emptyList<String>(), lists.missingNonEmptyLists())
    }

    @Test
    fun queueAndStationIdsStillResolveAfterSongIdsChange() {
        val stored = listOf(
            rock.copy(id = 1, mediaStoreId = 1),
            jazz.copy(id = 2, mediaStoreId = 2),
        )
        val current = listOf(rock, jazz)
        assertEquals(listOf(11L, 22L), SongLists.songsForIds(listOf(1L, 2L), current).map { it.id })
        assertEquals(listOf("Rock", "Jazz"), SongLists.songsForIds(stored.map { it.id }, current).map { it.title })
    }

    @Test
    fun visibleSearchFollowsPlayingQueueOrder() {
        val songs = listOf(rock, jazz, live)
        assertEquals(
            listOf(live.id, rock.id, jazz.id),
            SongLists.songsInQueueOrder(songs, listOf(live.id, rock.id)).map { it.id },
        )
    }

    @Test
    fun titleSortKeepsTiedSongsInEitherIdOrder() {
        val first = rock.copy(id = 1, title = "A Fine Day to Die")
        val second = jazz.copy(id = 2, title = "A Fine Day To Die")
        assertTrue(
            SongLists.followsSearchSort(listOf(first, second), SongSortKey.TITLE, ascending = true),
        )
        assertTrue(
            SongLists.followsSearchSort(listOf(second, first), SongSortKey.TITLE, ascending = true),
        )
        assertTrue(
            !SongLists.followsSearchSort(listOf(live, first), SongSortKey.TITLE, ascending = true),
        )
    }

    @Test
    fun missingQueueSongsAreReportedWhenSearchStillShowsThem() {
        val songs = listOf(rock, jazz)
        val lists = SongLists.visibleLists(
            songs = songs,
            songTags = emptyMap(),
            queues = listOf(PlaybackQueue(id = 0, name = "Очередь 1", songIds = listOf(99L, 100L))),
            stations = listOf(Station(id = 1, name = "Станция", filter = SongFilter(), songIds = listOf(99L))),
        )
        assertEquals(listOf(11L, 22L), lists.search.map { it.id })
        assertTrue(lists.missingNonEmptyLists().contains("queue:0"))
        assertTrue(lists.missingNonEmptyLists().contains("station:1"))
    }

    @Test
    fun hiddenUnavailableSongsDoNotHideTheRestOfTheLibrary() {
        val lists = SongLists.visibleLists(
            songs = listOf(rock, jazz),
            songTags = emptyMap(),
            queues = listOf(PlaybackQueue(id = 0, name = "Очередь 1", songIds = listOf(rock.id, jazz.id))),
            stations = emptyList(),
            showUnavailable = false,
            unavailableIds = setOf(jazz.id),
        )
        assertEquals(listOf(rock.id), lists.search.map { it.id })
        assertEquals(listOf(rock.id), lists.queues.getValue(0).map { it.id })
        assertEquals(emptyList<String>(), lists.missingNonEmptyLists())
    }

    private fun song(
        id: Long,
        mediaStoreId: Long,
        folder: String,
        title: String,
    ) = Song(
        id = id,
        title = title,
        artist = "Artist",
        album = "Album",
        durationMs = 120_000L,
        uri = "content://song/$mediaStoreId",
        folder = folder,
        mediaStoreId = mediaStoreId,
        fingerprint = "fingerprint-$mediaStoreId",
    )
}
