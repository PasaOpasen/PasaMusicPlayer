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
            setOf(
                DurationTags.OVER_1,
                DurationTags.UP_TO_3,
                DurationTags.UP_TO_5,
                DurationTags.UP_TO_10,
            ),
            library.tagsForSong(short.id).map { it.name }.toSet() - RatingTags.NONE,
        )
        assertEquals(
            setOf(
                DurationTags.OVER_1,
                DurationTags.OVER_3,
                DurationTags.OVER_5,
                DurationTags.UP_TO_10,
            ),
            library.tagsForSong(medium.id).map { it.name }.toSet() - RatingTags.NONE,
        )
        assertEquals(
            setOf(
                DurationTags.OVER_1,
                DurationTags.OVER_3,
                DurationTags.OVER_5,
                DurationTags.OVER_10,
            ),
            library.tagsForSong(long.id).map { it.name }.toSet() - RatingTags.NONE,
        )
    }

    @Test
    fun legacyDurationNamesAreRenamedInPlace() {
        val snapshot = library.snapshot()
        val renamed = snapshot.copy(
            tags = snapshot.tags.map { tag ->
                when (tag.name) {
                    DurationTags.UP_TO_3 -> tag.copy(name = "до 3 минут")
                    DurationTags.OVER_3 -> tag.copy(name = "дольше 3 минут")
                    else -> tag
                }
            },
        )
        library.restore(renamed)
        assertTrue(library.tags().none { it.name == "до 3 минут" || it.name == "дольше 3 минут" })
        assertTrue(library.tags().any { it.name == DurationTags.UP_TO_3 })
        assertTrue(library.tagsForSong(short.id).any { it.name == DurationTags.UP_TO_3 })
        assertTrue(library.tagsForSong(medium.id).any { it.name == DurationTags.OVER_3 })
    }

    @Test
    fun ratingTagsAreSeededAndMissingScoreGetsNone() {
        val ratings = library.tags().filter { RatingTags.isRatingTag(it.name) }
        assertEquals(RatingTags.ALL, ratings.map { it.name })
        assertTrue(ratings.all { it.isSystem && !it.isAutomatic })
        library.songs().forEach { song ->
            assertTrue(library.tagsForSong(song.id).any { it.name == RatingTags.NONE })
            assertTrue(library.tagsForSong(song.id).none { RatingTags.isScoreTag(it.name) })
        }

        val eight = library.tags().first { it.name == "8/10" }
        library.addTagToSong(medium.id, eight.id)
        assertTrue(library.tagsForSong(medium.id).any { it.id == eight.id })
        assertTrue(library.tagsForSong(medium.id).none { it.name == RatingTags.NONE })
        library.removeTagFromSong(medium.id, eight.id)
        assertTrue(library.tagsForSong(medium.id).none { it.id == eight.id })
        assertTrue(library.tagsForSong(medium.id).any { it.name == RatingTags.NONE })

        library.replaceSongs(listOf(short, medium, long))
        assertTrue(library.tagsForSong(medium.id).any { it.name == RatingTags.NONE })
        assertTrue(library.tagsForSong(medium.id).none { RatingTags.isScoreTag(it.name) })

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
    fun playNextPutsSongRightAfterTheCurrentOne() {
        library.replaceQueueSongs(0, listOf(short.id, medium.id, long.id), startIndex = 0, positionMs = 1_500)
        assertTrue(library.playNext(0, long.id))
        assertEquals(listOf(short.id, long.id, medium.id), library.queue(0).songIds)
        assertEquals(0, library.queue(0).currentIndex)
        assertEquals(1_500, library.queue(0).positionMs)
        assertFalse(library.playNext(0, long.id))
        assertFalse(library.playNext(0, short.id))
    }

    @Test
    fun enqueueReportsWhenSongIsAlreadyInQueue() {
        assertTrue(library.enqueue(0, short.id))
        assertFalse(library.enqueue(0, short.id))
        assertEquals(listOf(short.id), library.queue(0).songIds)
    }

    @Test
    fun removedQueueSongCanBeRestoredAtTheSamePlace() {
        library.replaceQueueSongs(0, listOf(short.id, medium.id, long.id), startIndex = 1, positionMs = 4_000)
        library.removeFromQueue(0, medium.id)
        assertEquals(listOf(short.id, long.id), library.queue(0).songIds)
        library.restoreQueueSong(0, medium.id, index = 1, wasCurrent = true, positionMs = 4_000)
        val restored = library.queue(0)
        assertEquals(listOf(short.id, medium.id, long.id), restored.songIds)
        assertEquals(1, restored.currentIndex)
        assertEquals(4_000, restored.positionMs)

        library.removeFromQueue(0, short.id)
        library.restoreQueueSong(0, short.id, index = 0, wasCurrent = false, positionMs = 0)
        val keptCurrent = library.queue(0)
        assertEquals(listOf(short.id, medium.id, long.id), keptCurrent.songIds)
        assertEquals(medium.id, keptCurrent.songIds[keptCurrent.currentIndex])
        assertEquals(4_000, keptCurrent.positionMs)
    }

    @Test
    fun shuffleKeepsCurrentSongAndExportFillsQueue() {
        library.replaceQueueSongs(0, listOf(short.id, medium.id, long.id), startIndex = 1, positionMs = 2_000)
        library.shuffleQueue(0, playingSongId = medium.id)
        val shuffled = library.queue(0)
        assertEquals(setOf(short.id, medium.id, long.id), shuffled.songIds.toSet())
        assertEquals(medium.id, shuffled.songIds.first())
        assertEquals(medium.id, shuffled.songIds[shuffled.currentIndex])
        assertEquals(0, shuffled.currentIndex)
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
    fun libraryStartsWithFiveQueuesAndAllowsMore() {
        assertEquals(7, library.queues().size)
        assertEquals(
            (0 until 5).toList(),
            library.queues().filter { !it.isSearchQueue && !it.isRecentQueue }.map { it.id },
        )
        assertEquals(MusicLibrary.SEARCH_QUEUE_NAME, library.searchQueue().name)
        assertTrue(library.searchQueue().isSearchQueue)
        assertEquals(MusicLibrary.RECENT_QUEUE_NAME, library.recentQueue().name)
        assertTrue(library.recentQueue().isRecentQueue)
        assertEquals(
            setOf(library.searchQueue().id, library.recentQueue().id),
            library.queues().filter(MusicLibrary::isBuiltInQueue).map { it.id }.toSet(),
        )

        val station = library.createStation("Вечер", SongFilter())
        library.renameStation(station.id, "Ночь")
        assertEquals("Ночь", library.station(station.id).name)
        library.createStation("Утро", SongFilter())
        try {
            library.renameStation(station.id, "утро")
            fail()
        } catch (error: LibraryException) {
            assertTrue(error.message!!.contains("уже существует"))
        }
        try {
            library.renameStation(station.id, "   ")
            fail()
        } catch (_: LibraryException) {
        }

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
        try {
            library.deleteQueue(library.searchQueue().id)
            fail()
        } catch (error: LibraryException) {
            assertTrue(error.message!!.contains("нельзя удалить"))
        }
        try {
            library.renameQueue(library.searchQueue().id, "Другое")
            fail()
        } catch (_: LibraryException) {
        }

        try {
            library.deleteQueue(library.recentQueue().id)
            fail()
        } catch (error: LibraryException) {
            assertTrue(error.message!!.contains("нельзя удалить"))
        }
        try {
            library.renameQueue(library.recentQueue().id, "Другое")
            fail()
        } catch (_: LibraryException) {
        }

        val extra = library.createQueue("Ещё одна")
        assertEquals(8, library.queues().size)
        library.deleteQueue(extra.id)
        assertEquals(7, library.queues().size)
    }

    @Test
    fun recentQueueKeepsLatestSongsAtTheFront() {
        val recentId = library.recentQueue().id
        assertTrue(library.rememberPlayed(short.id, 100, keepPlayback = false))
        assertTrue(library.rememberPlayed(medium.id, 100, keepPlayback = false))
        assertTrue(library.rememberPlayed(short.id, 100, keepPlayback = false))
        assertEquals(listOf(short.id, medium.id), library.queue(recentId).songIds)
        assertFalse(library.rememberPlayed(short.id, 100, keepPlayback = false))

        library.rememberPlayed(long.id, 20, keepPlayback = false)
        library.trimRecentQueue(20)
        assertEquals(listOf(long.id, short.id, medium.id), library.queue(recentId).songIds)

        library.removeFromQueue(recentId, short.id)
        assertEquals(listOf(long.id, medium.id), library.queue(recentId).songIds)
        val copy = library.copyQueue(recentId, "Копия недавних")
        assertFalse(copy.isRecentQueue)
        assertEquals(listOf(long.id, medium.id), copy.songIds)
    }

    @Test
    fun recentQueueCompletionKeepsTheNextPlayingSong() {
        val recentId = library.recentQueue().id
        library.rememberPlayed(short.id, 100, keepPlayback = false)
        library.rememberPlayed(medium.id, 100, keepPlayback = false)
        library.rememberPlayed(long.id, 100, keepPlayback = false)
        assertEquals(listOf(long.id, medium.id, short.id), library.queue(recentId).songIds)

        library.savePlaybackProgress(recentId, 1, 1_500L)
        assertTrue(
            library.rememberPlayed(
                medium.id,
                100,
                keepPlayback = true,
                playingSongId = short.id,
            ),
        )
        val recent = library.queue(recentId)
        assertEquals(listOf(medium.id, long.id, short.id), recent.songIds)
        assertEquals(short.id, recent.songIds[recent.currentIndex])
        assertEquals(1_500L, recent.positionMs)

        library.switchQueue(recentId, recent.currentIndex, recent.positionMs)
        library.saveActiveProgress(currentIndex = 0, positionMs = 2_000L, playingSongId = short.id)
        assertEquals(short.id, library.queue(recentId).songIds[library.queue(recentId).currentIndex])
        assertEquals(2_000L, library.queue(recentId).positionMs)
    }

    @Test
    fun mergingUserTagsMovesSongsAndStations() {
        val keep = library.createTag("ночь")
        val drop = library.createTag("вечер")
        library.addTagToSong(short.id, drop.id)
        library.addTagToSong(medium.id, keep.id)
        val station = library.createStation("Вечерние", SongFilter(requiredTagIds = setOf(drop.id)))

        library.mergeUserTags(keep.id, drop.id)

        assertTrue(library.tags().none { it.id == drop.id })
        assertTrue(library.tagsForSong(short.id).any { it.id == keep.id })
        assertTrue(library.tagsForSong(medium.id).any { it.id == keep.id })
        assertEquals(setOf(keep.id), library.station(station.id).filter.requiredTagIds)
        assertEquals(listOf(short.id, medium.id), library.station(station.id).songIds)
    }

    @Test
    fun queueCopyKeepsSongsAndSearchPlaybackDoesNotTouchOtherQueues() {
        library.replaceQueueSongs(0, listOf(short.id, medium.id), startIndex = 1, positionMs = 900)
        val copy = library.copyQueue(0, "Копия дороги")
        assertEquals(listOf(short.id, medium.id), copy.songIds)
        assertEquals(1, copy.currentIndex)
        assertEquals(900, copy.positionMs)
        assertFalse(copy.isSearchQueue)

        val searchId = library.searchQueue().id
        library.replaceQueueSongs(searchId, listOf(long.id, short.id), startIndex = 0)
        assertEquals(listOf(short.id, medium.id), library.queue(0).songIds)
        assertEquals(listOf(long.id, short.id), library.searchQueue().songIds)

        val sorted = MusicLibrary.sortSongs(listOf(long, short, medium), SongSortKey.TITLE, ascending = true)
        assertEquals(listOf(long, medium, short), sorted)
    }

    @Test
    fun queueSetOperationsAndSorting() {
        library.replaceQueueSongs(0, listOf(short.id, medium.id, long.id))
        library.replaceQueueSongs(1, listOf(medium.id, long.id))

        val union = library.combineQueues(0, 1, QueueSetOp.UNION, "Объединение")
        assertEquals(listOf(short.id, medium.id, long.id), union.songIds)

        val difference = library.combineQueues(0, 1, QueueSetOp.DIFFERENCE, "Разность")
        assertEquals(listOf(short.id), difference.songIds)

        val intersection = library.combineQueues(0, 1, QueueSetOp.INTERSECTION, "Пересечение")
        assertEquals(listOf(medium.id, long.id), intersection.songIds)

        val symmetric = library.combineQueues(0, 1, QueueSetOp.SYMMETRIC_DIFFERENCE, "Симметрия")
        assertEquals(listOf(short.id), symmetric.songIds)

        library.replaceQueueSongs(2, listOf(long.id, short.id, medium.id), startIndex = 1)
        library.sortQueue(2, SongSortKey.TITLE, ascending = true)
        assertEquals(listOf(long.id, medium.id, short.id), library.queue(2).songIds)
        assertEquals(short.id, library.queue(2).songIds[library.queue(2).currentIndex])
    }

    @Test
    fun sortsByRatingAndDateAndMovesQueues() {
        val rated = song(4, "Rated", 90_000L).copy(dateAddedMs = 30)
        val older = song(5, "Older", 90_000L).copy(dateAddedMs = 10)
        library.replaceSongs(listOf(short, rated, older))
        val eight = library.tags().first { it.name == "8/10" }
        library.addTagToSong(rated.id, eight.id)
        val byRating = MusicLibrary.sortSongs(
            library.songs(),
            SongSortKey.RATING,
            ascending = false,
            ratingOf = { song ->
                RatingTags.sortKey(
                    library.tagsForSong(song.id).firstOrNull { RatingTags.isRatingTag(it.name) }?.name
                        ?: RatingTags.NONE,
                )
            },
        )
        assertEquals(rated.id, byRating.first().id)
        val byDate = MusicLibrary.sortSongs(listOf(older, rated), SongSortKey.DATE_ADDED, ascending = false)
        assertEquals(listOf(rated.id, older.id), byDate.map { it.id })
        assertEquals(
            listOf(rated, older),
            MusicLibrary.songsByArtist(listOf(rated, older, short.copy(artist = "Other")), "Artist"),
        )

        val before = library.queues().map { it.id }
        library.moveQueue(0, before.lastIndex)
        assertEquals(before.drop(1) + before.first(), library.queues().map { it.id })
    }

    @Test
    fun guessedArtistFromUnknownTitleIsUsedWhenEnabled() {
        val untitled = song(9, "Ogan - Night Drive", 60_000L).copy(artist = "unknown")
        library.replaceSongs(listOf(untitled))
        library.setGuessArtistFromTitle(true)
        val shown = library.shownSong(untitled)
        assertEquals("Ogan", shown.artist)
        assertEquals("Night Drive", shown.title)
        assertEquals(listOf(untitled.id), library.filterSongs(SongFilter(titleQuery = "ogan")).map { it.id })

        library.setGuessArtistFromTitle(false)
        assertEquals(untitled, library.shownSong(untitled))
        assertEquals(listOf(untitled.id), library.filterSongs(SongFilter(titleQuery = "night drive")).map { it.id })
    }

    @Test
    fun excludedFolderHidesSongAndKeepsItsTags() {
        val kept = song(1, "Kept", 60_000L, "Music")
        val hidden = song(2, "Hidden", 60_000L, "Other")
        library.replaceSongs(listOf(kept, hidden))
        val tag = library.createTag("ночь")
        library.addTagToSong(hidden.id, tag.id)
        library.setExcludedFolders(setOf("Other"))
        assertTrue(library.librarySongs().none { it.id == hidden.id })
        assertTrue(library.librarySongs().any { it.id == kept.id })
        assertTrue(library.filterSongs(SongFilter()).none { it.id == hidden.id })
        library.setExcludedFolders(emptySet())
        assertTrue(library.tagsForSong(hidden.id).any { it.name == "ночь" })
        assertTrue(library.librarySongs().any { it.id == hidden.id })
    }

    @Test
    fun scanWithoutDisabledFolderKeepsItsSongAndMovesItWhenListed() {
        val kept = song(1, "Kept", 60_000L, "Music")
        val hidden = song(2, "Hidden", 60_000L, "Other").copy(
            path = "Other/hidden.mp3",
            fingerprint = "hidden",
        )
        library.replaceSongs(listOf(kept, hidden))
        val stored = library.songs().first { it.title == "Hidden" }
        val tag = library.createTag("ночь")
        library.addTagToSong(stored.id, tag.id)
        library.setExcludedFolders(setOf("Other"))
        val moved = stored.copy(folder = "Other/Live", path = "Other/Live/hidden.mp3")
        library.replaceSongs(listOf(kept))
        library.syncExcludedListedSongs(listOf(moved), setOf("Other"))
        assertEquals("Other/Live", library.song(stored.id)?.folder)
        assertTrue(library.librarySongs().none { it.title == "Hidden" })
        assertTrue(library.librarySongs().any { it.title == "Kept" })
        assertTrue(library.tagsForSong(stored.id).any { it.name == "ночь" })
    }

    @Test
    fun stationRefreshesAndAppendsNewSongsAtTheEnd() {
        val tag = library.createTag("ночь")
        library.addTagToSong(short.id, tag.id)
        library.addTagToSong(medium.id, tag.id)
        val station = library.createStation("Ночная", SongFilter(requiredTagIds = setOf(tag.id)))
        assertEquals(listOf(short.id, medium.id), library.station(station.id).songIds)

        library.shuffleStation(station.id)
        val shuffled = library.station(station.id).songIds
        library.addTagToSong(long.id, tag.id)
        val refreshed = library.refreshStation(station.id)
        assertEquals(shuffled + long.id, refreshed.songIds)

        library.removeTagFromSong(short.id, tag.id)
        val afterRemoval = library.refreshStation(station.id)
        assertFalse(short.id in afterRemoval.songIds)
        assertTrue(medium.id in afterRemoval.songIds)
        assertEquals(long.id, afterRemoval.songIds.last())

        library.deleteTag(tag.id)
        val afterTagDelete = library.station(station.id)
        assertTrue(afterTagDelete.songIds.isEmpty())
        assertTrue(tag.id in afterTagDelete.filter.requiredTagIds)
        assertTrue(library.refreshStation(station.id).songIds.isEmpty())
    }

    @Test
    fun identicalFingerprintsCollapseToOneSong() {
        val first = short.copy(fingerprint = "samefingerprint0001", mediaStoreId = 1)
        val second = short.copy(id = 9, mediaStoreId = 9, fingerprint = "samefingerprint0001", uri = "content://song/9")
        val tag = library.createTag("копия")
        library.replaceSongs(listOf(first, second, medium))
        library.addTagToSong(library.songs().first { it.fingerprint == "samefingerprint0001" }.id, tag.id)
        library.replaceSongs(listOf(first, second, medium))
        assertEquals(1, library.songs().count { it.fingerprint == "samefingerprint0001" })
        val kept = library.songs().first { it.fingerprint == "samefingerprint0001" }
        assertTrue(library.tagsForSong(kept.id).any { it.id == tag.id })
        assertTrue(library.songs().any { it.id == long.id })

        val unreadA = short.copy(id = 21, mediaStoreId = 21, fingerprint = "")
        val unreadB = medium.copy(id = 22, mediaStoreId = 22, fingerprint = "")
        library.replaceSongs(listOf(unreadA, unreadB))
        assertTrue(library.songs().any { it.mediaStoreId == unreadA.mediaStoreId })
        assertTrue(library.songs().any { it.mediaStoreId == unreadB.mediaStoreId })
        assertTrue(library.songs().any { it.id == long.id })
    }

    @Test
    fun rescanKeepsTagsAndQueuesWhenMediaStoreIdChanges() {
        val original = short.copy(mediaStoreId = 1, fingerprint = "abc123fingerprint0001")
        library.replaceSongs(listOf(original, medium, long))
        val tag = library.createTag("ночь")
        val storedId = library.songs().first { it.fingerprint == original.fingerprint }.id
        library.addTagToSong(storedId, tag.id)
        library.replaceQueueSongs(0, listOf(storedId, medium.id))

        val rescanned = original.copy(id = 99, mediaStoreId = 99, uri = "content://song/99")
        library.replaceSongs(listOf(rescanned, medium, long))

        val restored = library.songs().first { it.fingerprint == original.fingerprint }
        assertEquals(storedId, restored.id)
        assertEquals(99L, restored.mediaStoreId)
        assertTrue(library.tagsForSong(restored.id).any { it.id == tag.id })
        assertEquals(listOf(storedId, medium.id), library.queue(0).songIds)
    }

    @Test
    fun resetDatabaseClearsTagsQueuesAndStationsButKeepsSongs() {
        val tag = library.createTag("ночь")
        library.addTagToSong(short.id, tag.id)
        library.setSongRating(medium.id, "8/10")
        library.replaceQueueSongs(0, listOf(short.id, medium.id))
        library.createQueue("Своя")
        library.createStation("Вечер", SongFilter(requiredTagIds = setOf(tag.id)))

        library.resetDatabase()

        assertEquals(listOf(short.id, medium.id, long.id), library.songs().map { it.id })
        assertTrue(library.tags().none { it.name == "ночь" })
        assertTrue(library.tagsForSong(short.id).none { it.name == "ночь" })
        assertTrue(library.tagsForSong(medium.id).any { it.name == RatingTags.NONE })
        assertTrue(library.tagsForSong(short.id).any { it.name == DurationTags.UP_TO_3 })
        assertEquals(MusicLibrary.DEFAULT_QUEUE_COUNT + 2, library.queues().size)
        assertTrue(library.queues().all { it.songIds.isEmpty() })
        assertTrue(library.stations().all { it.isSystem })
        assertTrue(library.stations().none { it.name == "Вечер" })
        library.createTag("ночь")
    }

    @Test
    fun restoreKeepsSavedStationSongsWhenRefreshIsSkipped() {
        library.createStation("Вечер", SongFilter(titleQuery = "rock"))
        val snapshot = library.snapshot()
        val custom = snapshot.stations.map { station ->
            if (station.name == "Вечер") station.copy(songIds = listOf(short.id, long.id)) else station
        }
        val copy = MusicLibrary()
        copy.restore(snapshot.copy(stations = custom), refreshStations = false)
        assertEquals(listOf(short.id, long.id), copy.stations().first { it.name == "Вечер" }.songIds)
    }

    @Test
    fun restoreReportsSongAndStationProgress() {
        val steps = mutableListOf<String>()
        val restored = MusicLibrary()
        restored.restore(library.snapshot()) { steps += it }
        assertTrue(steps.any { it.startsWith("Восстанавливаю") })
        assertTrue(steps.any { it.startsWith("Назначаю оценки") })
        assertTrue(steps.any { it.startsWith("Обновляю станции") })
        assertEquals(library.songs().map { it.id }.toSet(), restored.songs().map { it.id }.toSet())
    }

    @Test
    fun restoreKeepsQueueSongsWhenStoredIdsAreMediaStoreIds() {
        val storedRock = short.copy(id = 1, mediaStoreId = 1, fingerprint = "fingerprint-rock-0001")
        val storedJazz = medium.copy(id = 2, mediaStoreId = 2, fingerprint = "fingerprint-jazz-0002")
        library.replaceSongs(listOf(storedRock, storedJazz))
        val current = library.songs()
        val snapshot = library.snapshot().copy(
            songs = current,
            queues = library.queues().map { queue ->
                if (queue.id == 0) queue.copy(songIds = listOf(1L, 2L)) else queue
            },
        )
        val restored = MusicLibrary()
        restored.restore(snapshot)

        val rock = current.first { it.fingerprint == storedRock.fingerprint }
        val jazz = current.first { it.fingerprint == storedJazz.fingerprint }
        assertEquals(listOf(rock.id, jazz.id), restored.queue(0).songIds)
        assertEquals(
            listOf(rock.id, jazz.id),
            SongLists.songsForIds(restored.queue(0).songIds, restored.songs()).map { it.id },
        )
    }

    @Test
    fun sortingInactiveQueueDoesNotChangeActiveQueue() {
        library.replaceQueueSongs(0, listOf(short.id, medium.id, long.id), startIndex = 1, positionMs = 1_200)
        library.replaceQueueSongs(1, listOf(long.id, short.id, medium.id))
        library.switchQueue(0, currentIndex = 1, positionMs = 1_200)
        library.sortQueue(1, SongSortKey.TITLE, ascending = true)

        assertEquals(listOf(short.id, medium.id, long.id), library.queue(0).songIds)
        assertEquals(1, library.queue(0).currentIndex)
        assertEquals(1_200, library.queue(0).positionMs)
        assertEquals(0, library.activeQueueId)
    }

    @Test
    fun folderTaggingAppliesToAllAudioInFolder() {
        val nested = song(4, "Nested", 2 * 60_000L, folder = "Music/Rock/Live")
        library.replaceSongs(
            listOf(
                short.copy(folder = "Music/Rock"),
                medium.copy(folder = "Music/Jazz"),
                nested,
            ),
        )
        val tag = library.createTag("папка")
        library.addTagToFolder("Music/Rock", tag.id, recursive = true)
        assertTrue(library.tagsForSong(short.id).any { it.id == tag.id })
        assertTrue(library.tagsForSong(nested.id).any { it.id == tag.id })
        assertTrue(library.tagsForSong(medium.id).none { it.id == tag.id })

        val extra = library.createTag("ещё")
        library.addTagsToFolder("Music/Jazz", listOf(tag.id, extra.id), recursive = false)
        assertTrue(library.tagsForSong(medium.id).any { it.id == extra.id })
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
    fun filterByUserTagCountIgnoresRatingsAndDuration() {
        val vocalFree = library.createTag("без вокала")
        library.addTagToSong(medium.id, vocalFree.id)
        library.setSongRating(long.id, "8/10")

        assertEquals(
            listOf(medium),
            library.filterSongs(SongFilter(minUserTagCount = 1)),
        )
        assertEquals(
            listOf(short, long),
            library.filterSongs(SongFilter(maxUserTagCount = 0)),
        )
        assertEquals(
            listOf(short, medium, long),
            library.filterSongs(SongFilter()),
        )
    }

    @Test
    fun filterByRatingRangeAndAnyRequiredTag() {
        library.setSongRating(medium.id, "8/10")
        library.setSongRating(long.id, "10/10")
        val night = library.createTag("ночь")
        val day = library.createTag("день")
        library.addTagToSong(short.id, night.id)
        library.addTagToSong(medium.id, day.id)

        assertEquals(
            listOf(medium, long),
            library.filterSongs(SongFilter(minRating = 8, maxRating = 10)),
        )
        assertEquals(
            listOf(short, medium),
            library.filterSongs(
                SongFilter(requiredTagIds = setOf(night.id, day.id), matchAnyRequiredTag = true),
            ),
        )
    }

    @Test
    fun albumStationKeepsMatchingSongsAndAddsNewOnes() {
        val named = song(4, "Nightcall", 5 * 60_000L).copy(album = "OutRun")
        val unknown = song(5, "Loose", 5 * 60_000L).copy(album = "")
        library.replaceSongs(listOf(short, named, unknown))
        val station = library.createStation("OutRun", SongFilter(albumQuery = "OutRun"))
        assertEquals(listOf(named.id), library.station(station.id).songIds)

        val extra = song(6, "Nightcall 2", 5 * 60_000L).copy(album = "OutRun")
        library.replaceSongs(listOf(short, named, unknown, extra))
        val refreshed = library.refreshStation(station.id)
        assertEquals(listOf(named.id, extra.id), refreshed.songIds)

        val unknownStation = library.createStation("Без альбома", SongFilter(albumQuery = SongLists.UNKNOWN_ALBUM))
        assertEquals(listOf(unknown.id), library.station(unknownStation.id).songIds)
    }

    @Test
    fun reorderQueuesAndStationsKeepsTheirSongs() {
        val queueIds = library.queues().map { it.id }.reversed()
        library.reorderQueues(queueIds)
        assertEquals(queueIds, library.queues().map { it.id })
        val first = library.createStation("Первая", SongFilter())
        val second = library.createStation("Вторая", SongFilter())
        library.reorderStations(listOf(second.id, first.id))
        assertEquals(listOf(second.id, first.id), library.stations().filter { !it.isSystem }.map { it.id })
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
        assertEquals(7, copy.queues().size)
        assertEquals(MusicLibrary.SEARCH_QUEUE_NAME, copy.searchQueue().name)
        assertEquals(MusicLibrary.RECENT_QUEUE_NAME, copy.recentQueue().name)
        assertEquals(RatingTags.ALL, copy.tags().filter { RatingTags.isRatingTag(it.name) }.map { it.name })
    }

    @Test
    fun snapshotKeepsExtraQueuesAndStations() {
        val extra = library.createQueue("Запас")
        val station = library.createStation("Все короткие", SongFilter(maxDurationMs = 5 * 60_000L))
        val copy = MusicLibrary()
        copy.restore(library.snapshot())
        assertEquals("Запас", copy.queue(extra.id).name)
        assertEquals(station.name, copy.station(station.id).name)
        assertEquals(listOf(short.id), copy.station(station.id).songIds)
        assertTrue(copy.searchQueue().isSearchQueue)
    }

    @Test
    fun movingQueueSongKeepsCurrentTrack() {
        library.replaceQueueSongs(0, listOf(short.id, medium.id, long.id), startIndex = 1, positionMs = 400)
        library.moveQueueSong(0, 0, 2)
        assertEquals(listOf(medium.id, long.id, short.id), library.queue(0).songIds)
        assertEquals(0, library.queue(0).currentIndex)
        assertEquals(400, library.queue(0).positionMs)
    }

    @Test
    fun songRatingReplacesPreviousRating() {
        library.setSongRating(short.id, "8/10")
        assertTrue(library.tagsForSong(short.id).any { it.name == "8/10" })
        library.setSongRating(short.id, "3/10")
        assertFalse(library.tagsForSong(short.id).any { it.name == "8/10" })
        assertTrue(library.tagsForSong(short.id).any { it.name == "3/10" })
        library.setSongRating(short.id, null)
        assertFalse(library.tagsForSong(short.id).any { RatingTags.isScoreTag(it.name) })
        assertTrue(library.tagsForSong(short.id).any { it.name == RatingTags.NONE })
    }

    @Test
    fun songTagsShowRatingThenCustomThenDuration() {
        val custom = library.createTag("ночь")
        library.addTagToSong(short.id, custom.id)
        library.setSongRating(short.id, "7/10")
        val names = library.tagsForSong(short.id).map { it.name }
        assertEquals("7/10", names.first())
        assertEquals("ночь", names[1])
        assertTrue(names.drop(2).all { DurationTags.isDurationTag(it) })
        val ordered = MusicLibrary.sortSongTags(
            listOf(
                library.tags().first { DurationTags.isDurationTag(it.name) },
                custom,
                library.tags().first { it.name == "7/10" },
            ),
        ).map { it.name }
        assertEquals(listOf("7/10", "ночь"), ordered.take(2))
        assertTrue(DurationTags.isDurationTag(ordered.last()))
    }

    @Test
    fun rescanningKeepsMissingSongsTagsQueuesAndStations() {
        val playlist = library.createPlaylist("Микс")
        library.addSongToPlaylist(playlist.id, short.id)
        library.addSongToPlaylist(playlist.id, long.id)
        library.replaceQueueSongs(0, listOf(short.id, long.id), startIndex = 1, positionMs = 800)
        val tag = library.createTag("ночь")
        library.addTagToSong(short.id, tag.id)
        val station = library.createStation("Короткие", SongFilter(titleQuery = "Short"))
        library.refreshStation(station.id)

        library.replaceSongs(listOf(long))

        assertEquals(setOf(short.id, medium.id, long.id), library.songs().map { it.id }.toSet())
        assertEquals(listOf(short, long), library.songsInPlaylist(playlist.id))
        assertEquals(listOf(short.id, long.id), library.queue(0).songIds)
        assertTrue(library.tagsForSong(short.id).any { it.id == tag.id })
        assertEquals(listOf(short.id), library.station(station.id).songIds)
    }

    @Test
    fun copyAndMoveStationKeepSearchAndOrder() {
        val tag = library.createTag("ночь")
        val first = library.createStation("Первая", SongFilter(requiredTagIds = setOf(tag.id)))
        val second = library.createStation("Вторая", SongFilter(titleQuery = "Night"))
        library.setStationPlaybackModes(first.id, shuffleEnabled = true, repeatMode = 1, playbackSpeed = 1.25f)
        val copy = library.copyStation(first.id, "Первая копия")
        assertEquals(first.filter, copy.filter)
        assertEquals(first.songIds, copy.songIds)
        assertTrue(copy.shuffleEnabled)
        assertEquals(1, copy.repeatMode)
        assertEquals(1.25f, copy.playbackSpeed)
        val firstIndex = library.stations().indexOfFirst { it.id == first.id }
        library.moveStation(firstIndex, firstIndex + 1)
        assertEquals(
            listOf(second.name, first.name, copy.name),
            library.stations().filter { !it.isSystem }.map { it.name },
        )
    }

    @Test
    fun removeTagsFromSongsAndKeepDurationTags() {
        val tag = library.createTag("ночь")
        library.addTagToSong(short.id, tag.id)
        library.addTagToSong(medium.id, tag.id)
        library.removeTagsFromSongs(listOf(short.id, medium.id), listOf(tag.id))
        assertTrue(library.tagsForSong(short.id).none { it.name == "ночь" })
        assertTrue(library.tagsForSong(medium.id).none { it.name == "ночь" })
        assertTrue(library.tagsForSong(short.id).any { DurationTags.isDurationTag(it.name) })
    }

    @Test
    fun identicalSongsKeepEveryFilePath() {
        library.replaceSongs(
            listOf(
                short.copy(fingerprint = "same-file", path = "/music/a.mp3"),
                short.copy(id = 9, fingerprint = "same-file", path = "/music/b.mp3", uri = "content://song/9"),
            ),
        )
        val kept = library.songs().single { it.fingerprint == "same-file" }
        assertEquals(listOf("/music/a.mp3", "/music/b.mp3"), kept.allPaths())
    }

    @Test
    fun eachQueueKeepsItsOwnPlaybackModes() {
        val evening = library.createQueue("Вечер")
        val morning = library.createQueue("Утро")
        library.setQueuePlaybackModes(evening.id, shuffleEnabled = true, repeatMode = 2, playbackSpeed = 1.5f)
        library.setQueuePlaybackModes(morning.id, shuffleEnabled = false, repeatMode = 0, playbackSpeed = 0.75f)
        assertTrue(library.queue(evening.id).shuffleEnabled)
        assertEquals(2, library.queue(evening.id).repeatMode)
        assertEquals(1.5f, library.queue(evening.id).playbackSpeed)
        assertFalse(library.queue(morning.id).shuffleEnabled)
        assertEquals(0.75f, library.queue(morning.id).playbackSpeed)
        val copy = library.copyQueue(evening.id, "Вечер копия")
        assertTrue(copy.shuffleEnabled)
        assertEquals(1.5f, copy.playbackSpeed)
    }

    @Test
    fun systemStationsKeepFixedSearchAndMatchingSongs() {
        val ringtone = song(4, "Ring", 14_000L)
        val exact = song(5, "Exact", 15_000L)
        library.replaceSongs(listOf(short, medium, long, ringtone, exact))
        library.setSongRating(short.id, "7/10")
        library.setSongRating(medium.id, "6/10")
        val own = library.createTag("свой")
        library.addTagToSong(long.id, own.id)
        library.stations().forEach { library.refreshStation(it.id) }

        val ringtones = library.systemStation(MusicLibrary.SYSTEM_STATION_RINGTONES)
        val highRating = library.systemStation(MusicLibrary.SYSTEM_STATION_HIGH_RATING)
        assertEquals(MusicLibrary.RINGTONES_STATION_NAME, ringtones.name)
        assertTrue(ringtones.isSystem)
        assertEquals(listOf(ringtone.id), ringtones.songIds)
        assertEquals(MusicLibrary.HIGH_RATING_STATION_NAME, highRating.name)
        assertTrue(highRating.isSystem)
        assertEquals(listOf(short.id), highRating.songIds)
        assertTrue(MusicLibrary.defaultPinnedSystemStation(highRating))
        assertFalse(MusicLibrary.defaultPinnedSystemStation(ringtones))

        val unrated = library.systemStation(MusicLibrary.SYSTEM_STATION_UNRATED)
        val noUserTags = library.systemStation(MusicLibrary.SYSTEM_STATION_NO_USER_TAGS)
        val noneId = library.tags().first { it.name == RatingTags.NONE }.id
        assertEquals(MusicLibrary.UNRATED_STATION_NAME, unrated.name)
        assertEquals(setOf(noneId), unrated.filter.requiredTagIds)
        assertEquals(listOf(long.id, ringtone.id, exact.id), unrated.songIds)
        assertEquals(MusicLibrary.NO_USER_TAGS_STATION_NAME, noUserTags.name)
        assertEquals(0, noUserTags.filter.minUserTagCount)
        assertEquals(0, noUserTags.filter.maxUserTagCount)
        assertEquals(listOf(short.id, medium.id, ringtone.id, exact.id), noUserTags.songIds)
        assertFalse(MusicLibrary.defaultPinnedSystemStation(unrated))
        assertFalse(MusicLibrary.defaultPinnedSystemStation(noUserTags))

        try {
            library.updateStationFilter(ringtones.id, SongFilter())
            fail()
        } catch (error: LibraryException) {
            assertTrue(error.message!!.contains("нельзя изменить"))
        }
        try {
            library.renameStation(highRating.id, "Другое")
            fail()
        } catch (error: LibraryException) {
            assertTrue(error.message!!.contains("нельзя переименовать"))
        }
        try {
            library.deleteStation(ringtones.id)
            fail()
        } catch (error: LibraryException) {
            assertTrue(error.message!!.contains("нельзя удалить"))
        }
        try {
            library.createStation(MusicLibrary.RINGTONES_STATION_NAME, SongFilter())
            fail()
        } catch (error: LibraryException) {
            assertTrue(error.message!!.contains("занято"))
        }

        val copy = library.copyStation(ringtones.id, "Рингтоны копия")
        assertFalse(copy.isSystem)
        assertEquals(ringtones.filter, copy.filter)
        library.renameStation(copy.id, "Короткие")
        library.deleteStation(copy.id)
    }

    @Test
    fun unchangedReplaceSongsReportsNoChanges() {
        val again = library.replaceSongs(listOf(short, medium, long))
        assertTrue(again.isEmpty())
        val added = library.replaceSongs(listOf(short, medium, long, song(4, "Extra", 60_000L)))
        assertTrue(added.isNotEmpty())
    }

    @Test
    fun stationsAffectedByChangedSongsSkipUnrelatedStations() {
        val night = library.createStation("Ночь", SongFilter(titleQuery = "Short"))
        val other = library.createStation("День", SongFilter(titleQuery = "Long"))
        val affected = library.stationsAffectedBy(setOf(short.id))
        assertTrue(night.id in affected)
        assertFalse(other.id in affected)
        assertTrue(library.stationsAffectedBy(emptySet()).isEmpty())
    }

    @Test
    fun stationRefreshUsesUpdatedTagsAfterCache() {
        val tag = library.createTag("ночь")
        val station = library.createStation("Ночные", SongFilter(requiredTagIds = setOf(tag.id)))
        assertTrue(library.refreshStation(station.id).songIds.isEmpty())
        library.addTagToSong(short.id, tag.id)
        assertEquals(listOf(short.id), library.refreshStation(station.id).songIds)
        library.removeTagFromSong(short.id, tag.id)
        assertTrue(library.refreshStation(station.id).songIds.isEmpty())
    }

    @Test
    fun unavailableSystemStationTracksMissingFiles() {
        val station = library.systemStation(MusicLibrary.SYSTEM_STATION_UNAVAILABLE)
        assertEquals(MusicLibrary.UNAVAILABLE_STATION_NAME, station.name)
        assertTrue(station.isSystem)
        assertTrue(station.filter.unavailableOnly)
        assertTrue(station.songIds.isEmpty())
        assertFalse(MusicLibrary.defaultPinnedSystemStation(station))

        assertTrue(library.setUnavailableSongIds(setOf(short.id, medium.id)))
        assertEquals(listOf(short.id, medium.id), library.systemStation(MusicLibrary.SYSTEM_STATION_UNAVAILABLE).songIds)
        assertFalse(library.setUnavailableSongIds(setOf(short.id, medium.id)))

        assertTrue(library.setUnavailableSongIds(setOf(medium.id)))
        assertEquals(listOf(medium.id), library.systemStation(MusicLibrary.SYSTEM_STATION_UNAVAILABLE).songIds)

        try {
            library.renameStation(station.id, "Другое")
            fail()
        } catch (error: LibraryException) {
            assertTrue(error.message!!.contains("нельзя переименовать"))
        }
        try {
            library.deleteStation(station.id)
            fail()
        } catch (error: LibraryException) {
            assertTrue(error.message!!.contains("нельзя удалить"))
        }
        try {
            library.updateStationFilter(station.id, SongFilter())
            fail()
        } catch (error: LibraryException) {
            assertTrue(error.message!!.contains("нельзя изменить"))
        }

        val copy = library.copyStation(station.id, "Недоступные копия")
        assertFalse(copy.isSystem)
        assertTrue(copy.filter.unavailableOnly)
        library.setUnavailableSongIds(setOf(short.id))
        assertEquals(listOf(short.id), library.refreshStation(copy.id).songIds)
    }

    private fun song(id: Long, title: String, durationMs: Long, folder: String = "") = Song(
        id = id,
        title = title,
        artist = "Artist",
        album = "Album",
        durationMs = durationMs,
        uri = "content://song/$id",
        folder = folder,
    )
}
