package com.pasa.musicplayer.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test

class MusicLibraryTest {
    private lateinit var library: MusicLibrary

    private val short = song(1, "Short", 3 * 60_000L)
    private val medium = song(2, "Medium", 8 * 60_000L)
    private val long = song(3, "Long", 11 * 60_000L)

    @Before
    fun setUp() {
        library = MusicLibrary()
        library.replaceSongs(listOf(short, medium, long))
    }

    @Test
    fun systemDurationTagsAreCreatedOnceAndAppliedAutomatically() {
        val automatic = library.tags().filter { it.isAutomatic }.map { it.name }.toSet()
        assertEquals(DurationTags.ALL.toSet(), automatic)

        assertEquals(
            setOf(DurationTags.UP_TO_5, DurationTags.UP_TO_10),
            library.tagsForSong(short.id).map { it.name }.toSet(),
        )
        assertEquals(
            setOf(DurationTags.UP_TO_10, DurationTags.OVER_5),
            library.tagsForSong(medium.id).map { it.name }.toSet(),
        )
        assertEquals(
            setOf(DurationTags.OVER_5, DurationTags.OVER_10),
            library.tagsForSong(long.id).map { it.name }.toSet(),
        )
    }

    @Test
    fun ratingTagsAreSeededButNotAssignedAutomatically() {
        val ratings = library.tags().filter { RatingTags.isRatingTag(it.name) }
        assertEquals(RatingTags.ALL, ratings.map { it.name })
        assertTrue(ratings.all { it.isSystem && !it.isAutomatic })
        library.songs().forEach { song ->
            assertTrue(library.tagsForSong(song.id).none { RatingTags.isRatingTag(it.name) })
        }

        val eight = library.tags().first { it.name == "8/10" }
        library.addTagToSong(medium.id, eight.id)
        assertTrue(library.tagsForSong(medium.id).any { it.id == eight.id })
        library.removeTagFromSong(medium.id, eight.id)
        assertTrue(library.tagsForSong(medium.id).none { it.id == eight.id })

        library.replaceSongs(listOf(short, medium, long))
        assertTrue(library.tagsForSong(medium.id).none { RatingTags.isRatingTag(it.name) })

        try {
            library.createTag("8/10")
            fail()
        } catch (_: LibraryException) {
        }
        try {
            library.deleteTag(eight.id)
            fail()
        } catch (_: LibraryException) {
        }
    }

    @Test
    fun customTagIsCreatedOnceAndReusable() {
        val tag = library.createTag("атмосферный метал")
        library.addTagToSong(short.id, tag.id)
        library.addTagToSong(long.id, tag.id)

        assertEquals(1, library.tags().count { it.name == "атмосферный метал" })
        assertTrue(library.tagsForSong(short.id).any { it.id == tag.id })
        assertTrue(library.tagsForSong(long.id).any { it.id == tag.id })

        try {
            library.createTag("Атмосферный Метал")
            fail("duplicate tag must be rejected")
        } catch (error: LibraryException) {
            assertTrue(error.message!!.contains("уже создан"))
        }
    }

    @Test
    fun systemTagsCannotBeRemovedOrDeleted() {
        val system = library.tags().first { it.name == DurationTags.UP_TO_5 }
        try {
            library.removeTagFromSong(short.id, system.id)
            fail()
        } catch (_: LibraryException) {
        }
        try {
            library.deleteTag(system.id)
            fail()
        } catch (_: LibraryException) {
        }
        assertTrue(library.tagsForSong(short.id).any { it.id == system.id })
    }

    @Test
    fun customTagCanBeRenamedAndOpensVirtualPlaylist() {
        val tag = library.createTag("атмосферный метал")
        library.addTagToSong(short.id, tag.id)
        library.addTagToSong(long.id, tag.id)

        library.renameTag(tag.id, "атмосферный")
        assertEquals("атмосферный", library.tag(tag.id)?.name)
        assertEquals(listOf(short, long), library.songsWithTag(tag.id))

        library.createTag("без вокала")
        try {
            library.renameTag(tag.id, "Без Вокала")
            fail()
        } catch (_: LibraryException) {
        }
        try {
            val system = library.tags().first { it.isSystem }
            library.renameTag(system.id, "другое")
            fail()
        } catch (_: LibraryException) {
        }
    }

    @Test
    fun shuffleKeepsCurrentSongAndExportFillsQueue() {
        library.replaceQueueSongs(0, listOf(short.id, medium.id, long.id), startIndex = 1, positionMs = 2_000)
        library.shuffleQueue(0)
        val shuffled = library.queue(0)
        assertEquals(setOf(short.id, medium.id, long.id), shuffled.songIds.toSet())
        assertEquals(medium.id, shuffled.songIds[shuffled.currentIndex])
        assertEquals(2_000, shuffled.positionMs)

        library.exportSongsToQueue(1, listOf(long.id, short.id), replace = true)
        assertEquals(listOf(long.id, short.id), library.queue(1).songIds)
        library.exportSongsToQueue(1, listOf(medium.id, long.id), replace = false)
        assertEquals(listOf(long.id, short.id, medium.id), library.queue(1).songIds)
    }

    @Test
    fun playlistsKeepSongsAndRejectDuplicateNames() {
        val playlist = library.createPlaylist("Вечер")
        library.addSongToPlaylist(playlist.id, short.id)
        library.addSongToPlaylist(playlist.id, medium.id)
        library.addSongToPlaylist(playlist.id, short.id)

        assertEquals(listOf(short, medium), library.songsInPlaylist(playlist.id))

        library.removeSongFromPlaylist(playlist.id, short.id)
        assertEquals(listOf(medium), library.songsInPlaylist(playlist.id))

        try {
            library.createPlaylist("вечер")
            fail()
        } catch (_: LibraryException) {
        }
    }

    @Test
    fun libraryAlwaysHasTenQueuesWithUniqueNames() {
        assertEquals(10, library.queues().size)
        assertEquals((0 until 10).toList(), library.queues().map { it.id })

        library.renameQueue(0, "Дорога")
        library.renameQueue(1, "Дом")
        try {
            library.renameQueue(2, "дорога")
            fail()
        } catch (error: LibraryException) {
            assertTrue(error.message!!.contains("уже существует"))
        }
        try {
            library.renameQueue(2, "   ")
            fail()
        } catch (_: LibraryException) {
        }
    }

    @Test
    fun switchingQueuesPreservesProgressAndOrder() {
        library.replaceQueueSongs(0, listOf(short.id, medium.id, long.id), startIndex = 1, positionMs = 12_000)
        library.replaceQueueSongs(1, listOf(long.id, short.id), startIndex = 0, positionMs = 4_000)

        val restored = library.switchQueue(targetQueueId = 1, currentIndex = 2, positionMs = 45_000)

        val first = library.queue(0)
        assertEquals(listOf(short.id, medium.id, long.id), first.songIds)
        assertEquals(2, first.currentIndex)
        assertEquals(45_000, first.positionMs)

        assertEquals(1, library.activeQueueId)
        assertEquals(listOf(long.id, short.id), restored.songIds)
        assertEquals(0, restored.currentIndex)
        assertEquals(4_000, restored.positionMs)

        val back = library.switchQueue(targetQueueId = 0, currentIndex = 1, positionMs = 9_000)
        assertEquals(listOf(short.id, medium.id, long.id), back.songIds)
        assertEquals(2, back.currentIndex)
        assertEquals(45_000, back.positionMs)
        assertEquals(1, library.queue(1).currentIndex)
        assertEquals(9_000, library.queue(1).positionMs)
    }

    @Test
    fun filterUsesAutoAndCustomTags() {
        val vocalFree = library.createTag("без вокала")
        library.addTagToSong(medium.id, vocalFree.id)
        val overFive = library.tags().first { it.name == DurationTags.OVER_5 }

        val result = library.filterSongs(
            SongFilter(
                titleQuery = "med",
                minDurationMs = 5 * 60_000L,
                requiredTagIds = setOf(vocalFree.id, overFive.id),
            ),
        )
        assertEquals(listOf(medium), result)
    }

    @Test
    fun snapshotRoundTripKeepsTagsPlaylistsAndQueues() {
        val tag = library.createTag("дольше обычного")
        library.addTagToSong(long.id, tag.id)
        val playlist = library.createPlaylist("Избранное")
        library.addSongToPlaylist(playlist.id, long.id)
        library.renameQueue(3, "Ночь")
        library.replaceQueueSongs(3, listOf(long.id, medium.id), startIndex = 1, positionMs = 1_500)
        library.switchQueue(3, currentIndex = 0, positionMs = 0)

        val copy = MusicLibrary()
        copy.restore(library.snapshot())

        assertEquals(library.songs(), copy.songs())
        assertTrue(copy.tagsForSong(long.id).any { it.name == "дольше обычного" })
        assertEquals(listOf(long), copy.songsInPlaylist(copy.playlists().single().id))
        assertEquals("Ночь", copy.queue(3).name)
        assertEquals(listOf(long.id, medium.id), copy.queue(3).songIds)
        assertEquals(1, copy.queue(3).currentIndex)
        assertEquals(1_500, copy.queue(3).positionMs)
        assertEquals(3, copy.activeQueueId)
        assertEquals(10, copy.queues().size)
        assertEquals(RatingTags.ALL, copy.tags().filter { RatingTags.isRatingTag(it.name) }.map { it.name })
    }

    @Test
    fun rescanningRemovesMissingSongsFromPlaylistsAndQueues() {
        val playlist = library.createPlaylist("Микс")
        library.addSongToPlaylist(playlist.id, short.id)
        library.addSongToPlaylist(playlist.id, long.id)
        library.replaceQueueSongs(0, listOf(short.id, long.id), startIndex = 1, positionMs = 800)

        library.replaceSongs(listOf(long))

        assertEquals(listOf(long), library.songs())
        assertEquals(listOf(long), library.songsInPlaylist(playlist.id))
        assertEquals(listOf(long.id), library.queue(0).songIds)
        assertFalse(library.songs().any { it.id == short.id })
    }

    private fun song(id: Long, title: String, durationMs: Long) = Song(
        id = id,
        title = title,
        artist = "Artist",
        album = "Album",
        durationMs = durationMs,
        uri = "content://song/$id",
    )
}
