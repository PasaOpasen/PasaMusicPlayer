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
                "Списки",
                "Тема и названия",
                "Плеер",
                "Библиотека",
                "Вкладки",
                "Управление",
            ),
            SetupTabs.ALL.map { it.title },
        )
        assertEquals(10, SetupTabs.ALL.size)
        assertEquals(SetupTabs.GUIDE, SetupTabs.ALL.first().id)
        assertEquals(SetupTabs.PROFILE, SetupTabs.ALL[1].id)
    }
}
