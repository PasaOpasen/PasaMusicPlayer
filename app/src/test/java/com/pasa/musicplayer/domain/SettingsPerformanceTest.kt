package com.pasa.musicplayer.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsPerformanceTest {
    @Test
    fun impactingOptionsUseAllowedValues() {
        val impacting = listOf(
            "Обложка по звучанию",
            "Размер обложек в списках",
            "Сканировать при запуске",
            "Прокручивать длинный текст",
            "Выравнивать громкость",
            "Сводить песни",
            "Пропускать тишину",
            "Теги в списках песен",
            "Показывать альбом",
            "Минимальная длительность",
            "Папки библиотеки",
        )
        impacting.forEach { title ->
            val value = SettingsPerformance.impact(title)
            assertTrue(title, value in SettingsPerformance.VALUES)
            assertEquals(
                "Влияние на производительность: $value",
                SettingsPerformance.line(title),
            )
        }
        assertEquals(SettingsPerformance.HIGH, SettingsPerformance.impact("Обложка по звучанию"))
        assertEquals(SettingsPerformance.HIGH, SettingsPerformance.impact("Размер обложек в списках"))
        assertEquals(SettingsPerformance.HIGH, SettingsPerformance.impact("Сканировать при запуске"))
        assertEquals(SettingsPerformance.MODERATE, SettingsPerformance.impact("Прокручивать длинный текст"))
        assertEquals(SettingsPerformance.WEAK, SettingsPerformance.impact("Теги в списках песен"))
        assertEquals(SettingsPerformance.MINIMAL, SettingsPerformance.impact("Показывать альбом"))
    }

    @Test
    fun optionsWithoutImpactHaveNoLine() {
        listOf(
            "Тема",
            "Вкладка после запуска",
            "Время до вкладки «Главное»",
            "Пауза между песнями",
            "Время понижения громкости песни перед сигналом таймера",
            "Время понижения громкости перед окончанием песни",
            "Время повышения громкости в начале песни",
            "При создании тега из открытой песни автоматически добавлять его к песне",
            "Прекращать воспроизведение при закрытии приложения",
            "Пауза при отключении проводных наушников",
            "Пауза при отключении Bluetooth",
            "Продолжать после подключения наушников",
            "Спрашивать перед перемешиванием очереди",
            "Предыдущая в мини-плеере",
            "Предыдущая в открытой песне",
            "Чужой звук",
            "Кнопки громкости переключают песни при выключенном экране",
            "Короткая вибрация",
            "Пауза при сворачивании приложения",
            "Напоминать сохранить копию базы",
            "Оставшееся время в открытой песне",
        ).forEach { title ->
            assertNull(title, SettingsPerformance.impact(title))
            assertNull(title, SettingsPerformance.line(title))
        }
    }
}
