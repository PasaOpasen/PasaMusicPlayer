package com.pasa.musicplayer.data

import com.pasa.musicplayer.domain.HomeSections
import com.pasa.musicplayer.domain.KeepScreenMode
import com.pasa.musicplayer.domain.ListCoverSize
import com.pasa.musicplayer.domain.SongCrossfade

data class SettingsProfile(
    val id: String,
    val title: String,
    val description: String,
)

object SettingsProfiles {
    const val BASIC = "basic"
    const val MINIMAL = "minimal"
    const val ECONOMY = "economy"
    const val DETAILED = "detailed"
    const val LISTENING = "listening"
    const val DEFAULT = BASIC

    const val THEME = "themeId"
    const val TAGS = "showTagsInLists"
    const val DURATION_TAGS = "showDurationTagsInLists"
    const val RATING = "showRatingInLists"
    const val ALBUM = "showAlbumInLists"
    const val COMPACT = "compactSongRows"
    const val COVER_SIZE = "listCoverSize"
    const val SCREEN_MODE = "keepScreenMode"
    const val SCAN = "scanLibraryOnStart"
    const val STOP_ON_CLOSE = "stopPlaybackOnClose"
    const val ASSIGN_TAG = "assignCreatedTagToOpenSong"
    const val TIMER_FADE = "timerFadeMs"
    const val SONG_FADE = "songFadeMs"
    const val SONG_FADE_IN = "songFadeInMs"
    const val GAP = "songGapMs"
    const val UNAVAILABLE = "showUnavailableSongs"
    const val SILENCE = "skipSilence"
    const val NORMALIZE = "normalizeVolume"
    const val SOUND_COVER = "generateSoundCover"
    const val RECENT = "recentQueueLimit"
    const val CROSSFADE = "crossfadeEnabled"
    const val CROSSFADE_MS = "crossfadeMs"
    const val BACKUP = "backupReminderEnabled"
    const val BACKUP_CREATED = "backupReminderTagsCreated"
    const val BACKUP_ASSIGNED = "backupReminderTagsAssigned"
    const val BACKUP_REMOVED = "backupReminderTagsRemoved"
    const val BACKUP_QUEUES = "backupReminderQueuesCreated"
    const val BACKUP_DELETED = "backupReminderQueuesDeleted"
    const val START_TAB = "startTabMode"
    const val HOME = "hiddenHomeSections"
    const val MARQUEE = "marqueeEnabled"
    const val MARQUEE_SPEED = "marqueeSpeed"
    const val FONT = "listFontSize"
    const val PATH = "showSongPathInLists"
    const val ALBUM_OTHER = "showAlbumInOtherLists"
    const val GUESS = "guessArtistFromTitle"
    const val MINI_COVER = "showMiniPlayerCover"
    const val PAUSE_WIRED = "pauseOnWiredDisconnect"
    const val PAUSE_BLUETOOTH = "pauseOnBluetoothDisconnect"
    const val RESUME = "resumeOnOutputReconnect"
    const val RESUME_ON_START = "resumePlaybackOnStart"
    const val RECENT_MIN = "recentMinListenSec"
    const val PLAY_BLUETOOTH = "playOnBluetoothConnect"
    const val CONFIRM_SHUFFLE = "confirmQueueShuffle"
    const val HIGHLIGHT = "highlightMiniPlayerOnSongChange"
    const val MINI_PREVIOUS = "miniPreviousRestartMs"
    const val PLAYER_PREVIOUS = "playerPreviousRestartMs"
    const val MIN_DURATION = "minLibraryDurationSec"
    const val ORIGINAL_TITLES = "showOriginalTitles"
    const val FOCUS = "audioFocusMode"
    const val MINI_REMAINING = "showMiniRemainingTime"
    const val MINI_NEXT = "showMiniNextSong"
    const val MINI_SPLIT = "splitMiniPlayerDetails"
    const val VOLUME_SKIP = "volumeKeysSkipWhenScreenOff"
    const val HOME_IDLE = "homeIdleMinutes"
    const val HIDDEN_TABS = "hiddenTabs"
    const val LIST_REMAINING = "showListRemainingTime"
    const val DETAILS = "showSongDetails"
    const val HAPTIC = "hapticFeedback"
    const val MINI_SOUND_COVER = "showSoundCoverInMiniPlayer"
    const val PAUSE_BACKGROUND = "pauseOnBackground"
    const val CYCLIC_TABS = "cyclicBottomTabs"

    val PROFILE_KEYS: Set<String> = setOf(
        THEME, TAGS, DURATION_TAGS, RATING, ALBUM, COMPACT, COVER_SIZE, SCREEN_MODE, SCAN,
        STOP_ON_CLOSE, ASSIGN_TAG, TIMER_FADE, SONG_FADE, SONG_FADE_IN, GAP, UNAVAILABLE, SILENCE,
        NORMALIZE, SOUND_COVER, RECENT, CROSSFADE, CROSSFADE_MS, BACKUP, BACKUP_CREATED,
        BACKUP_ASSIGNED, BACKUP_REMOVED, BACKUP_QUEUES, BACKUP_DELETED, START_TAB, HOME, MARQUEE,
        MARQUEE_SPEED, FONT, PATH, ALBUM_OTHER, GUESS, MINI_COVER, PAUSE_WIRED, PAUSE_BLUETOOTH,
        RESUME, RESUME_ON_START, RECENT_MIN, PLAY_BLUETOOTH, CONFIRM_SHUFFLE, HIGHLIGHT, MINI_PREVIOUS, PLAYER_PREVIOUS, MIN_DURATION,
        ORIGINAL_TITLES, FOCUS, MINI_REMAINING, MINI_NEXT, MINI_SPLIT, VOLUME_SKIP, HOME_IDLE, HIDDEN_TABS,
        LIST_REMAINING, DETAILS, HAPTIC, MINI_SOUND_COVER, PAUSE_BACKGROUND, CYCLIC_TABS,
    )

    val ALL: List<SettingsProfile> = listOf(
        SettingsProfile(
            id = BASIC,
            title = "Базовый",
            description = "Обычные значения приложения: списки без лишних сведений, звук без сведения и выравнивания.",
        ),
        SettingsProfile(
            id = MINIMAL,
            title = "Минимальный",
            description = "Меньше текста и украшений на экране. Функции остаются на месте.",
        ),
        SettingsProfile(
            id = ECONOMY,
            title = "Экономный",
            description = "Слабее нагрузка на телефон: без прокрутки текста, без сканирования при запуске и без тяжёлых опций.",
        ),
        SettingsProfile(
            id = DETAILED,
            title = "Подробный",
            description = "Больше сведений в списках и в плеере: обложки, остаток, следующая песня и формат.",
        ),
        SettingsProfile(
            id = LISTENING,
            title = "Прослушивание",
            description = "Удобнее слушать долго: тишина пропускается, громкость выравнивается, песни сводятся.",
        ),
    )

    fun normalize(id: String?): String =
        ALL.firstOrNull { it.id == id }?.id ?: DEFAULT

    fun option(id: String?): SettingsProfile =
        ALL.first { it.id == normalize(id) }

    fun encodeOverrides(keys: Set<String>): String =
        PROFILE_KEYS.filter { it in keys }.joinToString(",")

    fun decodeOverrides(raw: String?): Set<String> =
        raw.orEmpty().split(',').map { it.trim() }.filter { it in PROFILE_KEYS }.toSet()

    fun defaultsFor(profileId: String?): AppSettings {
        val global = AppSettings()
        return when (normalize(profileId)) {
            MINIMAL -> global.copy(
                compactSongRows = true,
                marqueeEnabled = false,
                showTagsInLists = false,
                showRatingInLists = false,
                showAlbumInLists = false,
                highlightMiniPlayerOnSongChange = false,
                hiddenHomeSections = MINIMAL_HIDDEN_HOME,
            )
            ECONOMY -> global.copy(
                compactSongRows = true,
                marqueeEnabled = false,
                showTagsInLists = false,
                showRatingInLists = false,
                showAlbumInLists = false,
                highlightMiniPlayerOnSongChange = false,
                hiddenHomeSections = MINIMAL_HIDDEN_HOME,
                listCoverSize = ListCoverSize.HIDDEN,
                generateSoundCover = false,
                showMiniPlayerCover = false,
                skipSilence = false,
                normalizeVolume = false,
                crossfadeEnabled = false,
                scanLibraryOnStart = false,
                showUnavailableSongs = false,
                keepScreenMode = KeepScreenMode.OFF,
            )
            DETAILED -> global.copy(
                showDurationTagsInLists = true,
                showAlbumInOtherLists = true,
                listCoverSize = ListCoverSize.SMALL,
                showMiniPlayerCover = true,
                showMiniRemainingTime = true,
                showMiniNextSong = true,
                splitMiniPlayerDetails = true,
                showListRemainingTime = true,
                showSongDetails = true,
                generateSoundCover = true,
                showSoundCoverInMiniPlayer = true,
                hapticFeedback = true,
            )
            LISTENING -> global.copy(
                skipSilence = true,
                normalizeVolume = true,
                crossfadeEnabled = true,
                crossfadeMs = SongCrossfade.DEFAULT_MS,
                songFadeInMs = 1_000L,
                songFadeMs = 3_000L,
                keepScreenMode = KeepScreenMode.WHILE_PLAYING,
                showMiniPlayerCover = true,
                showMiniRemainingTime = true,
                showMiniNextSong = true,
                pauseOnWiredDisconnect = true,
                pauseOnBluetoothDisconnect = true,
                resumeOnOutputReconnect = true,
                pauseOnBackground = false,
            )
            else -> global
        }
    }

    fun resolve(
        stored: AppSettings,
        profileId: String? = stored.settingsProfileId,
        overrides: Set<String> = stored.userSettingKeys,
    ): AppSettings {
        val id = normalize(profileId)
        val keys = overrides.intersect(PROFILE_KEYS)
        val defaults = defaultsFor(id)
        fun <T> pick(key: String, storedValue: T, fallback: T): T =
            if (key in keys) storedValue else fallback
        return stored.copy(
            settingsProfileId = id,
            userSettingKeys = keys,
            themeId = pick(THEME, stored.themeId, defaults.themeId),
            showTagsInLists = pick(TAGS, stored.showTagsInLists, defaults.showTagsInLists),
            showDurationTagsInLists = pick(DURATION_TAGS, stored.showDurationTagsInLists, defaults.showDurationTagsInLists),
            showRatingInLists = pick(RATING, stored.showRatingInLists, defaults.showRatingInLists),
            showAlbumInLists = pick(ALBUM, stored.showAlbumInLists, defaults.showAlbumInLists),
            compactSongRows = pick(COMPACT, stored.compactSongRows, defaults.compactSongRows),
            listCoverSize = pick(COVER_SIZE, stored.listCoverSize, defaults.listCoverSize),
            keepScreenMode = pick(SCREEN_MODE, stored.keepScreenMode, defaults.keepScreenMode),
            scanLibraryOnStart = pick(SCAN, stored.scanLibraryOnStart, defaults.scanLibraryOnStart),
            stopPlaybackOnClose = pick(STOP_ON_CLOSE, stored.stopPlaybackOnClose, defaults.stopPlaybackOnClose),
            assignCreatedTagToOpenSong = pick(ASSIGN_TAG, stored.assignCreatedTagToOpenSong, defaults.assignCreatedTagToOpenSong),
            timerFadeMs = pick(TIMER_FADE, stored.timerFadeMs, defaults.timerFadeMs),
            songFadeMs = pick(SONG_FADE, stored.songFadeMs, defaults.songFadeMs),
            songFadeInMs = pick(SONG_FADE_IN, stored.songFadeInMs, defaults.songFadeInMs),
            songGapMs = pick(GAP, stored.songGapMs, defaults.songGapMs),
            showUnavailableSongs = pick(UNAVAILABLE, stored.showUnavailableSongs, defaults.showUnavailableSongs),
            skipSilence = pick(SILENCE, stored.skipSilence, defaults.skipSilence),
            normalizeVolume = pick(NORMALIZE, stored.normalizeVolume, defaults.normalizeVolume),
            generateSoundCover = pick(SOUND_COVER, stored.generateSoundCover, defaults.generateSoundCover),
            recentQueueLimit = pick(RECENT, stored.recentQueueLimit, defaults.recentQueueLimit),
            crossfadeEnabled = pick(CROSSFADE, stored.crossfadeEnabled, defaults.crossfadeEnabled),
            crossfadeMs = pick(CROSSFADE_MS, stored.crossfadeMs, defaults.crossfadeMs),
            backupReminderEnabled = pick(BACKUP, stored.backupReminderEnabled, defaults.backupReminderEnabled),
            backupReminderTagsCreated = pick(BACKUP_CREATED, stored.backupReminderTagsCreated, defaults.backupReminderTagsCreated),
            backupReminderTagsAssigned = pick(BACKUP_ASSIGNED, stored.backupReminderTagsAssigned, defaults.backupReminderTagsAssigned),
            backupReminderTagsRemoved = pick(BACKUP_REMOVED, stored.backupReminderTagsRemoved, defaults.backupReminderTagsRemoved),
            backupReminderQueuesCreated = pick(BACKUP_QUEUES, stored.backupReminderQueuesCreated, defaults.backupReminderQueuesCreated),
            backupReminderQueuesDeleted = pick(BACKUP_DELETED, stored.backupReminderQueuesDeleted, defaults.backupReminderQueuesDeleted),
            startTabMode = pick(START_TAB, stored.startTabMode, defaults.startTabMode),
            hiddenHomeSections = pick(HOME, stored.hiddenHomeSections, defaults.hiddenHomeSections),
            marqueeEnabled = pick(MARQUEE, stored.marqueeEnabled, defaults.marqueeEnabled),
            marqueeSpeed = pick(MARQUEE_SPEED, stored.marqueeSpeed, defaults.marqueeSpeed),
            listFontSize = pick(FONT, stored.listFontSize, defaults.listFontSize),
            showSongPathInLists = pick(PATH, stored.showSongPathInLists, defaults.showSongPathInLists),
            showAlbumInOtherLists = pick(ALBUM_OTHER, stored.showAlbumInOtherLists, defaults.showAlbumInOtherLists),
            guessArtistFromTitle = pick(GUESS, stored.guessArtistFromTitle, defaults.guessArtistFromTitle),
            showMiniPlayerCover = pick(MINI_COVER, stored.showMiniPlayerCover, defaults.showMiniPlayerCover),
            pauseOnWiredDisconnect = pick(PAUSE_WIRED, stored.pauseOnWiredDisconnect, defaults.pauseOnWiredDisconnect),
            pauseOnBluetoothDisconnect = pick(PAUSE_BLUETOOTH, stored.pauseOnBluetoothDisconnect, defaults.pauseOnBluetoothDisconnect),
            resumeOnOutputReconnect = pick(RESUME, stored.resumeOnOutputReconnect, defaults.resumeOnOutputReconnect),
            resumePlaybackOnStart = pick(RESUME_ON_START, stored.resumePlaybackOnStart, defaults.resumePlaybackOnStart),
            recentMinListenSec = pick(RECENT_MIN, stored.recentMinListenSec, defaults.recentMinListenSec),
            playOnBluetoothConnect = pick(PLAY_BLUETOOTH, stored.playOnBluetoothConnect, defaults.playOnBluetoothConnect),
            confirmQueueShuffle = pick(CONFIRM_SHUFFLE, stored.confirmQueueShuffle, defaults.confirmQueueShuffle),
            highlightMiniPlayerOnSongChange = pick(HIGHLIGHT, stored.highlightMiniPlayerOnSongChange, defaults.highlightMiniPlayerOnSongChange),
            miniPreviousRestartMs = pick(MINI_PREVIOUS, stored.miniPreviousRestartMs, defaults.miniPreviousRestartMs),
            playerPreviousRestartMs = pick(PLAYER_PREVIOUS, stored.playerPreviousRestartMs, defaults.playerPreviousRestartMs),
            minLibraryDurationSec = pick(MIN_DURATION, stored.minLibraryDurationSec, defaults.minLibraryDurationSec),
            showOriginalTitles = pick(ORIGINAL_TITLES, stored.showOriginalTitles, defaults.showOriginalTitles),
            audioFocusMode = pick(FOCUS, stored.audioFocusMode, defaults.audioFocusMode),
            showMiniRemainingTime = pick(MINI_REMAINING, stored.showMiniRemainingTime, defaults.showMiniRemainingTime),
            showMiniNextSong = pick(MINI_NEXT, stored.showMiniNextSong, defaults.showMiniNextSong),
            splitMiniPlayerDetails = pick(MINI_SPLIT, stored.splitMiniPlayerDetails, defaults.splitMiniPlayerDetails),
            volumeKeysSkipWhenScreenOff = pick(VOLUME_SKIP, stored.volumeKeysSkipWhenScreenOff, defaults.volumeKeysSkipWhenScreenOff),
            homeIdleMinutes = pick(HOME_IDLE, stored.homeIdleMinutes, defaults.homeIdleMinutes),
            hiddenTabs = pick(HIDDEN_TABS, stored.hiddenTabs, defaults.hiddenTabs),
            showListRemainingTime = pick(LIST_REMAINING, stored.showListRemainingTime, defaults.showListRemainingTime),
            showSongDetails = pick(DETAILS, stored.showSongDetails, defaults.showSongDetails),
            hapticFeedback = pick(HAPTIC, stored.hapticFeedback, defaults.hapticFeedback),
            showSoundCoverInMiniPlayer = pick(MINI_SOUND_COVER, stored.showSoundCoverInMiniPlayer, defaults.showSoundCoverInMiniPlayer),
            pauseOnBackground = pick(PAUSE_BACKGROUND, stored.pauseOnBackground, defaults.pauseOnBackground),
            cyclicBottomTabs = pick(CYCLIC_TABS, stored.cyclicBottomTabs, defaults.cyclicBottomTabs),
        )
    }

    private val MINIMAL_HIDDEN_HOME = setOf(
        HomeSections.WEEK_STATS,
        HomeSections.MONTH_STATS,
        HomeSections.RECENT_ALBUMS,
        HomeSections.RECENT_ARTISTS,
        HomeSections.ADDED_SONGS,
    )
}
