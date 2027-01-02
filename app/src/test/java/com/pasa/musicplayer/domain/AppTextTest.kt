package com.pasa.musicplayer.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppTextTest {
    private val changelog = """
        # Changelog

        ## 0.13.0

        - Новое

        ## 0.12.2

        - Кнопка релиза
        - Версия 0.12.2 в тексте старого пункта не должна обрезать 0.13.0

        ## 0.12.1

        - Старое
    """.trimIndent()

    @Test
    fun introShowsOnFirstLaunch() {
        assertTrue(IntroRules.shouldShow("новый текст", seenText = "", introSeen = false))
    }

    @Test
    fun introShowsAfterUpdateWhenPreviousVersionHadNoIntro() {
        assertTrue(IntroRules.shouldShow("актуальный текст", seenText = "", introSeen = false))
    }

    @Test
    fun introShowsAfterUpdateWhenTextChanged() {
        assertTrue(IntroRules.shouldShow("новый текст", seenText = "старый текст", introSeen = true))
    }

    @Test
    fun introStaysHiddenWhenSavedTextMatches() {
        assertFalse(IntroRules.shouldShow("тот же текст", seenText = "тот же текст", introSeen = true))
    }

    @Test
    fun alreadySeenIntroWithoutSavedTextIsRememberedWithoutShowing() {
        assertFalse(IntroRules.shouldShow("актуальный текст", seenText = "", introSeen = true))
        assertTrue(
            IntroRules.shouldRememberWithoutShowing(
                currentText = "актуальный текст",
                seenText = "",
                introSeen = true,
            ),
        )
        assertFalse(
            IntroRules.shouldRememberWithoutShowing(
                currentText = "актуальный текст",
                seenText = "актуальный текст",
                introSeen = true,
            ),
        )
    }

    @Test
    fun changelogStaysHiddenOnFirstInstall() {
        assertFalse(
            ChangelogRules.shouldShow(
                changelogText = changelog,
                currentVersion = "0.13.0",
                lastSeenVersion = "",
                firstInstall = true,
            ),
        )
        assertTrue(
            ChangelogRules.shouldRememberWithoutShowing(
                currentVersion = "0.13.0",
                lastSeenVersion = "",
                firstInstall = true,
            ),
        )
    }

    @Test
    fun changelogShowsAfterUpdate() {
        assertTrue(
            ChangelogRules.shouldShow(
                changelogText = changelog,
                currentVersion = "0.13.0",
                lastSeenVersion = "0.12.2",
                firstInstall = false,
            ),
        )
        assertTrue(
            ChangelogRules.shouldShow(
                changelogText = changelog,
                currentVersion = "0.13.0",
                lastSeenVersion = "",
                firstInstall = false,
            ),
        )
        assertFalse(
            ChangelogRules.shouldShow(
                changelogText = changelog,
                currentVersion = "0.13.0",
                lastSeenVersion = "0.13.0",
                firstInstall = false,
            ),
        )
        assertFalse(
            ChangelogRules.shouldRememberWithoutShowing(
                currentVersion = "0.13.0",
                lastSeenVersion = "0.12.2",
                firstInstall = false,
            ),
        )
    }

    @Test
    fun firstInstallIsRecognizedByInstallTimes() {
        assertTrue(ChangelogRules.isFirstInstall(1_000L, 1_000L))
        assertTrue(ChangelogRules.isFirstInstall(1_000L, 2_500L))
        assertFalse(ChangelogRules.isFirstInstall(1_000L, 4_000L))
        assertFalse(ChangelogRules.isFirstInstall(0L, 1_000L))
    }

    @Test
    fun changelogKeepsSectionsThroughTheInstalledVersion() {
        val shown = ChangelogText.untilVersion(changelog, "0.12.2")
        assertTrue(shown.contains("## 0.13.0"))
        assertTrue(shown.contains("## 0.12.2"))
        assertFalse(shown.contains("## 0.12.1"))
        assertFalse(shown.contains("- Старое"))
    }

    @Test
    fun unknownVersionShowsTheWholeChangelog() {
        assertEquals(changelog, ChangelogText.untilVersion(changelog, "9.9.9"))
    }

    @Test
    fun shorterVersionDoesNotMatchALongerOne() {
        val shown = ChangelogText.untilVersion(changelog, "0.12")
        assertEquals(changelog, shown)
    }

    @Test
    fun blankVersionShowsTheWholeChangelog() {
        assertEquals(changelog, ChangelogText.untilVersion(changelog, " "))
    }

    @Test
    fun installedVersionKeepsNewerSectionsAboveIt() {
        val shown = ChangelogText.untilVersion(changelog, "0.13.0")
        assertTrue(shown.contains("## 0.13.0"))
        assertFalse(shown.contains("## 0.12.2"))
        assertFalse(shown.contains("## 0.12.1"))
    }

    @Test
    fun emptyScanKeepsExistingLibrary() {
        assertTrue(ScanRules.keepExistingLibrary(previousCount = 3, scannedCount = 0))
        assertFalse(ScanRules.keepExistingLibrary(previousCount = 0, scannedCount = 0))
        assertTrue(ScanRules.keepExistingLibrary(previousCount = 3, scannedCount = 1))
        assertFalse(ScanRules.keepExistingLibrary(previousCount = 4, scannedCount = 2))
        assertFalse(ScanRules.keepExistingLibrary(previousCount = 3, scannedCount = 2))
        assertTrue(ScanRules.keepExistingLibrary(previousCount = 5, scannedCount = 2))
    }

    @Test
    fun disabledFoldersAreIgnoredWhenCheckingScanSize() {
        val previous = listOf(
            scanSong(1, "Music/Keep"),
            scanSong(2, "Music/Keep"),
            scanSong(3, "Music/Keep"),
            scanSong(4, "Music/Keep"),
            scanSong(5, "Music/Off"),
            scanSong(6, "Music/Off"),
            scanSong(7, "Music/Off"),
            scanSong(8, "Music/Off"),
            scanSong(9, "Music/Off"),
            scanSong(10, "Music/Off/Live"),
        )
        val scannedIncluded = previous.filter { it.folder == "Music/Keep" }
        assertEquals(4, ScanRules.includedSongCount(previous, setOf("Music/Off")))
        assertFalse(
            ScanRules.keepExistingLibrary(previous, scannedIncluded, setOf("Music/Off")),
        )
        assertTrue(
            ScanRules.keepExistingLibrary(previous, scannedIncluded.take(1), setOf("Music/Off")),
        )
        assertTrue(
            ScanRules.keepExistingLibrary(previous.size, scannedIncluded.size),
        )
    }

    private fun scanSong(id: Long, folder: String) = Song(
        id = id,
        title = "Song $id",
        artist = "Artist",
        album = "Album",
        durationMs = 1_000L,
        uri = "content://song/$id",
        folder = folder,
    )

    @Test
    fun blankFingerprintIsRetried() {
        assertNull(ScanRules.reusableFingerprint("", 10, 5, 10, 5))
        assertEquals("abc", ScanRules.reusableFingerprint("abc", 10, 5, 10, 5))
        assertNull(ScanRules.reusableFingerprint("abc", 10, 0, 10, 5))
        assertNull(ScanRules.reusableFingerprint("abc", 10, 5, 11, 5))
        assertNull(ScanRules.reusableFingerprint("abc", 10, 5, 10, 6))
    }

    @Test
    fun previousSkipRestartsCurrentSongAfterTheThreshold() {
        assertFalse(SkipAvailability.canSkipPrevious(hasPrevious = false, positionMs = 3_000, restartAfterMs = 3_000))
        assertTrue(SkipAvailability.canSkipPrevious(hasPrevious = false, positionMs = 3_001, restartAfterMs = 3_000))
        assertTrue(SkipAvailability.canSkipPrevious(hasPrevious = true, positionMs = 0, restartAfterMs = 10_000))
        assertFalse(SkipAvailability.canSkipPrevious(hasPrevious = false, positionMs = 5_000, restartAfterMs = 0))
        assertTrue(SkipAvailability.canSkipPrevious(hasPrevious = true, positionMs = 5_000, restartAfterMs = 0))
        assertFalse(SkipAvailability.canSkipNext(hasNext = false))
        assertTrue(SkipAvailability.canSkipNext(hasNext = true))
    }

    @Test
    fun playbackErrorSkipsUntilEverySongWasTried() {
        assertTrue(PlaybackRecovery.shouldSkipToNext(errorCount = 1, itemCount = 3, hasNext = true))
        assertFalse(PlaybackRecovery.shouldSkipToNext(errorCount = 3, itemCount = 3, hasNext = true))
        assertFalse(PlaybackRecovery.shouldSkipToNext(errorCount = 1, itemCount = 3, hasNext = false))
        assertFalse(PlaybackRecovery.shouldSkipToNext(errorCount = 1, itemCount = 1, hasNext = false))
    }

    @Test
    fun stationUpdateMessageNamesAddedAndRemovedSongs() {
        assertEquals(
            "Список станции обновлён: добавлено 2, убрано 1",
            stationUpdateMessage(added = 2, removed = 1),
        )
        assertEquals("Список станции обновлён: добавлено 1", stationUpdateMessage(1, 0))
        assertEquals("Список станции обновлён: убрано 3", stationUpdateMessage(0, 3))
        assertNull(stationUpdateMessage(0, 0))
    }
}
