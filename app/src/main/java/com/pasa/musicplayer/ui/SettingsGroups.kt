package com.pasa.musicplayer.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.pasa.musicplayer.data.AppSettings
import com.pasa.musicplayer.data.SettingsProfiles
import com.pasa.musicplayer.domain.BackupReminder
import com.pasa.musicplayer.domain.AudioFocusMode
import com.pasa.musicplayer.domain.Folders
import com.pasa.musicplayer.domain.HiddenTabs
import com.pasa.musicplayer.domain.HomeIdle
import com.pasa.musicplayer.domain.HomeSections
import com.pasa.musicplayer.domain.KeepScreenMode
import com.pasa.musicplayer.domain.LibraryMinDuration
import com.pasa.musicplayer.domain.ListCoverSize
import com.pasa.musicplayer.domain.ListFontSize
import com.pasa.musicplayer.domain.ListenSummary
import com.pasa.musicplayer.domain.MarqueeSpeed
import com.pasa.musicplayer.domain.PreviousRestart
import com.pasa.musicplayer.domain.RecentListen
import com.pasa.musicplayer.domain.RecentQueueLimit
import com.pasa.musicplayer.domain.SleepTimer
import com.pasa.musicplayer.domain.SongGap
import com.pasa.musicplayer.domain.StartTabMode
import com.pasa.musicplayer.ui.theme.AppThemes

@Composable
internal fun SettingsResetButton(onResetSettings: () -> Unit) {
    var confirm by remember { mutableStateOf(false) }
    if (settingsItemVisible(LocalAppSettings.current, "", "", "Сбросить настройки")) {
        TextButton(onClick = { confirm = true }) { FitText("Сбросить настройки") }
    }
    if (confirm) {
        ConfirmDialog(
            title = "Сбросить настройки?",
            text = "Тема, списки, воспроизведение и остальные пункты этой вкладки вернутся к значениям выбранного профиля. Сам профиль не изменится. Закреплённые очереди, станции и теги, поиск, статистика и музыкальная база останутся.",
            confirmLabel = "Сбросить",
            onDismiss = { confirm = false },
            onConfirm = {
                confirm = false
                onResetSettings()
            },
        )
    }
}

@Composable
internal fun SoundSettingsItems(
    settings: AppSettings,
    query: String = "",
    originFilter: String = "",
    onSkipSilence: (Boolean) -> Unit,
    onNormalizeVolume: (Boolean) -> Unit,
    onOpenEqualizer: () -> Unit,
    onSongGap: (Long) -> Unit,
    onSongFadeIn: (Long) -> Unit,
    onSongFade: (Long) -> Unit,
    onCrossfade: (Boolean) -> Unit,
    onCrossfadeMs: (Long) -> Unit,
    onTimerFade: (Long) -> Unit,
) {
    var pickingGap by remember { mutableStateOf(false) }
    var pickingFadeIn by remember { mutableStateOf(false) }
    var pickingFade by remember { mutableStateOf(false) }
    var pickingCrossfade by remember { mutableStateOf(false) }
    var pickingTimerFade by remember { mutableStateOf(false) }
    if (visible(settings, query, originFilter, "Выравнивать громкость")) {
        SettingsSwitch(
            title = "Выравнивать громкость",
            subtitle = "Тихие песни звучат громче, громкие — тише",
            checked = settings.normalizeVolume,
            onChecked = onNormalizeVolume,
        )
    }
    if (visible(settings, query, originFilter, "Пропускать тишину")) {
        SettingsSwitch(
            title = "Пропускать тишину",
            subtitle = "Убирать тишину в начале и в конце песни",
            checked = settings.skipSilence,
            onChecked = onSkipSilence,
        )
    }
    if (visible(settings, query, originFilter, "Эквалайзер")) {
        SettingsValueRow(
            title = "Эквалайзер",
            value = "Открыть",
            description = "Системный эквалайзер телефона для звука этого приложения",
            onClick = onOpenEqualizer,
        )
    }
    if (visible(settings, query, originFilter, "Сводить песни", "Время сведения песен")) {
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
    if (visible(settings, query, originFilter, "Время понижения громкости перед окончанием песни")) {
        SettingsValueRow(
            title = "Время понижения громкости перед окончанием песни",
            value = SleepTimer.fadeLabel(settings.songFadeMs),
            description = "За сколько секунд до конца песни громкость плавно убывает. При 0 секундах громкость не убывает",
            onClick = { pickingFade = true },
        )
    }
    if (visible(settings, query, originFilter, "Время повышения громкости в начале песни")) {
        SettingsValueRow(
            title = "Время повышения громкости в начале песни",
            value = SleepTimer.fadeLabel(settings.songFadeInMs),
            description = "За сколько секунд в начале песни громкость плавно появляется. При 0 секундах песня начинается сразу",
            onClick = { pickingFadeIn = true },
        )
    }
    if (visible(settings, query, originFilter, "Пауза между песнями")) {
        SettingsValueRow(
            title = "Пауза между песнями",
            value = SongGap.label(settings.songGapMs),
            description = "Сколько тишины оставлять между соседними песнями",
            onClick = { pickingGap = true },
        )
    }
    if (visible(settings, query, originFilter, "Время понижения громкости песни перед сигналом таймера")) {
        SettingsValueRow(
            title = "Время понижения громкости песни перед сигналом таймера",
            value = SleepTimer.fadeLabel(settings.timerFadeMs),
            description = "За сколько секунд до сигнала таймера громкость плавно убывает. При 0 секундах громкость не убывает",
            onClick = { pickingTimerFade = true },
        )
    }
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
        FadeChoiceDialog(
            title = "Время повышения громкости в начале песни",
            description = "За сколько секунд в начале песни громкость плавно появляется. При 0 секундах песня начинается сразу",
            selected = settings.songFadeInMs,
            onSelect = onSongFadeIn,
            onDismiss = { pickingFadeIn = false },
        )
    }
    if (pickingFade) {
        FadeChoiceDialog(
            title = "Время понижения громкости перед окончанием песни",
            description = "За сколько секунд до конца песни громкость плавно убывает. При 0 секундах громкость не убывает",
            selected = settings.songFadeMs,
            onSelect = onSongFade,
            onDismiss = { pickingFade = false },
        )
    }
    if (pickingCrossfade) {
        FadeChoiceDialog(
            title = "Время сведения песен",
            description = "Сколько секунд конец текущей песни плавно переходит в начало следующей",
            selected = settings.crossfadeMs,
            onSelect = onCrossfadeMs,
            onDismiss = { pickingCrossfade = false },
        )
    }
    if (pickingTimerFade) {
        FadeChoiceDialog(
            title = "Время понижения громкости песни перед сигналом таймера",
            description = "За сколько секунд до сигнала таймера громкость плавно убывает. При 0 секундах громкость не убывает",
            selected = settings.timerFadeMs,
            onSelect = onTimerFade,
            onDismiss = { pickingTimerFade = false },
        )
    }
}

@Composable
internal fun HeadphonesSettingsItems(
    settings: AppSettings,
    query: String = "",
    originFilter: String = "",
    onPauseWired: (Boolean) -> Unit,
    onPauseBluetooth: (Boolean) -> Unit,
    onResumeReconnect: (Boolean) -> Unit,
    onAudioFocusMode: (String) -> Unit,
    onPlayOnBluetooth: (Boolean) -> Unit,
) {
    var pickingFocus by remember { mutableStateOf(false) }
    if (visible(settings, query, originFilter, "Пауза при отключении проводных наушников")) {
        SettingsSwitch(
            title = "Пауза при отключении проводных наушников",
            subtitle = "Если вынуть проводные наушники, музыка ставится на паузу",
            checked = settings.pauseOnWiredDisconnect,
            onChecked = onPauseWired,
        )
    }
    if (visible(settings, query, originFilter, "Пауза при отключении Bluetooth")) {
        SettingsSwitch(
            title = "Пауза при отключении Bluetooth",
            subtitle = "Если отключить Bluetooth-наушники, музыка ставится на паузу",
            checked = settings.pauseOnBluetoothDisconnect,
            onChecked = onPauseBluetooth,
        )
    }
    if (visible(settings, query, originFilter, "Продолжать после подключения наушников")) {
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
    if (visible(settings, query, originFilter, "Чужой звук")) {
        SettingsValueRow(
            title = "Чужой звук",
            value = AudioFocusMode.label(settings.audioFocusMode),
            description = "Что делать, если другое приложение или звонок перехватывает звук",
            onClick = { pickingFocus = true },
        )
    }
    if (visible(settings, query, originFilter, "Запускать после подключения Bluetooth")) {
        SettingsSwitch(
            title = "Запускать после подключения Bluetooth",
            subtitle = "Когда подключаются Bluetooth-наушники или колонка, музыка начинает играть",
            checked = settings.playOnBluetoothConnect,
            onChecked = onPlayOnBluetooth,
        )
    }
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
internal fun PlayerSettingsItems(
    settings: AppSettings,
    query: String = "",
    originFilter: String = "",
    onResumeOnStart: (Boolean) -> Unit,
    onPlayerPreviousRestart: (Long) -> Unit,
    onMiniPreviousRestart: (Long) -> Unit,
    onGenerateSoundCover: (Boolean) -> Unit,
    onShowMiniCover: (Boolean) -> Unit,
    onShowSoundCoverInMini: (Boolean) -> Unit,
    onShowMiniRemaining: (Boolean) -> Unit,
    onShowMiniNext: (Boolean) -> Unit,
    onSplitMiniDetails: (Boolean) -> Unit = {},
    onMiniHighlight: (Boolean) -> Unit,
    onShowRemainingTime: (Boolean) -> Unit,
    onRecentQueueLimit: (Int) -> Unit,
    onRecentMinListen: (Int) -> Unit,
    onConfirmShuffle: (Boolean) -> Unit,
) {
    var pickingPlayerPrevious by remember { mutableStateOf(false) }
    var pickingMiniPrevious by remember { mutableStateOf(false) }
    var pickingRecent by remember { mutableStateOf(false) }
    var recentMinText by remember { mutableStateOf(settings.recentMinListenSec.toString()) }
    LaunchedEffect(settings.recentMinListenSec) {
        if (RecentListen.parseSeconds(recentMinText) != settings.recentMinListenSec) {
            recentMinText = settings.recentMinListenSec.toString()
        }
    }
    if (visible(settings, query, originFilter, "Продолжать последнюю песню при запуске")) {
        SettingsSwitch(
            title = "Продолжать последнюю песню при запуске",
            subtitle = "После запуска приложения последняя песня сразу начинает играть",
            checked = settings.resumePlaybackOnStart,
            onChecked = onResumeOnStart,
        )
    }
    if (visible(settings, query, originFilter, "Предыдущая в открытой песне", PreviousRestart.behaviorHint())) {
        SettingsValueRow(
            title = "Предыдущая в открытой песне",
            value = PreviousRestart.label(settings.playerPreviousRestartMs),
            extraDescription = PreviousRestart.behaviorHint(),
            onClick = { pickingPlayerPrevious = true },
        )
    }
    if (visible(settings, query, originFilter, "Предыдущая в мини-плеере", PreviousRestart.behaviorHint())) {
        SettingsValueRow(
            title = "Предыдущая в мини-плеере",
            value = PreviousRestart.label(settings.miniPreviousRestartMs),
            extraDescription = PreviousRestart.behaviorHint(),
            onClick = { pickingMiniPrevious = true },
        )
    }
    if (visible(settings, query, originFilter, "Обложка по звучанию")) {
        SettingsSwitch(
            title = "Обложка по звучанию",
            subtitle = "Если у песни нет своей картинки, показать узор в открытой песне, у последней песни на вкладке «Главное» и на экране блокировки",
            checked = settings.generateSoundCover,
            onChecked = onGenerateSoundCover,
        )
    }
    if (visible(settings, query, originFilter, "Обложка в мини-плеере", "Узор по звучанию в мини-плеере")) {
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
    if (visible(settings, query, originFilter, "Остаток песни в мини-плеере")) {
        SettingsSwitch(
            title = "Остаток песни в мини-плеере",
            subtitle = "Показывать, сколько осталось до конца текущей песни",
            checked = settings.showMiniRemainingTime,
            onChecked = onShowMiniRemaining,
        )
    }
    if (visible(settings, query, originFilter, "Следующая песня в мини-плеере")) {
        SettingsSwitch(
            title = "Следующая песня в мини-плеере",
            subtitle = "Показывать название следующей песни списка",
            checked = settings.showMiniNextSong,
            onChecked = onShowMiniNext,
        )
    }
    if (visible(settings, query, originFilter, "Строки сведений в мини-плеере")) {
        SettingsSwitch(
            title = "Строки сведений в мини-плеере",
            subtitle = "Исполнитель, очередь, остаток, следующая песня и таймер стоят отдельными строками",
            checked = settings.splitMiniPlayerDetails,
            onChecked = onSplitMiniDetails,
        )
    }
    if (visible(settings, query, originFilter, "Подсвечивать мини-плеер при смене песни")) {
        SettingsSwitch(
            title = "Подсвечивать мини-плеер при смене песни",
            subtitle = "Короткая подсветка, когда начинается другая песня",
            checked = settings.highlightMiniPlayerOnSongChange,
            onChecked = onMiniHighlight,
        )
    }
    if (visible(settings, query, originFilter, "Оставшееся время в открытой песне")) {
        SettingsSwitch(
            title = "Оставшееся время в открытой песне",
            subtitle = "Справа от полосы показывать остаток со знаком минус",
            checked = settings.showRemainingTime,
            onChecked = onShowRemainingTime,
        )
    }
    if (visible(settings, query, originFilter, "Недавно прослушанные")) {
        SettingsValueRow(
            title = "Недавно прослушанные",
            value = "Хранить до ${settings.recentQueueLimit} песен",
            description = "Сколько последних начатых песен хранит очередь «Недавно прослушанные»",
            onClick = { pickingRecent = true },
        )
    }
    if (visible(settings, query, originFilter, "Считать прослушанной после", "Недавно прослушанные")) {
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
    if (visible(settings, query, originFilter, "Спрашивать перед перемешиванием очереди")) {
        SettingsSwitch(
            title = "Спрашивать перед перемешиванием очереди",
            subtitle = "Перед перемешиванием непустой очереди появится подтверждение",
            checked = settings.confirmQueueShuffle,
            onChecked = onConfirmShuffle,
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
    if (pickingRecent) {
        AlertDialog(
            onDismissRequest = { pickingRecent = false },
            title = { Text("Недавно прослушанные") },
            text = {
                Column {
                    RecentQueueLimit.OPTIONS.forEach { option ->
                        Row(
                            Modifier.fillMaxWidth().clickable {
                                onRecentQueueLimit(option)
                                pickingRecent = false
                            }.padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(selected = option == settings.recentQueueLimit, onClick = {
                                onRecentQueueLimit(option)
                                pickingRecent = false
                            })
                            Text("До $option песен", modifier = Modifier.weight(1f))
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { pickingRecent = false }) { Text("Закрыть") } },
        )
    }
}

@Composable
internal fun ListsSettingsItems(
    settings: AppSettings,
    query: String = "",
    originFilter: String = "",
    onShowTags: (Boolean) -> Unit,
    onShowRating: (Boolean) -> Unit,
    onShowDurationTags: (Boolean) -> Unit,
    onShowAlbum: (Boolean) -> Unit,
    onShowAlbumOther: (Boolean) -> Unit,
    onCoverSize: (String) -> Unit,
    onCompact: (Boolean) -> Unit,
    onListFontSize: (String) -> Unit,
    onShowListRemaining: (Boolean) -> Unit,
    onShowSongPath: (Boolean) -> Unit,
    onShowSongDetails: (Boolean) -> Unit,
    onAssignCreatedTag: (Boolean) -> Unit,
) {
    var pickingCover by remember { mutableStateOf(false) }
    var pickingFont by remember { mutableStateOf(false) }
    if (visible(settings, query, originFilter, "Теги в списках песен", "Показывать оценку", "Показывать теги продолжительности")) {
        SettingsSwitch(
            title = "Теги в списках песен",
            subtitle = "Показывать назначенные теги под названием",
            checked = settings.showTagsInLists,
            onChecked = onShowTags,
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
            title = "Показывать теги продолжительности",
            subtitle = "Если выключено, под песней остаются оценка и свои теги",
            checked = settings.showDurationTagsInLists,
            onChecked = onShowDurationTags,
            enabled = settings.showTagsInLists,
            indent = true,
            unavailableReason = "выключены «Теги в списках песен»",
        )
    }
    if (visible(settings, query, originFilter, "Показывать альбом")) {
        SettingsSwitch(
            title = "Показывать альбом",
            subtitle = "На вкладке «Песни» альбом пишется после длительности, если он известен",
            checked = settings.showAlbumInLists,
            onChecked = onShowAlbum,
        )
    }
    if (visible(settings, query, originFilter, "Показывать альбом в других списках")) {
        SettingsSwitch(
            title = "Показывать альбом в других списках",
            subtitle = "В очередях, станциях, тегах, исполнителях, папках и на вкладке «Главное»",
            checked = settings.showAlbumInOtherLists,
            onChecked = onShowAlbumOther,
        )
    }
    if (visible(settings, query, originFilter, "Размер обложек в списках")) {
        SettingsValueRow(
            title = "Размер обложек в списках",
            value = ListCoverSize.label(settings.listCoverSize),
            description = "Показывать в списках без обложек, небольшие или крупные картинки",
            onClick = { pickingCover = true },
        )
    }
    if (visible(settings, query, originFilter, "Компактный список")) {
        SettingsSwitch(
            title = "Компактный список",
            subtitle = "Меньше отступов у строк песен",
            checked = settings.compactSongRows,
            onChecked = onCompact,
        )
    }
    if (visible(settings, query, originFilter, "Размер шрифта списков")) {
        SettingsValueRow(
            title = "Размер шрифта списков",
            value = ListFontSize.label(settings.listFontSize),
            description = "Мелкий, обычный или крупный текст в списках песен",
            onClick = { pickingFont = true },
        )
    }
    if (visible(settings, query, originFilter, "Остаток списка")) {
        SettingsSwitch(
            title = "Остаток списка",
            subtitle = "Рядом с числом песен показывать оставшееся время текущего списка",
            checked = settings.showListRemainingTime,
            onChecked = onShowListRemaining,
        )
    }
    if (visible(settings, query, originFilter, "Показывать путь к файлу")) {
        SettingsSwitch(
            title = "Показывать путь к файлу",
            subtitle = "Путь пишется под песней в списках",
            checked = settings.showSongPathInLists,
            onChecked = onShowSongPath,
        )
    }
    if (visible(settings, query, originFilter, "Формат, битрейт, год и жанр")) {
        SettingsSwitch(
            title = "Формат, битрейт, год и жанр",
            subtitle = "Показывать эти сведения в списках и в меню песни",
            checked = settings.showSongDetails,
            onChecked = onShowSongDetails,
        )
    }
    if (visible(settings, query, originFilter, "При создании тега из открытой песни автоматически добавлять его к песне")) {
        SettingsSwitch(
            title = "При создании тега из открытой песни автоматически добавлять его к песне",
            subtitle = "Действует для кнопки «+» и для кнопки «Создать тег» в меню песни",
            checked = settings.assignCreatedTagToOpenSong,
            onChecked = onAssignCreatedTag,
        )
    }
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
internal fun ThemeSettingsItems(
    settings: AppSettings,
    query: String = "",
    originFilter: String = "",
    onTheme: (String) -> Unit,
    onGuessArtist: (Boolean) -> Unit,
    onShowOriginalTitles: (Boolean) -> Unit,
    onMarqueeEnabled: (Boolean) -> Unit,
    onMarqueeSpeed: (String) -> Unit,
) {
    var pickingTheme by remember { mutableStateOf(false) }
    var pickingSpeed by remember { mutableStateOf(false) }
    val theme = AppThemes.option(settings.themeId)
    if (visible(settings, query, originFilter, "Тема", "Оформление", theme.title, "Как оформлять экраны приложения")) {
        Row(
            Modifier.fillMaxWidth().clickable { pickingTheme = true }.padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                SettingsTitleRow("Тема")
                Text(theme.title, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Как оформлять экраны приложения", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                theme.preview.forEach { color ->
                    Box(
                        Modifier.size(18.dp).background(color).border(1.dp, MaterialTheme.colorScheme.outline),
                    )
                }
            }
        }
    }
    if (visible(settings, query, originFilter, "Угадывать исполнителя по названию трека")) {
        SettingsSwitch(
            title = "Угадывать исполнителя по названию трека",
            subtitle = "Если исполнитель неизвестен, имя берётся из названия до тире",
            checked = settings.guessArtistFromTitle,
            onChecked = onGuessArtist,
        )
    }
    if (visible(settings, query, originFilter, "Показывать исходное название")) {
        SettingsSwitch(
            title = "Показывать исходное название",
            subtitle = "Если включено, название показывается как в файле, без очистки",
            checked = settings.showOriginalTitles,
            onChecked = onShowOriginalTitles,
        )
    }
    if (visible(settings, query, originFilter, "Прокручивать длинный текст", "Скорость прокрутки текста")) {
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
    }
    if (pickingTheme) {
        AlertDialog(
            onDismissRequest = { pickingTheme = false },
            title = { Text("Тема") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    AppThemes.options.forEach { option ->
                        Row(
                            Modifier.fillMaxWidth().clickable {
                                onTheme(option.id)
                                pickingTheme = false
                            }.padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(selected = option.id == settings.themeId, onClick = {
                                onTheme(option.id)
                                pickingTheme = false
                            })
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
internal fun TabsSettingsItems(
    settings: AppSettings,
    query: String = "",
    originFilter: String = "",
    onStartTabMode: (String) -> Unit,
    onHomeIdleMinutes: (Int) -> Unit,
    onTabVisible: (String, Boolean) -> Unit,
    onHomeSectionVisible: (String, Boolean) -> Unit,
    separateSwitches: Boolean,
    onCyclicTabs: (Boolean) -> Unit = {},
) {
    var pickingStartTab by remember { mutableStateOf(false) }
    var pickingHomeIdle by remember { mutableStateOf(false) }
    var pickingTabs by remember { mutableStateOf(false) }
    var pickingHome by remember { mutableStateOf(false) }
    if (visible(settings, query, originFilter, "Вкладка после запуска")) {
        SettingsValueRow(
            title = "Вкладка после запуска",
            value = StartTabMode.label(settings.startTabMode),
            description = "Какая вкладка открывается при запуске приложения",
            onClick = { pickingStartTab = true },
        )
    }
    if (visible(settings, query, originFilter, "Время до вкладки «Главное»")) {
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
    if (visible(settings, query, originFilter, "Прокручивать нижние вкладки по кругу")) {
        SettingsSwitch(
            title = "Прокручивать нижние вкладки по кругу",
            subtitle = "Если выключить, нижняя полоса останавливается на первой и последней вкладке",
            originKey = SettingsProfiles.CYCLIC_TABS,
            checked = settings.cyclicBottomTabs,
            onChecked = onCyclicTabs,
            showPerformanceImpact = false,
        )
    }
    if (separateSwitches) {
        if (visible(settings, query, originFilter, "Вкладки", *HiddenTabs.HIDEABLE.map { it.second }.toTypedArray())) {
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
        }
        if (visible(settings, query, originFilter, "Блоки вкладки «Главное»", *HomeSections.ALL.map { it.second }.toTypedArray())) {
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
        }
    } else {
        if (visible(settings, query, originFilter, "Вкладки", *HiddenTabs.HIDEABLE.map { it.second }.toTypedArray())) {
            Row(Modifier.fillMaxWidth().clickable { pickingTabs = true }.padding(vertical = 12.dp)) {
                Column(Modifier.weight(1f)) {
                    SettingsTitleRow("Вкладки")
                    Text("Какие нижние вкладки показывать", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    SettingsPerformanceHint("Вкладки")
                }
            }
        }
        if (visible(settings, query, originFilter, "Блоки вкладки «Главное»", *HomeSections.ALL.map { it.second }.toTypedArray())) {
            Row(Modifier.fillMaxWidth().clickable { pickingHome = true }.padding(vertical = 12.dp)) {
                Column(Modifier.weight(1f)) {
                    SettingsTitleRow("Блоки вкладки «Главное»")
                    Text("Какие разделы показывать на вкладке «Главное»", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    SettingsPerformanceHint("Блоки вкладки «Главное»")
                }
            }
        }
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
    if (pickingTabs) {
        AlertDialog(
            onDismissRequest = { pickingTabs = false },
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
            confirmButton = { TextButton(onClick = { pickingTabs = false }) { Text("Закрыть") } },
        )
    }
    if (pickingHome) {
        AlertDialog(
            onDismissRequest = { pickingHome = false },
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
            confirmButton = { TextButton(onClick = { pickingHome = false }) { Text("Закрыть") } },
        )
    }
}

@Composable
internal fun LibrarySettingsItems(
    settings: AppSettings,
    scanning: Boolean,
    libraryFolders: List<String>,
    librarySummary: String,
    unavailableSongCount: Int,
    stationsTabVisible: Boolean,
    query: String = "",
    originFilter: String = "",
    onScanOnStart: (Boolean) -> Unit,
    onRescan: () -> Unit,
    onToggleLibraryFolder: (String, Boolean) -> Unit,
    onMinLibraryDuration: (Int) -> Unit,
    onShowUnavailable: (Boolean) -> Unit,
    onOpenUnavailable: () -> Unit,
    libraryFolderSongCounts: Map<String, Pair<Int, Int>> = emptyMap(),
) {
    var pickingFolders by remember { mutableStateOf(false) }
    var minDurationText by remember { mutableStateOf(settings.minLibraryDurationSec.toString()) }
    LaunchedEffect(settings.minLibraryDurationSec) {
        if (LibraryMinDuration.parseSeconds(minDurationText) != settings.minLibraryDurationSec) {
            minDurationText = settings.minLibraryDurationSec.toString()
        }
    }
    if (librarySummary.isNotBlank() && visible(settings, query, originFilter, "Сводка библиотеки", librarySummary, "Библиотека")) {
        MarqueeText(
            librarySummary,
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
    if (visible(settings, query, originFilter, "Сканировать при запуске")) {
        SettingsSwitch(
            title = "Сканировать при запуске",
            subtitle = "Искать новые аудиофайлы после выдачи доступа",
            checked = settings.scanLibraryOnStart,
            onChecked = onScanOnStart,
        )
    }
    if (visible(settings, query, originFilter, "Обновить библиотеку")) {
        TextButton(onClick = onRescan, enabled = !scanning) {
            FitText(if (scanning) "Сканирование…" else "Обновить библиотеку")
        }
        if (scanning) {
            Text(
                "Недоступно, потому что идёт сканирование библиотеки.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
    if (visible(settings, query, originFilter, "Папки библиотеки")) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = { pickingFolders = true }, enabled = !scanning) {
                FitText(
                    "Папки библиотеки",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = if (SettingsOrigin.layer(settings, SettingsOrigin.FOLDERS) == SettingsLayer.USER) {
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
    }
    if (visible(settings, query, originFilter, "Минимальная длительность")) {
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
    if (visible(settings, query, originFilter, "Показывать недоступные песни")) {
        SettingsSwitch(
            title = "Показывать недоступные песни",
            subtitle = "Если выключено, песни без доступного файла скрыты из списков",
            checked = settings.showUnavailableSongs,
            onChecked = onShowUnavailable,
        )
    }
    if (stationsTabVisible && unavailableSongCount > 0 && visible(settings, query, originFilter, "Недоступные песни")) {
        SettingsValueRow(
            title = "Недоступные песни",
            value = unavailableSongCount.toString(),
            description = "Открыть станцию «Недоступные песни»",
            onClick = onOpenUnavailable,
        )
    }
    if (pickingFolders) {
        AlertDialog(
            onDismissRequest = { pickingFolders = false },
            title = { Text("Папки библиотеки") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    LibraryFolderSwitches(
                        settings = settings,
                        scanning = scanning,
                        libraryFolders = libraryFolders,
                        libraryFolderSongCounts = libraryFolderSongCounts,
                        onToggleLibraryFolder = onToggleLibraryFolder,
                    )
                }
            },
            confirmButton = { TextButton(onClick = { pickingFolders = false }) { Text("Закрыть") } },
        )
    }
}

@Composable
internal fun LibraryFolderSwitches(
    settings: AppSettings,
    scanning: Boolean,
    libraryFolders: List<String>,
    libraryFolderSongCounts: Map<String, Pair<Int, Int>>,
    onToggleLibraryFolder: (String, Boolean) -> Unit,
) {
    if (libraryFolders.isEmpty()) Text("Папки появятся после сканирования библиотеки")
    libraryFolders.forEach { folder ->
        val included = Folders.folderIncluded(folder, settings.excludedLibraryFolders)
        val blocked = !included && settings.excludedLibraryFolders.any { excluded ->
            val root = Folders.normalize(excluded)
            folder != root && folder.startsWith("$root/")
        }
        val counts = libraryFolderSongCounts[folder]
        SettingsSwitch(
            title = Folders.name(folder),
            subtitle = folder,
            detail = counts?.let { Folders.settingsCountLabel(it.first, it.second) }.orEmpty(),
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

@Composable
internal fun ControlsSettingsItems(
    settings: AppSettings,
    query: String = "",
    originFilter: String = "",
    onKeepScreen: (String) -> Unit,
    onPauseOnBackground: (Boolean) -> Unit,
    onStopOnClose: (Boolean) -> Unit,
    onVolumeKeysSkip: (Boolean) -> Unit,
    onHapticFeedback: (Boolean) -> Unit,
) {
    var pickingKeepScreen by remember { mutableStateOf(false) }
    if (visible(settings, query, originFilter, "Не гасить экран", "Отключено", "Пока играет песня", "Пока открыто приложение")) {
        SettingsValueRow(
            title = "Не гасить экран",
            value = KeepScreenMode.label(settings.keepScreenMode),
            description = "Когда экран остаётся включённым: никогда, пока играет песня или пока открыто приложение",
            onClick = { pickingKeepScreen = true },
        )
    }
    if (visible(settings, query, originFilter, "Пауза при сворачивании приложения")) {
        SettingsSwitch(
            title = "Пауза при сворачивании приложения",
            subtitle = "Если свернуть приложение, музыка ставится на паузу",
            checked = settings.pauseOnBackground,
            onChecked = onPauseOnBackground,
        )
    }
    if (visible(settings, query, originFilter, "Прекращать воспроизведение при закрытии приложения")) {
        SettingsSwitch(
            title = "Прекращать воспроизведение при закрытии приложения",
            subtitle = "Если включено, закрытие полностью завершает приложение и освобождает плеер",
            checked = settings.stopPlaybackOnClose,
            onChecked = onStopOnClose,
        )
    }
    if (visible(settings, query, originFilter, "Кнопки громкости переключают песни при выключенном экране")) {
        SettingsSwitch(
            title = "Кнопки громкости переключают песни при выключенном экране",
            subtitle = "Пока экран включён, кнопки по-прежнему меняют громкость",
            checked = settings.volumeKeysSkipWhenScreenOff,
            onChecked = onVolumeKeysSkip,
        )
    }
    if (visible(settings, query, originFilter, "Короткая вибрация")) {
        SettingsSwitch(
            title = "Короткая вибрация",
            subtitle = "Короткий отклик при оценке, закреплении и частых действиях",
            checked = settings.hapticFeedback,
            onChecked = onHapticFeedback,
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
}

@Composable
internal fun BackupSettingsItems(
    settings: AppSettings,
    query: String = "",
    originFilter: String = "",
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
) {
    var confirmRestore by remember { mutableStateOf(false) }
    var confirmMerge by remember { mutableStateOf(false) }
    var confirmRestoreSettings by remember { mutableStateOf(false) }
    var confirmResetDatabase by remember { mutableStateOf(false) }
    if (visible(settings, query, originFilter, "Сохранить копию базы")) {
        TextButton(onClick = onBackup) { FitText("Сохранить копию базы") }
    }
    if (visible(settings, query, originFilter, "Поделиться базой")) {
        TextButton(onClick = onShareBackup) { FitText("Поделиться базой") }
    }
    if (visible(settings, query, originFilter, "Восстановить копию базы")) {
        TextButton(onClick = { confirmRestore = true }) { FitText("Восстановить копию базы") }
    }
    if (visible(settings, query, originFilter, "Объединить копию базы")) {
        TextButton(onClick = { confirmMerge = true }) { FitText("Объединить копию базы") }
    }
    if (visible(settings, query, originFilter, "Восстановить настройки из копии")) {
        TextButton(onClick = { confirmRestoreSettings = true }) { FitText("Восстановить настройки из копии") }
    }
    if (visible(settings, query, originFilter, "Напоминать сохранить копию базы", "Создание тегов", "Назначение тегов", "Снятие тегов", "Создание очередей", "Удаление очередей")) {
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
    if (visible(settings, query, originFilter, "Сбросить базу")) {
        TextButton(onClick = { confirmResetDatabase = true }) { FitText("Сбросить базу") }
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
    if (confirmResetDatabase) {
        AlertDialog(
            onDismissRequest = { confirmResetDatabase = false },
            title = { Text("Сбросить базу?") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Text("Все теги, оценки, очереди, станции и остальные данные базы пропадут. Настройки останутся. Музыкальные файлы не изменятся.")
                    Spacer(Modifier.height(8.dp))
                    TextButton(onClick = onBackup, modifier = Modifier.fillMaxWidth().testTag("reset-db-save")) { FitText("Сохранить базу") }
                    TextButton(onClick = onShareBackup, modifier = Modifier.fillMaxWidth().testTag("reset-db-share")) { FitText("Поделиться базой") }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    confirmResetDatabase = false
                    onResetDatabase()
                }) { Text("Сбросить") }
            },
            dismissButton = { TextButton(onClick = { confirmResetDatabase = false }) { Text("Отмена") } },
        )
    }
}

@Composable
internal fun StatsSettingsItems(
    settings: AppSettings,
    weekStats: ListenSummary,
    monthStats: ListenSummary,
    query: String = "",
    originFilter: String = "",
    onClearListenStats: () -> Unit,
) {
    var confirm by remember { mutableStateOf(false) }
    if (visible(settings, query, originFilter, "Статистика", "За неделю", "За месяц", "Исполнители", "Теги", "Прослушано")) {
        ListenStatsBlock("За неделю", weekStats)
        ListenStatsBlock("За месяц", monthStats)
    }
    if (visible(settings, query, originFilter, "Создано тегов", "Назначено тегов", "Снято тегов", "Создано очередей", "Создано станций", "Действия")) {
        LibraryActionStatsBlock(settings)
    }
    if (visible(settings, query, originFilter, "Сбросить статистику прослушивания", "Статистика")) {
        TextButton(onClick = { confirm = true }) { FitText("Сбросить статистику прослушивания") }
    }
    if (confirm) {
        ConfirmDialog(
            title = "Сбросить статистику прослушивания?",
            text = "Время прослушивания, частые исполнители и свои теги за неделю и месяц будут очищены. Счётчики созданных тегов и очередей останутся.",
            confirmLabel = "Сбросить",
            onDismiss = { confirm = false },
            onConfirm = {
                confirm = false
                onClearListenStats()
            },
        )
    }
}

@Composable
internal fun AboutSettingsItems(
    settings: AppSettings,
    appVersion: String,
    includeGuideAndRepository: Boolean,
    query: String = "",
    originFilter: String = "",
    onOpenChangelog: () -> Unit,
    onOpenLatestRelease: () -> Unit,
    onOpenRepository: () -> Unit = {},
    onOpenGuide: () -> Unit = {},
    onReplayIntro: () -> Unit,
) {
    if (visible(settings, query, originFilter, "Версия")) {
        Text(
            "Версия $appVersion",
            modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenChangelog).padding(vertical = 12.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
    if (visible(settings, query, originFilter, "Ссылка на последнюю версию приложения")) {
        TextButton(onClick = onOpenLatestRelease) { FitText("Ссылка на последнюю версию приложения") }
    }
    if (includeGuideAndRepository && visible(settings, query, originFilter, "Репозиторий приложения")) {
        TextButton(onClick = onOpenRepository) { FitText("Репозиторий приложения") }
    }
    if (includeGuideAndRepository && visible(settings, query, originFilter, "Руководство")) {
        TextButton(onClick = onOpenGuide) { FitText("Руководство") }
    }
    if (visible(settings, query, originFilter, "Показать вступительное сообщение")) {
        TextButton(onClick = onReplayIntro) { FitText("Показать вступительное сообщение") }
    }
}

@Composable
private fun FadeChoiceDialog(
    title: String,
    description: String,
    selected: Long,
    onSelect: (Long) -> Unit,
    onDismiss: () -> Unit,
) {
    SettingsChoiceDialog(
        title = title,
        description = description,
        options = SleepTimer.FADE_OPTIONS_MS,
        selected = SleepTimer.normalizeFadeMs(selected),
        label = SleepTimer::fadeLabel,
        onSelect = {
            onSelect(it)
            onDismiss()
        },
        onDismiss = onDismiss,
    )
}

private fun visible(settings: AppSettings, query: String, originFilter: String, vararg parts: String): Boolean =
    settingsItemVisible(settings, query, originFilter, *parts)

