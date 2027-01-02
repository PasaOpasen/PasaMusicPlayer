package com.pasa.musicplayer.ui

import android.graphics.Bitmap
import android.os.Looper
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeRight
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import androidx.test.core.app.ApplicationProvider
import com.pasa.musicplayer.PasaMusicApp
import com.pasa.musicplayer.data.AppSettings
import com.pasa.musicplayer.data.SettingsProfiles
import com.pasa.musicplayer.domain.HiddenTabs
import com.pasa.musicplayer.domain.ListenSummary
import com.pasa.musicplayer.domain.MusicLibrary
import com.pasa.musicplayer.domain.NamedListenTotal
import com.pasa.musicplayer.domain.PlaybackKind
import com.pasa.musicplayer.domain.PlaybackNext
import com.pasa.musicplayer.domain.PlaybackQueue
import com.pasa.musicplayer.domain.PlaybackSpeeds
import com.pasa.musicplayer.domain.RatingTags
import com.pasa.musicplayer.domain.Song
import com.pasa.musicplayer.domain.SongFilter
import com.pasa.musicplayer.domain.SongSortKey
import com.pasa.musicplayer.domain.TimerSignal
import com.pasa.musicplayer.domain.Station
import com.pasa.musicplayer.domain.Tag
import com.pasa.musicplayer.domain.TagPins
import com.pasa.musicplayer.ui.theme.PasaMusicTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = PasaMusicApp::class)
class ScreenVisibilityTest {
    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var viewModel: PlayerViewModel

    private val gunman = song(1, "Gunman", "Ogan")
    private val night = song(2, "Night Drive", "Ogan")

    @Before
    fun setUp() {
        PlayerViewModel.connectPlaybackForTest = false
        val app = ApplicationProvider.getApplicationContext<PasaMusicApp>()
        viewModel = PlayerViewModel(app)
        viewModel.skipStationRefreshForTest = true
        awaitLoaded()
    }

    @Test
    fun backupReminderDialogShowsMarkdown() {
        val text = com.pasa.musicplayer.data.AppDocs.backupReminder(
            ApplicationProvider.getApplicationContext(),
        )
        var shared = 0
        var saved = 0
        var closed: Boolean? = null
        setPhoneContent {
            BackupReminderDialog(
                text = text,
                onShare = { shared += 1 },
                onSaveLocal = { saved += 1 },
                onDismiss = { closed = it },
            )
        }
        composeRule.onNodeWithText("Сохраните копию базы").assertIsDisplayed()
        composeRule.onNodeWithText("Поделиться базой").assertIsDisplayed()
        composeRule.onNodeWithText("Сохранить копию базы локально").assertIsDisplayed()
        composeRule.onNodeWithText("Больше не напоминать").performClick()
        composeRule.onNodeWithText("Понятно").performClick()
        composeRule.waitForIdle()
        assertEquals(true, closed)
        composeRule.onNodeWithText("Поделиться базой").performClick()
        composeRule.onNodeWithText("Сохранить копию базы локально").performClick()
        composeRule.waitForIdle()
        assertEquals(1, shared)
        assertEquals(1, saved)
    }

    @Test
    fun introDialogShowsMarkdownAndConfirm() {
        val intro = com.pasa.musicplayer.data.AppDocs.intro(
            ApplicationProvider.getApplicationContext(),
        )
        setPhoneContent {
            IntroDialog(text = intro, onDismiss = {})
        }
        composeRule.onNodeWithText("Как устроено приложение").assertIsDisplayed()
        composeRule.onNodeWithText("Понятно").assertIsDisplayed()
        assertTrue(intro.contains("офлайн"))
    }

    @Test
    fun setupScreenShowsGuideThenChosenOptionTabs() {
        val guide = com.pasa.musicplayer.data.AppDocs.guide(
            ApplicationProvider.getApplicationContext(),
        )
        var skipSilence = false
        var hiddenStations = false
        var closed = 0
        setPhoneContent {
            SetupScreen(
                guideText = guide,
                settings = AppSettings(),
                scanning = false,
                libraryFolders = emptyList(),
                onTheme = {},
                onShowTags = {},
                onShowDurationTags = {},
                onShowRating = {},
                onShowAlbum = {},
                onGuessArtist = {},
                onShowUnavailable = {},
                onSongGap = {},
                onSongFade = {},
                onSongFadeIn = {},
                onCrossfade = {},
                onCrossfadeMs = {},
                onCompact = {},
                onCoverSize = {},
                onKeepScreen = {},
                onStopOnClose = {},
                onScanOnStart = {},
                onSkipSilence = { skipSilence = it },
                onNormalizeVolume = {},
                onGenerateSoundCover = {},
                onToggleLibraryFolder = { _, _ -> },
                onStartTabMode = {},
                onHomeSectionVisible = { _, _ -> },
                onMarqueeEnabled = {},
                onMarqueeSpeed = {},
                onListFontSize = {},
                onShowSongPath = {},
                onShowAlbumOther = {},
                onShowMiniCover = {},
                onPauseWired = {},
                onPauseBluetooth = {},
                onResumeReconnect = {},
                onMiniHighlight = {},
                onMiniPreviousRestart = {},
                onPlayerPreviousRestart = {},
                onMinLibraryDuration = {},
                onShowOriginalTitles = {},
                onAudioFocusMode = {},
                onShowMiniRemaining = {},
                onShowMiniNext = {},
                onVolumeKeysSkip = {},
                onHomeIdleMinutes = {},
                onTabVisible = { route, visible ->
                    if (route == "stations") hiddenStations = !visible
                },
                onShowListRemaining = {},
                onShowSongDetails = {},
                onHapticFeedback = {},
                onShowSoundCoverInMini = {},
                onPauseOnBackground = {},
                onShowRemainingTime = {},
                onClose = { closed += 1 },
            )
        }

        composeRule.onNodeWithTag("setup-tab-guide").assertIsDisplayed()
        composeRule.onNodeWithText("Как пользоваться Pasa Music Player").assertIsDisplayed()
        composeRule.onNodeWithText("Наверх").assertDoesNotExist()
        composeRule.onNodeWithText("Вниз").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Наверх").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Вниз").assertIsDisplayed()
        composeRule.onNodeWithText("Далее").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("setup-page-profile").assertIsDisplayed()
        composeRule.onNodeWithText("Базовый").assertIsDisplayed()
        composeRule.onNodeWithText("Минимальный").assertIsDisplayed()
        composeRule.onNodeWithText("Далее").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("setup-page-sound").assertIsDisplayed()
        composeRule.onNodeWithText("Пропускать тишину").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertEquals(true, skipSilence)
        composeRule.onNodeWithTag("settings-performance-Пропускать тишину", useUnmergedTree = true)
            .performScrollTo()
            .assertIsDisplayed()
            .assertTextEquals("Влияние на производительность: умеренное")

        composeRule.onNodeWithTag("setup-tab-headphones").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Пауза при отключении Bluetooth").assertIsDisplayed()
        composeRule.onNodeWithText("Чужой звук").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("settings-performance-Пауза при отключении Bluetooth", useUnmergedTree = true)
            .assertDoesNotExist()
        composeRule.onNodeWithTag("settings-performance-Чужой звук", useUnmergedTree = true)
            .assertDoesNotExist()

        composeRule.onNodeWithTag("setup-tab-lists").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Теги в списках песен").assertIsDisplayed()
        composeRule.onNodeWithText("Компактный список").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("setup-tab-theme").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Тема").assertIsDisplayed()
        composeRule.onNodeWithText("Угадывать исполнителя по названию трека").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Показывать исходное название").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("setup-tab-player").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Обложка по звучанию").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Обложка в мини-плеере").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Узор по звучанию в мини-плеере").performScrollTo().assertIsDisplayed().assertIsNotEnabled()
        composeRule.onNodeWithText("Следующая песня в мини-плеере").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Строки сведений в мини-плеере").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("setup-tab-library").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Минимальная длительность").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Папки библиотеки").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("setup-tab-tabs").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Вкладка после запуска").assertIsDisplayed()
        composeRule.onNodeWithText("Прокручивать нижние вкладки по кругу").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Станции").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(true, hiddenStations)

        composeRule.onNodeWithTag("setup-tab-controls").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Короткая вибрация").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Не гасить экран").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Пауза при сворачивании приложения").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("setup-tab-backup").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Сохранить копию базы").assertIsDisplayed()
        composeRule.onNodeWithText("Сбросить базу").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("setup-tab-stats").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("За неделю").assertIsDisplayed()
        composeRule.onNodeWithText("Сбросить статистику прослушивания").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("setup-tab-about").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Ссылка на последнюю версию приложения").assertIsDisplayed()
        composeRule.onNodeWithText("Показать вступительное сообщение").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Репозиторий приложения").assertDoesNotExist()
        composeRule.onNodeWithText("Готово").performClick()
        composeRule.waitForIdle()
        assertEquals(1, closed)
    }

    @Test
    fun setupListsTabShowsProfileDefaultMark() {
        val guide = com.pasa.musicplayer.data.AppDocs.guide(
            ApplicationProvider.getApplicationContext(),
        )
        setPhoneContent {
            SetupScreen(
                guideText = guide,
                settings = SettingsProfiles.resolve(
                    stored = AppSettings(),
                    profileId = SettingsProfiles.MINIMAL,
                    overrides = emptySet(),
                ),
                scanning = false,
                libraryFolders = emptyList(),
                onTheme = {},
                onShowTags = {},
                onShowDurationTags = {},
                onShowRating = {},
                onShowAlbum = {},
                onGuessArtist = {},
                onShowUnavailable = {},
                onSongGap = {},
                onSongFade = {},
                onSongFadeIn = {},
                onCrossfade = {},
                onCrossfadeMs = {},
                onCompact = {},
                onCoverSize = {},
                onKeepScreen = {},
                onStopOnClose = {},
                onScanOnStart = {},
                onSkipSilence = {},
                onNormalizeVolume = {},
                onGenerateSoundCover = {},
                onToggleLibraryFolder = { _, _ -> },
                onStartTabMode = {},
                onHomeSectionVisible = { _, _ -> },
                onMarqueeEnabled = {},
                onMarqueeSpeed = {},
                onListFontSize = {},
                onShowSongPath = {},
                onShowAlbumOther = {},
                onShowMiniCover = {},
                onPauseWired = {},
                onPauseBluetooth = {},
                onResumeReconnect = {},
                onMiniHighlight = {},
                onMiniPreviousRestart = {},
                onPlayerPreviousRestart = {},
                onMinLibraryDuration = {},
                onShowOriginalTitles = {},
                onAudioFocusMode = {},
                onShowMiniRemaining = {},
                onShowMiniNext = {},
                onVolumeKeysSkip = {},
                onHomeIdleMinutes = {},
                onTabVisible = { _, _ -> },
                onShowListRemaining = {},
                onShowSongDetails = {},
                onHapticFeedback = {},
                onShowSoundCoverInMini = {},
                onPauseOnBackground = {},
                onShowRemainingTime = {},
                onClose = {},
            )
        }

        composeRule.onNodeWithTag("setup-tab-lists").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Компактный список").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("settings-origin-Компактный список", useUnmergedTree = true)
            .assertIsDisplayed()
            .assertTextEquals(SettingsOrigin.PROFILE_MARK)
        composeRule.onNodeWithTag("settings-origin-Компактный список", useUnmergedTree = true).performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Это значение по умолчанию из профиля «Минимальный».").assertIsDisplayed()
    }

    @Test
    fun queuesListShowsNameInfoAndActionsOnSeparateRows() {
        viewModel.replaceStateForTest(libraryState())
        setPhoneContent {
            QueuesScreen(
                state = viewModel.state.value,
                viewModel = viewModel,
                onOpenQueue = {},
            )
        }

        composeRule.onNodeWithText("Сохранённый порядок").assertIsDisplayed()
        composeRule.onNodeWithText("Текущий поиск песен").assertIsDisplayed()
        composeRule.onNodeWithText("2 песен", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("Слушать").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Переместить очередь").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Закрепить очередь").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Перемешать").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Удалить").assertIsDisplayed()

        val rootWidth = composeRule.onRoot().getBoundsInRoot().width
        val nameBounds = composeRule.onNodeWithText("Текущий поиск песен", useUnmergedTree = true).getBoundsInRoot()
        val infoBounds = composeRule.onNodeWithText("2 песен", substring = true, useUnmergedTree = true).getBoundsInRoot()
        val playBounds = composeRule.onNodeWithText("Слушать", useUnmergedTree = true).getBoundsInRoot()
        val dragBounds = composeRule.onNodeWithContentDescription("Переместить очередь", useUnmergedTree = true).getBoundsInRoot()
        assertTrue("queue name wrapped: ${nameBounds.height}", nameBounds.height <= 36.dp)
        assertTrue("queue name is too narrow: ${nameBounds.width} of $rootWidth", nameBounds.width > rootWidth * 0.55f)
        assertTrue("queue info should sit under the name", infoBounds.top >= nameBounds.bottom - 2.dp)
        assertTrue("queue actions should sit under the info", playBounds.top >= infoBounds.bottom - 2.dp)
        assertTrue("drag handle should stay left of the name", dragBounds.right <= nameBounds.left + 2.dp)
        assertButtonDoesNotEatTheRow("Слушать")
        composeRule.onNodeWithText("BM best").assertDoesNotExist()
    }

    @Test
    fun stationsListShowsNameInfoAndActionsOnSeparateRows() {
        viewModel.replaceStateForTest(libraryState())
        setPhoneContent {
            StationsScreen(
                state = viewModel.state.value,
                viewModel = viewModel,
                onOpenStation = {},
            )
        }

        composeRule.onNodeWithText("Сохранённый порядок").assertIsDisplayed()
        composeRule.onNodeWithText("BM best").assertIsDisplayed()
        composeRule.onNodeWithText("2 песен", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("Включить").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Переместить станцию").assertIsDisplayed()
        val stationName = composeRule.onNodeWithText("BM best", useUnmergedTree = true).getBoundsInRoot()
        val stationInfo = composeRule.onNodeWithText("2 песен", substring = true, useUnmergedTree = true).getBoundsInRoot()
        val stationPlay = composeRule.onNodeWithText("Включить", useUnmergedTree = true).getBoundsInRoot()
        val stationDrag = composeRule.onNodeWithContentDescription("Переместить станцию", useUnmergedTree = true).getBoundsInRoot()
        assertTrue("station name wrapped: ${stationName.height}", stationName.height <= 36.dp)
        assertTrue("station info should sit under the name", stationInfo.top >= stationName.bottom - 2.dp)
        assertTrue("station actions should sit under the info", stationPlay.top >= stationInfo.bottom - 2.dp)
        assertTrue("station drag handle should stay left of the name", stationDrag.right <= stationName.left + 2.dp)
        composeRule.onNodeWithText("Текущий поиск песен").assertDoesNotExist()
    }

    @Test
    fun queueScreenShowsCountActionsAndSongs() {
        viewModel.replaceStateForTest(libraryState())
        setPhoneContent {
            QueueDetailScreen(
                queueId = 1,
                state = viewModel.state.value,
                viewModel = viewModel,
                onSongClick = {},
                onSongMenu = {},
                onExportToDisk = {},
                onTagSongs = {},
                onUntagSongs = {},
            )
        }

        composeRule.onNodeWithText(formatSongCount(2, gunman.durationMs + night.durationMs)).assertIsDisplayed()
        assertActionVisible("Включить")
        assertIconAction("Перемешать")
        assertActionVisible("Тегировать")
        assertActionVisible("Ещё")
        assertSongVisible("Gunman")
        assertSongVisible("Night Drive")
        assertButtonDoesNotEatTheRow("Включить")
        val songTitle = composeRule.onNodeWithText("Gunman", useUnmergedTree = true).getBoundsInRoot()
        val songDrag = composeRule.onAllNodesWithContentDescription("Переместить", useUnmergedTree = true)[0]
            .getBoundsInRoot()
        assertTrue("queue song drag handle should stay left of the title", songDrag.right <= songTitle.left + 2.dp)
    }

    @Test
    fun longPressOnQueueSongOpensMenuWithoutPlaying() {
        var played = 0
        var menu: Song? = null
        viewModel.replaceStateForTest(libraryState())
        setPhoneContent {
            QueueDetailScreen(
                queueId = 1,
                state = viewModel.state.value,
                viewModel = viewModel,
                onSongClick = { played += 1 },
                onSongMenu = { menu = it },
                onExportToDisk = {},
                onTagSongs = {},
                onUntagSongs = {},
            )
        }

        composeRule.onNodeWithText("Gunman").performTouchInput { longClick() }
        composeRule.waitForIdle()
        assertEquals(0, played)
        assertEquals(gunman.id, menu?.id)
    }

    @Test
    fun selectingFullyVisibleQueueSongDoesNotJumpItToTop() {
        val songs = (1..20).map { index -> song(index.toLong(), "Трек %02d".format(index), "Ogan") }
        var screenState by mutableStateOf(longQueueState(songs, current = songs[7]))
        viewModel.replaceStateForTest(screenState)
        setPhoneContent {
            QueueDetailScreen(
                queueId = 1,
                state = screenState,
                viewModel = viewModel,
                onSongClick = { song -> screenState = screenState.copy(currentSong = song) },
                onSongMenu = {},
                onExportToDisk = {},
                onTagSongs = {},
                onUntagSongs = {},
            )
        }

        assertSongVisible("Трек 08")
        assertSongVisible("Трек 10")
        val topBefore = composeRule.onNodeWithText("Трек 08").getBoundsInRoot().top
        composeRule.onNodeWithText("Трек 10").performClick()
        composeRule.waitForIdle()

        assertSongVisible("Трек 08")
        assertSongVisible("Трек 10")
        assertEquals(topBefore, composeRule.onNodeWithText("Трек 08").getBoundsInRoot().top)
    }

    @Test
    fun jumpToCurrentSongShowsTheCurrentSong() {
        val songs = (1..20).map { index -> song(index.toLong(), "Трек %02d".format(index), "Ogan") }
        val screenState = longQueueState(songs, current = songs[9])
        viewModel.replaceStateForTest(screenState)
        setPhoneContent {
            QueueDetailScreen(
                queueId = 1,
                state = screenState,
                viewModel = viewModel,
                onSongClick = {},
                onSongMenu = {},
                onExportToDisk = {},
                onTagSongs = {},
                onUntagSongs = {},
            )
        }

        assertSongVisible("Трек 10")
        var guard = 0
        while (songDisplayed("Трек 10") && guard < 12) {
            val swipeTitle = songs.map { it.title }.first { songDisplayed(it) }
            composeRule.onNodeWithText(swipeTitle).performTouchInput { swipeUp() }
            composeRule.waitForIdle()
            guard++
        }
        composeRule.onNodeWithText("К текущей песне").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        assertSongVisible("Трек 10")
        composeRule.onNodeWithText("К текущей песне").assertDoesNotExist()
    }

    @Test
    fun jumpToStartAndEndMoveTheSongList() {
        val songs = (1..20).map { index -> song(index.toLong(), "Трек %02d".format(index), "Ogan") }
        val screenState = longQueueState(songs, current = songs[9])
        viewModel.replaceStateForTest(screenState)
        setPhoneContent {
            QueueDetailScreen(
                queueId = 1,
                state = screenState,
                viewModel = viewModel,
                onSongClick = {},
                onSongMenu = {},
                onExportToDisk = {},
                onTagSongs = {},
                onUntagSongs = {},
            )
        }

        composeRule.waitForIdle()
        if (songDisplayed("Трек 01")) {
            composeRule.onNodeWithText("К началу").assertDoesNotExist()
        } else {
            composeRule.onNodeWithText("К началу").assertIsDisplayed().performClick()
            composeRule.waitForIdle()
            assertSongVisible("Трек 01")
        }
        composeRule.onNodeWithText("К концу").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertSongVisible("Трек 20")
        composeRule.onNodeWithText("К концу").assertDoesNotExist()
        composeRule.onNodeWithText("К началу").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertSongVisible("Трек 01")
        composeRule.onNodeWithText("К началу").assertDoesNotExist()
    }

    @Test
    fun stationScreenShowsCountParamsActionsAndSongs() {
        viewModel.replaceStateForTest(libraryState())
        setPhoneContent {
            StationDetailScreen(
                stationId = 7,
                state = viewModel.state.value,
                viewModel = viewModel,
                onSongClick = {},
                onSongMenu = {},
                onExportToDisk = {},
                onExportToQueue = {},
                onTagSongs = {},
                onUntagSongs = {},
            )
        }

        composeRule.onNodeWithText(formatSongCount(2, gunman.durationMs + night.durationMs)).assertIsDisplayed()
        composeRule.onNodeWithText("«best» · обновляется при входе").assertIsDisplayed()
        composeRule.onNodeWithText("Имя").assertDoesNotExist()
        assertActionVisible("Параметры")
        assertActionVisible("Включить")
        assertIconAction("Перемешать")
        assertActionVisible("Тегировать")
        assertActionVisible("Ещё")
        assertSongVisible("Gunman")
        assertSongVisible("Night Drive")
        assertButtonDoesNotEatTheRow("Параметры")
    }

    @Test
    fun systemStationShowsFixedParamsSongsAndHidesEditing() {
        val ringtone = song(3, "Ring", "Ogan").copy(durationMs = 12_000L)
        viewModel.replaceStateForTest(
            libraryState().copy(
                songs = listOf(gunman, night, ringtone),
                visibleSongs = listOf(gunman, night, ringtone),
                stations = listOf(
                    Station(
                        id = 11,
                        name = "Рингтоны",
                        filter = SongFilter(maxDurationMs = 15_000L, maxDurationExclusive = true),
                        songIds = listOf(ringtone.id),
                        isSystem = true,
                        systemKind = "ringtones",
                    ),
                ),
            ),
        )
        setPhoneContent {
            StationDetailScreen(
                stationId = 11,
                state = viewModel.state.value,
                viewModel = viewModel,
                onSongClick = {},
                onSongMenu = {},
                onExportToDisk = {},
                onExportToQueue = {},
                onTagSongs = {},
                onUntagSongs = {},
            )
        }

        composeRule.onNodeWithText(formatSongCount(1, ringtone.durationMs)).assertIsDisplayed()
        composeRule.onNodeWithText("короче 15 с · обновляется при входе").assertIsDisplayed()
        composeRule.onNodeWithText("Параметры").assertDoesNotExist()
        assertActionVisible("Включить")
        assertActionVisible("Тегировать")
        assertSongVisible("Ring")
        composeRule.onNodeWithText("Ещё").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Удалить").assertDoesNotExist()
        composeRule.onNodeWithText("Копировать").assertIsDisplayed()
    }

    @Test
    fun unavailableStationShowsMissingSongsWhenOtherListsHideThem() {
        viewModel.replaceStateForTest(
            libraryState().copy(
                unavailableSongIds = setOf(night.id),
                stations = listOf(
                    Station(
                        id = 11,
                        name = MusicLibrary.UNAVAILABLE_STATION_NAME,
                        filter = SongFilter(unavailableOnly = true),
                        songIds = listOf(night.id),
                        isSystem = true,
                        systemKind = MusicLibrary.SYSTEM_STATION_UNAVAILABLE,
                    ),
                ),
            ),
        )
        setPhoneContent {
            CompositionLocalProvider(
                LocalAppSettings provides AppSettings(showUnavailableSongs = false),
            ) {
                StationDetailScreen(
                    stationId = 11,
                    state = viewModel.state.value,
                    viewModel = viewModel,
                    onSongClick = {},
                    onSongMenu = {},
                    onExportToDisk = {},
                    onExportToQueue = {},
                    onTagSongs = {},
                    onUntagSongs = {},
                )
            }
        }

        composeRule.onNodeWithText("Песни, чей файл больше не открывается · обновляется при входе").assertIsDisplayed()
        composeRule.onNodeWithText("Параметры").assertDoesNotExist()
        assertSongVisible("Night Drive")
        composeRule.onNodeWithText("Ещё").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Удалить").assertDoesNotExist()
        composeRule.onNodeWithText("Копировать").assertIsDisplayed()
    }

    @Test
    fun editableTitleOpensForRenameAndCommitsTheDraft() {
        var committed = ""
        setPhoneContent {
            var editing by remember { mutableStateOf(false) }
            var draft by remember { mutableStateOf("Вечер") }
            EditableScreenTitle(
                title = "Вечер",
                editable = true,
                editing = editing,
                draft = draft,
                onStartEditing = { editing = true },
                onDraftChange = { draft = it },
                onCommit = {
                    committed = draft
                    editing = false
                },
            )
        }

        composeRule.onNodeWithTag("screen-title").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("screen-title-edit").assertIsDisplayed()
        composeRule.onNodeWithTag("screen-title-edit").performTextReplacement("Ночь")
        composeRule.onNodeWithTag("screen-title-edit").performImeAction()
        composeRule.waitForIdle()
        assertEquals("Ночь", committed)
    }

    @Test
    fun emptyQueueShowsEmptyHint() {
        val empty = libraryState().copy(
            queues = listOf(PlaybackQueue(id = 1, name = "Пустая", songIds = emptyList())),
        )
        viewModel.replaceStateForTest(empty)
        setPhoneContent {
            QueueDetailScreen(
                queueId = 1,
                state = viewModel.state.value,
                viewModel = viewModel,
                onSongClick = {},
                onSongMenu = {},
                onExportToDisk = {},
                onTagSongs = {},
                onUntagSongs = {},
            )
        }

        composeRule.onNodeWithText("Очередь пуста").assertIsDisplayed()
        composeRule.onNodeWithText("Найти песни").assertIsDisplayed()
        composeRule.onNodeWithText("Открыть станции").assertIsDisplayed()
        composeRule.onNodeWithText(formatSongCount(0, 0)).assertIsDisplayed()
        assertEmptyListActionsBlocked(playLabel = "Включить", hasQueueExport = false)
    }

    @Test
    fun emptyStationBlocksListActions() {
        viewModel.replaceStateForTest(
            libraryState().copy(
                stations = listOf(
                    Station(
                        id = 7,
                        name = "Пустая станция",
                        filter = SongFilter(titleQuery = "нет"),
                        songIds = emptyList(),
                    ),
                ),
            ),
        )
        setPhoneContent {
            StationDetailScreen(
                stationId = 7,
                state = viewModel.state.value,
                viewModel = viewModel,
                onSongClick = {},
                onSongMenu = {},
                onExportToDisk = {},
                onExportToQueue = {},
                onTagSongs = {},
                onUntagSongs = {},
            )
        }

        composeRule.onNodeWithText("По сохранённому поиску песен нет").assertIsDisplayed()
        assertEmptyListActionsBlocked(playLabel = "Включить", hasQueueExport = true)
    }

    @Test
    fun emptyQueueAndStationRowsKeepPlayVisibleButDisabled() {
        viewModel.replaceStateForTest(
            libraryState().copy(
                queues = listOf(PlaybackQueue(id = 1, name = "Пустая", songIds = emptyList())),
                stations = listOf(
                    Station(
                        id = 7,
                        name = "Пустая станция",
                        filter = SongFilter(titleQuery = "нет"),
                        songIds = emptyList(),
                    ),
                ),
                activeQueueId = 1,
            ),
        )
        setPhoneContent {
            QueuesScreen(
                state = viewModel.state.value,
                viewModel = viewModel,
                onOpenQueue = {},
            )
        }

        composeRule.onNodeWithText("Слушать").assertIsDisplayed().assertIsNotEnabled()
        composeRule.onNodeWithContentDescription("Перемешать").assertIsNotEnabled()
    }

    @Test
    fun emptyStationRowsKeepPlayVisibleButDisabled() {
        viewModel.replaceStateForTest(
            libraryState().copy(
                stations = listOf(
                    Station(
                        id = 7,
                        name = "Пустая станция",
                        filter = SongFilter(titleQuery = "нет"),
                        songIds = emptyList(),
                    ),
                ),
            ),
        )
        setPhoneContent {
            StationsScreen(
                state = viewModel.state.value,
                viewModel = viewModel,
                onOpenStation = {},
            )
        }

        composeRule.onNodeWithText("Включить").assertIsDisplayed().assertIsNotEnabled()
        composeRule.onNodeWithContentDescription("Перемешать").assertIsNotEnabled()
    }

    @Test
    fun emptySearchBlocksListActions() {
        viewModel.replaceStateForTest(libraryState().copy(visibleSongs = emptyList()))
        setPhoneContent {
            LibraryScreen(
                state = viewModel.state.value,
                viewModel = viewModel,
                onSongClick = {},
                onSongMenu = {},
                onExport = {},
                onCreateStation = {},
                onSort = {},
                onTagSongs = {},
                onUntagSongs = {},
                onExportToDisk = {},
                onRequestPermission = {},
            )
        }
        composeRule.onNodeWithText("Нет песен по текущему фильтру").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Фильтры").assertIsDisplayed()
        composeRule.onNodeWithText("В очередь").assertIsNotEnabled()
        composeRule.onNodeWithContentDescription("Перемешать").assertIsNotEnabled()
        composeRule.onNodeWithContentDescription("Сортировка").assertIsNotEnabled()
        composeRule.onNodeWithText("Тегировать").assertIsNotEnabled()
        composeRule.onNodeWithText("Снять теги").assertIsNotEnabled()
    }

    @Test
    fun emptyArtistBlocksListActions() {
        viewModel.replaceStateForTest(libraryState())
        setPhoneContent {
            ArtistSongsScreen(
                artist = "Никого",
                state = viewModel.state.value,
                viewModel = viewModel,
                onSongClick = { _, _ -> },
                onSongMenu = {},
                onExport = {},
                onTagSongs = {},
                onUntagSongs = {},
            )
        }
        assertEmptyListActionsBlocked(playLabel = "Играть", hasQueueExport = true, sortInMenu = false)
    }

    @Test
    fun emptyTagBlocksListActions() {
        val emptyTag = Tag(id = 8, name = "пусто", isSystem = false)
        viewModel.replaceStateForTest(
            libraryState().copy(tags = libraryState().tags + emptyTag),
        )
        setPhoneContent {
            TagDetailScreen(
                tagId = 8,
                state = viewModel.state.value,
                viewModel = viewModel,
                onSongClick = { _, _ -> },
                onSongMenu = {},
                onExport = {},
                onTagSongs = {},
                onUntagSongs = {},
                onCreateStation = {},
            )
        }
        assertEmptyListActionsBlocked(playLabel = "Играть", hasQueueExport = true, sortInMenu = false)
        composeRule.onNodeWithText("Назначить песни").assertIsDisplayed()
    }

    @Test
    fun emptyFolderBlocksListActions() {
        setPhoneContent {
            FoldersScreen(
                state = libraryState().copy(songs = emptyList(), visibleSongs = emptyList()),
                viewModel = viewModel,
                onSongClick = { _, _ -> },
                onSongMenu = {},
                onScreenTitle = {},
                onRequestPermission = {},
            )
        }
        composeRule.onNodeWithText("Слушать").assertIsDisplayed().assertIsNotEnabled()
        composeRule.onNodeWithText("Тегировать").assertIsNotEnabled()
        composeRule.onNodeWithText("Снять теги").assertIsNotEnabled()
        composeRule.onNodeWithContentDescription("Сортировка").assertIsNotEnabled()
    }

    @Test
    fun folderWithoutSubfoldersCanSortSongs() {
        val songs = listOf(
            song(1, "Zebra", "Artist").copy(folder = "Leaf", durationMs = 3_000L),
            song(2, "Alpha", "Artist").copy(folder = "Leaf", durationMs = 1_000L),
        )
        viewModel.replaceStateForTest(
            libraryState().copy(songs = songs, visibleSongs = songs),
        )
        setPhoneContent {
            FoldersScreen(
                state = viewModel.state.value,
                viewModel = viewModel,
                onSongClick = { _, _ -> },
                onSongMenu = {},
                onScreenTitle = {},
                onRequestPermission = {},
            )
        }

        composeRule.onNodeWithText("Leaf").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithContentDescription("Сортировка").assertIsEnabled()
        val alphaTop = composeRule.onNodeWithText("Alpha").getBoundsInRoot().top
        val zebraTop = composeRule.onNodeWithText("Zebra").getBoundsInRoot().top
        assertTrue("songs should start sorted by name", alphaTop < zebraTop)

        composeRule.onNodeWithContentDescription("Сортировка").performClick()
        composeRule.onNodeWithText("Длительность").performClick()
        composeRule.onNodeWithText("По убыванию").performClick()
        composeRule.onNodeWithText("Сортировать").performClick()
        composeRule.waitForIdle()
        val zebraAfter = composeRule.onNodeWithText("Zebra").getBoundsInRoot().top
        val alphaAfter = composeRule.onNodeWithText("Alpha").getBoundsInRoot().top
        assertTrue("duration sort should put the longer song first", zebraAfter < alphaAfter)
    }

    @Test
    fun libraryScreenShowsSearchSongsAndActions() {
        viewModel.replaceStateForTest(libraryState())
        setPhoneContent {
            LibraryScreen(
                state = viewModel.state.value,
                viewModel = viewModel,
                onSongClick = {},
                onSongMenu = {},
                onExport = {},
                onCreateStation = {},
                onSort = {},
                onTagSongs = {},
                onUntagSongs = {},
                onExportToDisk = {},
                onRequestPermission = {},
            )
        }

        composeRule.onNodeWithText("Название или исполнитель").assertIsDisplayed()
        assertActionVisible("Станция")
        assertActionVisible("В очередь")
        assertIconAction("Перемешать")
        assertIconAction("Сортировка")
        assertActionVisible("На диск")
        assertSongVisible("Gunman")
        assertSongVisible("Night Drive")
        composeRule.onNodeWithContentDescription("Фильтры").performClick()
        composeRule.onNodeWithText("От, мин").assertIsDisplayed()
        composeRule.onNodeWithText("До, мин").assertIsDisplayed()
        val durationCaption = composeRule.onNodeWithTag("filter-duration-caption").assertIsDisplayed().getBoundsInRoot()
        val minBounds = composeRule.onNodeWithTag("filter-bound-От, мин").getBoundsInRoot()
        val maxBounds = composeRule.onNodeWithTag("filter-bound-До, мин").getBoundsInRoot()
        val rootWidth = composeRule.onRoot().getBoundsInRoot().width
        assertTrue("duration caption should sit above the minute fields", durationCaption.bottom <= minBounds.top + 2.dp)
        assertTrue("duration caption should sit at the left of the minute fields", durationCaption.left <= minBounds.left + 8.dp)
        assertTrue("bound fields should share one row", kotlin.math.abs((minBounds.top - maxBounds.top).value) < 2f)
        assertTrue("bound field is too wide: ${minBounds.width} of $rootWidth", minBounds.width < rootWidth * 0.4f)
        assertTrue("bound field is too tall: ${minBounds.height}", minBounds.height <= 52.dp)
        composeRule.onNodeWithText("От, своих тегов").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("До, своих тегов").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("filter-bound-До, оценка").performScrollTo()
        composeRule.onNodeWithText("До, оценка").assertIsDisplayed()
        val ratingBounds = composeRule.onNodeWithTag("filter-bound-До, оценка").getBoundsInRoot()
        assertTrue("rating bound should stay on the same row", kotlin.math.abs((minBounds.top - ratingBounds.top).value) < 2f)
        composeRule.onNodeWithText("короче 3 минут").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Нажатие включает, следующее исключает, третье снимает.").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Свои теги").performScrollTo().assertIsDisplayed()
        composeRule.onAllNodesWithText("вечер")[0].performScrollTo().assertIsDisplayed()
        val actionWidth = composeRule.onAllNodesWithContentDescription("Действия")[0].getBoundsInRoot().width
        assertTrue("song action button is too wide: $actionWidth", actionWidth <= 36.dp)
    }

    @Test
    fun collapsedFilterIconShowsActiveCountAndSelectedTagsStayVisible() {
        viewModel.replaceStateForTest(
            libraryState().copy(
                filter = SongFilter(
                    maxDurationMs = 180_000L,
                    matchAnyRequiredTag = true,
                    requiredTagIds = setOf(4L),
                ),
            ),
        )
        setPhoneContent {
            LibraryScreen(
                state = viewModel.state.value,
                viewModel = viewModel,
                onSongClick = {},
                onSongMenu = {},
                onExport = {},
                onCreateStation = {},
                onSort = {},
                onTagSongs = {},
                onUntagSongs = {},
                onExportToDisk = {},
                onRequestPermission = {},
            )
        }

        composeRule.onNodeWithTag("filter-badge", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("3", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Фильтры").performClick()
        composeRule.onNodeWithText("Любой из").performScrollTo().assertIsDisplayed()
        composeRule.onAllNodesWithText("вечер")[0].performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("короче 3 минут").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Сбросить время").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Сбросить теги").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun expandingSearchFiltersWithManyUserTagsDoesNotCrash() {
        val userTags = listOf(
            Tag(id = 11, name = "атмосфера", isSystem = false),
            Tag(id = 12, name = "без вокала", isSystem = false),
            Tag(id = 13, name = "вечер", isSystem = false),
            Tag(id = 14, name = "гитара", isSystem = false),
            Tag(id = 15, name = "день", isSystem = false),
            Tag(id = 16, name = "ночь", isSystem = false),
            Tag(id = 17, name = "утро", isSystem = false),
            Tag(id = 18, name = "тихо", isSystem = false),
            Tag(id = 19, name = "энергия", isSystem = false),
        )
        val duration = Tag(id = 21, name = "< 3 мин.", isSystem = true)
        val rating = Tag(id = 22, name = "нет оценки", isSystem = true)
        viewModel.replaceStateForTest(
            libraryState().copy(
                tags = userTags + duration + rating,
                songTags = mapOf(gunman.id to listOf(userTags.first(), duration, rating)),
            ),
        )
        setPhoneContent {
            LibraryScreen(
                state = viewModel.state.value,
                viewModel = viewModel,
                onSongClick = {},
                onSongMenu = {},
                onExport = {},
                onCreateStation = {},
                onSort = {},
                onTagSongs = {},
                onUntagSongs = {},
                onExportToDisk = {},
                onRequestPermission = {},
            )
        }

        composeRule.onNodeWithContentDescription("Фильтры").performClick()
        composeRule.onNodeWithText("От, мин").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Открыть Длительность").performScrollTo().performClick()
        composeRule.onNodeWithText("< 3 мин.").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Открыть Оценки").performScrollTo().performClick()
        composeRule.onNodeWithText("нет оценки").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Свои теги").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Найти тег").performScrollTo().assertIsDisplayed()
        composeRule.onAllNodesWithText("вечер")[0].performScrollTo().assertIsDisplayed()
        composeRule.onAllNodesWithText("А")[0].performScrollTo().assertIsDisplayed()
        composeRule.onAllNodesWithText("А")[1].performClick()
        composeRule.onAllNodesWithText("атмосфера")[0].performScrollTo().assertIsDisplayed()
    }

    @Test
    fun pullDownAtStartRefreshesSongList() {
        var refreshed = 0
        viewModel.replaceStateForTest(libraryState())
        setPhoneContent {
            LibraryScreen(
                state = viewModel.state.value,
                viewModel = viewModel,
                onSongClick = {},
                onSongMenu = {},
                onExport = {},
                onCreateStation = {},
                onSort = {},
                onTagSongs = {},
                onUntagSongs = {},
                onExportToDisk = {},
                onRequestPermission = {},
                onRefreshPage = { refreshed++ },
            )
        }

        composeRule.onNodeWithTag("list-pull-refresh").performTouchInput { swipeDown() }
        composeRule.waitForIdle()
        assertTrue("pull down at the start should refresh the song list", refreshed > 0)
    }

    @Test
    fun pullDownCollapsesOpenSong() {
        var collapsed = false
        viewModel.replaceStateForTest(libraryState().copy(currentSong = gunman))
        setPhoneContent {
            FullPlayer(
                state = viewModel.state.value,
                viewModel = viewModel,
                onCollapse = { collapsed = true },
                onSongActions = {},
                onOpenPlaybackSource = {},
            )
        }

        composeRule.onNodeWithTag("full-player").performTouchInput { swipeDown() }
        composeRule.waitForIdle()
        assertTrue("pull down should collapse the open song", collapsed)
    }

    @Test
    fun libraryWithoutPermissionShowsGrantButton() {
        viewModel.replaceStateForTest(
            libraryState().copy(permissionGranted = false, songs = emptyList(), visibleSongs = emptyList()),
        )
        setPhoneContent {
            LibraryScreen(
                state = viewModel.state.value,
                viewModel = viewModel,
                onSongClick = {},
                onSongMenu = {},
                onExport = {},
                onCreateStation = {},
                onSort = {},
                onTagSongs = {},
                onUntagSongs = {},
                onExportToDisk = {},
                onRequestPermission = {},
            )
        }

        composeRule.onNodeWithText("Нужен доступ к аудиофайлам на устройстве").assertIsDisplayed()
        composeRule.onNodeWithText("Разрешить доступ").assertIsDisplayed()
    }

    @Test
    fun tagScreenShowsSongsWithThatTag() {
        viewModel.replaceStateForTest(libraryState())
        setPhoneContent {
            TagDetailScreen(
                tagId = 4,
                state = viewModel.state.value,
                viewModel = viewModel,
                onSongClick = { _, _ -> },
                onSongMenu = {},
                onExport = {},
                onTagSongs = {},
                onUntagSongs = {},
                onCreateStation = {},
            )
        }

        composeRule.onNodeWithText(formatSongCount(1, gunman.durationMs)).assertIsDisplayed()
        assertIconAction("Перемешать")
        assertIconAction("Сортировка")
        assertActionVisible("Станция")
        assertSongVisible("Gunman")
        composeRule.onNodeWithText("Night Drive").assertDoesNotExist()
    }

    @Test
    fun libraryScreenSortReturnsToStart() {
        val songs = (1..30).map { index ->
            song(index.toLong(), "Song %02d".format(index), "Artist")
        }
        viewModel.replaceStateForTest(
            libraryState().copy(songs = songs, visibleSongs = songs),
        )
        setPhoneContent {
            var ui by remember { mutableStateOf(viewModel.state.value) }
            LibraryScreen(
                state = ui,
                viewModel = viewModel,
                onSongClick = {},
                onSongMenu = {},
                onExport = {},
                onCreateStation = {},
                onSort = {
                    ui = ui.copy(
                        visibleSongs = songs.sortedBy { it.title.lowercase() },
                        searchSortKey = SongSortKey.TITLE,
                        searchSortAscending = true,
                    )
                },
                onTagSongs = {},
                onUntagSongs = {},
                onExportToDisk = {},
                onRequestPermission = {},
            )
        }

        composeRule.onNodeWithText("Song 01").assertIsDisplayed()
        repeat(16) {
            if (!albumNameDisplayed("Song 01")) return@repeat
            composeRule.onRoot().performTouchInput { swipeUp() }
            composeRule.waitForIdle()
        }
        assertTrue("song list did not scroll away from the start", !albumNameDisplayed("Song 01"))

        composeRule.onNodeWithContentDescription("Сортировка").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Song 01").assertIsDisplayed()
    }

    @Test
    fun foldersScreenSortReturnsToStart() {
        val songs = (1..20).map { index ->
            song(index.toLong(), "Song $index", "Artist").copy(folder = "Folder %02d".format(index))
        }
        viewModel.replaceStateForTest(
            libraryState().copy(songs = songs, visibleSongs = songs),
        )
        setPhoneContent {
            FoldersScreen(
                state = viewModel.state.value,
                viewModel = viewModel,
                onSongClick = { _, _ -> },
                onSongMenu = {},
                onScreenTitle = {},
                onRequestPermission = {},
            )
        }

        composeRule.onNodeWithText("Folder 01").assertIsDisplayed()
        repeat(16) {
            if (!albumNameDisplayed("Folder 01")) return@repeat
            composeRule.onRoot().performTouchInput { swipeUp() }
            composeRule.waitForIdle()
        }
        assertTrue("folder list did not scroll away from the start", !albumNameDisplayed("Folder 01"))

        composeRule.onNodeWithContentDescription("Сортировка").performClick()
        composeRule.onNodeWithText("По убыванию").performClick()
        composeRule.onNodeWithText("Сортировать").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Folder 20").assertIsDisplayed()
    }

    @Test
    fun foldersScreenShowsLibraryFolder() {
        viewModel.replaceStateForTest(libraryState())
        setPhoneContent {
            FoldersScreen(
                state = viewModel.state.value,
                viewModel = viewModel,
                onSongClick = { _, _ -> },
                onSongMenu = {},
                onScreenTitle = {},
                onRequestPermission = {},
            )
        }

        composeRule.onNodeWithText("Music").assertIsDisplayed()
        composeRule.onNodeWithText("Файловая система библиотеки").assertIsDisplayed()
        composeRule.onNodeWithText("Папки").assertDoesNotExist()
        composeRule.onNodeWithText("Music").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Открыта папка", substring = true).assertDoesNotExist()
        composeRule.onNodeWithText("Файловая система библиотеки").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Назад").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Файловая система библиотеки").assertIsDisplayed()
        composeRule.onNodeWithText("0 здесь · 2 с вложенными · ${formatDuration(gunman.durationMs + night.durationMs)}")
            .assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Сортировка").assertIsDisplayed()
        composeRule.onNodeWithText("Слушать").assertIsDisplayed()
        composeRule.onNodeWithText("Тегировать").assertIsDisplayed()
        composeRule.onNodeWithText("По имени").assertDoesNotExist()
        composeRule.onNodeWithText("По числу песен").assertDoesNotExist()
        composeRule.onNodeWithText("По длительности").assertDoesNotExist()
        assertIconDoesNotEatTheRow("Сортировка")
        assertButtonDoesNotEatTheRow("Слушать")
        assertButtonDoesNotEatTheRow("Теги из папки")
        assertButtonDoesNotEatTheRow("Тегировать")
        composeRule.onNodeWithContentDescription("Сортировка").performClick()
        composeRule.onNodeWithText("Число песен").assertIsDisplayed()
        composeRule.onNodeWithText("Длительность").assertIsDisplayed()
        composeRule.onNodeWithText("Порядок:").assertIsDisplayed()
        composeRule.onNodeWithText("По возрастанию").assertIsDisplayed()
        composeRule.onNodeWithText("По убыванию").assertIsDisplayed()
    }

    @Test
    fun artistsScreenShowsArtistCountAndSearch() {
        viewModel.replaceStateForTest(libraryState())
        setPhoneContent {
            ArtistsScreen(
                state = viewModel.state.value,
                onOpen = {},
            )
        }

        composeRule.onNodeWithText("Поиск по исполнителям").assertIsDisplayed()
        composeRule.onNodeWithText("Ogan").assertIsDisplayed()
        composeRule.onNodeWithText(formatSongCount(2, gunman.durationMs + night.durationMs)).assertIsDisplayed()
        composeRule.onNodeWithText("По имени").assertIsDisplayed()
        composeRule.onNodeWithText("По числу песен").assertIsDisplayed()
    }

    @Test
    fun artistsScreenShowsLetterRailWhenSortedByName() {
        val other = song(3, "Morning", "Alpha")
        viewModel.replaceStateForTest(
            libraryState().copy(
                songs = listOf(gunman, night, other),
                visibleSongs = listOf(gunman, night, other),
            ),
        )
        setPhoneContent {
            ArtistsScreen(
                state = viewModel.state.value,
                onOpen = {},
            )
        }

        composeRule.onNodeWithText("Alpha").assertIsDisplayed()
        composeRule.onNodeWithText("Ogan").assertIsDisplayed()
        composeRule.onNodeWithText("A").assertIsDisplayed()
        composeRule.onNodeWithText("O").assertIsDisplayed()
    }

    @Test
    fun albumsScreenShowsAlbumCountAndSearch() {
        viewModel.replaceStateForTest(libraryState())
        setPhoneContent {
            AlbumsScreen(
                state = viewModel.state.value,
                onOpen = {},
            )
        }

        composeRule.onNodeWithText("Поиск по альбомам").assertIsDisplayed()
        composeRule.onNodeWithText("Без альбома").assertIsDisplayed()
        composeRule.onNodeWithText(formatSongCount(2, gunman.durationMs + night.durationMs)).assertIsDisplayed()
        composeRule.onNodeWithText("По имени").assertIsDisplayed()
        composeRule.onNodeWithText("По числу песен").assertIsDisplayed()
        composeRule.onNodeWithText("По исполнителю").assertIsDisplayed()
    }

    @Test
    fun albumsScreenShowsYearAndArtistGroup() {
        val first = song(11, "One", "Кино").copy(album = "Группа крови", year = 1988)
        val second = song(12, "Two", "Кино").copy(album = "Группа крови", year = 1988)
        val other = song(13, "Three", "Наутилус").copy(album = "Князь", year = 1994)
        viewModel.replaceStateForTest(
            libraryState().copy(songs = listOf(first, second, other), visibleSongs = listOf(first, second, other)),
        )
        setPhoneContent {
            AlbumsScreen(state = viewModel.state.value, onOpen = {})
        }

        composeRule.onNodeWithText("1988").assertIsDisplayed()
        composeRule.onNodeWithText("По исполнителям").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Кино").assertIsDisplayed()
        composeRule.onNodeWithText("Наутилус").assertIsDisplayed()
    }

    @Test
    fun albumsScreenSortReturnsToStart() {
        val songs = (1..24).map { index ->
            song(index.toLong(), "Song $index", "Artist").copy(album = "Album %02d".format(index))
        } + (25..30).map { index ->
            song(index.toLong(), "Hit $index", "Artist").copy(album = "Zulu Hits")
        }
        viewModel.replaceStateForTest(
            libraryState().copy(songs = songs, visibleSongs = songs),
        )
        setPhoneContent {
            AlbumsScreen(
                state = viewModel.state.value,
                onOpen = {},
            )
        }

        composeRule.onNodeWithText("Album 01").assertIsDisplayed()
        repeat(16) {
            if (!albumNameDisplayed("Album 01")) return@repeat
            composeRule.onRoot().performTouchInput { swipeUp() }
            composeRule.waitForIdle()
        }
        assertTrue("album grid did not scroll away from the start", !albumNameDisplayed("Album 01"))

        composeRule.onNodeWithText("По числу песен").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Album 01").assertIsDisplayed()
    }

    @Test
    fun albumScreenShowsCountActionsAndSongs() {
        viewModel.replaceStateForTest(libraryState())
        setPhoneContent {
            AlbumSongsScreen(
                album = "Без альбома",
                state = viewModel.state.value,
                viewModel = viewModel,
                onSongClick = { _, _ -> },
                onSongMenu = {},
                onExport = {},
                onTagSongs = {},
                onUntagSongs = {},
            )
        }

        composeRule.onNodeWithText(formatSongCount(2, gunman.durationMs + night.durationMs)).assertIsDisplayed()
        assertIconAction("Перемешать")
        assertIconAction("Сортировка")
        assertActionVisible("Станция")
        assertActionVisible("В очередь")
        assertActionVisible("Тегировать")
        assertActionVisible("Играть")
        assertSongVisible("Gunman")
        assertSongVisible("Night Drive")
    }

    @Test
    fun emptyAlbumBlocksListActions() {
        viewModel.replaceStateForTest(libraryState())
        setPhoneContent {
            AlbumSongsScreen(
                album = "Нет такого",
                state = viewModel.state.value,
                viewModel = viewModel,
                onSongClick = { _, _ -> },
                onSongMenu = {},
                onExport = {},
                onTagSongs = {},
                onUntagSongs = {},
            )
        }
        assertEmptyListActionsBlocked(playLabel = "Играть", hasQueueExport = true, sortInMenu = false)
    }

    @Test
    fun tagsScreenShowsSortOrderAndMergeAtTheEnd() {
        val evening = Tag(id = 4, name = "вечер", isSystem = false)
        val nightTag = Tag(id = 5, name = "ночь", isSystem = false)
        viewModel.replaceStateForTest(
            libraryState().copy(
                tags = listOf(evening, nightTag),
                songTags = mapOf(gunman.id to listOf(evening), night.id to listOf(nightTag)),
            ),
        )
        setPhoneContent {
            TagsScreen(
                state = viewModel.state.value,
                viewModel = viewModel,
                onOpen = {},
            )
        }

        composeRule.onNodeWithText("Поиск по тегам").assertIsDisplayed()
        composeRule.onNodeWithText("По имени").assertIsDisplayed()
        composeRule.onNodeWithText("По числу песен").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("По возрастанию").assertIsDisplayed()
        composeRule.onNodeWithText("Объединить").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("вечер").assertIsDisplayed()
        composeRule.onNodeWithText("ночь").assertIsDisplayed()
        composeRule.onNodeWithText("В").assertIsDisplayed()
        composeRule.onNodeWithText("Н").assertIsDisplayed()
    }

    @Test
    fun artistScreenShowsCountActionsAndSongs() {
        viewModel.replaceStateForTest(libraryState())
        setPhoneContent {
            ArtistSongsScreen(
                artist = "Ogan",
                state = viewModel.state.value,
                viewModel = viewModel,
                onSongClick = { _, _ -> },
                onSongMenu = {},
                onExport = {},
                onTagSongs = {},
                onUntagSongs = {},
            )
        }

        composeRule.onNodeWithText(formatSongCount(2, gunman.durationMs + night.durationMs)).assertIsDisplayed()
        assertIconAction("Перемешать")
        assertIconAction("Сортировка")
        assertActionVisible("В очередь")
        assertActionVisible("Тегировать")
        assertActionVisible("Играть")
        assertSongVisible("Gunman")
        assertSongVisible("Night Drive")
    }

    @Test
    fun miniPlayerShowsCurrentSongAndQueue() {
        viewModel.replaceStateForTest(libraryState().copy(currentSong = gunman, activeQueueId = 1))
        setPhoneContent {
            MiniPlayer(
                state = viewModel.state.value,
                viewModel = viewModel,
                onExpand = {},
            )
        }

        composeRule.onNodeWithText("Gunman").assertIsDisplayed()
        composeRule.onNodeWithText("Ogan · Текущий поиск песен", substring = true).assertIsDisplayed()
    }

    @Test
    fun miniPlayerSplitLinesStayOffUntilEnabled() {
        var settings by mutableStateOf(AppSettings())
        viewModel.replaceStateForTest(
            libraryState().copy(
                currentSong = gunman,
                activeQueueId = 1,
                nextSong = night,
                playbackPlace = "1 / 2",
            ),
        )
        viewModel.setClockForTest(positionMs = 5_000L, durationMs = 125_000L, playing = false)
        setPhoneContent {
            CompositionLocalProvider(LocalAppSettings provides settings) {
                MiniPlayer(
                    state = viewModel.state.value,
                    viewModel = viewModel,
                    onExpand = {},
                )
            }
        }

        composeRule.onNodeWithText("Ogan · Текущий поиск песен", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("далее Night Drive").assertDoesNotExist()

        settings = AppSettings(
            splitMiniPlayerDetails = true,
            showMiniNextSong = true,
            showMiniRemainingTime = true,
        )
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Ogan · Текущий поиск песен", substring = true).assertDoesNotExist()
        val artist = composeRule.onNodeWithText("Ogan", useUnmergedTree = true).assertIsDisplayed().getBoundsInRoot()
        val queue = composeRule.onNodeWithText("Текущий поиск песен", useUnmergedTree = true).assertIsDisplayed().getBoundsInRoot()
        val place = composeRule.onNodeWithText("1 / 2", useUnmergedTree = true).assertIsDisplayed().getBoundsInRoot()
        val remaining = composeRule.onNodeWithText("−2:00", useUnmergedTree = true).assertIsDisplayed().getBoundsInRoot()
        val next = composeRule.onNodeWithText("далее Night Drive", useUnmergedTree = true).assertIsDisplayed().getBoundsInRoot()
        assertTrue("artist should sit above the queue", artist.bottom <= queue.top + 2.dp)
        assertTrue("queue should sit above the place", queue.bottom <= place.top + 2.dp)
        assertTrue("place should sit above the remaining time", place.bottom <= remaining.top + 2.dp)
        assertTrue("remaining time should sit above the next song", remaining.bottom <= next.top + 2.dp)
    }

    @Test
    fun homeScreenShowsLastSongRecentStationsAddedAndClose() {
        val recent = PlaybackQueue(
            id = 2,
            name = "Недавно прослушанные",
            songIds = listOf(night.id, gunman.id),
            isRecentQueue = true,
        )
        viewModel.replaceStateForTest(
            libraryState().copy(
                currentSong = gunman,
                queues = libraryState().queues + recent,
                stations = listOf(Station(id = 9, name = "Вечерняя", filter = SongFilter(), songIds = listOf(gunman.id))),
            ),
        )
        setPhoneContent {
            HomeScreen(
                state = viewModel.state.value,
                settings = AppSettings(pinnedStationIds = listOf(9)),
                onRefreshPage = {},
                onOpenLast = {},
                onToggleLast = {},
                onPlayRecent = {},
                onOpenStation = {},
                onPlayAdded = { _, _ -> },
                onRequestPermission = {},
                onCloseApp = {},
            )
        }

        composeRule.onNodeWithText("Последняя песня").assertIsDisplayed()
        composeRule.onNodeWithText("Перемешать всё").assertIsDisplayed()
        composeRule.onNodeWithText("Случайная песня").assertIsDisplayed()
        composeRule.onNodeWithText("Последний поиск").assertIsDisplayed()
        composeRule.onAllNodesWithText("Gunman")[0].assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Пуск").assertIsDisplayed()
        composeRule.onNodeWithText("Недавно прослушанные").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Закреплённые станции").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Вечерняя").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Недавно добавленные").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Закрыть приложение").assertIsDisplayed()
    }

    @Test
    fun homeOpensUnavailableStationWhenMissingSongsExist() {
        var opened = 0
        viewModel.replaceStateForTest(
            libraryState().copy(
                unavailableSongIds = setOf(night.id),
                stations = listOf(
                    Station(
                        id = 11,
                        name = MusicLibrary.UNAVAILABLE_STATION_NAME,
                        filter = SongFilter(unavailableOnly = true),
                        songIds = listOf(night.id),
                        isSystem = true,
                        systemKind = MusicLibrary.SYSTEM_STATION_UNAVAILABLE,
                    ),
                ),
            ),
        )
        setPhoneContent {
            HomeScreen(
                state = viewModel.state.value,
                settings = AppSettings(showUnavailableSongs = false),
                onRefreshPage = {},
                onOpenLast = {},
                onToggleLast = {},
                onPlayRecent = {},
                onOpenStation = {},
                onPlayAdded = { _, _ -> },
                onOpenUnavailable = { opened += 1 },
                onRequestPermission = {},
                onCloseApp = {},
            )
        }

        composeRule.onNodeWithText("Недоступные песни").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("1").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Открыть станцию «Недоступные песни»").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(1, opened)
    }

    @Test
    fun homeHidesUnavailableStationWhenStationsTabIsHidden() {
        viewModel.replaceStateForTest(
            libraryState().copy(unavailableSongIds = setOf(night.id)),
        )
        setPhoneContent {
            HomeScreen(
                state = viewModel.state.value,
                settings = AppSettings(hiddenTabs = setOf(HiddenTabs.STATIONS)),
                onRefreshPage = {},
                onOpenLast = {},
                onToggleLast = {},
                onPlayRecent = {},
                onOpenStation = {},
                onPlayAdded = { _, _ -> },
                onRequestPermission = {},
                onCloseApp = {},
            )
        }

        composeRule.onNodeWithText("Недоступные песни").assertDoesNotExist()
        composeRule.onNodeWithText("Открыть станцию «Недоступные песни»").assertDoesNotExist()
    }

    @Test
    fun homeScreenSplitsLibraryAndListenStats() {
        val week = ListenSummary(
            listenedMs = 60_000L,
            artists = listOf(NamedListenTotal("Ogan", 40_000L), NamedListenTotal("Nova", 20_000L)),
            tags = listOf(NamedListenTotal("вечер", 60_000L)),
        )
        val month = ListenSummary(
            listenedMs = 100_000L,
            artists = listOf(NamedListenTotal("Ogan", 70_000L), NamedListenTotal("Nova", 30_000L)),
            tags = listOf(NamedListenTotal("вечер", 100_000L)),
        )
        viewModel.replaceStateForTest(libraryState())
        setPhoneContent {
            HomeScreen(
                state = viewModel.state.value,
                settings = AppSettings(),
                weekStats = week,
                monthStats = month,
                onRefreshPage = {},
                onOpenLast = {},
                onToggleLast = {},
                onPlayRecent = {},
                onOpenStation = {},
                onPlayAdded = { _, _ -> },
                onRequestPermission = {},
                onCloseApp = {},
            )
        }

        composeRule.onNodeWithText("Библиотека").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("2 песен").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("4:10").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("своих тегов: 1").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Эта неделя").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Прослушано: 1:00").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Ogan · 0:40").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Nova · 0:20").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("вечер · 1:00").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Этот месяц").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Прослушано: 1:40").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Ogan · 1:10").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Nova · 0:30").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("вечер · 1:40").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun homeScreenShowsLibraryUpdateOnSeparateLines() {
        viewModel.replaceStateForTest(
            libraryState().copy(lastLibraryAdded = 2, lastLibraryRemoved = 1),
        )
        setPhoneContent {
            HomeScreen(
                state = viewModel.state.value,
                settings = AppSettings(),
                onRefreshPage = {},
                onOpenLast = {},
                onToggleLast = {},
                onPlayRecent = {},
                onOpenStation = {},
                onPlayAdded = { _, _ -> },
                onRequestPermission = {},
                onCloseApp = {},
            )
        }

        composeRule.onNodeWithText("Добавлено песен: 2").assertIsDisplayed()
        composeRule.onNodeWithText("Убрано песен: 1").assertIsDisplayed()
        composeRule.onNodeWithText("Добавлено песен: 2, убрано песен: 1").assertDoesNotExist()
    }

    @Test
    fun homeScreenHidesMonthStatsWhenTheyMatchTheWeek() {
        val same = ListenSummary(
            listenedMs = 60_000L,
            artists = listOf(NamedListenTotal("Ogan", 60_000L)),
            tags = emptyList(),
        )
        viewModel.replaceStateForTest(libraryState())
        setPhoneContent {
            HomeScreen(
                state = viewModel.state.value,
                settings = AppSettings(),
                weekStats = same,
                monthStats = same,
                onRefreshPage = {},
                onOpenLast = {},
                onToggleLast = {},
                onPlayRecent = {},
                onOpenStation = {},
                onPlayAdded = { _, _ -> },
                onRequestPermission = {},
                onCloseApp = {},
            )
        }

        composeRule.onNodeWithText("Эта неделя").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Этот месяц").assertDoesNotExist()
    }

    @Test
    fun homeLastSongOpensOnSongTapAndTogglesOnPlayButton() {
        var opened = 0
        var toggled = 0
        viewModel.replaceStateForTest(libraryState().copy(currentSong = gunman, isPlaying = false))
        setPhoneContent {
            HomeScreen(
                state = viewModel.state.value,
                settings = AppSettings(),
                onRefreshPage = {},
                onOpenLast = { opened += 1 },
                onToggleLast = { toggled += 1 },
                onPlayRecent = {},
                onOpenStation = {},
                onPlayAdded = { _, _ -> },
                onRequestPermission = {},
                onCloseApp = {},
            )
        }

        composeRule.onNodeWithContentDescription("Пуск").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertEquals(0, opened)
        assertEquals(1, toggled)

        composeRule.onAllNodesWithText("Gunman")[0].performClick()
        composeRule.waitForIdle()
        assertEquals(1, opened)
        assertEquals(1, toggled)
    }

    @Test
    fun homeLastSongShowsSoundCoverWhenEnabled() {
        val artwork = Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888)
        viewModel.replaceStateForTest(
            libraryState().copy(
                currentSong = gunman,
                artwork = artwork,
            ),
        )
        setPhoneContent {
            HomeScreen(
                state = viewModel.state.value,
                settings = AppSettings(generateSoundCover = true),
                onRefreshPage = {},
                onOpenLast = {},
                onToggleLast = {},
                onPlayRecent = {},
                onOpenStation = {},
                onPlayAdded = { _, _ -> },
                onRequestPermission = {},
                onCloseApp = {},
            )
        }

        composeRule.onNodeWithText("Последняя песня").assertIsDisplayed()
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithTag("home-last-song-sound-cover", useUnmergedTree = true)
                .fetchSemanticsNodes().isNotEmpty() ||
                composeRule.onAllNodesWithTag("home-last-song-cover", useUnmergedTree = true)
                    .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("home-last-song-cover-placeholder", useUnmergedTree = true)
            .assertDoesNotExist()
    }

    @Test
    fun homeLastSongKeepsPlaceholderWhenSoundCoverIsOff() {
        viewModel.replaceStateForTest(libraryState().copy(currentSong = gunman))
        setPhoneContent {
            HomeScreen(
                state = viewModel.state.value,
                settings = AppSettings(generateSoundCover = false),
                onRefreshPage = {},
                onOpenLast = {},
                onToggleLast = {},
                onPlayRecent = {},
                onOpenStation = {},
                onPlayAdded = { _, _ -> },
                onRequestPermission = {},
                onCloseApp = {},
            )
        }

        composeRule.onNodeWithTag("home-last-song-cover-placeholder", useUnmergedTree = true)
            .assertIsDisplayed()
        composeRule.onNodeWithTag("home-last-song-sound-cover", useUnmergedTree = true)
            .assertDoesNotExist()
    }

    @Test
    fun homeLastSongShowsPreviewSoundCoverWhenEnabled() {
        viewModel.replaceStateForTest(libraryState().copy(currentSong = gunman))
        setPhoneContent {
            HomeScreen(
                state = viewModel.state.value,
                settings = AppSettings(generateSoundCover = true),
                onRefreshPage = {},
                onOpenLast = {},
                onToggleLast = {},
                onPlayRecent = {},
                onOpenStation = {},
                onPlayAdded = { _, _ -> },
                onRequestPermission = {},
                onCloseApp = {},
            )
        }

        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithTag("home-last-song-sound-cover", useUnmergedTree = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("home-last-song-sound-cover", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("home-last-song-cover-placeholder", useUnmergedTree = true)
            .assertDoesNotExist()
    }

    @Test
    fun libraryFoldersDialogShowsPathAndSongCount() {
        setPhoneContent {
            SettingsScreen(
                settings = AppSettings(),
                scanning = false,
                appVersion = "0.29.1",
                onTheme = {},
                onShowTags = {},
                onShowDurationTags = {},
                onShowRating = {},
                onShowAlbum = {},
                onShowUnavailable = {},
                onSongGap = {},
                onTimerFade = {},
                onSongFade = {},
                onSongFadeIn = {},
                onCompact = {},
                onKeepScreen = {},
                onStopOnClose = {},
                onAssignCreatedTag = {},
                onScanOnStart = {},
                onSkipSilence = {},
                onNormalizeVolume = {},
                onGenerateSoundCover = {},
                onRecentQueueLimit = {},
                libraryFolders = listOf("Music", "Music/Rock"),
                libraryFolderSongCounts = mapOf(
                    "Music" to (0 to 2),
                    "Music/Rock" to (2 to 2),
                ),
                onToggleLibraryFolder = { _, _ -> },
                onRescan = {},
                onBackup = {},
                onShareBackup = {},
                onRestore = {},
                onMergeBackup = {},
                onOpenGuide = {},
                onOpenRepository = {},
                onOpenLatestRelease = {},
                onOpenChangelog = {},
            )
        }
        revealSettingsText("Папки библиотеки")
        composeRule.onNodeWithText("Папки библиотеки").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Music/Rock").assertIsDisplayed()
        composeRule.onNodeWithText("2 песен").assertIsDisplayed()
        composeRule.onNodeWithText("0 здесь · 2 с вложенными").assertIsDisplayed()
        composeRule.onNodeWithText("Music/Empty").assertDoesNotExist()
    }

    @Test
    fun setupLibraryTabShowsFolderSongCount() {
        val guide = com.pasa.musicplayer.data.AppDocs.guide(
            ApplicationProvider.getApplicationContext(),
        )
        setPhoneContent {
            SetupScreen(
                guideText = guide,
                settings = AppSettings(),
                scanning = false,
                libraryFolders = listOf("Music/Jazz"),
                libraryFolderSongCounts = mapOf("Music/Jazz" to (1 to 1)),
                onTheme = {},
                onShowTags = {},
                onShowDurationTags = {},
                onShowRating = {},
                onShowAlbum = {},
                onGuessArtist = {},
                onShowUnavailable = {},
                onSongGap = {},
                onSongFade = {},
                onSongFadeIn = {},
                onCrossfade = {},
                onCrossfadeMs = {},
                onCompact = {},
                onCoverSize = {},
                onKeepScreen = {},
                onStopOnClose = {},
                onScanOnStart = {},
                onSkipSilence = {},
                onNormalizeVolume = {},
                onGenerateSoundCover = {},
                onToggleLibraryFolder = { _, _ -> },
                onStartTabMode = {},
                onHomeSectionVisible = { _, _ -> },
                onMarqueeEnabled = {},
                onMarqueeSpeed = {},
                onListFontSize = {},
                onShowSongPath = {},
                onShowAlbumOther = {},
                onShowMiniCover = {},
                onPauseWired = {},
                onPauseBluetooth = {},
                onResumeReconnect = {},
                onMiniHighlight = {},
                onMiniPreviousRestart = {},
                onPlayerPreviousRestart = {},
                onMinLibraryDuration = {},
                onShowOriginalTitles = {},
                onAudioFocusMode = {},
                onShowMiniRemaining = {},
                onShowMiniNext = {},
                onVolumeKeysSkip = {},
                onHomeIdleMinutes = {},
                onTabVisible = { _, _ -> },
                onShowListRemaining = {},
                onShowSongDetails = {},
                onHapticFeedback = {},
                onShowSoundCoverInMini = {},
                onPauseOnBackground = {},
                onShowRemainingTime = {},
                onClose = {},
            )
        }
        composeRule.onNodeWithTag("setup-tab-library").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Папки библиотеки").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Music/Jazz").assertIsDisplayed()
        composeRule.onNodeWithText("1 песен").assertIsDisplayed()
        composeRule.onNodeWithText("Music/Empty").assertDoesNotExist()
    }

    @Test
    fun settingsScreenShowsFadeOptions() {
        setPhoneContent {
            SettingsScreen(
                settings = AppSettings(),
                scanning = false,
                appVersion = "0.16.2",
                onTheme = {},
                onShowTags = {},
                onShowDurationTags = {},
                onShowRating = {},
                onShowAlbum = {},
                onShowUnavailable = {},
                onSongGap = {},
                onTimerFade = {},
                onSongFade = {},
                onSongFadeIn = {},
                onCompact = {},
                onKeepScreen = {},
                onStopOnClose = {},
                onAssignCreatedTag = {},
                onScanOnStart = {},
                onSkipSilence = {},
                onNormalizeVolume = {},
                onGenerateSoundCover = {},
                onRecentQueueLimit = {},
                libraryFolders = emptyList(),
                onToggleLibraryFolder = { _, _ -> },
                onRescan = {},
                onBackup = {},
                onShareBackup = {},
                onRestore = {},
                onMergeBackup = {},
                onOpenGuide = {},
                onOpenRepository = {},
                onOpenLatestRelease = {},
                onOpenChangelog = {},
            )
        }

        revealSettingsText("Профиль настроек")
        composeRule.onNodeWithText("Профиль настроек").assertIsDisplayed()
        revealSettingsText("Базовый")
        composeRule.onNodeWithText("Базовый").assertIsDisplayed()
        revealSettingsText("Время понижения громкости песни перед сигналом таймера")
        composeRule.onNodeWithText("Время понижения громкости песни перед сигналом таймера")
            .performScrollTo()
            .assertIsDisplayed()
        revealSettingsText("Время понижения громкости перед окончанием песни")
        composeRule.onNodeWithText("Время понижения громкости перед окончанием песни")
            .performScrollTo()
            .assertIsDisplayed()
        revealSettingsText("Создано тегов: 0")
        composeRule.onNodeWithText("Создано тегов: 0").performScrollTo().assertIsDisplayed()
        revealSettingsText("Назначено тегов: 0")
        composeRule.onNodeWithText("Назначено тегов: 0").performScrollTo().assertIsDisplayed()
        revealSettingsText("Снято тегов: 0")
        composeRule.onNodeWithText("Снято тегов: 0").performScrollTo().assertIsDisplayed()
        revealSettingsText("Создано очередей: 0")
        composeRule.onNodeWithText("Создано очередей: 0").performScrollTo().assertIsDisplayed()
        revealSettingsText("Создано станций: 0")
        composeRule.onNodeWithText("Создано станций: 0").performScrollTo().assertIsDisplayed()
        revealSettingsText("Время повышения громкости в начале песни")
        composeRule.onNodeWithText("Время повышения громкости в начале песни")
            .performScrollTo()
            .assertIsDisplayed()
        revealSettingsText("Показывать альбом")
        composeRule.onNodeWithText("Показывать альбом").performScrollTo().assertIsDisplayed()
        revealSettingsText("Эквалайзер")
        composeRule.onNodeWithText("Эквалайзер").performScrollTo().assertIsDisplayed()
        revealSettingsText("Угадывать исполнителя по названию трека")
        composeRule.onNodeWithText("Угадывать исполнителя по названию трека").performScrollTo().assertIsDisplayed()
        revealSettingsText("Вкладка после запуска")
        composeRule.onNodeWithText("Вкладка после запуска").performScrollTo().assertIsDisplayed()
        revealSettingsText("Блоки вкладки «Главное»")
        composeRule.onNodeWithText("Блоки вкладки «Главное»").performScrollTo().assertIsDisplayed()
        revealSettingsText("Прокручивать длинный текст")
        composeRule.onNodeWithText("Прокручивать длинный текст").performScrollTo().assertIsDisplayed()
        revealSettingsText("Размер шрифта списков")
        composeRule.onNodeWithText("Размер шрифта списков").performScrollTo().assertIsDisplayed()
        revealSettingsText("Показывать путь к файлу")
        composeRule.onNodeWithText("Показывать путь к файлу").performScrollTo().assertIsDisplayed()
        revealSettingsText("Не гасить экран")
        composeRule.onNodeWithText("Не гасить экран").performScrollTo().assertIsDisplayed()
        revealSettingsText("Отключено")
        composeRule.onNodeWithText("Отключено").performScrollTo().assertIsDisplayed()
        revealSettingsText("Обложка в мини-плеере")
        composeRule.onNodeWithText("Обложка в мини-плеере").performScrollTo().assertIsDisplayed()
        revealSettingsText("Узор по звучанию можно включить", substring = true)
        composeRule.onNodeWithText("Узор по звучанию можно включить", substring = true).performScrollTo().assertIsDisplayed()
        revealSettingsText("Узор по звучанию в мини-плеере")
        composeRule.onNodeWithText("Узор по звучанию в мини-плеере").performScrollTo().assertIsDisplayed().assertIsNotEnabled()
        revealSettingsText("Пауза при отключении Bluetooth")
        composeRule.onNodeWithText("Пауза при отключении Bluetooth").performScrollTo().assertIsDisplayed()
        revealSettingsText("Предыдущая в мини-плеере")
        composeRule.onNodeWithText("Предыдущая в мини-плеере").performScrollTo().assertIsDisplayed()
        revealSettingsText("Если текущая песня играет дольше выбранного времени", substring = true)
        composeRule.onAllNodesWithText("Если текущая песня играет дольше выбранного времени", substring = true)
            .assertCountEquals(2)
        revealSettingsText("Если текущая песня играет дольше выбранного времени", substring = true)
        composeRule.onAllNodesWithText("Если текущая песня играет дольше выбранного времени", substring = true)[0]
            .performScrollTo()
            .assertIsDisplayed()
        revealSettingsText("Если текущая песня играет дольше выбранного времени", substring = true)
        composeRule.onAllNodesWithText("Если текущая песня играет дольше выбранного времени", substring = true)[1]
            .performScrollTo()
            .assertIsDisplayed()
        revealSettingsText("Сбросить статистику прослушивания")
        composeRule.onNodeWithText("Сбросить статистику прослушивания").performScrollTo().assertIsDisplayed()
        revealSettingsText("Размер обложек в списках")
        composeRule.onNodeWithText("Размер обложек в списках").performScrollTo().assertIsDisplayed()
        revealSettingsText("Компактный список")
        composeRule.onNodeWithText("Компактный список").performScrollTo().assertIsDisplayed()
        revealSettingsText("За неделю")
        composeRule.onNodeWithText("За неделю").performScrollTo().assertIsDisplayed()
        revealSettingsText("За месяц")
        composeRule.onNodeWithText("За месяц").performScrollTo().assertIsDisplayed()
        revealSettingsText("Сводить песни")
        composeRule.onNodeWithText("Сводить песни").performScrollTo().assertIsDisplayed()
        revealSettingsText("Время сведения песен")
        composeRule.onNodeWithText("Время сведения песен").performScrollTo().assertIsDisplayed()
        revealSettingsText("Обложка по звучанию")
        composeRule.onNodeWithText("Обложка по звучанию").performScrollTo().assertIsDisplayed()
        revealSettingsText("Поделиться базой")
        composeRule.onNodeWithText("Поделиться базой").performScrollTo().assertIsDisplayed()
        revealSettingsText("Напоминать сохранить копию базы")
        composeRule.onNodeWithText("Напоминать сохранить копию базы").performScrollTo().assertIsDisplayed()
        revealSettingsText("После каждых 5 новых тегов")
        composeRule.onNodeWithText("После каждых 5 новых тегов").performScrollTo().assertIsDisplayed()
        revealSettingsText("После каждых 25 назначений")
        composeRule.onNodeWithText("После каждых 25 назначений").performScrollTo().assertIsDisplayed()
        revealSettingsText("После каждых 5 удалённых очередей")
        composeRule.onNodeWithText("После каждых 5 удалённых очередей").performScrollTo().assertIsDisplayed()
        revealSettingsText("Объединить копию базы")
        composeRule.onNodeWithText("Объединить копию базы").performScrollTo().assertIsDisplayed()
        revealSettingsText("Восстановить настройки из копии")
        composeRule.onNodeWithText("Восстановить настройки из копии").performScrollTo().assertIsDisplayed()
        revealSettingsText("Сбросить базу")
        composeRule.onNodeWithText("Сбросить базу").performScrollTo().assertIsDisplayed()
        revealSettingsText("Сбросить настройки")
        composeRule.onNodeWithText("Сбросить настройки").performScrollTo().assertIsDisplayed()
        revealSettingsText("Минимальная длительность")
        composeRule.onNodeWithText("Минимальная длительность").performScrollTo().assertIsDisplayed()
        revealSettingsText("Показывать исходное название")
        composeRule.onNodeWithText("Показывать исходное название").performScrollTo().assertIsDisplayed()
        revealSettingsText("Чужой звук")
        composeRule.onNodeWithText("Чужой звук").performScrollTo().assertIsDisplayed()
        revealSettingsText("Остаток песни в мини-плеере")
        composeRule.onNodeWithText("Остаток песни в мини-плеере").performScrollTo().assertIsDisplayed()
        revealSettingsText("Следующая песня в мини-плеере")
        composeRule.onNodeWithText("Следующая песня в мини-плеере").performScrollTo().assertIsDisplayed()
        revealSettingsText("Строки сведений в мини-плеере")
        composeRule.onNodeWithText("Строки сведений в мини-плеере").performScrollTo().assertIsDisplayed()
        revealSettingsText("Время до вкладки «Главное»")
        composeRule.onNodeWithText("Время до вкладки «Главное»").performScrollTo().assertIsDisplayed()
        revealSettingsText("Прокручивать нижние вкладки по кругу")
        composeRule.onNodeWithText("Прокручивать нижние вкладки по кругу").performScrollTo().assertIsDisplayed()
        revealSettingsText("Какие нижние вкладки показывать")
        composeRule.onNodeWithText("Какие нижние вкладки показывать").performScrollTo().assertIsDisplayed()
        revealSettingsText("Короткая вибрация")
        composeRule.onNodeWithText("Короткая вибрация").performScrollTo().assertIsDisplayed()
        revealSettingsText("Пауза при сворачивании приложения")
        composeRule.onNodeWithText("Пауза при сворачивании приложения").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Громкость сигнала таймера").assertDoesNotExist()
        revealSettingsText("Показать вступительное сообщение")
        composeRule.onNodeWithText("Показать вступительное сообщение").performScrollTo().assertIsDisplayed()
        revealSettingsText("Версия 0.16.2")
        composeRule.onNodeWithText("Версия 0.16.2").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun settingsJumpButtonsMoveThePage() {
        setPhoneContent {
            SettingsScreen(
                settings = AppSettings(),
                scanning = false,
                appVersion = "0.16.2",
                onTheme = {},
                onShowTags = {},
                onShowDurationTags = {},
                onShowRating = {},
                onShowAlbum = {},
                onShowUnavailable = {},
                onSongGap = {},
                onTimerFade = {},
                onSongFade = {},
                onSongFadeIn = {},
                onCompact = {},
                onKeepScreen = {},
                onStopOnClose = {},
                onAssignCreatedTag = {},
                onScanOnStart = {},
                onSkipSilence = {},
                onNormalizeVolume = {},
                onGenerateSoundCover = {},
                onRecentQueueLimit = {},
                libraryFolders = emptyList(),
                onToggleLibraryFolder = { _, _ -> },
                onRescan = {},
                onBackup = {},
                onShareBackup = {},
                onRestore = {},
                onMergeBackup = {},
                onOpenGuide = {},
                onOpenRepository = {},
                onOpenLatestRelease = {},
                onOpenChangelog = {},
            )
        }

        revealSettingsText("Профиль настроек")
        composeRule.onNodeWithText("Профиль настроек").assertIsDisplayed()
        composeRule.onNodeWithText("Наверх").assertDoesNotExist()
        composeRule.onNodeWithText("Вниз").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Наверх").assertDoesNotExist()
        val settingsDown = composeRule.onNodeWithTag("jump-page-down").assertIsDisplayed()
        val settingsRoot = composeRule.onRoot().getBoundsInRoot()
        val settingsDownBounds = settingsDown.getBoundsInRoot()
        assertTrue("settings down arrow should stay on the left", settingsDownBounds.left < settingsRoot.width * 0.2f)
        settingsDown.performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Версия 0.16.2").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Вниз").assertDoesNotExist()
        composeRule.onNodeWithTag("jump-page-up").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Профиль настроек").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Наверх").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Вниз").assertIsDisplayed()
    }

    @Test
    fun setupJumpButtonsMoveThePage() {
        val guide = com.pasa.musicplayer.data.AppDocs.guide(
            ApplicationProvider.getApplicationContext(),
        )
        setPhoneContent {
            SetupScreen(
                guideText = guide,
                settings = AppSettings(),
                scanning = false,
                libraryFolders = emptyList(),
                onTheme = {},
                onShowTags = {},
                onShowDurationTags = {},
                onShowRating = {},
                onShowAlbum = {},
                onGuessArtist = {},
                onShowUnavailable = {},
                onSongGap = {},
                onSongFade = {},
                onSongFadeIn = {},
                onCrossfade = {},
                onCrossfadeMs = {},
                onCompact = {},
                onCoverSize = {},
                onKeepScreen = {},
                onStopOnClose = {},
                onScanOnStart = {},
                onSkipSilence = {},
                onNormalizeVolume = {},
                onGenerateSoundCover = {},
                onToggleLibraryFolder = { _, _ -> },
                onStartTabMode = {},
                onHomeSectionVisible = { _, _ -> },
                onMarqueeEnabled = {},
                onMarqueeSpeed = {},
                onListFontSize = {},
                onShowSongPath = {},
                onShowAlbumOther = {},
                onShowMiniCover = {},
                onPauseWired = {},
                onPauseBluetooth = {},
                onResumeReconnect = {},
                onMiniHighlight = {},
                onMiniPreviousRestart = {},
                onPlayerPreviousRestart = {},
                onMinLibraryDuration = {},
                onShowOriginalTitles = {},
                onAudioFocusMode = {},
                onShowMiniRemaining = {},
                onShowMiniNext = {},
                onVolumeKeysSkip = {},
                onHomeIdleMinutes = {},
                onTabVisible = { _, _ -> },
                onShowListRemaining = {},
                onShowSongDetails = {},
                onHapticFeedback = {},
                onShowSoundCoverInMini = {},
                onPauseOnBackground = {},
                onShowRemainingTime = {},
                onClose = {},
            )
        }

        revealSettingsText("Как пользоваться Pasa Music Player")
        composeRule.onNodeWithText("Как пользоваться Pasa Music Player").assertIsDisplayed()
        composeRule.onNodeWithText("Наверх").assertDoesNotExist()
        composeRule.onNodeWithText("Вниз").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Наверх").assertDoesNotExist()
        val setupDown = composeRule.onNodeWithTag("jump-page-down").assertIsDisplayed()
        val setupRoot = composeRule.onRoot().getBoundsInRoot()
        val setupDownBounds = setupDown.getBoundsInRoot()
        assertTrue("setup down arrow should stay on the left", setupDownBounds.left < setupRoot.width * 0.2f)
        setupDown.performClick()
        composeRule.waitForIdle()
        revealSettingsText("Показать вступительное сообщение", substring = true)
        composeRule.onNodeWithText("Показать вступительное сообщение", substring = true).assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Вниз").assertDoesNotExist()
        composeRule.onNodeWithTag("jump-page-up").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        revealSettingsText("Как пользоваться Pasa Music Player")
        composeRule.onNodeWithText("Как пользоваться Pasa Music Player").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Наверх").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Вниз").assertIsDisplayed()
    }

    @Test
    fun settingsShowPerformanceImpactOnlyForImpactingOptions() {
        setPhoneContent {
            SettingsScreen(
                settings = AppSettings(),
                scanning = false,
                appVersion = "0.16.2",
                onTheme = {},
                onShowTags = {},
                onShowDurationTags = {},
                onShowRating = {},
                onShowAlbum = {},
                onShowUnavailable = {},
                onSongGap = {},
                onTimerFade = {},
                onSongFade = {},
                onSongFadeIn = {},
                onCompact = {},
                onKeepScreen = {},
                onStopOnClose = {},
                onAssignCreatedTag = {},
                onScanOnStart = {},
                onSkipSilence = {},
                onNormalizeVolume = {},
                onGenerateSoundCover = {},
                onRecentQueueLimit = {},
                libraryFolders = emptyList(),
                onToggleLibraryFolder = { _, _ -> },
                onRescan = {},
                onBackup = {},
                onShareBackup = {},
                onRestore = {},
                onMergeBackup = {},
                onOpenGuide = {},
                onOpenRepository = {},
                onOpenLatestRelease = {},
                onOpenChangelog = {},
            )
        }

        revealSettingsTag("settings-performance-Обложка по звучанию")
        composeRule.onNodeWithTag("settings-performance-Обложка по звучанию", useUnmergedTree = true)
            .performScrollTo()
            .assertIsDisplayed()
            .assertTextEquals("Влияние на производительность: высокое")
        revealSettingsTag("settings-performance-Размер обложек в списках")
        composeRule.onNodeWithTag("settings-performance-Размер обложек в списках", useUnmergedTree = true)
            .performScrollTo()
            .assertIsDisplayed()
            .assertTextEquals("Влияние на производительность: высокое")
        revealSettingsTag("settings-performance-Сканировать при запуске")
        composeRule.onNodeWithTag("settings-performance-Сканировать при запуске", useUnmergedTree = true)
            .performScrollTo()
            .assertIsDisplayed()
            .assertTextEquals("Влияние на производительность: высокое")
        revealSettingsTag("settings-performance-Прокручивать длинный текст")
        composeRule.onNodeWithTag("settings-performance-Прокручивать длинный текст", useUnmergedTree = true)
            .performScrollTo()
            .assertIsDisplayed()
            .assertTextEquals("Влияние на производительность: умеренное")
        revealSettingsTag("settings-performance-Теги в списках песен")
        composeRule.onNodeWithTag("settings-performance-Теги в списках песен", useUnmergedTree = true)
            .performScrollTo()
            .assertIsDisplayed()
            .assertTextEquals("Влияние на производительность: слабое")
        revealSettingsTag("settings-performance-Показывать альбом")
        composeRule.onNodeWithTag("settings-performance-Показывать альбом", useUnmergedTree = true)
            .performScrollTo()
            .assertIsDisplayed()
            .assertTextEquals("Влияние на производительность: минимальное")
        revealSettingsTag("settings-performance-Минимальная длительность")
        composeRule.onNodeWithTag("settings-performance-Минимальная длительность", useUnmergedTree = true)
            .performScrollTo()
            .assertIsDisplayed()
        revealSettingsTag("settings-performance-Папки библиотеки")
        composeRule.onNodeWithTag("settings-performance-Папки библиотеки", useUnmergedTree = true)
            .performScrollTo()
            .assertIsDisplayed()
        revealSettingsText("Тема")
        composeRule.onNodeWithText("Тема").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("settings-performance-Тема", useUnmergedTree = true).assertDoesNotExist()
        revealSettingsText("Короткая вибрация")
        composeRule.onNodeWithText("Короткая вибрация").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("settings-performance-Короткая вибрация", useUnmergedTree = true).assertDoesNotExist()
        revealSettingsText("Пауза между песнями")
        composeRule.onNodeWithText("Пауза между песнями").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("settings-performance-Пауза между песнями", useUnmergedTree = true).assertDoesNotExist()
        revealSettingsText("Чужой звук")
        composeRule.onNodeWithText("Чужой звук").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("settings-performance-Чужой звук", useUnmergedTree = true).assertDoesNotExist()
        revealSettingsText("Напоминать сохранить копию базы")
        composeRule.onNodeWithText("Напоминать сохранить копию базы").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("settings-performance-Напоминать сохранить копию базы", useUnmergedTree = true)
            .assertDoesNotExist()
    }

    @Test
    fun soundPatternInMiniPlayerIsNestedUnderTheCover() {
        var settings by mutableStateOf(AppSettings(generateSoundCover = true))
        setPhoneContent {
            SettingsScreen(
                settings = settings,
                scanning = false,
                appVersion = "0.16.2",
                onTheme = {},
                onShowTags = {},
                onShowDurationTags = {},
                onShowRating = {},
                onShowAlbum = {},
                onShowUnavailable = {},
                onSongGap = {},
                onTimerFade = {},
                onSongFade = {},
                onSongFadeIn = {},
                onCompact = {},
                onKeepScreen = {},
                onStopOnClose = {},
                onAssignCreatedTag = {},
                onScanOnStart = {},
                onSkipSilence = {},
                onNormalizeVolume = {},
                onGenerateSoundCover = {},
                onRecentQueueLimit = {},
                libraryFolders = emptyList(),
                onToggleLibraryFolder = { _, _ -> },
                onRescan = {},
                onBackup = {},
                onShareBackup = {},
                onRestore = {},
                onMergeBackup = {},
                onOpenGuide = {},
                onOpenRepository = {},
                onOpenLatestRelease = {},
                onOpenChangelog = {},
            )
        }
        revealSettingsText("Обложка в мини-плеере")
        composeRule.onNodeWithText("Обложка в мини-плеере").performScrollTo().assertIsDisplayed()
        revealSettingsText("Узор по звучанию в мини-плеере")
        composeRule.onNodeWithText("Узор по звучанию в мини-плеере").performScrollTo()
            .assertIsDisplayed()
            .assertIsEnabled()
        val coverBounds = composeRule.onNodeWithText(
            "Обложка в мини-плеере",
            useUnmergedTree = true,
        ).getBoundsInRoot()
        val patternBounds = composeRule.onNodeWithText(
            "Узор по звучанию в мини-плеере",
            useUnmergedTree = true,
        ).getBoundsInRoot()
        assertTrue(patternBounds.top >= coverBounds.bottom - 2.dp)
        assertTrue(patternBounds.left > coverBounds.left)

        settings = AppSettings(generateSoundCover = false, showSoundCoverInMiniPlayer = true)
        composeRule.waitForIdle()
        revealSettingsText("Узор по звучанию в мини-плеере")
        composeRule.onNodeWithText("Узор по звучанию в мини-плеере").performScrollTo().assertIsNotEnabled()
        revealSettingsText("Недоступно, потому что выключена «Обложка по звучанию».")
        composeRule.onNodeWithText("Недоступно, потому что выключена «Обложка по звучанию».")
            .performScrollTo()
            .assertIsDisplayed()
        val descriptionBounds = composeRule.onNodeWithText(
            "Если у песни нет своей картинки, показывать узор по звучанию",
            useUnmergedTree = true,
        ).getBoundsInRoot()
        val reasonBounds = composeRule.onNodeWithText(
            "Недоступно, потому что выключена «Обложка по звучанию».",
            useUnmergedTree = true,
        ).getBoundsInRoot()
        val performanceBounds = composeRule.onNodeWithTag(
            "settings-performance-Узор по звучанию в мини-плеере",
            useUnmergedTree = true,
        ).getBoundsInRoot()
        assertTrue(reasonBounds.top >= descriptionBounds.bottom - 1.dp)
        assertTrue(performanceBounds.top >= reasonBounds.bottom - 1.dp)
    }

    @Test
    fun crossfadeTimeIsNestedUnderCrossfadeAndExplained() {
        var settings by mutableStateOf(AppSettings())
        setPhoneContent {
            SettingsScreen(
                settings = settings,
                scanning = false,
                appVersion = "0.16.2",
                onTheme = {},
                onShowTags = {},
                onShowDurationTags = {},
                onShowRating = {},
                onShowAlbum = {},
                onShowUnavailable = {},
                onSongGap = {},
                onTimerFade = {},
                onSongFade = {},
                onSongFadeIn = {},
                onCompact = {},
                onKeepScreen = {},
                onStopOnClose = {},
                onAssignCreatedTag = {},
                onScanOnStart = {},
                onSkipSilence = {},
                onNormalizeVolume = {},
                onGenerateSoundCover = {},
                onRecentQueueLimit = {},
                libraryFolders = emptyList(),
                onToggleLibraryFolder = { _, _ -> },
                onRescan = {},
                onBackup = {},
                onShareBackup = {},
                onRestore = {},
                onMergeBackup = {},
                onOpenGuide = {},
                onOpenRepository = {},
                onOpenLatestRelease = {},
                onOpenChangelog = {},
            )
        }
        revealSettingsText("Сводить песни")
        composeRule.onNodeWithText("Сводить песни").performScrollTo().assertIsDisplayed()
        revealSettingsText("Время сведения песен")
        composeRule.onNodeWithText("Время сведения песен").performScrollTo()
            .assertIsDisplayed()
            .assertIsNotEnabled()
        revealSettingsText("Сколько секунд конец текущей песни плавно переходит в начало следующей")
        composeRule.onNodeWithText("Сколько секунд конец текущей песни плавно переходит в начало следующей")
            .performScrollTo()
            .assertIsDisplayed()
        revealSettingsText("Недоступно, потому что выключено «Сводить песни».")
        composeRule.onNodeWithText("Недоступно, потому что выключено «Сводить песни».")
            .performScrollTo()
            .assertIsDisplayed()
        val crossfadeDescriptionBounds = composeRule.onNodeWithText(
            "Сколько секунд конец текущей песни плавно переходит в начало следующей",
            useUnmergedTree = true,
        ).getBoundsInRoot()
        val crossfadeReasonBounds = composeRule.onNodeWithText(
            "Недоступно, потому что выключено «Сводить песни».",
            useUnmergedTree = true,
        ).getBoundsInRoot()
        val crossfadePerformanceBounds = composeRule.onNodeWithTag(
            "settings-performance-Время сведения песен",
            useUnmergedTree = true,
        ).getBoundsInRoot()
        assertTrue(crossfadeReasonBounds.top >= crossfadeDescriptionBounds.bottom - 1.dp)
        assertTrue(crossfadePerformanceBounds.top >= crossfadeReasonBounds.bottom - 1.dp)
        val parentBounds = composeRule.onNodeWithText("Сводить песни", useUnmergedTree = true).getBoundsInRoot()
        val childBounds = composeRule.onNodeWithText("Время сведения песен", useUnmergedTree = true).getBoundsInRoot()
        assertTrue(childBounds.top >= parentBounds.bottom - 2.dp)
        assertTrue(childBounds.left > parentBounds.left)

        settings = AppSettings(crossfadeEnabled = true)
        composeRule.waitForIdle()
        revealSettingsText("Время сведения песен")
        composeRule.onNodeWithText("Время сведения песен").performScrollTo().assertIsEnabled()
        revealSettingsText("Недоступно, потому что выключено «Сводить песни».")
        composeRule.onNodeWithText("Недоступно, потому что выключено «Сводить песни».")
            .assertDoesNotExist()
    }

    @Test
    fun marqueeSpeedIsNestedAndExplainsWhenUnavailable() {
        var settings by mutableStateOf(AppSettings(marqueeEnabled = false))
        setPhoneContent {
            SettingsScreen(
                settings = settings,
                scanning = false,
                appVersion = "0.16.2",
                onTheme = {},
                onShowTags = {},
                onShowDurationTags = {},
                onShowRating = {},
                onShowAlbum = {},
                onShowUnavailable = {},
                onSongGap = {},
                onTimerFade = {},
                onSongFade = {},
                onSongFadeIn = {},
                onCompact = {},
                onKeepScreen = {},
                onStopOnClose = {},
                onAssignCreatedTag = {},
                onScanOnStart = {},
                onSkipSilence = {},
                onNormalizeVolume = {},
                onGenerateSoundCover = {},
                onRecentQueueLimit = {},
                libraryFolders = emptyList(),
                onToggleLibraryFolder = { _, _ -> },
                onRescan = {},
                onBackup = {},
                onShareBackup = {},
                onRestore = {},
                onMergeBackup = {},
                onOpenGuide = {},
                onOpenRepository = {},
                onOpenLatestRelease = {},
                onOpenChangelog = {},
            )
        }
        revealSettingsText("Прокручивать длинный текст")
        composeRule.onNodeWithText("Прокручивать длинный текст").performScrollTo().assertIsDisplayed()
        revealSettingsText("Скорость прокрутки текста")
        composeRule.onNodeWithText("Скорость прокрутки текста").performScrollTo()
            .assertIsDisplayed()
            .assertIsNotEnabled()
        revealSettingsText("Недоступно, потому что выключена «Прокручивать длинный текст».")
        composeRule.onNodeWithText("Недоступно, потому что выключена «Прокручивать длинный текст».")
            .performScrollTo()
            .assertIsDisplayed()
        val parentBounds = composeRule.onNodeWithText(
            "Прокручивать длинный текст",
            useUnmergedTree = true,
        ).getBoundsInRoot()
        val childBounds = composeRule.onNodeWithText(
            "Скорость прокрутки текста",
            useUnmergedTree = true,
        ).getBoundsInRoot()
        assertTrue(childBounds.top >= parentBounds.bottom - 2.dp)
        assertTrue(childBounds.left > parentBounds.left)

        settings = AppSettings(marqueeEnabled = true)
        composeRule.waitForIdle()
        revealSettingsText("Скорость прокрутки текста")
        composeRule.onNodeWithText("Скорость прокрутки текста").performScrollTo().assertIsEnabled()
    }

    @Test
    fun settingsResetAsksForConfirmation() {
        var reset = 0
        setPhoneContent {
            SettingsScreen(
                settings = AppSettings(),
                scanning = false,
                appVersion = "0.16.2",
                onTheme = {},
                onShowTags = {},
                onShowDurationTags = {},
                onShowRating = {},
                onShowAlbum = {},
                onShowUnavailable = {},
                onSongGap = {},
                onTimerFade = {},
                onSongFade = {},
                onSongFadeIn = {},
                onCompact = {},
                onKeepScreen = {},
                onStopOnClose = {},
                onAssignCreatedTag = {},
                onScanOnStart = {},
                onSkipSilence = {},
                onNormalizeVolume = {},
                onGenerateSoundCover = {},
                onRecentQueueLimit = {},
                libraryFolders = emptyList(),
                onToggleLibraryFolder = { _, _ -> },
                onRescan = {},
                onBackup = {},
                onShareBackup = {},
                onRestore = {},
                onMergeBackup = {},
                onResetSettings = { reset += 1 },
                onOpenGuide = {},
                onOpenRepository = {},
                onOpenLatestRelease = {},
                onOpenChangelog = {},
            )
        }

        revealSettingsText("Сбросить настройки")
        composeRule.onNodeWithText("Сбросить настройки").performScrollTo().performClick()
        composeRule.waitForIdle()
        revealSettingsText("Сбросить настройки?")
        composeRule.onNodeWithText("Сбросить настройки?").assertIsDisplayed()
        revealSettingsText("Отмена")
        composeRule.onNodeWithText("Отмена").performClick()
        composeRule.waitForIdle()
        assertEquals(0, reset)

        revealSettingsText("Сбросить настройки")
        composeRule.onNodeWithText("Сбросить настройки").performScrollTo().performClick()
        composeRule.waitForIdle()
        revealSettingsText("Сбросить")
        composeRule.onNodeWithText("Сбросить").performClick()
        composeRule.waitForIdle()
        assertEquals(1, reset)
    }

    @Test
    fun settingsSearchFindsProfileAndKeepsChosenProfileVisible() {
        setPhoneContent {
            SettingsScreen(
                settings = AppSettings(settingsProfileId = "minimal"),
                scanning = false,
                appVersion = "0.16.2",
                onTheme = {},
                onShowTags = {},
                onShowDurationTags = {},
                onShowRating = {},
                onShowAlbum = {},
                onShowUnavailable = {},
                onSongGap = {},
                onTimerFade = {},
                onSongFade = {},
                onSongFadeIn = {},
                onCompact = {},
                onKeepScreen = {},
                onStopOnClose = {},
                onAssignCreatedTag = {},
                onScanOnStart = {},
                onSkipSilence = {},
                onNormalizeVolume = {},
                onGenerateSoundCover = {},
                onRecentQueueLimit = {},
                libraryFolders = emptyList(),
                onToggleLibraryFolder = { _, _ -> },
                onRescan = {},
                onBackup = {},
                onShareBackup = {},
                onRestore = {},
                onMergeBackup = {},
                onOpenGuide = {},
                onOpenRepository = {},
                onOpenLatestRelease = {},
                onOpenChangelog = {},
            )
        }

        revealSettingsText("Профиль настроек")
        composeRule.onNodeWithText("Профиль настроек").assertIsDisplayed()
        revealSettingsText("Минимальный")
        composeRule.onNodeWithText("Минимальный").assertIsDisplayed()
        revealSettingsText("Поиск по настройкам")
        composeRule.onNodeWithText("Поиск по настройкам").performTextReplacement("Профиль")
        composeRule.waitForIdle()
        revealSettingsText("Профиль настроек")
        composeRule.onNodeWithText("Профиль настроек").assertIsDisplayed()
        composeRule.onNodeWithText("Тема").assertDoesNotExist()
        revealSettingsText("Профиль настроек")
        composeRule.onNodeWithText("Профиль настроек").performClick()
        composeRule.waitForIdle()
        revealSettingsText("Экономный")
        composeRule.onNodeWithText("Экономный").performScrollTo().assertIsDisplayed()
        revealSettingsText("Подробный")
        composeRule.onNodeWithText("Подробный").performScrollTo().assertIsDisplayed()
        revealSettingsText("Прослушивание")
        composeRule.onNodeWithText("Прослушивание").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun settingsShowProfileDefaultMarkAndExplainIt() {
        setPhoneContent {
            SettingsScreen(
                settings = SettingsProfiles.resolve(
                    stored = AppSettings(),
                    profileId = SettingsProfiles.MINIMAL,
                    overrides = emptySet(),
                ),
                scanning = false,
                appVersion = "0.16.2",
                onTheme = {},
                onShowTags = {},
                onShowDurationTags = {},
                onShowRating = {},
                onShowAlbum = {},
                onShowUnavailable = {},
                onSongGap = {},
                onTimerFade = {},
                onSongFade = {},
                onSongFadeIn = {},
                onCompact = {},
                onKeepScreen = {},
                onStopOnClose = {},
                onAssignCreatedTag = {},
                onScanOnStart = {},
                onSkipSilence = {},
                onNormalizeVolume = {},
                onGenerateSoundCover = {},
                onRecentQueueLimit = {},
                libraryFolders = emptyList(),
                onToggleLibraryFolder = { _, _ -> },
                onRescan = {},
                onBackup = {},
                onShareBackup = {},
                onRestore = {},
                onMergeBackup = {},
                onOpenGuide = {},
                onOpenRepository = {},
                onOpenLatestRelease = {},
                onOpenChangelog = {},
            )
        }

        revealSettingsText("Компактный список")
        composeRule.onNodeWithText("Компактный список").performScrollTo().assertIsDisplayed()
        revealSettingsTag("settings-origin-Компактный список")
        composeRule.onNodeWithTag("settings-origin-Компактный список", useUnmergedTree = true)
            .assertIsDisplayed()
            .assertTextEquals(SettingsOrigin.PROFILE_MARK)
        revealSettingsText("Тема")
        composeRule.onNodeWithText("Тема").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("settings-origin-Тема", useUnmergedTree = true).assertDoesNotExist()
        revealSettingsText("Компактный список")
        composeRule.onNodeWithText("Компактный список").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("settings-origin-Компактный список", useUnmergedTree = true)
            .assertIsDisplayed()
            .performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Это значение по умолчанию из профиля «Минимальный».").assertIsDisplayed()
        revealSettingsText("Понятно")
        composeRule.onNodeWithText("Понятно").performClick()
        composeRule.waitForIdle()
        revealSettingsText("Компактный список")
        composeRule.onNodeWithText("Компактный список").assertIsDisplayed()
    }

    @Test
    fun settingsShowUserChangeMarkAndNameTheProfileDefault() {
        setPhoneContent {
            SettingsScreen(
                settings = SettingsProfiles.resolve(
                    stored = AppSettings(
                        compactSongRows = false,
                        userSettingKeys = setOf(SettingsProfiles.COMPACT),
                    ),
                    profileId = SettingsProfiles.MINIMAL,
                    overrides = setOf(SettingsProfiles.COMPACT),
                ),
                scanning = false,
                appVersion = "0.16.2",
                onTheme = {},
                onShowTags = {},
                onShowDurationTags = {},
                onShowRating = {},
                onShowAlbum = {},
                onShowUnavailable = {},
                onSongGap = {},
                onTimerFade = {},
                onSongFade = {},
                onSongFadeIn = {},
                onCompact = {},
                onKeepScreen = {},
                onStopOnClose = {},
                onAssignCreatedTag = {},
                onScanOnStart = {},
                onSkipSilence = {},
                onNormalizeVolume = {},
                onGenerateSoundCover = {},
                onRecentQueueLimit = {},
                libraryFolders = emptyList(),
                onToggleLibraryFolder = { _, _ -> },
                onRescan = {},
                onBackup = {},
                onShareBackup = {},
                onRestore = {},
                onMergeBackup = {},
                onOpenGuide = {},
                onOpenRepository = {},
                onOpenLatestRelease = {},
                onOpenChangelog = {},
            )
        }

        composeRule.onNodeWithTag("settings-filter-user").assertIsDisplayed()
        composeRule.onNodeWithTag("settings-filter-user").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings-filter-user").assertIsSelected()
        revealSettingsText("Компактный список")
        composeRule.onNodeWithText("Компактный список").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Как оформлять экраны приложения").assertDoesNotExist()
        revealSettingsTag("settings-origin-Компактный список")
        composeRule.onNodeWithTag("settings-origin-Компактный список", useUnmergedTree = true)
            .assertIsDisplayed()
            .assertTextEquals(SettingsOrigin.USER_MARK)
        revealSettingsTag("settings-origin-Компактный список")
        composeRule.onNodeWithTag("settings-origin-Компактный список", useUnmergedTree = true).performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText(
            "Это значение исправлено вами. По умолчанию из профиля «Минимальный»: включено.",
        ).assertIsDisplayed()
        revealSettingsText("Вернуть значение профиля")
        composeRule.onNodeWithText("Вернуть значение профиля").assertIsDisplayed()
    }

    @Test
    fun settingsRestoreButtonReturnsAUserChange() {
        var restored = ""
        setPhoneContent {
            SettingsScreen(
                settings = SettingsProfiles.resolve(
                    stored = AppSettings(
                        compactSongRows = false,
                        userSettingKeys = setOf(SettingsProfiles.COMPACT),
                    ),
                    profileId = SettingsProfiles.MINIMAL,
                    overrides = setOf(SettingsProfiles.COMPACT),
                ),
                scanning = false,
                appVersion = "0.16.2",
                onTheme = {},
                onShowTags = {},
                onShowDurationTags = {},
                onShowRating = {},
                onShowAlbum = {},
                onShowUnavailable = {},
                onSongGap = {},
                onTimerFade = {},
                onSongFade = {},
                onSongFadeIn = {},
                onCompact = {},
                onKeepScreen = {},
                onStopOnClose = {},
                onAssignCreatedTag = {},
                onScanOnStart = {},
                onSkipSilence = {},
                onNormalizeVolume = {},
                onGenerateSoundCover = {},
                onRecentQueueLimit = {},
                onRestoreSetting = { restored = it },
                libraryFolders = emptyList(),
                onToggleLibraryFolder = { _, _ -> },
                onRescan = {},
                onBackup = {},
                onShareBackup = {},
                onRestore = {},
                onMergeBackup = {},
                onOpenGuide = {},
                onOpenRepository = {},
                onOpenLatestRelease = {},
                onOpenChangelog = {},
            )
        }

        revealSettingsText("Компактный список")
        composeRule.onNodeWithText("Компактный список").performScrollTo()
        revealSettingsTag("settings-origin-Компактный список")
        composeRule.onNodeWithTag("settings-origin-Компактный список", useUnmergedTree = true).performClick()
        revealSettingsText("Вернуть значение профиля")
        composeRule.onNodeWithText("Вернуть значение профиля").performClick()
        composeRule.waitForIdle()
        assertEquals(SettingsProfiles.COMPACT, restored)
    }

    @Test
    fun settingsSectionCollapsesAndOpensAgain() {
        setPhoneContent {
            SettingsScreen(
                settings = AppSettings(),
                scanning = false,
                appVersion = "0.16.2",
                onTheme = {},
                onShowTags = {},
                onShowDurationTags = {},
                onShowRating = {},
                onShowAlbum = {},
                onShowUnavailable = {},
                onSongGap = {},
                onTimerFade = {},
                onSongFade = {},
                onSongFadeIn = {},
                onCompact = {},
                onKeepScreen = {},
                onStopOnClose = {},
                onAssignCreatedTag = {},
                onScanOnStart = {},
                onSkipSilence = {},
                onNormalizeVolume = {},
                onGenerateSoundCover = {},
                onRecentQueueLimit = {},
                libraryFolders = emptyList(),
                onToggleLibraryFolder = { _, _ -> },
                onRescan = {},
                onBackup = {},
                onShareBackup = {},
                onRestore = {},
                onMergeBackup = {},
                onOpenGuide = {},
                onOpenRepository = {},
                onOpenLatestRelease = {},
                onOpenChangelog = {},
            )
        }

        revealSettingsText("Списки")
        composeRule.onNodeWithText("Списки").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Теги в списках песен").assertDoesNotExist()
        revealSettingsText("Списки")
        composeRule.onNodeWithText("Списки").performScrollTo().performClick()
        composeRule.waitForIdle()
        revealSettingsText("Теги в списках песен")
        composeRule.onNodeWithText("Теги в списках песен").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun settingsShowResumeRecentAndBluetoothOptions() {
        setPhoneContent {
            SettingsScreen(
                settings = AppSettings(),
                scanning = false,
                appVersion = "0.16.2",
                onTheme = {},
                onShowTags = {},
                onShowDurationTags = {},
                onShowRating = {},
                onShowAlbum = {},
                onShowUnavailable = {},
                onSongGap = {},
                onTimerFade = {},
                onSongFade = {},
                onSongFadeIn = {},
                onCompact = {},
                onKeepScreen = {},
                onStopOnClose = {},
                onAssignCreatedTag = {},
                onScanOnStart = {},
                onSkipSilence = {},
                onNormalizeVolume = {},
                onGenerateSoundCover = {},
                onRecentQueueLimit = {},
                libraryFolders = emptyList(),
                onToggleLibraryFolder = { _, _ -> },
                onRescan = {},
                onBackup = {},
                onShareBackup = {},
                onRestore = {},
                onMergeBackup = {},
                onOpenGuide = {},
                onOpenRepository = {},
                onOpenLatestRelease = {},
                onOpenChangelog = {},
            )
        }

        revealSettingsText("Продолжать последнюю песню при запуске")
        composeRule.onNodeWithText("Продолжать последнюю песню при запуске").performScrollTo().assertIsDisplayed()
        revealSettingsText("Считать прослушанной после")
        composeRule.onNodeWithText("Считать прослушанной после").performScrollTo().assertIsDisplayed()
        revealSettingsText("Песня попадает в «Недавно прослушанные» после этого времени", substring = true)
        composeRule.onNodeWithText("Песня попадает в «Недавно прослушанные» после этого времени", substring = true)
            .performScrollTo()
            .assertIsDisplayed()
        revealSettingsText("Запускать после подключения Bluetooth")
        composeRule.onNodeWithText("Запускать после подключения Bluetooth").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun settingsDatabaseResetAsksForConfirmationAndOffersBackup() {
        var reset = 0
        var saved = 0
        var shared = 0
        setPhoneContent {
            SettingsScreen(
                settings = AppSettings(),
                scanning = false,
                appVersion = "0.16.2",
                onTheme = {},
                onShowTags = {},
                onShowDurationTags = {},
                onShowRating = {},
                onShowAlbum = {},
                onShowUnavailable = {},
                onSongGap = {},
                onTimerFade = {},
                onSongFade = {},
                onSongFadeIn = {},
                onCompact = {},
                onKeepScreen = {},
                onStopOnClose = {},
                onAssignCreatedTag = {},
                onScanOnStart = {},
                onSkipSilence = {},
                onNormalizeVolume = {},
                onGenerateSoundCover = {},
                onRecentQueueLimit = {},
                libraryFolders = emptyList(),
                onToggleLibraryFolder = { _, _ -> },
                onRescan = {},
                onBackup = { saved += 1 },
                onShareBackup = { shared += 1 },
                onRestore = {},
                onMergeBackup = {},
                onResetDatabase = { reset += 1 },
                onOpenGuide = {},
                onOpenRepository = {},
                onOpenLatestRelease = {},
                onOpenChangelog = {},
            )
        }

        revealSettingsText("Сбросить базу")
        composeRule.onNodeWithText("Сбросить базу").performScrollTo().performClick()
        composeRule.waitForIdle()
        revealSettingsText("Сбросить базу?")
        composeRule.onNodeWithText("Сбросить базу?").assertIsDisplayed()
        revealSettingsText("Все теги, оценки, очереди, станции и остальные данные базы пропадут. Настройки останутся. Музыкальные файлы не изменятся.")
        composeRule.onNodeWithText("Все теги, оценки, очереди, станции и остальные данные базы пропадут. Настройки останутся. Музыкальные файлы не изменятся.")
            .assertIsDisplayed()
        composeRule.onNodeWithTag("reset-db-save").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("reset-db-share").assertIsDisplayed().performClick()
        revealSettingsText("Отмена")
        composeRule.onNodeWithText("Отмена").performClick()
        composeRule.waitForIdle()
        assertEquals(0, reset)
        assertEquals(1, saved)
        assertEquals(1, shared)

        revealSettingsText("Сбросить базу")
        composeRule.onNodeWithText("Сбросить базу").performScrollTo().performClick()
        composeRule.waitForIdle()
        revealSettingsText("Сбросить")
        composeRule.onNodeWithText("Сбросить").performClick()
        composeRule.waitForIdle()
        assertEquals(1, reset)
    }

    @Test
    fun firstSongStartKeepsPreviousButtonAndExplainsMissingPrevious() {
        viewModel.replaceStateForTest(
            libraryState().copy(
                currentSong = gunman,
                hasPreviousSong = false,
                hasNextSong = true,
                isPlaying = true,
            ),
        )
        viewModel.setClockForTest(0L)
        setPhoneContent {
            MiniPlayer(
                state = viewModel.state.value,
                viewModel = viewModel,
                onExpand = {},
            )
        }

        composeRule.onNodeWithContentDescription("Предыдущая").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertEquals("Предыдущей песни нет", viewModel.state.value.message)
    }

    @Test
    fun previousButtonRestartsCurrentSongAfterMiniAndPlayerThresholds() {
        viewModel.replaceStateForTest(
            libraryState().copy(
                currentSong = gunman,
                hasPreviousSong = false,
                hasNextSong = true,
                isPlaying = true,
            ),
        )
        viewModel.setClockForTest(10_001L)
        setPhoneContent {
            MiniPlayer(
                state = viewModel.state.value,
                viewModel = viewModel,
                onExpand = {},
            )
        }
        composeRule.onNodeWithContentDescription("Предыдущая").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertEquals(null, viewModel.state.value.message)
    }

    @Test
    fun previousButtonRestartsCurrentSongAfterPlayerThreshold() {
        viewModel.replaceStateForTest(
            libraryState().copy(
                currentSong = gunman,
                hasPreviousSong = false,
                hasNextSong = true,
                isPlaying = true,
            ),
        )
        viewModel.setClockForTest(3_001L)
        setPhoneContent {
            FullPlayer(
                state = viewModel.state.value,
                viewModel = viewModel,
                onCollapse = {},
                onSongActions = {},
                onOpenPlaybackSource = {},
            )
        }
        composeRule.onNodeWithContentDescription("Предыдущая").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertEquals(null, viewModel.state.value.message)
    }

    @Test
    fun lastSongKeepsNextButtonAndExplainsMissingNext() {
        viewModel.replaceStateForTest(
            libraryState().copy(
                currentSong = night,
                hasPreviousSong = true,
                hasNextSong = false,
                isPlaying = true,
            ),
        )
        viewModel.setClockForTest(5_000L)
        setPhoneContent {
            FullPlayer(
                state = viewModel.state.value,
                viewModel = viewModel,
                onCollapse = {},
                onSongActions = {},
                onOpenPlaybackSource = {},
            )
        }

        composeRule.onNodeWithContentDescription("Следующая").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertEquals("Следующей песни нет", viewModel.state.value.message)
        composeRule.onNodeWithContentDescription("Дальше").assertDoesNotExist()
    }

    @Test
    fun timerDialogKeepsSignalOffUntilTheSwitchIsOn() {
        val app = ApplicationProvider.getApplicationContext<PasaMusicApp>()
        app.settings.setTimerSignal(TimerSignal.NONE)
        app.settings.setTimerSignalVolume("normal")
        viewModel.replaceStateForTest(libraryState().copy(currentSong = gunman, isPlaying = true))
        setPhoneContent {
            FullPlayer(
                state = viewModel.state.value,
                viewModel = viewModel,
                onCollapse = {},
                onSongActions = {},
                onOpenPlaybackSource = {},
            )
        }

        composeRule.onNodeWithContentDescription("Таймер").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Таймер").assertIsDisplayed()
        composeRule.onNodeWithText("окончание работы таймера останавливает песню").assertIsDisplayed()
        composeRule.onNodeWithTag("timer-signal-switch").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Громкость").assertDoesNotExist()
        composeRule.onNodeWithText("Мягкий тон").assertDoesNotExist()
        composeRule.onNodeWithText("Без сигнала").assertDoesNotExist()

        composeRule.onNodeWithTag("timer-signal-switch").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Громкость").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("timer-signal-volume").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("timer-volume-quiet").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("timer-volume-normal").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("timer-volume-loud").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Мягкий тон").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Колокольчик").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Без сигнала").assertDoesNotExist()

        composeRule.onNodeWithText("Колокольчик").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("timer-volume-loud").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(TimerSignal.BELL, app.settings.settings.value.timerSignal)
        assertEquals(TimerSignal.BELL, app.settings.settings.value.timerSignalChoice)
        assertEquals("loud", app.settings.settings.value.timerSignalVolume)

        composeRule.onNodeWithTag("timer-signal-switch").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Громкость").assertDoesNotExist()
        composeRule.onNodeWithText("Колокольчик").assertDoesNotExist()
        assertEquals(TimerSignal.NONE, app.settings.settings.value.timerSignal)
        assertEquals(TimerSignal.BELL, app.settings.settings.value.timerSignalChoice)
        assertEquals("loud", app.settings.settings.value.timerSignalVolume)
    }

    @Test
    fun timerDialogRestoresSavedSignalAndVolume() {
        viewModel.replaceStateForTest(libraryState().copy(currentSong = gunman, isPlaying = true))
        setPhoneContent {
            CompositionLocalProvider(
                LocalAppSettings provides AppSettings(
                    timerSignal = TimerSignal.BELL,
                    timerSignalChoice = TimerSignal.BELL,
                    timerSignalVolume = "loud",
                ),
            ) {
                FullPlayer(
                    state = viewModel.state.value,
                    viewModel = viewModel,
                    onCollapse = {},
                    onSongActions = {},
                    onOpenPlaybackSource = {},
                )
            }
        }

        composeRule.onNodeWithContentDescription("Таймер").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("окончание работы таймера останавливает песню").assertIsDisplayed()
        composeRule.onNodeWithText("Громкость").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("timer-signal-volume").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("timer-volume-loud").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Колокольчик").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Без сигнала").assertDoesNotExist()
    }

    @Test
    fun openSongShowsEveryRatingOnNarrowPhone() {
        viewModel.replaceStateForTest(
            libraryState().copy(currentSong = gunman, isPlaying = true),
        )
        setPhoneContent {
            FullPlayer(
                state = viewModel.state.value,
                viewModel = viewModel,
                onCollapse = {},
                onSongActions = {},
                onOpenPlaybackSource = {},
            )
        }

        composeRule.onNodeWithText("оценка: ").assertIsDisplayed()
        val ratingLabel = composeRule.onNodeWithText("оценка: ").getBoundsInRoot()
        val ratingButton = composeRule.onNodeWithTag("song-rating").assertIsDisplayed().assertTextEquals("нет оценки").getBoundsInRoot()
        assertTrue("rating label should sit left of the rating button", ratingLabel.right <= ratingButton.left + 8.dp)
        assertTrue("rating label should share the rating button row", kotlin.math.abs(ratingLabel.top.value - ratingButton.top.value) < 24f)
        composeRule.onNodeWithTag("song-rating-menu").assertDoesNotExist()
        composeRule.onNodeWithTag("song-rating").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("song-rating-menu").assertIsDisplayed()
        RatingTags.ALL.forEach { rating ->
            composeRule.onNodeWithTag("rating-$rating").assertIsDisplayed()
        }
        val none = composeRule.onNodeWithTag("rating-нет оценки").getBoundsInRoot()
        val one = composeRule.onNodeWithTag("rating-1/10").getBoundsInRoot()
        val two = composeRule.onNodeWithTag("rating-2/10").getBoundsInRoot()
        val nine = composeRule.onNodeWithTag("rating-9/10").getBoundsInRoot()
        val ten = composeRule.onNodeWithTag("rating-10/10").getBoundsInRoot()
        assertTrue("нет оценки should span the first row", none.width > one.width + two.width - 8.dp)
        assertTrue("1/10 and 2/10 should share a row", kotlin.math.abs(one.top.value - two.top.value) < 2f)
        assertTrue("9/10 and 10/10 should share the last row", kotlin.math.abs(nine.top.value - ten.top.value) < 2f)
        composeRule.onNodeWithTag("rating-7/10").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("song-rating-menu").assertDoesNotExist()
    }

    @Test
    fun openSongArtistAlbumAndQueueNameOpenTheirLists() {
        val albumSong = gunman.copy(album = "Night Songs")
        var openedArtist = false
        var openedAlbum = false
        var openedSource = false
        viewModel.replaceStateForTest(
            libraryState().copy(currentSong = albumSong, activeQueueId = 1),
        )
        setPhoneContent {
            Box(Modifier.requiredSize(400.dp, 1200.dp)) {
                FullPlayer(
                    state = viewModel.state.value,
                    viewModel = viewModel,
                    onCollapse = {},
                    onSongActions = {},
                    onOpenPlaybackSource = { openedSource = true },
                    onOpenArtist = { openedArtist = true },
                    onOpenAlbum = { openedAlbum = true },
                )
            }
        }

        composeRule.onNodeWithText("Ogan").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertTrue("artist tap should open artist songs", openedArtist)
        composeRule.onNodeWithText("Night Songs").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertTrue("album tap should open album songs", openedAlbum)
        composeRule.onNodeWithContentDescription("Открыть очередь")
            .assertHasClickAction()
            .performSemanticsAction(SemanticsActions.OnClick)
        composeRule.waitForIdle()
        assertTrue("queue name tap should open the queue", openedSource)
    }

    @Test
    fun songMenuUsesCompactRatingButton() {
        var rated: String? = "unset"
        var tags by mutableStateOf(emptyList<Tag>())
        setPhoneContent {
            SongActionsDialog(
                song = gunman,
                queues = emptyList(),
                songTags = tags,
                onDismiss = {},
                onPlay = {},
                onPlayNext = {},
                onEnqueue = {},
                onAddToQueue = {},
                onEditTags = {},
                onShare = {},
                onArtistSongs = {},
                onAlbumSongs = {},
                onRate = { rating ->
                    rated = rating
                    tags = if (rating == null) emptyList() else listOf(Tag(id = 1, name = rating, isSystem = true))
                },
            )
        }

        composeRule.onNodeWithText("оценка: ").assertIsDisplayed()
        composeRule.onNodeWithTag("song-rating").assertIsDisplayed().assertTextEquals("нет оценки")
        composeRule.onNodeWithText("1/10").assertDoesNotExist()
        composeRule.onNodeWithTag("song-rating").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("song-rating-menu").assertIsDisplayed()
        composeRule.onNodeWithTag("rating-7/10").performClick()
        composeRule.waitForIdle()
        assertEquals("7/10", rated)
        composeRule.onNodeWithTag("song-rating").assertTextEquals("7/10")
        composeRule.onNodeWithTag("song-rating").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("rating-7/10").performClick()
        composeRule.waitForIdle()
        assertEquals(null, rated)
        composeRule.onNodeWithTag("song-rating").assertTextEquals("нет оценки")
    }

    @Test
    fun openSongMarksPinnedAndRecentTagButtons() {
        val pinned = Tag(id = 11, name = "избранный", isSystem = false)
        val recent = Tag(id = 12, name = "недавний", isSystem = false)
        val plain = Tag(id = 13, name = "обычный", isSystem = false)
        viewModel.replaceStateForTest(
            libraryState().copy(
                currentSong = gunman,
                isPlaying = true,
                tags = listOf(pinned, recent, plain),
                songTags = mapOf(gunman.id to listOf(pinned)),
            ),
        )
        setPhoneContent {
            CompositionLocalProvider(
                LocalAppSettings provides AppSettings(
                    pinnedTagIds = listOf(pinned.id),
                    recentTagIds = listOf(recent.id, pinned.id),
                ),
            ) {
                FullPlayer(
                    state = viewModel.state.value,
                    viewModel = viewModel,
                    onCollapse = {},
                    onSongActions = {},
                    onOpenPlaybackSource = {},
                )
            }
        }

        composeRule.onNodeWithText("${TagPins.PINNED_MARK} ${pinned.name}").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("${TagPins.RECENT_MARK} ${recent.name}").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText(plain.name).performScrollTo().assertIsDisplayed()
        val pinnedBounds = composeRule.onNodeWithText("${TagPins.PINNED_MARK} ${pinned.name}", useUnmergedTree = true).getBoundsInRoot()
        val recentBounds = composeRule.onNodeWithText("${TagPins.RECENT_MARK} ${recent.name}", useUnmergedTree = true).getBoundsInRoot()
        assertTrue("user tags should sit on two rows", recentBounds.top >= pinnedBounds.bottom - 2.dp)
        composeRule.onNodeWithText(pinned.name).assertDoesNotExist()
        composeRule.onNodeWithText(recent.name).assertDoesNotExist()
    }

    @Test
    fun openSongSpeedButtonShowsValueAndOpensListUpward() {
        var shown by mutableStateOf(
            libraryState().copy(currentSong = gunman, isPlaying = true, playbackSpeed = 1f),
        )
        viewModel.replaceStateForTest(shown)
        setPhoneContent {
            FullPlayer(
                state = shown,
                viewModel = viewModel,
                onCollapse = {},
                onSongActions = {},
                onOpenPlaybackSource = {},
            )
        }

        composeRule.onNodeWithTag("playback-speed").assertIsDisplayed().assertTextEquals("1×")
        composeRule.onNodeWithTag("playback-speed-menu").assertDoesNotExist()

        composeRule.onNodeWithTag("playback-speed").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("playback-speed-menu").assertIsDisplayed()
        PlaybackSpeeds.ALL.forEach { speed ->
            composeRule.onNodeWithTag("playback-speed-option-${PlaybackSpeeds.label(speed)}")
                .assertIsDisplayed()
        }
        composeRule.onNodeWithTag("playback-speed-option-1.5×").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("playback-speed-menu").assertDoesNotExist()
        assertEquals(1.5f, viewModel.state.value.playbackSpeed)
        shown = shown.copy(playbackSpeed = viewModel.state.value.playbackSpeed)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("playback-speed").assertTextEquals("1.5×")
    }

    @Test
    fun narrowActionRowScrollsToTagAndMoreButtons() {
        viewModel.replaceStateForTest(libraryState())
        setPhoneContent {
            LibraryScreen(
                state = viewModel.state.value,
                viewModel = viewModel,
                onSongClick = {},
                onSongMenu = {},
                onExport = {},
                onCreateStation = {},
                onSort = {},
                onTagSongs = {},
                onUntagSongs = {},
                onExportToDisk = {},
                onRequestPermission = {},
            )
        }
        composeRule.onNodeWithText("Тегировать").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Снять теги").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun narrowQueueActionRowScrollsToTagAndMoreButtons() {
        viewModel.replaceStateForTest(libraryState())
        setPhoneContent {
            QueueDetailScreen(
                queueId = 1,
                state = viewModel.state.value,
                viewModel = viewModel,
                onSongClick = {},
                onSongMenu = {},
                onExportToDisk = {},
                onTagSongs = {},
                onUntagSongs = {},
            )
        }
        composeRule.onNodeWithText("Тегировать").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Ещё").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun jumpToCurrentSongButtonDoesNotCoverSongTitle() {
        val songs = (1..20).map { index -> song(index.toLong(), "Трек %02d".format(index), "Ogan") }
        val screenState = longQueueState(songs, current = songs[9])
        viewModel.replaceStateForTest(screenState)
        setPhoneContent {
            QueueDetailScreen(
                queueId = 1,
                state = screenState,
                viewModel = viewModel,
                onSongClick = {},
                onSongMenu = {},
                onExportToDisk = {},
                onTagSongs = {},
                onUntagSongs = {},
            )
        }

        var guard = 0
        while (songDisplayed("Трек 10") && guard < 12) {
            val swipeTitle = songs.map { it.title }.first { songDisplayed(it) }
            composeRule.onNodeWithText(swipeTitle).performTouchInput { swipeUp() }
            composeRule.waitForIdle()
            guard++
        }
        val jump = composeRule.onNodeWithTag("jump-to-current").assertIsDisplayed().getBoundsInRoot()
        val visibleTitle = songs.map { it.title }.first { songDisplayed(it) }
        val titleBounds = composeRule.onNodeWithText(visibleTitle).getBoundsInRoot()
        val overlaps = titleBounds.bottom > jump.top && titleBounds.top < jump.bottom &&
            titleBounds.right > jump.left && titleBounds.left < jump.right
        assertTrue("jump button covers $visibleTitle", !overlaps)
    }

    @Test
    fun homeCloseButtonDoesNotCoverLastScrolledRow() {
        viewModel.replaceStateForTest(
            libraryState().copy(currentSong = gunman),
        )
        setPhoneContent {
            HomeScreen(
                state = viewModel.state.value,
                settings = AppSettings(),
                onRefreshPage = {},
                onOpenLast = {},
                onToggleLast = {},
                onPlayRecent = {},
                onOpenStation = {},
                onPlayAdded = { _, _ -> },
                onRequestPermission = {},
                onCloseApp = {},
            )
        }

        composeRule.onNodeWithText("Недавно добавленные").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("home-scroll-end").performScrollTo().assertIsDisplayed()
        val lastRows = composeRule.onAllNodesWithText("Night Drive")
        val lastRow = lastRows[lastRows.fetchSemanticsNodes().lastIndex].getBoundsInRoot()
        val end = composeRule.onNodeWithTag("home-scroll-end").getBoundsInRoot()
        val close = composeRule.onNodeWithTag("home-close").assertIsDisplayed().getBoundsInRoot()
        assertTrue("home last row is covered by close button", lastRow.bottom <= close.top + 1.dp)
        assertTrue("home scroll end is covered by close button", end.bottom <= close.top + 1.dp)
    }

    @Test
    fun queuesListShowsLivePositionOfCurrentSong() {
        viewModel.replaceStateForTest(
            libraryState().copy(
                currentSong = gunman,
                isPlaying = true,
                queues = listOf(
                    PlaybackQueue(
                        id = 1,
                        name = "Текущий поиск песен",
                        songIds = listOf(gunman.id, night.id),
                        isSearchQueue = true,
                        positionMs = 0L,
                    ),
                ),
            ),
        )
        viewModel.setClockForTest(65_000L)
        setPhoneContent {
            QueuesScreen(
                state = viewModel.state.value,
                viewModel = viewModel,
                onOpenQueue = {},
            )
        }

        composeRule.onNodeWithText("1:05", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("0:00", substring = true).assertDoesNotExist()
    }

    @Test
    fun bottomTabsFollowCyclicScrollSetting() {
        val settings = mutableStateOf(AppSettings())
        setPhoneContent {
            CyclicTabBar(
                currentRoute = Tab.Home.route,
                cyclic = settings.value.cyclicBottomTabs,
                onSelect = {},
            )
        }
        composeRule.onNodeWithTag("bottom-tabs-cyclic").assertIsDisplayed()
        composeRule.onNodeWithTag("bottom-tabs-linear").assertDoesNotExist()
        assertTrue(bottomTabOnScreen("Главное"))
        assertTrue(!bottomTabOnScreen("Папки"))
        composeRule.onNodeWithTag("bottom-tabs-cyclic").performTouchInput { swipeRight() }
        composeRule.waitForIdle()
        assertTrue(bottomTabOnScreen("Папки"))

        settings.value = AppSettings(cyclicBottomTabs = false)
        shadowOf(Looper.getMainLooper()).idle()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("bottom-tabs-linear").assertIsDisplayed()
        composeRule.onNodeWithTag("bottom-tabs-cyclic").assertDoesNotExist()
        assertTrue(bottomTabOnScreen("Главное"))
        assertTrue(bottomTabOnScreen("Песни"))
        assertTrue(!bottomTabOnScreen("Папки"))
        composeRule.onNodeWithTag("bottom-tabs-linear").performTouchInput { swipeRight() }
        composeRule.waitForIdle()
        assertTrue(bottomTabOnScreen("Главное"))
        assertTrue(!bottomTabOnScreen("Папки"))
    }

    @Test
    fun bottomTabsStartLinearWhenCyclicScrollIsAlreadyOff() {
        setPhoneContent {
            CyclicTabBar(
                currentRoute = Tab.Home.route,
                cyclic = false,
                onSelect = {},
            )
        }
        composeRule.onNodeWithTag("bottom-tabs-linear").assertIsDisplayed()
        composeRule.onNodeWithTag("bottom-tabs-cyclic").assertDoesNotExist()
        assertTrue(bottomTabOnScreen("Главное"))
        assertTrue(!bottomTabOnScreen("Папки"))
        composeRule.onNodeWithTag("bottom-tabs-linear").performTouchInput { swipeRight() }
        composeRule.waitForIdle()
        assertTrue(bottomTabOnScreen("Главное"))
        assertTrue(!bottomTabOnScreen("Папки"))
    }

    private fun bottomTabOnScreen(label: String): Boolean {
        val root = composeRule.onRoot().fetchSemanticsNode().boundsInRoot
        return composeRule.onAllNodesWithContentDescription(label, useUnmergedTree = true)
            .fetchSemanticsNodes()
            .any { node ->
                val bounds = node.boundsInRoot
                bounds.width > 0f &&
                    bounds.height > 0f &&
                    bounds.left < root.right &&
                    bounds.right > root.left
            }
    }

    @Test
    fun hiddenTabsStayClosedFromHomeSongMenuQueueAndPlayer() {
        val albumSong = gunman.copy(album = "Night Songs")
        val tag = Tag(id = 11, name = "избранный", isSystem = false)
        val station = Station(
            id = 9,
            name = "Вечерняя",
            filter = SongFilter(),
            songIds = listOf(albumSong.id),
            isSystem = true,
            systemKind = MusicLibrary.SYSTEM_STATION_HIGH_RATING,
        )
        val hidden = AppSettings(
            hiddenTabs = setOf(
                HiddenTabs.STATIONS,
                HiddenTabs.TAGS,
                HiddenTabs.ARTISTS,
                HiddenTabs.ALBUMS,
                HiddenTabs.FOLDERS,
            ),
            pinnedStationIds = listOf(station.id),
            pinnedTagIds = listOf(tag.id),
            recentTagIds = listOf(tag.id),
            recentAlbumNames = listOf("Night Songs"),
            recentArtistNames = listOf("Ogan"),
        )
        viewModel.replaceStateForTest(
            libraryState().copy(
                songs = listOf(albumSong, night),
                visibleSongs = listOf(albumSong, night),
                tags = listOf(tag),
                songTags = mapOf(albumSong.id to listOf(tag)),
                stations = listOf(station),
                currentSong = albumSong,
                playbackKind = PlaybackKind.STATION,
                activeStationId = station.id,
                queues = listOf(PlaybackQueue(id = 1, name = "Пустая", songIds = emptyList())),
            ),
        )
        var pane by mutableStateOf("home")
        setPhoneContent {
            CompositionLocalProvider(LocalAppSettings provides hidden) {
                when (pane) {
                    "home" -> HomeScreen(
                        state = viewModel.state.value,
                        settings = hidden,
                        onRefreshPage = {},
                        onOpenLast = {},
                        onToggleLast = {},
                        onPlayRecent = {},
                        onOpenStation = {},
                        onPlayAdded = { _, _ -> },
                        onRequestPermission = {},
                        onCloseApp = {},
                    )
                    "menu" -> SongActionsDialog(
                        song = albumSong,
                        queues = emptyList(),
                        songTags = emptyList(),
                        onDismiss = {},
                        onPlay = {},
                        onPlayNext = {},
                        onEnqueue = {},
                        onAddToQueue = {},
                        onEditTags = {},
                        onShare = {},
                        onArtistSongs = {},
                        onAlbumSongs = {},
                        onRate = {},
                    )
                    "queue" -> QueueDetailScreen(
                        queueId = 1,
                        state = viewModel.state.value,
                        viewModel = viewModel,
                        onSongClick = {},
                        onSongMenu = {},
                        onExportToDisk = {},
                        onTagSongs = {},
                        onUntagSongs = {},
                    )
                    "tabs" -> CyclicTabBar(currentRoute = Tab.Home.route, onSelect = {}, cyclic = true)
                    else -> FullPlayer(
                        state = viewModel.state.value,
                        viewModel = viewModel,
                        onCollapse = {},
                        onSongActions = {},
                        onOpenPlaybackSource = {},
                    )
                }
            }
        }
        composeRule.onNodeWithText("Закреплённые станции").assertDoesNotExist()
        composeRule.onNodeWithText("Вечерняя").assertDoesNotExist()
        composeRule.onNodeWithText("Открыть станцию").assertDoesNotExist()
        composeRule.onNodeWithText("Закреплённые теги").assertDoesNotExist()
        composeRule.onNodeWithText("Недавно использованные теги").assertDoesNotExist()
        composeRule.onNodeWithText("Недавно открытые альбомы").assertDoesNotExist()
        composeRule.onNodeWithText("Недавно открытые исполнители").assertDoesNotExist()

        pane = "menu"
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Песни исполнителя").assertDoesNotExist()
        composeRule.onNodeWithText("Песни альбома").assertDoesNotExist()
        composeRule.onNodeWithText("Играть").assertIsDisplayed()

        pane = "queue"
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Очередь пуста").assertIsDisplayed()
        composeRule.onNodeWithText("Найти песни").assertIsDisplayed()
        composeRule.onNodeWithText("Открыть станции").assertDoesNotExist()

        pane = "tabs"
        composeRule.waitForIdle()
        composeRule.onAllNodesWithText("Главное").fetchSemanticsNodes().let { assertTrue(it.isNotEmpty()) }
        composeRule.onAllNodesWithText("Песни").fetchSemanticsNodes().let { assertTrue(it.isNotEmpty()) }
        composeRule.onAllNodesWithText("Очереди").fetchSemanticsNodes().let { assertTrue(it.isNotEmpty()) }
        composeRule.onAllNodesWithText("Станции").fetchSemanticsNodes().let { assertTrue(it.isEmpty()) }
        composeRule.onAllNodesWithText("Теги").fetchSemanticsNodes().let { assertTrue(it.isEmpty()) }
        composeRule.onAllNodesWithText("Исполнители").fetchSemanticsNodes().let { assertTrue(it.isEmpty()) }
        composeRule.onAllNodesWithText("Альбомы").fetchSemanticsNodes().let { assertTrue(it.isEmpty()) }
        composeRule.onAllNodesWithText("Папки").fetchSemanticsNodes().let { assertTrue(it.isEmpty()) }

        pane = "player"
        composeRule.waitForIdle()
        composeRule.onNodeWithContentDescription("К станции").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Открыть станцию").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Песни исполнителя").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Песни альбома").assertDoesNotExist()
    }

    @Test
    fun miniPlayerShowsNextSongFromPlayerOrder() {
        val ids = listOf(gunman.id, night.id, 3L)
        val third = song(3, "Dawn", "Ogan")
        val songs = listOf(gunman, night, third)
        var showNext by mutableStateOf(true)
        var shown by mutableStateOf(
            libraryState().copy(
                songs = songs,
                currentSong = gunman,
                activeQueueId = 1,
                queues = listOf(
                    PlaybackQueue(
                        id = 1,
                        name = "Текущий поиск песен",
                        songIds = ids,
                        isSearchQueue = true,
                    ),
                ),
            ),
        )
        fun show(current: Song, nextId: Long?, nextVisible: Boolean = true, repeatMode: Int = 0) {
            showNext = nextVisible
            viewModel.replaceStateForTest(
                shown.copy(
                    currentSong = current,
                    nextSong = null,
                    repeatMode = repeatMode,
                    shuffleEnabled = false,
                ),
            )
            viewModel.syncNowPlayingForTest()
            val computed = viewModel.state.value.nextSong
            val expected = songs.firstOrNull { it.id == nextId }
            assertEquals(expected?.id, computed?.id)
            shown = viewModel.state.value.copy(
                nextSong = expected ?: computed,
            )
        }

        setPhoneContent {
            CompositionLocalProvider(
                LocalAppSettings provides AppSettings(showMiniNextSong = showNext),
            ) {
                MiniPlayer(
                    state = shown,
                    viewModel = viewModel,
                    onExpand = {},
                )
            }
        }

        val plainNext = PlaybackNext.nextSongId(ids, gunman.id)
        show(gunman, plainNext)
        composeRule.waitForIdle()
        composeRule.onNodeWithText("далее Night Drive", substring = true).assertIsDisplayed()

        val shuffled = listOf(night.id, gunman.id, third.id)
        val shuffledNext = PlaybackNext.nextSongId(ids, night.id, shuffleOrder = shuffled)
        shown = shown.copy(currentSong = night, nextSong = songs.first { it.id == shuffledNext })
        composeRule.waitForIdle()
        composeRule.onNodeWithText("далее Gunman", substring = true).assertIsDisplayed()

        val wrapped = PlaybackNext.nextSongId(
            ids,
            third.id,
            shuffleOrder = shuffled,
            repeatMode = PlaybackNext.REPEAT_ALL,
        )
        shown = shown.copy(currentSong = third, nextSong = songs.first { it.id == wrapped })
        composeRule.waitForIdle()
        composeRule.onNodeWithText("далее Night Drive", substring = true).assertIsDisplayed()

        val stopped = PlaybackNext.nextSongId(ids, third.id, repeatMode = PlaybackNext.REPEAT_OFF)
        show(third, stopped, repeatMode = PlaybackNext.REPEAT_OFF)
        composeRule.waitForIdle()
        composeRule.onNodeWithText("далее", substring = true).assertDoesNotExist()

        show(gunman, night.id, nextVisible = false)
        shown = shown.copy(nextSong = night)
        composeRule.waitForIdle()
        composeRule.onNodeWithText("далее", substring = true).assertDoesNotExist()
    }

    @Test
    fun miniPlayerCoverDoesNotReplaceSoundCover() {
        var settings by mutableStateOf(AppSettings())
        setPhoneContent {
            CompositionLocalProvider(LocalAppSettings provides settings) {
                MiniPlayerCover(gunman)
            }
        }
        composeRule.onNodeWithTag("mini-player-cover").assertDoesNotExist()
        composeRule.onNodeWithTag("mini-player-sound-cover").assertDoesNotExist()
        composeRule.onNodeWithTag("mini-player-cover-placeholder").assertDoesNotExist()

        settings = AppSettings(
            showMiniPlayerCover = true,
            showSoundCoverInMiniPlayer = false,
            generateSoundCover = true,
        )
        shadowOf(Looper.getMainLooper()).idle()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("mini-player-cover-placeholder").assertIsDisplayed()
        composeRule.onNodeWithTag("mini-player-sound-cover").assertDoesNotExist()

        settings = AppSettings(
            showMiniPlayerCover = true,
            showSoundCoverInMiniPlayer = true,
            generateSoundCover = false,
        )
        shadowOf(Looper.getMainLooper()).idle()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("mini-player-cover-placeholder").assertIsDisplayed()
        composeRule.onNodeWithTag("mini-player-sound-cover").assertDoesNotExist()

        settings = AppSettings(
            showMiniPlayerCover = false,
            showSoundCoverInMiniPlayer = true,
            generateSoundCover = true,
        )
        shadowOf(Looper.getMainLooper()).idle()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("mini-player-cover").assertDoesNotExist()
        composeRule.onNodeWithTag("mini-player-sound-cover").assertDoesNotExist()
        composeRule.onNodeWithTag("mini-player-cover-placeholder").assertDoesNotExist()

        settings = AppSettings(
            showMiniPlayerCover = true,
            showSoundCoverInMiniPlayer = true,
            generateSoundCover = true,
        )
        shadowOf(Looper.getMainLooper()).idle()
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithTag("mini-player-sound-cover", useUnmergedTree = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("mini-player-sound-cover", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("mini-player-cover-placeholder").assertDoesNotExist()
    }

    private fun setPhoneContent(content: @androidx.compose.runtime.Composable () -> Unit) {
        composeRule.setContent {
            PasaMusicTheme(themeId = "coffee") {
                Box(Modifier.width(360.dp).height(720.dp)) {
                    content()
                }
            }
        }
        composeRule.waitForIdle()
    }

    private fun assertActionVisible(label: String) {
        composeRule.onNodeWithText(label).performScrollTo().assertIsDisplayed()
    }

    private fun assertIconAction(description: String) {
        composeRule.onNodeWithContentDescription(description).performScrollTo().assertIsDisplayed()
    }

    private fun assertEmptyListActionsBlocked(
        playLabel: String,
        hasQueueExport: Boolean,
        sortInMenu: Boolean = true,
    ) {
        composeRule.onNodeWithText(playLabel).performScrollTo().assertIsDisplayed().assertIsNotEnabled()
        composeRule.onNodeWithContentDescription("Перемешать").performScrollTo().assertIsNotEnabled()
        composeRule.onNodeWithText("Тегировать").performScrollTo().assertIsNotEnabled()
        composeRule.onNodeWithText("Снять теги").performScrollTo().assertIsNotEnabled()
        if (hasQueueExport && !sortInMenu) {
            composeRule.onNodeWithText("В очередь").performScrollTo().assertIsNotEnabled()
            composeRule.onNodeWithContentDescription("Сортировка").performScrollTo().assertIsNotEnabled()
        }
        if (sortInMenu) {
            composeRule.onNodeWithText("Ещё").performScrollTo().performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithText("Сортировка").assertIsNotEnabled()
            composeRule.onNodeWithText("На диск").assertIsNotEnabled()
            if (hasQueueExport) {
                composeRule.onNodeWithText("В очередь").assertIsNotEnabled()
            }
        }
    }

    private fun albumNameDisplayed(name: String): Boolean {
        val nodes = composeRule.onAllNodesWithText(name)
        return nodes.fetchSemanticsNodes().indices.any { index ->
            runCatching { nodes[index].assertIsDisplayed() }.isSuccess
        }
    }

    private fun assertSongVisible(title: String) {
        val node = composeRule.onNodeWithText(title)
        node.assertIsDisplayed()
        val bounds = node.getBoundsInRoot()
        assertTrue("$title has no height", bounds.height > 0.dp)
        assertTrue("$title has no width", bounds.width > 0.dp)
    }

    private fun songDisplayed(title: String): Boolean =
        runCatching { composeRule.onNodeWithText(title).assertIsDisplayed() }.isSuccess

    private fun assertButtonDoesNotEatTheRow(label: String) {
        val rootWidth = composeRule.onRoot().getBoundsInRoot().width
        val buttonWidth = composeRule.onNodeWithText(label).getBoundsInRoot().width
        assertTrue("$label is too wide: $buttonWidth of $rootWidth", buttonWidth < rootWidth * 0.7f)
    }

    private fun assertIconDoesNotEatTheRow(description: String) {
        val rootWidth = composeRule.onRoot().getBoundsInRoot().width
        val buttonWidth = composeRule.onNodeWithContentDescription(description).getBoundsInRoot().width
        assertTrue("$description is too wide: $buttonWidth of $rootWidth", buttonWidth < rootWidth * 0.7f)
    }

    private fun awaitLoaded() {
        val deadline = System.currentTimeMillis() + 20_000
        while (
            (viewModel.state.value.loading || !viewModel.state.value.listsReady) &&
            System.currentTimeMillis() < deadline
        ) {
            shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(20)
        }
        assertTrue("library did not finish loading", !viewModel.state.value.loading)
        assertTrue("lists did not finish loading", viewModel.state.value.listsReady)
    }

    @org.junit.After
    fun tearDown() {
        PlayerViewModel.connectPlaybackForTest = true
    }

    private fun libraryState(): PlayerUiState {
        val tag = Tag(id = 4, name = "вечер", isSystem = false)
        return PlayerUiState(
            permissionGranted = true,
            loading = false,
            listsReady = true,
            songs = listOf(gunman, night),
            visibleSongs = listOf(gunman, night),
            tags = listOf(tag),
            songTags = mapOf(gunman.id to listOf(tag)),
            queues = listOf(
                PlaybackQueue(
                    id = 1,
                    name = "Текущий поиск песен",
                    songIds = listOf(gunman.id, night.id),
                    isSearchQueue = true,
                ),
            ),
            stations = listOf(
                Station(
                    id = 7,
                    name = "BM best",
                    filter = SongFilter(titleQuery = "best"),
                    songIds = listOf(gunman.id, night.id),
                ),
            ),
            activeQueueId = 1,
        )
    }

    @Test
    fun guideButtonSitsLeftOfSettingsAndOpensTheSetupWindow() {
        var openedGuide = 0
        var openedSettings = 0
        setPhoneContent {
            androidx.compose.foundation.layout.Row {
                TopBarActions(
                    onOpenGuide = { openedGuide += 1 },
                    onOpenSettings = { openedSettings += 1 },
                )
            }
        }

        val guide = composeRule.onNodeWithContentDescription("Руководство").assertIsDisplayed()
        val settings = composeRule.onNodeWithContentDescription("Настройки").assertIsDisplayed()
        assertTrue(guide.getBoundsInRoot().left < settings.getBoundsInRoot().left)
        guide.performClick()
        settings.performClick()
        composeRule.waitForIdle()
        assertEquals(1, openedGuide)
        assertEquals(1, openedSettings)
    }

    private fun longQueueState(songs: List<Song>, current: Song): PlayerUiState =
        libraryState().copy(
            songs = songs,
            visibleSongs = songs,
            songTags = emptyMap(),
            queues = listOf(
                PlaybackQueue(
                    id = 1,
                    name = "Текущий поиск песен",
                    songIds = songs.map { it.id },
                    isSearchQueue = true,
                ),
            ),
            currentSong = current,
            activeQueueId = 1,
        )

    private fun song(id: Long, title: String, artist: String) = Song(
        id = id,
        title = title,
        artist = artist,
        album = "",
        durationMs = 125_000L,
        uri = "content://song/$id",
        folder = "Music/Rock",
    )

    private fun revealSettingsText(text: String, substring: Boolean = false) {
        val existing = composeRule.onAllNodesWithText(text, substring = substring)
        if (existing.fetchSemanticsNodes().isNotEmpty()) {
            if (runCatching { existing[0].assertIsDisplayed() }.isSuccess) return
            runCatching { existing[0].performScrollTo() }
            composeRule.waitForIdle()
            if (runCatching { composeRule.onAllNodesWithText(text, substring = substring)[0].assertIsDisplayed() }.isSuccess) return
        }
        val lists = composeRule.onAllNodesWithTag("settings-scroll")
        if (lists.fetchSemanticsNodes().isEmpty()) return
        runCatching { lists[0].performScrollToNode(hasText(text, substring = substring)) }
        composeRule.waitForIdle()
    }

    private fun revealSettingsTag(tag: String) {
        if (composeRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()) return
        val title = when {
            tag.startsWith("settings-performance-") -> tag.removePrefix("settings-performance-")
            tag.startsWith("settings-origin-") -> tag.removePrefix("settings-origin-")
            else -> tag
        }
        revealSettingsText(title)
        if (composeRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()) return
        val lists = composeRule.onAllNodesWithTag("settings-scroll")
        if (lists.fetchSemanticsNodes().isEmpty()) return
        runCatching { lists[0].performScrollToNode(hasTestTag(tag)) }
        composeRule.waitForIdle()
    }
}
