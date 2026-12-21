package com.pasa.musicplayer.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlaylistPlay
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.pasa.musicplayer.domain.PlaybackQueue
import com.pasa.musicplayer.domain.Playlist
import com.pasa.musicplayer.domain.Song
import com.pasa.musicplayer.domain.RatingTags
import com.pasa.musicplayer.domain.Tag

private enum class Tab(val route: String, val label: String) {
    Library("library", "Песни"),
    Playlists("playlists", "Плейлисты"),
    Tags("tags", "Теги"),
    Queues("queues", "Очереди"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PasaMusicRoot(viewModel: PlayerViewModel = viewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: Tab.Library.route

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
        val permissions = buildList {
            if (Build.VERSION.SDK_INT >= 33) {
                add(Manifest.permission.READ_MEDIA_AUDIO)
                add(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                add(Manifest.permission.READ_EXTERNAL_STORAGE)
            }
        }
        permissionLauncher.launch(permissions.toTypedArray())
    }

    LaunchedEffect(state.message) {
        val message = state.message ?: return@LaunchedEffect
        snackbar.showSnackbar(message)
        viewModel.consumeMessage()
    }

    var songForActions by remember { mutableStateOf<Song?>(null) }
    var songForTags by remember { mutableStateOf<Song?>(null) }
    var songForPlaylist by remember { mutableStateOf<Song?>(null) }
    var songForQueue by remember { mutableStateOf<Song?>(null) }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                title = { Text("Pasa Music") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
        bottomBar = {
            Column {
                MiniPlayer(state = state, viewModel = viewModel)
                NavigationBar {
                    Tab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute.startsWith(tab.route),
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(Tab.Library.route) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = when (tab) {
                                        Tab.Library -> Icons.Default.LibraryMusic
                                        Tab.Playlists -> Icons.Default.PlaylistPlay
                                        Tab.Tags -> Icons.Default.Tag
                                        Tab.Queues -> Icons.Default.QueueMusic
                                    },
                                    contentDescription = tab.label,
                                )
                            },
                            label = { Text(tab.label) },
                        )
                    }
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Tab.Library.route,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            composable(Tab.Library.route) {
                LibraryScreen(
                    state = state,
                    viewModel = viewModel,
                    onSongClick = { song -> viewModel.playSongs(state.visibleSongs, song.id) },
                    onSongMenu = { songForActions = it },
                )
            }
            composable(Tab.Playlists.route) {
                PlaylistsScreen(
                    state = state,
                    viewModel = viewModel,
                    onOpen = { navController.navigate("playlist/${it.id}") },
                )
            }
            composable(
                route = "playlist/{id}",
                arguments = listOf(navArgument("id") { type = NavType.LongType }),
            ) { entry ->
                val id = entry.arguments?.getLong("id") ?: return@composable
                PlaylistDetailScreen(
                    playlistId = id,
                    state = state,
                    viewModel = viewModel,
                    onSongClick = { song ->
                        viewModel.playSongs(state.playlistSongs[id].orEmpty(), song.id)
                    },
                    onSongMenu = { songForActions = it },
                )
            }
            composable(Tab.Tags.route) {
                TagsScreen(state = state, viewModel = viewModel)
            }
            composable(Tab.Queues.route) {
                QueuesScreen(
                    state = state,
                    viewModel = viewModel,
                    onOpen = { navController.navigate("queue/${it.id}") },
                )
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
                    onSongMenu = { songForActions = it },
                )
            }
        }
    }

    songForActions?.let { song ->
        SongActionsDialog(
            song = song,
            onDismiss = { songForActions = null },
            onPlay = {
                viewModel.playSongs(listOf(song), song.id)
                songForActions = null
            },
            onEnqueue = {
                viewModel.enqueue(song.id)
                songForActions = null
            },
            onAddToQueue = {
                songForQueue = song
                songForActions = null
            },
            onAddToPlaylist = {
                songForPlaylist = song
                songForActions = null
            },
            onEditTags = {
                songForTags = song
                songForActions = null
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
                viewModel.createTag(name)
            },
        )
    }

    songForPlaylist?.let { song ->
        PickPlaylistDialog(
            playlists = state.playlists,
            onDismiss = { songForPlaylist = null },
            onPick = { playlist ->
                viewModel.addSongToPlaylist(playlist.id, song.id)
                songForPlaylist = null
            },
        )
    }

    songForQueue?.let { song ->
        PickQueueDialog(
            queues = state.queues,
            onDismiss = { songForQueue = null },
            onPick = { queue ->
                viewModel.enqueueTo(queue.id, song.id)
                songForQueue = null
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LibraryScreen(
    state: PlayerUiState,
    viewModel: PlayerViewModel,
    onSongClick: (Song) -> Unit,
    onSongMenu: (Song) -> Unit,
) {
    var minText by remember { mutableStateOf("") }
    var maxText by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize()) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            OutlinedTextField(
                value = state.filter.titleQuery,
                onValueChange = viewModel::updateTitleQuery,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Поиск по названию") },
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = minText,
                    onValueChange = {
                        minText = it
                        viewModel.updateDurationBounds(parseMinutesToMs(it), parseMinutesToMs(maxText))
                    },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    label = { Text("От, мин") },
                )
                OutlinedTextField(
                    value = maxText,
                    onValueChange = {
                        maxText = it
                        viewModel.updateDurationBounds(parseMinutesToMs(minText), parseMinutesToMs(it))
                    },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    label = { Text("До, мин") },
                )
            }
            Spacer(Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                state.tags.forEach { tag ->
                    FilterChip(
                        selected = tag.id in state.filter.requiredTagIds,
                        onClick = { viewModel.toggleFilterTag(tag.id) },
                        label = { Text(tag.name) },
                    )
                }
            }
            TextButton(onClick = {
                minText = ""
                maxText = ""
                viewModel.clearFilters()
            }) {
                Text("Сбросить фильтры")
            }
        }

        when {
            !state.permissionGranted -> EmptyHint("Нужен доступ к аудиофайлам на устройстве")
            state.loading -> EmptyHint("Загрузка…")
            state.songs.isEmpty() -> EmptyHint("На устройстве не найдено музыки")
            state.visibleSongs.isEmpty() -> EmptyHint("Нет песен по текущему фильтру")
            else -> SongList(
                songs = state.visibleSongs,
                songTags = state.songTags,
                onSongClick = onSongClick,
                onSongMenu = onSongMenu,
            )
        }
    }
}

@Composable
private fun PlaylistsScreen(
    state: PlayerUiState,
    viewModel: PlayerViewModel,
    onOpen: (Playlist) -> Unit,
) {
    var creating by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxSize()) {
        if (state.playlists.isEmpty()) {
            EmptyHint("Плейлистов пока нет")
        } else {
            LazyColumn(contentPadding = PaddingValues(bottom = 88.dp)) {
                items(state.playlists, key = { it.id }) { playlist ->
                    val count = state.playlistSongs[playlist.id].orEmpty().size
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpen(playlist) }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(playlist.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "$count песен",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(onClick = { viewModel.deletePlaylist(playlist.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Удалить")
                        }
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
            Icon(Icons.Default.Add, contentDescription = "Создать плейлист")
        }
    }
    if (creating) {
        NameDialog(
            title = "Новый плейлист",
            onDismiss = { creating = false },
            onConfirm = {
                viewModel.createPlaylist(it)
                creating = false
            },
        )
    }
}

@Composable
private fun PlaylistDetailScreen(
    playlistId: Long,
    state: PlayerUiState,
    viewModel: PlayerViewModel,
    onSongClick: (Song) -> Unit,
    onSongMenu: (Song) -> Unit,
) {
    val playlist = state.playlists.firstOrNull { it.id == playlistId }
    val songs = state.playlistSongs[playlistId].orEmpty()
    var renaming by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(playlist?.name ?: "Плейлист", style = MaterialTheme.typography.titleLarge)
                Text("${songs.size} песен", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            TextButton(onClick = { renaming = true }) { Text("Имя") }
            TextButton(onClick = { viewModel.playPlaylist(playlistId) }) { Text("Играть") }
        }
        if (songs.isEmpty()) {
            EmptyHint("Добавьте песни из библиотеки")
        } else {
            SongList(
                songs = songs,
                songTags = state.songTags,
                onSongClick = onSongClick,
                onSongMenu = onSongMenu,
                extraAction = { song ->
                    IconButton(onClick = { viewModel.removeSongFromPlaylist(playlistId, song.id) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Убрать")
                    }
                },
            )
        }
    }
    if (renaming && playlist != null) {
        NameDialog(
            title = "Переименовать плейлист",
            initial = playlist.name,
            onDismiss = { renaming = false },
            onConfirm = {
                viewModel.renamePlaylist(playlist.id, it)
                renaming = false
            },
        )
    }
}

@Composable
private fun TagsScreen(state: PlayerUiState, viewModel: PlayerViewModel) {
    var creating by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxSize()) {
        LazyColumn(contentPadding = PaddingValues(bottom = 88.dp, top = 8.dp)) {
            items(state.tags, key = { it.id }) { tag ->
                val count = state.songTags.values.count { tags -> tags.any { it.id == tag.id } }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(tag.name, style = MaterialTheme.typography.titleMedium)
                        Text(
                            when {
                                tag.isAutomatic -> "автоматический · $count песен"
                                RatingTags.isRatingTag(tag.name) -> "оценка · $count песен"
                                else -> "$count песен"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (!tag.isSystem) {
                        IconButton(onClick = { viewModel.deleteTag(tag.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Удалить тег")
                        }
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
}

@Composable
private fun QueuesScreen(
    state: PlayerUiState,
    viewModel: PlayerViewModel,
    onOpen: (PlaybackQueue) -> Unit,
) {
    LazyColumn {
        items(state.queues, key = { it.id }) { queue ->
            val active = queue.id == state.activeQueueId
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpen(queue) }
                    .background(
                        if (active) MaterialTheme.colorScheme.surfaceVariant
                        else MaterialTheme.colorScheme.background,
                    )
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(queue.name, style = MaterialTheme.typography.titleMedium)
                    Text(
                        buildString {
                            append("${queue.songIds.size} песен")
                            if (active) append(" · активна")
                            if (queue.songIds.isNotEmpty()) {
                                append(" · ${formatDuration(queue.positionMs)}")
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                TextButton(onClick = { viewModel.playQueue(queue.id) }) {
                    Text(if (active) "Слушать" else "Включить")
                }
            }
        }
    }
}

@Composable
private fun QueueDetailScreen(
    queueId: Int,
    state: PlayerUiState,
    viewModel: PlayerViewModel,
    onSongMenu: (Song) -> Unit,
) {
    val queue = state.queues.firstOrNull { it.id == queueId }
    val songs = queue?.songIds.orEmpty().mapNotNull { id -> state.songs.firstOrNull { it.id == id } }
    var renaming by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(queue?.name ?: "Очередь", style = MaterialTheme.typography.titleLarge)
                Text(
                    if (queueId == state.activeQueueId) "Активная очередь" else "Можно переключиться без потери прогресса",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            TextButton(onClick = { renaming = true }) { Text("Имя") }
            TextButton(onClick = { viewModel.playQueue(queueId) }) { Text("Включить") }
        }
        Row(Modifier.padding(horizontal = 8.dp)) {
            TextButton(onClick = { viewModel.clearQueue(queueId) }) { Text("Очистить") }
        }
        if (songs.isEmpty()) {
            EmptyHint("Очередь пуста")
        } else {
            SongList(
                songs = songs,
                songTags = state.songTags,
                onSongClick = { song -> viewModel.playQueueSong(queueId, song.id) },
                onSongMenu = onSongMenu,
                extraAction = { song ->
                    IconButton(onClick = { viewModel.removeFromQueue(queueId, song.id) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Убрать")
                    }
                },
            )
        }
    }
    if (renaming && queue != null) {
        NameDialog(
            title = "Имя очереди",
            initial = queue.name,
            onDismiss = { renaming = false },
            onConfirm = {
                viewModel.renameQueue(queue.id, it)
                renaming = false
            },
        )
    }
}

@Composable
private fun SongList(
    songs: List<Song>,
    songTags: Map<Long, List<Tag>>,
    onSongClick: (Song) -> Unit,
    onSongMenu: (Song) -> Unit,
    extraAction: (@Composable (Song) -> Unit)? = null,
) {
    LazyColumn {
        items(songs, key = { it.id }) { song ->
            SongRow(
                song = song,
                tags = songTags[song.id].orEmpty(),
                onClick = { onSongClick(song) },
                onMenu = { onSongMenu(song) },
                extraAction = extraAction,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SongRow(
    song: Song,
    tags: List<Tag>,
    onClick: () -> Unit,
    onMenu: () -> Unit,
    extraAction: (@Composable (Song) -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(song.title, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                "${song.artist} · ${formatDuration(song.durationMs)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (tags.isNotEmpty()) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    tags.take(4).forEach { tag ->
                        AssistChip(onClick = {}, label = { Text(tag.name) })
                    }
                }
            }
        }
        extraAction?.invoke(song)
        IconButton(onClick = onMenu) {
            Icon(Icons.Default.MoreVert, contentDescription = "Действия")
        }
    }
}

@Composable
private fun MiniPlayer(state: PlayerUiState, viewModel: PlayerViewModel) {
    val song = state.currentSong ?: return
    Column(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(song.title, maxLines = 1, overflow = TextOverflow.Ellipsis)
                val queueName = state.queues.firstOrNull { it.id == state.activeQueueId }?.name.orEmpty()
                Text(
                    "${song.artist} · $queueName",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(onClick = viewModel::skipPrevious) {
                Icon(Icons.Default.SkipPrevious, contentDescription = "Назад")
            }
            IconButton(onClick = viewModel::togglePlayPause) {
                Icon(
                    if (state.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = "Пуск",
                )
            }
            IconButton(onClick = viewModel::skipNext) {
                Icon(Icons.Default.SkipNext, contentDescription = "Дальше")
            }
        }
        val duration = state.durationMs.coerceAtLeast(1L).toFloat()
        Slider(
            value = state.positionMs.coerceIn(0L, state.durationMs.coerceAtLeast(0L)).toFloat(),
            onValueChange = { viewModel.seekTo(it.toLong()) },
            valueRange = 0f..duration,
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(formatDuration(state.positionMs), style = MaterialTheme.typography.labelSmall)
            Text(formatDuration(state.durationMs), style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun SongActionsDialog(
    song: Song,
    onDismiss: () -> Unit,
    onPlay: () -> Unit,
    onEnqueue: () -> Unit,
    onAddToQueue: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onEditTags: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(song.title) },
        text = {
            Column {
                TextButton(onClick = onPlay) { Text("Играть") }
                TextButton(onClick = onEnqueue) { Text("В текущую очередь") }
                TextButton(onClick = onAddToQueue) { Text("В выбранную очередь") }
                TextButton(onClick = onAddToPlaylist) { Text("В плейлист") }
                TextButton(onClick = onEditTags) { Text("Теги") }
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
                    allTags.forEach { tag ->
                        FilterChip(
                            selected = tag.id in assigned,
                            onClick = {
                                if (!tag.isAutomatic) onToggle(tag, tag.id !in assigned)
                            },
                            enabled = !tag.isAutomatic,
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
        confirmButton = { TextButton(onClick = onDismiss) { Text("Готово") } },
    )
}

@Composable
private fun PickPlaylistDialog(
    playlists: List<Playlist>,
    onDismiss: () -> Unit,
    onPick: (Playlist) -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Добавить в плейлист") },
        text = {
            if (playlists.isEmpty()) {
                Text("Сначала создайте плейлист")
            } else {
                Column {
                    playlists.forEach { playlist ->
                        Text(
                            playlist.name,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onPick(playlist) }
                                .padding(vertical = 10.dp),
                        )
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Закрыть") } },
    )
}

@Composable
private fun PickQueueDialog(
    queues: List<PlaybackQueue>,
    onDismiss: () -> Unit,
    onPick: (PlaybackQueue) -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Добавить в очередь") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                queues.forEach { queue ->
                    Text(
                        queue.name,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onPick(queue) }
                            .padding(vertical = 10.dp),
                    )
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Закрыть") } },
    )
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
private fun EmptyHint(text: String) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
