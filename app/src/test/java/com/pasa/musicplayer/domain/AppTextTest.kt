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
        assertFalse(ScanRules.keepExistingLibrary(previousCount = 3, scannedCount = 1))
    }

    @Test
    fun blankFingerprintIsRetried() {
        assertNull(ScanRules.reusableFingerprint(""))
        assertEquals("abc", ScanRules.reusableFingerprint("abc"))
    }

    @Test
    fun previousSkipRestartsCurrentSongAfterTheThreshold() {
        assertFalse(SkipAvailability.canSkipPrevious(hasPrevious = false, positionMs = 3_000, restartAfterMs = 3_000))
        assertTrue(SkipAvailability.canSkipPrevious(hasPrevious = false, positionMs = 3_001, restartAfterMs = 3_000))
        assertTrue(SkipAvailability.canSkipPrevious(hasPrevious = true, positionMs = 0, restartAfterMs = 10_000))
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
