package com.pasa.musicplayer.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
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
import com.pasa.musicplayer.domain.ListenSummary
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
    libraryFolderSongCounts: Map<String, Pair<Int, Int>> = emptyMap(),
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
    onSplitMiniDetails: (Boolean) -> Unit = {},
    onVolumeKeysSkip: (Boolean) -> Unit,
    onHomeIdleMinutes: (Int) -> Unit,
    onTabVisible: (String, Boolean) -> Unit,
    onCyclicTabs: (Boolean) -> Unit = {},
    onShowListRemaining: (Boolean) -> Unit,
    onShowSongDetails: (Boolean) -> Unit,
    onHapticFeedback: (Boolean) -> Unit,
    onShowSoundCoverInMini: (Boolean) -> Unit,
    onPauseOnBackground: (Boolean) -> Unit,
    onShowRemainingTime: (Boolean) -> Unit,
    onProfile: (String) -> Unit = {},
    onTimerFade: (Long) -> Unit = {},
    onAssignCreatedTag: (Boolean) -> Unit = {},
    onRecentQueueLimit: (Int) -> Unit = {},
    onConfirmShuffle: (Boolean) -> Unit = {},
    librarySummary: String = "",
    unavailableSongCount: Int = 0,
    stationsTabVisible: Boolean = true,
    onRescan: () -> Unit = {},
    onOpenUnavailable: () -> Unit = {},
    onBackup: () -> Unit = {},
    onShareBackup: () -> Unit = {},
    onRestore: () -> Unit = {},
    onMergeBackup: () -> Unit = {},
    onRestoreSettings: () -> Unit = {},
    onBackupReminder: (Boolean) -> Unit = {},
    onBackupReminderTagsCreated: (Boolean) -> Unit = {},
    onBackupReminderTagsAssigned: (Boolean) -> Unit = {},
    onBackupReminderTagsRemoved: (Boolean) -> Unit = {},
    onBackupReminderQueuesCreated: (Boolean) -> Unit = {},
    onBackupReminderQueuesDeleted: (Boolean) -> Unit = {},
    onResetDatabase: () -> Unit = {},
    onResetSettings: () -> Unit = {},
    weekStats: ListenSummary = ListenSummary(0L, emptyList(), emptyList()),
    monthStats: ListenSummary = ListenSummary(0L, emptyList(), emptyList()),
    onClearListenStats: () -> Unit = {},
    appVersion: String = "",
    onOpenChangelog: () -> Unit = {},
    onOpenLatestRelease: () -> Unit = {},
    onReplayIntro: () -> Unit = {},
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
            val pageList = rememberLazyListState()
            val guideBlocks = remember(tab.id, guideText) {
                if (tab.id == SetupTabs.GUIDE) parseMarkdown(guideText) else emptyList()
            }
            Box(Modifier.fillMaxSize()) {
            LazyColumn(
                state = pageList,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("setup-page-${tab.id}"),
                contentPadding = PaddingValues(start = 40.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
            ) {
                item(key = "intro") {
                Text(tab.description, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(8.dp))
                if (tab.id != SetupTabs.GUIDE) {
                SetupTabBody(
                    tab = tab,
                    guideText = guideText,
                    settings = settings,
                    scanning = scanning,
                    libraryFolders = libraryFolders,
                    libraryFolderSongCounts = libraryFolderSongCounts,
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
                    onSplitMiniDetails = onSplitMiniDetails,
                    onVolumeKeysSkip = onVolumeKeysSkip,
                    onHomeIdleMinutes = onHomeIdleMinutes,
                    onTabVisible = onTabVisible,
                    onCyclicTabs = onCyclicTabs,
                    onShowListRemaining = onShowListRemaining,
                    onShowSongDetails = onShowSongDetails,
                    onHapticFeedback = onHapticFeedback,
                    onShowSoundCoverInMini = onShowSoundCoverInMini,
                    onPauseOnBackground = onPauseOnBackground,
                    onShowRemainingTime = onShowRemainingTime,
                    onProfile = onProfile,
                    onTimerFade = onTimerFade,
                    onAssignCreatedTag = onAssignCreatedTag,
                    onRecentQueueLimit = onRecentQueueLimit,
                    onConfirmShuffle = onConfirmShuffle,
                    librarySummary = librarySummary,
                    unavailableSongCount = unavailableSongCount,
                    stationsTabVisible = stationsTabVisible,
                    onRescan = onRescan,
                    onOpenUnavailable = onOpenUnavailable,
                    onBackup = onBackup,
                    onShareBackup = onShareBackup,
                    onRestore = onRestore,
                    onMergeBackup = onMergeBackup,
                    onRestoreSettings = onRestoreSettings,
                    onBackupReminder = onBackupReminder,
                    onBackupReminderTagsCreated = onBackupReminderTagsCreated,
                    onBackupReminderTagsAssigned = onBackupReminderTagsAssigned,
                    onBackupReminderTagsRemoved = onBackupReminderTagsRemoved,
                    onBackupReminderQueuesCreated = onBackupReminderQueuesCreated,
                    onBackupReminderQueuesDeleted = onBackupReminderQueuesDeleted,
                    onResetDatabase = onResetDatabase,
                    onResetSettings = onResetSettings,
                    weekStats = weekStats,
                    monthStats = monthStats,
                    onClearListenStats = onClearListenStats,
                    appVersion = appVersion,
                    onOpenChangelog = onOpenChangelog,
                    onOpenLatestRelease = onOpenLatestRelease,
                    onReplayIntro = onReplayIntro,
                )
                }
                Spacer(Modifier.height(24.dp))
                }
                if (tab.id == SetupTabs.GUIDE) {
                    itemsIndexed(guideBlocks, key = { blockIndex, _ -> blockIndex }) { blockIndex, block ->
                        MarkdownBlockText(block)
                        if (blockIndex != guideBlocks.lastIndex) {
                            Spacer(Modifier.height(if (block is MarkdownBlock.Heading) 8.dp else 6.dp))
                        }
                    }
                }
            }
            PageJumpButtons(pageList)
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
    librarySummary: String = "",
    unavailableSongCount: Int = 0,
    stationsTabVisible: Boolean = true,
    weekStats: ListenSummary = ListenSummary(0L, emptyList(), emptyList()),
    monthStats: ListenSummary = ListenSummary(0L, emptyList(), emptyList()),
    appVersion: String = "",
    onOpenUnavailable: () -> Unit = {},
    onBackup: () -> Unit = {},
    onRestore: () -> Unit = {},
    onMergeBackup: () -> Unit = {},
    onRestoreSettings: () -> Unit = {},
    onOpenChangelog: () -> Unit = {},
    onOpenLatestRelease: () -> Unit = {},
    onClose: () -> Unit,
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    SetupScreen(
        guideText = guideText,
        settings = settings,
        scanning = viewModel.scanUi.collectAsStateWithLifecycle().value.scanning,
        libraryFolders = state.libraryFolders,
        libraryFolderSongCounts = state.libraryFolderSongCounts,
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
        onSplitMiniDetails = app.settings::setSplitMiniPlayerDetails,
        onVolumeKeysSkip = app.settings::setVolumeKeysSkipWhenScreenOff,
        onHomeIdleMinutes = app.settings::setHomeIdleMinutes,
        onTabVisible = app.settings::setTabVisible,
        onCyclicTabs = app.settings::setCyclicBottomTabs,
        onShowListRemaining = app.settings::setShowListRemainingTime,
        onShowSongDetails = app.settings::setShowSongDetails,
        onHapticFeedback = app.settings::setHapticFeedback,
        onShowSoundCoverInMini = app.settings::setShowSoundCoverInMiniPlayer,
        onPauseOnBackground = app.settings::setPauseOnBackground,
        onShowRemainingTime = viewModel::setShowRemainingTime,
        onProfile = viewModel::setSettingsProfile,
        onTimerFade = app.settings::setTimerFadeMs,
        onAssignCreatedTag = app.settings::setAssignCreatedTagToOpenSong,
        onRecentQueueLimit = viewModel::setRecentQueueLimit,
        onConfirmShuffle = app.settings::setConfirmQueueShuffle,
        librarySummary = librarySummary,
        unavailableSongCount = unavailableSongCount,
        stationsTabVisible = stationsTabVisible,
        onRescan = viewModel::rescan,
        onOpenUnavailable = onOpenUnavailable,
        onBackup = onBackup,
        onShareBackup = viewModel::shareBackup,
        onRestore = onRestore,
        onMergeBackup = onMergeBackup,
        onRestoreSettings = onRestoreSettings,
        onBackupReminder = app.settings::setBackupReminderEnabled,
        onBackupReminderTagsCreated = app.settings::setBackupReminderTagsCreated,
        onBackupReminderTagsAssigned = app.settings::setBackupReminderTagsAssigned,
        onBackupReminderTagsRemoved = app.settings::setBackupReminderTagsRemoved,
        onBackupReminderQueuesCreated = app.settings::setBackupReminderQueuesCreated,
        onBackupReminderQueuesDeleted = app.settings::setBackupReminderQueuesDeleted,
        onResetDatabase = viewModel::resetDatabase,
        onResetSettings = viewModel::resetSettingsTab,
        weekStats = weekStats,
        monthStats = monthStats,
        onClearListenStats = app.settings::clearListenStats,
        appVersion = appVersion,
        onOpenChangelog = onOpenChangelog,
        onOpenLatestRelease = onOpenLatestRelease,
        onReplayIntro = app.settings::replayIntro,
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
    libraryFolderSongCounts: Map<String, Pair<Int, Int>> = emptyMap(),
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
    onSplitMiniDetails: (Boolean) -> Unit,
    onVolumeKeysSkip: (Boolean) -> Unit,
    onHomeIdleMinutes: (Int) -> Unit,
    onTabVisible: (String, Boolean) -> Unit,
    onCyclicTabs: (Boolean) -> Unit,
    onShowListRemaining: (Boolean) -> Unit,
    onShowSongDetails: (Boolean) -> Unit,
    onHapticFeedback: (Boolean) -> Unit,
    onShowSoundCoverInMini: (Boolean) -> Unit,
    onPauseOnBackground: (Boolean) -> Unit,
    onShowRemainingTime: (Boolean) -> Unit,
    onProfile: (String) -> Unit,
    onTimerFade: (Long) -> Unit,
    onAssignCreatedTag: (Boolean) -> Unit,
    onRecentQueueLimit: (Int) -> Unit,
    onConfirmShuffle: (Boolean) -> Unit,
    librarySummary: String,
    unavailableSongCount: Int,
    stationsTabVisible: Boolean,
    onRescan: () -> Unit,
    onOpenUnavailable: () -> Unit,
    onBackup: () -> Unit,
    onShareBackup: () -> Unit,
    onRestore: () -> Unit,
    onMergeBackup: () -> Unit,
    onRestoreSettings: () -> Unit,
    onBackupReminder: (Boolean) -> Unit,
    onBackupReminderTagsCreated: (Boolean) -> Unit,
    onBackupReminderTagsAssigned: (Boolean) -> Unit,
    onBackupReminderTagsRemoved: (Boolean) -> Unit,
    onBackupReminderQueuesCreated: (Boolean) -> Unit,
    onBackupReminderQueuesDeleted: (Boolean) -> Unit,
    onResetDatabase: () -> Unit,
    onResetSettings: () -> Unit,
    weekStats: ListenSummary,
    monthStats: ListenSummary,
    onClearListenStats: () -> Unit,
    appVersion: String,
    onOpenChangelog: () -> Unit,
    onOpenLatestRelease: () -> Unit,
    onReplayIntro: () -> Unit,
) {
    when (tab.id) {
        SetupTabs.GUIDE -> {
            if (guideText.isBlank()) {
                Text("Руководство пока недоступно.", style = MaterialTheme.typography.bodyLarge)
            } else {
                MarkdownText(guideText)
            }
        }
        SetupTabs.PROFILE -> {
            SettingsProfileChoices(selectedId = settings.settingsProfileId, onSelect = onProfile)
            SettingsResetButton(onResetSettings)
        }
        SetupTabs.SOUND -> SoundSettingsItems(
            settings = settings,
            onSkipSilence = onSkipSilence,
            onNormalizeVolume = onNormalizeVolume,
            onOpenEqualizer = onOpenEqualizer,
            onSongGap = onSongGap,
            onSongFadeIn = onSongFadeIn,
            onSongFade = onSongFade,
            onCrossfade = onCrossfade,
            onCrossfadeMs = onCrossfadeMs,
            onTimerFade = onTimerFade,
        )
        SetupTabs.HEADPHONES -> HeadphonesSettingsItems(
            settings = settings,
            onPauseWired = onPauseWired,
            onPauseBluetooth = onPauseBluetooth,
            onResumeReconnect = onResumeReconnect,
            onAudioFocusMode = onAudioFocusMode,
            onPlayOnBluetooth = onPlayOnBluetooth,
        )
        SetupTabs.PLAYER -> PlayerSettingsItems(
            settings = settings,
            onResumeOnStart = onResumeOnStart,
            onPlayerPreviousRestart = onPlayerPreviousRestart,
            onMiniPreviousRestart = onMiniPreviousRestart,
            onGenerateSoundCover = onGenerateSoundCover,
            onShowMiniCover = onShowMiniCover,
            onShowSoundCoverInMini = onShowSoundCoverInMini,
            onShowMiniRemaining = onShowMiniRemaining,
            onShowMiniNext = onShowMiniNext,
            onSplitMiniDetails = onSplitMiniDetails,
            onMiniHighlight = onMiniHighlight,
            onShowRemainingTime = onShowRemainingTime,
            onRecentQueueLimit = onRecentQueueLimit,
            onRecentMinListen = onRecentMinListen,
            onConfirmShuffle = onConfirmShuffle,
        )
        SetupTabs.LISTS -> ListsSettingsItems(
            settings = settings,
            onShowTags = onShowTags,
            onShowRating = onShowRating,
            onShowDurationTags = onShowDurationTags,
            onShowAlbum = onShowAlbum,
            onShowAlbumOther = onShowAlbumOther,
            onCoverSize = onCoverSize,
            onCompact = onCompact,
            onListFontSize = onListFontSize,
            onShowListRemaining = onShowListRemaining,
            onShowSongPath = onShowSongPath,
            onShowSongDetails = onShowSongDetails,
            onAssignCreatedTag = onAssignCreatedTag,
        )
        SetupTabs.THEME -> ThemeSettingsItems(
            settings = settings,
            onTheme = onTheme,
            onGuessArtist = onGuessArtist,
            onShowOriginalTitles = onShowOriginalTitles,
            onMarqueeEnabled = onMarqueeEnabled,
            onMarqueeSpeed = onMarqueeSpeed,
        )
        SetupTabs.TABS -> TabsSettingsItems(
            settings = settings,
            onStartTabMode = onStartTabMode,
            onHomeIdleMinutes = onHomeIdleMinutes,
            onTabVisible = onTabVisible,
            onHomeSectionVisible = onHomeSectionVisible,
            separateSwitches = true,
            onCyclicTabs = onCyclicTabs,
        )
        SetupTabs.LIBRARY -> LibrarySettingsItems(
            settings = settings,
            scanning = scanning,
            libraryFolders = libraryFolders,
            libraryFolderSongCounts = libraryFolderSongCounts,
            librarySummary = librarySummary,
            unavailableSongCount = unavailableSongCount,
            stationsTabVisible = stationsTabVisible,
            onScanOnStart = onScanOnStart,
            onRescan = onRescan,
            onToggleLibraryFolder = onToggleLibraryFolder,
            onMinLibraryDuration = onMinLibraryDuration,
            onShowUnavailable = onShowUnavailable,
            onOpenUnavailable = onOpenUnavailable,
        )
        SetupTabs.CONTROLS -> ControlsSettingsItems(
            settings = settings,
            onKeepScreen = onKeepScreen,
            onPauseOnBackground = onPauseOnBackground,
            onStopOnClose = onStopOnClose,
            onVolumeKeysSkip = onVolumeKeysSkip,
            onHapticFeedback = onHapticFeedback,
        )
        SetupTabs.BACKUP -> BackupSettingsItems(
            settings = settings,
            onBackup = onBackup,
            onShareBackup = onShareBackup,
            onRestore = onRestore,
            onMergeBackup = onMergeBackup,
            onRestoreSettings = onRestoreSettings,
            onBackupReminder = onBackupReminder,
            onBackupReminderTagsCreated = onBackupReminderTagsCreated,
            onBackupReminderTagsAssigned = onBackupReminderTagsAssigned,
            onBackupReminderTagsRemoved = onBackupReminderTagsRemoved,
            onBackupReminderQueuesCreated = onBackupReminderQueuesCreated,
            onBackupReminderQueuesDeleted = onBackupReminderQueuesDeleted,
            onResetDatabase = onResetDatabase,
        )
        SetupTabs.STATS -> StatsSettingsItems(
            settings = settings,
            weekStats = weekStats,
            monthStats = monthStats,
            onClearListenStats = onClearListenStats,
        )
        SetupTabs.ABOUT -> AboutSettingsItems(
            settings = settings,
            appVersion = appVersion,
            includeGuideAndRepository = false,
            onOpenChangelog = onOpenChangelog,
            onOpenLatestRelease = onOpenLatestRelease,
            onReplayIntro = onReplayIntro,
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

