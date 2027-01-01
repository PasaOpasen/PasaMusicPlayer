package com.pasa.musicplayer.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class SetupTabsTest {
    @Test
    fun tabsFollowTheChosenSetupOrder() {
        assertEquals(
            listOf(
                "Руководство",
                "Звучание",
                "Наушники",
                "Списки",
                "Тема и названия",
                "Плеер",
                "Библиотека",
                "Вкладки",
                "Управление",
            ),
            SetupTabs.ALL.map { it.title },
        )
        assertEquals(9, SetupTabs.ALL.size)
        assertEquals(SetupTabs.GUIDE, SetupTabs.ALL.first().id)
    }
}
