package com.pasa.musicplayer.ui

import android.Manifest
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Forward5
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.Replay5
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Update
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.material3.LocalContentColor
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlin.math.abs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import androidx.media3.common.Player
import androidx.navigation.NavOptionsBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.pasa.musicplayer.MainActivity
import com.pasa.musicplayer.PasaMusicApp
import com.pasa.musicplayer.data.AppDocs
import com.pasa.musicplayer.data.AppSettings
import com.pasa.musicplayer.data.SettingsProfiles
import com.pasa.musicplayer.data.ListArtwork
import com.pasa.musicplayer.data.SongSoundCover
import com.pasa.musicplayer.domain.BackupReminder
import com.pasa.musicplayer.domain.ChangelogRules
import com.pasa.musicplayer.domain.ChangelogText
import com.pasa.musicplayer.domain.IntroRules
import com.pasa.musicplayer.domain.DurationTags
import com.pasa.musicplayer.domain.FolderSortKey
import com.pasa.musicplayer.domain.ListenStats
import com.pasa.musicplayer.domain.ListenSummary
import com.pasa.musicplayer.domain.ListCoverSize
import com.pasa.musicplayer.domain.AudioFocusMode
import com.pasa.musicplayer.domain.Folders
import com.pasa.musicplayer.domain.HiddenTabs
import com.pasa.musicplayer.domain.HomeFeed
import com.pasa.musicplayer.domain.HomeIdle
import com.pasa.musicplayer.domain.HomeSections
import com.pasa.musicplayer.data.UiIdle
import com.pasa.musicplayer.domain.HomeTab
import com.pasa.musicplayer.domain.LibraryMinDuration
import com.pasa.musicplayer.domain.SongDetails
import com.pasa.musicplayer.domain.TimerSignalVolume
import com.pasa.musicplayer.domain.KeepScreenMode
import com.pasa.musicplayer.domain.ListFontSize
import com.pasa.musicplayer.domain.MarqueeSpeed
import com.pasa.musicplayer.domain.PreviousRestart
import com.pasa.musicplayer.domain.StartTabMode
import com.pasa.musicplayer.domain.PinOrder
import com.pasa.musicplayer.domain.MusicLibrary
import com.pasa.musicplayer.ui.theme.AppThemes
import com.pasa.musicplayer.domain.PlaybackKind
import com.pasa.musicplayer.domain.PlaybackSpeeds
import com.pasa.musicplayer.domain.SettingsPerformance
import com.pasa.musicplayer.domain.SongGap
import com.pasa.musicplayer.domain.SongLists
import com.pasa.musicplayer.domain.displaySongs
import com.pasa.musicplayer.domain.SkipAvailability
import com.pasa.musicplayer.domain.SleepTimer
import com.pasa.musicplayer.domain.TimerSignal
import com.pasa.musicplayer.domain.PlaybackQueue
import com.pasa.musicplayer.domain.QueueSetOp
import com.pasa.musicplayer.domain.FilterPanelGroups
import com.pasa.musicplayer.domain.RatingTags
import com.pasa.musicplayer.domain.RecentListen
import com.pasa.musicplayer.domain.RecentQueueLimit
import com.pasa.musicplayer.domain.PlaylistOrder
import com.pasa.musicplayer.domain.PlaylistSort
import com.pasa.musicplayer.domain.SearchFilterUi
import com.pasa.musicplayer.domain.SongIndex
import com.pasa.musicplayer.domain.Song
import com.pasa.musicplayer.domain.SongFilter
import com.pasa.musicplayer.domain.SongFilters
import com.pasa.musicplayer.domain.SongSortKey
import com.pasa.musicplayer.domain.SongStartFade
import com.pasa.musicplayer.domain.Station
import com.pasa.musicplayer.domain.Tag
import com.pasa.musicplayer.domain.TagPins
import com.pasa.musicplayer.domain.TagSortKey

internal val LocalAppSettings = compositionLocalOf { AppSettings() }
internal val LocalRestoreSetting = compositionLocalOf<(String) -> Unit> { {} }
private val LocalUnavailableSongs = compositionLocalOf { emptySet<Long>() }
private val LocalListScrolling = compositionLocalOf { false }

private object AppHaptic {
    var fire: () -> Unit = {}
}

private fun performAppHaptic() = AppHaptic.fire()

private fun hiddenTabRoute(route: String, hidden: Set<String>): Boolean = when {
    route == Tab.Stations.route || route.startsWith("station/") -> !HiddenTabs.visible(hidden, Tab.Stations.route)
    route == Tab.Tags.route || route.startsWith("tag/") -> !HiddenTabs.visible(hidden, Tab.Tags.route)
    route == Tab.Artists.route || route.startsWith("artist/") -> !HiddenTabs.visible(hidden, Tab.Artists.route)
    route == Tab.Albums.route || route.startsWith("album/") -> !HiddenTabs.visible(hidden, Tab.Albums.route)
    route == Tab.Folders.route -> !HiddenTabs.visible(hidden, Tab.Folders.route)
    else -> false
}

internal enum class Tab(val route: String, val label: String) {
    Home(HomeTab.ROUTE, "Главное"),
    Library("library", "Песни"),
    Queues("queues", "Очереди"),
    Stations("stations", "Станции"),
    Tags("tags", "Теги"),
    Artists("artists", "Исполнители"),
    Albums("albums", "Альбомы"),
    Folders("folders", "Папки"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PasaMusicRoot(viewModel: PlayerViewModel = viewModel()) {
    val state by viewModel.libraryUi.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val hapticView = LocalView.current
    val app = context.applicationContext as PasaMusicApp
    val settings by app.settings.settings.collectAsStateWithLifecycle()
    SideEffect {
        val hapticOn = settings.hapticFeedback
        AppHaptic.fire = {
            if (hapticOn) {
                hapticView.performHapticFeedback(android.view.HapticFeedbackConstants.CONTEXT_CLICK)
            }
        }
    }
    val listenRecords by app.settings.listenRecords.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val startTab = remember {
        HomeTab.startRoute(
            lastTab = settings.lastTab,
            lastLeftAtMs = settings.lastLeftAtMs,
            nowMs = System.currentTimeMillis(),
            knownRoutes = Tab.entries.map { it.route }
                .filter { com.pasa.musicplayer.domain.HiddenTabs.visible(settings.hiddenTabs, it) }
                .toSet(),
            fallback = Tab.Library.route,
            startTabMode = settings.startTabMode,
            idleMs = com.pasa.musicplayer.domain.HomeIdle.idleMs(settings.homeIdleMinutes),
        )
    }
    val navController = rememberNavController()
    fun openVisibleRoute(route: String, builder: (NavOptionsBuilder.() -> Unit)? = null) {
        if (hiddenTabRoute(route, settings.hiddenTabs)) return
        if (builder == null) {
            navController.navigate(route)
        } else {
            navController.navigate(route, builder)
        }
    }
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: startTab
    val onSettings = currentRoute == "settings"
    val onGuide = currentRoute == "guide"
    val packageInfo = remember {
        runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0)
        }.getOrNull()
    }
    val appVersion = packageInfo?.versionName.orEmpty()
    val firstInstall = packageInfo != null &&
        ChangelogRules.isFirstInstall(packageInfo.firstInstallTime, packageInfo.lastUpdateTime)
    val changelogText = remember(appVersion) {
        ChangelogText.untilVersion(AppDocs.changelog(context), appVersion)
    }
    val guideText = remember { AppDocs.guide(context) }
    val introText = remember { AppDocs.intro(context) }
    val backupReminderText = remember { AppDocs.backupReminder(context) }
    val skipBackupReminderThisLaunch = remember {
        ChangelogRules.shouldShow(
            changelogText = changelogText,
            currentVersion = appVersion,
            lastSeenVersion = settings.lastSeenVersion,
            firstInstall = firstInstall,
        )
    }
    LaunchedEffect(introText, settings.introSeen, settings.seenIntroText) {
        app.settings.rememberIntroTextIfAlreadySeen(introText)
    }
    LaunchedEffect(appVersion, settings.lastSeenVersion, firstInstall) {
        app.settings.rememberVersionIfFirstInstall(appVersion, firstInstall)
    }
    var changelogFromSettings by remember { mutableStateOf(false) }
    val showUpdatedChangelog = ChangelogRules.shouldShow(
        changelogText = changelogText,
        currentVersion = appVersion,
        lastSeenVersion = settings.lastSeenVersion,
        firstInstall = firstInstall,
    )
    var nestedTitle by remember { mutableStateOf<String?>(null) }
    val screenTitle = when {
        onSettings -> "Настройки"
        onGuide -> "Руководство"
        currentRoute == Tab.Home.route -> "Главное"
        currentRoute == Tab.Library.route -> "Pasa Music"
        currentRoute == Tab.Tags.route -> "Теги"
        currentRoute == Tab.Artists.route -> "Исполнители"
        currentRoute == Tab.Albums.route -> "Альбомы"
        currentRoute.startsWith("tag/") -> {
            val id = backStack?.arguments?.getLong("id")
            state.tags.firstOrNull { it.id == id }?.name ?: "Тег"
        }
        currentRoute.startsWith("queue/") -> {
            val id = backStack?.arguments?.getInt("id")
            state.queues.firstOrNull { it.id == id }?.name ?: "Очередь"
        }
        currentRoute.startsWith("station/") -> {
            val id = backStack?.arguments?.getLong("id")
            state.stations.firstOrNull { it.id == id }?.name ?: "Станция"
        }
        currentRoute == Tab.Queues.route -> "Очереди"
        currentRoute == Tab.Stations.route -> "Станции"
        currentRoute == Tab.Folders.route -> nestedTitle ?: "Папки"
        currentRoute.startsWith("artist/") -> {
            Uri.decode(backStack?.arguments?.getString("name").orEmpty()).ifBlank { "Исполнитель" }
        }
        currentRoute.startsWith("album/") -> {
            Uri.decode(backStack?.arguments?.getString("name").orEmpty()).ifBlank { "Альбом" }
        }
        else -> "Pasa Music"
    }
    val titleRename = when {
        onSettings || onGuide -> null
        currentRoute.startsWith("tag/") -> {
            val id = backStack?.arguments?.getLong("id")
            val tag = state.tags.firstOrNull { it.id == id }
            if (tag != null && !tag.isSystem) TitleRename.TagName(tag.id) else null
        }
        currentRoute.startsWith("queue/") -> {
            val id = backStack?.arguments?.getInt("id")
            val queue = state.queues.firstOrNull { it.id == id }
            if (queue != null && !queue.isSearchQueue && !queue.isRecentQueue) {
                TitleRename.QueueName(queue.id)
            } else {
                null
            }
        }
        currentRoute.startsWith("station/") -> {
            val id = backStack?.arguments?.getLong("id")
            val station = state.stations.firstOrNull { it.id == id }
            if (station != null && !station.isSystem) TitleRename.StationName(station.id) else null
        }
        else -> null
    }
    var titleEditing by remember { mutableStateOf(false) }
    var titleDraft by remember { mutableStateOf("") }
    LaunchedEffect(currentRoute, screenTitle, titleRename) {
        titleEditing = false
    }
    BackHandler(enabled = titleEditing) {
        titleEditing = false
    }
    fun commitTitleRename() {
        if (!titleEditing) return
        titleEditing = false
        val target = titleRename ?: return
        if (titleDraft.trim() == screenTitle) return
        when (target) {
            is TitleRename.TagName -> viewModel.renameTag(target.id, titleDraft)
            is TitleRename.QueueName -> viewModel.renameQueue(target.id, titleDraft)
            is TitleRename.StationName -> viewModel.renameStation(target.id, titleDraft)
        }
    }

    var screenHoldUntilMs by remember { mutableLongStateOf(0L) }
    var wasPlayingForScreen by remember { mutableStateOf(false) }
    LaunchedEffect(settings.keepScreenMode, state.isPlaying) {
        val activity = context as? MainActivity
        val stoppedAfterPlay = wasPlayingForScreen && !state.isPlaying
        wasPlayingForScreen = state.isPlaying
        if (
            KeepScreenMode.normalize(settings.keepScreenMode) == KeepScreenMode.WHILE_PLAYING &&
            stoppedAfterPlay
        ) {
            screenHoldUntilMs = System.currentTimeMillis() + KeepScreenMode.AFTER_STOP_MS
            while (System.currentTimeMillis() < screenHoldUntilMs) {
                activity?.setKeepScreenOn(true)
                delay(500)
            }
        } else {
            screenHoldUntilMs = 0L
        }
        activity?.setKeepScreenOn(
            KeepScreenMode.shouldKeep(
                mode = settings.keepScreenMode,
                playing = state.isPlaying,
                nowMs = System.currentTimeMillis(),
                holdUntilMs = screenHoldUntilMs,
            ),
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { grants ->
        val audioGranted = if (Build.VERSION.SDK_INT >= 33) {
            grants[Manifest.permission.READ_MEDIA_AUDIO] == true
        } else {
            grants[Manifest.permission.READ_EXTERNAL_STORAGE] == true
        }
        viewModel.onPermissionResult(audioGranted)
    }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(audioPermissions())
    }

    var songForActions by remember { mutableStateOf<Song?>(null) }
    var songForTags by remember { mutableStateOf<Song?>(null) }
    var songForQueue by remember { mutableStateOf<Song?>(null) }
    var playerExpanded by remember { mutableStateOf(false) }
    var tabRefreshEpoch by remember { mutableIntStateOf(0) }
    fun refreshCurrentTabPage() {
        tabRefreshEpoch++
    }

    LaunchedEffect(currentRoute) {
        val tab = Tab.entries.firstOrNull { entry ->
            currentRoute == entry.route ||
                (entry == Tab.Tags && currentRoute.startsWith("tag/")) ||
                (entry == Tab.Artists && currentRoute.startsWith("artist/")) ||
                (entry == Tab.Albums && currentRoute.startsWith("album/")) ||
                (entry == Tab.Queues && currentRoute.startsWith("queue/")) ||
                (entry == Tab.Stations && currentRoute.startsWith("station/"))
        }
        if (tab != null) app.settings.setLastTab(tab.route)
    }
    LaunchedEffect(currentRoute, settings.hiddenTabs) {
        if (hiddenTabRoute(currentRoute, settings.hiddenTabs)) {
            navController.navigate(Tab.Library.route) {
                popUpTo(startTab) { saveState = false }
                launchSingleTop = true
                restoreState = false
            }
        }
    }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) viewModel.onAppVisible()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(state.message, state.queueUndo, state.queueShuffleUndo, state.tagUndo, state.listEnded, playerExpanded) {
        if (playerExpanded) return@LaunchedEffect
        val undo = state.queueUndo.isNotEmpty()
        val shuffleUndo = state.queueShuffleUndo != null
        val tagUndo = state.tagUndo != null && !undo && !shuffleUndo
        val ended = state.listEnded
        val message = state.message ?: if (tagUndo) "Теги изменены" else return@LaunchedEffect
        val result = snackbar.showSnackbar(
            message = message,
            actionLabel = when {
                undo || shuffleUndo || tagUndo -> "Вернуть"
                ended -> "Сначала"
                else -> null
            },
            duration = if (undo || shuffleUndo || tagUndo || ended) SnackbarDuration.Long else SnackbarDuration.Short,
        )
        when {
            result == SnackbarResult.ActionPerformed && undo -> viewModel.undoQueueRemoval()
            result == SnackbarResult.ActionPerformed && shuffleUndo -> viewModel.undoQueueShuffle()
            result == SnackbarResult.ActionPerformed && tagUndo -> viewModel.undoTagChange()
            result == SnackbarResult.ActionPerformed && ended -> viewModel.restartEndedList()
            undo -> viewModel.discardQueueUndo()
            shuffleUndo -> viewModel.discardQueueShuffleUndo()
            tagUndo -> viewModel.discardTagUndo()
            ended -> {
                viewModel.discardListEnded()
                viewModel.consumeMessage()
            }
            else -> viewModel.consumeMessage()
        }
    }
    var exportSongs by remember { mutableStateOf<List<Song>?>(null) }
    var songsToTag by remember { mutableStateOf<List<Song>?>(null) }
    var songsToUntag by remember { mutableStateOf<List<Song>?>(null) }
    var creatingStation by remember { mutableStateOf(false) }
    var sortingSearch by remember { mutableStateOf(false) }
    var exportQueueToDiskId by remember { mutableStateOf<Int?>(null) }
    var exportStationToDiskId by remember { mutableStateOf<Long?>(null) }
    var exportSearchToDisk by remember { mutableStateOf(false) }
    var creatingStationFromTag by remember { mutableStateOf<Tag?>(null) }
    var creatingStationFromAlbum by remember { mutableStateOf<String?>(null) }
    val showIntro = IntroRules.shouldShow(introText, settings.seenIntroText, settings.introSeen) &&
        !state.loading &&
        !showUpdatedChangelog &&
        !changelogFromSettings
    val showSetup = !settings.setupSeen &&
        !state.loading &&
        !showUpdatedChangelog &&
        !changelogFromSettings &&
        !showIntro
    val showBackupReminder = BackupReminder.shouldShow(
        pending = settings.backupReminderPending,
        enabled = settings.backupReminderEnabled,
        updateLaunch = skipBackupReminderThisLaunch,
        blockedByOtherMessage = state.loading || showUpdatedChangelog || changelogFromSettings || showIntro || showSetup,
    )
    var assigningTag by remember { mutableStateOf<Tag?>(null) }
    val treeLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree(),
    ) { uri: Uri? ->
        if (uri != null) {
            exportQueueToDiskId?.let { viewModel.exportQueueToDisk(it, uri) }
            exportStationToDiskId?.let { viewModel.exportStationToDisk(it, uri) }
            if (exportSearchToDisk) viewModel.exportSearchToDisk(uri)
        }
        exportQueueToDiskId = null
        exportStationToDiskId = null
        exportSearchToDisk = false
    }
    val backupSaveLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json"),
    ) { uri: Uri? ->
        if (uri != null) viewModel.exportBackup(uri)
    }
    val backupOpenLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        if (uri != null) viewModel.importBackup(uri)
    }
    val backupMergeLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        if (uri != null) viewModel.mergeBackup(uri)
    }
    val backupSettingsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        if (uri != null) viewModel.restoreSettingsBackup(uri)
    }

    fun openSong(songs: List<Song>, song: Song) {
        if (state.currentSong?.id == song.id) {
            playerExpanded = true
        } else {
            viewModel.playSongs(songs, song.id)
        }
    }

    CompositionLocalProvider(
        LocalAppSettings provides settings,
        LocalRestoreSetting provides app.settings::restoreSetting,
    ) {
    UnavailableSongsProvider(viewModel) {
    val unavailableIds = LocalUnavailableSongs.current
    Box(
        Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    UiIdle.touch()
                }
            },
    ) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbar) },
            topBar = {
                TopAppBar(
                    title = {
                        EditableScreenTitle(
                            title = screenTitle,
                            editable = titleRename != null,
                            editing = titleEditing,
                            draft = titleDraft,
                            onStartEditing = {
                                titleDraft = screenTitle
                                titleEditing = true
                            },
                            onDraftChange = { titleDraft = it },
                            onCommit = { commitTitleRename() },
                        )
                    },
                    navigationIcon = {
                        if (onSettings || onGuide) {
                            IconButton(onClick = { navController.popBackStack() }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                            }
                        }
                    },
                    actions = {
                        TopBarActions(
                            onOpenGuide = { navController.navigate("guide") { launchSingleTop = true } },
                            onOpenSettings = { navController.navigate("settings") { launchSingleTop = true } },
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                    ),
                )
            },
            bottomBar = {
                Column {
                    MiniPlayer(
                        state = state,
                        viewModel = viewModel,
                        onExpand = { playerExpanded = true },
                    )
                    CyclicTabBar(
                        currentRoute = currentRoute,
                        onSelect = { tab ->
                            playerExpanded = false
                            songForActions = null
                            songForTags = null
                            songForQueue = null
                            exportSongs = null
                            songsToTag = null
                            assigningTag = null
                            creatingStation = false
                            creatingStationFromAlbum = null
                            sortingSearch = false
                            refreshCurrentTabPage()
                            navController.navigate(tab.route) {
                                popUpTo(startTab) { saveState = false }
                                launchSingleTop = true
                                restoreState = false
                            }
                        },
                    )
                }
            },
        ) { padding ->
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(padding),
            ) {
            NavHost(
                navController = navController,
                startDestination = startTab,
                modifier = Modifier.fillMaxSize(),
            ) {
                composable(Tab.Home.route) {
                    key(tabRefreshEpoch) {
                    val homeScan by viewModel.scanUi.collectAsStateWithLifecycle()
                    HomeScreen(
                        state = state,
                        scanProgress = viewModel.scanProgress,
                        scanning = homeScan.scanning,
                        loadingStatus = homeScan.loadingStatus,
                        settings = settings,
                        weekStats = remember(listenRecords, state.songTags) {
                            listenSummary(listenRecords, state.songTags, week = true)
                        },
                        monthStats = remember(listenRecords, state.songTags) {
                            listenSummary(listenRecords, state.songTags, week = false)
                        },
                        onRefreshPage = { refreshCurrentTabPage() },
                        onOpenLast = {
                            if (state.currentSong != null) {
                                playerExpanded = true
                            }
                        },
                        onToggleLast = {
                            if (state.currentSong != null) {
                                performAppHaptic()
                                viewModel.togglePlayPause()
                            }
                        },
                        onPlayRecent = { song ->
                            val recent = state.queues.firstOrNull { it.isRecentQueue }
                            val songsById = state.songs.associateBy { it.id }
                            val songs = recent?.songIds.orEmpty().mapNotNull { id -> songsById[id] }
                            if (songs.isNotEmpty()) viewModel.playSongs(songs, song.id)
                        },
                        onOpenStation = { station ->
                            viewModel.playStation(station.id)
                            openVisibleRoute("station/${station.id}")
                        },
                        onPlayAdded = { song, songs ->
                            viewModel.playSongs(songs, song.id)
                        },
                        onPlaySongs = { songs, song ->
                            if (songs.isNotEmpty()) viewModel.playSongs(songs, song.id)
                        },
                        onShuffleAll = { viewModel.shuffleAllLibrary() },
                        onRandomSong = { viewModel.playRandomSong() },
                        onOpenQueue = { queue ->
                            viewModel.playQueue(queue.id)
                            navController.navigate("queue/${queue.id}")
                        },
                        onOpenTag = { tag ->
                            openVisibleRoute("tag/${tag.id}")
                        },
                        onOpenSearch = {
                            navController.navigate(Tab.Library.route) {
                                popUpTo(startTab) { saveState = false }
                                launchSingleTop = true
                                restoreState = false
                            }
                        },
                        onOpenUnavailable = {
                            val station = state.stations.firstOrNull {
                                it.systemKind == MusicLibrary.SYSTEM_STATION_UNAVAILABLE
                            }
                            if (station != null) openVisibleRoute("station/${station.id}")
                        },
                        onOpenAlbum = { album ->
                            openVisibleRoute("album/${Uri.encode(album)}")
                        },
                        onOpenArtist = { artist ->
                            openVisibleRoute("artist/${Uri.encode(artist)}")
                        },
                        onRestartTimer = { viewModel.restartSleepTimer() },
                        onRequestPermission = { permissionLauncher.launch(audioPermissions()) },
                        onCloseApp = {
                            viewModel.shutdownForClose()
                            (context as? MainActivity)?.closeAppFully()
                        },
                    )
                    }
                }
                composable(Tab.Library.route) {
                    key(tabRefreshEpoch) {
                    LibraryScreen(
                        state = state,
                        viewModel = viewModel,
                        onRefreshPage = { refreshCurrentTabPage() },
                        onSongClick = { song ->
                            openSong(
                                displaySongs(
                                    state.visibleSongs,
                                    settings.showUnavailableSongs,
                                    unavailableIds,
                                ),
                                song,
                            )
                        },
                        onSongMenu = { songForActions = it },
                        onExport = {
                            exportSongs = displaySongs(
                                state.visibleSongs,
                                settings.showUnavailableSongs,
                                unavailableIds,
                            )
                        },
                        onCreateStation = { creatingStation = true },
                        onSort = { sortingSearch = true },
                        onTagSongs = {
                            songsToTag = displaySongs(
                                state.visibleSongs,
                                settings.showUnavailableSongs,
                                unavailableIds,
                            )
                        },
                        onUntagSongs = {
                            songsToUntag = displaySongs(
                                state.visibleSongs,
                                settings.showUnavailableSongs,
                                unavailableIds,
                            )
                        },
                        onExportToDisk = {
                            exportSearchToDisk = true
                            treeLauncher.launch(null)
                        },
                        onRequestPermission = { permissionLauncher.launch(audioPermissions()) },
                    )
                    }
                }
                composable(Tab.Tags.route) {
                    key(tabRefreshEpoch) {
                    TagsScreen(
                        state = state,
                        viewModel = viewModel,
                        onOpen = { openVisibleRoute("tag/${it.id}") },
                        onRefreshPage = { refreshCurrentTabPage() },
                    )
                    }
                }
                composable(Tab.Artists.route) {
                    ArtistsScreen(
                        state = state,
                        onOpen = { artist ->
                            openVisibleRoute("artist/${Uri.encode(artist)}")
                        },
                    )
                }
                composable(Tab.Albums.route) {
                    AlbumsScreen(
                        state = state,
                        onOpen = { album ->
                            openVisibleRoute("album/${Uri.encode(album)}")
                        },
                    )
                }
                composable(
                    route = "tag/{id}",
                    arguments = listOf(navArgument("id") { type = NavType.LongType }),
                ) { entry ->
                    val id = entry.arguments?.getLong("id") ?: return@composable
                    TagDetailScreen(
                        tagId = id,
                        state = state,
                        viewModel = viewModel,
                        onSongClick = { songs, song -> openSong(songs, song) },
                        onSongMenu = { songForActions = it },
                        onExport = { exportSongs = it },
                        onTagSongs = { songsToTag = it },
                        onUntagSongs = { songsToUntag = it },
                        onCreateStation = { creatingStationFromTag = it },
                        onAssignSongs = {
                            assigningTag = state.tags.firstOrNull { it.id == id }
                        },
                    )
                }
                composable(Tab.Queues.route) {
                    key(tabRefreshEpoch) {
                    QueuesScreen(
                        state = state,
                        viewModel = viewModel,
                        onOpenQueue = { navController.navigate("queue/${it.id}") },
                        onRefreshPage = { refreshCurrentTabPage() },
                    )
                    }
                }
                composable(Tab.Stations.route) {
                    key(tabRefreshEpoch) {
                    StationsScreen(
                        state = state,
                        viewModel = viewModel,
                        onOpenStation = { station ->
                            viewModel.openStation(station.id)
                            openVisibleRoute("station/${station.id}")
                        },
                        onRefreshPage = { refreshCurrentTabPage() },
                    )
                    }
                }
                composable(
                    route = "queue/{id}",
                    arguments = listOf(navArgument("id") { type = NavType.IntType }),
                ) { entry ->
                    val id = entry.arguments?.getInt("id") ?: return@composable
                    QueueDetailScreen(
                        queueId = id,
                        state = state,
                        viewModel = viewModel,
                        onSongClick = { song ->
                            if (state.currentSong?.id == song.id &&
                                state.playbackKind == PlaybackKind.QUEUE &&
                                state.activeQueueId == id
                            ) {
                                playerExpanded = true
                            } else {
                                viewModel.playQueueSong(id, song.id)
                            }
                        },
                        onSongMenu = { songForActions = it },
                        onExportToDisk = {
                            exportQueueToDiskId = id
                            treeLauncher.launch(null)
                        },
                        onTagSongs = { songsToTag = it },
                        onUntagSongs = { songsToUntag = it },
                        onFindSongs = {
                            navController.navigate(Tab.Library.route) {
                                popUpTo(startTab) { saveState = false }
                                launchSingleTop = true
                                restoreState = false
                            }
                        },
                        onOpenStations = {
                            openVisibleRoute(Tab.Stations.route) {
                                popUpTo(startTab) { saveState = false }
                                launchSingleTop = true
                                restoreState = false
                            }
                        },
                    )
                }
                composable(
                    route = "station/{id}",
                    arguments = listOf(navArgument("id") { type = NavType.LongType }),
                ) { entry ->
                    val id = entry.arguments?.getLong("id") ?: return@composable
                    StationDetailScreen(
                        stationId = id,
                        state = state,
                        viewModel = viewModel,
                        onSongClick = { song ->
                            if (state.currentSong?.id == song.id &&
                                state.playbackKind == PlaybackKind.STATION &&
                                state.activeStationId == id
                            ) {
                                playerExpanded = true
                            } else {
                                viewModel.playStationSong(id, song.id)
                            }
                        },
                        onSongMenu = { songForActions = it },
                        onExportToDisk = {
                            exportStationToDiskId = id
                            treeLauncher.launch(null)
                        },
                        onExportToQueue = { exportSongs = it },
                        onTagSongs = { songsToTag = it },
                        onUntagSongs = { songsToUntag = it },
                    )
                }
                composable(Tab.Folders.route) {
                    FoldersScreen(
                        state = state,
                        viewModel = viewModel,
                        onSongClick = { songs, song -> openSong(songs, song) },
                        onSongMenu = { songForActions = it },
                        onScreenTitle = { nestedTitle = it },
                        onRequestPermission = { permissionLauncher.launch(audioPermissions()) },
                    )
                }
                composable("settings") {
                    val scanUi by viewModel.scanUi.collectAsStateWithLifecycle()
                    SettingsScreen(
                        settings = settings,
                        scanning = scanUi.scanning,
                        appVersion = appVersion,
                        onTheme = app.settings::setTheme,
                        onShowTags = app.settings::setShowTagsInLists,
                        onShowDurationTags = app.settings::setShowDurationTagsInLists,
                        onShowRating = app.settings::setShowRatingInLists,
                        onShowAlbum = app.settings::setShowAlbumInLists,
                        onGuessArtist = viewModel::setGuessArtistFromTitle,
                        onShowUnavailable = app.settings::setShowUnavailableSongs,
                        onSongGap = app.settings::setSongGapMs,
                        onTimerFade = app.settings::setTimerFadeMs,
                        onSongFade = app.settings::setSongFadeMs,
                        onSongFadeIn = app.settings::setSongFadeInMs,
                        onCrossfade = app.settings::setCrossfadeEnabled,
                        onCrossfadeMs = app.settings::setCrossfadeMs,
                        onCompact = app.settings::setCompactSongRows,
                        onKeepScreen = app.settings::setKeepScreenMode,
                        onStopOnClose = app.settings::setStopPlaybackOnClose,
                        onAssignCreatedTag = app.settings::setAssignCreatedTagToOpenSong,
                        onScanOnStart = app.settings::setScanLibraryOnStart,
                        onSkipSilence = viewModel::setSkipSilence,
                        onNormalizeVolume = viewModel::setNormalizeVolume,
                        onGenerateSoundCover = viewModel::setGenerateSoundCover,
                        onRecentQueueLimit = viewModel::setRecentQueueLimit,
                        onToggleLibraryFolder = viewModel::setLibraryFolderIncluded,
                        libraryFolders = state.libraryFolders,
                        librarySummary = formatSongCount(state.songs.size, songsDurationMs(state.songs)) +
                            " · своих тегов: " +
                            state.tags.count { !it.isAutomatic && !RatingTags.isRatingTag(it.name) },
                        onRescan = viewModel::rescan,
                        onBackup = { backupSaveLauncher.launch("PasaMusic-backup.json") },
                        onShareBackup = viewModel::shareBackup,
                        onRestore = { backupOpenLauncher.launch(arrayOf("application/json", "text/*", "*/*")) },
                        onMergeBackup = { backupMergeLauncher.launch(arrayOf("application/json", "text/*", "*/*")) },
                        onBackupReminder = app.settings::setBackupReminderEnabled,
                        onBackupReminderTagsCreated = app.settings::setBackupReminderTagsCreated,
                        onBackupReminderTagsAssigned = app.settings::setBackupReminderTagsAssigned,
                        onBackupReminderTagsRemoved = app.settings::setBackupReminderTagsRemoved,
                        onBackupReminderQueuesCreated = app.settings::setBackupReminderQueuesCreated,
                        onBackupReminderQueuesDeleted = app.settings::setBackupReminderQueuesDeleted,
                        onResetSettings = viewModel::resetSettingsTab,
                        onProfile = viewModel::setSettingsProfile,
                        onResetDatabase = viewModel::resetDatabase,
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
                        onConfirmShuffle = app.settings::setConfirmQueueShuffle,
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
                        onRestoreSettings = {
                            backupSettingsLauncher.launch(arrayOf("application/json", "text/*", "*/*"))
                        },
                        onReplayIntro = app.settings::replayIntro,
                        onClearListenStats = app.settings::clearListenStats,
                        onOpenGuide = { navController.navigate("guide") { launchSingleTop = true } },
                        onOpenRepository = {
                            runCatching {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse(AppDocs.REPOSITORY_URL)),
                                )
                            }
                        },
                        onOpenLatestRelease = {
                            runCatching {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse(AppDocs.LATEST_RELEASE_URL)),
                                )
                            }
                        },
                        onOpenChangelog = { changelogFromSettings = true },
                        onCoverSize = app.settings::setListCoverSize,
                        weekStats = remember(listenRecords, state.songTags) {
                            listenSummary(listenRecords, state.songTags, week = true)
                        },
                        monthStats = remember(listenRecords, state.songTags) {
                            listenSummary(listenRecords, state.songTags, week = false)
                        },
                        onOpenEqualizer = {
                            val opened = com.pasa.musicplayer.playback.SystemEqualizer.open(
                                context,
                                app.playbackSessionId,
                            )
                            if (!opened) viewModel.showNotice("На телефоне нет эквалайзера")
                        },
                        unavailableSongCount = state.songs.count { it.id in state.unavailableSongIds },
                        stationsTabVisible = HiddenTabs.visible(settings.hiddenTabs, HiddenTabs.STATIONS),
                        onOpenUnavailable = {
                            val station = state.stations.firstOrNull {
                                it.systemKind == MusicLibrary.SYSTEM_STATION_UNAVAILABLE
                            }
                            if (station != null) openVisibleRoute("station/${station.id}")
                        },
                    )
                }
                composable(
                    route = "artist/{name}",
                    arguments = listOf(navArgument("name") { type = NavType.StringType }),
                ) { entry ->
                    val artist = Uri.decode(entry.arguments?.getString("name").orEmpty())
                    LaunchedEffect(artist) { app.settings.noteRecentArtist(artist) }
                    ArtistSongsScreen(
                        artist = artist,
                        state = state,
                        viewModel = viewModel,
                        onSongClick = { songs, song -> openSong(songs, song) },
                        onSongMenu = { songForActions = it },
                        onExport = { exportSongs = it },
                        onTagSongs = { songsToTag = it },
                        onUntagSongs = { songsToUntag = it },
                    )
                }
                composable(
                    route = "album/{name}",
                    arguments = listOf(navArgument("name") { type = NavType.StringType }),
                ) { entry ->
                    val album = Uri.decode(entry.arguments?.getString("name").orEmpty())
                    LaunchedEffect(album) { app.settings.noteRecentAlbum(album) }
                    AlbumSongsScreen(
                        album = album,
                        state = state,
                        viewModel = viewModel,
                        onSongClick = { songs, song -> openSong(songs, song) },
                        onSongMenu = { songForActions = it },
                        onExport = { exportSongs = it },
                        onTagSongs = { songsToTag = it },
                        onUntagSongs = { songsToUntag = it },
                        onCreateStation = { creatingStationFromAlbum = album },
                    )
                }
                composable("guide") {
                    AppSetupScreen(
                        app = app,
                        viewModel = viewModel,
                        state = state,
                        settings = settings,
                        guideText = guideText,
                        onClose = { navController.popBackStack() },
                    )
                }
            }
            }
        }

        if (showIntro) {
            IntroDialog(
                text = introText,
                onDismiss = { app.settings.setIntroSeen(introText) },
            )
        }

        if (showBackupReminder) {
            BackupReminderDialog(
                text = backupReminderText,
                onShare = viewModel::shareBackup,
                onSaveLocal = { backupSaveLauncher.launch("PasaMusic-backup.json") },
                onDismiss = { dontRemind ->
                    app.settings.acknowledgeBackupReminder()
                    if (dontRemind) app.settings.setBackupReminderEnabled(false)
                },
            )
        }

        if (playerExpanded && state.currentSong != null) {
            BackHandler { playerExpanded = false }
            FullPlayer(
                state = state,
                viewModel = viewModel,
                onCollapse = { playerExpanded = false },
                onSongActions = { songForActions = state.currentSong },
                onOpenPlaybackSource = {
                    playerExpanded = false
                    if (state.playbackKind == PlaybackKind.STATION && state.activeStationId != null) {
                        val stationId = state.activeStationId ?: return@FullPlayer
                        viewModel.openStation(stationId)
                        openVisibleRoute("station/$stationId")
                    } else {
                        navController.navigate("queue/${state.activeQueueId}")
                    }
                },
            )
        }

        if (showUpdatedChangelog || changelogFromSettings) {
            ChangelogDialog(
                text = changelogText,
                onDismiss = {
                    if (showUpdatedChangelog) {
                        app.settings.setLastSeenVersion(appVersion)
                    }
                    changelogFromSettings = false
                },
            )
        }

        if (showSetup) {
            BackHandler { app.settings.setSetupSeen() }
            Box(
                Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .statusBarsPadding()
                    .navigationBarsPadding(),
            ) {
                AppSetupScreen(
                    app = app,
                    viewModel = viewModel,
                    state = state,
                    settings = settings,
                    guideText = guideText,
                    onClose = { app.settings.setSetupSeen() },
                )
            }
        }

        LoadStatusOverlay(viewModel)
    }

    songForActions?.let { song ->
        SongActionsDialog(
            song = song,
            queues = state.queues,
            songTags = state.songTags[song.id].orEmpty(),
            onDismiss = { songForActions = null },
            onRate = { rating -> viewModel.setSongRating(song.id, rating) },
            onPlay = {
                viewModel.playSongs(listOf(song), song.id)
                songForActions = null
            },
            onEnqueue = {
                viewModel.enqueue(song.id)
                songForActions = null
            },
            onPlayNext = {
                viewModel.playNext(song.id)
                songForActions = null
            },
            onAddToQueue = {
                songForQueue = song
                songForActions = null
            },
            onEditTags = {
                songForTags = song
                songForActions = null
            },
            onShare = {
                viewModel.shareSong(song)
                songForActions = null
            },
            onArtistSongs = {
                playerExpanded = false
                songForActions = null
                openVisibleRoute("artist/${Uri.encode(song.artist)}") {
                    launchSingleTop = true
                }
            },
            onAlbumSongs = {
                playerExpanded = false
                songForActions = null
                openVisibleRoute("album/${Uri.encode(SongLists.albumName(song))}") {
                    launchSingleTop = true
                }
            },
        )
    }

    songForTags?.let { song ->
        SongTagsDialog(
            song = song,
            allTags = state.tags,
            songTags = state.songTags[song.id].orEmpty(),
            onDismiss = { songForTags = null },
            onToggle = { tag, enabled ->
                if (enabled) viewModel.addTagToSong(song.id, tag.id)
                else viewModel.removeTagFromSong(song.id, tag.id)
            },
            onCreateTag = { name ->
                viewModel.createTagForSong(song.id, name, settings.assignCreatedTagToOpenSong)
            },
        )
    }

    songForQueue?.let { song ->
        PickQueueDialog(
            queues = state.queues,
            songId = song.id,
            onDismiss = { songForQueue = null },
            onPick = { queue ->
                viewModel.enqueueTo(queue.id, song.id)
                songForQueue = null
            },
        )
    }

    if (creatingStation) {
        NameDialog(
            title = "Новая станция",
            initial = SongFilters.suggestedStationName(state.filter, state.tags),
            onDismiss = { creatingStation = false },
            onConfirm = {
                viewModel.createStation(it)
                creatingStation = false
            },
        )
    }

    creatingStationFromTag?.let { tag ->
        NameDialog(
            title = "Станция из тега",
            initial = tag.name,
            onDismiss = { creatingStationFromTag = null },
            onConfirm = {
                viewModel.createStationFromTag(tag.id, it)
                creatingStationFromTag = null
            },
        )
    }

    creatingStationFromAlbum?.let { album ->
        NameDialog(
            title = "Станция из альбома",
            initial = album,
            onDismiss = { creatingStationFromAlbum = null },
            onConfirm = {
                viewModel.createStationFromAlbum(album, it)
                creatingStationFromAlbum = null
            },
        )
    }

    assigningTag?.let { tag ->
        AssignSongsToTagDialog(
            tag = tag,
            songs = displaySongs(
                state.songs,
                settings.showUnavailableSongs,
                unavailableIds,
            ),
            alreadyIds = state.songs.filter { song ->
                state.songTags[song.id].orEmpty().any { it.id == tag.id }
            }.map { it.id }.toSet(),
            onDismiss = { assigningTag = null },
            onConfirm = { songIds ->
                if (songIds.isNotEmpty()) viewModel.addTagsToSongs(songIds, listOf(tag.id))
                assigningTag = null
            },
        )
    }

    songsToTag?.let { songs ->
        ListTagDialog(
            songCount = songs.size,
            durationMs = songsDurationMs(songs),
            tags = state.tags.filter { !it.isAutomatic },
            onDismiss = { songsToTag = null },
            onCreateTag = { viewModel.createTag(it) },
            onConfirm = { tagIds ->
                viewModel.addTagsToSongs(songs.map { it.id }, tagIds)
                songsToTag = null
            },
        )
    }

    songsToUntag?.let { songs ->
        ListTagDialog(
            songCount = songs.size,
            durationMs = songsDurationMs(songs),
            tags = state.tags.filter { !it.isAutomatic },
            title = "Снять теги",
            confirmLabel = "Снять",
            onDismiss = { songsToUntag = null },
            onCreateTag = { viewModel.createTag(it) },
            onConfirm = { tagIds ->
                viewModel.removeTagsFromSongs(songs.map { it.id }, tagIds)
                songsToUntag = null
            },
        )
    }

    exportSongs?.let { songs ->
        ExportQueueDialog(
            queues = state.queues,
            songs = state.songs,
            songCount = songs.size,
            durationMs = songsDurationMs(songs),
            onDismiss = { exportSongs = null },
            onExport = { queue, replace ->
                viewModel.exportSongsToQueue(queue.id, songs, replace)
                exportSongs = null
            },
            onCreateQueue = { name, onCreated ->
                viewModel.createQueue(name, onCreated)
            },
        )
    }

    if (sortingSearch) {
        val savedKey = SongSortKey.entries.firstOrNull { it.name == settings.searchSortKey }
            ?: SongSortKey.TITLE
        SortDialog(
            initialKey = savedKey,
            initialAscending = settings.searchSortAscending,
            onDismiss = { sortingSearch = false },
            onConfirm = { key, ascending ->
                viewModel.sortSearch(key, ascending)
                sortingSearch = false
            },
        )
    }
    }
    }
}

@Composable
private fun UnavailableSongsProvider(
    viewModel: PlayerViewModel,
    content: @Composable () -> Unit,
) {
    val unavailable by viewModel.unavailableIds.collectAsStateWithLifecycle()
    CompositionLocalProvider(LocalUnavailableSongs provides unavailable) {
        content()
    }
}

@Composable
private fun LoadStatusOverlay(viewModel: PlayerViewModel) {
    val scan by viewModel.scanUi.collectAsStateWithLifecycle()
    if (scan.loading && !scan.backupBusy) {
        Box(
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background.copy(alpha = 0.92f))
                .testTag("library-load-progress"),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(32.dp),
            ) {
                CircularProgressIndicator()
                Spacer(Modifier.height(16.dp))
                Text(
                    scan.loadingStatus,
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
    if (scan.backupBusy) {
        Box(
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background.copy(alpha = 0.92f))
                .testTag("backup-progress"),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(32.dp),
            ) {
                CircularProgressIndicator()
                Spacer(Modifier.height(16.dp))
                Text(
                    scan.loadingStatus,
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun ScanStatusLine(scanProgress: StateFlow<ScanProgress>) {
    val progress by scanProgress.collectAsState()
    if (progress.status.isBlank()) return
    Text(
        progress.status,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun LibraryLoadHint(
    loading: Boolean,
    loadingStatus: String,
    scanProgress: StateFlow<ScanProgress>,
) {
    if (loading) {
        EmptyHint(loadingStatus)
        return
    }
    val progress by scanProgress.collectAsState()
    EmptyHint(progress.status.ifBlank { loadingStatus })
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun LibraryScreen(
    state: PlayerUiState,
    viewModel: PlayerViewModel,
    onSongClick: (Song) -> Unit,
    onSongMenu: (Song) -> Unit,
    onExport: () -> Unit,
    onCreateStation: () -> Unit,
    onSort: () -> Unit,
    onTagSongs: () -> Unit,
    onUntagSongs: () -> Unit,
    onExportToDisk: () -> Unit,
    onRequestPermission: () -> Unit,
    onRefreshPage: () -> Unit = {},
) {
    var minDraft by remember { mutableStateOf<String?>(null) }
    var maxDraft by remember { mutableStateOf<String?>(null) }
    var minTagDraft by remember { mutableStateOf<String?>(null) }
    var maxTagDraft by remember { mutableStateOf<String?>(null) }
    var minRatingDraft by remember { mutableStateOf<String?>(null) }
    var maxRatingDraft by remember { mutableStateOf<String?>(null) }
    var filtersExpanded by remember { mutableStateOf(false) }
    BackHandler(enabled = filtersExpanded) {
        filtersExpanded = false
    }
    val settings = LocalAppSettings.current
    val unavailableIds = LocalUnavailableSongs.current
    val scanUi by viewModel.scanUi.collectAsStateWithLifecycle()
    var openFilterGroups by remember {
        mutableStateOf(FilterPanelGroups.decode(settings.filterOpenGroups))
    }
    var userTagQuery by remember { mutableStateOf("") }
    var userTagSortByCount by remember { mutableStateOf(settings.filterUserTagSortByCount) }
    var userTagSortAscending by remember { mutableStateOf(settings.filterUserTagSortAscending) }
    val shownSongs = remember(
        state.visibleSongs,
        settings.showUnavailableSongs,
        unavailableIds,
    ) {
        displaySongs(
            state.visibleSongs,
            settings.showUnavailableSongs,
            unavailableIds,
        )
    }
    val userTagCount = remember(state.tags) {
        state.tags.count { !it.isAutomatic && !RatingTags.isRatingTag(it.name) }
    }
    val songListState = rememberLazyListState()
    ResetListScrollOnChange(state.searchSortKey, state.searchSortAscending) {
        if (state.searchSortKey != null) songListState.scrollToItem(0)
    }
    val minShown = minDraft ?: state.filter.minDurationMs?.let { (it / 60_000L).toString() }.orEmpty()
    val maxShown = maxDraft ?: state.filter.maxDurationMs?.let { (it / 60_000L).toString() }.orEmpty()
    val minTagShown = minTagDraft ?: (state.filter.minUserTagCount ?: 0).toString()
    val maxTagShown = maxTagDraft ?: (state.filter.maxUserTagCount ?: userTagCount).toString()
    val minRatingShown = minRatingDraft ?: state.filter.minRating?.toString().orEmpty()
    val maxRatingShown = maxRatingDraft ?: state.filter.maxRating?.toString().orEmpty()
    val activeFilters = buildList {
        if (state.filter.titleQuery.isNotBlank()) add("поиск")
        if (state.filter.minDurationMs != null || state.filter.maxDurationMs != null) add("время")
        if (state.filter.minUserTagCount != null || state.filter.maxUserTagCount != null) add("свои теги")
        if (state.filter.minRating != null || state.filter.maxRating != null) add("оценка")
        if (state.filter.matchAnyRequiredTag && state.filter.requiredTagIds.isNotEmpty()) add("любой тег")
        if (state.filter.requiredTagIds.isNotEmpty()) add("теги: ${state.filter.requiredTagIds.size}")
        if (state.filter.excludedTagIds.isNotEmpty()) add("без тегов: ${state.filter.excludedTagIds.size}")
    }

    Column(Modifier.fillMaxSize()) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = state.filter.titleQuery,
                    onValueChange = viewModel::updateTitleQuery,
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    label = {
                        MarqueeText(
                            "Название или исполнитель",
                            style = MaterialTheme.typography.bodyLarge,
                            fillWidth = true,
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null)
                    },
                )
                IconButton(onClick = {
                    if (filtersExpanded) {
                        viewModel.updateTitleQuery("")
                    } else {
                        minDraft = null
                        maxDraft = null
                        minTagDraft = null
                        maxTagDraft = null
                        minRatingDraft = null
                        maxRatingDraft = null
                        viewModel.clearFilters()
                    }
                }) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = if (filtersExpanded) "Очистить поиск" else "Сбросить поиск",
                    )
                }
                val activeFilterCount = SearchFilterUi.activeCount(state.filter)
                IconButton(
                    onClick = { filtersExpanded = !filtersExpanded },
                    modifier = Modifier.padding(top = 4.dp, end = 4.dp),
                ) {
                    if (!filtersExpanded && activeFilterCount > 0) {
                        BadgedBox(
                            badge = {
                                Badge(modifier = Modifier.testTag("filter-badge")) {
                                    Text(SearchFilterUi.badgeText(activeFilterCount))
                                }
                            },
                        ) {
                            Icon(
                                imageVector = Icons.Default.FilterList,
                                contentDescription = "Фильтры",
                            )
                        }
                    } else {
                        Icon(
                            imageVector = if (filtersExpanded) Icons.Default.ExpandLess else Icons.Default.FilterList,
                            contentDescription = "Фильтры",
                        )
                    }
                }
            }
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (activeFilters.isEmpty()) {
                        formatListSummary(
                            shownSongs,
                            state.currentSong?.id,
                            state.positionMs,
                            LocalAppSettings.current.showListRemainingTime,
                        )
                    } else {
                        "${formatListSummary(
                            shownSongs,
                            state.currentSong?.id,
                            state.positionMs,
                            LocalAppSettings.current.showListRemainingTime,
                        )} · ${activeFilters.joinToString()}"
                    },
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Row(
                Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .testTag("list-actions"),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClick = onCreateStation) { FitText("Станция") }
                TextButton(
                    onClick = onExport,
                    enabled = shownSongs.isNotEmpty(),
                ) { FitText("В очередь") }
                IconAction(
                    onClick = viewModel::shuffleSearch,
                    icon = Icons.Default.Shuffle,
                    description = "Перемешать",
                    enabled = shownSongs.size > 1,
                )
                IconAction(
                    onClick = onSort,
                    icon = Icons.AutoMirrored.Filled.Sort,
                    description = "Сортировка",
                    enabled = shownSongs.size > 1,
                )
                TextButton(
                    onClick = onTagSongs,
                    enabled = shownSongs.isNotEmpty(),
                ) { FitText("Тегировать") }
                TextButton(
                    onClick = onUntagSongs,
                    enabled = shownSongs.isNotEmpty(),
                ) { FitText("Снять теги") }
                TextButton(
                    onClick = onExportToDisk,
                    enabled = shownSongs.isNotEmpty(),
                ) { FitText("На диск") }
            }
            if (filtersExpanded) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState()),
                ) {
                FilterBoundRow {
                    FilterBoundField(
                        value = minShown,
                        onValueChange = {
                            val minutes = wholeMinuteText(it)
                            minDraft = minutes
                            viewModel.updateDurationBounds(parseMinutesToMs(minutes), parseMinutesToMs(maxShown))
                        },
                        label = "От, мин",
                        width = FilterBoundMinutesWidth,
                    )
                    FilterBoundField(
                        value = maxShown,
                        onValueChange = {
                            val minutes = wholeMinuteText(it)
                            maxDraft = minutes
                            viewModel.updateDurationBounds(parseMinutesToMs(minShown), parseMinutesToMs(minutes))
                        },
                        label = "До, мин",
                        width = FilterBoundMinutesWidth,
                    )
                    FilterBoundField(
                        value = minTagShown,
                        onValueChange = {
                            val count = wholeMinuteText(it)
                            minTagDraft = count
                            viewModel.updateUserTagBounds(
                                parseUserTagCount(count),
                                state.filter.maxUserTagCount,
                            )
                        },
                        label = "От, своих тегов",
                        width = FilterBoundTagsWidth,
                    )
                    FilterBoundField(
                        value = maxTagShown,
                        onValueChange = {
                            val count = wholeMinuteText(it)
                            maxTagDraft = count
                            viewModel.updateUserTagBounds(
                                state.filter.minUserTagCount,
                                parseUserTagCount(count),
                            )
                        },
                        label = "До, своих тегов",
                        width = FilterBoundTagsWidth,
                    )
                    FilterBoundField(
                        value = minRatingShown,
                        onValueChange = {
                            val score = ratingBoundText(it)
                            minRatingDraft = score
                            viewModel.updateRatingBounds(parseRatingBound(score), state.filter.maxRating)
                        },
                        label = "От, оценка",
                        width = FilterBoundRatingWidth,
                    )
                    FilterBoundField(
                        value = maxRatingShown,
                        onValueChange = {
                            val score = ratingBoundText(it)
                            maxRatingDraft = score
                            viewModel.updateRatingBounds(state.filter.minRating, parseRatingBound(score))
                        },
                        label = "До, оценка",
                        width = FilterBoundRatingWidth,
                    )
                }
                val boundsHint = SearchFilterUi.boundsAndTagsHint(
                    durationActive = SearchFilterUi.durationTagActive(state.filter, state.tags),
                    ratingActive = SearchFilterUi.ratingTagActive(state.filter, state.tags),
                )
                if (boundsHint != null) {
                    Text(
                        boundsHint,
                        modifier = Modifier.padding(top = 4.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Row(
                    Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(top = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val shorter = SearchFilterUi.shorterThanThreeMinutes(state.filter)
                    FilterChip(
                        selected = shorter,
                        onClick = {
                            maxDraft = null
                            if (shorter) {
                                viewModel.updateDurationBounds(state.filter.minDurationMs, null)
                            } else {
                                viewModel.updateDurationBounds(
                                    state.filter.minDurationMs,
                                    SearchFilterUi.SHORTER_THAN_THREE_MINUTES_MS,
                                )
                            }
                        },
                        label = { FitText("короче 3 минут") },
                    )
                    val ratingFromSeven = SearchFilterUi.ratingFromSeven(state.filter)
                    FilterChip(
                        selected = ratingFromSeven,
                        onClick = {
                            minRatingDraft = null
                            if (ratingFromSeven) {
                                viewModel.updateRatingBounds(null, state.filter.maxRating)
                            } else {
                                viewModel.updateRatingBounds(
                                    SearchFilterUi.RATING_FROM,
                                    state.filter.maxRating,
                                )
                            }
                        },
                        label = { FitText("оценка от 7") },
                    )
                    val noUserTags = SearchFilterUi.noUserTags(state.filter)
                    FilterChip(
                        selected = noUserTags,
                        onClick = {
                            minTagDraft = null
                            maxTagDraft = null
                            if (noUserTags) {
                                viewModel.updateUserTagBounds(null, null)
                            } else {
                                viewModel.updateUserTagBounds(0, 0)
                            }
                        },
                        label = { FitText("без своих тегов") },
                    )
                }
                Spacer(Modifier.height(6.dp))
                FilterChip(
                    selected = state.filter.matchAnyRequiredTag,
                    onClick = { viewModel.setMatchAnyRequiredTag(!state.filter.matchAnyRequiredTag) },
                    label = { Text(if (state.filter.matchAnyRequiredTag) "Любой из выбранных тегов" else "Все выбранные теги") },
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Нажатие включает, следующее исключает, третье снимает.",
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    IconButton(onClick = {
                        minDraft = null
                        maxDraft = null
                        minTagDraft = null
                        maxTagDraft = null
                        minRatingDraft = null
                        maxRatingDraft = null
                        viewModel.clearDurationAndTags()
                    }) {
                        Icon(Icons.Default.RestartAlt, contentDescription = "Сбросить время, число тегов, оценку и выбранные теги")
                    }
                }
                FilterSelectedTagStrip(
                    tags = state.tags,
                    required = state.filter.requiredTagIds,
                    excluded = state.filter.excludedTagIds,
                    matchAny = state.filter.matchAnyRequiredTag,
                    onClear = viewModel::clearFilterTag,
                )
                FilterTagPanel(
                    tags = state.tags,
                    songs = state.songs,
                    songTags = state.songTags,
                    required = state.filter.requiredTagIds,
                    excluded = state.filter.excludedTagIds,
                    openGroups = openFilterGroups,
                    userTagQuery = userTagQuery,
                    userTagSortByCount = userTagSortByCount,
                    userTagSortAscending = userTagSortAscending,
                    pinnedTagIds = settings.pinnedTagIds,
                    recentTagIds = settings.recentTagIds,
                    durationClearVisible = state.filter.minDurationMs != null || state.filter.maxDurationMs != null,
                    ratingClearVisible = state.filter.minRating != null || state.filter.maxRating != null,
                    tagsClearVisible = state.filter.minUserTagCount != null ||
                        state.filter.maxUserTagCount != null ||
                        state.filter.matchAnyRequiredTag ||
                        state.filter.requiredTagIds.isNotEmpty() ||
                        state.filter.excludedTagIds.isNotEmpty(),
                    onToggleGroup = { group ->
                        openFilterGroups = if (group in openFilterGroups) {
                            openFilterGroups - group
                        } else {
                            openFilterGroups + group
                        }
                        viewModel.setFilterOpenGroups(openFilterGroups)
                    },
                    onUserTagQuery = { userTagQuery = it },
                    onUserTagSort = { byCount, ascending ->
                        userTagSortByCount = byCount
                        userTagSortAscending = ascending
                        viewModel.setFilterUserTagSort(byCount, ascending)
                    },
                    onToggleTag = viewModel::toggleFilterTag,
                    onClearDuration = {
                        minDraft = null
                        maxDraft = null
                        viewModel.clearDurationBounds()
                    },
                    onClearRating = {
                        minRatingDraft = null
                        maxRatingDraft = null
                        viewModel.clearRatingBounds()
                    },
                    onClearTags = {
                        minTagDraft = null
                        maxTagDraft = null
                        viewModel.clearTagFilters()
                    },
                )
                }
            }
        }
        if (scanUi.scanning && state.songs.isNotEmpty()) {
            ScanStatusLine(viewModel.scanProgress)
        }

        ListPullRefresh(
            onRefresh = onRefreshPage,
            modifier = Modifier.weight(1f).fillMaxWidth(),
        ) {
            when {
                !state.permissionGranted -> PullRefreshEmpty {
                    EmptyHint(
                        "Нужен доступ к аудиофайлам на устройстве",
                        actionLabel = "Разрешить доступ",
                        onAction = onRequestPermission,
                    )
                }
                state.loading || !state.listsReady || (scanUi.scanning && state.songs.isEmpty()) -> PullRefreshEmpty {
                    LibraryLoadHint(state.loading || !state.listsReady, scanUi.loadingStatus, viewModel.scanProgress)
                }
                state.songs.isEmpty() -> PullRefreshEmpty {
                    EmptyHint("На устройстве не найдено музыки")
                }
                shownSongs.isEmpty() -> PullRefreshEmpty {
                    EmptyHint("Нет песен по текущему фильтру")
                }
                else -> SongList(
                    songs = shownSongs,
                    songTags = state.songTags,
                    currentSongId = state.currentSong?.id,
                    onSongClick = onSongClick,
                    onSongMenu = onSongMenu,
                    listState = songListState,
                    showJumpToCurrent = true,
                    showAlbum = true,
                    letterOf = when {
                        state.searchShuffled -> null
                        state.searchSortKey == SongSortKey.TITLE -> { song: Song -> song.title }
                        state.searchSortKey == SongSortKey.ARTIST -> { song: Song -> song.artist }
                        state.searchSortKey == SongSortKey.ALBUM -> { song: Song -> song.album }
                        else -> null
                    },
                )
            }
        }
    }
}

@Composable
internal fun ArtistsScreen(
    state: PlayerUiState,
    onOpen: (String) -> Unit,
) {
    var sortKey by rememberSaveable { mutableStateOf(TagSortKey.NAME) }
    var ascending by rememberSaveable { mutableStateOf(true) }
    var artistQuery by rememberSaveable { mutableStateOf("") }
    val showUnavailable = LocalAppSettings.current.showUnavailableSongs
    val unavailableIds = LocalUnavailableSongs.current
    val listedSongs = remember(state.songs, showUnavailable, unavailableIds) {
        displaySongs(state.songs, showUnavailable, unavailableIds)
    }
    val groups = remember(listedSongs) { SongLists.artistGroups(listedSongs) }
    val artistListState = rememberLazyListState()
    ResetListScrollOnChange(sortKey, ascending) {
        artistListState.scrollToItem(0)
    }
    val artists = groups.keys.toList().let { names ->
        when (sortKey) {
            TagSortKey.NAME -> names.sortedBy { it.lowercase() }
            TagSortKey.SONG_COUNT -> names.sortedBy { groups[it]?.size ?: 0 }
        }
    }.let { if (ascending) it else it.reversed() }
        .filter { artistQuery.isBlank() || it.contains(artistQuery.trim(), ignoreCase = true) }
    Column(Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = artistQuery,
            onValueChange = { artistQuery = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp),
            singleLine = true,
            label = { Text("Поиск по исполнителям") },
        )
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(
                selected = sortKey == TagSortKey.NAME,
                onClick = { sortKey = TagSortKey.NAME },
                label = { FitText("По имени") },
            )
            FilterChip(
                selected = sortKey == TagSortKey.SONG_COUNT,
                onClick = { sortKey = TagSortKey.SONG_COUNT },
                label = { FitText("По числу песен") },
            )
            FilterChip(
                selected = true,
                onClick = { ascending = !ascending },
                label = {
                    Icon(
                        if (ascending) Icons.Default.KeyboardArrowDown else Icons.Default.KeyboardArrowUp,
                        contentDescription = if (ascending) "По возрастанию" else "По убыванию",
                    )
                },
            )
        }
        if (artists.isEmpty()) {
            EmptyHint(if (listedSongs.isEmpty()) "Нет исполнителей" else "Исполнители не найдены")
        } else {
            val marks = remember(artists, sortKey) {
                if (sortKey == TagSortKey.NAME) SongIndex.marks(artists) else emptyList()
            }
            val showLetters = marks.size >= 2
            Box(Modifier.weight(1f).fillMaxWidth()) {
            CompositionLocalProvider(LocalListScrolling provides artistListState.isScrollInProgress) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(end = if (showLetters) 22.dp else 0.dp),
                state = artistListState,
                contentPadding = PaddingValues(bottom = 120.dp, top = 8.dp),
            ) {
                items(artists, key = { it.lowercase() }) { artist ->
                    val songs = groups[artist].orEmpty()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpen(artist) }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            MarqueeText(artist, style = MaterialTheme.typography.titleMedium)
                            Text(
                                formatSongCount(songs.size, songsDurationMs(songs)),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
            if (showLetters) {
                LetterRail(artistListState, marks)
            }
            }
            }
        }
    }
}

@Composable
internal fun AlbumsScreen(
    state: PlayerUiState,
    onOpen: (String) -> Unit,
) {
    var sortKey by rememberSaveable { mutableStateOf("name") }
    var ascending by rememberSaveable { mutableStateOf(true) }
    var groupByArtist by rememberSaveable { mutableStateOf(false) }
    var albumQuery by rememberSaveable { mutableStateOf("") }
    val showUnavailable = LocalAppSettings.current.showUnavailableSongs
    val unavailableIds = LocalUnavailableSongs.current
    val listedSongs = remember(state.songs, showUnavailable, unavailableIds) {
        displaySongs(state.songs, showUnavailable, unavailableIds)
    }
    val groups = remember(listedSongs) { SongLists.albumGroups(listedSongs) }
    val albumGridState = rememberLazyGridState()
    ResetListScrollOnChange(sortKey, ascending, groupByArtist) {
        albumGridState.scrollToItem(0)
    }
    val albums = groups.keys.toList().let { names ->
        when (sortKey) {
            "count" -> names.sortedBy { groups[it]?.size ?: 0 }
            "artist" -> names.sortedWith(
                compareBy<String> { SongLists.albumArtist(groups[it].orEmpty()).lowercase() }
                    .thenBy { it.lowercase() },
            )
            else -> names.sortedBy { it.lowercase() }
        }
    }.let { if (ascending) it else it.reversed() }
        .filter { albumQuery.isBlank() || it.contains(albumQuery.trim(), ignoreCase = true) }
    val albumSections = if (!groupByArtist) {
        listOf("" to albums)
    } else {
        albums.groupBy { SongLists.albumArtist(groups[it].orEmpty()) }
            .toList()
            .sortedBy { it.first.lowercase() }
            .let { if (sortKey == "artist" && !ascending) it.reversed() else it }
    }
    Column(Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = albumQuery,
            onValueChange = { albumQuery = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp),
            singleLine = true,
            label = { Text("Поиск по альбомам") },
        )
        Row(
            Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(
                selected = sortKey == "name",
                onClick = { sortKey = "name" },
                label = { FitText("По имени") },
            )
            FilterChip(
                selected = sortKey == "count",
                onClick = { sortKey = "count" },
                label = { FitText("По числу песен") },
            )
            FilterChip(
                selected = sortKey == "artist",
                onClick = { sortKey = "artist" },
                label = { FitText("По исполнителю") },
            )
            FilterChip(
                selected = groupByArtist,
                onClick = { groupByArtist = !groupByArtist },
                label = { FitText("По исполнителям") },
            )
            FilterChip(
                selected = true,
                onClick = { ascending = !ascending },
                label = {
                    Icon(
                        if (ascending) Icons.Default.KeyboardArrowDown else Icons.Default.KeyboardArrowUp,
                        contentDescription = if (ascending) "По возрастанию" else "По убыванию",
                    )
                },
            )
        }
        if (albums.isEmpty()) {
            EmptyHint(if (listedSongs.isEmpty()) "Нет альбомов" else "Альбомы не найдены")
        } else {
            CompositionLocalProvider(LocalListScrolling provides albumGridState.isScrollInProgress) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(120.dp),
                modifier = Modifier.weight(1f).fillMaxWidth(),
                state = albumGridState,
                contentPadding = PaddingValues(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 120.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                albumSections.forEach { (artist, names) ->
                    if (artist.isNotBlank()) {
                        item(
                            key = "artist-$artist",
                            span = { GridItemSpan(maxLineSpan) },
                        ) {
                            Text(
                                artist,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.titleSmall,
                            )
                        }
                    }
                    gridItems(names, key = { it.lowercase() }) { album ->
                        val songs = groups[album].orEmpty()
                        val coverSong = songs.firstOrNull()
                        val year = SongLists.albumYear(songs)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpen(album) }
                                .padding(4.dp),
                        ) {
                            if (coverSong != null) {
                                SongCover(
                                    song = coverSong,
                                    size = 112.dp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(1f),
                                    fill = true,
                                )
                            }
                            MarqueeText(album, style = MaterialTheme.typography.titleSmall)
                            Text(
                                formatSongCount(songs.size, songsDurationMs(songs)),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            if (year > 0) {
                                Text(
                                    year.toString(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
            }
        }
    }
}

@Composable
internal fun TagsScreen(
    state: PlayerUiState,
    viewModel: PlayerViewModel,
    onOpen: (Tag) -> Unit,
    onRefreshPage: () -> Unit = {},
) {
    var creating by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<Tag?>(null) }
    var merging by remember { mutableStateOf(false) }
    var sortKey by rememberSaveable { mutableStateOf(TagSortKey.NAME) }
    var ascending by rememberSaveable { mutableStateOf(true) }
    val showUnavailable = LocalAppSettings.current.showUnavailableSongs
    val unavailableIds = LocalUnavailableSongs.current
    val listedSongs = remember(state.songs, showUnavailable, unavailableIds) {
        displaySongs(
            state.songs,
            showUnavailable,
            unavailableIds,
        )
    }
    val tagStats = remember(listedSongs, state.songTags) {
        val counts = mutableMapOf<Long, Int>()
        val durations = mutableMapOf<Long, Long>()
        listedSongs.forEach { song ->
            state.songTags[song.id].orEmpty().forEach { tag ->
                counts[tag.id] = (counts[tag.id] ?: 0) + 1
                durations[tag.id] = (durations[tag.id] ?: 0L) + song.durationMs
            }
        }
        counts to durations
    }
    val counts = tagStats.first
    val tagDurations = tagStats.second
    var tagQuery by rememberSaveable { mutableStateOf("") }
    val pinnedTagIdsNow = LocalAppSettings.current.pinnedTagIds
    val pinsAtVisit = remember { pinnedTagIdsNow }
    val tagListState = rememberLazyListState()
    ResetListScrollOnChange(sortKey, ascending) {
        tagListState.scrollToItem(0)
    }
    val tags = TagPins.ordered(
        when (sortKey) {
            TagSortKey.NAME -> state.tags.sortedBy { it.name.lowercase() }
            TagSortKey.SONG_COUNT -> state.tags.sortedBy { counts[it.id] ?: 0 }
        }.let { if (ascending) it else it.reversed() }
            .filter { tagQuery.isBlank() || it.name.contains(tagQuery.trim(), ignoreCase = true) },
        pinsAtVisit,
    )
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            OutlinedTextField(
                value = tagQuery,
                onValueChange = { tagQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                singleLine = true,
                label = { Text("Поиск по тегам") },
            )
            Row(
                Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = sortKey == TagSortKey.NAME,
                    onClick = { sortKey = TagSortKey.NAME },
                    label = { FitText("По имени") },
                )
                FilterChip(
                    selected = sortKey == TagSortKey.SONG_COUNT,
                    onClick = { sortKey = TagSortKey.SONG_COUNT },
                    label = { FitText("По числу песен") },
                )
                FilterChip(
                    selected = true,
                    onClick = { ascending = !ascending },
                    label = {
                        Icon(
                            if (ascending) Icons.Default.KeyboardArrowDown else Icons.Default.KeyboardArrowUp,
                            contentDescription = if (ascending) "По возрастанию" else "По убыванию",
                        )
                    },
                )
                if (state.tags.count { !it.isSystem && !it.isAutomatic && !RatingTags.isRatingTag(it.name) } >= 2) {
                    FilterChip(
                        selected = false,
                        onClick = { merging = true },
                        label = { Text("Объединить") },
                    )
                }
            }
        val marks = remember(tags, sortKey) {
            if (sortKey == TagSortKey.NAME) SongIndex.marks(tags.map { it.name }) else emptyList()
        }
        val showLetters = marks.size >= 2
        ListPullRefresh(
            onRefresh = onRefreshPage,
            modifier = Modifier.weight(1f).fillMaxWidth(),
        ) {
        CompositionLocalProvider(LocalListScrolling provides tagListState.isScrollInProgress) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(end = if (showLetters) 22.dp else 0.dp),
            state = tagListState,
            contentPadding = PaddingValues(bottom = 88.dp, top = 8.dp),
        ) {
            items(tags, key = { it.id }) { tag ->
                val count = counts[tag.id] ?: 0
                val durationMs = tagDurations[tag.id] ?: 0L
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpen(tag) }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(tag.name, style = MaterialTheme.typography.titleMedium)
                        Text(
                            when {
                                tag.isAutomatic -> "автоматический · ${formatSongCount(count, durationMs)}"
                                RatingTags.isRatingTag(tag.name) -> "оценка · ${formatSongCount(count, durationMs)}"
                                else -> formatSongCount(count, durationMs)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (!tag.isSystem) {
                        val pinned = tag.id in LocalAppSettings.current.pinnedTagIds
                        IconButton(onClick = {
                            performAppHaptic()
                            viewModel.setTagPinned(tag.id, !pinned)
                        }) {
                            Icon(
                                if (pinned) Icons.Default.Star else Icons.Default.StarBorder,
                                contentDescription = if (pinned) "Открепить тег" else "Закрепить тег",
                            )
                        }
                        IconButton(onClick = { deleting = tag }) {
                            Icon(Icons.Default.Delete, contentDescription = "Удалить тег")
                        }
                    }
                }
            }
        }
        if (showLetters) {
            LetterRail(tagListState, marks, bottomPadding = 72.dp)
        }
        }
        }
        }
        FloatingActionButton(
            onClick = { creating = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
        ) {
            Icon(Icons.Default.Add, contentDescription = "Создать тег")
        }
    }
    if (creating) {
        NameDialog(
            title = "Новый тег",
            onDismiss = { creating = false },
            onConfirm = {
                viewModel.createTag(it)
                creating = false
            },
        )
    }
    deleting?.let { tag ->
        ConfirmDialog(
            title = "Удалить тег?",
            text = "Тег «${tag.name}» будет снят со всех песен.",
            onDismiss = { deleting = null },
            onConfirm = {
                viewModel.deleteTag(tag.id)
                deleting = null
            },
        )
    }
    if (merging) {
        MergeTagsDialog(
            tags = state.tags.filter { !it.isSystem && !it.isAutomatic && !RatingTags.isRatingTag(it.name) },
            onDismiss = { merging = false },
            onConfirm = { keepId, dropId ->
                viewModel.mergeUserTags(keepId, dropId)
                merging = false
            },
        )
    }
}

@Composable
internal fun ArtistSongsScreen(
    artist: String,
    state: PlayerUiState,
    viewModel: PlayerViewModel,
    onSongClick: (List<Song>, Song) -> Unit,
    onSongMenu: (Song) -> Unit,
    onExport: (List<Song>) -> Unit,
    onTagSongs: (List<Song>) -> Unit,
    onUntagSongs: (List<Song>) -> Unit,
) {
    val artistSongs = remember(state.songs, artist) {
        MusicLibrary.songsByArtist(state.songs, artist).sortedBy { it.title.lowercase() }
    }
    var sorting by remember { mutableStateOf(false) }
    var songOrder by remember(artist) { mutableStateOf<List<Long>?>(null) }
    var letterSort by remember(artist) { mutableStateOf<SongSortKey?>(null) }
    val songListState = rememberLazyListState()
    LaunchedEffect(songOrder) {
        if (songOrder != null) songListState.scrollToItem(0)
    }
    val songs = songOrder?.let { order ->
        val byId = artistSongs.associateBy { it.id }
        val kept = order.mapNotNull { byId[it] }
        val keptIds = kept.map { it.id }.toSet()
        kept + artistSongs.filter { it.id !in keptIds }
    } ?: artistSongs
    val showUnavailable = LocalAppSettings.current.showUnavailableSongs
    val unavailableIds = LocalUnavailableSongs.current
    val shownSongs = remember(songs, showUnavailable, unavailableIds) {
        displaySongs(songs, showUnavailable, unavailableIds)
    }
    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            Text(
                formatListSummary(
                    shownSongs,
                    state.currentSong?.id,
                    state.positionMs,
                    LocalAppSettings.current.showListRemainingTime,
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .testTag("list-actions"),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconAction(
                    onClick = {
                        songOrder = MusicLibrary.shuffleSongs(shownSongs, state.currentSong?.id).map { it.id }
                        letterSort = null
                    },
                    icon = Icons.Default.Shuffle,
                    description = "Перемешать",
                    enabled = shownSongs.size > 1,
                )
                IconAction(
                    onClick = { sorting = true },
                    icon = Icons.AutoMirrored.Filled.Sort,
                    description = "Сортировка",
                    enabled = shownSongs.size > 1,
                )
                TextButton(onClick = { onExport(shownSongs) }, enabled = shownSongs.isNotEmpty()) { FitText("В очередь") }
                TextButton(onClick = { onTagSongs(shownSongs) }, enabled = shownSongs.isNotEmpty()) { FitText("Тегировать") }
                TextButton(onClick = { onUntagSongs(shownSongs) }, enabled = shownSongs.isNotEmpty()) { FitText("Снять теги") }
                TextButton(
                    onClick = {
                        if (shownSongs.isNotEmpty()) viewModel.playSongs(shownSongs, shownSongs.first().id)
                    },
                    enabled = shownSongs.isNotEmpty(),
                ) { FitText("Играть") }
            }
        }
        Box(Modifier.weight(1f).fillMaxWidth()) {
            if (shownSongs.isEmpty()) {
                EmptyHint("Нет песен этого исполнителя")
            } else {
                SongList(
                    songs = shownSongs,
                    songTags = state.songTags,
                    currentSongId = state.currentSong?.id,
                    onSongClick = { song -> onSongClick(shownSongs, song) },
                    onSongMenu = onSongMenu,
                    listState = songListState,
                    showJumpToCurrent = true,
                    letterOf = letterLabel(letterSort),
                )
            }
        }
    }
    if (sorting) {
        SortDialog(
            onDismiss = { sorting = false },
            onConfirm = { key, ascending ->
                songOrder = MusicLibrary.sortSongs(
                    shownSongs,
                    key,
                    ascending,
                    ratingOf = { song ->
                        RatingTags.sortKey(
                            state.songTags[song.id].orEmpty()
                                .firstOrNull { RatingTags.isRatingTag(it.name) }?.name
                                ?: RatingTags.NONE,
                        )
                    },
                ).map { it.id }
                letterSort = key
                sorting = false
            },
        )
    }
}

@Composable
internal fun AlbumSongsScreen(
    album: String,
    state: PlayerUiState,
    viewModel: PlayerViewModel,
    onSongClick: (List<Song>, Song) -> Unit,
    onSongMenu: (Song) -> Unit,
    onExport: (List<Song>) -> Unit,
    onTagSongs: (List<Song>) -> Unit,
    onUntagSongs: (List<Song>) -> Unit,
    onCreateStation: () -> Unit = {},
) {
    val albumSongs = remember(state.songs, album) {
        MusicLibrary.songsByAlbum(state.songs, album).sortedBy { it.title.lowercase() }
    }
    var sorting by remember { mutableStateOf(false) }
    var songOrder by remember(album) { mutableStateOf<List<Long>?>(null) }
    var letterSort by remember(album) { mutableStateOf<SongSortKey?>(null) }
    val songListState = rememberLazyListState()
    LaunchedEffect(songOrder) {
        if (songOrder != null) songListState.scrollToItem(0)
    }
    val songs = songOrder?.let { order ->
        val byId = albumSongs.associateBy { it.id }
        val kept = order.mapNotNull { byId[it] }
        val keptIds = kept.map { it.id }.toSet()
        kept + albumSongs.filter { it.id !in keptIds }
    } ?: albumSongs
    val showUnavailable = LocalAppSettings.current.showUnavailableSongs
    val unavailableIds = LocalUnavailableSongs.current
    val shownSongs = remember(songs, showUnavailable, unavailableIds) {
        displaySongs(songs, showUnavailable, unavailableIds)
    }
    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            Text(
                formatListSummary(
                    shownSongs,
                    state.currentSong?.id,
                    state.positionMs,
                    LocalAppSettings.current.showListRemainingTime,
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconAction(
                    onClick = {
                        songOrder = MusicLibrary.shuffleSongs(shownSongs, state.currentSong?.id).map { it.id }
                        letterSort = null
                    },
                    icon = Icons.Default.Shuffle,
                    description = "Перемешать",
                    enabled = shownSongs.size > 1,
                )
                IconAction(
                    onClick = { sorting = true },
                    icon = Icons.AutoMirrored.Filled.Sort,
                    description = "Сортировка",
                    enabled = shownSongs.size > 1,
                )
                TextButton(onClick = onCreateStation, enabled = shownSongs.isNotEmpty()) { FitText("Станция") }
                TextButton(onClick = { onExport(shownSongs) }, enabled = shownSongs.isNotEmpty()) { FitText("В очередь") }
                TextButton(onClick = { onTagSongs(shownSongs) }, enabled = shownSongs.isNotEmpty()) { FitText("Тегировать") }
                TextButton(onClick = { onUntagSongs(shownSongs) }, enabled = shownSongs.isNotEmpty()) { FitText("Снять теги") }
                TextButton(
                    onClick = {
                        if (shownSongs.isNotEmpty()) viewModel.playSongs(shownSongs, shownSongs.first().id)
                    },
                    enabled = shownSongs.isNotEmpty(),
                ) { FitText("Играть") }
            }
        }
        Box(Modifier.weight(1f).fillMaxWidth()) {
            if (shownSongs.isEmpty()) {
                EmptyHint("Нет песен этого альбома")
            } else {
                SongList(
                    songs = shownSongs,
                    songTags = state.songTags,
                    currentSongId = state.currentSong?.id,
                    onSongClick = { song -> onSongClick(shownSongs, song) },
                    onSongMenu = onSongMenu,
                    listState = songListState,
                    showJumpToCurrent = true,
                    letterOf = letterLabel(letterSort),
                )
            }
        }
    }
    if (sorting) {
        SortDialog(
            onDismiss = { sorting = false },
            onConfirm = { key, ascending ->
                songOrder = MusicLibrary.sortSongs(
                    shownSongs,
                    key,
                    ascending,
                    ratingOf = { song ->
                        RatingTags.sortKey(
                            state.songTags[song.id].orEmpty()
                                .firstOrNull { RatingTags.isRatingTag(it.name) }?.name
                                ?: RatingTags.NONE,
                        )
                    },
                ).map { it.id }
                letterSort = key
                sorting = false
            },
        )
    }
}

@Composable
internal fun TagDetailScreen(
    tagId: Long,
    state: PlayerUiState,
    viewModel: PlayerViewModel,
    onSongClick: (List<Song>, Song) -> Unit,
    onSongMenu: (Song) -> Unit,
    onExport: (List<Song>) -> Unit,
    onTagSongs: (List<Song>) -> Unit,
    onUntagSongs: (List<Song>) -> Unit,
    onCreateStation: (Tag) -> Unit,
    onAssignSongs: () -> Unit = {},
) {
    val tag = state.tags.firstOrNull { it.id == tagId }
    val taggedSongs = remember(state.songs, state.songTags, tagId) {
        SongLists.taggedSongs(state.songs, state.songTags, tagId)
    }
    var sorting by remember { mutableStateOf(false) }
    var songOrder by remember(tagId) { mutableStateOf<List<Long>?>(null) }
    var letterSort by remember(tagId) { mutableStateOf<SongSortKey?>(null) }
    val songListState = rememberLazyListState()
    LaunchedEffect(songOrder) {
        if (songOrder != null) songListState.scrollToItem(0)
    }
    val songs = songOrder?.let { order ->
        val byId = taggedSongs.associateBy { it.id }
        val kept = order.mapNotNull { byId[it] }
        val keptIds = kept.map { it.id }.toSet()
        kept + taggedSongs.filter { it.id !in keptIds }
    } ?: taggedSongs
    val showUnavailable = LocalAppSettings.current.showUnavailableSongs
    val unavailableIds = LocalUnavailableSongs.current
    val shownSongs = remember(songs, showUnavailable, unavailableIds) {
        displaySongs(
            songs,
            showUnavailable,
            unavailableIds,
        )
    }

    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            Text(
                formatListSummary(
                    shownSongs,
                    state.currentSong?.id,
                    state.positionMs,
                    LocalAppSettings.current.showListRemainingTime,
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconAction(
                    onClick = {
                        songOrder = MusicLibrary.shuffleSongs(shownSongs, state.currentSong?.id).map { it.id }
                        letterSort = null
                    },
                    icon = Icons.Default.Shuffle,
                    description = "Перемешать",
                    enabled = shownSongs.size > 1,
                )
                IconAction(
                    onClick = { sorting = true },
                    icon = Icons.AutoMirrored.Filled.Sort,
                    description = "Сортировка",
                    enabled = shownSongs.size > 1,
                )
                TextButton(
                    onClick = { tag?.let(onCreateStation) },
                    enabled = tag != null && shownSongs.isNotEmpty(),
                ) { FitText("Станция") }
                TextButton(onClick = { onExport(shownSongs) }, enabled = shownSongs.isNotEmpty()) { FitText("В очередь") }
                TextButton(onClick = { onTagSongs(shownSongs) }, enabled = shownSongs.isNotEmpty()) { FitText("Тегировать") }
                TextButton(onClick = { onUntagSongs(shownSongs) }, enabled = shownSongs.isNotEmpty()) { FitText("Снять теги") }
                TextButton(
                    onClick = {
                        if (shownSongs.isNotEmpty()) viewModel.playSongs(shownSongs, shownSongs.first().id)
                    },
                    enabled = shownSongs.isNotEmpty(),
                ) { FitText("Играть") }
            }
        }
        Box(Modifier.weight(1f).fillMaxWidth()) {
            if (shownSongs.isEmpty()) {
                val canAssign = tag != null &&
                    !tag.isSystem &&
                    !tag.isAutomatic &&
                    !RatingTags.isRatingTag(tag.name)
                EmptyHint(
                    "Нет песен с этим тегом",
                    actionLabel = if (canAssign) "Назначить песни" else null,
                    onAction = if (canAssign) onAssignSongs else null,
                )
            } else {
                SongList(
                    songs = shownSongs,
                    songTags = state.songTags,
                    currentSongId = state.currentSong?.id,
                    onSongClick = { song -> onSongClick(shownSongs, song) },
                    onSongMenu = onSongMenu,
                    listState = songListState,
                    showJumpToCurrent = true,
                    letterOf = letterLabel(letterSort),
                )
            }
        }
    }
    if (sorting) {
        SortDialog(
            onDismiss = { sorting = false },
            onConfirm = { key, ascending ->
                songOrder = MusicLibrary.sortSongs(
                    shownSongs,
                    key,
                    ascending,
                    ratingOf = { song ->
                        RatingTags.sortKey(
                            state.songTags[song.id].orEmpty()
                                .firstOrNull { RatingTags.isRatingTag(it.name) }?.name
                                ?: RatingTags.NONE,
                        )
                    },
                ).map { it.id }
                letterSort = key
                sorting = false
            },
        )
    }
}

@Composable
internal fun QueuesScreen(
    state: PlayerUiState,
    viewModel: PlayerViewModel,
    onOpenQueue: (PlaybackQueue) -> Unit,
    onRefreshPage: () -> Unit = {},
) {
    var creatingQueue by remember { mutableStateOf(false) }
    var combining by remember { mutableStateOf(false) }
    var pendingQueueDelete by remember { mutableStateOf<PlaybackQueue?>(null) }
    var pendingQueueShuffle by remember { mutableStateOf<PlaybackQueue?>(null) }
    var queueSort by rememberSaveable { mutableStateOf(PlaylistSort.SAVED) }
    var queueSortAscending by rememberSaveable { mutableStateOf(true) }
    val confirmQueueShuffle = LocalAppSettings.current.confirmQueueShuffle
    val showUnavailable = LocalAppSettings.current.showUnavailableSongs
    val unavailableIds = LocalUnavailableSongs.current
    val pinnedQueueIdsNow = LocalAppSettings.current.pinnedQueueIds
    val queuePinsAtVisit = remember { pinnedQueueIdsNow }
    val songsById = remember(state.songs) { state.songs.associateBy { it.id } }
    val clock by viewModel.clock.collectAsStateWithLifecycle()
    val listedIds = { ids: List<Long> ->
        if (showUnavailable) {
            ids
        } else {
            ids.filter { it !in unavailableIds }
        }
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Spacer(Modifier.weight(1f))
                TextButton(
                    onClick = { combining = true },
                    enabled = state.queues.size >= 2,
                ) { Text("Операции") }
            }
            PlaylistSortRow(
                sort = queueSort,
                ascending = queueSortAscending,
                onSort = { queueSort = it },
                onToggleOrder = { queueSortAscending = !queueSortAscending },
            )
            val pinnedQueueIds = LocalAppSettings.current.pinnedQueueIds
            val shownQueues = remember(
                state.queues,
                queuePinsAtVisit,
                queueSort,
                queueSortAscending,
                songsById,
                showUnavailable,
                unavailableIds,
            ) {
                val pinned = PinOrder.first(state.queues, queuePinsAtVisit) { it.id }
                PlaylistOrder.sorted(
                    items = pinned,
                    sort = queueSort,
                    ascending = queueSortAscending,
                    pinned = { it.id in queuePinsAtVisit },
                    name = { it.name },
                    count = { listedIds(it.songIds).size },
                    durationMs = { idsDurationMs(listedIds(it.songIds), songsById) },
                )
            }
            val fallbackQueueStepPx = with(LocalDensity.current) { 96.dp.toPx() }
            val latestQueues = rememberUpdatedState(shownQueues)
            val pinnedQueueCount = shownQueues.count { it.id in queuePinsAtVisit.toSet() }
            val queueListState = rememberLazyListState()
            ListPullRefresh(
                onRefresh = onRefreshPage,
                modifier = Modifier.weight(1f).fillMaxWidth(),
            ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                state = queueListState,
                contentPadding = PaddingValues(bottom = 88.dp),
            ) {
                itemsIndexed(shownQueues, key = { _, queue -> queue.id }) { _, queue ->
                    val active = state.playbackKind == PlaybackKind.QUEUE &&
                        queue.id == state.activeQueueId
                    var dragged by remember(queue.id) { mutableFloatStateOf(0f) }
                    var rowHeightPx by remember(queue.id) { mutableFloatStateOf(fallbackQueueStepPx) }
                    val rowStep = rememberUpdatedState(rowHeightPx.coerceAtLeast(1f))
                    val queuePinned = queue.id in pinnedQueueIds
                    PlaylistListRow(
                        name = queue.name,
                        info = buildString {
                            append(
                                formatSongCount(
                                    listedIds(queue.songIds).size,
                                    idsDurationMs(listedIds(queue.songIds), songsById),
                                ),
                            )
                            if (queue.isSearchQueue) append(" · поиск")
                            if (queue.isRecentQueue) append(" · недавние")
                            if (active) append(" · активна")
                            val currentSong = queue.songIds.getOrNull(queue.currentIndex)?.let(songsById::get)
                            if (currentSong != null) {
                                append(" · ")
                                append(currentSong.title)
                            }
                            if (queue.songIds.isNotEmpty()) {
                                val positionMs = if (active) clock.positionMs else queue.positionMs
                                append(" · ${formatDuration(positionMs)}")
                            }
                        },
                        active = active,
                        dragDescription = "Переместить очередь",
                        onOpen = { onOpenQueue(queue) },
                        onRowHeight = { rowHeightPx = it },
                        dragModifier = if (queueSort != PlaylistSort.SAVED) {
                            Modifier
                        } else {
                            Modifier.pointerInput(queue.id) {
                                detectVerticalDragGestures(
                                    onDragEnd = { dragged = 0f },
                                    onDragCancel = { dragged = 0f },
                                    onVerticalDrag = { change, amount ->
                                        change.consume()
                                        dragged += amount
                                        val step = rowStep.value
                                        val shift = (dragged / step).toInt()
                                        if (shift == 0) return@detectVerticalDragGestures
                                        val queues = latestQueues.value
                                        val from = queues.indexOfFirst { it.id == queue.id }
                                        val pinned = pinnedQueueCount
                                        val low = if (from < pinned) 0 else pinned
                                        val high = if (from < pinned) (pinned - 1).coerceAtLeast(0) else queues.lastIndex
                                        val target = (from + shift).coerceIn(low, high)
                                        if (from >= 0 && target != from) {
                                            val next = queues.toMutableList()
                                            next.add(target, next.removeAt(from))
                                            viewModel.reorderQueues(next.map { it.id })
                                            dragged -= shift * step
                                        }
                                    },
                                )
                            }
                        },
                    ) {
                        IconButton(onClick = {
                            performAppHaptic()
                            viewModel.setQueuePinned(queue.id, !queuePinned)
                        }) {
                            Icon(
                                if (queuePinned) Icons.Default.Star else Icons.Default.StarBorder,
                                contentDescription = if (queuePinned) "Открепить очередь" else "Закрепить очередь",
                            )
                        }
                        IconButton(
                            onClick = {
                                if (confirmQueueShuffle && listedIds(queue.songIds).size > 1) {
                                    pendingQueueShuffle = queue
                                } else {
                                    viewModel.shuffleQueue(queue.id)
                                }
                            },
                            enabled = listedIds(queue.songIds).size > 1,
                        ) {
                            Icon(Icons.Default.Shuffle, contentDescription = "Перемешать")
                        }
                        IconButton(
                            onClick = {
                                if (queue.songIds.isEmpty()) {
                                    viewModel.deleteQueue(queue.id)
                                } else {
                                    pendingQueueDelete = queue
                                }
                            },
                            enabled = !queue.isSearchQueue && !queue.isRecentQueue && state.queues.size > 1,
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Удалить")
                        }
                        TextButton(
                            onClick = { viewModel.playQueue(queue.id) },
                            enabled = listedIds(queue.songIds).isNotEmpty(),
                        ) {
                            Text(if (active) "Слушать" else "Включить")
                        }
                    }
                }
            }
            }
        }
        FloatingActionButton(
            onClick = { creatingQueue = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
        ) {
            Icon(Icons.Default.Add, contentDescription = "Создать очередь")
        }
    }
    if (creatingQueue) {
        NameDialog(
            title = "Новая очередь",
            onDismiss = { creatingQueue = false },
            onConfirm = {
                viewModel.createQueue(it)
                creatingQueue = false
            },
        )
    }
    if (combining) {
        CombineQueuesDialog(
            queues = state.queues,
            songs = state.songs,
            onDismiss = { combining = false },
            onConfirm = { leftId, rightId, op, name ->
                viewModel.combineQueues(leftId, rightId, op, name)
                combining = false
            },
        )
    }
    pendingQueueDelete?.let { queue ->
        ConfirmDialog(
            title = "Удалить очередь?",
            text = "Очередь «${queue.name}» не пуста. Удалить её?",
            onDismiss = { pendingQueueDelete = null },
            onConfirm = {
                viewModel.deleteQueue(queue.id)
                pendingQueueDelete = null
            },
        )
    }
    pendingQueueShuffle?.let { queue ->
        ConfirmDialog(
            title = "Перемешать очередь?",
            text = "Порядок песен в очереди «${queue.name}» изменится.",
            confirmLabel = "Перемешать",
            onDismiss = { pendingQueueShuffle = null },
            onConfirm = {
                viewModel.shuffleQueue(queue.id)
                pendingQueueShuffle = null
            },
        )
    }
}

@Composable
internal fun StationsScreen(
    state: PlayerUiState,
    viewModel: PlayerViewModel,
    onOpenStation: (Station) -> Unit,
    onRefreshPage: () -> Unit = {},
) {
    var pendingStationDelete by remember { mutableStateOf<Station?>(null) }
    var stationSort by rememberSaveable { mutableStateOf(PlaylistSort.SAVED) }
    var stationSortAscending by rememberSaveable { mutableStateOf(true) }
    val showUnavailable = LocalAppSettings.current.showUnavailableSongs
    val unavailableIds = LocalUnavailableSongs.current
    val pinnedStationIdsNow = LocalAppSettings.current.pinnedStationIds
    val songsById = remember(state.songs) { state.songs.associateBy { it.id } }
    val stationPinsAtVisit = remember { pinnedStationIdsNow }
    val listedIds = { station: Station ->
        if (station.filter.unavailableOnly || showUnavailable) {
            station.songIds
        } else {
            station.songIds.filter { it !in unavailableIds }
        }
    }

    Box(Modifier.fillMaxSize()) {
        if (state.stations.isEmpty()) {
            ListPullRefresh(
                onRefresh = onRefreshPage,
                modifier = Modifier.fillMaxSize(),
            ) {
                PullRefreshEmpty {
                    EmptyHint("Станций пока нет. Сохраните поиск как станцию.")
                }
            }
        } else {
            Column(Modifier.fillMaxSize()) {
            val pinnedStationIds = LocalAppSettings.current.pinnedStationIds
            PlaylistSortRow(
                sort = stationSort,
                ascending = stationSortAscending,
                onSort = { stationSort = it },
                onToggleOrder = { stationSortAscending = !stationSortAscending },
            )
            val shownStations = remember(
                state.stations,
                stationPinsAtVisit,
                stationSort,
                stationSortAscending,
                songsById,
                showUnavailable,
                unavailableIds,
            ) {
                val pinned = PinOrder.first(state.stations, stationPinsAtVisit) { it.id }
                PlaylistOrder.sorted(
                    items = pinned,
                    sort = stationSort,
                    ascending = stationSortAscending,
                    pinned = { it.id in stationPinsAtVisit },
                    name = { it.name },
                    count = { listedIds(it).size },
                    durationMs = { idsDurationMs(listedIds(it), songsById) },
                )
            }
            val fallbackStationStepPx = with(LocalDensity.current) { 96.dp.toPx() }
            val latestStations = rememberUpdatedState(shownStations)
            val pinnedStationCount = shownStations.count { it.id in stationPinsAtVisit.toSet() }
            val stationListState = rememberLazyListState()
            ListPullRefresh(
                onRefresh = onRefreshPage,
                modifier = Modifier.weight(1f).fillMaxWidth(),
            ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                state = stationListState,
                contentPadding = PaddingValues(bottom = 88.dp),
            ) {
                itemsIndexed(shownStations, key = { _, station -> station.id }) { _, station ->
                    val active = state.playbackKind == PlaybackKind.STATION &&
                        station.id == state.activeStationId
                    var dragged by remember(station.id) { mutableFloatStateOf(0f) }
                    var rowHeightPx by remember(station.id) { mutableFloatStateOf(fallbackStationStepPx) }
                    val rowStep = rememberUpdatedState(rowHeightPx.coerceAtLeast(1f))
                    val stationPinned = station.id in pinnedStationIds
                    PlaylistListRow(
                        name = station.name,
                        info = buildString {
                            append(
                                formatSongCount(
                                    listedIds(station).size,
                                    idsDurationMs(listedIds(station), songsById),
                                ),
                            )
                            if (active) append(" · активна")
                            val currentSong = station.songIds.getOrNull(station.currentIndex)?.let(songsById::get)
                            if (currentSong != null) {
                                append(" · ")
                                append(currentSong.title)
                            }
                        },
                        active = active,
                        dragDescription = "Переместить станцию",
                        onOpen = { onOpenStation(station) },
                        onRowHeight = { rowHeightPx = it },
                        dragModifier = if (stationSort != PlaylistSort.SAVED) {
                            Modifier
                        } else {
                            Modifier.pointerInput(station.id) {
                                detectVerticalDragGestures(
                                    onDragEnd = { dragged = 0f },
                                    onDragCancel = { dragged = 0f },
                                    onVerticalDrag = { change, amount ->
                                        change.consume()
                                        dragged += amount
                                        val step = rowStep.value
                                        val shift = (dragged / step).toInt()
                                        if (shift == 0) return@detectVerticalDragGestures
                                        val stations = latestStations.value
                                        val from = stations.indexOfFirst { it.id == station.id }
                                        val pinned = pinnedStationCount
                                        val low = if (from < pinned) 0 else pinned
                                        val high = if (from < pinned) (pinned - 1).coerceAtLeast(0) else stations.lastIndex
                                        val target = (from + shift).coerceIn(low, high)
                                        if (from >= 0 && target != from) {
                                            val next = stations.toMutableList()
                                            next.add(target, next.removeAt(from))
                                            viewModel.reorderStations(next.map { it.id })
                                            dragged -= shift * step
                                        }
                                    },
                                )
                            }
                        },
                    ) {
                        IconButton(onClick = {
                            performAppHaptic()
                            viewModel.setStationPinned(station.id, !stationPinned)
                        }) {
                            Icon(
                                if (stationPinned) Icons.Default.Star else Icons.Default.StarBorder,
                                contentDescription = if (stationPinned) "Открепить станцию" else "Закрепить станцию",
                            )
                        }
                        IconButton(
                            onClick = { viewModel.shuffleStation(station.id) },
                            enabled = listedIds(station).size > 1,
                        ) {
                            Icon(Icons.Default.Shuffle, contentDescription = "Перемешать")
                        }
                        if (!station.isSystem) {
                            IconButton(onClick = { pendingStationDelete = station }) {
                                Icon(Icons.Default.Delete, contentDescription = "Удалить")
                            }
                        }
                        TextButton(
                            onClick = { viewModel.playStation(station.id) },
                            enabled = listedIds(station).isNotEmpty(),
                        ) {
                            Text(if (active) "Слушать" else "Включить")
                        }
                    }
                }
            }
            }
            }
        }
    }
    pendingStationDelete?.let { station ->
        ConfirmDialog(
            title = "Удалить станцию?",
            text = "Станция «${station.name}» будет удалена.",
            onDismiss = { pendingStationDelete = null },
            onConfirm = {
                viewModel.deleteStation(station.id)
                pendingStationDelete = null
            },
        )
    }
}

@Composable
private fun PlaylistSortRow(
    sort: PlaylistSort,
    ascending: Boolean,
    onSort: (PlaylistSort) -> Unit,
    onToggleOrder: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilterChip(
            selected = sort == PlaylistSort.SAVED,
            onClick = { onSort(PlaylistSort.SAVED) },
            label = { FitText("Сохранённый порядок") },
        )
        FilterChip(
            selected = sort == PlaylistSort.NAME,
            onClick = { onSort(PlaylistSort.NAME) },
            label = { FitText("По имени") },
        )
        FilterChip(
            selected = sort == PlaylistSort.COUNT,
            onClick = { onSort(PlaylistSort.COUNT) },
            label = { FitText("По числу песен") },
        )
        FilterChip(
            selected = sort == PlaylistSort.DURATION,
            onClick = { onSort(PlaylistSort.DURATION) },
            label = { FitText("По длительности") },
        )
        FilterChip(
            selected = true,
            onClick = onToggleOrder,
            label = {
                Icon(
                    if (ascending) Icons.Default.KeyboardArrowDown else Icons.Default.KeyboardArrowUp,
                    contentDescription = if (ascending) "По возрастанию" else "По убыванию",
                )
            },
        )
    }
}

@Composable
private fun PlaylistListRow(
    name: String,
    info: String,
    active: Boolean,
    dragDescription: String,
    onOpen: () -> Unit,
    onRowHeight: (Float) -> Unit,
    dragModifier: Modifier,
    actions: @Composable () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .onSizeChanged { onRowHeight(it.height.toFloat().coerceAtLeast(1f)) }
            .clickable(onClick = onOpen)
            .background(
                if (active) MaterialTheme.colorScheme.surfaceVariant
                else MaterialTheme.colorScheme.background,
            )
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .padding(end = 4.dp)
                .then(dragModifier),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Default.DragHandle,
                contentDescription = dragDescription,
                modifier = Modifier.padding(8.dp),
            )
        }
        Column(Modifier.weight(1f)) {
            MarqueeText(
                name,
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.titleMedium,
            )
            MarqueeText(
                info,
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                actions()
            }
        }
    }
}

@Composable
internal fun QueueDetailScreen(
    queueId: Int,
    state: PlayerUiState,
    viewModel: PlayerViewModel,
    onSongClick: (Song) -> Unit,
    onSongMenu: (Song) -> Unit,
    onExportToDisk: () -> Unit,
    onTagSongs: (List<Song>) -> Unit,
    onUntagSongs: (List<Song>) -> Unit,
    onFindSongs: () -> Unit = {},
    onOpenStations: () -> Unit = {},
) {
    val queue = state.queues.firstOrNull { it.id == queueId }
    val songs = remember(queue?.songIds, state.songs) {
        SongLists.songsForIds(queue?.songIds.orEmpty(), state.songs)
    }
    val showUnavailable = LocalAppSettings.current.showUnavailableSongs
    val unavailableIds = LocalUnavailableSongs.current
    val shownSongs = remember(songs, showUnavailable, unavailableIds) {
        displaySongs(
            songs,
            showUnavailable,
            unavailableIds,
        )
    }
    var copying by remember { mutableStateOf(false) }
    var sorting by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    var confirmClear by remember { mutableStateOf(false) }
    var confirmUpdate by remember { mutableStateOf(false) }
    var confirmShuffle by remember { mutableStateOf(false) }
    val confirmQueueShuffle = LocalAppSettings.current.confirmQueueShuffle
    val active = queueId == state.activeQueueId && state.playbackKind == PlaybackKind.QUEUE
    val searchQueue = queue?.isSearchQueue == true
    val recentQueue = queue?.isRecentQueue == true
    var letterSort by remember(queueId) { mutableStateOf<SongSortKey?>(null) }
    val listState = rememberLazyListState()
    val playingIndex = if (active) shownSongs.indexOfFirst { it.id == state.currentSong?.id } else -1
    var holdStartAfterSort by remember(queueId) { mutableStateOf(false) }
    var songIdsBeforeSort by remember(queueId) { mutableStateOf<List<Long>?>(null) }
    var openedOnCurrent by remember(queueId) { mutableStateOf(false) }
    LaunchedEffect(queueId, playingIndex, shownSongs.size) {
        if (holdStartAfterSort) return@LaunchedEffect
        if (!openedOnCurrent) {
            if (shownSongs.isEmpty()) return@LaunchedEffect
            if (playingIndex >= 0) {
                listState.scrollToItem(playingIndex)
            }
            openedOnCurrent = true
            return@LaunchedEffect
        }
        if (playingIndex >= 0) {
            listState.revealItemFully(playingIndex)
        }
    }
    KeepListAtStartAfterSort(
        active = holdStartAfterSort,
        songIds = queue?.songIds.orEmpty(),
        idsBeforeSort = songIdsBeforeSort,
        listState = listState,
        onFinished = { holdStartAfterSort = false },
    )

    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            Text(
                formatListSummary(
                    shownSongs,
                    state.currentSong?.id,
                    state.positionMs,
                    LocalAppSettings.current.showListRemainingTime,
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                when {
                    searchQueue && active -> "Очередь поиска · активна"
                    searchQueue -> "Сюда попадают песни, выбранные в поиске"
                    recentQueue && active -> "Недавно прослушанные · активна"
                    recentQueue -> "Сюда попадают последние прослушанные песни"
                    active -> "Активная очередь"
                    else -> "Можно переключиться без потери прогресса"
                },
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Row(
            Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 8.dp)
                .testTag("list-actions"),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(
                onClick = { viewModel.playQueue(queueId) },
                enabled = shownSongs.isNotEmpty(),
            ) { FitText("Включить") }
            IconAction(
                onClick = {
                    letterSort = null
                    if (confirmQueueShuffle && shownSongs.size > 1) {
                        confirmShuffle = true
                    } else {
                        viewModel.shuffleQueue(queueId)
                    }
                },
                icon = Icons.Default.Shuffle,
                description = "Перемешать",
                enabled = shownSongs.size > 1,
            )
            TextButton(
                onClick = { onTagSongs(shownSongs) },
                enabled = shownSongs.isNotEmpty(),
            ) { FitText("Тегировать") }
            TextButton(
                onClick = { onUntagSongs(shownSongs) },
                enabled = shownSongs.isNotEmpty(),
            ) { FitText("Снять теги") }
            MoreActions { dismiss ->
                DropdownMenuItem(
                    text = { Text("На диск") },
                    enabled = shownSongs.isNotEmpty(),
                    onClick = {
                        dismiss()
                        onExportToDisk()
                    },
                )
                DropdownMenuItem(
                    text = { Text("Копировать") },
                    onClick = {
                        dismiss()
                        copying = true
                    },
                )
                if (!searchQueue) {
                    DropdownMenuItem(
                        text = { Text("Обновить") },
                        enabled = state.visibleSongs.isNotEmpty(),
                        onClick = {
                            dismiss()
                            if (queue?.songIds.isNullOrEmpty()) {
                                viewModel.updateQueueFromSearch(queueId)
                            } else {
                                confirmUpdate = true
                            }
                        },
                    )
                }
                DropdownMenuItem(
                    text = { Text("Сортировка") },
                    enabled = shownSongs.size > 1,
                    onClick = {
                        dismiss()
                        sorting = true
                    },
                )
                DropdownMenuItem(
                    text = { Text("Очистить") },
                    onClick = {
                        dismiss()
                        if (songs.isEmpty()) viewModel.clearQueue(queueId) else confirmClear = true
                    },
                )
                DropdownMenuItem(
                    text = { Text("Удалить") },
                    enabled = !searchQueue && !recentQueue && state.queues.size > 1,
                    onClick = {
                        dismiss()
                        if (songs.isEmpty()) viewModel.deleteQueue(queueId) else confirmDelete = true
                    },
                )
            }
        }
        Box(Modifier.weight(1f).fillMaxWidth()) {
            if (shownSongs.isEmpty()) {
                if (songs.isEmpty()) {
                    val emptyActions = buildList {
                        add("Найти песни" to onFindSongs)
                        if (HiddenTabs.visible(LocalAppSettings.current.hiddenTabs, HiddenTabs.STATIONS)) {
                            add("Открыть станции" to onOpenStations)
                        }
                    }
                    EmptyHint(
                        "Очередь пуста",
                        actions = emptyActions,
                    )
                } else {
                    EmptyHint("Нет песен по текущему фильтру")
                }
            } else {
                QueueSongList(
                    songs = shownSongs,
                    songTags = state.songTags,
                    currentSongId = if (active) state.currentSong?.id else null,
                    onSongClick = onSongClick,
                    onSongMenu = onSongMenu,
                    listState = listState,
                    letterOf = letterLabel(letterSort),
                    onMove = { from, to ->
                        letterSort = null
                        val ids = queue?.songIds.orEmpty()
                        val realFrom = ids.indexOf(shownSongs[from].id)
                        val realTo = ids.indexOf(shownSongs[to].id)
                        if (realFrom >= 0 && realTo >= 0) {
                            viewModel.moveQueueSong(queueId, realFrom, realTo)
                        }
                    },
                    onRemove = { song -> viewModel.removeFromQueue(queueId, song.id) },
                    showJumpToCurrent = active,
                )
            }
        }
    }
    if (copying && queue != null) {
        NameDialog(
            title = "Копия очереди",
            initial = "Копия ${queue.name}".take(64),
            onDismiss = { copying = false },
            onConfirm = {
                viewModel.copyQueue(queue.id, it)
                copying = false
            },
        )
    }
    if (sorting) {
        SortDialog(
            onDismiss = { sorting = false },
            onConfirm = { key, ascending ->
                songIdsBeforeSort = queue?.songIds
                holdStartAfterSort = true
                viewModel.sortQueue(queueId, key, ascending)
                letterSort = key
                sorting = false
            },
        )
    }
    if (confirmUpdate) {
        ConfirmDialog(
            title = "Заменить очередь?",
            text = "Очередь «${queue?.name.orEmpty()}» не пуста. Заменить её текущим поиском?",
            onDismiss = { confirmUpdate = false },
            confirmLabel = "Заменить",
            onConfirm = {
                viewModel.updateQueueFromSearch(queueId)
                confirmUpdate = false
            },
        )
    }
    if (confirmClear) {
        ConfirmDialog(
            title = "Очистить очередь?",
            text = "Очередь «${queue?.name.orEmpty()}» не пуста. Очистить её?",
            onDismiss = { confirmClear = false },
            confirmLabel = "Очистить",
            onConfirm = {
                viewModel.clearQueue(queueId)
                confirmClear = false
            },
        )
    }
    if (confirmShuffle) {
        ConfirmDialog(
            title = "Перемешать очередь?",
            text = "Порядок песен в очереди «${queue?.name.orEmpty()}» изменится.",
            confirmLabel = "Перемешать",
            onDismiss = { confirmShuffle = false },
            onConfirm = {
                viewModel.shuffleQueue(queueId)
                confirmShuffle = false
            },
        )
    }
    if (confirmDelete) {
        ConfirmDialog(
            title = "Удалить очередь?",
            text = "Очередь «${queue?.name.orEmpty()}» не пуста. Удалить её?",
            onDismiss = { confirmDelete = false },
            onConfirm = {
                viewModel.deleteQueue(queueId)
                confirmDelete = false
            },
        )
    }
}

@Composable
internal fun StationDetailScreen(
    stationId: Long,
    state: PlayerUiState,
    viewModel: PlayerViewModel,
    onSongClick: (Song) -> Unit,
    onSongMenu: (Song) -> Unit,
    onExportToDisk: () -> Unit,
    onExportToQueue: (List<Song>) -> Unit,
    onTagSongs: (List<Song>) -> Unit,
    onUntagSongs: (List<Song>) -> Unit,
) {
    val station = state.stations.firstOrNull { it.id == stationId }
    val songs = remember(station?.songIds, state.songs) {
        SongLists.songsForIds(station?.songIds.orEmpty(), state.songs)
    }
    val showUnavailable = LocalAppSettings.current.showUnavailableSongs
    val unavailableIds = LocalUnavailableSongs.current
    val keepUnavailable = station?.filter?.unavailableOnly == true
    val shownSongs = remember(songs, showUnavailable, unavailableIds, keepUnavailable) {
        displaySongs(
            songs,
            showUnavailable || keepUnavailable,
            unavailableIds,
        )
    }
    var copying by remember { mutableStateOf(false) }
    var sorting by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    var editingFilter by remember { mutableStateOf(false) }
    var letterSort by remember(stationId) { mutableStateOf<SongSortKey?>(null) }
    val active = stationId == state.activeStationId && state.playbackKind == PlaybackKind.STATION
    val listState = rememberLazyListState()
    val playingIndex = if (active) shownSongs.indexOfFirst { it.id == state.currentSong?.id } else -1
    var holdStartAfterSort by remember(stationId) { mutableStateOf(false) }
    var songIdsBeforeSort by remember(stationId) { mutableStateOf<List<Long>?>(null) }
    var openedOnCurrent by remember(stationId) { mutableStateOf(false) }

    LaunchedEffect(stationId) {
        viewModel.openStation(stationId)
    }
    LaunchedEffect(stationId, playingIndex, shownSongs.size) {
        if (holdStartAfterSort) return@LaunchedEffect
        if (!openedOnCurrent) {
            if (shownSongs.isEmpty()) return@LaunchedEffect
            if (playingIndex >= 0) {
                listState.scrollToItem(playingIndex)
            }
            openedOnCurrent = true
            return@LaunchedEffect
        }
        if (playingIndex >= 0) {
            listState.revealItemFully(playingIndex)
        }
    }
    KeepListAtStartAfterSort(
        active = holdStartAfterSort,
        songIds = station?.songIds.orEmpty(),
        idsBeforeSort = songIdsBeforeSort,
        listState = listState,
        onFinished = { holdStartAfterSort = false },
    )

    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            Text(
                formatListSummary(
                    shownSongs,
                    state.currentSong?.id,
                    state.positionMs,
                    LocalAppSettings.current.showListRemainingTime,
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            MarqueeText(
                stationFilterLabel(station, state.tags),
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        Row(
            Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (station?.isSystem != true) {
                TextButton(onClick = { editingFilter = true }) { FitText("Параметры") }
            }
            TextButton(
                onClick = { viewModel.playStation(stationId) },
                enabled = shownSongs.isNotEmpty(),
            ) { FitText("Включить") }
            IconAction(
                onClick = {
                    letterSort = null
                    viewModel.shuffleStation(stationId)
                },
                icon = Icons.Default.Shuffle,
                description = "Перемешать",
                enabled = shownSongs.size > 1,
            )
            TextButton(
                onClick = { onTagSongs(shownSongs) },
                enabled = shownSongs.isNotEmpty(),
            ) { FitText("Тегировать") }
            TextButton(
                onClick = { onUntagSongs(shownSongs) },
                enabled = shownSongs.isNotEmpty(),
            ) { FitText("Снять теги") }
            MoreActions { dismiss ->
                DropdownMenuItem(
                    text = { Text("На диск") },
                    enabled = shownSongs.isNotEmpty(),
                    onClick = {
                        dismiss()
                        onExportToDisk()
                    },
                )
                DropdownMenuItem(
                    text = { Text("Копировать") },
                    onClick = {
                        dismiss()
                        copying = true
                    },
                )
                DropdownMenuItem(
                    text = { Text("В очередь") },
                    enabled = shownSongs.isNotEmpty(),
                    onClick = {
                        dismiss()
                        onExportToQueue(shownSongs)
                    },
                )
                DropdownMenuItem(
                    text = { Text("Обновить") },
                    onClick = {
                        dismiss()
                        viewModel.refreshStation(stationId)
                    },
                )
                DropdownMenuItem(
                    text = { Text("Сортировка") },
                    enabled = shownSongs.size > 1,
                    onClick = {
                        dismiss()
                        sorting = true
                    },
                )
                if (station?.isSystem != true) {
                    DropdownMenuItem(
                        text = { Text("Удалить") },
                        onClick = {
                            dismiss()
                            confirmDelete = true
                        },
                    )
                }
            }
        }
        Box(Modifier.weight(1f).fillMaxWidth()) {
            if (shownSongs.isEmpty()) {
                EmptyHint("По сохранённому поиску песен нет")
            } else {
                SongList(
                    songs = shownSongs,
                    songTags = state.songTags,
                    currentSongId = if (active) state.currentSong?.id else null,
                    onSongClick = onSongClick,
                    onSongMenu = onSongMenu,
                    listState = listState,
                    emphasizePlaying = true,
                    showJumpToCurrent = active,
                    letterOf = letterLabel(letterSort),
                )
            }
        }
    }
    if (copying && station != null) {
        NameDialog(
            title = "Копия станции",
            initial = "${station.name} копия",
            onDismiss = { copying = false },
            onConfirm = {
                viewModel.copyStation(station.id, it)
                copying = false
            },
        )
    }
    if (sorting) {
        SortDialog(
            onDismiss = { sorting = false },
            onConfirm = { key, ascending ->
                songIdsBeforeSort = station?.songIds
                holdStartAfterSort = true
                viewModel.sortStation(stationId, key, ascending)
                letterSort = key
                sorting = false
            },
        )
    }
    if (editingFilter && station != null && !station.isSystem) {
        StationFilterDialog(
            filter = station.filter,
            tags = state.tags,
            onDismiss = { editingFilter = false },
            onConfirm = { filter ->
                viewModel.updateStationFilter(station.id, filter)
                editingFilter = false
            },
        )
    }
    if (confirmDelete) {
        ConfirmDialog(
            title = "Удалить станцию?",
            text = "Станция «${station?.name.orEmpty()}» будет удалена.",
            onDismiss = { confirmDelete = false },
            onConfirm = {
                viewModel.deleteStation(stationId)
                confirmDelete = false
            },
        )
    }
}

@Composable
internal fun FoldersScreen(
    state: PlayerUiState,
    viewModel: PlayerViewModel,
    onSongClick: (List<Song>, Song) -> Unit,
    onSongMenu: (Song) -> Unit,
    onScreenTitle: (String) -> Unit,
    onRequestPermission: () -> Unit,
) {
    val scanUi by viewModel.scanUi.collectAsStateWithLifecycle()
    val savedFolder = LocalAppSettings.current.lastOpenedFolder
    var folder by remember { mutableStateOf(savedFolder) }
    var folderQuery by rememberSaveable { mutableStateOf("") }
    var folderSort by rememberSaveable { mutableStateOf(FolderSortKey.NAME) }
    var folderAscending by rememberSaveable { mutableStateOf(true) }
    val folderListState = rememberLazyListState()
    val folderPositions = remember { mutableMapOf<String, Pair<Int, Int>>() }
    var lastFolder by rememberSaveable { mutableStateOf<String?>(null) }
    fun openFolder(path: String) {
        folderPositions[folder] = folderListState.firstVisibleItemIndex to
            folderListState.firstVisibleItemScrollOffset
        folder = path
    }
    ResetListScrollOnChange(folderSort, folderAscending) {
        if (folderListState.layoutInfo.totalItemsCount > 0) folderListState.scrollToItem(0)
    }
    var sortingFolders by remember { mutableStateOf(false) }
    var tagging by remember { mutableStateOf(false) }
    var untagging by remember { mutableStateOf(false) }
    val showUnavailable = LocalAppSettings.current.showUnavailableSongs
    val unavailableIds = LocalUnavailableSongs.current
    val foundFolders = remember(state.songs, folderQuery, showUnavailable, unavailableIds) {
        val source = displaySongs(state.songs, showUnavailable, unavailableIds)
        Folders.searchFolders(source, folderQuery)
    }
    val unsortedChildren = remember(state.songs, folder) { SongLists.childFolders(state.songs, folder) }
    val songs = remember(state.songs, folder, showUnavailable, unavailableIds, folderSort, folderAscending) {
        Folders.sortSongs(
            displaySongs(
                SongLists.folderSongs(state.songs, folder, recursive = false),
                showUnavailable,
                unavailableIds,
            ),
            folderSort,
            folderAscending,
        )
    }
    val allInFolder = remember(state.songs, folder, showUnavailable, unavailableIds) {
        displaySongs(
            SongLists.folderSongs(state.songs, folder, recursive = true),
            showUnavailable,
            unavailableIds,
        )
    }
    val childSongs = remember(unsortedChildren, state.songs, showUnavailable, unavailableIds) {
        unsortedChildren.associateWith { child ->
            displaySongs(
                SongLists.folderSongs(state.songs, child, recursive = true),
                showUnavailable,
                unavailableIds,
            )
        }
    }
    val children = remember(unsortedChildren, childSongs, folderSort, folderAscending) {
        val sorted = when (folderSort) {
            FolderSortKey.NAME -> unsortedChildren.sortedBy { Folders.name(it).lowercase() }
            FolderSortKey.SONG_COUNT -> unsortedChildren.sortedBy { childSongs[it]?.size ?: 0 }
            FolderSortKey.DURATION -> unsortedChildren.sortedBy { songsDurationMs(childSongs[it].orEmpty()) }
        }
        if (folderAscending) sorted else sorted.asReversed()
    }
    val importTagsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree(),
    ) { uri: Uri? ->
        if (uri != null) viewModel.importTagsFromTree(uri)
    }
    LaunchedEffect(folder) {
        onScreenTitle(if (folder.isEmpty()) "Папки" else Folders.normalize(folder))
        viewModel.setLastOpenedFolder(folder)
        if (folder.isNotEmpty()) viewModel.importTagsFromFolder(folder)
        val previous = lastFolder
        lastFolder = folder
        if (previous == null || previous == folder) return@LaunchedEffect
        val saved = folderPositions[folder]
        if (saved != null) {
            folderListState.scrollToItem(saved.first, saved.second)
        } else if (folderListState.layoutInfo.totalItemsCount > 0) {
            folderListState.scrollToItem(0)
        }
    }
    LaunchedEffect(state.loading, scanUi.scanning, state.songs, state.libraryFolders, folder) {
        if (state.loading || !state.listsReady || (scanUi.scanning && state.songs.isEmpty())) return@LaunchedEffect
        val path = Folders.normalize(folder)
        if (path.isEmpty()) return@LaunchedEffect
        val exists = path in state.libraryFolders || state.songs.any { song ->
            val songFolder = Folders.normalize(song.folder)
            songFolder == path || songFolder.startsWith("$path/")
        }
        if (!exists) openFolder("")
    }

    BackHandler(enabled = folder.isNotEmpty()) {
        openFolder(Folders.parent(folder))
    }

    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
        ) {
            if (folder.isNotEmpty()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { openFolder(Folders.parent(folder)) }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                    Row(
                        Modifier
                            .weight(1f)
                            .horizontalScroll(rememberScrollState()),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Folders.crumbs(folder).forEachIndexed { index, (label, path) ->
                            if (index > 0) {
                                Text(" / ", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(
                                label,
                                modifier = Modifier
                                    .clickable { openFolder(path) }
                                    .padding(vertical = 4.dp),
                                style = if (path == folder) {
                                    MaterialTheme.typography.titleMedium
                                } else {
                                    MaterialTheme.typography.bodyLarge
                                },
                                color = if (path == folder) {
                                    MaterialTheme.colorScheme.onSurface
                                } else {
                                    MaterialTheme.colorScheme.primary
                                },
                            )
                        }
                    }
                }
            }
            OutlinedTextField(
                value = folderQuery,
                onValueChange = { folderQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                singleLine = true,
                label = { Text("Поиск папки по имени") },
            )
            if (folder.isEmpty()) {
                MarqueeText(
                    "Файловая система библиотеки",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (allInFolder.isNotEmpty()) {
                Text(
                    formatListSummary(
                        allInFolder,
                        state.currentSong?.id,
                        state.positionMs,
                        LocalAppSettings.current.showListRemainingTime,
                    ),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Row(
                Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconAction(
                    onClick = { sortingFolders = true },
                    icon = Icons.AutoMirrored.Filled.Sort,
                    description = "Сортировка",
                    enabled = children.isNotEmpty() || songs.isNotEmpty(),
                )
                TextButton(onClick = { importTagsLauncher.launch(null) }) { FitText("Теги из папки") }
                TextButton(
                    onClick = {
                        if (allInFolder.isNotEmpty()) viewModel.playSongs(allInFolder, allInFolder.first().id)
                    },
                    enabled = allInFolder.isNotEmpty(),
                ) { FitText("Слушать") }
                TextButton(
                    onClick = { tagging = true },
                    enabled = allInFolder.isNotEmpty(),
                ) { FitText("Тегировать") }
                TextButton(
                    onClick = { untagging = true },
                    enabled = allInFolder.isNotEmpty(),
                ) { FitText("Снять теги") }
            }
        }
        Box(Modifier.weight(1f).fillMaxWidth()) {
            when {
                folderQuery.isNotBlank() -> {
                    if (foundFolders.isEmpty()) {
                        EmptyHint("Папки с таким именем нет")
                    } else {
                        LazyColumn(Modifier.fillMaxSize()) {
                            items(foundFolders, key = { it }) { child ->
                                val folderSongs = displaySongs(
                                    SongLists.folderSongs(state.songs, child, recursive = true),
                                    showUnavailable,
                                    unavailableIds,
                                )
                                val directSongs = displaySongs(
                                    SongLists.folderSongs(state.songs, child, recursive = false),
                                    showUnavailable,
                                    unavailableIds,
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            openFolder(child)
                                            folderQuery = ""
                                        }
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(Icons.Default.Folder, contentDescription = null)
                                    Spacer(Modifier.width(12.dp))
                                    Column(Modifier.weight(1f)) {
                                        MarqueeText(Folders.name(child), style = MaterialTheme.typography.titleMedium)
                                        MarqueeText(
                                            Folders.normalize(child),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        MarqueeText(
                                            Folders.countsLabel(
                                                directSongs.size,
                                                folderSongs.size,
                                                songsDurationMs(folderSongs),
                                            ),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                !state.permissionGranted -> EmptyHint(
                    "Нужен доступ к аудиофайлам на устройстве",
                    actionLabel = "Разрешить доступ",
                    onAction = onRequestPermission,
                )
                state.loading || !state.listsReady || (scanUi.scanning && state.songs.isEmpty()) ->
                    LibraryLoadHint(state.loading || !state.listsReady, scanUi.loadingStatus, viewModel.scanProgress)
                children.isEmpty() && songs.isEmpty() -> EmptyHint("В этой папке нет аудиофайлов")
                else -> {
                    Box(Modifier.fillMaxSize()) {
                    CompositionLocalProvider(LocalListScrolling provides folderListState.isScrollInProgress) {
                    LazyColumn(
                        Modifier.fillMaxSize(),
                        state = folderListState,
                        contentPadding = PaddingValues(bottom = 72.dp),
                    ) {
                    items(children, key = { it }) { child ->
                        val folderSongs = childSongs[child].orEmpty()
                        val directSongs = displaySongs(
                            SongLists.folderSongs(state.songs, child, recursive = false),
                            showUnavailable,
                            unavailableIds,
                        )
                        val durationMs = songsDurationMs(folderSongs)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { openFolder(child) }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Default.Folder, contentDescription = null)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                MarqueeText(Folders.name(child), style = MaterialTheme.typography.titleMedium)
                                MarqueeText(
                                    Folders.normalize(child),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                MarqueeText(
                                    Folders.countsLabel(directSongs.size, folderSongs.size, durationMs),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                    items(songs, key = { it.id }) { song ->
                        SongRow(
                            song = song,
                            tags = state.songTags[song.id].orEmpty(),
                            playing = song.id == state.currentSong?.id,
                            onClick = { onSongClick(songs, song) },
                            onMenu = { onSongMenu(song) },
                        )
                    }
                    }
                    ListJumpButtons(
                        folderListState,
                        songs,
                        state.currentSong?.id,
                        indexOffset = children.size,
                        itemCount = children.size + songs.size,
                    )
                    }
                    }
                }
            }
        }
    }
    if (tagging) {
        FolderTagDialog(
            folderName = Folders.name(folder),
            songCount = allInFolder.size,
            durationMs = songsDurationMs(allInFolder),
            tags = state.tags.filter { !it.isAutomatic },
            onDismiss = { tagging = false },
            onCreateTag = { viewModel.createTag(it) },
            onConfirm = { tagIds, recursive ->
                viewModel.addTagsToFolder(folder, tagIds, recursive)
                tagging = false
            },
        )
    }
    if (untagging) {
        FolderTagDialog(
            folderName = Folders.name(folder),
            songCount = allInFolder.size,
            durationMs = songsDurationMs(allInFolder),
            tags = state.tags.filter { !it.isAutomatic },
            title = "Снять теги",
            confirmLabel = "Снять",
            onDismiss = { untagging = false },
            onCreateTag = { viewModel.createTag(it) },
            onConfirm = { tagIds, recursive ->
                viewModel.removeTagsFromFolder(folder, tagIds, recursive)
                untagging = false
            },
        )
    }
    if (sortingFolders) {
        FolderSortDialog(
            initialKey = folderSort,
            initialAscending = folderAscending,
            onDismiss = { sortingFolders = false },
            onConfirm = { key, ascending ->
                folderSort = key
                folderAscending = ascending
                sortingFolders = false
            },
        )
    }
}

@Composable
private fun KeepListAtStartAfterSort(
    active: Boolean,
    songIds: List<Long>,
    idsBeforeSort: List<Long>?,
    listState: LazyListState,
    onFinished: () -> Unit,
) {
    val latestIds = rememberUpdatedState(songIds)
    val latestBefore = rememberUpdatedState(idsBeforeSort)
    val latestFinished = rememberUpdatedState(onFinished)
    LaunchedEffect(active) {
        if (!active) return@LaunchedEffect
        if (listState.layoutInfo.totalItemsCount > 0) listState.scrollToItem(0)
        withTimeoutOrNull(2_000) {
            snapshotFlow { latestIds.value }.first { ids -> ids != latestBefore.value }
        }
        if (listState.layoutInfo.totalItemsCount > 0) listState.scrollToItem(0)
        latestFinished.value()
    }
}

@Composable
private fun ResetListScrollOnChange(vararg keys: Any?, scrollToStart: suspend () -> Unit) {
    val encoded = keys.joinToString(separator = "|") { it?.toString().orEmpty() }
    var ready by rememberSaveable { mutableStateOf(false) }
    var previous by rememberSaveable { mutableStateOf(encoded) }
    val latestScroll = rememberUpdatedState(scrollToStart)
    LaunchedEffect(encoded) {
        if (!ready) {
            ready = true
            previous = encoded
            return@LaunchedEffect
        }
        if (previous != encoded) {
            previous = encoded
            latestScroll.value()
        }
    }
}

@Composable
private fun SongList(
    songs: List<Song>,
    songTags: Map<Long, List<Tag>>,
    currentSongId: Long?,
    onSongClick: (Song) -> Unit,
    onSongMenu: (Song) -> Unit,
    extraAction: (@Composable (Song) -> Unit)? = null,
    listState: LazyListState = rememberLazyListState(),
    emphasizePlaying: Boolean = false,
    showJumpToCurrent: Boolean = false,
    showAlbum: Boolean = false,
    letterOf: ((Song) -> String)? = null,
) {
    val marks = remember(songs, letterOf) {
        if (letterOf == null) emptyList() else SongIndex.marks(songs.map(letterOf))
    }
    val showLetters = marks.size >= 2
    Box(Modifier.fillMaxSize()) {
        CompositionLocalProvider(LocalListScrolling provides listState.isScrollInProgress) {
        LazyColumn(
            Modifier.fillMaxSize().padding(end = if (showLetters) 22.dp else 0.dp),
            state = listState,
            contentPadding = PaddingValues(bottom = if (showJumpToCurrent) 72.dp else 16.dp),
        ) {
            items(songs, key = { it.id }) { song ->
                SongRow(
                    song = song,
                    tags = songTags[song.id].orEmpty(),
                    playing = song.id == currentSongId,
                    emphasized = emphasizePlaying && song.id == currentSongId,
                    onClick = { onSongClick(song) },
                    onMenu = { onSongMenu(song) },
                    extraAction = extraAction,
                    showAlbum = showAlbum,
                )
            }
        }
        }
        if (showJumpToCurrent) {
            ListJumpButtons(listState, songs, currentSongId)
        }
        if (showLetters) {
            LetterRail(listState, marks)
        }
    }
}

@Composable
private fun QueueSongList(
    songs: List<Song>,
    songTags: Map<Long, List<Tag>>,
    currentSongId: Long?,
    onSongClick: (Song) -> Unit,
    onSongMenu: (Song) -> Unit,
    listState: LazyListState,
    onMove: (Int, Int) -> Unit,
    onRemove: (Song) -> Unit,
    showJumpToCurrent: Boolean = false,
    letterOf: ((Song) -> String)? = null,
) {
    val density = LocalDensity.current
    val fallbackStepPx = with(density) { 56.dp.toPx() }
    val latestSongs = rememberUpdatedState(songs)
    val marks = remember(songs, letterOf) {
        if (letterOf == null) emptyList() else SongIndex.marks(songs.map(letterOf))
    }
    val showLetters = marks.size >= 2
    Box(Modifier.fillMaxSize()) {
    CompositionLocalProvider(LocalListScrolling provides listState.isScrollInProgress) {
    LazyColumn(
        Modifier.fillMaxSize().padding(end = if (showLetters) 22.dp else 0.dp),
        state = listState,
        contentPadding = PaddingValues(bottom = if (showJumpToCurrent) 72.dp else 16.dp),
    ) {
        itemsIndexed(songs, key = { _, song -> song.id }) { index, song ->
            var dragged by remember(song.id) { mutableFloatStateOf(0f) }
            var rowHeightPx by remember(song.id) { mutableFloatStateOf(fallbackStepPx) }
            val rowStep = rememberUpdatedState(rowHeightPx.coerceAtLeast(1f))
            val latestIndex = rememberUpdatedState(index)
            var dragFrom by remember(song.id) { mutableIntStateOf(index) }
            SongRow(
                song = song,
                tags = songTags[song.id].orEmpty(),
                playing = song.id == currentSongId,
                emphasized = song.id == currentSongId,
                onClick = { onSongClick(song) },
                onMenu = { onSongMenu(song) },
                modifier = Modifier.onSizeChanged { rowHeightPx = it.height.toFloat().coerceAtLeast(1f) },
                extraAction = {
                    Icon(
                        Icons.Default.DragHandle,
                        contentDescription = "Переместить",
                        modifier = Modifier
                            .padding(12.dp)
                            .pointerInput(song.id) {
                                detectVerticalDragGestures(
                                    onDragStart = { dragFrom = latestIndex.value },
                                    onDragEnd = { dragged = 0f },
                                    onDragCancel = { dragged = 0f },
                                    onVerticalDrag = { change, amount ->
                                        change.consume()
                                        val step = rowStep.value
                                        dragged += amount
                                        val shift = (dragged / step).toInt()
                                        if (shift != 0) {
                                            val from = dragFrom
                                            val last = latestSongs.value.lastIndex
                                            if (from >= 0 && last >= 0) {
                                                val target = (from + shift).coerceIn(0, last)
                                                if (target != from) {
                                                    onMove(from, target)
                                                    dragFrom = target
                                                    dragged -= shift * step
                                                }
                                            }
                                        }
                                    },
                                )
                            },
                    )
                    IconButton(onClick = { onRemove(song) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Убрать")
                    }
                },
            )
        }
    }
    }
        if (showJumpToCurrent) {
            ListJumpButtons(listState, songs, currentSongId)
        }
        if (showLetters) {
            LetterRail(listState, marks)
        }
    }
}

@Composable
private fun androidx.compose.foundation.layout.BoxScope.LetterRail(
    listState: LazyListState,
    marks: List<Pair<String, Int>>,
    bottomPadding: Dp = 0.dp,
) {
    val scope = rememberCoroutineScope()
    Column(
        Modifier
            .align(Alignment.CenterEnd)
            .padding(end = 2.dp, bottom = bottomPadding)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        marks.forEach { (letter, index) ->
            Text(
                letter,
                modifier = Modifier
                    .clickable { scope.launch { listState.jumpToItem(index) } }
                    .padding(horizontal = 4.dp, vertical = 1.dp),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

private fun letterLabel(key: SongSortKey?): ((Song) -> String)? = when (key) {
    SongSortKey.TITLE -> { song -> song.title }
    SongSortKey.ARTIST -> { song -> song.artist }
    SongSortKey.ALBUM -> { song -> song.album }
    else -> null
}

@Composable
private fun androidx.compose.foundation.layout.BoxScope.ListJumpButtons(
    listState: LazyListState,
    songs: List<Song>,
    currentSongId: Long?,
    indexOffset: Int = 0,
    itemCount: Int = songs.size,
) {
    val scope = rememberCoroutineScope()
    val visible = listState.layoutInfo.visibleItemsInfo
    val indexById = remember(songs) {
        songs.mapIndexed { index, song -> song.id to index }.toMap()
    }
    val currentIndex = currentSongId?.let { indexById[it] }?.let { it + indexOffset } ?: -1
    val showStart = itemCount > 0 && visible.none { it.index == 0 }
    val showCurrent = currentIndex >= 0 && visible.none { it.index == currentIndex }
    val showEnd = itemCount > 0 && visible.none { it.index == itemCount - 1 }
    if (!showStart && !showCurrent && !showEnd) return
    Row(
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(12.dp)
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (showStart) {
            TextButton(
                onClick = { scope.launch { listState.jumpToItem(0) } },
                modifier = Modifier.testTag("jump-to-start"),
            ) {
                FitText("К началу")
            }
        }
        if (showCurrent) {
            TextButton(
                onClick = { scope.launch { listState.jumpToItem(currentIndex) } },
                modifier = Modifier.testTag("jump-to-current"),
            ) {
                FitText("К текущей песне")
            }
        }
        if (showEnd) {
            TextButton(
                onClick = { scope.launch { listState.jumpToEnd() } },
                modifier = Modifier.testTag("jump-to-end"),
            ) {
                FitText("К концу")
            }
        }
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun SongRow(
    song: Song,
    tags: List<Tag>,
    playing: Boolean,
    onClick: () -> Unit,
    onMenu: () -> Unit,
    extraAction: (@Composable (Song) -> Unit)? = null,
    emphasized: Boolean = false,
    showAlbum: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val settings = LocalAppSettings.current
    val unavailable = song.id in LocalUnavailableSongs.current
    val vertical = if (settings.compactSongRows) 4.dp else 10.dp
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(
                when {
                    emphasized -> MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                    pressed -> MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                    playing -> MaterialTheme.colorScheme.surfaceVariant
                    else -> MaterialTheme.colorScheme.background
                },
            )
            .then(
                if (emphasized) {
                    Modifier.border(2.dp, MaterialTheme.colorScheme.primary)
                } else {
                    Modifier
                },
            )
            .combinedClickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                onClick = onClick,
                onLongClick = onMenu,
            )
            .padding(start = 16.dp, end = 2.dp, top = vertical, bottom = vertical),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (emphasized) {
            Box(
                Modifier
                    .width(4.dp)
                    .height(if (settings.compactSongRows) 28.dp else 42.dp)
                    .background(MaterialTheme.colorScheme.primary),
            )
            Spacer(Modifier.width(10.dp))
        }
        val coverSize = when (ListCoverSize.normalize(settings.listCoverSize)) {
            ListCoverSize.SMALL -> 40.dp
            ListCoverSize.LARGE -> 72.dp
            else -> 0.dp
        }
        if (coverSize > 0.dp) {
            SongCover(song = song, size = coverSize)
            Spacer(Modifier.width(10.dp))
        }
        Column(Modifier.weight(1f)) {
            MarqueeText(
                song.title,
                fontWeight = if (emphasized) FontWeight.Bold else FontWeight.Normal,
                color = if (playing) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground,
                scrolling = !pressed,
            )
            MarqueeText(
                buildString {
                    if (emphasized) append("Сейчас играет · ")
                    append(song.artist)
                    append(" · ")
                    append(formatDuration(song.durationMs))
                    val album = song.album.trim()
                    val albumVisible = album.isKnownAlbum() && if (showAlbum) {
                        settings.showAlbumInLists
                    } else {
                        settings.showAlbumInOtherLists
                    }
                    if (albumVisible) {
                        append(" · ")
                        append(album)
                    }
                    if (unavailable) append(" · файл недоступен")
                },
                style = MaterialTheme.typography.bodySmall,
                color = if (unavailable) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                scrolling = !pressed,
            )
            val path = song.path.trim()
            if (settings.showSongPathInLists && path.isNotEmpty()) {
                MarqueeText(
                    path,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    scrolling = !pressed,
                )
            }
            val details = SongDetails.line(song)
            if (settings.showSongDetails && details.isNotEmpty()) {
                MarqueeText(
                    details,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    scrolling = !pressed,
                )
            }
            val rowTags = if (!settings.showTagsInLists) {
                emptyList()
            } else {
                tags.filter { tag ->
                    when {
                        RatingTags.isRatingTag(tag.name) -> settings.showRatingInLists
                        DurationTags.isDurationTag(tag.name) -> settings.showDurationTagsInLists
                        else -> true
                    }
                }
            }
            if (rowTags.isNotEmpty()) {
                MarqueeText(
                    rowTags.joinToString(" · ") { it.name },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    scrolling = !pressed,
                )
            }
        }
        extraAction?.invoke(song)
        CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides 0.dp) {
            IconButton(
                onClick = onMenu,
                modifier = Modifier.size(32.dp),
            ) {
                Icon(
                    Icons.Default.MoreVert,
                    contentDescription = "Действия",
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun SkipButton(
    available: Boolean,
    onClick: () -> Unit,
    icon: ImageVector,
    contentDescription: String,
    iconSize: Dp? = null,
) {
    IconButton(onClick = onClick) {
        Icon(
            icon,
            contentDescription = contentDescription,
            modifier = if (iconSize != null) Modifier.size(iconSize) else Modifier,
            tint = LocalContentColor.current.copy(alpha = if (available) 1f else 0.38f),
        )
    }
}

@Composable
internal fun MiniPlayer(
    state: PlayerUiState,
    viewModel: PlayerViewModel,
    onExpand: () -> Unit,
) {
    val song = state.currentSong ?: return
    val settings = LocalAppSettings.current
    val clock by viewModel.clock.collectAsStateWithLifecycle()
    var nowMs by remember { mutableStateOf(System.currentTimeMillis()) }
    var highlight by remember { mutableStateOf(false) }
    var lastSongId by remember { mutableStateOf<Long?>(null) }
    LaunchedEffect(state.sleepTimer.endAtMs) {
        if (!state.sleepTimer.active) return@LaunchedEffect
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(1_000)
        }
    }
    LaunchedEffect(song.id, settings.highlightMiniPlayerOnSongChange) {
        val previous = lastSongId
        lastSongId = song.id
        if (settings.highlightMiniPlayerOnSongChange && previous != null && previous != song.id) {
            highlight = true
            delay(800)
            highlight = false
        } else {
            highlight = false
        }
    }
    Column(
        Modifier
            .fillMaxWidth()
            .background(
                if (highlight) {
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                } else {
                    MaterialTheme.colorScheme.surface
                },
            ),
    ) {
    MiniPlayerProgress(viewModel)
    Row(
        Modifier
            .fillMaxWidth()
            .pointerInput(song.id) {
                detectHorizontalSongSwipe { distance ->
                    when {
                        distance <= -72f -> viewModel.skipNext()
                        distance >= 72f -> viewModel.skipPreviousFromMiniPlayer()
                    }
                }
            }
            .clickable(onClick = onExpand)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MiniPlayerCover(song)
        Column(Modifier.weight(1f).padding(horizontal = 8.dp)) {
            MarqueeText(
                song.title,
                color = MaterialTheme.colorScheme.onSurface,
            )
            val queueName = if (state.playbackKind == PlaybackKind.STATION) {
                state.stations.firstOrNull { it.id == state.activeStationId }?.name.orEmpty()
            } else {
                state.queues.firstOrNull { it.id == state.activeQueueId }?.name.orEmpty()
            }
            val timerLabel = SleepTimer.shortLabel(state.sleepTimer, nowMs)
            val place = state.playbackPlace.takeIf { it.isNotBlank() }
            val remainingMs = (clock.durationMs - clock.positionMs).coerceAtLeast(0L)
            val nextTitle = state.nextSong?.title
            val subtitle = buildString {
                append(song.artist)
                append(" · ")
                append(queueName)
                if (place != null) {
                    append(" · ")
                    append(place)
                }
                if (settings.showMiniRemainingTime && clock.durationMs > 0L) {
                    append(" · −")
                    append(formatDuration(remainingMs))
                }
                if (settings.showMiniNextSong && !nextTitle.isNullOrBlank()) {
                    append(" · далее ")
                    append(nextTitle)
                }
                if (timerLabel != null) {
                    append(" · ")
                    append(timerLabel)
                }
            }
            MarqueeText(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        MiniPlayerPrevious(state.hasPreviousSong, viewModel)
        IconButton(onClick = {
            performAppHaptic()
            viewModel.togglePlayPause()
        }) {
            Icon(
                if (state.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = "Пуск",
            )
        }
        SkipButton(
            available = SkipAvailability.canSkipNext(state.hasNextSong),
            onClick = {
                performAppHaptic()
                viewModel.skipNext()
            },
            icon = Icons.Default.SkipNext,
            contentDescription = "Дальше",
        )
    }
    }
}

@Composable
private fun MiniPlayerProgress(viewModel: PlayerViewModel) {
    val clock by viewModel.clock.collectAsStateWithLifecycle()
    val progress = if (clock.durationMs > 0L) {
        (clock.positionMs.toFloat() / clock.durationMs.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    Box(
        Modifier
            .fillMaxWidth()
            .height(20.dp)
            .pointerInput(clock.durationMs > 0L) {
                if (viewModel.clock.value.durationMs <= 0L) return@pointerInput
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        seekMiniPlayer(offset.x, size.width, viewModel)
                    },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        seekMiniPlayer(change.position.x, size.width, viewModel)
                    },
                    onDragEnd = viewModel::finishSeek,
                    onDragCancel = viewModel::finishSeek,
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp),
        )
    }
}

@Composable
private fun MiniPlayerPrevious(hasPrevious: Boolean, viewModel: PlayerViewModel) {
    val clock by viewModel.clock.collectAsStateWithLifecycle()
    SkipButton(
        available = SkipAvailability.canSkipPrevious(
            hasPrevious = hasPrevious,
            positionMs = clock.positionMs,
            restartAfterMs = LocalAppSettings.current.miniPreviousRestartMs,
        ),
        onClick = {
            performAppHaptic()
            viewModel.skipPreviousFromMiniPlayer()
        },
        icon = Icons.Default.SkipPrevious,
        contentDescription = "Предыдущая",
    )
}

private fun seekMiniPlayer(x: Float, width: Int, viewModel: PlayerViewModel) {
    val durationMs = viewModel.clock.value.durationMs
    if (durationMs <= 0L || width <= 0) return
    val fraction = (x / width).coerceIn(0f, 1f)
    viewModel.previewSeek((fraction * durationMs).toLong())
}

private suspend fun PointerInputScope.detectHorizontalSongSwipe(onSwipe: (Float) -> Unit) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        var totalX = 0f
        var totalY = 0f
        var horizontal = false
        val slop = viewConfiguration.touchSlop
        while (true) {
            val event = awaitPointerEvent(PointerEventPass.Initial)
            val change = event.changes.firstOrNull { it.id == down.id } ?: break
            if (change.changedToUpIgnoreConsumed()) {
                if (horizontal) onSwipe(totalX)
                break
            }
            if (!change.pressed) break
            val delta = change.positionChange()
            totalX += delta.x
            totalY += delta.y
            if (!horizontal && abs(totalX) > slop && abs(totalX) > abs(totalY)) {
                horizontal = true
            }
            if (horizontal) change.consume()
        }
    }
}

private suspend fun PointerInputScope.detectVerticalCollapseSwipe(onCollapse: () -> Unit) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        var totalX = 0f
        var totalY = 0f
        var vertical = false
        val slop = viewConfiguration.touchSlop
        while (true) {
            val event = awaitPointerEvent(PointerEventPass.Initial)
            val change = event.changes.firstOrNull { it.id == down.id } ?: break
            if (change.changedToUpIgnoreConsumed()) {
                if (vertical && totalY >= 72f) onCollapse()
                break
            }
            if (!change.pressed) break
            val delta = change.positionChange()
            totalX += delta.x
            totalY += delta.y
            if (!vertical && totalY > slop && totalY > abs(totalX)) {
                vertical = true
            }
            if (vertical) change.consume()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ListPullRefresh(
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    var refreshing by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    PullToRefreshBox(
        isRefreshing = refreshing,
        onRefresh = {
            refreshing = true
            onRefresh()
            scope.launch {
                delay(350)
                refreshing = false
            }
        },
        modifier = modifier.testTag("list-pull-refresh"),
        content = content,
    )
}

@Composable
private fun PullRefreshEmpty(content: @Composable () -> Unit) {
    LazyColumn(Modifier.fillMaxSize()) {
        item {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(480.dp),
            ) {
                content()
            }
        }
    }
}

@Composable
internal fun FullPlayer(
    state: PlayerUiState,
    viewModel: PlayerViewModel,
    onCollapse: () -> Unit,
    onSongActions: () -> Unit,
    onOpenPlaybackSource: () -> Unit,
) {
    val song = state.currentSong ?: return
    var timerOpen by remember { mutableStateOf(false) }
    var artworkOpen by remember { mutableStateOf(false) }
    var nowMs by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(song.id) { artworkOpen = false }
    BackHandler {
        if (artworkOpen) artworkOpen = false else onCollapse()
    }
    LaunchedEffect(state.sleepTimer.endAtMs) {
        if (!state.sleepTimer.active) return@LaunchedEffect
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(1_000)
        }
    }
    val queueName = if (state.playbackKind == PlaybackKind.STATION) {
        state.stations.firstOrNull { it.id == state.activeStationId }?.name.orEmpty()
    } else {
        state.queues.firstOrNull { it.id == state.activeQueueId }?.name.orEmpty()
    }
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground,
    ) {
    Box(
        Modifier
            .fillMaxSize()
            .testTag("full-player")
            .pointerInput(Unit) {
                detectVerticalCollapseSwipe(onCollapse)
            },
    ) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
        Column(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .pointerInput(song.id) {
                    detectHorizontalSongSwipe { distance ->
                        when {
                            distance <= -72f -> viewModel.skipNext()
                            distance >= 72f -> viewModel.skipPrevious()
                        }
                    }
                },
        ) {
        Spacer(Modifier.height(16.dp))
        Row(
            Modifier.height(48.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onCollapse) {
                Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Свернуть")
            }
            MarqueeText(
                queueName,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            IconButton(
                onClick = { viewModel.shareSong(song) },
                modifier = Modifier.padding(end = 4.dp),
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Поделиться песней")
            }
        }
        BoxWithConstraints(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .clipToBounds(),
            contentAlignment = Alignment.Center,
        ) {
            val textBlock = 112.dp
            val coverSize = (maxHeight - textBlock).coerceIn(72.dp, 280.dp)
            Column(
                Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                state.artwork?.let { artwork ->
                    Image(
                        bitmap = artwork.asImageBitmap(),
                        contentDescription = "Обложка",
                        modifier = Modifier
                            .size(coverSize)
                            .clickable { artworkOpen = true },
                        contentScale = ContentScale.Fit,
                    )
                    Spacer(Modifier.height(8.dp))
                }
                MarqueeText(
                    song.title,
                    modifier = Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(4.dp))
                MarqueeText(
                    song.artist,
                    modifier = Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                if (song.album.isNotBlank()) {
                    MarqueeText(
                        song.album,
                        modifier = Modifier.fillMaxWidth(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
                if (state.playbackPlace.isNotBlank()) {
                    MarqueeText(
                        state.playbackPlace,
                        modifier = Modifier.fillMaxWidth(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            state.message?.let { message ->
                MarqueeText(
                    message,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(bottom = 4.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                )
                LaunchedEffect(message) {
                    delay(2500)
                    viewModel.consumeMessage()
                }
            }
        }
        }
        val currentRating = state.songTags[song.id].orEmpty()
            .firstOrNull { RatingTags.isScoreTag(it.name) }?.name
            ?: RatingTags.NONE
        Row(
            Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RatingTags.ALL.forEach { rating ->
                FilterChip(
                    selected = currentRating == rating,
                    onClick = {
                        val next = if (currentRating == rating && RatingTags.isScoreTag(rating)) {
                            RatingTags.NONE
                        } else {
                            rating
                        }
                        performAppHaptic()
                        viewModel.setSongRating(song.id, next)
                    },
                    modifier = Modifier.testTag("rating-$rating"),
                    label = {
                        Text(if (rating == RatingTags.NONE) rating else rating.substringBefore("/"))
                    },
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        val settings = LocalAppSettings.current
        var creatingTag by remember { mutableStateOf(false) }
        val assignedTagIds = state.songTags[song.id].orEmpty().map { it.id }.toSet()
        val customTags = TagPins.forSongWindow(
            state.tags.filter { !it.isAutomatic && !RatingTags.isRatingTag(it.name) },
            settings.pinnedTagIds,
            settings.recentTagIds,
        )
        Row(
            Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            customTags.forEach { tag ->
                val selected = tag.id in assignedTagIds
                FilterChip(
                    selected = selected,
                    onClick = {
                        performAppHaptic()
                        if (selected) viewModel.removeTagFromSong(song.id, tag.id)
                        else viewModel.addTagToSong(song.id, tag.id)
                    },
                    label = {
                        Text(
                            TagPins.songWindowLabel(tag, settings.pinnedTagIds, settings.recentTagIds),
                            softWrap = false,
                        )
                    },
                )
            }
            TextButton(onClick = { creatingTag = true }) { Text("+") }
        }
        if (creatingTag) {
            NameDialog(
                title = "Новый тег",
                onDismiss = { creatingTag = false },
                onConfirm = { name ->
                    if (name.isNotBlank()) {
                        viewModel.createTagForSong(song.id, name, settings.assignCreatedTagToOpenSong)
                        creatingTag = false
                    }
                },
            )
        }
        Spacer(Modifier.height(8.dp))
        val timerLabel = SleepTimer.shortLabel(state.sleepTimer, nowMs)
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = viewModel::cyclePlaybackSpeed) {
                FitText("Скорость ${PlaybackSpeeds.label(state.playbackSpeed)}")
            }
            Box(Modifier.weight(1f)) {
                Row(
                    Modifier
                        .align(Alignment.CenterEnd)
                        .horizontalScroll(rememberScrollState()),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (timerLabel != null) {
                        Text(
                            timerLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                    if (state.sleepTimer.canRestart) {
                        IconButton(onClick = viewModel::restartSleepTimer) {
                            Icon(Icons.Default.Update, contentDescription = "Перезапустить таймер")
                        }
                    }
                    IconButton(onClick = { timerOpen = true }) {
                        Icon(
                            Icons.Default.Timer,
                            contentDescription = "Таймер",
                            tint = if (state.sleepTimer.active) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    }
                    IconButton(onClick = onSongActions) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Действия")
                    }
                    val stationsHidden = state.playbackKind == PlaybackKind.STATION &&
                        !HiddenTabs.visible(LocalAppSettings.current.hiddenTabs, HiddenTabs.STATIONS)
                    if (!stationsHidden) {
                        IconButton(onClick = onOpenPlaybackSource) {
                            Icon(
                                Icons.AutoMirrored.Filled.List,
                                contentDescription = if (state.playbackKind == PlaybackKind.STATION) {
                                    "К станции"
                                } else {
                                    "К очереди"
                                },
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = { viewModel.seekBy(-5_000) }) {
                Icon(Icons.Default.Replay5, contentDescription = "Назад на 5 секунд", modifier = Modifier.size(36.dp))
            }
            IconButton(onClick = { viewModel.seekBy(-10_000) }) {
                Icon(Icons.Default.Replay10, contentDescription = "Назад на 10 секунд", modifier = Modifier.size(36.dp))
            }
            IconButton(onClick = { viewModel.seekBy(10_000) }) {
                Icon(Icons.Default.Forward10, contentDescription = "Вперёд на 10 секунд", modifier = Modifier.size(36.dp))
            }
            IconButton(onClick = { viewModel.seekBy(5_000) }) {
                Icon(Icons.Default.Forward5, contentDescription = "Вперёд на 5 секунд", modifier = Modifier.size(36.dp))
            }
        }
        FullPlayerSeekBar(viewModel)
        Spacer(Modifier.height(12.dp))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = viewModel::toggleShuffle) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            if (state.shuffleEnabled) MaterialTheme.colorScheme.primary
                            else Color.Transparent,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Default.Shuffle,
                        contentDescription = if (state.shuffleEnabled) {
                            "Случайный порядок включён"
                        } else {
                            "Случайный порядок выключен"
                        },
                        tint = if (state.shuffleEnabled) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            FullPlayerPrevious(state.hasPreviousSong, viewModel)
            IconButton(onClick = {
                performAppHaptic()
                viewModel.togglePlayPause()
            }) {
                Icon(
                    if (state.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = "Пуск",
                    modifier = Modifier.size(72.dp),
                )
            }
            SkipButton(
                available = SkipAvailability.canSkipNext(state.hasNextSong),
                onClick = {
                    performAppHaptic()
                    viewModel.skipNext()
                },
                icon = Icons.Default.SkipNext,
                contentDescription = "Следующая",
                iconSize = 36.dp,
            )
            IconButton(onClick = viewModel::cycleRepeatMode) {
                Icon(
                    imageVector = if (state.repeatMode == Player.REPEAT_MODE_ONE) {
                        Icons.Default.RepeatOne
                    } else {
                        Icons.Default.Repeat
                    },
                    contentDescription = "Повтор",
                    tint = if (state.repeatMode == Player.REPEAT_MODE_OFF) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                )
            }
        }
        Spacer(Modifier.height(40.dp))
    }
    if (artworkOpen) {
        val artwork = state.artwork
        if (artwork != null) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.94f))
                    .clickable { artworkOpen = false },
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    bitmap = artwork.asImageBitmap(),
                    contentDescription = "Обложка",
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentScale = ContentScale.Fit,
                )
                IconButton(
                    onClick = { artworkOpen = false },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 12.dp, end = 8.dp),
                ) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Закрыть",
                        tint = Color.White,
                    )
                }
            }
        }
    }
    }
    }
    if (timerOpen) {
        SleepTimerDialog(
            state = state,
            signal = LocalAppSettings.current.timerSignal,
            signalChoice = LocalAppSettings.current.timerSignalChoice,
            volume = LocalAppSettings.current.timerSignalVolume,
            onDismiss = { timerOpen = false },
            onMinutes = {
                viewModel.startSleepTimerMinutes(it)
                timerOpen = false
            },
            onClock = { hour, minute ->
                viewModel.startSleepTimerClock(hour, minute)
                timerOpen = false
            },
            onAfterSong = {
                viewModel.startSleepTimerAfterSong()
                timerOpen = false
            },
            onRestart = {
                viewModel.restartSleepTimer()
                timerOpen = false
            },
            onCancel = {
                viewModel.cancelSleepTimer()
                timerOpen = false
            },
            onSignalEnabled = viewModel::setTimerSignalEnabled,
            onSignal = { signal ->
                viewModel.setTimerSignal(signal)
                viewModel.previewTimerSignal(signal)
            },
            onVolume = viewModel::setTimerSignalVolume,
        )
    }
}

@Composable
private fun FullPlayerSeekBar(viewModel: PlayerViewModel) {
    val clock by viewModel.clock.collectAsStateWithLifecycle()
    var draggingPosition by remember { mutableStateOf(false) }
    var draggedMs by remember { mutableFloatStateOf(0f) }
    val duration = clock.durationMs.coerceAtLeast(1L).toFloat()
    val shownPosition = if (draggingPosition) {
        draggedMs
    } else {
        clock.positionMs.coerceIn(0L, clock.durationMs.coerceAtLeast(0L)).toFloat()
    }
    Slider(
        value = shownPosition.coerceIn(0f, duration),
        onValueChange = {
            draggingPosition = true
            draggedMs = it
            viewModel.previewSeek(it.toLong())
        },
        onValueChangeFinished = {
            draggingPosition = false
            viewModel.finishSeek()
        },
        valueRange = 0f..duration,
    )
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(formatDuration(shownPosition.toLong()), style = MaterialTheme.typography.labelSmall)
        val remaining = LocalAppSettings.current.showRemainingTime
        val leftMs = (clock.durationMs - shownPosition.toLong()).coerceAtLeast(0L)
        val app = LocalContext.current.applicationContext as com.pasa.musicplayer.PasaMusicApp
        Text(
            if (remaining) "−${formatDuration(leftMs)}" else formatDuration(clock.durationMs),
            modifier = Modifier.clickable {
                app.settings.setShowRemainingTime(!remaining)
            },
            style = MaterialTheme.typography.labelSmall,
        )
    }
}

@Composable
private fun FullPlayerPrevious(hasPrevious: Boolean, viewModel: PlayerViewModel) {
    val clock by viewModel.clock.collectAsStateWithLifecycle()
    SkipButton(
        available = SkipAvailability.canSkipPrevious(
            hasPrevious = hasPrevious,
            positionMs = clock.positionMs,
            restartAfterMs = LocalAppSettings.current.playerPreviousRestartMs,
        ),
        onClick = {
            performAppHaptic()
            viewModel.skipPrevious()
        },
        icon = Icons.Default.SkipPrevious,
        contentDescription = "Предыдущая",
        iconSize = 36.dp,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SleepTimerDialog(
    state: PlayerUiState,
    signal: TimerSignal,
    signalChoice: TimerSignal = TimerSignal.choice(signal),
    volume: String = TimerSignalVolume.DEFAULT,
    onDismiss: () -> Unit,
    onMinutes: (Int) -> Unit,
    onClock: (Int, Int) -> Unit,
    onAfterSong: () -> Unit,
    onRestart: () -> Unit,
    onCancel: () -> Unit,
    onSignalEnabled: (Boolean) -> Unit = {},
    onSignal: (TimerSignal) -> Unit,
    onVolume: (String) -> Unit = {},
) {
    var pickingClock by remember { mutableStateOf(false) }
    val openedAt = remember { java.util.Calendar.getInstance() }
    var hour by remember { mutableStateOf(state.sleepTimer.clockHour ?: openedAt.get(java.util.Calendar.HOUR_OF_DAY)) }
    var minute by remember { mutableStateOf(state.sleepTimer.clockMinute ?: openedAt.get(java.util.Calendar.MINUTE)) }
    var nowMs by remember { mutableStateOf(System.currentTimeMillis()) }
    var signalEnabled by remember { mutableStateOf(signal != TimerSignal.NONE) }
    var selectedSignal by remember { mutableStateOf(TimerSignal.choice(if (signal != TimerSignal.NONE) signal else signalChoice)) }
    var selectedVolume by remember { mutableStateOf(TimerSignalVolume.normalize(volume)) }
    LaunchedEffect(state.sleepTimer.endAtMs, state.sleepTimer.stopAfterSong) {
        if (!state.sleepTimer.active || state.sleepTimer.stopAfterSong) return@LaunchedEffect
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(1_000)
        }
    }
    val remaining = when {
        state.sleepTimer.stopAfterSong -> "после текущей песни"
        state.sleepTimer.active -> SleepTimer.formatRemaining(SleepTimer.remainingMs(state.sleepTimer.endAtMs, nowMs))
        else -> null
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("Таймер")
                Text(
                    "окончание работы таймера останавливает песню",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                if (remaining != null || state.sleepTimer.canRestart) {
                    if (remaining != null) {
                        Text(if (state.sleepTimer.stopAfterSong) "Остановка $remaining" else "Осталось $remaining")
                        Spacer(Modifier.height(8.dp))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (state.sleepTimer.canRestart) {
                            TextButton(onClick = onRestart) { Text("Перезапустить") }
                        }
                        if (remaining != null) {
                            TextButton(onClick = onCancel) { Text("Отменить") }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
                val markedMinutes = if (state.sleepTimer.active && state.sleepTimer.durationMinutes != null) {
                    state.sleepTimer.durationMinutes
                } else if (!state.sleepTimer.active) {
                    state.sleepTimer.rememberedMinutes
                } else {
                    null
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SleepTimer.PRESET_MINUTES.forEach { minutes ->
                        FilterChip(
                            selected = markedMinutes == minutes,
                            onClick = { onMinutes(minutes) },
                            label = { Text("$minutes мин") },
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = { pickingClock = true }) { Text("В указанное время") }
                TextButton(onClick = onAfterSong) { Text("После текущей песни") }
                Spacer(Modifier.height(8.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Сигнал", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                    Switch(
                        checked = signalEnabled,
                        onCheckedChange = { enabled ->
                            signalEnabled = enabled
                            onSignalEnabled(enabled)
                        },
                        modifier = Modifier
                            .semantics { contentDescription = "Сигнал" }
                            .testTag("timer-signal-switch"),
                    )
                }
                if (signalEnabled) {
                    Spacer(Modifier.height(8.dp))
                    Text("Громкость", style = MaterialTheme.typography.titleSmall)
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .testTag("timer-signal-volume"),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        TimerSignalVolume.OPTIONS.forEach { option ->
                            FilterChip(
                                selected = option == selectedVolume,
                                onClick = {
                                    selectedVolume = option
                                    onVolume(option)
                                },
                                modifier = Modifier.testTag("timer-volume-$option"),
                                label = { Text(TimerSignalVolume.label(option)) },
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TimerSignal.tones.forEach { option ->
                            FilterChip(
                                selected = option == selectedSignal,
                                onClick = {
                                    selectedSignal = option
                                    onSignal(option)
                                },
                                label = { Text(option.title) },
                            )
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Закрыть") } },
    )
    if (pickingClock) {
        AlertDialog(
            onDismissRequest = { pickingClock = false },
            title = { Text("В указанное время") },
            text = {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    ClockWheel(
                        label = "Час",
                        range = 0..23,
                        value = hour,
                        onValue = { hour = it },
                        modifier = Modifier.weight(1f),
                    )
                    ClockWheel(
                        label = "Минута",
                        range = 0..59,
                        value = minute,
                        onValue = { minute = it },
                        modifier = Modifier.weight(1f),
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClock(hour, minute)
                        pickingClock = false
                    },
                ) { Text("Поставить") }
            },
            dismissButton = { TextButton(onClick = { pickingClock = false }) { Text("Отмена") } },
        )
    }
}

@Composable
private fun ClockWheel(
    label: String,
    range: IntRange,
    value: Int,
    onValue: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val itemHeight = 36.dp
    val visibleRows = 5
    val values = remember(range) { range.toList() }
    val startIndex = (value - range.first).coerceIn(0, values.lastIndex)
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = startIndex)
    val fling = rememberSnapFlingBehavior(lazyListState = listState)
    val latestValue = rememberUpdatedState(value)
    val latestOnValue = rememberUpdatedState(onValue)
    val scope = rememberCoroutineScope()
    LaunchedEffect(listState, range) {
        snapshotFlow {
            val offset = listState.firstVisibleItemScrollOffset
            val itemPx = listState.layoutInfo.visibleItemsInfo.firstOrNull()?.size ?: 1
            val index = listState.firstVisibleItemIndex + if (offset > itemPx / 2) 1 else 0
            index.coerceIn(0, values.lastIndex)
        }.collect { index ->
            if (listState.layoutInfo.totalItemsCount == 0) return@collect
            val next = values[index]
            if (next != latestValue.value) latestOnValue.value(next)
        }
    }
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelLarge)
        Spacer(Modifier.height(4.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(itemHeight * visibleRows),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(itemHeight)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
            )
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                state = listState,
                flingBehavior = fling,
                contentPadding = PaddingValues(vertical = itemHeight * (visibleRows / 2)),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                items(values.size) { index ->
                    val number = values[index]
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(itemHeight)
                            .clickable {
                                scope.launch { listState.animateScrollToItem(index) }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            "%02d".format(number),
                            style = MaterialTheme.typography.titleMedium,
                            color = if (number == value) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SongActionsDialog(
    song: Song,
    queues: List<PlaybackQueue>,
    songTags: List<Tag>,
    onDismiss: () -> Unit,
    onPlay: () -> Unit,
    onPlayNext: () -> Unit,
    onEnqueue: () -> Unit,
    onAddToQueue: () -> Unit,
    onEditTags: () -> Unit,
    onShare: () -> Unit,
    onArtistSongs: () -> Unit,
    onAlbumSongs: () -> Unit,
    onRate: (String?) -> Unit,
) {
    val queueNames = queues.filter { song.id in it.songIds }.map { it.name }
    val paths = song.allPaths().ifEmpty { listOf(song.uri).filter { it.isNotBlank() } }
    val currentRating = songTags.firstOrNull { RatingTags.isScoreTag(it.name) }?.name
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            MarqueeText(
                song.title,
                style = MaterialTheme.typography.headlineSmall,
            )
        },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                paths.forEach { path ->
                    MarqueeText(
                        path,
                        modifier = Modifier.fillMaxWidth(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                val fileSize = formatFileSize(song.sizeBytes)
                if (fileSize.isNotEmpty()) {
                    Text(
                        fileSize,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                val details = SongDetails.line(song)
                if (LocalAppSettings.current.showSongDetails && details.isNotEmpty()) {
                    Text(
                        details,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (paths.isNotEmpty() || fileSize.isNotEmpty() || details.isNotEmpty()) Spacer(Modifier.height(8.dp))
                Text("Оценка", style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RatingTags.ALL.forEach { rating ->
                        val selected = if (rating == RatingTags.NONE) {
                            currentRating == null
                        } else {
                            currentRating == rating
                        }
                        FilterChip(
                            selected = selected,
                            onClick = {
                                performAppHaptic()
                                onRate(if (rating == RatingTags.NONE || selected) null else rating)
                            },
                            label = { Text(rating) },
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                if (queueNames.isNotEmpty()) {
                    MarqueeText(
                        "Уже есть в очередях: ${queueNames.joinToString()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                }
                TextButton(onClick = onPlay) { FitText("Играть") }
                TextButton(onClick = onPlayNext) { FitText("Играть следующим") }
                val hiddenTabs = LocalAppSettings.current.hiddenTabs
                if (song.artist.isNotBlank() && HiddenTabs.visible(hiddenTabs, HiddenTabs.ARTISTS)) {
                    TextButton(onClick = onArtistSongs) { FitText("Песни исполнителя") }
                }
                if (SongLists.isKnownAlbum(song.album) && HiddenTabs.visible(hiddenTabs, HiddenTabs.ALBUMS)) {
                    TextButton(onClick = onAlbumSongs) { FitText("Песни альбома") }
                }
                TextButton(onClick = onEnqueue) { FitText("В текущую очередь") }
                TextButton(onClick = onAddToQueue) { FitText("В выбранную очередь") }
                TextButton(onClick = onEditTags) { FitText("Теги") }
                TextButton(onClick = onShare) { FitText("Поделиться песней") }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Закрыть") }
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SongTagsDialog(
    song: Song,
    allTags: List<Tag>,
    songTags: List<Tag>,
    onDismiss: () -> Unit,
    onToggle: (Tag, Boolean) -> Unit,
    onCreateTag: (String) -> Unit,
) {
    var newTag by remember { mutableStateOf("") }
    val assigned = songTags.map { it.id }.toSet()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Теги: ${song.title}") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val pinnedTagIds = LocalAppSettings.current.pinnedTagIds
                    val recentTagIds = LocalAppSettings.current.recentTagIds
                    TagPins.forSongWindow(
                        allTags.filter { !it.isAutomatic },
                        pinnedTagIds,
                        recentTagIds,
                    ).forEach { tag ->
                        FilterChip(
                            selected = tag.id in assigned,
                            onClick = {
                                performAppHaptic()
                                onToggle(tag, tag.id !in assigned)
                            },
                            label = { Text(TagPins.songWindowLabel(tag, pinnedTagIds, recentTagIds)) },
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = newTag,
                    onValueChange = { newTag = it },
                    label = { Text("Новый тег") },
                    singleLine = true,
                )
                TextButton(
                    onClick = {
                        if (newTag.isNotBlank()) {
                            onCreateTag(newTag)
                            newTag = ""
                        }
                    },
                ) { Text("Создать тег") }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Готово") } },
    )
}

@Composable
private fun PickQueueDialog(
    queues: List<PlaybackQueue>,
    songId: Long,
    onDismiss: () -> Unit,
    onPick: (PlaybackQueue) -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Добавить в очередь") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                queues.forEach { queue ->
                    val already = songId in queue.songIds
                    Text(
                        if (already) "${queue.name} · уже есть" else queue.name,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onPick(queue) }
                            .padding(vertical = 10.dp),
                        color = if (already) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                    )
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Закрыть") } },
    )
}

@Composable
private fun ExportQueueDialog(
    queues: List<PlaybackQueue>,
    songs: List<Song>,
    songCount: Int,
    durationMs: Long,
    onDismiss: () -> Unit,
    onExport: (PlaybackQueue, Boolean) -> Unit,
    onCreateQueue: (String, (PlaybackQueue) -> Unit) -> Unit,
) {
    var replace by remember { mutableStateOf(true) }
    var selected by remember { mutableStateOf(queues.firstOrNull()) }
    var creating by remember { mutableStateOf(false) }
    var confirmReplace by remember { mutableStateOf<PlaybackQueue?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Экспорт ${formatSongCount(songCount, durationMs)}") },
        text = {
            Column {
                DropdownField(
                    label = "Действие",
                    value = replace,
                    options = listOf(true, false),
                    optionLabel = { if (it) "Заменить очередь" else "Добавить в конец" },
                    onSelect = { replace = it },
                )
                Spacer(Modifier.height(8.dp))
                DropdownField(
                    label = "Очередь",
                    value = selected,
                    options = queues,
                    optionLabel = {
                        "${it.name} (${formatSongCount(it.songIds.size, idsDurationMs(it.songIds, songs))})"
                    },
                    onSelect = { selected = it },
                )
                TextButton(onClick = { creating = true }) { FitText("Создать очередь") }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val queue = selected ?: return@TextButton
                    if (replace && queue.songIds.isNotEmpty()) {
                        confirmReplace = queue
                    } else {
                        onExport(queue, replace)
                    }
                },
                enabled = selected != null && songCount > 0,
            ) { FitText("Экспорт") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { FitText("Отмена") } },
    )
    if (creating) {
        NameDialog(
            title = "Новая очередь",
            onDismiss = { creating = false },
            onConfirm = { name ->
                onCreateQueue(name) { queue -> selected = queue }
                creating = false
            },
        )
    }
    confirmReplace?.let { queue ->
        ConfirmDialog(
            title = "Заменить очередь?",
            text = "Очередь «${queue.name}» не пуста. Заменить её выбранными песнями?",
            onDismiss = { confirmReplace = null },
            confirmLabel = "Заменить",
            onConfirm = {
                onExport(queue, true)
                confirmReplace = null
            },
        )
    }
}

@Composable
private fun NameDialog(
    title: String,
    initial: String = "",
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var value by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = value,
                onValueChange = { value = it },
                singleLine = true,
            )
        },
        confirmButton = { TextButton(onClick = { onConfirm(value) }) { Text("Сохранить") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } },
    )
}

@Composable
private fun MergeTagsDialog(
    tags: List<Tag>,
    onDismiss: () -> Unit,
    onConfirm: (Long, Long) -> Unit,
) {
    var keep by remember { mutableStateOf(tags.firstOrNull()) }
    var drop by remember { mutableStateOf(tags.getOrNull(1)) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Объединить теги") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Песни второго тега получат первый, а второй тег будет удалён.")
                DropdownField(
                    label = "Оставить",
                    value = keep,
                    options = tags,
                    optionLabel = { it.name },
                    onSelect = { keep = it },
                )
                DropdownField(
                    label = "Объединить с ним",
                    value = drop,
                    options = tags.filter { it.id != keep?.id },
                    optionLabel = { it.name },
                    onSelect = { drop = it },
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val keepId = keep?.id
                    val dropId = drop?.id
                    if (keepId != null && dropId != null && keepId != dropId) onConfirm(keepId, dropId)
                },
                enabled = keep != null && drop != null && keep?.id != drop?.id,
            ) { Text("Объединить") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } },
    )
}

@Composable
private fun SortDialog(
    onDismiss: () -> Unit,
    onConfirm: (SongSortKey, Boolean) -> Unit,
    initialKey: SongSortKey = SongSortKey.TITLE,
    initialAscending: Boolean = true,
) {
    var key by remember { mutableStateOf(initialKey) }
    var ascending by remember { mutableStateOf(initialAscending) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Сортировка") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                listOf(
                    SongSortKey.TITLE to "Название",
                    SongSortKey.ARTIST to "Исполнитель",
                    SongSortKey.ALBUM to "Альбом",
                    SongSortKey.DURATION to "Длительность",
                    SongSortKey.RATING to "Оценка",
                    SongSortKey.DATE_ADDED to "Дата добавления",
                ).forEach { (value, label) ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable { key = value },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = key == value, onClick = { key = value })
                        Text(label)
                    }
                }
                Text(
                    "Порядок:",
                    modifier = Modifier.padding(top = 8.dp, bottom = 4.dp),
                    style = MaterialTheme.typography.titleSmall,
                )
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable { ascending = true }
                        .padding(start = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(selected = ascending, onClick = { ascending = true })
                    Text("По возрастанию")
                }
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable { ascending = false }
                        .padding(start = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(selected = !ascending, onClick = { ascending = false })
                    Text("По убыванию")
                }
            }
        },
        confirmButton = { TextButton(onClick = { onConfirm(key, ascending) }) { Text("Сортировать") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } },
    )
}

@Composable
private fun FolderSortDialog(
    onDismiss: () -> Unit,
    onConfirm: (FolderSortKey, Boolean) -> Unit,
    initialKey: FolderSortKey = FolderSortKey.NAME,
    initialAscending: Boolean = true,
) {
    var key by remember { mutableStateOf(initialKey) }
    var ascending by remember { mutableStateOf(initialAscending) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Сортировка") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                listOf(
                    FolderSortKey.NAME to "Имя",
                    FolderSortKey.SONG_COUNT to "Число песен",
                    FolderSortKey.DURATION to "Длительность",
                ).forEach { (value, label) ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable { key = value },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = key == value, onClick = { key = value })
                        Text(label)
                    }
                }
                Text(
                    "Порядок:",
                    modifier = Modifier.padding(top = 8.dp, bottom = 4.dp),
                    style = MaterialTheme.typography.titleSmall,
                )
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable { ascending = true }
                        .padding(start = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(selected = ascending, onClick = { ascending = true })
                    Text("По возрастанию")
                }
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable { ascending = false }
                        .padding(start = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(selected = !ascending, onClick = { ascending = false })
                    Text("По убыванию")
                }
            }
        },
        confirmButton = { TextButton(onClick = { onConfirm(key, ascending) }) { Text("Сортировать") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } },
    )
}

@Composable
private fun CombineQueuesDialog(
    queues: List<PlaybackQueue>,
    songs: List<Song>,
    onDismiss: () -> Unit,
    onConfirm: (Int, Int, QueueSetOp, String) -> Unit,
) {
    var left by remember { mutableStateOf(queues.firstOrNull()) }
    var right by remember { mutableStateOf(queues.getOrNull(1) ?: queues.firstOrNull()) }
    var op by remember { mutableStateOf(QueueSetOp.UNION) }
    var name by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Операция над очередями") },
        text = {
            Column {
                DropdownField(
                    label = "Первая очередь",
                    value = left,
                    options = queues,
                    optionLabel = {
                        "${it.name} (${formatSongCount(it.songIds.size, idsDurationMs(it.songIds, songs))})"
                    },
                    onSelect = { left = it },
                )
                Spacer(Modifier.height(8.dp))
                DropdownField(
                    label = "Вторая очередь",
                    value = right,
                    options = queues,
                    optionLabel = {
                        "${it.name} (${formatSongCount(it.songIds.size, idsDurationMs(it.songIds, songs))})"
                    },
                    onSelect = { right = it },
                )
                Spacer(Modifier.height(8.dp))
                DropdownField(
                    label = "Операция",
                    value = op,
                    options = QueueSetOp.entries,
                    optionLabel = {
                        when (it) {
                            QueueSetOp.UNION -> "Объединение"
                            QueueSetOp.DIFFERENCE -> "Разность"
                            QueueSetOp.INTERSECTION -> "Пересечение"
                            QueueSetOp.SYMMETRIC_DIFFERENCE -> "Симметрическая разность"
                        }
                    },
                    onSelect = { op = it },
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Имя новой очереди") },
                    singleLine = true,
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val leftId = left?.id
                    val rightId = right?.id
                    if (leftId != null && rightId != null) {
                        onConfirm(leftId, rightId, op, name)
                    }
                },
                enabled = left != null && right != null && name.isNotBlank(),
            ) { Text("Создать") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FolderTagDialog(
    folderName: String,
    songCount: Int,
    durationMs: Long,
    tags: List<Tag>,
    title: String = "Тегировать «$folderName»",
    confirmLabel: String = "Назначить",
    onDismiss: () -> Unit,
    onCreateTag: (String) -> Unit,
    onConfirm: (List<Long>, Boolean) -> Unit,
) {
    var selected by remember { mutableStateOf(setOf<Long>()) }
    var recursive by remember { mutableStateOf(true) }
    var newTag by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    if (recursive) {
                        "Будет отмечено до ${formatSongCount(songCount, durationMs)}, включая вложенные папки."
                    } else {
                        "Будут отмечены аудиофайлы только в этой папке: ${formatSongCount(songCount, durationMs)}."
                    },
                )
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable { recursive = !recursive }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(checked = recursive, onCheckedChange = { recursive = it })
                    Text("Включая подпапки")
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TagPins.ordered(tags, LocalAppSettings.current.pinnedTagIds).forEach { tag ->
                        FilterChip(
                            selected = tag.id in selected,
                            onClick = {
                                selected = if (tag.id in selected) selected - tag.id else selected + tag.id
                            },
                            label = { Text(tag.name) },
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = newTag,
                    onValueChange = { newTag = it },
                    label = { Text("Новый тег") },
                    singleLine = true,
                )
                TextButton(
                    onClick = {
                        if (newTag.isNotBlank()) {
                            onCreateTag(newTag)
                            newTag = ""
                        }
                    },
                ) { Text("Создать тег") }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(selected.toList(), recursive) },
                enabled = selected.isNotEmpty(),
            ) { Text(confirmLabel) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } },
    )
}

private fun stationFilterLabel(station: Station?, tags: List<Tag>): String {
    if (station == null) return "Станция обновляется при входе"
    if (station.filter.unavailableOnly) {
        return "Песни, чей файл больше не открывается · обновляется при входе"
    }
    val parts = buildList {
        if (station.filter.titleQuery.isNotBlank()) add("«${station.filter.titleQuery}»")
        if (station.filter.albumQuery.isNotBlank()) add("альбом «${station.filter.albumQuery}»")
        station.filter.minDurationMs?.let { add("от ${formatDuration(it)}") }
        station.filter.maxDurationMs?.let { max ->
            add(
                if (station.filter.maxDurationExclusive) {
                    if (max < 60_000L) "короче ${max / 1000L} с" else "короче ${formatDuration(max)}"
                } else {
                    "до ${formatDuration(max)}"
                },
            )
        }
        station.filter.minUserTagCount?.let { add("от $it своих тегов") }
        station.filter.maxUserTagCount?.let { add("до $it своих тегов") }
        station.filter.minRating?.let { add("от $it/10") }
        station.filter.maxRating?.let { add("до $it/10") }
        val tagNames = station.filter.requiredTagIds.map { id ->
            tags.firstOrNull { it.id == id }?.name ?: "удалённый тег"
        }
        if (tagNames.isNotEmpty()) {
            add(
                if (station.filter.matchAnyRequiredTag) {
                    tagNames.joinToString(" или ")
                } else {
                    tagNames.joinToString(" + ")
                },
            )
        }
        val excludedNames = station.filter.excludedTagIds.map { id ->
            tags.firstOrNull { it.id == id }?.name ?: "удалённый тег"
        }
        if (excludedNames.isNotEmpty()) add("без " + excludedNames.joinToString(", "))
    }
    return if (parts.isEmpty()) {
        "Все песни · обновляется при входе"
    } else {
        parts.joinToString(" · ") + " · обновляется при входе"
    }
}

@Composable
private fun ConfirmDialog(
    title: String,
    text: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    confirmLabel: String = "Удалить",
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(text) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(confirmLabel) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T> DropdownField(
    label: String,
    value: T?,
    options: List<T>,
    optionLabel: (T) -> String,
    onSelect: (T) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
    ) {
        OutlinedTextField(
            value = value?.let(optionLabel).orEmpty(),
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth(),
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(optionLabel(option)) },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    },
                )
            }
        }
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
internal fun CyclicTabBar(
    currentRoute: String,
    onSelect: (Tab) -> Unit,
) {
    val hidden = LocalAppSettings.current.hiddenTabs
    val tabs = Tab.entries.filter { HiddenTabs.visible(hidden, it.route) }
    val repeats = 80
    val cycle = tabs.size.coerceAtLeast(1)
    val startIndex = (repeats / 2) * cycle
    val listState = key(tabs) { rememberLazyListState(initialFirstVisibleItemIndex = startIndex) }
    LaunchedEffect(listState) {
        snapshotFlow { listState.firstVisibleItemIndex }.collect { index ->
            if (index < cycle * 2 || index > repeats * cycle - cycle * 4) {
                listState.scrollToItem(startIndex + index % cycle, listState.firstVisibleItemScrollOffset)
            }
        }
    }
    Surface(color = MaterialTheme.colorScheme.surfaceContainer) {
        BoxWithConstraints(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding(),
        ) {
        val tabWidth = maxWidth / 4
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp),
            state = listState,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items(repeats * cycle) { index ->
                val tab = tabs[index % cycle]
                val selected = tabSelected(tab, currentRoute)
                Column(
                    modifier = Modifier
                        .width(tabWidth)
                        .clickable { onSelect(tab) }
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(
                                if (selected) MaterialTheme.colorScheme.secondaryContainer
                                else Color.Transparent,
                            )
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = when (tab) {
                                Tab.Home -> Icons.Default.Home
                                Tab.Library -> Icons.Default.LibraryMusic
                                Tab.Queues -> Icons.AutoMirrored.Filled.QueueMusic
                                Tab.Stations -> Icons.Default.Radio
                                Tab.Tags -> Icons.Default.Tag
                                Tab.Artists -> Icons.Default.Person
                                Tab.Albums -> Icons.Default.Album
                                Tab.Folders -> Icons.Default.Folder
                            },
                            contentDescription = tab.label,
                            tint = if (selected) {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    }
                    FitText(
                        tab.label,
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }
        }
        }
    }
}

private fun String.isKnownAlbum(): Boolean = SongLists.isKnownAlbum(this)

private fun tabSelected(tab: Tab, currentRoute: String): Boolean = when (tab) {
    Tab.Queues -> currentRoute == tab.route || currentRoute.startsWith("queue/")
    Tab.Stations -> currentRoute == tab.route || currentRoute.startsWith("station/")
    Tab.Tags -> currentRoute == tab.route || currentRoute.startsWith("tag/")
    Tab.Artists -> currentRoute == tab.route || currentRoute.startsWith("artist/")
    Tab.Albums -> currentRoute == tab.route || currentRoute.startsWith("album/")
    else -> currentRoute == tab.route || currentRoute.startsWith(tab.route)
}

private sealed interface TitleRename {
    data class TagName(val id: Long) : TitleRename
    data class QueueName(val id: Int) : TitleRename
    data class StationName(val id: Long) : TitleRename
}

@Composable
internal fun EditableScreenTitle(
    title: String,
    editable: Boolean,
    editing: Boolean,
    draft: String,
    onStartEditing: () -> Unit,
    onDraftChange: (String) -> Unit,
    onCommit: () -> Unit,
) {
    if (editing && editable) {
        val focusRequester = remember { FocusRequester() }
        val keyboard = LocalSoftwareKeyboardController.current
        var hadFocus by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) {
            focusRequester.requestFocus()
            keyboard?.show()
        }
        BasicTextField(
            value = draft,
            onValueChange = onDraftChange,
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusRequester)
                .onFocusChanged { focus ->
                    if (focus.isFocused) {
                        hadFocus = true
                    } else if (hadFocus) {
                        onCommit()
                    }
                }
                .testTag("screen-title-edit"),
            singleLine = true,
            textStyle = MaterialTheme.typography.titleLarge.copy(
                color = MaterialTheme.colorScheme.onSurface,
            ),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onCommit() }),
        )
    } else {
        MarqueeText(
            title,
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (editable) {
                        Modifier.clickable(onClick = onStartEditing)
                    } else {
                        Modifier
                    },
                )
                .testTag("screen-title"),
            style = MaterialTheme.typography.titleLarge,
        )
    }
}

@Composable
private fun MarqueeText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyLarge,
    color: Color = Color.Unspecified,
    fontWeight: FontWeight? = null,
    scrolling: Boolean = true,
    fillWidth: Boolean = true,
    textAlign: TextAlign = TextAlign.Start,
) {
    val settings = LocalAppSettings.current
    val listScrolling = LocalListScrolling.current
    val scaledStyle = style.scaled(ListFontSize.scale(settings.listFontSize))
    BoxWithConstraints(modifier) {
        var overflows by remember(text, scaledStyle, fontWeight, constraints.maxWidth) { mutableStateOf(false) }
        val canMarquee = scrolling && !listScrolling && settings.marqueeEnabled && constraints.hasBoundedWidth
        val width = if (fillWidth) Modifier.fillMaxWidth() else Modifier
        Text(
            text = text,
            modifier = if (overflows && canMarquee) {
                width.basicMarquee(
                    iterations = Int.MAX_VALUE,
                    velocity = MarqueeSpeed.velocityDp(settings.marqueeSpeed).dp,
                )
            } else {
                width
            },
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip,
            textAlign = textAlign,
            onTextLayout = { layout ->
                if (!overflows && !listScrolling && (layout.hasVisualOverflow || layout.didOverflowWidth)) {
                    overflows = true
                }
            },
            style = scaledStyle,
            color = color,
            fontWeight = fontWeight,
        )
    }
}

private fun TextStyle.scaled(scale: Float): TextStyle {
    if (scale == 1f) return this
    return copy(
        fontSize = if (fontSize.type == TextUnitType.Sp) fontSize * scale else fontSize,
        lineHeight = if (lineHeight.type == TextUnitType.Sp) lineHeight * scale else lineHeight,
    )
}

private val FilterBoundMinutesWidth = 88.dp
private val FilterBoundTagsWidth = 128.dp
private val FilterBoundRatingWidth = 104.dp
private val FilterBoundFieldHeight = 48.dp

@Composable
private fun FilterBoundRow(content: @Composable () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(top = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        content()
    }
}

@Composable
private fun FilterBoundField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    width: Dp,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val floated = focused || value.isNotEmpty()
    val borderColor = if (focused) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outline
    }
    val labelColor = if (focused) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    var labelWidthPx by remember(label) { mutableFloatStateOf(0f) }
    val strokeWidth = if (focused) 2.dp else 1.dp
    Box(
        Modifier
            .width(width)
            .height(FilterBoundFieldHeight)
            .testTag("filter-bound-$label")
            .drawBehind {
                val gapPad = 3.dp.toPx()
                val labelStart = 8.dp.toPx()
                drawFilterBoundBorder(
                    color = borderColor,
                    strokeWidth = strokeWidth.toPx(),
                    cornerRadius = 4.dp.toPx(),
                    gapStart = if (floated && labelWidthPx > 0f) labelStart - gapPad else null,
                    gapEnd = if (floated && labelWidthPx > 0f) labelStart + labelWidthPx + gapPad else null,
                )
            }
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        if (floated) {
            MarqueeText(
                text = label,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(y = (-8).dp)
                    .widthIn(max = width - 16.dp)
                    .onSizeChanged { labelWidthPx = it.width.toFloat() },
                style = MaterialTheme.typography.labelSmall,
                color = labelColor,
                fillWidth = false,
            )
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = if (floated) 4.dp else 0.dp),
            singleLine = true,
            textStyle = MaterialTheme.typography.bodySmall.copy(
                color = MaterialTheme.colorScheme.onSurface,
            ),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            interactionSource = interactionSource,
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            decorationBox = { innerTextField ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (!floated) {
                        MarqueeText(
                            text = label,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    innerTextField()
                }
            },
        )
    }
}

private fun DrawScope.drawFilterBoundBorder(
    color: Color,
    strokeWidth: Float,
    cornerRadius: Float,
    gapStart: Float?,
    gapEnd: Float?,
) {
    val half = strokeWidth / 2f
    val left = half
    val top = half
    val right = size.width - half
    val bottom = size.height - half
    val radius = cornerRadius.coerceAtMost((right - left) / 2f).coerceAtMost((bottom - top) / 2f)
    val path = Path()
    if (gapStart == null || gapEnd == null || gapEnd <= gapStart) {
        path.addRoundRect(
            RoundRect(
                left = left,
                top = top,
                right = right,
                bottom = bottom,
                cornerRadius = CornerRadius(radius, radius),
            ),
        )
    } else {
        val gapFrom = gapStart.coerceIn(left + radius, right - radius)
        val gapTo = gapEnd.coerceIn(gapFrom, right - radius)
        path.moveTo(gapTo, top)
        path.lineTo(right - radius, top)
        path.arcTo(Rect(right - 2f * radius, top, right, top + 2f * radius), -90f, 90f, false)
        path.lineTo(right, bottom - radius)
        path.arcTo(Rect(right - 2f * radius, bottom - 2f * radius, right, bottom), 0f, 90f, false)
        path.lineTo(left + radius, bottom)
        path.arcTo(Rect(left, bottom - 2f * radius, left + 2f * radius, bottom), 90f, 90f, false)
        path.lineTo(left, top + radius)
        path.arcTo(Rect(left, top, left + 2f * radius, top + 2f * radius), 180f, 90f, false)
        path.lineTo(gapFrom, top)
    }
    drawPath(path, color = color, style = Stroke(width = strokeWidth))
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FilterSelectedTagStrip(
    tags: List<Tag>,
    required: Set<Long>,
    excluded: Set<Long>,
    matchAny: Boolean,
    onClear: (Long) -> Unit,
) {
    val requiredTags = tags.filter { it.id in required }
    val excludedTags = tags.filter { it.id in excluded }
    if (requiredTags.isEmpty() && excludedTags.isEmpty()) return
    FlowRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (matchAny && requiredTags.isNotEmpty()) {
            Text(
                "Любой из",
                modifier = Modifier.padding(top = 10.dp),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        requiredTags.forEach { tag ->
            FilterSearchTagChip(
                tag = tag,
                required = true,
                excluded = false,
                onClick = { onClear(tag.id) },
            )
        }
        if (excludedTags.isNotEmpty()) {
            Text(
                "Кроме",
                modifier = Modifier.padding(top = 10.dp),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        excludedTags.forEach { tag ->
            FilterSearchTagChip(
                tag = tag,
                required = false,
                excluded = true,
                onClick = { onClear(tag.id) },
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun FilterTagPanel(
    tags: List<Tag>,
    songs: List<Song>,
    songTags: Map<Long, List<Tag>>,
    required: Set<Long>,
    excluded: Set<Long>,
    openGroups: Set<String>,
    userTagQuery: String,
    userTagSortByCount: Boolean,
    userTagSortAscending: Boolean,
    pinnedTagIds: List<Long>,
    recentTagIds: List<Long>,
    durationClearVisible: Boolean,
    ratingClearVisible: Boolean,
    tagsClearVisible: Boolean,
    onToggleGroup: (String) -> Unit,
    onUserTagQuery: (String) -> Unit,
    onUserTagSort: (Boolean, Boolean) -> Unit,
    onToggleTag: (Long) -> Unit,
    onClearDuration: () -> Unit,
    onClearRating: () -> Unit,
    onClearTags: () -> Unit,
) {
    val durationTags = tags.filter { it.isAutomatic }
    val ratingTags = tags.filter { RatingTags.isRatingTag(it.name) }
        .sortedBy { RatingTags.sortKey(it.name) }
    val userTags = tags.filter { !it.isAutomatic && !RatingTags.isRatingTag(it.name) }
    val counts = remember(songs, songTags) {
        val next = mutableMapOf<Long, Int>()
        songs.forEach { song ->
            songTags[song.id].orEmpty().forEach { tag ->
                next[tag.id] = (next[tag.id] ?: 0) + 1
            }
        }
        next
    }
    val orderedUserTags = remember(
        userTags,
        pinnedTagIds,
        recentTagIds,
        counts,
        userTagSortByCount,
        userTagSortAscending,
        userTagQuery,
    ) {
        SearchFilterUi.orderedUserTags(
            tags = userTags,
            pinnedIds = pinnedTagIds,
            recentIds = recentTagIds,
            counts = counts,
            bySongCount = userTagSortByCount,
            ascending = userTagSortAscending,
            query = userTagQuery,
        )
    }
    val leadTags = SearchFilterUi.leadUserTags(orderedUserTags, pinnedTagIds, recentTagIds)
    val restTags = SearchFilterUi.restUserTags(orderedUserTags, pinnedTagIds, recentTagIds)
    val byName = !userTagSortByCount
    val letterGroups = if (byName) SearchFilterUi.letterGroups(restTags) else emptyList()
    val showLetters = byName && letterGroups.size >= 2
    val durationOpen = FilterPanelGroups.DURATION in openGroups
    val ratingOpen = FilterPanelGroups.RATING in openGroups
    val userOpen = FilterPanelGroups.USER in openGroups
    val lazyUserTags = orderedUserTags.size >= 40
    val userTagListState = rememberLazyListState()
    val letterRequesters = remember(letterGroups.map { it.first }) {
        letterGroups.associate { it.first to BringIntoViewRequester() }
    }
    val letterIndex = remember(leadTags, letterGroups, byName, restTags) {
        val index = mutableMapOf<String, Int>()
        var cursor = if (leadTags.isNotEmpty()) 1 else 0
        if (byName) {
            letterGroups.forEach { (letter, group) ->
                index[letter] = cursor
                cursor += 1 + group.chunked(8).size
            }
        }
        index
    }
    val scope = rememberCoroutineScope()
    Box(Modifier.fillMaxWidth()) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(end = if (showLetters && userOpen) 22.dp else 0.dp),
        ) {
            FilterGroupHeader(
                title = "Длительность",
                open = durationOpen,
                clearDescription = "Сбросить время",
                onClear = onClearDuration.takeIf { durationClearVisible },
                onToggle = { onToggleGroup(FilterPanelGroups.DURATION) },
            )
            if (durationOpen && durationTags.isNotEmpty()) {
                FilterTagFlow(durationTags, required, excluded, onToggleTag)
            }
            FilterGroupHeader(
                title = "Оценки",
                open = ratingOpen,
                clearDescription = "Сбросить оценку",
                onClear = onClearRating.takeIf { ratingClearVisible },
                onToggle = { onToggleGroup(FilterPanelGroups.RATING) },
            )
            if (ratingOpen && ratingTags.isNotEmpty()) {
                FilterTagFlow(ratingTags, required, excluded, onToggleTag)
            }
            if (userTags.isNotEmpty()) {
                FilterGroupHeader(
                    title = "Свои теги",
                    open = userOpen,
                    clearDescription = "Сбросить теги",
                    onClear = onClearTags.takeIf { tagsClearVisible },
                    onToggle = { onToggleGroup(FilterPanelGroups.USER) },
                )
                if (userOpen) {
                    if (userTags.size >= SearchFilterUi.USER_TAG_SEARCH_MIN) {
                        OutlinedTextField(
                            value = userTagQuery,
                            onValueChange = onUserTagQuery,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 4.dp),
                            singleLine = true,
                            label = { Text("Найти тег") },
                        )
                    }
                    if (userTags.size >= 2) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(bottom = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            FilterChip(
                                selected = !userTagSortByCount,
                                onClick = { onUserTagSort(false, userTagSortAscending) },
                                label = { FitText("По имени") },
                            )
                            FilterChip(
                                selected = userTagSortByCount,
                                onClick = { onUserTagSort(true, userTagSortAscending) },
                                label = { FitText("По числу песен") },
                            )
                            FilterChip(
                                selected = true,
                                onClick = { onUserTagSort(userTagSortByCount, !userTagSortAscending) },
                                label = {
                                    Icon(
                                        if (userTagSortAscending) {
                                            Icons.Default.KeyboardArrowDown
                                        } else {
                                            Icons.Default.KeyboardArrowUp
                                        },
                                        contentDescription = if (userTagSortAscending) {
                                            "По возрастанию"
                                        } else {
                                            "По убыванию"
                                        },
                                    )
                                },
                            )
                        }
                    }
                    if (!lazyUserTags) {
                        if (leadTags.isNotEmpty()) {
                            FilterTagFlow(leadTags, required, excluded, onToggleTag)
                        }
                        if (byName) {
                            letterGroups.forEach { (letter, group) ->
                                Column(
                                    Modifier.bringIntoViewRequester(
                                        letterRequesters.getValue(letter),
                                    ),
                                ) {
                                    if (showLetters) {
                                        Text(
                                            letter,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    FilterTagFlow(group, required, excluded, onToggleTag)
                                }
                            }
                        } else if (restTags.isNotEmpty()) {
                            FilterTagFlow(restTags, required, excluded, onToggleTag)
                        }
                    } else {
                        LazyColumn(
                            state = userTagListState,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(320.dp),
                        ) {
                            if (leadTags.isNotEmpty()) {
                                item(key = "lead-tags") {
                                    FilterTagFlow(leadTags, required, excluded, onToggleTag)
                                }
                            }
                            if (byName) {
                                letterGroups.forEach { (letter, group) ->
                                    item(key = "letter-$letter") {
                                        if (showLetters) {
                                            Text(
                                                letter,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                    items(group.chunked(8), key = { row -> "letter-$letter-${row.first().id}" }) { row ->
                                        FilterTagFlow(row, required, excluded, onToggleTag)
                                    }
                                }
                            } else if (restTags.isNotEmpty()) {
                                items(restTags.chunked(8), key = { row -> "rest-${row.first().id}" }) { row ->
                                    FilterTagFlow(row, required, excluded, onToggleTag)
                                }
                            }
                        }
                    }
                }
            }
        }
        if (showLetters && userOpen) {
            Column(
                Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 2.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                letterGroups.forEach { (letter, _) ->
                    Text(
                        letter,
                        modifier = Modifier
                            .clickable {
                                if (lazyUserTags) {
                                    val target = letterIndex[letter] ?: return@clickable
                                    scope.launch { userTagListState.scrollToItem(target) }
                                } else {
                                    scope.launch { letterRequesters[letter]?.bringIntoView() }
                                }
                            }
                            .padding(horizontal = 4.dp, vertical = 1.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}

@Composable
private fun FilterGroupHeader(
    title: String,
    open: Boolean,
    clearDescription: String,
    onClear: (() -> Unit)?,
    onToggle: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            Modifier
                .weight(1f)
                .clickable(onClick = onToggle)
                .padding(vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = if (open) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = if (open) "Свернуть $title" else "Открыть $title",
                modifier = Modifier.size(20.dp),
            )
            Text(
                title,
                modifier = Modifier.padding(start = 4.dp),
                style = MaterialTheme.typography.labelLarge,
            )
        }
        if (onClear != null) {
            IconButton(
                onClick = onClear,
                modifier = Modifier.size(36.dp),
            ) {
                Icon(Icons.Default.Close, contentDescription = clearDescription)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FilterTagFlow(
    tags: List<Tag>,
    required: Set<Long>,
    excluded: Set<Long>,
    onToggle: (Long) -> Unit,
) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        tags.forEach { tag ->
            FilterSearchTagChip(
                tag = tag,
                required = tag.id in required,
                excluded = tag.id in excluded,
                onClick = { onToggle(tag.id) },
            )
        }
    }
}

@Composable
private fun FilterSearchTagChip(
    tag: Tag,
    required: Boolean,
    excluded: Boolean,
    onClick: () -> Unit,
) {
    FilterChip(
        selected = required,
        onClick = onClick,
        modifier = if (excluded) {
            Modifier.border(
                width = 1.5.dp,
                color = MaterialTheme.colorScheme.onSurface,
                shape = RoundedCornerShape(8.dp),
            )
        } else {
            Modifier
        },
        label = {
            Text(
                text = if (excluded) "без ${tag.name}" else tag.name,
                textDecoration = if (excluded) TextDecoration.LineThrough else TextDecoration.None,
            )
        },
    )
}

@Composable
private fun MoreActions(content: @Composable androidx.compose.foundation.layout.ColumnScope.(dismiss: () -> Unit) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        TextButton(onClick = { expanded = true }) { FitText("Ещё") }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            content { expanded = false }
        }
    }
}

@Composable
private fun IconAction(
    onClick: () -> Unit,
    icon: ImageVector,
    description: String,
    enabled: Boolean = true,
) {
    IconButton(onClick = onClick, enabled = enabled) {
        Icon(icon, contentDescription = description)
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun FitText(
    text: String,
    style: TextStyle = MaterialTheme.typography.labelLarge,
    minSize: TextUnit = 10.sp,
) {
    val words = text.split(' ').filter { it.isNotEmpty() }
    if (words.size == 1) {
        MarqueeText(text = text, style = style, fillWidth = false)
    } else {
        Text(
            text = text,
            style = style.copy(hyphens = androidx.compose.ui.text.style.Hyphens.None),
            softWrap = true,
            maxLines = 3,
            overflow = TextOverflow.Clip,
        )
    }
}


@Composable
internal fun SettingsScreen(
    settings: AppSettings,
    scanning: Boolean,
    appVersion: String,
    onTheme: (String) -> Unit,
    onShowTags: (Boolean) -> Unit,
    onShowDurationTags: (Boolean) -> Unit,
    onShowRating: (Boolean) -> Unit,
    onShowAlbum: (Boolean) -> Unit,
    onGuessArtist: (Boolean) -> Unit = {},
    onShowUnavailable: (Boolean) -> Unit,
    onSongGap: (Long) -> Unit,
    onTimerFade: (Long) -> Unit,
    onSongFade: (Long) -> Unit,
    onSongFadeIn: (Long) -> Unit,
    onCrossfade: (Boolean) -> Unit = {},
    onCrossfadeMs: (Long) -> Unit = {},
    onCompact: (Boolean) -> Unit,
    onCoverSize: (String) -> Unit = {},
    weekStats: ListenSummary = ListenSummary(0L, emptyList(), emptyList()),
    monthStats: ListenSummary = ListenSummary(0L, emptyList(), emptyList()),
    onKeepScreen: (String) -> Unit,
    onStopOnClose: (Boolean) -> Unit,
    onAssignCreatedTag: (Boolean) -> Unit,
    onScanOnStart: (Boolean) -> Unit,
    onSkipSilence: (Boolean) -> Unit,
    onNormalizeVolume: (Boolean) -> Unit,
    onGenerateSoundCover: (Boolean) -> Unit,
    onRecentQueueLimit: (Int) -> Unit,
    libraryFolders: List<String>,
    onToggleLibraryFolder: (String, Boolean) -> Unit,
    librarySummary: String = "",
    onRescan: () -> Unit,
    onBackup: () -> Unit,
    onShareBackup: () -> Unit,
    onRestore: () -> Unit,
    onMergeBackup: () -> Unit,
    onBackupReminder: (Boolean) -> Unit = {},
    onBackupReminderTagsCreated: (Boolean) -> Unit = {},
    onBackupReminderTagsAssigned: (Boolean) -> Unit = {},
    onBackupReminderTagsRemoved: (Boolean) -> Unit = {},
    onBackupReminderQueuesCreated: (Boolean) -> Unit = {},
    onBackupReminderQueuesDeleted: (Boolean) -> Unit = {},
    onResetSettings: () -> Unit = {},
    onProfile: (String) -> Unit = {},
    onResetDatabase: () -> Unit = {},
    onStartTabMode: (String) -> Unit = {},
    onHomeSectionVisible: (String, Boolean) -> Unit = { _, _ -> },
    onMarqueeEnabled: (Boolean) -> Unit = {},
    onMarqueeSpeed: (String) -> Unit = {},
    onListFontSize: (String) -> Unit = {},
    onShowSongPath: (Boolean) -> Unit = {},
    onShowAlbumOther: (Boolean) -> Unit = {},
    onShowMiniCover: (Boolean) -> Unit = {},
    onPauseWired: (Boolean) -> Unit = {},
    onPauseBluetooth: (Boolean) -> Unit = {},
    onResumeReconnect: (Boolean) -> Unit = {},
    onResumeOnStart: (Boolean) -> Unit = {},
    onRecentMinListen: (Int) -> Unit = {},
    onPlayOnBluetooth: (Boolean) -> Unit = {},
    onRestoreSetting: (String) -> Unit = {},
    onConfirmShuffle: (Boolean) -> Unit = {},
    onMiniHighlight: (Boolean) -> Unit = {},
    onMiniPreviousRestart: (Long) -> Unit = {},
    onPlayerPreviousRestart: (Long) -> Unit = {},
    onMinLibraryDuration: (Int) -> Unit = {},
    onShowOriginalTitles: (Boolean) -> Unit = {},
    onAudioFocusMode: (String) -> Unit = {},
    onShowMiniRemaining: (Boolean) -> Unit = {},
    onShowMiniNext: (Boolean) -> Unit = {},
    onVolumeKeysSkip: (Boolean) -> Unit = {},
    onHomeIdleMinutes: (Int) -> Unit = {},
    onTabVisible: (String, Boolean) -> Unit = { _, _ -> },
    onShowListRemaining: (Boolean) -> Unit = {},
    onShowSongDetails: (Boolean) -> Unit = {},
    onHapticFeedback: (Boolean) -> Unit = {},
    onShowSoundCoverInMini: (Boolean) -> Unit = {},
    onPauseOnBackground: (Boolean) -> Unit = {},
    onRestoreSettings: () -> Unit = {},
    onReplayIntro: () -> Unit = {},
    onClearListenStats: () -> Unit = {},
    onOpenGuide: () -> Unit,
    onOpenRepository: () -> Unit,
    onOpenLatestRelease: () -> Unit,
    onOpenChangelog: () -> Unit,
    onOpenEqualizer: () -> Unit = {},
    unavailableSongCount: Int = 0,
    stationsTabVisible: Boolean = true,
    onOpenUnavailable: () -> Unit = {},
) {
    CompositionLocalProvider(
        LocalAppSettings provides settings,
        LocalRestoreSetting provides onRestoreSetting,
    ) {
    var pickingTheme by remember { mutableStateOf(false) }
    var pickingProfile by remember { mutableStateOf(false) }
    var pickingGap by remember { mutableStateOf(false) }
    var pickingCoverSize by remember { mutableStateOf(false) }
    var pickingFade by remember { mutableStateOf(false) }
    var pickingSongFade by remember { mutableStateOf(false) }
    var pickingSongFadeIn by remember { mutableStateOf(false) }
    var pickingCrossfade by remember { mutableStateOf(false) }
    var confirmRestore by remember { mutableStateOf(false) }
    var confirmMerge by remember { mutableStateOf(false) }
    var confirmReset by remember { mutableStateOf(false) }
    var confirmResetDatabase by remember { mutableStateOf(false) }
    var confirmClearStats by remember { mutableStateOf(false) }
    var pickingStartTab by remember { mutableStateOf(false) }
    var pickingHomeSections by remember { mutableStateOf(false) }
    var pickingMarqueeSpeed by remember { mutableStateOf(false) }
    var pickingFontSize by remember { mutableStateOf(false) }
    var pickingKeepScreen by remember { mutableStateOf(false) }
    var pickingMiniPrevious by remember { mutableStateOf(false) }
    var pickingPlayerPrevious by remember { mutableStateOf(false) }
    var pickingAudioFocus by remember { mutableStateOf(false) }
    var pickingHomeIdle by remember { mutableStateOf(false) }
    var pickingHiddenTabs by remember { mutableStateOf(false) }
    var confirmRestoreSettings by remember { mutableStateOf(false) }
    var minDurationText by remember { mutableStateOf(settings.minLibraryDurationSec.toString()) }
    LaunchedEffect(settings.minLibraryDurationSec) {
        if (LibraryMinDuration.parseSeconds(minDurationText) != settings.minLibraryDurationSec) {
            minDurationText = settings.minLibraryDurationSec.toString()
        }
    }
    var recentMinText by remember { mutableStateOf(settings.recentMinListenSec.toString()) }
    LaunchedEffect(settings.recentMinListenSec) {
        if (RecentListen.parseSeconds(recentMinText) != settings.recentMinListenSec) {
            recentMinText = settings.recentMinListenSec.toString()
        }
    }
    var settingsQuery by remember { mutableStateOf("") }
    var originFilter by rememberSaveable { mutableStateOf("") }
    var collapsedSections by rememberSaveable { mutableStateOf(setOf<String>()) }
    var pickingFolders by remember { mutableStateOf(false) }
    var pickingRecent by remember { mutableStateOf(false) }
    val themeTitle = AppThemes.option(settings.themeId).title
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        OutlinedTextField(
            value = settingsQuery,
            onValueChange = { settingsQuery = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text("Поиск по настройкам") },
        )
        Spacer(Modifier.height(8.dp))
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(
                selected = originFilter == "profile",
                onClick = { originFilter = if (originFilter == "profile") "" else "profile" },
                label = { Text("Только из профиля") },
                modifier = Modifier.testTag("settings-filter-profile"),
            )
            FilterChip(
                selected = originFilter == "user",
                onClick = { originFilter = if (originFilter == "user") "" else "user" },
                label = { Text("Только изменённые мной") },
                modifier = Modifier.testTag("settings-filter-user"),
            )
        }
        Spacer(Modifier.height(8.dp))
        if (settingsItemVisible(settings, settingsQuery, originFilter, "Профиль настроек", "Базовый", "Минимальный", "Экономный", "Подробный", "Прослушивание")) {
        SettingsSectionTitle("Профиль", settingsSectionOpen(collapsedSections, settingsQuery, originFilter, "profile")) {
            collapsedSections = if ("profile" in collapsedSections) collapsedSections - "profile" else collapsedSections + "profile"
        }
        if (settingsSectionOpen(collapsedSections, settingsQuery, originFilter, "profile")) {
        SettingsValueRow(
            title = "Профиль настроек",
            value = com.pasa.musicplayer.data.SettingsProfiles.option(settings.settingsProfileId).title,
            description = com.pasa.musicplayer.data.SettingsProfiles.option(settings.settingsProfileId).description,
            onClick = { pickingProfile = true },
        )
        }
        }
        if (settingsItemVisible(settings, settingsQuery, originFilter, "Оформление", "Тема")) {
        SettingsSectionTitle("Оформление", settingsSectionOpen(collapsedSections, settingsQuery, originFilter, "theme")) {
            collapsedSections = if ("theme" in collapsedSections) collapsedSections - "theme" else collapsedSections + "theme"
        }
        if (settingsSectionOpen(collapsedSections, settingsQuery, originFilter, "theme")) {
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
                    themeTitle,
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
                AppThemes.option(settings.themeId).preview.forEach { color ->
                    Box(
                        Modifier
                            .size(18.dp)
                            .background(color)
                            .border(1.dp, MaterialTheme.colorScheme.outline),
                    )
                }
            }
        }
        }
        }
        if (settingsItemVisible(settings, settingsQuery, originFilter, "Вкладка после запуска", "Время до вкладки «Главное»")) {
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
        }
        if (settingsItemVisible(settings, settingsQuery, originFilter, "Блоки вкладки «Главное»", *HomeSections.ALL.map { it.second }.toTypedArray())) {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable { pickingHomeSections = true }
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                SettingsTitleRow("Блоки вкладки «Главное»")
                Text(
                    "Какие разделы показывать на вкладке «Главное»",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                SettingsPerformanceHint("Блоки вкладки «Главное»")
            }
        }
        }
        if (settingsItemVisible(settings, settingsQuery, originFilter, "Вкладки", *HiddenTabs.HIDEABLE.map { it.second }.toTypedArray())) {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable { pickingHiddenTabs = true }
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                SettingsTitleRow("Вкладки")
                Text(
                    "Какие нижние вкладки показывать",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                SettingsPerformanceHint("Вкладки")
            }
        }
        }
        Spacer(Modifier.height(8.dp))
        if (settingsItemVisible(settings, settingsQuery, originFilter, 
                "Списки и воспроизведение",
                "Теги в списках песен",
                "Показывать теги продолжительности",
                "Показывать оценку",
                "Показывать альбом",
                "Угадывать исполнителя по названию трека",
                "Показывать недоступные песни",
                "Пауза между песнями",
                "Время понижения громкости песни перед сигналом таймера",
                "Время понижения громкости перед окончанием песни",
                "Время повышения громкости в начале песни",
                "Сводить песни",
                "Время сведения песен",
                "Компактный список",
                "Размер обложек в списках",
                "Не гасить экран",
                "Отключено",
                "Пока играет песня",
                "Пока открыто приложение",
                "При создании тега из открытой песни автоматически добавлять его к песне",
                "Пропускать тишину",
                "Выравнивать громкость",
                "Эквалайзер",
                "Обложка по звучанию",
                "Недавно прослушанные",
                "Считать прослушанной после",
                "Прекращать воспроизведение при закрытии приложения",
                "Продолжать последнюю песню при запуске",
                "Прокручивать длинный текст",
                "Скорость прокрутки текста",
                "Размер шрифта списков",
                "Показывать путь к файлу",
                "Показывать альбом в других списках",
                "Обложка в мини-плеере",
                "Узор по звучанию в мини-плеере",
                "Подсвечивать мини-плеер при смене песни",
                "Пауза при отключении проводных наушников",
                "Пауза при отключении Bluetooth",
                "Продолжать после подключения наушников",
                "Запускать после подключения Bluetooth",
                "Спрашивать перед перемешиванием очереди",
                "Предыдущая в мини-плеере",
                "Предыдущая в открытой песне",
                "Показывать исходное название",
                "Чужой звук",
                "Остаток песни в мини-плеере",
                "Следующая песня в мини-плеере",
                "Кнопки громкости переключают песни при выключенном экране",
                "Остаток списка",
                "Формат, битрейт, год и жанр",
                "Короткая вибрация",
                "Пауза при сворачивании приложения",
            )
        ) {
        if (settingsItemVisible(settings, settingsQuery, originFilter, "Списки и воспроизведение")) {
        SettingsSectionTitle("Списки и воспроизведение", settingsSectionOpen(collapsedSections, settingsQuery, originFilter, "lists")) {
            collapsedSections = if ("lists" in collapsedSections) collapsedSections - "lists" else collapsedSections + "lists"
        }
        }
        if (settingsSectionOpen(collapsedSections, settingsQuery, originFilter, "lists")) {
        if (settingsItemVisible(settings, settingsQuery, originFilter, "Теги в списках песен")) {
        SettingsSwitch(
            title = "Теги в списках песен",
            subtitle = "Показывать назначенные теги под названием",
            checked = settings.showTagsInLists,
            onChecked = onShowTags,
        )
        }
        if (settingsItemVisible(settings, settingsQuery, originFilter, "Показывать теги продолжительности")) {
        SettingsSwitch(
            title = "Показывать теги продолжительности",
            subtitle = "Если выключено, под песней остаются оценка и свои теги",
            checked = settings.showDurationTagsInLists,
            onChecked = onShowDurationTags,
            enabled = settings.showTagsInLists,
            indent = true,
            unavailableReason = "выключены «Теги в списках песен»",
        )
        }
        if (settingsItemVisible(settings, settingsQuery, originFilter, "Показывать оценку")) {
        SettingsSwitch(
            title = "Показывать оценку",
            subtitle = "Если выключено, оценка под песней скрыта",
            checked = settings.showRatingInLists,
            onChecked = onShowRating,
            enabled = settings.showTagsInLists,
            indent = true,
            unavailableReason = "выключены «Теги в списках песен»",
        )
        }
        if (settingsItemVisible(settings, settingsQuery, originFilter, "Показывать альбом")) {
        SettingsSwitch(
            title = "Показывать альбом",
            subtitle = "На вкладке «Песни» альбом пишется после длительности, если он известен",
            checked = settings.showAlbumInLists,
            onChecked = onShowAlbum,
        )
        }
        if (settingsItemVisible(settings, settingsQuery, originFilter, "Угадывать исполнителя по названию трека")) {
        SettingsSwitch(
            title = "Угадывать исполнителя по названию трека",
            subtitle = "Если исполнитель неизвестен, имя берётся из названия до тире",
            checked = settings.guessArtistFromTitle,
            onChecked = onGuessArtist,
        )
        }
        if (settingsItemVisible(settings, settingsQuery, originFilter, "Показывать исходное название")) {
        SettingsSwitch(
            title = "Показывать исходное название",
            subtitle = "Если включено, название показывается как в файле, без очистки",
            checked = settings.showOriginalTitles,
            onChecked = onShowOriginalTitles,
        )
        }
        if (settingsItemVisible(settings, settingsQuery, originFilter, "Показывать альбом в других списках")) {
        SettingsSwitch(
            title = "Показывать альбом в других списках",
            subtitle = "В очередях, станциях, тегах, исполнителях, папках и на вкладке «Главное»",
            checked = settings.showAlbumInOtherLists,
            onChecked = onShowAlbumOther,
        )
        }
        if (settingsItemVisible(settings, settingsQuery, originFilter, "Показывать путь к файлу")) {
        SettingsSwitch(
            title = "Показывать путь к файлу",
            subtitle = "Путь пишется под песней в списках",
            checked = settings.showSongPathInLists,
            onChecked = onShowSongPath,
        )
        }
        if (settingsItemVisible(settings, settingsQuery, originFilter, "Прокручивать длинный текст", "Скорость прокрутки текста")) {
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
            onClick = { pickingMarqueeSpeed = true },
        )
        }
        if (settingsItemVisible(settings, settingsQuery, originFilter, "Размер шрифта списков")) {
        SettingsValueRow(
            title = "Размер шрифта списков",
            value = ListFontSize.label(settings.listFontSize),
            description = "Мелкий, обычный или крупный текст в списках песен",
            onClick = { pickingFontSize = true },
        )
        }
        if (settingsItemVisible(settings, settingsQuery, originFilter, "Показывать недоступные песни")) {
        SettingsSwitch(
            title = "Показывать недоступные песни",
            subtitle = "Если выключено, песни без доступного файла скрыты из списков",
            checked = settings.showUnavailableSongs,
            onChecked = onShowUnavailable,
        )
        }
        if (settingsItemVisible(settings, settingsQuery, originFilter, "Пауза между песнями")) {
        SettingsValueRow(
            title = "Пауза между песнями",
            value = SongGap.label(settings.songGapMs),
            description = "Сколько тишины оставлять между соседними песнями",
            onClick = { pickingGap = true },
        )
        }
        if (settingsItemVisible(settings, settingsQuery, originFilter, "Время понижения громкости песни перед сигналом таймера")) {
        SettingsValueRow(
            title = "Время понижения громкости песни перед сигналом таймера",
            value = SleepTimer.fadeLabel(settings.timerFadeMs),
            description = "За сколько секунд до сигнала таймера громкость плавно убывает. При 0 секундах громкость не убывает",
            onClick = { pickingFade = true },
        )
        }
        if (settingsItemVisible(settings, settingsQuery, originFilter, "Время понижения громкости перед окончанием песни")) {
        SettingsValueRow(
            title = "Время понижения громкости перед окончанием песни",
            value = SleepTimer.fadeLabel(settings.songFadeMs),
            description = "За сколько секунд до конца песни громкость плавно убывает. При 0 секундах громкость не убывает",
            onClick = { pickingSongFade = true },
        )
        }
        if (settingsItemVisible(settings, settingsQuery, originFilter, "Время повышения громкости в начале песни")) {
        SettingsValueRow(
            title = "Время повышения громкости в начале песни",
            value = SleepTimer.fadeLabel(settings.songFadeInMs),
            description = "За сколько секунд в начале песни громкость плавно появляется. При 0 секундах песня начинается сразу",
            onClick = { pickingSongFadeIn = true },
        )
        }
        if (settingsItemVisible(settings, settingsQuery, originFilter, "Сводить песни", "Время сведения песен")) {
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
        }
        if (settingsItemVisible(settings, settingsQuery, originFilter, "Компактный список")) {
        SettingsSwitch(
            title = "Компактный список",
            subtitle = "Меньше отступов у строк песен",
            checked = settings.compactSongRows,
            onChecked = onCompact,
        )
        }
        if (settingsItemVisible(settings, settingsQuery, originFilter, "Размер обложек в списках")) {
        SettingsValueRow(
            title = "Размер обложек в списках",
            value = ListCoverSize.label(settings.listCoverSize),
            description = "Показывать в списках без обложек, небольшие или крупные картинки",
            onClick = { pickingCoverSize = true },
        )
        }
        if (settingsItemVisible(settings, settingsQuery, originFilter, "Обложка в мини-плеере", "Узор по звучанию в мини-плеере")) {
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
        }
        if (settingsItemVisible(settings, settingsQuery, originFilter, "Подсвечивать мини-плеер при смене песни")) {
        SettingsSwitch(
            title = "Подсвечивать мини-плеер при смене песни",
            subtitle = "Короткая подсветка, когда начинается другая песня",
            checked = settings.highlightMiniPlayerOnSongChange,
            onChecked = onMiniHighlight,
        )
        }
        if (settingsItemVisible(settings, settingsQuery, originFilter, "Не гасить экран", "Отключено", "Пока играет песня", "Пока открыто приложение")) {
        SettingsValueRow(
            title = "Не гасить экран",
            value = KeepScreenMode.label(settings.keepScreenMode),
            description = "Когда экран остаётся включённым: никогда, пока играет песня или пока открыто приложение",
            onClick = { pickingKeepScreen = true },
        )
        }
        if (settingsItemVisible(settings, settingsQuery, originFilter, "При создании тега из открытой песни автоматически добавлять его к песне")) {
        SettingsSwitch(
            title = "При создании тега из открытой песни автоматически добавлять его к песне",
            subtitle = "Действует для кнопки «+» и для кнопки «Создать тег» в меню песни",
            checked = settings.assignCreatedTagToOpenSong,
            onChecked = onAssignCreatedTag,
        )
        }
        if (settingsItemVisible(settings, settingsQuery, originFilter, "Пропускать тишину")) {
        SettingsSwitch(
            title = "Пропускать тишину",
            subtitle = "Убирать тишину в начале и в конце песни",
            checked = settings.skipSilence,
            onChecked = onSkipSilence,
        )
        }
        if (settingsItemVisible(settings, settingsQuery, originFilter, "Выравнивать громкость")) {
        SettingsSwitch(
            title = "Выравнивать громкость",
            subtitle = "Тихие песни звучат громче, громкие — тише",
            checked = settings.normalizeVolume,
            onChecked = onNormalizeVolume,
        )
        }
        if (settingsItemVisible(settings, settingsQuery, originFilter, "Эквалайзер")) {
        SettingsValueRow(
            title = "Эквалайзер",
            value = "Открыть",
            description = "Системный эквалайзер телефона для звука этого приложения",
            onClick = onOpenEqualizer,
        )
        }
        if (settingsItemVisible(settings, settingsQuery, originFilter, "Обложка по звучанию")) {
        SettingsSwitch(
            title = "Обложка по звучанию",
            subtitle = "Если у песни нет своей картинки, показать узор в открытой песне, у последней песни на вкладке «Главное» и на экране блокировки",
            checked = settings.generateSoundCover,
            onChecked = onGenerateSoundCover,
        )
        }
        if (settingsItemVisible(settings, settingsQuery, originFilter, "Недавно прослушанные")) {
        SettingsValueRow(
            title = "Недавно прослушанные",
            value = "Хранить до ${settings.recentQueueLimit} песен",
            description = "Сколько последних начатых песен хранит очередь «Недавно прослушанные»",
            onClick = { pickingRecent = true },
        )
        }
        if (settingsItemVisible(settings, settingsQuery, originFilter, "Считать прослушанной после", "Недавно прослушанные")) {
        SettingsTitleRow("Считать прослушанной после")
        OutlinedTextField(
            value = recentMinText,
            onValueChange = { value ->
                recentMinText = value.filter { it.isDigit() }
                RecentListen.parseSeconds(recentMinText)?.let(onRecentMinListen)
            },
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp),
            singleLine = true,
            label = { Text("Секунды") },
            supportingText = { Text("Целое число секунд. Песня попадает в «Недавно прослушанные» после этого времени. Если она закончилась раньше, она тоже считается. 0 — сразу при начале") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        )
        }
        if (settingsItemVisible(settings, settingsQuery, originFilter, "Прекращать воспроизведение при закрытии приложения")) {
        SettingsSwitch(
            title = "Прекращать воспроизведение при закрытии приложения",
            subtitle = "Если включено, закрытие полностью завершает приложение и освобождает плеер",
            checked = settings.stopPlaybackOnClose,
            onChecked = onStopOnClose,
        )
        }
        if (settingsItemVisible(settings, settingsQuery, originFilter, "Продолжать последнюю песню при запуске")) {
        SettingsSwitch(
            title = "Продолжать последнюю песню при запуске",
            subtitle = "После запуска приложения последняя песня сразу начинает играть",
            checked = settings.resumePlaybackOnStart,
            onChecked = onResumeOnStart,
        )
        }
        if (settingsItemVisible(settings, settingsQuery, originFilter, "Пауза при отключении проводных наушников")) {
        SettingsSwitch(
            title = "Пауза при отключении проводных наушников",
            subtitle = "Если вынуть проводные наушники, музыка ставится на паузу",
            checked = settings.pauseOnWiredDisconnect,
            onChecked = onPauseWired,
        )
        }
        if (settingsItemVisible(settings, settingsQuery, originFilter, "Пауза при отключении Bluetooth")) {
        SettingsSwitch(
            title = "Пауза при отключении Bluetooth",
            subtitle = "Если отключить Bluetooth-наушники, музыка ставится на паузу",
            checked = settings.pauseOnBluetoothDisconnect,
            onChecked = onPauseBluetooth,
        )
        }
        if (settingsItemVisible(settings, settingsQuery, originFilter, "Продолжать после подключения наушников")) {
        SettingsSwitch(
            title = "Продолжать после подключения наушников",
            subtitle = "Если пауза была из-за отключения, музыка снова запускается после подключения",
            checked = settings.resumeOnOutputReconnect,
            onChecked = onResumeReconnect,
            enabled = settings.pauseOnWiredDisconnect || settings.pauseOnBluetoothDisconnect,
            indent = true,
            unavailableReason = "выключены пауза при отключении проводных наушников и пауза при отключении Bluetooth",
        )
        }
        if (settingsItemVisible(settings, settingsQuery, originFilter, "Запускать после подключения Bluetooth")) {
        SettingsSwitch(
            title = "Запускать после подключения Bluetooth",
            subtitle = "Когда подключаются Bluetooth-наушники или колонка, музыка начинает играть",
            checked = settings.playOnBluetoothConnect,
            onChecked = onPlayOnBluetooth,
        )
        }
        if (settingsItemVisible(settings, settingsQuery, originFilter, "Спрашивать перед перемешиванием очереди")) {
        SettingsSwitch(
            title = "Спрашивать перед перемешиванием очереди",
            subtitle = "Перед перемешиванием непустой очереди появится подтверждение",
            checked = settings.confirmQueueShuffle,
            onChecked = onConfirmShuffle,
        )
        }
        if (settingsItemVisible(settings, settingsQuery, originFilter, "Предыдущая в мини-плеере", PreviousRestart.behaviorHint())) {
        SettingsValueRow(
            title = "Предыдущая в мини-плеере",
            value = PreviousRestart.label(settings.miniPreviousRestartMs),
            extraDescription = PreviousRestart.behaviorHint(),
            onClick = { pickingMiniPrevious = true },
        )
        }
        if (settingsItemVisible(settings, settingsQuery, originFilter, "Предыдущая в открытой песне", PreviousRestart.behaviorHint())) {
        SettingsValueRow(
            title = "Предыдущая в открытой песне",
            value = PreviousRestart.label(settings.playerPreviousRestartMs),
            extraDescription = PreviousRestart.behaviorHint(),
            onClick = { pickingPlayerPrevious = true },
        )
        }
        if (settingsItemVisible(settings, settingsQuery, originFilter, "Чужой звук")) {
        SettingsValueRow(
            title = "Чужой звук",
            value = AudioFocusMode.label(settings.audioFocusMode),
            description = "Что делать, если другое приложение или звонок перехватывает звук",
            onClick = { pickingAudioFocus = true },
        )
        }
        if (settingsItemVisible(settings, settingsQuery, originFilter, "Остаток песни в мини-плеере")) {
        SettingsSwitch(
            title = "Остаток песни в мини-плеере",
            subtitle = "Показывать, сколько осталось до конца текущей песни",
            checked = settings.showMiniRemainingTime,
            onChecked = onShowMiniRemaining,
        )
        }
        if (settingsItemVisible(settings, settingsQuery, originFilter, "Следующая песня в мини-плеере")) {
        SettingsSwitch(
            title = "Следующая песня в мини-плеере",
            subtitle = "Показывать название следующей песни списка",
            checked = settings.showMiniNextSong,
            onChecked = onShowMiniNext,
        )
        }
        if (settingsItemVisible(settings, settingsQuery, originFilter, "Кнопки громкости переключают песни при выключенном экране")) {
        SettingsSwitch(
            title = "Кнопки громкости переключают песни при выключенном экране",
            subtitle = "Пока экран включён, кнопки по-прежнему меняют громкость",
            checked = settings.volumeKeysSkipWhenScreenOff,
            onChecked = onVolumeKeysSkip,
        )
        }
        if (settingsItemVisible(settings, settingsQuery, originFilter, "Остаток списка")) {
        SettingsSwitch(
            title = "Остаток списка",
            subtitle = "Рядом с числом песен показывать оставшееся время текущего списка",
            checked = settings.showListRemainingTime,
            onChecked = onShowListRemaining,
        )
        }
        if (settingsItemVisible(settings, settingsQuery, originFilter, "Формат, битрейт, год и жанр")) {
        SettingsSwitch(
            title = "Формат, битрейт, год и жанр",
            subtitle = "Показывать эти сведения в списках и в меню песни",
            checked = settings.showSongDetails,
            onChecked = onShowSongDetails,
        )
        }
        if (settingsItemVisible(settings, settingsQuery, originFilter, "Короткая вибрация")) {
        SettingsSwitch(
            title = "Короткая вибрация",
            subtitle = "Короткий отклик при оценке, закреплении и частых действиях",
            checked = settings.hapticFeedback,
            onChecked = onHapticFeedback,
        )
        }
        if (settingsItemVisible(settings, settingsQuery, originFilter, "Пауза при сворачивании приложения")) {
        SettingsSwitch(
            title = "Пауза при сворачивании приложения",
            subtitle = "Если свернуть приложение, музыка ставится на паузу",
            checked = settings.pauseOnBackground,
            onChecked = onPauseOnBackground,
        )
        }
        }
        }
        Spacer(Modifier.height(8.dp))
        if (settingsItemVisible(settings, settingsQuery, originFilter, "Статистика", "За неделю", "За месяц", "Исполнители", "Теги", "Прослушано", "Создано тегов", "Назначено тегов", "Снято тегов", "Создано очередей", "Создано станций", "Сбросить статистику прослушивания")) {
        SettingsSectionTitle("Статистика", settingsSectionOpen(collapsedSections, settingsQuery, originFilter, "stats")) {
            collapsedSections = if ("stats" in collapsedSections) collapsedSections - "stats" else collapsedSections + "stats"
        }
        if (settingsSectionOpen(collapsedSections, settingsQuery, originFilter, "stats")) {
        ListenStatsBlock("За неделю", weekStats)
        ListenStatsBlock("За месяц", monthStats)
        LibraryActionStatsBlock(settings)
        if (settingsItemVisible(settings, settingsQuery, originFilter, "Сбросить статистику прослушивания", "Статистика")) {
        TextButton(onClick = { confirmClearStats = true }) { FitText("Сбросить статистику прослушивания") }
        }
        }
        }
        Spacer(Modifier.height(8.dp))
        if (settingsItemVisible(settings, settingsQuery, originFilter, "Библиотека", "Сводка библиотеки", librarySummary, "Сканировать при запуске", "Минимальная длительность", "Папки библиотеки", "Обновить библиотеку", "Недоступные песни", "Сохранить копию базы", "Поделиться базой", "Восстановить копию базы", "Объединить копию базы", "Восстановить настройки из копии", "Сбросить базу", "Напоминать сохранить копию базы", "Создание тегов", "Назначение тегов", "Снятие тегов", "Создание очередей", "Удаление очередей")) {
        SettingsSectionTitle("Библиотека", settingsSectionOpen(collapsedSections, settingsQuery, originFilter, "library")) {
            collapsedSections = if ("library" in collapsedSections) collapsedSections - "library" else collapsedSections + "library"
        }
        if (settingsSectionOpen(collapsedSections, settingsQuery, originFilter, "library")) {
        if (librarySummary.isNotBlank()) {
            MarqueeText(
                librarySummary,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        SettingsSwitch(
            title = "Сканировать при запуске",
            subtitle = "Искать новые аудиофайлы после выдачи доступа",
            checked = settings.scanLibraryOnStart,
            onChecked = onScanOnStart,
        )
        if (settingsItemVisible(settings, settingsQuery, originFilter, "Минимальная длительность", "Библиотека")) {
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
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = { pickingFolders = true }, enabled = !scanning) {
                FitText(
                    "Папки библиотеки",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = if (
                            SettingsOrigin.layer(settings, SettingsOrigin.FOLDERS) == SettingsLayer.USER
                        ) {
                            FontWeight.Bold
                        } else {
                            null
                        },
                    ),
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
        TextButton(onClick = onRescan, enabled = !scanning) {
            FitText(if (scanning) "Сканирование…" else "Обновить библиотеку")
        }
        if (stationsTabVisible && unavailableSongCount > 0 && settingsItemVisible(settings, settingsQuery, originFilter, "Недоступные песни")) {
        SettingsValueRow(
            title = "Недоступные песни",
            value = unavailableSongCount.toString(),
            description = "Открыть станцию «Недоступные песни»",
            onClick = onOpenUnavailable,
        )
        }
        if (scanning) {
            Text(
                "Недоступно, потому что идёт сканирование библиотеки.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        TextButton(onClick = onBackup) { FitText("Сохранить копию базы") }
        TextButton(onClick = onShareBackup) { FitText("Поделиться базой") }
        TextButton(onClick = { confirmRestore = true }) { FitText("Восстановить копию базы") }
        TextButton(onClick = { confirmMerge = true }) { FitText("Объединить копию базы") }
        TextButton(onClick = { confirmRestoreSettings = true }) { FitText("Восстановить настройки из копии") }
        TextButton(onClick = { confirmResetDatabase = true }) { FitText("Сбросить базу") }
        if (settingsItemVisible(settings, settingsQuery, originFilter, "Библиотека", "Напоминать сохранить копию базы", "Создание тегов", "Назначение тегов", "Снятие тегов", "Создание очередей", "Удаление очередей")) {
        SettingsSwitch(
            title = "Напоминать сохранить копию базы",
            subtitle = "При следующем запуске, если накопились изменения. После обновления в этот раз не показывается",
            checked = settings.backupReminderEnabled,
            onChecked = onBackupReminder,
        )
        SettingsSwitch(
            title = "Создание тегов",
            subtitle = "После каждых ${BackupReminder.TAGS_CREATED_STEP} новых тегов",
            checked = settings.backupReminderTagsCreated,
            onChecked = onBackupReminderTagsCreated,
            enabled = settings.backupReminderEnabled,
            indent = true,
            unavailableReason = "выключено «Напоминать сохранить копию базы»",
        )
        SettingsSwitch(
            title = "Назначение тегов",
            subtitle = "После каждых ${BackupReminder.TAGS_ASSIGNED_STEP} назначений",
            checked = settings.backupReminderTagsAssigned,
            onChecked = onBackupReminderTagsAssigned,
            enabled = settings.backupReminderEnabled,
            indent = true,
            unavailableReason = "выключено «Напоминать сохранить копию базы»",
        )
        SettingsSwitch(
            title = "Снятие тегов",
            subtitle = "После каждых ${BackupReminder.TAGS_REMOVED_STEP} снятий",
            checked = settings.backupReminderTagsRemoved,
            onChecked = onBackupReminderTagsRemoved,
            enabled = settings.backupReminderEnabled,
            indent = true,
            unavailableReason = "выключено «Напоминать сохранить копию базы»",
        )
        SettingsSwitch(
            title = "Создание очередей",
            subtitle = "После каждых ${BackupReminder.QUEUES_CREATED_STEP} новых очередей",
            checked = settings.backupReminderQueuesCreated,
            onChecked = onBackupReminderQueuesCreated,
            enabled = settings.backupReminderEnabled,
            indent = true,
            unavailableReason = "выключено «Напоминать сохранить копию базы»",
        )
        SettingsSwitch(
            title = "Удаление очередей",
            subtitle = "После каждых ${BackupReminder.QUEUES_DELETED_STEP} удалённых очередей",
            checked = settings.backupReminderQueuesDeleted,
            onChecked = onBackupReminderQueuesDeleted,
            enabled = settings.backupReminderEnabled,
            indent = true,
            unavailableReason = "выключено «Напоминать сохранить копию базы»",
        )
        }
        }
        }
        Spacer(Modifier.height(16.dp))
        if (settingsItemVisible(settings, settingsQuery, originFilter, "Сбросить настройки")) {
        TextButton(onClick = { confirmReset = true }) { FitText("Сбросить настройки") }
        }
        Spacer(Modifier.height(16.dp))
        if (settingsItemVisible(settings, settingsQuery, originFilter, "О приложении", "Руководство", "Репозиторий приложения", "Ссылка на последнюю версию приложения", "Версия", "Показать вступительное сообщение")) {
        SettingsSectionTitle("О приложении", settingsSectionOpen(collapsedSections, settingsQuery, originFilter, "about")) {
            collapsedSections = if ("about" in collapsedSections) collapsedSections - "about" else collapsedSections + "about"
        }
        if (settingsSectionOpen(collapsedSections, settingsQuery, originFilter, "about")) {
        TextButton(onClick = onOpenGuide) { FitText("Руководство") }
        TextButton(onClick = onReplayIntro) { FitText("Показать вступительное сообщение") }
        TextButton(onClick = onOpenRepository) { FitText("Репозиторий приложения") }
        TextButton(onClick = onOpenLatestRelease) { FitText("Ссылка на последнюю версию приложения") }
        Text(
            "Версия $appVersion",
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpenChangelog)
                .padding(vertical = 12.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(88.dp))
        }
        }
    }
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
    if (pickingRecent) {
        AlertDialog(
            onDismissRequest = { pickingRecent = false },
            title = { Text("Недавно прослушанные") },
            text = {
                Column {
                    RecentQueueLimit.OPTIONS.forEach { option ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onRecentQueueLimit(option)
                                    pickingRecent = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(
                                selected = option == settings.recentQueueLimit,
                                onClick = {
                                    onRecentQueueLimit(option)
                                    pickingRecent = false
                                },
                            )
                            Text("До $option песен", modifier = Modifier.weight(1f))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { pickingRecent = false }) { Text("Закрыть") }
            },
        )
    }
    if (pickingCoverSize) {
        AlertDialog(
            onDismissRequest = { pickingCoverSize = false },
            title = { Text("Размер обложек в списках") },
            text = {
                Column {
                    listOf(ListCoverSize.HIDDEN, ListCoverSize.SMALL, ListCoverSize.LARGE).forEach { option ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onCoverSize(option)
                                    pickingCoverSize = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(
                                selected = ListCoverSize.normalize(settings.listCoverSize) == option,
                                onClick = {
                                    onCoverSize(option)
                                    pickingCoverSize = false
                                },
                            )
                            Text(ListCoverSize.label(option), modifier = Modifier.weight(1f))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { pickingCoverSize = false }) { Text("Закрыть") }
            },
        )
    }
    if (pickingGap) {
        AlertDialog(
            onDismissRequest = { pickingGap = false },
            title = { Text("Пауза между песнями") },
            text = {
                Column {
                    SongGap.OPTIONS_MS.forEach { option ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSongGap(option)
                                    pickingGap = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(
                                selected = option == settings.songGapMs,
                                onClick = {
                                    onSongGap(option)
                                    pickingGap = false
                                },
                            )
                            Text(SongGap.label(option), modifier = Modifier.weight(1f))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { pickingGap = false }) { Text("Закрыть") }
            },
        )
    }
    if (pickingFade) {
        AlertDialog(
            onDismissRequest = { pickingFade = false },
            title = { Text("Время понижения громкости песни перед сигналом таймера") },
            text = {
                Column {
                    SleepTimer.FADE_OPTIONS_MS.forEach { option ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onTimerFade(option)
                                    pickingFade = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(
                                selected = option == SleepTimer.normalizeFadeMs(settings.timerFadeMs),
                                onClick = {
                                    onTimerFade(option)
                                    pickingFade = false
                                },
                            )
                            Text(SleepTimer.fadeLabel(option), modifier = Modifier.weight(1f))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { pickingFade = false }) { Text("Закрыть") }
            },
        )
    }
    if (pickingSongFade) {
        AlertDialog(
            onDismissRequest = { pickingSongFade = false },
            title = { Text("Время понижения громкости перед окончанием песни") },
            text = {
                Column {
                    SleepTimer.FADE_OPTIONS_MS.forEach { option ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSongFade(option)
                                    pickingSongFade = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(
                                selected = option == SleepTimer.normalizeFadeMs(settings.songFadeMs),
                                onClick = {
                                    onSongFade(option)
                                    pickingSongFade = false
                                },
                            )
                            Text(SleepTimer.fadeLabel(option), modifier = Modifier.weight(1f))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { pickingSongFade = false }) { Text("Закрыть") }
            },
        )
    }
    if (pickingSongFadeIn) {
        AlertDialog(
            onDismissRequest = { pickingSongFadeIn = false },
            title = { Text("Время повышения громкости в начале песни") },
            text = {
                Column {
                    SleepTimer.FADE_OPTIONS_MS.forEach { option ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSongFadeIn(option)
                                    pickingSongFadeIn = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(
                                selected = option == SleepTimer.normalizeFadeMs(settings.songFadeInMs),
                                onClick = {
                                    onSongFadeIn(option)
                                    pickingSongFadeIn = false
                                },
                            )
                            Text(SleepTimer.fadeLabel(option), modifier = Modifier.weight(1f))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { pickingSongFadeIn = false }) { Text("Закрыть") }
            },
        )
    }
    if (pickingCrossfade) {
        AlertDialog(
            onDismissRequest = { pickingCrossfade = false },
            title = { Text("Время сведения песен") },
            text = {
                Column {
                    Text(
                        "Сколько секунд конец текущей песни плавно переходит в начало следующей",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    SleepTimer.FADE_OPTIONS_MS.forEach { option ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onCrossfadeMs(option)
                                    pickingCrossfade = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(
                                selected = option == SleepTimer.normalizeFadeMs(settings.crossfadeMs),
                                onClick = {
                                    onCrossfadeMs(option)
                                    pickingCrossfade = false
                                },
                            )
                            Text(SleepTimer.fadeLabel(option), modifier = Modifier.weight(1f))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { pickingCrossfade = false }) { Text("Закрыть") }
            },
        )
    }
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
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                option.preview.forEach { color ->
                                    Box(
                                        Modifier
                                            .size(14.dp)
                                            .background(color)
                                            .border(1.dp, MaterialTheme.colorScheme.outline),
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { pickingTheme = false }) { Text("Закрыть") }
            },
        )
    }
    if (confirmRestore) {
        ConfirmDialog(
            title = "Восстановить копию?",
            text = "Теги, очереди и станции будут заменены данными из файла. Музыкальные файлы не изменятся.",
            confirmLabel = "Восстановить",
            onDismiss = { confirmRestore = false },
            onConfirm = {
                confirmRestore = false
                onRestore()
            },
        )
    }
    if (confirmRestoreSettings) {
        ConfirmDialog(
            title = "Восстановить настройки из копии?",
            text = "Пункты вкладки настроек будут заменены данными из файла. Теги, очереди, станции, поиск и статистика останутся.",
            confirmLabel = "Восстановить",
            onDismiss = { confirmRestoreSettings = false },
            onConfirm = {
                confirmRestoreSettings = false
                onRestoreSettings()
            },
        )
    }
    if (confirmMerge) {
        ConfirmDialog(
            title = "Объединить копию?",
            text = "Недостающие теги, очереди и станции будут добавлены. Уже существующие списки и оценки останутся.",
            confirmLabel = "Объединить",
            onDismiss = { confirmMerge = false },
            onConfirm = {
                confirmMerge = false
                onMergeBackup()
            },
        )
    }
    if (confirmResetDatabase) {
        AlertDialog(
            onDismissRequest = { confirmResetDatabase = false },
            title = { Text("Сбросить базу?") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Text("Все теги, оценки, очереди, станции и остальные данные базы пропадут. Настройки останутся. Музыкальные файлы не изменятся.")
                    Spacer(Modifier.height(8.dp))
                    TextButton(
                        onClick = onBackup,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reset-db-save"),
                    ) { FitText("Сохранить базу") }
                    TextButton(
                        onClick = onShareBackup,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reset-db-share"),
                    ) { FitText("Поделиться базой") }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmResetDatabase = false
                        onResetDatabase()
                    },
                ) { Text("Сбросить") }
            },
            dismissButton = {
                TextButton(onClick = { confirmResetDatabase = false }) { Text("Отмена") }
            },
        )
    }
    if (confirmReset) {
        ConfirmDialog(
            title = "Сбросить настройки?",
            text = "Тема, списки, воспроизведение и остальные пункты этой вкладки вернутся к значениям выбранного профиля. Сам профиль не изменится. Закреплённые очереди, станции и теги, поиск, статистика и музыкальная база останутся.",
            confirmLabel = "Сбросить",
            onDismiss = { confirmReset = false },
            onConfirm = {
                confirmReset = false
                onResetSettings()
            },
        )
    }
    if (confirmClearStats) {
        ConfirmDialog(
            title = "Сбросить статистику прослушивания?",
            text = "Время прослушивания, частые исполнители и свои теги за неделю и месяц будут очищены. Счётчики созданных тегов и очередей останутся.",
            confirmLabel = "Сбросить",
            onDismiss = { confirmClearStats = false },
            onConfirm = {
                confirmClearStats = false
                onClearListenStats()
            },
        )
    }
    if (pickingProfile) {
        AlertDialog(
            onDismissRequest = { pickingProfile = false },
            title = { Text("Профиль настроек") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Text(
                        "Смена профиля меняет только пункты, которые вы ещё не трогали. Сброс настроек возвращает пункты к выбранному профилю и сам профиль не меняет.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    SettingsProfileChoices(
                        selectedId = settings.settingsProfileId,
                        onSelect = {
                            onProfile(it)
                            pickingProfile = false
                        },
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { pickingProfile = false }) { Text("Закрыть") }
            },
        )
    }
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
    if (pickingHiddenTabs) {
        AlertDialog(
            onDismissRequest = { pickingHiddenTabs = false },
            title = { Text("Вкладки") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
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
                }
            },
            confirmButton = { TextButton(onClick = { pickingHiddenTabs = false }) { Text("Закрыть") } },
        )
    }
    if (pickingAudioFocus) {
        SettingsChoiceDialog(
            title = "Чужой звук",
            description = "Что делать, если другое приложение или звонок перехватывает звук",
            options = AudioFocusMode.OPTIONS,
            selected = AudioFocusMode.normalize(settings.audioFocusMode),
            label = AudioFocusMode::label,
            onSelect = {
                onAudioFocusMode(it)
                pickingAudioFocus = false
            },
            onDismiss = { pickingAudioFocus = false },
        )
    }
    if (pickingHomeSections) {
        AlertDialog(
            onDismissRequest = { pickingHomeSections = false },
            title = { Text("Блоки вкладки «Главное»") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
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
                }
            },
            confirmButton = { TextButton(onClick = { pickingHomeSections = false }) { Text("Закрыть") } },
        )
    }
    if (pickingMarqueeSpeed) {
        SettingsChoiceDialog(
            title = "Скорость прокрутки текста",
            description = "Как быстро длинная строка прокручивается, пока видна на экране",
            options = MarqueeSpeed.OPTIONS,
            selected = MarqueeSpeed.normalize(settings.marqueeSpeed),
            label = MarqueeSpeed::label,
            onSelect = {
                onMarqueeSpeed(it)
                pickingMarqueeSpeed = false
            },
            onDismiss = { pickingMarqueeSpeed = false },
        )
    }
    if (pickingFontSize) {
        SettingsChoiceDialog(
            title = "Размер шрифта списков",
            description = "Мелкий, обычный или крупный текст в списках песен",
            options = ListFontSize.OPTIONS,
            selected = ListFontSize.normalize(settings.listFontSize),
            label = ListFontSize::label,
            onSelect = {
                onListFontSize(it)
                pickingFontSize = false
            },
            onDismiss = { pickingFontSize = false },
        )
    }
    if (pickingMiniPrevious) {
        SettingsChoiceDialog(
            title = "Предыдущая в мини-плеере",
            description = PreviousRestart.behaviorHint(),
            options = PreviousRestart.OPTIONS_MS,
            selected = PreviousRestart.normalize(settings.miniPreviousRestartMs, PreviousRestart.MINI_DEFAULT_MS),
            label = PreviousRestart::label,
            onSelect = {
                onMiniPreviousRestart(it)
                pickingMiniPrevious = false
            },
            onDismiss = { pickingMiniPrevious = false },
        )
    }
    if (pickingPlayerPrevious) {
        SettingsChoiceDialog(
            title = "Предыдущая в открытой песне",
            description = PreviousRestart.behaviorHint(),
            options = PreviousRestart.OPTIONS_MS,
            selected = PreviousRestart.normalize(settings.playerPreviousRestartMs, PreviousRestart.PLAYER_DEFAULT_MS),
            label = PreviousRestart::label,
            onSelect = {
                onPlayerPreviousRestart(it)
                pickingPlayerPrevious = false
            },
            onDismiss = { pickingPlayerPrevious = false },
        )
    }
    }
}

@Composable
internal fun <T> SettingsChoiceDialog(
    title: String,
    options: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit,
    description: String? = null,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                if (!description.isNullOrBlank()) {
                    Text(
                        description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                options.forEach { option ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(option) }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = option == selected,
                            onClick = { onSelect(option) },
                        )
                        Text(label(option), modifier = Modifier.weight(1f))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Закрыть") }
        },
    )
}

@Composable
private fun ChangelogDialog(
    text: String,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Что нового", modifier = Modifier.weight(1f))
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Закрыть")
                }
            }
        },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                MarkdownText(text)
            }
        },
        confirmButton = {},
    )
}

@Composable
internal fun TopBarActions(
    onOpenGuide: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    IconButton(onClick = onOpenGuide) {
        Box(Modifier.size(24.dp), contentAlignment = Alignment.Center) {
            Icon(
                Icons.AutoMirrored.Filled.MenuBook,
                contentDescription = "Руководство",
                modifier = Modifier.size(22.dp),
            )
            Icon(
                Icons.Default.Settings,
                contentDescription = null,
                modifier = Modifier
                    .size(12.dp)
                    .align(Alignment.BottomEnd),
            )
        }
    }
    IconButton(onClick = onOpenSettings) {
        Icon(Icons.Default.Settings, contentDescription = "Настройки")
    }
}

@Composable
internal fun SettingsPerformanceHint(
    title: String,
    show: Boolean = true,
) {
    if (!show) return
    val line = SettingsPerformance.line(title) ?: return
    Text(
        line,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("settings-performance-$title"),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

internal fun settingsUnavailableLine(
    enabled: Boolean,
    unavailableReason: String?,
): String? {
    if (enabled || unavailableReason.isNullOrBlank()) return null
    val reason = unavailableReason.trim().removeSuffix(".")
    return "Недоступно, потому что $reason."
}

@Composable
internal fun SettingsUnavailableHint(
    enabled: Boolean,
    unavailableReason: String?,
) {
    val line = settingsUnavailableLine(enabled, unavailableReason) ?: return
    Text(
        line,
        modifier = Modifier.fillMaxWidth(),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
internal fun SettingsValueRow(
    title: String,
    value: String,
    onClick: () -> Unit,
    description: String? = null,
    extraDescription: String? = null,
    enabled: Boolean = true,
    indent: Boolean = false,
    unavailableReason: String? = null,
    originKey: String? = null,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick)
            .padding(start = if (indent) 24.dp else 0.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            SettingsTitleRow(title, originKey)
            Text(
                value,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (!description.isNullOrBlank()) {
                Text(
                    description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (!extraDescription.isNullOrBlank()) {
                Text(
                    extraDescription,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            SettingsUnavailableHint(enabled, unavailableReason)
            SettingsPerformanceHint(title)
        }
    }
}

@Composable
internal fun SettingsSwitch(
    title: String,
    subtitle: String,
    checked: Boolean,
    onChecked: (Boolean) -> Unit,
    enabled: Boolean = true,
    indent: Boolean = false,
    showPerformanceImpact: Boolean = true,
    unavailableReason: String? = null,
    originKey: String? = null,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled) { onChecked(!checked) }
            .padding(start = if (indent) 24.dp else 0.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f).padding(end = 12.dp)) {
            SettingsTitleRow(title, originKey)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            SettingsUnavailableHint(enabled, unavailableReason)
            SettingsPerformanceHint(title, show = showPerformanceImpact)
        }
        Switch(checked = checked, onCheckedChange = onChecked, enabled = enabled)
    }
}

private fun settingsSectionOpen(
    collapsed: Set<String>,
    query: String,
    originFilter: String,
    id: String,
): Boolean = id !in collapsed || query.isNotBlank() || originFilter.isNotBlank()

private fun settingsItemVisible(
    settings: AppSettings,
    query: String,
    originFilter: String,
    vararg parts: String,
): Boolean {
    val text = query.trim()
    val queryOk = text.isEmpty() || parts.any { it.contains(text, ignoreCase = true) }
    if (!queryOk) return false
    if (originFilter.isNotBlank()) {
        val wanted = if (originFilter == "user") SettingsLayer.USER else SettingsLayer.PROFILE
        val keys = parts.mapNotNull { SettingsOrigin.keyForTitle(it) }
        if (keys.none { SettingsOrigin.layer(settings, it) == wanted }) return false
    }
    return true
}

@Composable
private fun SettingsSectionTitle(
    title: String,
    open: Boolean,
    onToggle: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
        Text(
            if (open) "Свернуть" else "Развернуть",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
internal fun SettingsTitleRow(
    title: String,
    originKey: String? = null,
) {
    val key = originKey ?: SettingsOrigin.keyForTitle(title)
    val layer = key?.let { SettingsOrigin.layer(LocalAppSettings.current, it) } ?: SettingsLayer.GLOBAL
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            title,
            modifier = Modifier.weight(1f),
            fontWeight = if (layer == SettingsLayer.USER) FontWeight.Bold else null,
        )
        if (key != null && layer != SettingsLayer.GLOBAL) {
            SettingsOriginMark(title = title, settingKey = key, layer = layer)
        }
    }
}

@Composable
internal fun SettingsOriginBadge(title: String, originKey: String? = null) {
    val key = originKey ?: SettingsOrigin.keyForTitle(title) ?: return
    val layer = SettingsOrigin.layer(LocalAppSettings.current, key)
    if (layer == SettingsLayer.GLOBAL) return
    SettingsOriginMark(title = title, settingKey = key, layer = layer)
}

@Composable
private fun SettingsOriginMark(
    title: String,
    settingKey: String,
    layer: SettingsLayer,
) {
    val settings = LocalAppSettings.current
    var open by remember { mutableStateOf(false) }
    val color = MaterialTheme.colorScheme.primary
    val profile = layer == SettingsLayer.PROFILE
    Text(
        if (profile) SettingsOrigin.PROFILE_MARK else SettingsOrigin.USER_MARK,
        modifier = Modifier
            .testTag("settings-origin-$title")
            .clickable { open = true }
            .then(
                if (profile) {
                    Modifier.border(1.dp, color, RoundedCornerShape(4.dp))
                } else {
                    Modifier
                },
            )
            .padding(horizontal = 6.dp, vertical = 2.dp),
        color = color,
        fontWeight = if (profile) FontWeight.Medium else FontWeight.Bold,
    )
    if (open) {
        val restore = LocalRestoreSetting.current
        val profileDefaults = SettingsProfiles.defaultsFor(settings.settingsProfileId)
        val fromProfile = settingKey != SettingsOrigin.FOLDERS &&
            SettingsOrigin.layer(
                profileDefaults.copy(settingsProfileId = settings.settingsProfileId),
                settingKey,
            ) == SettingsLayer.PROFILE
        val restoreLabel = if (fromProfile) "Вернуть значение профиля" else "Вернуть обычное значение"
        AlertDialog(
            onDismissRequest = { open = false },
            text = { Text(SettingsOrigin.message(settings, settingKey)) },
            confirmButton = {
                TextButton(onClick = { open = false }) { Text("Понятно") }
            },
            dismissButton = if (layer == SettingsLayer.USER) {
                {
                    TextButton(onClick = {
                        restore(settingKey)
                        open = false
                    }) { Text(restoreLabel) }
                }
            } else {
                null
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ListTagDialog(
    songCount: Int,
    durationMs: Long,
    tags: List<Tag>,
    title: String = "Тегировать список",
    confirmLabel: String = "Назначить",
    onDismiss: () -> Unit,
    onCreateTag: (String) -> Unit,
    onConfirm: (List<Long>) -> Unit,
) {
    var selected by remember { mutableStateOf(setOf<Long>()) }
    var newTag by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text("Будет отмечено: ${formatSongCount(songCount, durationMs)}")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TagPins.ordered(tags, LocalAppSettings.current.pinnedTagIds).forEach { tag ->
                        FilterChip(
                            selected = tag.id in selected,
                            onClick = {
                                selected = if (tag.id in selected) selected - tag.id else selected + tag.id
                            },
                            label = { Text(tag.name) },
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = newTag,
                    onValueChange = { newTag = it },
                    label = { Text("Новый тег") },
                    singleLine = true,
                )
                TextButton(
                    onClick = {
                        if (newTag.isNotBlank()) {
                            onCreateTag(newTag)
                            newTag = ""
                        }
                    },
                ) { Text("Создать тег") }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(selected.toList()) },
                enabled = selected.isNotEmpty() && songCount > 0,
            ) { Text(confirmLabel) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StationFilterDialog(
    filter: SongFilter,
    tags: List<Tag>,
    onDismiss: () -> Unit,
    onConfirm: (SongFilter) -> Unit,
) {
    var title by remember { mutableStateOf(filter.titleQuery) }
    var minText by remember {
        mutableStateOf(filter.minDurationMs?.let { (it / 60_000L).toString() }.orEmpty())
    }
    var maxText by remember {
        mutableStateOf(filter.maxDurationMs?.let { (it / 60_000L).toString() }.orEmpty())
    }
    var minTagText by remember {
        mutableStateOf(filter.minUserTagCount?.toString().orEmpty())
    }
    var maxTagText by remember {
        mutableStateOf(filter.maxUserTagCount?.toString().orEmpty())
    }
    var minRatingText by remember { mutableStateOf(filter.minRating?.toString().orEmpty()) }
    var maxRatingText by remember { mutableStateOf(filter.maxRating?.toString().orEmpty()) }
    var matchAny by remember { mutableStateOf(filter.matchAnyRequiredTag) }
    var selected by remember { mutableStateOf(filter.requiredTagIds) }
    var excluded by remember { mutableStateOf(filter.excludedTagIds) }
    var album by remember { mutableStateOf(filter.albumQuery) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Параметры станции") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Название и исполнитель") },
                    singleLine = true,
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = album,
                    onValueChange = { album = it },
                    label = { Text("Альбом") },
                    singleLine = true,
                )
                Spacer(Modifier.height(8.dp))
                FilterBoundRow {
                    FilterBoundField(
                        value = minText,
                        onValueChange = { minText = wholeMinuteText(it) },
                        label = "От, мин",
                        width = FilterBoundMinutesWidth,
                    )
                    FilterBoundField(
                        value = maxText,
                        onValueChange = { maxText = wholeMinuteText(it) },
                        label = "До, мин",
                        width = FilterBoundMinutesWidth,
                    )
                    FilterBoundField(
                        value = minTagText,
                        onValueChange = { minTagText = wholeMinuteText(it) },
                        label = "От, своих тегов",
                        width = FilterBoundTagsWidth,
                    )
                    FilterBoundField(
                        value = maxTagText,
                        onValueChange = { maxTagText = wholeMinuteText(it) },
                        label = "До, своих тегов",
                        width = FilterBoundTagsWidth,
                    )
                    FilterBoundField(
                        value = minRatingText,
                        onValueChange = { minRatingText = ratingBoundText(it) },
                        label = "От, оценка",
                        width = FilterBoundRatingWidth,
                    )
                    FilterBoundField(
                        value = maxRatingText,
                        onValueChange = { maxRatingText = ratingBoundText(it) },
                        label = "До, оценка",
                        width = FilterBoundRatingWidth,
                    )
                }
                Spacer(Modifier.height(8.dp))
                FilterChip(
                    selected = matchAny,
                    onClick = { matchAny = !matchAny },
                    label = { Text(if (matchAny) "Любой из выбранных тегов" else "Все выбранные теги") },
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Нажатие включает тег, следующее исключает его, третье снимает.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    tags.forEach { tag ->
                        FilterSearchTagChip(
                            tag = tag,
                            required = tag.id in selected,
                            excluded = tag.id in excluded,
                            onClick = {
                                when (tag.id) {
                                    in selected -> {
                                        selected = selected - tag.id
                                        excluded = excluded + tag.id
                                    }
                                    in excluded -> excluded = excluded - tag.id
                                    else -> selected = selected + tag.id
                                }
                            },
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirm(
                        SongFilter(
                            titleQuery = title,
                            minDurationMs = parseMinutesToMs(minText),
                            maxDurationMs = parseMinutesToMs(maxText),
                            minUserTagCount = parseUserTagCount(minTagText),
                            maxUserTagCount = parseUserTagCount(maxTagText),
                            minRating = parseRatingBound(minRatingText),
                            maxRating = parseRatingBound(maxRatingText),
                            matchAnyRequiredTag = matchAny,
                            requiredTagIds = selected,
                            excludedTagIds = excluded,
                            albumQuery = album.trim(),
                        ),
                    )
                },
            ) { Text("Сохранить") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } },
    )
}

@Composable
internal fun BackupReminderDialog(
    text: String,
    onShare: () -> Unit,
    onSaveLocal: () -> Unit,
    onDismiss: (dontRemind: Boolean) -> Unit,
) {
    var dontRemind by remember { mutableStateOf(false) }
    fun closeThen(action: () -> Unit) {
        onDismiss(dontRemind)
        action()
    }
    AlertDialog(
        onDismissRequest = { onDismiss(dontRemind) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                if (text.isBlank()) {
                    Text("Сохраните копию базы")
                } else {
                    MarkdownText(text)
                }
                Spacer(Modifier.height(8.dp))
                TextButton(
                    onClick = { closeThen(onShare) },
                    modifier = Modifier.fillMaxWidth(),
                ) { FitText("Поделиться базой") }
                TextButton(
                    onClick = { closeThen(onSaveLocal) },
                    modifier = Modifier.fillMaxWidth(),
                ) { FitText("Сохранить копию базы локально") }
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable { dontRemind = !dontRemind }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(checked = dontRemind, onCheckedChange = { dontRemind = it })
                    Text("Больше не напоминать")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onDismiss(dontRemind) }) { Text("Понятно") }
        },
    )
}

@Composable
internal fun IntroDialog(text: String, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                if (text.isBlank()) {
                    Text("Как устроено приложение")
                } else {
                    MarkdownText(text)
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Понятно") } },
    )
}

@Composable
internal fun HomeScreen(
    state: PlayerUiState,
    scanProgress: StateFlow<ScanProgress> = ScanProgress.IdleFlow,
    scanning: Boolean = false,
    loadingStatus: String = "",
    settings: AppSettings,
    weekStats: ListenSummary = ListenSummary(0L, emptyList(), emptyList()),
    monthStats: ListenSummary = ListenSummary(0L, emptyList(), emptyList()),
    onRefreshPage: () -> Unit,
    onOpenLast: () -> Unit,
    onToggleLast: () -> Unit,
    onPlayRecent: (Song) -> Unit,
    onOpenStation: (Station) -> Unit,
    onPlayAdded: (Song, List<Song>) -> Unit,
    onPlaySongs: (List<Song>, Song) -> Unit = { _, _ -> },
    onShuffleAll: () -> Unit = {},
    onRandomSong: () -> Unit = {},
    onOpenQueue: (PlaybackQueue) -> Unit = {},
    onOpenTag: (Tag) -> Unit = {},
    onOpenSearch: () -> Unit = {},
    onOpenUnavailable: () -> Unit = {},
    onOpenAlbum: (String) -> Unit = {},
    onOpenArtist: (String) -> Unit = {},
    onRestartTimer: () -> Unit = {},
    onRequestPermission: () -> Unit,
    onCloseApp: () -> Unit,
) {
    val localUnavailableIds = LocalUnavailableSongs.current
    val unavailableIds = remember(state.unavailableSongIds, localUnavailableIds) {
        state.unavailableSongIds + localUnavailableIds
    }
    val listedSongs = remember(state.songs, settings.showUnavailableSongs, unavailableIds) {
        displaySongs(state.songs, settings.showUnavailableSongs, unavailableIds)
    }
    val songsById = remember(listedSongs) { listedSongs.associateBy { it.id } }
    val recentSongs = remember(state.queues, songsById) {
        val ids = state.queues.firstOrNull { it.isRecentQueue }?.songIds.orEmpty()
        ids.mapNotNull { id -> songsById[id] }.take(HomeFeed.RECENT_LIMIT)
    }
    val pinnedStations = remember(state.stations, settings.pinnedStationIds) {
        settings.pinnedStationIds.mapNotNull { id -> state.stations.firstOrNull { it.id == id } }
    }
    val pinnedQueues = remember(state.queues, settings.pinnedQueueIds) {
        settings.pinnedQueueIds.mapNotNull { id -> state.queues.firstOrNull { it.id == id } }
    }
    val userTags = remember(state.tags) {
        state.tags.filter { !it.isAutomatic && !RatingTags.isRatingTag(it.name) }
    }
    val pinnedTags = remember(userTags, settings.pinnedTagIds) {
        settings.pinnedTagIds.mapNotNull { id -> userTags.firstOrNull { it.id == id } }
    }
    val recentTags = remember(userTags, settings.recentTagIds, settings.pinnedTagIds) {
        settings.recentTagIds.mapNotNull { id -> userTags.firstOrNull { it.id == id } }
            .filter { it.id !in settings.pinnedTagIds }
            .take(HomeFeed.RECENT_LIMIT)
    }
    val addedSongs = remember(listedSongs) {
        listedSongs.sortedByDescending { it.dateAddedMs }.take(HomeFeed.RECENT_LIMIT)
    }
    val highRated = remember(listedSongs, state.songTags) {
        HomeFeed.highRatedSongs(listedSongs, state.songTags).take(HomeFeed.SHORT_LIST)
    }
    val unrated = remember(listedSongs, state.songTags) {
        HomeFeed.unratedSongs(listedSongs, state.songTags).take(HomeFeed.SHORT_LIST)
    }
    val highRatedStation = remember(state.stations) {
        state.stations.firstOrNull { it.systemKind == MusicLibrary.SYSTEM_STATION_HIGH_RATING }
    }
    val unratedStation = remember(state.stations) {
        state.stations.firstOrNull { it.systemKind == MusicLibrary.SYSTEM_STATION_UNRATED }
    }
    val recentAlbums = remember(settings.recentAlbumNames, listedSongs) {
        settings.recentAlbumNames.filter { name ->
            SongLists.songsOfAlbum(listedSongs, name).isNotEmpty()
        }
    }
    val recentArtists = remember(settings.recentArtistNames, listedSongs) {
        settings.recentArtistNames.filter { name ->
            SongLists.songsOfArtist(listedSongs, name).isNotEmpty()
        }
    }
    val searchLabel = remember(settings, state.tags) {
        HomeFeed.lastSearchLabel(settings.savedFilter(state.tags.map { it.id }.toSet()), state.tags)
    }
    val libraryUpdate = HomeFeed.libraryUpdateText(state.lastLibraryAdded, state.lastLibraryRemoved)
    val unavailableCount = remember(state.songs, unavailableIds) {
        state.songs.count { it.id in unavailableIds }
    }
    val stationsVisible = HiddenTabs.visible(settings.hiddenTabs, HiddenTabs.STATIONS)
    val userTagCount = userTags.size
    var timerNow by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(state.sleepTimer.endAtMs, state.sleepTimer.stopAfterSong) {
        if (!state.sleepTimer.active) return@LaunchedEffect
        while (true) {
            timerNow = System.currentTimeMillis()
            delay(1_000)
        }
    }
    val hasSongs = listedSongs.isNotEmpty()
    ListPullRefresh(
        onRefresh = onRefreshPage,
        modifier = Modifier.fillMaxSize(),
    ) {
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f).fillMaxWidth()) {
                when {
                    !state.permissionGranted -> {
                        EmptyHint(
                            "Нужен доступ к аудиофайлам на устройстве",
                            actionLabel = "Разрешить доступ",
                            onAction = onRequestPermission,
                        )
                    }
                    state.loading || (scanning && state.songs.isEmpty()) -> {
                        LibraryLoadHint(state.loading, loadingStatus, scanProgress)
                    }
                    else -> {
                        Column(
                            Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                                .padding(bottom = 24.dp),
                        ) {
                            if (libraryUpdate != null) {
                                HomeInfoCard(libraryUpdate)
                                Spacer(Modifier.height(16.dp))
                            }
                            if (!hasSongs && state.currentSong == null) {
                                Text(
                                    "На устройстве не найдено музыки",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(bottom = 16.dp),
                                )
                            }
                            if (HomeSections.visible(settings.hiddenHomeSections, HomeSections.LAST_SONG)) {
                            state.currentSong?.let { song ->
                                HomeSectionTitle("Последняя песня")
                                HomeLastSongCard(
                                    song = song,
                                    artwork = state.artwork,
                                    generateSoundCover = settings.generateSoundCover,
                                    playing = state.isPlaying,
                                    onOpen = onOpenLast,
                                    onTogglePlay = onToggleLast,
                                )
                                Spacer(Modifier.height(16.dp))
                            }
                            }
                            if (HomeSections.visible(settings.hiddenHomeSections, HomeSections.PLAY_ACTIONS)) {
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                HomeActionChip("Перемешать всё", enabled = hasSongs, onClick = onShuffleAll)
                                HomeActionChip("Случайная песня", enabled = hasSongs, onClick = onRandomSong)
                            }
                            Spacer(Modifier.height(16.dp))
                            }
                            if (state.sleepTimer.active && HomeSections.visible(settings.hiddenHomeSections, HomeSections.TIMER)) {
                                HomeSectionTitle("Таймер")
                                HomeTextRow(
                                    title = SleepTimer.shortLabel(state.sleepTimer, timerNow) ?: "Таймер",
                                    subtitle = "Перезапустить",
                                    onClick = onRestartTimer,
                                )
                                Spacer(Modifier.height(16.dp))
                            }
                            if (HomeSections.visible(settings.hiddenHomeSections, HomeSections.LAST_SEARCH)) {
                            HomeSectionTitle("Последний поиск")
                            HomeTextRow(
                                title = searchLabel,
                                subtitle = "Открыть вкладку «Песни»",
                                onClick = onOpenSearch,
                            )
                            Spacer(Modifier.height(16.dp))
                            }
                            if (HomeSections.visible(settings.hiddenHomeSections, HomeSections.LIBRARY)) {
                            HomeSectionTitle("Библиотека")
                            HomeInfoCard("${listedSongs.size} песен")
                            Spacer(Modifier.height(8.dp))
                            HomeInfoCard(formatDuration(remember(listedSongs) { songsDurationMs(listedSongs) }))
                            Spacer(Modifier.height(8.dp))
                            HomeInfoCard("своих тегов: $userTagCount")
                            Spacer(Modifier.height(16.dp))
                            }
                            if (HomeSections.visible(settings.hiddenHomeSections, HomeSections.WEEK_STATS)) {
                            HomeSectionTitle("Эта неделя")
                            ListenStatsBlock("С понедельника", weekStats, separateRows = true)
                            Spacer(Modifier.height(8.dp))
                            }
                            if (monthStats != weekStats && HomeSections.visible(settings.hiddenHomeSections, HomeSections.MONTH_STATS)) {
                                HomeSectionTitle("Этот месяц")
                                ListenStatsBlock("С первого числа", monthStats, separateRows = true)
                                Spacer(Modifier.height(8.dp))
                            }
                            if (stationsVisible && unavailableCount > 0 && HomeSections.visible(settings.hiddenHomeSections, HomeSections.UNAVAILABLE)) {
                                HomeSectionTitle("Недоступные песни")
                                HomeTextRow(
                                    title = "$unavailableCount",
                                    subtitle = "Открыть станцию «Недоступные песни»",
                                    onClick = onOpenUnavailable,
                                )
                                Spacer(Modifier.height(16.dp))
                            }
                            if (pinnedQueues.isNotEmpty() && HomeSections.visible(settings.hiddenHomeSections, HomeSections.PINNED_QUEUES)) {
                                HomeSectionTitle("Закреплённые очереди")
                                pinnedQueues.forEach { queue ->
                                    val songs = queue.songIds.mapNotNull { id -> songsById[id] }
                                    HomeTextRow(
                                        title = queue.name,
                                        subtitle = formatSongCount(songs.size, songsDurationMs(songs)),
                                        onClick = { onOpenQueue(queue) },
                                    )
                                }
                                Spacer(Modifier.height(16.dp))
                            }
                            if (pinnedStations.isNotEmpty() && HiddenTabs.visible(settings.hiddenTabs, HiddenTabs.STATIONS) && HomeSections.visible(settings.hiddenHomeSections, HomeSections.PINNED_STATIONS)) {
                                HomeSectionTitle("Закреплённые станции")
                                pinnedStations.forEach { station ->
                                    HomeStationRow(
                                        station = station,
                                        songs = station.songIds.mapNotNull { id -> songsById[id] },
                                        onClick = { onOpenStation(station) },
                                    )
                                }
                                Spacer(Modifier.height(16.dp))
                            }
                            if ((highRated.isNotEmpty() || highRatedStation != null) && HomeSections.visible(settings.hiddenHomeSections, HomeSections.HIGH_RATED)) {
                                HomeSectionTitle("Песни с высокой оценкой")
                                if (HiddenTabs.visible(settings.hiddenTabs, HiddenTabs.STATIONS)) {
                                    highRatedStation?.let { station ->
                                        HomeTextRow(
                                            title = station.name,
                                            subtitle = "Открыть станцию",
                                            onClick = { onOpenStation(station) },
                                        )
                                    }
                                }
                                highRated.forEach { song ->
                                    HomeSongRow(
                                        song = song,
                                        playing = state.currentSong?.id == song.id,
                                        onClick = { onPlaySongs(highRated, song) },
                                    )
                                }
                                Spacer(Modifier.height(16.dp))
                            }
                            if ((unrated.isNotEmpty() || unratedStation != null) && HomeSections.visible(settings.hiddenHomeSections, HomeSections.UNRATED)) {
                                HomeSectionTitle("Песни без оценки")
                                if (HiddenTabs.visible(settings.hiddenTabs, HiddenTabs.STATIONS)) {
                                    unratedStation?.let { station ->
                                        HomeTextRow(
                                            title = station.name,
                                            subtitle = "Открыть станцию",
                                            onClick = { onOpenStation(station) },
                                        )
                                    }
                                }
                                unrated.forEach { song ->
                                    HomeSongRow(
                                        song = song,
                                        playing = state.currentSong?.id == song.id,
                                        onClick = { onPlaySongs(unrated, song) },
                                    )
                                }
                                Spacer(Modifier.height(16.dp))
                            }
                            if (pinnedTags.isNotEmpty() && HiddenTabs.visible(settings.hiddenTabs, HiddenTabs.TAGS) && HomeSections.visible(settings.hiddenHomeSections, HomeSections.PINNED_TAGS)) {
                                HomeSectionTitle("Закреплённые теги")
                                pinnedTags.forEach { tag ->
                                    val songs = SongLists.taggedSongs(listedSongs, state.songTags, tag.id)
                                    HomeTextRow(
                                        title = tag.name,
                                        subtitle = formatSongCount(songs.size, songsDurationMs(songs)),
                                        onClick = { onOpenTag(tag) },
                                    )
                                }
                                Spacer(Modifier.height(16.dp))
                            }
                            if (recentTags.isNotEmpty() && HiddenTabs.visible(settings.hiddenTabs, HiddenTabs.TAGS) && HomeSections.visible(settings.hiddenHomeSections, HomeSections.RECENT_TAGS)) {
                                HomeSectionTitle("Недавно использованные теги")
                                recentTags.forEach { tag ->
                                    val songs = SongLists.taggedSongs(listedSongs, state.songTags, tag.id)
                                    HomeTextRow(
                                        title = tag.name,
                                        subtitle = formatSongCount(songs.size, songsDurationMs(songs)),
                                        onClick = { onOpenTag(tag) },
                                    )
                                }
                                Spacer(Modifier.height(16.dp))
                            }
                            if (recentAlbums.isNotEmpty() && HiddenTabs.visible(settings.hiddenTabs, HiddenTabs.ALBUMS) && HomeSections.visible(settings.hiddenHomeSections, HomeSections.RECENT_ALBUMS)) {
                                HomeSectionTitle("Недавно открытые альбомы")
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    recentAlbums.forEach { album ->
                                        val songs = SongLists.songsOfAlbum(listedSongs, album)
                                        HomeAlbumCard(
                                            album = album,
                                            song = songs.firstOrNull(),
                                            onClick = { onOpenAlbum(album) },
                                        )
                                    }
                                }
                                Spacer(Modifier.height(16.dp))
                            }
                            if (recentArtists.isNotEmpty() && HiddenTabs.visible(settings.hiddenTabs, HiddenTabs.ARTISTS) && HomeSections.visible(settings.hiddenHomeSections, HomeSections.RECENT_ARTISTS)) {
                                HomeSectionTitle("Недавно открытые исполнители")
                                recentArtists.forEach { artist ->
                                    val songs = SongLists.songsOfArtist(listedSongs, artist)
                                    HomeTextRow(
                                        title = artist,
                                        subtitle = formatSongCount(songs.size, songsDurationMs(songs)),
                                        onClick = { onOpenArtist(artist) },
                                    )
                                }
                                Spacer(Modifier.height(16.dp))
                            }
                            if (recentSongs.isNotEmpty() && HomeSections.visible(settings.hiddenHomeSections, HomeSections.RECENT_SONGS)) {
                                HomeSectionTitle("Недавно прослушанные")
                                recentSongs.forEach { song ->
                                    HomeSongRow(
                                        song = song,
                                        playing = state.currentSong?.id == song.id,
                                        onClick = { onPlayRecent(song) },
                                    )
                                }
                                Spacer(Modifier.height(16.dp))
                            }
                            if (addedSongs.isNotEmpty() && HomeSections.visible(settings.hiddenHomeSections, HomeSections.ADDED_SONGS)) {
                                HomeSectionTitle("Недавно добавленные")
                                addedSongs.forEach { song ->
                                    HomeSongRow(
                                        song = song,
                                        playing = state.currentSong?.id == song.id,
                                        onClick = { onPlayAdded(song, addedSongs) },
                                    )
                                }
                            }
                            Spacer(
                                Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .testTag("home-scroll-end"),
                            )
                        }
                    }
                }
            }
            OutlinedButton(
                onClick = onCloseApp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .testTag("home-close"),
            ) {
                Icon(Icons.Default.PowerSettingsNew, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                FitText("Закрыть приложение")
            }
        }
    }
}

@Composable
private fun HomeActionChip(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    TextButton(onClick = onClick, enabled = enabled) { FitText(label) }
}

@Composable
private fun HomeInfoCard(text: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(12.dp),
    ) {
        MarqueeText(
            text,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
        )
    }
}

@Composable
private fun HomeTextRow(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(12.dp),
    ) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            MarqueeText(title)
            MarqueeText(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun HomeAlbumCard(
    album: String,
    song: Song?,
    onClick: () -> Unit,
) {
    Column(
        Modifier
            .width(112.dp)
            .clickable(onClick = onClick),
    ) {
        if (song != null) {
            SongCover(
                song = song,
                size = 112.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f),
                fill = true,
            )
        }
        MarqueeText(album, style = MaterialTheme.typography.titleSmall)
    }
}

@Composable
private fun HomeSectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(bottom = 8.dp),
    )
}

@Composable
private fun HomeLastSongCard(
    song: Song,
    artwork: Bitmap?,
    generateSoundCover: Boolean,
    playing: Boolean,
    onOpen: () -> Unit,
    onTogglePlay: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(16.dp),
    ) {
        Row(
            Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onOpen),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                HomeLastSongCover(
                    song = song,
                    artwork = artwork,
                    generateSoundCover = generateSoundCover,
                )
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    MarqueeText(
                        song.title,
                        fontWeight = FontWeight.SemiBold,
                        color = if (playing) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    )
                    MarqueeText(
                        buildString {
                            append(song.artist)
                            append(" · ")
                            append(formatDuration(song.durationMs))
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            IconButton(
                onClick = onTogglePlay,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
            ) {
                Icon(
                    if (playing) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (playing) "Пауза" else "Пуск",
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(28.dp),
                )
            }
        }
    }
}

@Composable
private fun HomeSongRow(
    song: Song,
    playing: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        color = if (playing) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        shape = RoundedCornerShape(12.dp),
    ) {
        Row(
            Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SongCover(song = song, size = 48.dp)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                MarqueeText(
                    song.title,
                    color = if (playing) {
                        MaterialTheme.colorScheme.onSecondaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                )
                MarqueeText(
                    buildString {
                        append(song.artist)
                        append(" · ")
                        append(formatDuration(song.durationMs))
                        val album = song.album.trim()
                        if (LocalAppSettings.current.showAlbumInOtherLists && album.isKnownAlbum()) {
                            append(" · ")
                            append(album)
                        }
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                val path = song.path.trim()
                if (LocalAppSettings.current.showSongPathInLists && path.isNotEmpty()) {
                    MarqueeText(
                        path,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                val details = SongDetails.line(song)
                if (LocalAppSettings.current.showSongDetails && details.isNotEmpty()) {
                    MarqueeText(
                        details,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeStationRow(
    station: Station,
    songs: List<Song>,
    onClick: () -> Unit,
) {
    val durationMs = songs.sumOf { it.durationMs }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(12.dp),
    ) {
        Row(
            Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                Icons.Default.Star,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                MarqueeText(station.name)
                MarqueeText(
                    formatSongCount(songs.size, durationMs),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun EmptyHint(
    text: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    actions: List<Pair<String, () -> Unit>> = emptyList(),
) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(24.dp),
            )
            if (actionLabel != null && onAction != null) {
                TextButton(onClick = onAction) { Text(actionLabel) }
            }
            actions.forEach { (label, onClick) ->
                TextButton(onClick = onClick) { FitText(label) }
            }
        }
    }
}

@Composable
private fun HomeLastSongCover(
    song: Song,
    artwork: Bitmap?,
    generateSoundCover: Boolean,
) {
    val context = LocalContext.current
    var bitmap by remember(song.id, generateSoundCover, artwork) {
        mutableStateOf(artwork ?: ListArtwork.cached(song))
    }
    var soundCover by remember(song.id, generateSoundCover, artwork) {
        mutableStateOf(false)
    }
    LaunchedEffect(song.id, generateSoundCover, artwork) {
        val currentArtwork = artwork
        if (currentArtwork != null) {
            bitmap = currentArtwork
            soundCover = ListArtwork.load(context, song, 88) == null
            return@LaunchedEffect
        }
        val embedded = ListArtwork.load(context, song, 176)
        when {
            embedded != null -> {
                bitmap = embedded
                soundCover = false
            }
            generateSoundCover -> {
                bitmap = withContext(Dispatchers.IO) { SongSoundCover.bitmap(context, song) }
                soundCover = bitmap != null
            }
            else -> {
                bitmap = null
                soundCover = false
            }
        }
    }
    val image = bitmap
    val coverModifier = Modifier
        .size(88.dp)
        .clip(RoundedCornerShape(6.dp))
    if (image != null) {
        Image(
            bitmap = image.asImageBitmap(),
            contentDescription = null,
            modifier = coverModifier.testTag(
                if (soundCover) "home-last-song-sound-cover" else "home-last-song-cover",
            ),
            contentScale = ContentScale.Crop,
        )
    } else {
        Box(
            coverModifier
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .testTag("home-last-song-cover-placeholder"),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Default.Album,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
internal fun MiniPlayerCover(song: Song) {
    val settings = LocalAppSettings.current
    val showRegular = settings.showMiniPlayerCover
    val showSound = showRegular &&
        settings.showSoundCoverInMiniPlayer &&
        settings.generateSoundCover
    if (!showRegular) return
    val context = LocalContext.current
    var bitmap by remember(song.id, showRegular, showSound) {
        mutableStateOf(if (showRegular) ListArtwork.cached(song) else null)
    }
    var soundCover by remember(song.id, showRegular, showSound) { mutableStateOf(false) }
    LaunchedEffect(song.id, showRegular, showSound) {
        val embedded = ListArtwork.load(context, song, 80)
        when {
            embedded != null && showRegular -> {
                bitmap = embedded
                soundCover = false
            }
            embedded == null && showSound -> {
                bitmap = withContext(Dispatchers.IO) { SongSoundCover.bitmap(context, song) }
                soundCover = bitmap != null
            }
            else -> {
                bitmap = null
                soundCover = false
            }
        }
    }
    val image = bitmap
    val coverModifier = Modifier.size(40.dp).clip(RoundedCornerShape(6.dp))
    if (image != null) {
        Image(
            bitmap = image.asImageBitmap(),
            contentDescription = null,
            modifier = coverModifier.testTag(
                if (soundCover) "mini-player-sound-cover" else "mini-player-cover",
            ),
            contentScale = ContentScale.Crop,
        )
        Spacer(Modifier.width(8.dp))
    } else if (showRegular) {
        Box(
            coverModifier
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .testTag("mini-player-cover-placeholder"),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Default.Album,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.width(8.dp))
    }
}

@Composable
private fun SongCover(
    song: Song,
    size: Dp,
    modifier: Modifier = Modifier,
    fill: Boolean = false,
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val maxPx = with(density) { size.roundToPx() }.coerceAtLeast(48)
    var bitmap by remember(song.id) { mutableStateOf(ListArtwork.cached(song)) }
    LaunchedEffect(song.id, maxPx) {
        if (bitmap == null) {
            bitmap = ListArtwork.load(context, song, maxPx)
        }
    }
    val coverModifier = if (fill) {
        modifier.clip(RoundedCornerShape(8.dp))
    } else {
        modifier.size(size).clip(RoundedCornerShape(6.dp))
    }
    val image = bitmap
    if (image != null) {
        Image(
            bitmap = image.asImageBitmap(),
            contentDescription = null,
            modifier = coverModifier,
            contentScale = ContentScale.Crop,
        )
    } else {
        Box(
            coverModifier.background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Default.Album,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun LibraryActionStatsBlock(settings: AppSettings) {
    Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Text("Действия", style = MaterialTheme.typography.titleSmall)
        Text("Создано тегов: ${settings.tagsCreated}")
        Text("Назначено тегов: ${settings.tagsAssigned}")
        Text("Снято тегов: ${settings.tagsRemoved}")
        Text("Создано очередей: ${settings.queuesCreated}")
        Text("Создано станций: ${settings.stationsCreated}")
    }
}

@Composable
private fun ListenStatsBlock(
    title: String,
    summary: ListenSummary,
    separateRows: Boolean = false,
) {
    Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Text(title, style = MaterialTheme.typography.titleSmall)
        if (summary.listenedMs <= 0L) {
            Text(
                "Пока нечего показать",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            Text("Прослушано: ${formatDuration(summary.listenedMs)}")
            if (summary.artists.isNotEmpty()) {
                if (separateRows) {
                    Text(
                        "Исполнители",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    summary.artists.forEach { artist ->
                        MarqueeText(
                            "${artist.name} · ${formatDuration(artist.listenedMs)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                } else {
                    MarqueeText(
                        "Исполнители: " + summary.artists.joinToString { "${it.name} · ${formatDuration(it.listenedMs)}" },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (summary.tags.isNotEmpty()) {
                if (separateRows) {
                    Text(
                        "Теги",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    summary.tags.forEach { tag ->
                        MarqueeText(
                            "${tag.name} · ${formatDuration(tag.listenedMs)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                } else {
                    MarqueeText(
                        "Теги: " + summary.tags.joinToString { "${it.name} · ${formatDuration(it.listenedMs)}" },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun AssignSongsToTagDialog(
    tag: Tag,
    songs: List<Song>,
    alreadyIds: Set<Long>,
    onDismiss: () -> Unit,
    onConfirm: (List<Long>) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var appliedQuery by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf(emptySet<Long>()) }
    LaunchedEffect(query) {
        delay(200)
        appliedQuery = query
    }
    val shown = remember(songs, appliedQuery) {
        val needle = appliedQuery.trim()
        songs.filter { song ->
            needle.isBlank() ||
                song.title.contains(needle, ignoreCase = true) ||
                song.artist.contains(needle, ignoreCase = true)
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Назначить песни") },
        text = {
            Column {
                Text(tag.name, color = MaterialTheme.colorScheme.onSurfaceVariant)
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Название или исполнитель") },
                )
                LazyColumn(Modifier.heightIn(max = 360.dp)) {
                    items(shown, key = { it.id }) { song ->
                        val already = song.id in alreadyIds
                        val checked = already || song.id in selected
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !already) {
                                    selected = if (song.id in selected) selected - song.id else selected + song.id
                                }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = { enabled ->
                                    if (!already) {
                                        selected = if (enabled) selected + song.id else selected - song.id
                                    }
                                },
                                enabled = !already,
                            )
                            Column(Modifier.weight(1f)) {
                                MarqueeText(song.title)
                                MarqueeText(
                                    song.artist,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(selected.toList()) },
                enabled = selected.isNotEmpty(),
            ) { Text("Назначить") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } },
    )
}

private fun listenSummary(
    records: List<com.pasa.musicplayer.domain.ListenRecord>,
    songTags: Map<Long, List<Tag>>,
    week: Boolean,
): ListenSummary {
    val now = System.currentTimeMillis()
    val from = if (week) ListenStats.weekStartMs(now) else ListenStats.monthStartMs(now)
    return ListenStats.summarize(records, from, now) { songId ->
        songTags[songId].orEmpty()
            .filter { !it.isAutomatic && !RatingTags.isRatingTag(it.name) }
            .map { it.name }
    }
}

private fun audioPermissions(): Array<String> = buildList {
    if (Build.VERSION.SDK_INT >= 33) {
        add(Manifest.permission.READ_MEDIA_AUDIO)
        add(Manifest.permission.POST_NOTIFICATIONS)
    } else {
        add(Manifest.permission.READ_EXTERNAL_STORAGE)
    }
}.toTypedArray()
