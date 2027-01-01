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
    const val BACKUP = "backup"
    const val STATS = "stats"
    const val ABOUT = "about"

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
            description = "Громкость, тишина, эквалайзер, сведение и пауза между песнями.",
        ),
        SetupTab(
            id = HEADPHONES,
            title = "Наушники",
            description = "Пауза при отключении наушников, продолжение после подключения и чужой звук.",
        ),
        SetupTab(
            id = PLAYER,
            title = "Плеер",
            description = "Запуск, открытая песня, мини-плеер и недавно прослушанные.",
        ),
        SetupTab(
            id = LISTS,
            title = "Списки",
            description = "Теги, альбом, обложки, шрифт и сведения в строках песен.",
        ),
        SetupTab(
            id = THEME,
            title = "Тема и названия",
            description = "Тема оформления, названия песен и прокрутка длинного текста.",
        ),
        SetupTab(
            id = TABS,
            title = "Вкладки",
            description = "Какая вкладка открывается после запуска и какие вкладки и блоки видны.",
        ),
        SetupTab(
            id = LIBRARY,
            title = "Библиотека",
            description = "Сводка, сканирование, папки и недоступные песни.",
        ),
        SetupTab(
            id = CONTROLS,
            title = "Управление",
            description = "Экран, сворачивание, закрытие, кнопки громкости и вибрация.",
        ),
        SetupTab(
            id = BACKUP,
            title = "Копии базы",
            description = "Сохранение, отправка, восстановление и сброс музыкальной базы.",
        ),
        SetupTab(
            id = STATS,
            title = "Статистика",
            description = "Прослушивание за неделю и месяц и счётчики действий.",
        ),
        SetupTab(
            id = ABOUT,
            title = "О приложении",
            description = "Версия, последняя сборка и вступительное сообщение.",
        ),
    )
}
