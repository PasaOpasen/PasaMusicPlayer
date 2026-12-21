package com.pasa.musicplayer.ui

import com.pasa.musicplayer.ui.theme.AppThemes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppThemesTest {
    @Test
    fun catalogHasFifteenDistinctThemes() {
        assertEquals(15, AppThemes.options.size)
        assertEquals(15, AppThemes.options.map { it.id }.toSet().size)
        assertTrue(AppThemes.options.any { it.id == "mono_light" })
        assertTrue(AppThemes.options.any { it.id == "mono_dark" })
        assertTrue(AppThemes.options.any { it.id == AppThemes.SYSTEM })
    }
}
