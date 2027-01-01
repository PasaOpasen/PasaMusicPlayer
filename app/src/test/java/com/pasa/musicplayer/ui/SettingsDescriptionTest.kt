package com.pasa.musicplayer.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SettingsDescriptionTest {
    @Test
    fun unavailableOptionShowsReasonOnItsOwnLine() {
        assertEquals(
            "Недоступно, потому что выключена «Обложка по звучанию».",
            settingsUnavailableLine(
                enabled = false,
                unavailableReason = "выключена «Обложка по звучанию»",
            ),
        )
    }

    @Test
    fun availableOptionHasNoUnavailableLine() {
        assertNull(
            settingsUnavailableLine(
                enabled = true,
                unavailableReason = "выключено «Сводить песни»",
            ),
        )
    }
}
