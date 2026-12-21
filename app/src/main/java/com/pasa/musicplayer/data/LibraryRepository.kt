package com.pasa.musicplayer.data

import com.pasa.musicplayer.domain.LibrarySnapshot
import com.pasa.musicplayer.domain.MusicLibrary
import com.pasa.musicplayer.domain.PlaybackQueue
import com.pasa.musicplayer.domain.Playlist
import com.pasa.musicplayer.domain.Song
import com.pasa.musicplayer.domain.Tag
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class LibraryRepository(
    private val dao: LibraryDao,
    private val scanner: MediaStoreScanner,
) {
    private val mutex = Mutex()
    private val library = MusicLibrary()
    private var loaded = false

    suspend fun load() = mutex.withLock {
        if (loaded) return
        withContext(Dispatchers.IO) {
            val snapshot = readSnapshot()
            if (snapshot != null) {
                library.restore(snapshot)
            }
        }
        persistLocked()
        loaded = true
    }

    suspend fun rescan(): List<Song> = mutate {
        val scanned = withContext(Dispatchers.IO) { scanner.scan() }
        library.replaceSongs(scanned)
        library.songs()
    }

    suspend fun snapshot(): LibrarySnapshot = mutex.withLock { library.snapshot() }

    suspend fun songs(): List<Song> = mutex.withLock { library.songs() }

    suspend fun tags(): List<Tag> = mutex.withLock { library.tags() }

    suspend fun tagsForSong(songId: Long) = mutex.withLock { library.tagsForSong(songId) }

    suspend fun playlists(): List<Playlist> = mutex.withLock { library.playlists() }

    suspend fun songsInPlaylist(playlistId: Long) = mutex.withLock { library.songsInPlaylist(playlistId) }

    suspend fun queues(): List<PlaybackQueue> = mutex.withLock { library.queues() }

    suspend fun activeQueue(): PlaybackQueue = mutex.withLock { library.activeQueue() }

    suspend fun createTag(name: String) = mutate { library.createTag(name) }

    suspend fun renameTag(tagId: Long, name: String) = mutate { library.renameTag(tagId, name) }

    suspend fun deleteTag(tagId: Long) = mutate { library.deleteTag(tagId) }

    suspend fun songsWithTag(tagId: Long) = mutex.withLock { library.songsWithTag(tagId) }

    suspend fun addTagToSong(songId: Long, tagId: Long) = mutate { library.addTagToSong(songId, tagId) }

    suspend fun removeTagFromSong(songId: Long, tagId: Long) = mutate {
        library.removeTagFromSong(songId, tagId)
    }

    suspend fun createPlaylist(name: String) = mutate { library.createPlaylist(name) }

    suspend fun renamePlaylist(id: Long, name: String) = mutate { library.renamePlaylist(id, name) }

    suspend fun deletePlaylist(id: Long) = mutate { library.deletePlaylist(id) }

    suspend fun addSongToPlaylist(playlistId: Long, songId: Long) = mutate {
        library.addSongToPlaylist(playlistId, songId)
    }

    suspend fun removeSongFromPlaylist(playlistId: Long, songId: Long) = mutate {
        library.removeSongFromPlaylist(playlistId, songId)
    }

    suspend fun renameQueue(queueId: Int, name: String) = mutate { library.renameQueue(queueId, name) }

    suspend fun replaceQueueSongs(
        queueId: Int,
        songIds: List<Long>,
        startIndex: Int,
        positionMs: Long = 0L,
    ) = mutate { library.replaceQueueSongs(queueId, songIds, startIndex, positionMs) }

    suspend fun enqueue(queueId: Int, songId: Long) = mutate { library.enqueue(queueId, songId) }

    suspend fun removeFromQueue(queueId: Int, songId: Long) = mutate {
        library.removeFromQueue(queueId, songId)
    }

    suspend fun clearQueue(queueId: Int) = mutate { library.clearQueue(queueId) }

    suspend fun shuffleQueue(queueId: Int) = mutate { library.shuffleQueue(queueId) }

    suspend fun exportSongsToQueue(queueId: Int, songIds: List<Long>, replace: Boolean) = mutate {
        library.exportSongsToQueue(queueId, songIds, replace)
    }

    suspend fun savePlaybackProgress(queueId: Int, currentIndex: Int, positionMs: Long) = mutate {
        library.savePlaybackProgress(queueId, currentIndex, positionMs)
    }

    suspend fun switchQueue(targetQueueId: Int, currentIndex: Int, positionMs: Long) = mutate {
        library.switchQueue(targetQueueId, currentIndex, positionMs)
    }

    private suspend fun <T> mutate(block: suspend () -> T): T = mutex.withLock {
        val result = block()
        persistLocked()
        result
    }

    private suspend fun persistLocked() {
        val snapshot = library.snapshot()
        withContext(Dispatchers.IO) { writeSnapshot(snapshot) }
    }

    private suspend fun readSnapshot(): LibrarySnapshot? {
        val songs = dao.songs()
        val tags = dao.tags()
        val queues = dao.queues()
        if (songs.isEmpty() && tags.isEmpty() && queues.isEmpty()) {
            return null
        }
        val songTags = dao.songTags().groupBy({ it.songId }, { it.tagId }).mapValues { it.value.toSet() }
        val playlistSongs = dao.playlistSongs()
            .groupBy { it.playlistId }
            .mapValues { entry -> entry.value.sortedBy { it.position }.map { it.songId } }
        val queueSongs = dao.queueSongs()
            .groupBy { it.queueId }
            .mapValues { entry -> entry.value.sortedBy { it.position }.map { it.songId } }
        val meta = dao.meta().associate { it.key to it.value }
        return LibrarySnapshot(
            songs = songs.map {
                Song(it.id, it.title, it.artist, it.album, it.durationMs, it.uri)
            },
            tags = tags.map { Tag(it.id, it.name, it.isSystem) },
            songTags = songTags,
            playlists = dao.playlists().map { Playlist(it.id, it.name) },
            playlistSongs = playlistSongs,
            queues = (0 until MusicLibrary.QUEUE_COUNT).map { id ->
                val stored = queues.firstOrNull { it.id == id }
                PlaybackQueue(
                    id = id,
                    name = stored?.name ?: MusicLibrary.defaultQueueName(id),
                    songIds = queueSongs[id].orEmpty(),
                    currentIndex = stored?.currentIndex ?: 0,
                    positionMs = stored?.positionMs ?: 0L,
                )
            },
            activeQueueId = meta["activeQueueId"]?.toIntOrNull() ?: 0,
            nextTagId = meta["nextTagId"]?.toLongOrNull() ?: ((tags.maxOfOrNull { it.id } ?: 0L) + 1L),
            nextPlaylistId = meta["nextPlaylistId"]?.toLongOrNull()
                ?: ((dao.playlists().maxOfOrNull { it.id } ?: 0L) + 1L),
        )
    }

    private suspend fun writeSnapshot(snapshot: LibrarySnapshot) {
        dao.replaceAll(
            songs = snapshot.songs.map {
                SongEntity(it.id, it.title, it.artist, it.album, it.durationMs, it.uri)
            },
            tags = snapshot.tags.map { TagEntity(it.id, it.name, it.isSystem) },
            songTags = snapshot.songTags.flatMap { (songId, tagIds) ->
                tagIds.map { SongTagEntity(songId, it) }
            },
            playlists = snapshot.playlists.map { PlaylistEntity(it.id, it.name) },
            playlistSongs = snapshot.playlistSongs.flatMap { (playlistId, songIds) ->
                songIds.mapIndexed { index, songId -> PlaylistSongEntity(playlistId, songId, index) }
            },
            queues = snapshot.queues.map {
                QueueEntity(it.id, it.name, it.currentIndex, it.positionMs)
            },
            queueSongs = snapshot.queues.flatMap { queue ->
                queue.songIds.mapIndexed { index, songId -> QueueSongEntity(queue.id, songId, index) }
            },
            meta = listOf(
                MetaEntity("activeQueueId", snapshot.activeQueueId.toString()),
                MetaEntity("nextTagId", snapshot.nextTagId.toString()),
                MetaEntity("nextPlaylistId", snapshot.nextPlaylistId.toString()),
            ),
        )
    }
}
