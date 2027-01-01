package com.pasa.musicplayer.data

import com.pasa.musicplayer.domain.MusicLibrary
import com.pasa.musicplayer.domain.Song
import com.pasa.musicplayer.domain.SongFilter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class LibraryBackupTest {
    @Test
    fun backupRoundTripRestoresTagsQueuesAndStations() {
        val source = MusicLibrary()
        val song = Song(
            id = 1,
            title = "Night",
            artist = "Artist",
            album = "Album",
            durationMs = 120_000L,
            uri = "content://song/1",
            fingerprint = "abc123fingerprint0001",
        )
        source.replaceSongs(listOf(song))
        val storedId = source.songs().single().id
        val tag = source.createTag("ночь")
        source.addTagToSong(storedId, tag.id)
        source.setSongRating(storedId, "9/10")
        val queue = source.createQueue("Вечер")
        source.replaceQueueSongs(queue.id, listOf(storedId))
        source.createStation(
            "Ночные",
            SongFilter(
                requiredTagIds = setOf(tag.id),
                minUserTagCount = 1,
                maxUserTagCount = 2,
                minRating = 7,
                maxRating = 10,
                matchAnyRequiredTag = true,
                albumQuery = "Album",
            ),
        )

        val encoded = LibraryBackup.encode(source)
        val restored = MusicLibrary()
        restored.replaceSongs(listOf(song.copy(id = 7, mediaStoreId = 7)))
        LibraryBackup.restore(restored, encoded)

        val restoredSong = restored.songs().single()
        assertTrue(restored.tagsForSong(restoredSong.id).any { it.name == "ночь" })
        assertTrue(restored.tagsForSong(restoredSong.id).any { it.name == "9/10" })
        assertTrue(restored.tagsForSong(restoredSong.id).none { it.name == "нет оценки" })
        assertEquals(listOf(restoredSong.id), restored.queues().first { it.name == "Вечер" }.songIds)
        val restoredStation = restored.stations().first { it.name == "Ночные" }
        assertEquals(1, restoredStation.filter.minUserTagCount)
        assertEquals(2, restoredStation.filter.maxUserTagCount)
        assertEquals(7, restoredStation.filter.minRating)
        assertEquals(10, restoredStation.filter.maxRating)
        assertTrue(restoredStation.filter.matchAnyRequiredTag)
        assertEquals("Album", restoredStation.filter.albumQuery)
        assertTrue(restoredStation.songIds.contains(restoredSong.id))
        assertTrue(restored.stations().any { it.isSystem && it.name == MusicLibrary.RINGTONES_STATION_NAME })
        assertTrue(restored.stations().any { it.isSystem && it.name == MusicLibrary.HIGH_RATING_STATION_NAME })
        assertTrue(restored.stations().any { it.isSystem && it.name == MusicLibrary.UNAVAILABLE_STATION_NAME })
    }

    @Test
    fun backupKeepsUnavailableStationCopies() {
        val source = MusicLibrary()
        val song = Song(
            id = 1,
            title = "Night",
            artist = "Artist",
            album = "Album",
            durationMs = 120_000L,
            uri = "content://song/1",
            fingerprint = "abc123fingerprint0001",
        )
        source.replaceSongs(listOf(song))
        source.setUnavailableSongIds(setOf(source.songs().single().id))
        val station = source.systemStation(MusicLibrary.SYSTEM_STATION_UNAVAILABLE)
        source.copyStation(station.id, "Пропавшие")

        val restored = MusicLibrary()
        restored.replaceSongs(listOf(song.copy(id = 7, mediaStoreId = 7)))
        LibraryBackup.restore(restored, LibraryBackup.encode(source))

        val copy = restored.stations().first { it.name == "Пропавшие" }
        assertTrue(copy.filter.unavailableOnly)
        assertTrue(restored.systemStation(MusicLibrary.SYSTEM_STATION_UNAVAILABLE).filter.unavailableOnly)
    }

    @Test
    fun mergeKeepsExistingDataAndAddsMissingPieces() {
        val current = MusicLibrary()
        val song = Song(
            id = 1,
            title = "Night",
            artist = "Artist",
            album = "Album",
            durationMs = 120_000L,
            uri = "content://song/1",
            fingerprint = "abc123fingerprint0001",
        )
        current.replaceSongs(listOf(song))
        val storedId = current.songs().single().id
        val own = current.createTag("свой")
        current.addTagToSong(storedId, own.id)
        current.setSongRating(storedId, "8/10")
        val kept = current.createQueue("Дома")
        current.replaceQueueSongs(kept.id, listOf(storedId))
        current.createStation("Домашняя", SongFilter(requiredTagIds = setOf(own.id)))

        val incoming = MusicLibrary()
        incoming.replaceSongs(listOf(song.copy(id = 9)))
        val incomingId = incoming.songs().single().id
        val night = incoming.createTag("ночь")
        incoming.addTagToSong(incomingId, night.id)
        incoming.setSongRating(incomingId, "4/10")
        val extra = incoming.createQueue("Гости")
        incoming.replaceQueueSongs(extra.id, listOf(incomingId))
        incoming.createStation("Ночные", SongFilter(requiredTagIds = setOf(night.id)))
        val sameName = incoming.createQueue("Дома")
        incoming.replaceQueueSongs(sameName.id, emptyList())

        LibraryBackup.merge(current, LibraryBackup.encode(incoming))

        val currentSong = current.songs().single()
        assertTrue(current.tagsForSong(currentSong.id).any { it.name == "свой" })
        assertTrue(current.tagsForSong(currentSong.id).any { it.name == "ночь" })
        assertTrue(current.tagsForSong(currentSong.id).any { it.name == "8/10" })
        assertTrue(current.tagsForSong(currentSong.id).none { it.name == "4/10" })
        assertEquals(listOf(currentSong.id), current.queues().first { it.name == "Дома" }.songIds)
        assertEquals(listOf(currentSong.id), current.queues().first { it.name == "Гости" }.songIds)
        assertTrue(current.stations().any { it.name == "Домашняя" })
        assertTrue(current.stations().any { it.name == "Ночные" })
    }

    @Test
    fun failedRestoreLeavesTheLibraryUnchanged() {
        val current = MusicLibrary()
        val song = Song(
            id = 1,
            title = "Night",
            artist = "Artist",
            album = "Album",
            durationMs = 120_000L,
            uri = "content://song/1",
            fingerprint = "abc123fingerprint0001",
        )
        current.replaceSongs(listOf(song))
        val storedId = current.songs().single().id
        val tag = current.createTag("ночь")
        current.addTagToSong(storedId, tag.id)
        val queue = current.createQueue("Вечер")
        current.replaceQueueSongs(queue.id, listOf(storedId))
        current.createStation("Ночные", SongFilter(requiredTagIds = setOf(tag.id)))
        val before = current.snapshot()

        try {
            LibraryBackup.restore(
                current,
                """
                {"format":1,"tags":["день"],"songs":[],"queues":[{"name":"","search":false,"recent":false,"songs":[]}],"stations":[]}
                """.trimIndent(),
            )
            fail("Повреждённое восстановление должно отклоняться")
        } catch (_: Exception) {
        }

        assertEquals(before.tags.map { it.name }, current.tags().map { it.name })
        assertTrue(current.tagsForSong(storedId).any { it.name == "ночь" })
        assertEquals(before.queues.map { it.name }, current.queues().map { it.name })
        assertEquals(listOf(storedId), current.queue(queue.id).songIds)
        assertEquals(before.stations.map { it.name }, current.stations().map { it.name })
    }

    @Test
    fun brokenBackupDoesNotChangeTheLibrary() {
        val current = MusicLibrary()
        val before = current.snapshot()
        try {
            LibraryBackup.merge(current, "{ broken")
            fail("Сломанная копия должна отклоняться")
        } catch (_: Exception) {
        }
        assertEquals(before.queues.map { it.name }, current.queues().map { it.name })
        assertEquals(before.stations.map { it.name }, current.stations().map { it.name })
    }

    @Test
    fun encodedBackupUsesSongIndexesAndOmitsMissingRating() {
        val source = MusicLibrary()
        val rated = song(1, "Night", "abc123fingerprint0001")
        val plain = song(2, "Day", "def456fingerprint0002")
        source.replaceSongs(listOf(rated, plain))
        val ratedId = source.songs().first { it.fingerprint == rated.fingerprint }.id
        val tag = source.createTag("ночь")
        source.createTag("пустой")
        source.addTagToSong(ratedId, tag.id)
        source.setSongRating(ratedId, "9/10")
        val queue = source.createQueue("Вечер")
        source.replaceQueueSongs(queue.id, listOf(ratedId))

        val encoded = LibraryBackup.encode(source)
        val parsed = LibraryBackup.parse(encoded)
        val hashes = source.songs().map { it.fingerprint }
        val ratedIndex = hashes.indexOf(rated.fingerprint)

        assertEquals(2, parsed.int("format"))
        assertEquals(hashes, parsed.stringList("songs"))
        assertTrue(encoded.contains("\"format\": 2"))
        assertTrue(!encoded.contains("\"key\""))
        val tags = parsed.obj("tags") ?: error("В копии нет словаря тегов")
        assertTrue(!tags.has("нет оценки"))
        assertEquals(listOf(ratedIndex), tags.intList("ночь"))
        assertEquals(emptyList<Int>(), tags.intList("пустой"))
        assertEquals(listOf(ratedIndex), tags.intList("9/10"))
        val evening = parsed.objectList("queues").first { it.string("name") == "Вечер" }
        assertEquals(listOf(ratedIndex), evening.intList("songs"))
    }

    @Test
    fun format1BackupStillRestoresAndMerges() {
        val song = song(1, "Night", "abc123fingerprint0001")
        val format1 = """
            {
              "format": 1,
              "tags": ["ночь"],
              "songs": [
                {"key": "abc123fingerprint0001", "tags": ["ночь", "9/10"]}
              ],
              "queues": [
                {"name": "Вечер", "search": false, "recent": false, "index": 0, "position": 0, "songs": ["abc123fingerprint0001"]}
              ],
              "stations": [
                {"name": "Ночные", "title": "", "required": ["ночь"], "excluded": []}
              ]
            }
        """.trimIndent()

        val restored = MusicLibrary()
        restored.replaceSongs(listOf(song.copy(id = 7, mediaStoreId = 7)))
        LibraryBackup.restore(restored, format1)
        val restoredSong = restored.songs().single()
        assertTrue(restored.tagsForSong(restoredSong.id).any { it.name == "ночь" })
        assertTrue(restored.tagsForSong(restoredSong.id).any { it.name == "9/10" })
        assertEquals(listOf(restoredSong.id), restored.queues().first { it.name == "Вечер" }.songIds)
        assertTrue(restored.stations().any { it.name == "Ночные" })

        val current = MusicLibrary()
        current.replaceSongs(listOf(song))
        val storedId = current.songs().single().id
        val own = current.createTag("свой")
        current.addTagToSong(storedId, own.id)
        current.setSongRating(storedId, "8/10")
        LibraryBackup.merge(current, format1)
        val currentSong = current.songs().single()
        assertTrue(current.tagsForSong(currentSong.id).any { it.name == "свой" })
        assertTrue(current.tagsForSong(currentSong.id).any { it.name == "ночь" })
        assertTrue(current.tagsForSong(currentSong.id).any { it.name == "8/10" })
        assertTrue(current.queues().any { it.name == "Вечер" })
        assertTrue(current.stations().any { it.name == "Ночные" })
    }

    @Test
    fun unratedSongGetsMissingRatingAfterFormat2Restore() {
        val source = MusicLibrary()
        val song = song(1, "Night", "abc123fingerprint0001")
        source.replaceSongs(listOf(song))
        val encoded = LibraryBackup.encode(source)
        val restored = MusicLibrary()
        restored.replaceSongs(listOf(song.copy(id = 4, mediaStoreId = 4)))
        LibraryBackup.restore(restored, encoded)
        val restoredSong = restored.songs().single()
        assertTrue(restored.tagsForSong(restoredSong.id).any { it.name == "нет оценки" })
        assertTrue(encoded.contains("\"songs\": ["))
        assertTrue(encoded.contains("\"format\": 2"))
        val tags = LibraryBackup.parse(encoded).obj("tags") ?: error("В копии нет словаря тегов")
        assertTrue(!tags.has("нет оценки"))
        assertTrue(LibraryBackup.settingsOf(encoded) == null)
    }

    @Test
    fun format3KeepsSettingsWithoutChangingRestore() {
        val source = MusicLibrary()
        val song = song(1, "Night", "abc123fingerprint0001")
        source.replaceSongs(listOf(song))
        val encoded = LibraryBackup.encode(source, AppSettings(themeId = "coffee", minLibraryDurationSec = 8))
        val restored = MusicLibrary()
        restored.replaceSongs(listOf(song.copy(id = 4, mediaStoreId = 4)))
        LibraryBackup.restore(restored, encoded)
        assertEquals("Night", restored.songs().single().title)
        assertEquals(3, LibraryBackup.parse(encoded).int("format"))
        val settings = LibraryBackup.settingsOf(encoded) ?: error("В копии нет настроек")
        assertEquals("coffee", settings.themeId)
        assertEquals(8, settings.minLibraryDurationSec)
    }

    private fun song(id: Long, title: String, fingerprint: String) = Song(
        id = id,
        title = title,
        artist = "Artist",
        album = "Album",
        durationMs = 120_000L,
        uri = "content://song/$id",
        fingerprint = fingerprint,
        mediaStoreId = id,
    )
}
