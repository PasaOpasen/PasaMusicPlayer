package com.pasa.musicplayer.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MarkdownParseTest {
    @Test
    fun headingsListsAndCodeAreSeparated() {
        val blocks = parseMarkdown(
            """
            # Title
            Intro with **bold** and `code`.

            - item
            ```
            ./gradlew assembleDebug
            ```
            """.trimIndent(),
        )
        assertTrue(blocks[0] is MarkdownBlock.Heading)
        assertEquals("Title", (blocks[0] as MarkdownBlock.Heading).text)
        assertTrue(blocks[1] is MarkdownBlock.Paragraph)
        assertTrue(blocks[2] is MarkdownBlock.Bullet)
        assertTrue(blocks[3] is MarkdownBlock.Code)
        assertEquals("./gradlew assembleDebug", (blocks[3] as MarkdownBlock.Code).text)
        assertEquals("bold", markdownInline("**bold**").text)
        assertEquals("code", markdownInline("`code`").text)
    }
}
