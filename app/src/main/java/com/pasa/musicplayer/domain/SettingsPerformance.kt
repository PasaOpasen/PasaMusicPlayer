package com.pasa.musicplayer.domain

object SettingsPerformance {
    const val MINIMAL = "минимальное"
    const val WEAK = "слабое"
    const val MODERATE = "умеренное"
    const val HIGH = "высокое"

    val VALUES: List<String> = listOf(MINIMAL, WEAK, MODERATE, HIGH)

    fun impact(title: String): String? = IMPACTS[title]

    fun line(title: String): String? {
        val value = impact(title) ?: return null
        return "Влияние на производительность: $value"
    }

    private val IMPACTS: Map<String, String> = mapOf(
        "Блоки вкладки «Главное»" to MINIMAL,
        "Вкладки" to MINIMAL,
        "Теги в списках песен" to WEAK,
        "Показывать теги продолжительности" to MINIMAL,
        "Показывать оценку" to MINIMAL,
        "Показывать альбом" to MINIMAL,
        "Угадывать исполнителя по названию трека" to WEAK,
        "Показывать исходное название" to WEAK,
        "Показывать альбом в других списках" to MINIMAL,
        "Показывать путь к файлу" to WEAK,
        "Прокручивать длинный текст" to MODERATE,
        "Скорость прокрутки текста" to MINIMAL,
        "Размер шрифта списков" to MINIMAL,
        "Показывать недоступные песни" to WEAK,
        "Время сведения песен" to WEAK,
        "Сводить песни" to MODERATE,
        "Компактный список" to WEAK,
        "Размер обложек в списках" to HIGH,
        "Обложка в мини-плеере" to WEAK,
        "Узор по звучанию в мини-плеере" to WEAK,
        "Подсвечивать мини-плеер при смене песни" to MINIMAL,
        "Не гасить экран" to WEAK,
        "Пропускать тишину" to MODERATE,
        "Выравнивать громкость" to MODERATE,
        "Обложка по звучанию" to HIGH,
        "Недавно прослушанные" to MINIMAL,
        "Остаток песни в мини-плеере" to MINIMAL,
        "Следующая песня в мини-плеере" to MINIMAL,
        "Строки сведений в мини-плеере" to MINIMAL,
        "Остаток списка" to WEAK,
        "Формат, битрейт, год и жанр" to WEAK,
        "Сканировать при запуске" to HIGH,
        "Минимальная длительность" to WEAK,
        "Папки библиотеки" to WEAK,
    )
}
