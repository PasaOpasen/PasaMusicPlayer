package com.pasa.musicplayer.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class SongTitlesTest {
    @Test
    fun dropsDownloaderMarksAndKeepsTheSongItself() {
        val cases = listOf(
            "Night Drive [dQw4w9WgXcQ]" to "Night Drive",
            "Night Drive [Official Video] [dQw4w9WgXcQ]" to "Night Drive",
            "Night Drive (Official Audio)" to "Night Drive",
            "Night Drive [vk]" to "Night Drive",
            "Night Drive [320]" to "Night Drive",
            "Night Drive (320 kbps)" to "Night Drive",
            "Night Drive 320kbps" to "Night Drive",
            "Night Drive [FLAC]" to "Night Drive",
            "Night Drive.mp3" to "Night Drive",
            "Night Drive [SPOTIFY-DOWNLOADER.COM]" to "Night Drive",
            "01. Night Drive" to "Night Drive",
            "01 - Night Drive" to "Night Drive",
            "1-Night Drive" to "Night Drive",
            "Night Drive (Live)" to "Night Drive (Live)",
            "Night Drive [Remix]" to "Night Drive [Remix]",
            "Night Drive (feat. Ogan)" to "Night Drive (feat. Ogan)",
            "Night Drive (Remastered 2011)" to "Night Drive (Remastered 2011)",
            "Night Drive (2011)" to "Night Drive (2011)",
            "Night Drive (Acoustic)" to "Night Drive (Acoustic)",
            "Night Drive (Radio Edit)" to "Night Drive (Radio Edit)",
            "Night Drive (Instrumental)" to "Night Drive (Instrumental)",
            "Night Drive (Demo)" to "Night Drive (Demo)",
            "Night Drive (Cover)" to "Night Drive (Cover)",
        )
        cases.forEach { (raw, expected) ->
            assertEquals(raw, expected, SongTitles.clean(raw))
        }
    }

    @Test
    fun dropsRepeatedArtistAndStaysStable() {
        assertEquals("Night Drive", SongTitles.clean("Ogan - Night Drive", artist = "Ogan"))
        assertEquals("Night Drive", SongTitles.clean("ogan — Night Drive [hd]", artist = "Ogan"))
        assertEquals(
            "Неизвестный исполнитель - Night Drive",
            SongTitles.clean("Неизвестный исполнитель - Night Drive", artist = "Неизвестный исполнитель"),
        )
        val cleaned = SongTitles.clean("01. Ogan - Night Drive (Official Video).mp3", artist = "Ogan")
        assertEquals("Night Drive", cleaned)
        assertEquals(cleaned, SongTitles.clean(cleaned, artist = "Ogan"))
    }

    @Test
    fun blankTitleBecomesFallbackAndEmptyCleanupKeepsOriginal() {
        assertEquals(SongTitles.FALLBACK, SongTitles.clean("   "))
        assertEquals("[dQw4w9WgXcQ]", SongTitles.clean("[dQw4w9WgXcQ]"))
    }
}
