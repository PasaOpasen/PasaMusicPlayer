package com.pasa.musicplayer.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.pasa.musicplayer.PasaMusicApp
import com.pasa.musicplayer.data.AppSettings
import com.pasa.musicplayer.data.SettingsProfiles
import com.pasa.musicplayer.domain.AudioFocusMode
import com.pasa.musicplayer.domain.Folders
import com.pasa.musicplayer.domain.HiddenTabs
import com.pasa.musicplayer.domain.HomeIdle
import com.pasa.musicplayer.domain.HomeSections
import com.pasa.musicplayer.domain.KeepScreenMode
import com.pasa.musicplayer.domain.LibraryMinDuration
import com.pasa.musicplayer.domain.ListCoverSize
import com.pasa.musicplayer.domain.ListFontSize
import com.pasa.musicplayer.domain.MarqueeSpeed
import com.pasa.musicplayer.domain.PreviousRestart
import com.pasa.musicplayer.domain.SetupTab
import com.pasa.musicplayer.domain.SetupTabs
import com.pasa.musicplayer.domain.SleepTimer
import com.pasa.musicplayer.domain.SongGap
import com.pasa.musicplayer.playback.SystemEqualizer
import com.pasa.musicplayer.domain.StartTabMode
import com.pasa.musicplayer.ui.theme.AppThemes
import kotlinx.coroutines.launch

@Composable
internal fun SetupScreen(
    guideText: String,
    settings: AppSettings,
    scanning: Boolean,
    libraryFolders: List<String>,
    onTheme: (String) -> Unit,
    onShowTags: (Boolean) -> Unit,
    onShowDurationTags: (Boolean) -> Unit,
    onShowRating: (Boolean) -> Unit,
    onShowAlbum: (Boolean) -> Unit,
    onGuessArtist: (Boolean) -> Unit,
    onShowUnavailable: (Boolean) -> Unit,
    onSongGap: (Long) -> Unit,
    onSongFade: (Long) -> Unit,
    onSongFadeIn: (Long) -> Unit,
    onCrossfade: (Boolean) -> Unit,
    onCrossfadeMs: (Long) -> Unit,
    onCompact: (Boolean) -> Unit,
    onCoverSize: (String) -> Unit,
    onKeepScreen: (String) -> Unit,
    onStopOnClose: (Boolean) -> Unit,
    onScanOnStart: (Boolean) -> Unit,
    onSkipSilence: (Boolean) -> Unit,
    onNormalizeVolume: (Boolean) -> Unit,
    onGenerateSoundCover: (Boolean) -> Unit,
    onToggleLibraryFolder: (String, Boolean) -> Unit,
    onStartTabMode: (String) -> Unit,
    onHomeSectionVisible: (String, Boolean) -> Unit,
    onMarqueeEnabled: (Boolean) -> Unit,
    onMarqueeSpeed: (String) -> Unit,
    onListFontSize: (String) -> Unit,
    onShowSongPath: (Boolean) -> Unit,
    onShowAlbumOther: (Boolean) -> Unit,
    onShowMiniCover: (Boolean) -> Unit,
    onPauseWired: (Boolean) -> Unit,
    onPauseBluetooth: (Boolean) -> Unit,
    onResumeReconnect: (Boolean) -> Unit,
    onResumeOnStart: (Boolean) -> Unit = {},
    onRecentMinListen: (Int) -> Unit = {},
    onPlayOnBluetooth: (Boolean) -> Unit = {},
    onRestoreSetting: (String) -> Unit = {},
    onOpenEqualizer: () -> Unit = {},
    onMiniHighlight: (Boolean) -> Unit,
    onMiniPreviousRestart: (Long) -> Unit,
    onPlayerPreviousRestart: (Long) -> Unit,
    onMinLibraryDuration: (Int) -> Unit,
    onShowOriginalTitles: (Boolean) -> Unit,
    onAudioFocusMode: (String) -> Unit,
    onShowMiniRemaining: (Boolean) -> Unit,
    onShowMiniNext: (Boolean) -> Unit,
    onVolumeKeysSkip: (Boolean) -> Unit,
    onHomeIdleMinutes: (Int) -> Unit,
    onTabVisible: (String, Boolean) -> Unit,
    onShowListRemaining: (Boolean) -> Unit,
    onShowSongDetails: (Boolean) -> Unit,
    onHapticFeedback: (Boolean) -> Unit,
    onShowSoundCoverInMini: (Boolean) -> Unit,
    onPauseOnBackground: (Boolean) -> Unit,
    onShowRemainingTime: (Boolean) -> Unit,
    onProfile: (String) -> Unit = {},
    onClose: () -> Unit,
) {
    CompositionLocalProvider(
        LocalAppSettings provides settings,
        LocalRestoreSetting provides onRestoreSetting,
    ) {
    val tabs = SetupTabs.ALL
    val pagerState = rememberPagerState(pageCount = { tabs.size })
    val scope = rememberCoroutineScope()
    val page = pagerState.currentPage
    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("setup-screen"),
    ) {
        ScrollableTabRow(
            selectedTabIndex = page,
            edgePadding = 8.dp,
            modifier = Modifier.testTag("setup-tabs"),
        ) {
            tabs.forEachIndexed { index, tab ->
                Tab(
                    selected = page == index,
                    onClick = { scope.launch { pagerState.animateScrollToPage(index) } },
                    text = { Text(tab.title) },
                    modifier = Modifier.testTag("setup-tab-${tab.id}"),
                )
            }
        }
        HorizontalPager(
            state = pagerState,
            beyondViewportPageCount = 0,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) { index ->
            val tab = tabs[index]
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .testTag("setup-page-${tab.id}"),
            ) {
                Text(tab.description, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(8.dp))
                SetupTabBody(
                    tab = tab,
                    guideText = guideText,
                    settings = settings,
                    scanning = scanning,
                    libraryFolders = libraryFolders,
                    onTheme = onTheme,
                    onShowTags = onShowTags,
                    onShowDurationTags = onShowDurationTags,
                    onShowRating = onShowRating,
                    onShowAlbum = onShowAlbum,
                    onGuessArtist = onGuessArtist,
                    onShowUnavailable = onShowUnavailable,
                    onSongGap = onSongGap,
                    onSongFade = onSongFade,
                    onSongFadeIn = onSongFadeIn,
                    onCrossfade = onCrossfade,
                    onCrossfadeMs = onCrossfadeMs,
                    onCompact = onCompact,
                    onCoverSize = onCoverSize,
                    onKeepScreen = onKeepScreen,
                    onStopOnClose = onStopOnClose,
                    onScanOnStart = onScanOnStart,
                    onSkipSilence = onSkipSilence,
                    onNormalizeVolume = onNormalizeVolume,
                    onGenerateSoundCover = onGenerateSoundCover,
                    onToggleLibraryFolder = onToggleLibraryFolder,
                    onStartTabMode = onStartTabMode,
                    onHomeSectionVisible = onHomeSectionVisible,
                    onMarqueeEnabled = onMarqueeEnabled,
                    onMarqueeSpeed = onMarqueeSpeed,
                    onListFontSize = onListFontSize,
                    onShowSongPath = onShowSongPath,
                    onShowAlbumOther = onShowAlbumOther,
                    onShowMiniCover = onShowMiniCover,
                    onPauseWired = onPauseWired,
                    onPauseBluetooth = onPauseBluetooth,
                    onResumeReconnect = onResumeReconnect,
                    onResumeOnStart = onResumeOnStart,
                    onRecentMinListen = onRecentMinListen,
                    onPlayOnBluetooth = onPlayOnBluetooth,
                    onOpenEqualizer = onOpenEqualizer,
                    onMiniHighlight = onMiniHighlight,
                    onMiniPreviousRestart = onMiniPreviousRestart,
                    onPlayerPreviousRestart = onPlayerPreviousRestart,
                    onMinLibraryDuration = onMinLibraryDuration,
                    onShowOriginalTitles = onShowOriginalTitles,
                    onAudioFocusMode = onAudioFocusMode,
                    onShowMiniRemaining = onShowMiniRemaining,
                    onShowMiniNext = onShowMiniNext,
                    onVolumeKeysSkip = onVolumeKeysSkip,
                    onHomeIdleMinutes = onHomeIdleMinutes,
                    onTabVisible = onTabVisible,
                    onShowListRemaining = onShowListRemaining,
                    onShowSongDetails = onShowSongDetails,
                    onHapticFeedback = onHapticFeedback,
                    onShowSoundCoverInMini = onShowSoundCoverInMini,
                    onPauseOnBackground = onPauseOnBackground,
                    onShowRemainingTime = onShowRemainingTime,
                    onProfile = onProfile,
                )
                Spacer(Modifier.height(24.dp))
            }
        }
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(
                onClick = {
                    if (page > 0) scope.launch { pagerState.animateScrollToPage(page - 1) }
                },
                enabled = page > 0,
            ) { Text("Назад") }
            if (page < tabs.lastIndex) {
                TextButton(onClick = onClose) { Text("Готово") }
            }
            TextButton(
                onClick = {
                    if (page < tabs.lastIndex) {
                        scope.launch { pagerState.animateScrollToPage(page + 1) }
                    } else {
                        onClose()
                    }
                },
            ) { Text(if (page < tabs.lastIndex) "Далее" else "Готово") }
        }
    }
    }
}

@Composable
internal fun AppSetupScreen(
    app: PasaMusicApp,
    viewModel: PlayerViewModel,
    state: PlayerUiState,
    settings: AppSettings,
    guideText: String,
    onClose: () -> Unit,
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    SetupScreen(
        guideText = guideText,
        settings = settings,
        scanning = viewModel.scanUi.collectAsStateWithLifecycle().value.scanning,
        libraryFolders = state.libraryFolders,
        onTheme = app.settings::setTheme,
        onShowTags = app.settings::setShowTagsInLists,
        onShowDurationTags = app.settings::setShowDurationTagsInLists,
        onShowRating = app.settings::setShowRatingInLists,
        onShowAlbum = app.settings::setShowAlbumInLists,
        onGuessArtist = viewModel::setGuessArtistFromTitle,
        onShowUnavailable = app.settings::setShowUnavailableSongs,
        onSongGap = app.settings::setSongGapMs,
        onSongFade = app.settings::setSongFadeMs,
        onSongFadeIn = app.settings::setSongFadeInMs,
        onCrossfade = app.settings::setCrossfadeEnabled,
        onCrossfadeMs = app.settings::setCrossfadeMs,
        onCompact = app.settings::setCompactSongRows,
        onCoverSize = app.settings::setListCoverSize,
        onKeepScreen = app.settings::setKeepScreenMode,
        onStopOnClose = app.settings::setStopPlaybackOnClose,
        onScanOnStart = app.settings::setScanLibraryOnStart,
        onSkipSilence = viewModel::setSkipSilence,
        onNormalizeVolume = viewModel::setNormalizeVolume,
        onGenerateSoundCover = viewModel::setGenerateSoundCover,
        onToggleLibraryFolder = viewModel::setLibraryFolderIncluded,
        onStartTabMode = app.settings::setStartTabMode,
        onHomeSectionVisible = app.settings::setHomeSectionVisible,
        onMarqueeEnabled = app.settings::setMarqueeEnabled,
        onMarqueeSpeed = app.settings::setMarqueeSpeed,
        onListFontSize = app.settings::setListFontSize,
        onShowSongPath = app.settings::setShowSongPathInLists,
        onShowAlbumOther = app.settings::setShowAlbumInOtherLists,
        onShowMiniCover = app.settings::setShowMiniPlayerCover,
        onPauseWired = app.settings::setPauseOnWiredDisconnect,
        onPauseBluetooth = app.settings::setPauseOnBluetoothDisconnect,
        onResumeReconnect = app.settings::setResumeOnOutputReconnect,
        onResumeOnStart = app.settings::setResumePlaybackOnStart,
        onRecentMinListen = app.settings::setRecentMinListenSec,
        onPlayOnBluetooth = app.settings::setPlayOnBluetoothConnect,
        onRestoreSetting = app.settings::restoreSetting,
        onOpenEqualizer = {
            val opened = SystemEqualizer.open(
                context,
                app.playbackSessionId,
            )
            if (!opened) viewModel.showNotice("На телефоне нет эквалайзера")
        },
        onMiniHighlight = app.settings::setHighlightMiniPlayerOnSongChange,
        onMiniPreviousRestart = app.settings::setMiniPreviousRestartMs,
        onPlayerPreviousRestart = app.settings::setPlayerPreviousRestartMs,
        onMinLibraryDuration = viewModel::setMinLibraryDurationSec,
        onShowOriginalTitles = viewModel::setShowOriginalTitles,
        onAudioFocusMode = app.settings::setAudioFocusMode,
        onShowMiniRemaining = app.settings::setShowMiniRemainingTime,
        onShowMiniNext = app.settings::setShowMiniNextSong,
        onVolumeKeysSkip = app.settings::setVolumeKeysSkipWhenScreenOff,
        onHomeIdleMinutes = app.settings::setHomeIdleMinutes,
        onTabVisible = app.settings::setTabVisible,
        onShowListRemaining = app.settings::setShowListRemainingTime,
        onShowSongDetails = app.settings::setShowSongDetails,
        onHapticFeedback = app.settings::setHapticFeedback,
        onShowSoundCoverInMini = app.settings::setShowSoundCoverInMiniPlayer,
        onPauseOnBackground = app.settings::setPauseOnBackground,
        onShowRemainingTime = viewModel::setShowRemainingTime,
        onProfile = viewModel::setSettingsProfile,
        onClose = onClose,
    )
}

@Composable
private fun SetupTabBody(
    tab: SetupTab,
    guideText: String,
    settings: AppSettings,
    scanning: Boolean,
    libraryFolders: List<String>,
    onTheme: (String) -> Unit,
    onShowTags: (Boolean) -> Unit,
    onShowDurationTags: (Boolean) -> Unit,
    onShowRating: (Boolean) -> Unit,
    onShowAlbum: (Boolean) -> Unit,
    onGuessArtist: (Boolean) -> Unit,
    onShowUnavailable: (Boolean) -> Unit,
    onSongGap: (Long) -> Unit,
    onSongFade: (Long) -> Unit,
    onSongFadeIn: (Long) -> Unit,
    onCrossfade: (Boolean) -> Unit,
    onCrossfadeMs: (Long) -> Unit,
    onCompact: (Boolean) -> Unit,
    onCoverSize: (String) -> Unit,
    onKeepScreen: (String) -> Unit,
    onStopOnClose: (Boolean) -> Unit,
    onScanOnStart: (Boolean) -> Unit,
    onSkipSilence: (Boolean) -> Unit,
    onNormalizeVolume: (Boolean) -> Unit,
    onGenerateSoundCover: (Boolean) -> Unit,
    onToggleLibraryFolder: (String, Boolean) -> Unit,
    onStartTabMode: (String) -> Unit,
    onHomeSectionVisible: (String, Boolean) -> Unit,
    onMarqueeEnabled: (Boolean) -> Unit,
    onMarqueeSpeed: (String) -> Unit,
    onListFontSize: (String) -> Unit,
    onShowSongPath: (Boolean) -> Unit,
    onShowAlbumOther: (Boolean) -> Unit,
    onShowMiniCover: (Boolean) -> Unit,
    onPauseWired: (Boolean) -> Unit,
    onPauseBluetooth: (Boolean) -> Unit,
    onResumeReconnect: (Boolean) -> Unit,
    onResumeOnStart: (Boolean) -> Unit,
    onRecentMinListen: (Int) -> Unit,
    onPlayOnBluetooth: (Boolean) -> Unit,
    onOpenEqualizer: () -> Unit,
    onMiniHighlight: (Boolean) -> Unit,
    onMiniPreviousRestart: (Long) -> Unit,
    onPlayerPreviousRestart: (Long) -> Unit,
    onMinLibraryDuration: (Int) -> Unit,
    onShowOriginalTitles: (Boolean) -> Unit,
    onAudioFocusMode: (String) -> Unit,
    onShowMiniRemaining: (Boolean) -> Unit,
    onShowMiniNext: (Boolean) -> Unit,
    onVolumeKeysSkip: (Boolean) -> Unit,
    onHomeIdleMinutes: (Int) -> Unit,
    onTabVisible: (String, Boolean) -> Unit,
    onShowListRemaining: (Boolean) -> Unit,
    onShowSongDetails: (Boolean) -> Unit,
    onHapticFeedback: (Boolean) -> Unit,
    onShowSoundCoverInMini: (Boolean) -> Unit,
    onPauseOnBackground: (Boolean) -> Unit,
    onShowRemainingTime: (Boolean) -> Unit,
    onProfile: (String) -> Unit,
) {
    when (tab.id) {
        SetupTabs.GUIDE -> {
            if (guideText.isBlank()) {
                Text("Руководство пока недоступно.", style = MaterialTheme.typography.bodyLarge)
            } else {
                MarkdownText(guideText)
            }
        }
        SetupTabs.PROFILE -> SettingsProfileChoices(
            selectedId = settings.settingsProfileId,
            onSelect = onProfile,
        )
        SetupTabs.SOUND -> SoundSetupTab(
            settings = settings,
            onSkipSilence = onSkipSilence,
            onNormalizeVolume = onNormalizeVolume,
            onOpenEqualizer = onOpenEqualizer,
            onSongGap = onSongGap,
            onSongFadeIn = onSongFadeIn,
            onSongFade = onSongFade,
            onCrossfade = onCrossfade,
            onCrossfadeMs = onCrossfadeMs,
        )
        SetupTabs.HEADPHONES -> HeadphonesSetupTab(
            settings = settings,
            onPauseWired = onPauseWired,
            onPauseBluetooth = onPauseBluetooth,
            onResumeReconnect = onResumeReconnect,
            onPlayOnBluetooth = onPlayOnBluetooth,
            onAudioFocusMode = onAudioFocusMode,
        )
        SetupTabs.LISTS -> ListsSetupTab(
            settings = settings,
            onShowTags = onShowTags,
            onShowDurationTags = onShowDurationTags,
            onShowRating = onShowRating,
            onShowAlbum = onShowAlbum,
            onShowAlbumOther = onShowAlbumOther,
            onShowSongPath = onShowSongPath,
            onShowSongDetails = onShowSongDetails,
            onShowListRemaining = onShowListRemaining,
            onCompact = onCompact,
            onCoverSize = onCoverSize,
            onListFontSize = onListFontSize,
        )
        SetupTabs.THEME -> ThemeSetupTab(
            settings = settings,
            onTheme = onTheme,
            onMarqueeEnabled = onMarqueeEnabled,
            onMarqueeSpeed = onMarqueeSpeed,
            onGuessArtist = onGuessArtist,
            onShowOriginalTitles = onShowOriginalTitles,
        )
        SetupTabs.PLAYER -> PlayerSetupTab(
            settings = settings,
            onGenerateSoundCover = onGenerateSoundCover,
            onShowRemainingTime = onShowRemainingTime,
            onPlayerPreviousRestart = onPlayerPreviousRestart,
            onShowMiniCover = onShowMiniCover,
            onShowSoundCoverInMini = onShowSoundCoverInMini,
            onShowMiniRemaining = onShowMiniRemaining,
            onShowMiniNext = onShowMiniNext,
            onMiniHighlight = onMiniHighlight,
            onMiniPreviousRestart = onMiniPreviousRestart,
            onResumeOnStart = onResumeOnStart,
            onRecentMinListen = onRecentMinListen,
        )
        SetupTabs.LIBRARY -> LibrarySetupTab(
            settings = settings,
            scanning = scanning,
            libraryFolders = libraryFolders,
            onToggleLibraryFolder = onToggleLibraryFolder,
            onMinLibraryDuration = onMinLibraryDuration,
            onScanOnStart = onScanOnStart,
            onShowUnavailable = onShowUnavailable,
        )
        SetupTabs.TABS -> TabsSetupTab(
            settings = settings,
            onTabVisible = onTabVisible,
            onHomeSectionVisible = onHomeSectionVisible,
            onStartTabMode = onStartTabMode,
            onHomeIdleMinutes = onHomeIdleMinutes,
        )
        SetupTabs.CONTROLS -> ControlsSetupTab(
            settings = settings,
            onVolumeKeysSkip = onVolumeKeysSkip,
            onHapticFeedback = onHapticFeedback,
            onKeepScreen = onKeepScreen,
            onPauseOnBackground = onPauseOnBackground,
            onStopOnClose = onStopOnClose,
        )
    }
}

@Composable
private fun SoundSetupTab(
    settings: AppSettings,
    onSkipSilence: (Boolean) -> Unit,
    onNormalizeVolume: (Boolean) -> Unit,
    onOpenEqualizer: () -> Unit,
    onSongGap: (Long) -> Unit,
    onSongFadeIn: (Long) -> Unit,
    onSongFade: (Long) -> Unit,
    onCrossfade: (Boolean) -> Unit,
    onCrossfadeMs: (Long) -> Unit,
) {
    var pickingGap by remember { mutableStateOf(false) }
    var pickingFadeIn by remember { mutableStateOf(false) }
    var pickingFade by remember { mutableStateOf(false) }
    var pickingCrossfade by remember { mutableStateOf(false) }
    SettingsSwitch(
        title = "Пропускать тишину",
        subtitle = "Убирать тишину в начале и в конце песни",
        checked = settings.skipSilence,
        onChecked = onSkipSilence,
    )
    SettingsSwitch(
        title = "Выравнивать громкость",
        subtitle = "Тихие песни звучат громче, громкие — тише",
        checked = settings.normalizeVolume,
        onChecked = onNormalizeVolume,
    )
    SettingsValueRow(
        title = "Эквалайзер",
        value = "Открыть",
        description = "Системный эквалайзер телефона для звука этого приложения",
        onClick = onOpenEqualizer,
    )
    SettingsValueRow(
        title = "Пауза между песнями",
        value = SongGap.label(settings.songGapMs),
        description = "Сколько тишины оставлять между соседними песнями",
        onClick = { pickingGap = true },
    )
    SettingsValueRow(
        title = "Время повышения громкости в начале песни",
        value = SleepTimer.fadeLabel(settings.songFadeInMs),
        description = "За сколько секунд в начале песни громкость плавно появляется. При 0 секундах песня начинается сразу",
        onClick = { pickingFadeIn = true },
    )
    SettingsValueRow(
        title = "Время понижения громкости перед окончанием песни",
        value = SleepTimer.fadeLabel(settings.songFadeMs),
        description = "За сколько секунд до конца песни громкость плавно убывает. При 0 секундах громкость не убывает",
        onClick = { pickingFade = true },
    )
    SettingsSwitch(
        title = "Сводить песни",
        subtitle = "Конец одной песни плавно переходит в начало следующей",
        checked = settings.crossfadeEnabled,
        onChecked = onCrossfade,
    )
    SettingsValueRow(
        title = "Время сведения песен",
        value = SleepTimer.fadeLabel(settings.crossfadeMs),
        description = "Сколько секунд конец текущей песни плавно переходит в начало следующей",
        enabled = settings.crossfadeEnabled,
        indent = true,
        unavailableReason = "выключено «Сводить песни»",
        onClick = { pickingCrossfade = true },
    )
    if (pickingGap) {
        SettingsChoiceDialog(
            title = "Пауза между песнями",
            description = "Сколько тишины оставлять между соседними песнями",
            options = SongGap.OPTIONS_MS,
            selected = settings.songGapMs,
            label = SongGap::label,
            onSelect = {
                onSongGap(it)
                pickingGap = false
            },
            onDismiss = { pickingGap = false },
        )
    }
    if (pickingFadeIn) {
        SettingsChoiceDialog(
            title = "Время повышения громкости в начале песни",
            description = "За сколько секунд в начале песни громкость плавно появляется. При 0 секундах песня начинается сразу",
            options = SleepTimer.FADE_OPTIONS_MS,
            selected = SleepTimer.normalizeFadeMs(settings.songFadeInMs),
            label = SleepTimer::fadeLabel,
            onSelect = {
                onSongFadeIn(it)
                pickingFadeIn = false
            },
            onDismiss = { pickingFadeIn = false },
        )
    }
    if (pickingFade) {
        SettingsChoiceDialog(
            title = "Время понижения громкости перед окончанием песни",
            description = "За сколько секунд до конца песни громкость плавно убывает. При 0 секундах громкость не убывает",
            options = SleepTimer.FADE_OPTIONS_MS,
            selected = SleepTimer.normalizeFadeMs(settings.songFadeMs),
            label = SleepTimer::fadeLabel,
            onSelect = {
                onSongFade(it)
                pickingFade = false
            },
            onDismiss = { pickingFade = false },
        )
    }
    if (pickingCrossfade) {
        SettingsChoiceDialog(
            title = "Время сведения песен",
            description = "Сколько секунд конец текущей песни плавно переходит в начало следующей",
            options = SleepTimer.FADE_OPTIONS_MS,
            selected = SleepTimer.normalizeFadeMs(settings.crossfadeMs),
            label = SleepTimer::fadeLabel,
            onSelect = {
                onCrossfadeMs(it)
                pickingCrossfade = false
            },
            onDismiss = { pickingCrossfade = false },
        )
    }
}

@Composable
private fun HeadphonesSetupTab(
    settings: AppSettings,
    onPauseWired: (Boolean) -> Unit,
    onPauseBluetooth: (Boolean) -> Unit,
    onResumeReconnect: (Boolean) -> Unit,
    onPlayOnBluetooth: (Boolean) -> Unit,
    onAudioFocusMode: (String) -> Unit,
) {
    var pickingFocus by remember { mutableStateOf(false) }
    SettingsSwitch(
        title = "Пауза при отключении проводных наушников",
        subtitle = "Если вынуть проводные наушники, музыка ставится на паузу",
        checked = settings.pauseOnWiredDisconnect,
        onChecked = onPauseWired,
    )
    SettingsSwitch(
        title = "Пауза при отключении Bluetooth",
        subtitle = "Если отключить Bluetooth-наушники, музыка ставится на паузу",
        checked = settings.pauseOnBluetoothDisconnect,
        onChecked = onPauseBluetooth,
    )
    SettingsSwitch(
        title = "Продолжать после подключения наушников",
        subtitle = "Если пауза была из-за отключения, музыка снова запускается после подключения",
        checked = settings.resumeOnOutputReconnect,
        onChecked = onResumeReconnect,
        enabled = settings.pauseOnWiredDisconnect || settings.pauseOnBluetoothDisconnect,
        indent = true,
        unavailableReason = "выключены пауза при отключении проводных наушников и пауза при отключении Bluetooth",
    )
    SettingsValueRow(
        title = "Чужой звук",
        value = AudioFocusMode.label(settings.audioFocusMode),
        description = "Что делать, если другое приложение или звонок перехватывает звук",
        onClick = { pickingFocus = true },
    )
    SettingsSwitch(
        title = "Запускать после подключения Bluetooth",
        subtitle = "Когда подключаются Bluetooth-наушники или колонка, музыка начинает играть",
        checked = settings.playOnBluetoothConnect,
        onChecked = onPlayOnBluetooth,
    )
    if (pickingFocus) {
        SettingsChoiceDialog(
            title = "Чужой звук",
            description = "Что делать, если другое приложение или звонок перехватывает звук",
            options = AudioFocusMode.OPTIONS,
            selected = AudioFocusMode.normalize(settings.audioFocusMode),
            label = AudioFocusMode::label,
            onSelect = {
                onAudioFocusMode(it)
                pickingFocus = false
            },
            onDismiss = { pickingFocus = false },
        )
    }
}

@Composable
private fun ListsSetupTab(
    settings: AppSettings,
    onShowTags: (Boolean) -> Unit,
    onShowDurationTags: (Boolean) -> Unit,
    onShowRating: (Boolean) -> Unit,
    onShowAlbum: (Boolean) -> Unit,
    onShowAlbumOther: (Boolean) -> Unit,
    onShowSongPath: (Boolean) -> Unit,
    onShowSongDetails: (Boolean) -> Unit,
    onShowListRemaining: (Boolean) -> Unit,
    onCompact: (Boolean) -> Unit,
    onCoverSize: (String) -> Unit,
    onListFontSize: (String) -> Unit,
) {
    var pickingCover by remember { mutableStateOf(false) }
    var pickingFont by remember { mutableStateOf(false) }
    SettingsSwitch(
        title = "Компактный список",
        subtitle = "Меньше отступов у строк песен",
        checked = settings.compactSongRows,
        onChecked = onCompact,
    )
    SettingsValueRow(
        title = "Размер обложек в списках",
        value = ListCoverSize.label(settings.listCoverSize),
        description = "Показывать в списках без обложек, небольшие или крупные картинки",
        onClick = { pickingCover = true },
    )
    SettingsValueRow(
        title = "Размер шрифта списков",
        value = ListFontSize.label(settings.listFontSize),
        description = "Мелкий, обычный или крупный текст в списках песен",
        onClick = { pickingFont = true },
    )
    SettingsSwitch(
        title = "Теги в списках песен",
        subtitle = "Показывать назначенные теги под названием",
        checked = settings.showTagsInLists,
        onChecked = onShowTags,
    )
    SettingsSwitch(
        title = "Показывать теги продолжительности",
        subtitle = "Если выключено, под песней остаются оценка и свои теги",
        checked = settings.showDurationTagsInLists,
        onChecked = onShowDurationTags,
        enabled = settings.showTagsInLists,
        indent = true,
        unavailableReason = "выключены «Теги в списках песен»",
    )
    SettingsSwitch(
        title = "Показывать оценку",
        subtitle = "Если выключено, оценка под песней скрыта",
        checked = settings.showRatingInLists,
        onChecked = onShowRating,
        enabled = settings.showTagsInLists,
        indent = true,
        unavailableReason = "выключены «Теги в списках песен»",
    )
    SettingsSwitch(
        title = "Показывать альбом",
        subtitle = "На вкладке «Песни» альбом пишется после длительности, если он известен",
        checked = settings.showAlbumInLists,
        onChecked = onShowAlbum,
    )
    SettingsSwitch(
        title = "Показывать альбом в других списках",
        subtitle = "В очередях, станциях, тегах, исполнителях, папках и на вкладке «Главное»",
        checked = settings.showAlbumInOtherLists,
        onChecked = onShowAlbumOther,
    )
    SettingsSwitch(
        title = "Показывать путь к файлу",
        subtitle = "Путь пишется под песней в списках",
        checked = settings.showSongPathInLists,
        onChecked = onShowSongPath,
    )
    SettingsSwitch(
        title = "Формат, битрейт, год и жанр",
        subtitle = "Показывать эти сведения в списках и в меню песни",
        checked = settings.showSongDetails,
        onChecked = onShowSongDetails,
    )
    SettingsSwitch(
        title = "Остаток списка",
        subtitle = "Рядом с числом песен показывать оставшееся время текущего списка",
        checked = settings.showListRemainingTime,
        onChecked = onShowListRemaining,
    )
    if (pickingCover) {
        SettingsChoiceDialog(
            title = "Размер обложек в списках",
            options = listOf(ListCoverSize.HIDDEN, ListCoverSize.SMALL, ListCoverSize.LARGE),
            selected = ListCoverSize.normalize(settings.listCoverSize),
            label = ListCoverSize::label,
            onSelect = {
                onCoverSize(it)
                pickingCover = false
            },
            onDismiss = { pickingCover = false },
        )
    }
    if (pickingFont) {
        SettingsChoiceDialog(
            title = "Размер шрифта списков",
            options = ListFontSize.OPTIONS,
            selected = ListFontSize.normalize(settings.listFontSize),
            label = ListFontSize::label,
            onSelect = {
                onListFontSize(it)
                pickingFont = false
            },
            onDismiss = { pickingFont = false },
        )
    }
}

@Composable
private fun ThemeSetupTab(
    settings: AppSettings,
    onTheme: (String) -> Unit,
    onMarqueeEnabled: (Boolean) -> Unit,
    onMarqueeSpeed: (String) -> Unit,
    onGuessArtist: (Boolean) -> Unit,
    onShowOriginalTitles: (Boolean) -> Unit,
) {
    var pickingTheme by remember { mutableStateOf(false) }
    var pickingSpeed by remember { mutableStateOf(false) }
    val theme = AppThemes.option(settings.themeId)
    Row(
        Modifier
            .fillMaxWidth()
            .clickable { pickingTheme = true }
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            SettingsTitleRow("Тема")
            Text(
                theme.title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                "Как оформлять экраны приложения",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            theme.preview.forEach { color ->
                Box(
                    Modifier
                        .size(18.dp)
                        .background(color)
                        .border(1.dp, MaterialTheme.colorScheme.outline),
                )
            }
        }
    }
    SettingsSwitch(
        title = "Прокручивать длинный текст",
        subtitle = "Если выключено, длинная строка остаётся с начала",
        checked = settings.marqueeEnabled,
        onChecked = onMarqueeEnabled,
    )
    SettingsValueRow(
        title = "Скорость прокрутки текста",
        value = MarqueeSpeed.label(settings.marqueeSpeed),
        description = "Как быстро длинная строка прокручивается, пока видна на экране",
        enabled = settings.marqueeEnabled,
        indent = true,
        unavailableReason = "выключена «Прокручивать длинный текст»",
        onClick = { pickingSpeed = true },
    )
    SettingsSwitch(
        title = "Угадывать исполнителя по названию трека",
        subtitle = "Если исполнитель неизвестен, имя берётся из названия до тире",
        checked = settings.guessArtistFromTitle,
        onChecked = onGuessArtist,
    )
    SettingsSwitch(
        title = "Показывать исходное название",
        subtitle = "Если включено, название показывается как в файле, без очистки",
        checked = settings.showOriginalTitles,
        onChecked = onShowOriginalTitles,
    )
    if (pickingTheme) {
        AlertDialog(
            onDismissRequest = { pickingTheme = false },
            title = { Text("Тема") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    AppThemes.options.forEach { option ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onTheme(option.id)
                                    pickingTheme = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(
                                selected = option.id == settings.themeId,
                                onClick = {
                                    onTheme(option.id)
                                    pickingTheme = false
                                },
                            )
                            Text(option.title, modifier = Modifier.weight(1f))
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { pickingTheme = false }) { Text("Закрыть") } },
        )
    }
    if (pickingSpeed) {
        SettingsChoiceDialog(
            title = "Скорость прокрутки текста",
            description = "Как быстро длинная строка прокручивается, пока видна на экране",
            options = MarqueeSpeed.OPTIONS,
            selected = MarqueeSpeed.normalize(settings.marqueeSpeed),
            label = MarqueeSpeed::label,
            onSelect = {
                onMarqueeSpeed(it)
                pickingSpeed = false
            },
            onDismiss = { pickingSpeed = false },
        )
    }
}

@Composable
private fun PlayerSetupTab(
    settings: AppSettings,
    onGenerateSoundCover: (Boolean) -> Unit,
    onShowRemainingTime: (Boolean) -> Unit,
    onPlayerPreviousRestart: (Long) -> Unit,
    onShowMiniCover: (Boolean) -> Unit,
    onShowSoundCoverInMini: (Boolean) -> Unit,
    onShowMiniRemaining: (Boolean) -> Unit,
    onShowMiniNext: (Boolean) -> Unit,
    onMiniHighlight: (Boolean) -> Unit,
    onMiniPreviousRestart: (Long) -> Unit,
    onResumeOnStart: (Boolean) -> Unit,
    onRecentMinListen: (Int) -> Unit,
) {
    var pickingPlayerPrevious by remember { mutableStateOf(false) }
    var pickingMiniPrevious by remember { mutableStateOf(false) }
    var recentMinText by remember { mutableStateOf(settings.recentMinListenSec.toString()) }
    LaunchedEffect(settings.recentMinListenSec) {
        if (com.pasa.musicplayer.domain.RecentListen.parseSeconds(recentMinText) != settings.recentMinListenSec) {
            recentMinText = settings.recentMinListenSec.toString()
        }
    }
    SettingsSwitch(
        title = "Продолжать последнюю песню при запуске",
        subtitle = "После запуска приложения последняя песня сразу начинает играть",
        checked = settings.resumePlaybackOnStart,
        onChecked = onResumeOnStart,
    )
    SettingsTitleRow("Считать прослушанной после")
    OutlinedTextField(
        value = recentMinText,
        onValueChange = { value ->
            recentMinText = value.filter { it.isDigit() }
            com.pasa.musicplayer.domain.RecentListen.parseSeconds(recentMinText)?.let(onRecentMinListen)
        },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        label = { Text("Секунды") },
        supportingText = { Text("Целое число секунд. Песня попадает в «Недавно прослушанные» после этого времени. Если она закончилась раньше, она тоже считается. 0 — сразу при начале") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
    )
    SettingsSwitch(
        title = "Обложка по звучанию",
        subtitle = "Если у песни нет своей картинки, показать узор в открытой песне, у последней песни на вкладке «Главное» и на экране блокировки",
        checked = settings.generateSoundCover,
        onChecked = onGenerateSoundCover,
    )
    SettingsSwitch(
        title = "Оставшееся время в открытой песне",
        subtitle = "Справа от полосы показывать остаток со знаком минус",
        checked = settings.showRemainingTime,
        onChecked = onShowRemainingTime,
    )
    SettingsValueRow(
        title = "Предыдущая в открытой песне",
        value = PreviousRestart.label(settings.playerPreviousRestartMs),
        extraDescription = PreviousRestart.behaviorHint(),
        onClick = { pickingPlayerPrevious = true },
    )
    SettingsSwitch(
        title = "Обложка в мини-плеере",
        subtitle = "Картинка слева от названия. Узор по звучанию можно включить, только если включена «Обложка по звучанию»",
        checked = settings.showMiniPlayerCover,
        onChecked = onShowMiniCover,
    )
    SettingsSwitch(
        title = "Узор по звучанию в мини-плеере",
        subtitle = "Если у песни нет своей картинки, показывать узор по звучанию",
        checked = settings.showSoundCoverInMiniPlayer,
        onChecked = onShowSoundCoverInMini,
        enabled = settings.generateSoundCover,
        indent = true,
        unavailableReason = "выключена «Обложка по звучанию»",
    )
    SettingsSwitch(
        title = "Остаток песни в мини-плеере",
        subtitle = "Показывать, сколько осталось до конца текущей песни",
        checked = settings.showMiniRemainingTime,
        onChecked = onShowMiniRemaining,
    )
    SettingsSwitch(
        title = "Следующая песня в мини-плеере",
        subtitle = "Показывать название следующей песни списка",
        checked = settings.showMiniNextSong,
        onChecked = onShowMiniNext,
    )
    SettingsSwitch(
        title = "Подсвечивать мини-плеер при смене песни",
        subtitle = "Короткая подсветка, когда начинается другая песня",
        checked = settings.highlightMiniPlayerOnSongChange,
        onChecked = onMiniHighlight,
    )
    SettingsValueRow(
        title = "Предыдущая в мини-плеере",
        value = PreviousRestart.label(settings.miniPreviousRestartMs),
        extraDescription = PreviousRestart.behaviorHint(),
        onClick = { pickingMiniPrevious = true },
    )
    if (pickingPlayerPrevious) {
        SettingsChoiceDialog(
            title = "Предыдущая в открытой песне",
            description = PreviousRestart.behaviorHint(),
            options = PreviousRestart.OPTIONS_MS,
            selected = PreviousRestart.normalize(
                settings.playerPreviousRestartMs,
                PreviousRestart.PLAYER_DEFAULT_MS,
            ),
            label = PreviousRestart::label,
            onSelect = {
                onPlayerPreviousRestart(it)
                pickingPlayerPrevious = false
            },
            onDismiss = { pickingPlayerPrevious = false },
        )
    }
    if (pickingMiniPrevious) {
        SettingsChoiceDialog(
            title = "Предыдущая в мини-плеере",
            description = PreviousRestart.behaviorHint(),
            options = PreviousRestart.OPTIONS_MS,
            selected = PreviousRestart.normalize(
                settings.miniPreviousRestartMs,
                PreviousRestart.MINI_DEFAULT_MS,
            ),
            label = PreviousRestart::label,
            onSelect = {
                onMiniPreviousRestart(it)
                pickingMiniPrevious = false
            },
            onDismiss = { pickingMiniPrevious = false },
        )
    }
}

@Composable
private fun LibrarySetupTab(
    settings: AppSettings,
    scanning: Boolean,
    libraryFolders: List<String>,
    onToggleLibraryFolder: (String, Boolean) -> Unit,
    onMinLibraryDuration: (Int) -> Unit,
    onScanOnStart: (Boolean) -> Unit,
    onShowUnavailable: (Boolean) -> Unit,
) {
    var pickingFolders by remember { mutableStateOf(false) }
    var minDurationText by remember { mutableStateOf(settings.minLibraryDurationSec.toString()) }
    LaunchedEffect(settings.minLibraryDurationSec) {
        if (LibraryMinDuration.parseSeconds(minDurationText) != settings.minLibraryDurationSec) {
            minDurationText = settings.minLibraryDurationSec.toString()
        }
    }
    SettingsSwitch(
        title = "Сканировать при запуске",
        subtitle = "Искать новые аудиофайлы после выдачи доступа",
        checked = settings.scanLibraryOnStart,
        onChecked = onScanOnStart,
    )
    SettingsTitleRow("Минимальная длительность")
    OutlinedTextField(
        value = minDurationText,
        onValueChange = { value ->
            minDurationText = value.filter { it.isDigit() }
            LibraryMinDuration.parseSeconds(minDurationText)?.let(onMinLibraryDuration)
        },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        label = { Text("Секунды") },
        supportingText = { Text("Целое число секунд. Песни короче этого не входят в библиотеку") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
    )
    SettingsPerformanceHint("Минимальная длительность")
    Row(verticalAlignment = Alignment.CenterVertically) {
        TextButton(onClick = { pickingFolders = true }, enabled = !scanning) {
            Text(
                "Папки библиотеки",
                fontWeight = if (
                    SettingsOrigin.layer(settings, SettingsOrigin.FOLDERS) == SettingsLayer.USER
                ) {
                    androidx.compose.ui.text.font.FontWeight.Bold
                } else {
                    null
                },
            )
        }
        SettingsOriginBadge("Папки библиотеки")
    }
    if (scanning) {
        Text(
            "Недоступно, потому что идёт сканирование библиотеки.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
    SettingsPerformanceHint("Папки библиотеки")
    SettingsSwitch(
        title = "Показывать недоступные песни",
        subtitle = "Если выключено, песни без доступного файла скрыты из списков",
        checked = settings.showUnavailableSongs,
        onChecked = onShowUnavailable,
    )
    if (pickingFolders) {
        AlertDialog(
            onDismissRequest = { pickingFolders = false },
            title = { Text("Папки библиотеки") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    if (libraryFolders.isEmpty()) {
                        Text("Папки появятся после сканирования библиотеки")
                    }
                    libraryFolders.forEach { folder ->
                        val included = Folders.folderIncluded(folder, settings.excludedLibraryFolders)
                        val blocked = !included && settings.excludedLibraryFolders.any { excluded ->
                            val root = Folders.normalize(excluded)
                            folder != root && folder.startsWith("$root/")
                        }
                        SettingsSwitch(
                            title = Folders.name(folder),
                            subtitle = folder,
                            originKey = SettingsOrigin.FOLDERS,
                            checked = included,
                            enabled = !blocked && !scanning,
                            onChecked = { onToggleLibraryFolder(folder, it) },
                            showPerformanceImpact = false,
                            unavailableReason = when {
                                scanning -> "идёт сканирование библиотеки"
                                blocked -> "выключена родительская папка"
                                else -> null
                            },
                        )
                    }
                }
            },
            confirmButton = { TextButton(onClick = { pickingFolders = false }) { Text("Закрыть") } },
        )
    }
}

@Composable
private fun TabsSetupTab(
    settings: AppSettings,
    onTabVisible: (String, Boolean) -> Unit,
    onHomeSectionVisible: (String, Boolean) -> Unit,
    onStartTabMode: (String) -> Unit,
    onHomeIdleMinutes: (Int) -> Unit,
) {
    var pickingStartTab by remember { mutableStateOf(false) }
    var pickingHomeIdle by remember { mutableStateOf(false) }
    SettingsValueRow(
        title = "Вкладка после запуска",
        value = StartTabMode.label(settings.startTabMode),
        description = "Какая вкладка открывается при запуске приложения",
        onClick = { pickingStartTab = true },
    )
    SettingsValueRow(
        title = "Время до вкладки «Главное»",
        value = HomeIdle.label(settings.homeIdleMinutes),
        description = "Если приложение было закрыто не меньше этого времени, открывается «Главное»",
        enabled = StartTabMode.normalize(settings.startTabMode) != StartTabMode.HOME,
        indent = true,
        unavailableReason = "выбрано «Всегда «Главное»»",
        onClick = { pickingHomeIdle = true },
    )
    SettingsTitleRow("Вкладки")
    Text("Нижние вкладки", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 8.dp))
    SettingsPerformanceHint("Вкладки")
    HiddenTabs.HIDEABLE.forEach { (route, title) ->
        SettingsSwitch(
            title = title,
            subtitle = "Показывать эту вкладку внизу",
            originKey = SettingsProfiles.HIDDEN_TABS,
            checked = HiddenTabs.visible(settings.hiddenTabs, route),
            onChecked = { onTabVisible(route, it) },
            showPerformanceImpact = false,
        )
    }
    SettingsTitleRow("Блоки вкладки «Главное»")
    SettingsPerformanceHint("Блоки вкладки «Главное»")
    HomeSections.ALL.forEach { (id, title) ->
        SettingsSwitch(
            title = title,
            subtitle = "Показывать этот блок на вкладке «Главное»",
            originKey = SettingsProfiles.HOME,
            checked = HomeSections.visible(settings.hiddenHomeSections, id),
            onChecked = { onHomeSectionVisible(id, it) },
            showPerformanceImpact = false,
        )
    }
    if (pickingStartTab) {
        SettingsChoiceDialog(
            title = "Вкладка после запуска",
            description = "Какая вкладка открывается при запуске приложения",
            options = listOf(StartTabMode.LAST, StartTabMode.HOME),
            selected = StartTabMode.normalize(settings.startTabMode),
            label = StartTabMode::label,
            onSelect = {
                onStartTabMode(it)
                pickingStartTab = false
            },
            onDismiss = { pickingStartTab = false },
        )
    }
    if (pickingHomeIdle) {
        SettingsChoiceDialog(
            title = "Время до вкладки «Главное»",
            description = "Если приложение было закрыто не меньше этого времени, открывается «Главное»",
            options = HomeIdle.OPTIONS_MINUTES,
            selected = HomeIdle.normalize(settings.homeIdleMinutes),
            label = HomeIdle::label,
            onSelect = {
                onHomeIdleMinutes(it)
                pickingHomeIdle = false
            },
            onDismiss = { pickingHomeIdle = false },
        )
    }
}

@Composable
private fun ControlsSetupTab(
    settings: AppSettings,
    onVolumeKeysSkip: (Boolean) -> Unit,
    onHapticFeedback: (Boolean) -> Unit,
    onKeepScreen: (String) -> Unit,
    onPauseOnBackground: (Boolean) -> Unit,
    onStopOnClose: (Boolean) -> Unit,
) {
    var pickingKeepScreen by remember { mutableStateOf(false) }
    SettingsSwitch(
        title = "Кнопки громкости переключают песни при выключенном экране",
        subtitle = "Пока экран включён, кнопки по-прежнему меняют громкость",
        checked = settings.volumeKeysSkipWhenScreenOff,
        onChecked = onVolumeKeysSkip,
    )
    SettingsSwitch(
        title = "Короткая вибрация",
        subtitle = "Короткий отклик при оценке, закреплении и частых действиях",
        checked = settings.hapticFeedback,
        onChecked = onHapticFeedback,
    )
    SettingsValueRow(
        title = "Не гасить экран",
        value = KeepScreenMode.label(settings.keepScreenMode),
        description = "Когда экран остаётся включённым: никогда, пока играет песня или пока открыто приложение",
        onClick = { pickingKeepScreen = true },
    )
    SettingsSwitch(
        title = "Пауза при сворачивании приложения",
        subtitle = "Если свернуть приложение, музыка ставится на паузу",
        checked = settings.pauseOnBackground,
        onChecked = onPauseOnBackground,
    )
    SettingsSwitch(
        title = "Прекращать воспроизведение при закрытии приложения",
        subtitle = "Если включено, закрытие полностью завершает приложение и освобождает плеер",
        checked = settings.stopPlaybackOnClose,
        onChecked = onStopOnClose,
    )
    if (pickingKeepScreen) {
        SettingsChoiceDialog(
            title = "Не гасить экран",
            description = "Когда экран остаётся включённым: никогда, пока играет песня или пока открыто приложение",
            options = KeepScreenMode.OPTIONS,
            selected = KeepScreenMode.normalize(settings.keepScreenMode),
            label = KeepScreenMode::label,
            onSelect = {
                onKeepScreen(it)
                pickingKeepScreen = false
            },
            onDismiss = { pickingKeepScreen = false },
        )
    }
}

@Composable
internal fun SettingsProfileChoices(
    selectedId: String,
    onSelect: (String) -> Unit,
) {
    SettingsProfiles.ALL.forEach { profile ->
        Row(
            Modifier
                .fillMaxWidth()
                .clickable { onSelect(profile.id) }
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RadioButton(
                selected = SettingsProfiles.normalize(selectedId) == profile.id,
                onClick = { onSelect(profile.id) },
            )
            Column(Modifier.weight(1f)) {
                Text(profile.title)
                Text(
                    profile.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

