package com.pasa.musicplayer.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SongShareTextTest {
    private val url = "https://github.com/PasaOpasen/PasaMusicPlayer/releases/latest"

    @Test
    fun includesScoreUserTagsAndAppLink() {
        val text = SongShareText.message(
            tags = listOf(
                tag(1, "8/10", isSystem = true),
                tag(2, "без вокала"),
                tag(3, "атмосферный метал"),
                tag(4, "дольше 3 минут", isSystem = true),
            ),
            latestReleaseUrl = url,
        )
        assertEquals(
            """
            Оцениваю эту песню на 8/10
            Теги: атмосферный метал, без вокала
            Слушаю через PasaMusicPlayer
            $url
            """.trimIndent(),
            text,
        )
    }

    @Test
    fun skipsRatingWhenSongHasNoScore() {
        val text = SongShareText.message(
            tags = listOf(
                tag(1, "нет оценки", isSystem = true),
                tag(2, "ночь"),
            ),
            latestReleaseUrl = url,
        )
        assertFalse(text.contains("Оцениваю эту песню"))
        assertFalse(text.contains("нет оценки"))
        assertTrue(text.contains("Теги: ночь"))
        assertTrue(text.endsWith(url))
    }

    @Test
    fun skipsTagsWhenSongHasNoUserTags() {
        val text = SongShareText.message(
            tags = listOf(
                tag(1, "10/10", isSystem = true),
                tag(2, "до 5 минут", isSystem = true),
            ),
            latestReleaseUrl = url,
        )
        assertTrue(text.startsWith("Оцениваю эту песню на 10/10"))
        assertFalse(text.contains("Теги:"))
        assertFalse(text.contains("до 5 минут"))
        assertTrue(text.contains("Слушаю через PasaMusicPlayer"))
    }

    @Test
    fun withoutScoreAndUserTagsKeepsOnlyAppLineAndLink() {
        val text = SongShareText.message(
            tags = listOf(
                tag(1, "нет оценки", isSystem = true),
                tag(2, "дольше 1 минуты", isSystem = true),
            ),
            latestReleaseUrl = url,
        )
        assertEquals(
            """
            Слушаю через PasaMusicPlayer
            $url
            """.trimIndent(),
            text,
        )
    }

    private fun tag(id: Long, name: String, isSystem: Boolean = false) =
        Tag(id = id, name = name, isSystem = isSystem)
}
