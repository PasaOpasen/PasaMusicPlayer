package com.pasa.musicplayer.ui

import com.pasa.musicplayer.data.AppSettings
import com.pasa.musicplayer.data.SettingsProfiles
import com.pasa.musicplayer.domain.AudioFocusMode
import com.pasa.musicplayer.ui.theme.AppThemes
import com.pasa.musicplayer.domain.HiddenTabs
import com.pasa.musicplayer.domain.HomeIdle
import com.pasa.musicplayer.domain.HomeSections
import com.pasa.musicplayer.domain.KeepScreenMode
import com.pasa.musicplayer.domain.LibraryMinDuration
import com.pasa.musicplayer.domain.ListCoverSize
import com.pasa.musicplayer.domain.ListFontSize
import com.pasa.musicplayer.domain.MarqueeSpeed
import com.pasa.musicplayer.domain.PreviousRestart
import com.pasa.musicplayer.domain.RecentListen
import com.pasa.musicplayer.domain.SleepTimer
import com.pasa.musicplayer.domain.SongGap
import com.pasa.musicplayer.domain.StartTabMode

enum class SettingsLayer {
    GLOBAL,
    PROFILE,
    USER,
}

object SettingsOrigin {
    const val FOLDERS = "excludedLibraryFolders"
    const val PROFILE_MARK = "◇"
    const val USER_MARK = "●"

    fun keyForTitle(title: String): String? = TITLE_KEYS[title]

    fun layer(settings: AppSettings, key: String): SettingsLayer {
        if (key == FOLDERS) {
            return if (settings.excludedLibraryFolders.isEmpty()) SettingsLayer.GLOBAL else SettingsLayer.USER
        }
        if (key !in SettingsProfiles.PROFILE_KEYS) return SettingsLayer.GLOBAL
        if (key in settings.userSettingKeys) return SettingsLayer.USER
        val profile = SettingsProfiles.defaultsFor(settings.settingsProfileId)
        val global = AppSettings()
        val profileDiffers = !same(raw(profile, key), raw(global, key))
        val showsProfileValue = same(raw(settings, key), raw(profile, key))
        return if (profileDiffers && showsProfileValue) SettingsLayer.PROFILE else SettingsLayer.GLOBAL
    }

    fun message(settings: AppSettings, key: String): String {
        val profile = SettingsProfiles.defaultsFor(settings.settingsProfileId)
        val global = AppSettings()
        val profileName = SettingsProfiles.option(settings.settingsProfileId).title
        val profileLabel = label(profile, key)
        val globalLabel = label(global, key)
        val profileDiffers = !same(raw(profile, key), raw(global, key))
        return when (layer(settings, key)) {
            SettingsLayer.GLOBAL -> ""
            SettingsLayer.PROFILE -> "Это значение по умолчанию из профиля «$profileName»."
            SettingsLayer.USER -> {
                val fallback = if (profileDiffers) {
                    "По умолчанию из профиля «$profileName»: $profileLabel."
                } else {
                    "Глобальное значение по умолчанию: $globalLabel."
                }
                "Это значение исправлено вами. $fallback"
            }
        }
    }

    private fun same(left: Any?, right: Any?): Boolean = left == right

    private fun raw(settings: AppSettings, key: String): Any? = when (key) {
        SettingsProfiles.THEME -> settings.themeId
        SettingsProfiles.TAGS -> settings.showTagsInLists
        SettingsProfiles.DURATION_TAGS -> settings.showDurationTagsInLists
        SettingsProfiles.RATING -> settings.showRatingInLists
        SettingsProfiles.ALBUM -> settings.showAlbumInLists
        SettingsProfiles.COMPACT -> settings.compactSongRows
        SettingsProfiles.COVER_SIZE -> settings.listCoverSize
        SettingsProfiles.SCREEN_MODE -> settings.keepScreenMode
        SettingsProfiles.SCAN -> settings.scanLibraryOnStart
        SettingsProfiles.STOP_ON_CLOSE -> settings.stopPlaybackOnClose
        SettingsProfiles.ASSIGN_TAG -> settings.assignCreatedTagToOpenSong
        SettingsProfiles.TIMER_FADE -> settings.timerFadeMs
        SettingsProfiles.SONG_FADE -> settings.songFadeMs
        SettingsProfiles.SONG_FADE_IN -> settings.songFadeInMs
        SettingsProfiles.GAP -> settings.songGapMs
        SettingsProfiles.UNAVAILABLE -> settings.showUnavailableSongs
        SettingsProfiles.SILENCE -> settings.skipSilence
        SettingsProfiles.NORMALIZE -> settings.normalizeVolume
        SettingsProfiles.SOUND_COVER -> settings.generateSoundCover
        SettingsProfiles.RECENT -> settings.recentQueueLimit
        SettingsProfiles.CROSSFADE -> settings.crossfadeEnabled
        SettingsProfiles.CROSSFADE_MS -> settings.crossfadeMs
        SettingsProfiles.BACKUP -> settings.backupReminderEnabled
        SettingsProfiles.BACKUP_CREATED -> settings.backupReminderTagsCreated
        SettingsProfiles.BACKUP_ASSIGNED -> settings.backupReminderTagsAssigned
        SettingsProfiles.BACKUP_REMOVED -> settings.backupReminderTagsRemoved
        SettingsProfiles.BACKUP_QUEUES -> settings.backupReminderQueuesCreated
        SettingsProfiles.BACKUP_DELETED -> settings.backupReminderQueuesDeleted
        SettingsProfiles.START_TAB -> settings.startTabMode
        SettingsProfiles.HOME -> settings.hiddenHomeSections
        SettingsProfiles.MARQUEE -> settings.marqueeEnabled
        SettingsProfiles.MARQUEE_SPEED -> settings.marqueeSpeed
        SettingsProfiles.FONT -> settings.listFontSize
        SettingsProfiles.PATH -> settings.showSongPathInLists
        SettingsProfiles.ALBUM_OTHER -> settings.showAlbumInOtherLists
        SettingsProfiles.GUESS -> settings.guessArtistFromTitle
        SettingsProfiles.MINI_COVER -> settings.showMiniPlayerCover
        SettingsProfiles.PAUSE_WIRED -> settings.pauseOnWiredDisconnect
        SettingsProfiles.PAUSE_BLUETOOTH -> settings.pauseOnBluetoothDisconnect
        SettingsProfiles.RESUME -> settings.resumeOnOutputReconnect
        SettingsProfiles.RESUME_ON_START -> settings.resumePlaybackOnStart
        SettingsProfiles.RECENT_MIN -> settings.recentMinListenSec
        SettingsProfiles.PLAY_BLUETOOTH -> settings.playOnBluetoothConnect
        SettingsProfiles.CONFIRM_SHUFFLE -> settings.confirmQueueShuffle
        SettingsProfiles.HIGHLIGHT -> settings.highlightMiniPlayerOnSongChange
        SettingsProfiles.MINI_PREVIOUS -> settings.miniPreviousRestartMs
        SettingsProfiles.PLAYER_PREVIOUS -> settings.playerPreviousRestartMs
        SettingsProfiles.MIN_DURATION -> settings.minLibraryDurationSec
        SettingsProfiles.ORIGINAL_TITLES -> settings.showOriginalTitles
        SettingsProfiles.FOCUS -> settings.audioFocusMode
        SettingsProfiles.MINI_REMAINING -> settings.showMiniRemainingTime
        SettingsProfiles.MINI_NEXT -> settings.showMiniNextSong
        SettingsProfiles.MINI_SPLIT -> settings.splitMiniPlayerDetails
        SettingsProfiles.VOLUME_SKIP -> settings.volumeKeysSkipWhenScreenOff
        SettingsProfiles.HOME_IDLE -> settings.homeIdleMinutes
        SettingsProfiles.HIDDEN_TABS -> settings.hiddenTabs
        SettingsProfiles.LIST_REMAINING -> settings.showListRemainingTime
        SettingsProfiles.DETAILS -> settings.showSongDetails
        SettingsProfiles.HAPTIC -> settings.hapticFeedback
        SettingsProfiles.MINI_SOUND_COVER -> settings.showSoundCoverInMiniPlayer
        SettingsProfiles.PAUSE_BACKGROUND -> settings.pauseOnBackground
        SettingsProfiles.CYCLIC_TABS -> settings.cyclicBottomTabs
        FOLDERS -> settings.excludedLibraryFolders
        else -> null
    }

    private fun label(settings: AppSettings, key: String): String = when (key) {
        SettingsProfiles.THEME -> AppThemes.option(settings.themeId).title
        SettingsProfiles.COVER_SIZE -> ListCoverSize.label(settings.listCoverSize)
        SettingsProfiles.SCREEN_MODE -> KeepScreenMode.label(settings.keepScreenMode)
        SettingsProfiles.TIMER_FADE -> SleepTimer.fadeLabel(settings.timerFadeMs)
        SettingsProfiles.SONG_FADE -> SleepTimer.fadeLabel(settings.songFadeMs)
        SettingsProfiles.SONG_FADE_IN -> SleepTimer.fadeLabel(settings.songFadeInMs)
        SettingsProfiles.GAP -> SongGap.label(settings.songGapMs)
        SettingsProfiles.RECENT -> "хранить до ${settings.recentQueueLimit} песен"
        SettingsProfiles.CROSSFADE_MS -> SleepTimer.fadeLabel(settings.crossfadeMs)
        SettingsProfiles.START_TAB -> StartTabMode.label(settings.startTabMode)
        SettingsProfiles.HOME -> namedSet(
            settings.hiddenHomeSections,
            HomeSections.ALL,
            emptyLabel = "все блоки видны",
            prefix = "скрыты",
        )
        SettingsProfiles.MARQUEE_SPEED -> MarqueeSpeed.label(settings.marqueeSpeed)
        SettingsProfiles.FONT -> ListFontSize.label(settings.listFontSize)
        SettingsProfiles.MINI_PREVIOUS -> PreviousRestart.label(settings.miniPreviousRestartMs)
        SettingsProfiles.PLAYER_PREVIOUS -> PreviousRestart.label(settings.playerPreviousRestartMs)
        SettingsProfiles.MIN_DURATION -> "${LibraryMinDuration.normalize(settings.minLibraryDurationSec)} секунд"
        SettingsProfiles.RECENT_MIN -> "${RecentListen.normalize(settings.recentMinListenSec)} секунд"
        SettingsProfiles.FOCUS -> AudioFocusMode.label(settings.audioFocusMode)
        SettingsProfiles.HOME_IDLE -> HomeIdle.label(settings.homeIdleMinutes)
        SettingsProfiles.HIDDEN_TABS -> namedSet(
            settings.hiddenTabs,
            HiddenTabs.HIDEABLE,
            emptyLabel = "все вкладки видны",
            prefix = "скрыты",
        )
        FOLDERS -> if (settings.excludedLibraryFolders.isEmpty()) {
            "все папки включены"
        } else {
            "выключены: ${settings.excludedLibraryFolders.sorted().joinToString(", ")}"
        }
        else -> when (raw(settings, key)) {
            true -> "включено"
            false -> "выключено"
            else -> raw(settings, key)?.toString().orEmpty()
        }
    }

    private fun namedSet(
        hidden: Set<String>,
        known: List<Pair<String, String>>,
        emptyLabel: String,
        prefix: String,
    ): String {
        if (hidden.isEmpty()) return emptyLabel
        val names = known.filter { it.first in hidden }.map { it.second }
        return "$prefix ${names.joinToString(", ")}"
    }

    private val TITLE_KEYS: Map<String, String> = mapOf(
        "Тема" to SettingsProfiles.THEME,
        "Теги в списках песен" to SettingsProfiles.TAGS,
        "Показывать теги продолжительности" to SettingsProfiles.DURATION_TAGS,
        "Показывать оценку" to SettingsProfiles.RATING,
        "Показывать альбом" to SettingsProfiles.ALBUM,
        "Компактный список" to SettingsProfiles.COMPACT,
        "Размер обложек в списках" to SettingsProfiles.COVER_SIZE,
        "Не гасить экран" to SettingsProfiles.SCREEN_MODE,
        "Сканировать при запуске" to SettingsProfiles.SCAN,
        "Прекращать воспроизведение при закрытии приложения" to SettingsProfiles.STOP_ON_CLOSE,
        "При создании тега из открытой песни автоматически добавлять его к песне" to SettingsProfiles.ASSIGN_TAG,
        "Время понижения громкости песни перед сигналом таймера" to SettingsProfiles.TIMER_FADE,
        "Время понижения громкости перед окончанием песни" to SettingsProfiles.SONG_FADE,
        "Время повышения громкости в начале песни" to SettingsProfiles.SONG_FADE_IN,
        "Пауза между песнями" to SettingsProfiles.GAP,
        "Показывать недоступные песни" to SettingsProfiles.UNAVAILABLE,
        "Пропускать тишину" to SettingsProfiles.SILENCE,
        "Выравнивать громкость" to SettingsProfiles.NORMALIZE,
        "Обложка по звучанию" to SettingsProfiles.SOUND_COVER,
        "Недавно прослушанные" to SettingsProfiles.RECENT,
        "Сводить песни" to SettingsProfiles.CROSSFADE,
        "Время сведения песен" to SettingsProfiles.CROSSFADE_MS,
        "Напоминать сохранить копию базы" to SettingsProfiles.BACKUP,
        "Создание тегов" to SettingsProfiles.BACKUP_CREATED,
        "Назначение тегов" to SettingsProfiles.BACKUP_ASSIGNED,
        "Снятие тегов" to SettingsProfiles.BACKUP_REMOVED,
        "Создание очередей" to SettingsProfiles.BACKUP_QUEUES,
        "Удаление очередей" to SettingsProfiles.BACKUP_DELETED,
        "Вкладка после запуска" to SettingsProfiles.START_TAB,
        "Блоки вкладки «Главное»" to SettingsProfiles.HOME,
        "Прокручивать длинный текст" to SettingsProfiles.MARQUEE,
        "Скорость прокрутки текста" to SettingsProfiles.MARQUEE_SPEED,
        "Размер шрифта списков" to SettingsProfiles.FONT,
        "Показывать путь к файлу" to SettingsProfiles.PATH,
        "Показывать альбом в других списках" to SettingsProfiles.ALBUM_OTHER,
        "Угадывать исполнителя по названию трека" to SettingsProfiles.GUESS,
        "Обложка в мини-плеере" to SettingsProfiles.MINI_COVER,
        "Пауза при отключении проводных наушников" to SettingsProfiles.PAUSE_WIRED,
        "Пауза при отключении Bluetooth" to SettingsProfiles.PAUSE_BLUETOOTH,
        "Продолжать после подключения наушников" to SettingsProfiles.RESUME,
        "Продолжать последнюю песню при запуске" to SettingsProfiles.RESUME_ON_START,
        "Считать прослушанной после" to SettingsProfiles.RECENT_MIN,
        "Запускать после подключения Bluetooth" to SettingsProfiles.PLAY_BLUETOOTH,
        "Спрашивать перед перемешиванием очереди" to SettingsProfiles.CONFIRM_SHUFFLE,
        "Подсвечивать мини-плеер при смене песни" to SettingsProfiles.HIGHLIGHT,
        "Предыдущая в мини-плеере" to SettingsProfiles.MINI_PREVIOUS,
        "Предыдущая в открытой песне" to SettingsProfiles.PLAYER_PREVIOUS,
        "Минимальная длительность" to SettingsProfiles.MIN_DURATION,
        "Показывать исходное название" to SettingsProfiles.ORIGINAL_TITLES,
        "Чужой звук" to SettingsProfiles.FOCUS,
        "Остаток песни в мини-плеере" to SettingsProfiles.MINI_REMAINING,
        "Следующая песня в мини-плеере" to SettingsProfiles.MINI_NEXT,
        "Строки сведений в мини-плеере" to SettingsProfiles.MINI_SPLIT,
        "Кнопки громкости переключают песни при выключенном экране" to SettingsProfiles.VOLUME_SKIP,
        "Время до вкладки «Главное»" to SettingsProfiles.HOME_IDLE,
        "Вкладки" to SettingsProfiles.HIDDEN_TABS,
        "Остаток списка" to SettingsProfiles.LIST_REMAINING,
        "Формат, битрейт, год и жанр" to SettingsProfiles.DETAILS,
        "Короткая вибрация" to SettingsProfiles.HAPTIC,
        "Узор по звучанию в мини-плеере" to SettingsProfiles.MINI_SOUND_COVER,
        "Пауза при сворачивании приложения" to SettingsProfiles.PAUSE_BACKGROUND,
        "Прокручивать нижние вкладки по кругу" to SettingsProfiles.CYCLIC_TABS,
        "Папки библиотеки" to FOLDERS,
    )
}
