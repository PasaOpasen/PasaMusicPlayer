package com.pasa.musicplayer.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class SettingsDescriptionTest {
    @Test
    fun unavailableOptionKeepsDescriptionAndAddsReason() {
        assertEquals(
            "Если у песни нет своей картинки, показывать узор по звучанию. Недоступно, потому что выключена «Обложка по звучанию».",
            settingsDescription(
                "Если у песни нет своей картинки, показывать узор по звучанию",
                enabled = false,
                unavailableReason = "выключена «Обложка по звучанию»",
            ),
        )
    }

    @Test
    fun availableOptionKeepsOriginalDescription() {
        assertEquals(
            "Сколько секунд конец текущей песни плавно переходит в начало следующей",
            settingsDescription(
                "Сколько секунд конец текущей песни плавно переходит в начало следующей",
                enabled = true,
                unavailableReason = "выключено «Сводить песни»",
            ),
        )
    }
}
