package com.pasa.musicplayer.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class SetupTabsTest {
    @Test
    fun tabsFollowTheChosenSetupOrder() {
        assertEquals(
            listOf(
                "Руководство",
                "Профиль",
                "Звучание",
                "Наушники",
                "Плеер",
                "Списки",
                "Тема и названия",
                "Вкладки",
                "Библиотека",
                "Управление",
                "Копии базы",
                "Статистика",
                "О приложении",
            ),
            SetupTabs.ALL.map { it.title },
        )
        assertEquals(13, SetupTabs.ALL.size)
        assertEquals(SetupTabs.GUIDE, SetupTabs.ALL.first().id)
        assertEquals(SetupTabs.PROFILE, SetupTabs.ALL[1].id)
        assertEquals(SetupTabs.ABOUT, SetupTabs.ALL.last().id)
    }
}
