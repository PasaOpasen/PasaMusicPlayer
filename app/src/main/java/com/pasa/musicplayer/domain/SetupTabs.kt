package com.pasa.musicplayer.domain

data class SetupTab(
    val id: String,
    val title: String,
    val description: String,
)

object SetupTabs {
    const val GUIDE = "guide"
    const val PROFILE = "profile"
    const val SOUND = "sound"
    const val HEADPHONES = "headphones"
    const val LISTS = "lists"
    const val THEME = "theme"
    const val PLAYER = "player"
    const val LIBRARY = "library"
    const val TABS = "tabs"
    const val CONTROLS = "controls"

    val ALL: List<SetupTab> = listOf(
        SetupTab(
            id = GUIDE,
            title = "Руководство",
            description = "Как устроено приложение: поиск, теги, очереди, станции и воспроизведение.",
        ),
        SetupTab(
            id = PROFILE,
            title = "Профиль",
            description = "Набор значений по умолчанию. Смена профиля меняет только те пункты, которые вы ещё не трогали.",
        ),
        SetupTab(
            id = SOUND,
            title = "Звучание",
            description = "Тишина, громкость, пауза между песнями, плавное начало, окончание и сведение.",
        ),
        SetupTab(
            id = HEADPHONES,
            title = "Наушники",
            description = "Пауза при отключении наушников, продолжение после подключения и реакция на чужой звук.",
        ),
        SetupTab(
            id = LISTS,
            title = "Списки",
            description = "Как выглядят строки песен: обложки, шрифт, теги, альбом и дополнительные сведения.",
        ),
        SetupTab(
            id = THEME,
            title = "Тема и названия",
            description = "Тема оформления, прокрутка длинного текста, исходное название и угадывание исполнителя.",
        ),
        SetupTab(
            id = PLAYER,
            title = "Плеер",
            description = "Открытая песня, обложка по звучанию и мини-плеер.",
        ),
        SetupTab(
            id = LIBRARY,
            title = "Библиотека",
            description = "Папки, минимальная длительность, сканирование и недоступные песни.",
        ),
        SetupTab(
            id = TABS,
            title = "Вкладки",
            description = "Какие нижние вкладки и блоки «Главного» показывать и какая вкладка открывается после запуска.",
        ),
        SetupTab(
            id = CONTROLS,
            title = "Управление",
            description = "Кнопки громкости, вибрация, экран, сворачивание и закрытие приложения.",
        ),
    )
}
