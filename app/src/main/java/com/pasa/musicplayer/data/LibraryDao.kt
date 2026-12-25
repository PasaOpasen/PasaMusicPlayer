package com.pasa.musicplayer.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction

@Dao
interface LibraryDao {
    @Query("SELECT * FROM songs")
    suspend fun songs(): List<SongEntity>

    @Query("SELECT * FROM tags")
    suspend fun tags(): List<TagEntity>

    @Query("SELECT * FROM song_tags")
    suspend fun songTags(): List<SongTagEntity>

    @Query("SELECT * FROM playlists")
    suspend fun playlists(): List<PlaylistEntity>

    @Query("SELECT * FROM playlist_songs ORDER BY playlistId, position")
    suspend fun playlistSongs(): List<PlaylistSongEntity>

    @Query("SELECT * FROM queues ORDER BY sortOrder, id")
    suspend fun queues(): List<QueueEntity>

    @Query("SELECT * FROM queue_songs ORDER BY queueId, position")
    suspend fun queueSongs(): List<QueueSongEntity>

    @Query("SELECT * FROM stations ORDER BY sortOrder, id")
    suspend fun stations(): List<StationEntity>

    @Query("SELECT * FROM station_songs ORDER BY stationId, position")
    suspend fun stationSongs(): List<StationSongEntity>

    @Query("SELECT * FROM meta")
    suspend fun meta(): List<MetaEntity>

    @Query("UPDATE queues SET currentIndex = :currentIndex, positionMs = :positionMs WHERE id = :id")
    suspend fun updateQueueProgress(id: Int, currentIndex: Int, positionMs: Long)

    @Query("UPDATE stations SET currentIndex = :currentIndex, positionMs = :positionMs WHERE id = :id")
    suspend fun updateStationProgress(id: Long, currentIndex: Int, positionMs: Long)

    @Query("DELETE FROM queue_songs WHERE queueId = :queueId")
    suspend fun clearQueueSongs(queueId: Int)

    @Query("DELETE FROM station_songs WHERE stationId = :stationId")
    suspend fun clearStationSongs(stationId: Long)

    @Query("DELETE FROM song_tags WHERE songId IN (:songIds)")
    suspend fun clearSongTags(songIds: List<Long>)

    @Query("DELETE FROM songs")
    suspend fun clearSongs()

    @Query("DELETE FROM tags")
    suspend fun clearTags()

    @Query("DELETE FROM song_tags")
    suspend fun clearSongTags()

    @Query("DELETE FROM playlists")
    suspend fun clearPlaylists()

    @Query("DELETE FROM playlist_songs")
    suspend fun clearPlaylistSongs()

    @Query("DELETE FROM queues")
    suspend fun clearQueues()

    @Query("DELETE FROM queue_songs")
    suspend fun clearQueueSongs()

    @Query("DELETE FROM stations")
    suspend fun clearStations()

    @Query("DELETE FROM station_songs")
    suspend fun clearStationSongs()

    @Query("DELETE FROM meta")
    suspend fun clearMeta()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSongs(items: List<SongEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTags(items: List<TagEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSongTags(items: List<SongTagEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylists(items: List<PlaylistEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylistSongs(items: List<PlaylistSongEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQueues(items: List<QueueEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQueueSongs(items: List<QueueSongEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStations(items: List<StationEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStationSongs(items: List<StationSongEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeta(items: List<MetaEntity>)

    @Transaction
    suspend fun replaceAll(
        songs: List<SongEntity>,
        tags: List<TagEntity>,
        songTags: List<SongTagEntity>,
        playlists: List<PlaylistEntity>,
        playlistSongs: List<PlaylistSongEntity>,
        queues: List<QueueEntity>,
        queueSongs: List<QueueSongEntity>,
        stations: List<StationEntity>,
        stationSongs: List<StationSongEntity>,
        meta: List<MetaEntity>,
    ) {
        clearSongTags()
        clearPlaylistSongs()
        clearQueueSongs()
        clearStationSongs()
        clearSongs()
        clearTags()
        clearPlaylists()
        clearQueues()
        clearStations()
        clearMeta()
        insertSongs(songs)
        insertTags(tags)
        insertSongTags(songTags)
        insertPlaylists(playlists)
        insertPlaylistSongs(playlistSongs)
        insertQueues(queues)
        insertQueueSongs(queueSongs)
        insertStations(stations)
        insertStationSongs(stationSongs)
        insertMeta(meta)
    }

    @Transaction
    suspend fun replaceQueueSongs(queue: QueueEntity, songs: List<QueueSongEntity>) {
        insertQueues(listOf(queue))
        clearQueueSongs(queue.id)
        insertQueueSongs(songs)
    }

    @Transaction
    suspend fun replaceStationSongs(station: StationEntity, songs: List<StationSongEntity>) {
        insertStations(listOf(station))
        clearStationSongs(station.id)
        insertStationSongs(songs)
    }

    @Transaction
    suspend fun replaceSongTags(songIds: List<Long>, tags: List<SongTagEntity>) {
        songIds.chunked(400).forEach { chunk ->
            if (chunk.isNotEmpty()) clearSongTags(chunk)
        }
        insertSongTags(tags)
    }
}
