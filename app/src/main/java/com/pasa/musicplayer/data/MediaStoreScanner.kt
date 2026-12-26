package com.pasa.musicplayer.data

import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import com.pasa.musicplayer.domain.Folders
import com.pasa.musicplayer.domain.ScanRules
import com.pasa.musicplayer.domain.Song
import com.pasa.musicplayer.domain.SongFingerprint
import com.pasa.musicplayer.domain.SongTitles
import java.io.File
import java.io.FileInputStream
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger

class MediaStoreScanner(private val context: Context) {
    fun scan(
        previous: List<Song> = emptyList(),
        onProgress: (String) -> Unit = {},
    ): List<Song> {
        onProgress("Читаю список аудиофайлов…")
        val drafts = mutableListOf<Draft>()
        val collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val projection = mutableListOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.DISPLAY_NAME,
            MediaStore.Audio.Media.DATA,
            MediaStore.Audio.Media.SIZE,
            MediaStore.Audio.Media.DATE_ADDED,
            MediaStore.Audio.Media.DATE_MODIFIED,
        )
        if (Build.VERSION.SDK_INT >= 29) {
            projection += MediaStore.Audio.Media.RELATIVE_PATH
        }
        val sort = "${MediaStore.Audio.Media.TITLE} COLLATE NOCASE ASC"
        context.contentResolver.query(collection, projection.toTypedArray(), null, null, sort)?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val albumCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val durationCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val displayCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DISPLAY_NAME)
            val dataCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)
            val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.SIZE)
            val addedCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_ADDED)
            val modifiedCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_MODIFIED)
            val relativeCol = if (Build.VERSION.SDK_INT >= 29) {
                cursor.getColumnIndex(MediaStore.Audio.Media.RELATIVE_PATH)
            } else {
                -1
            }
            while (cursor.moveToNext()) {
                val id = cursor.getLong(idCol)
                val rawTitle = cursor.getString(titleCol).orEmpty()
                val rawArtist = cursor.getString(artistCol).orEmpty()
                val title = SongTitles.clean(rawTitle, rawArtist)
                val artist = rawArtist.ifBlank { "Неизвестный исполнитель" }
                val album = cursor.getString(albumCol).orEmpty()
                val duration = cursor.getLong(durationCol).coerceAtLeast(0L)
                val displayName = cursor.getString(displayCol).orEmpty()
                val data = cursor.getString(dataCol).orEmpty()
                val size = cursor.getLong(sizeCol).coerceAtLeast(0L)
                val dateAddedMs = cursor.getLong(addedCol).coerceAtLeast(0L) * 1000L
                val dateModifiedMs = cursor.getLong(modifiedCol).coerceAtLeast(0L) * 1000L
                val relative = if (relativeCol >= 0) cursor.getString(relativeCol).orEmpty() else ""
                val path = when {
                    data.isNotBlank() -> Folders.normalize(data)
                    relative.isNotBlank() -> Folders.normalize("$relative/$displayName")
                    else -> displayName
                }
                val folder = Folders.parent(path).ifEmpty { Folders.normalize(relative) }
                drafts += Draft(
                    mediaStoreId = id,
                    title = title,
                    artist = artist,
                    album = album,
                    durationMs = duration,
                    uri = ContentUris.withAppendedId(collection, id),
                    path = path,
                    folder = folder,
                    data = data,
                    sizeBytes = size,
                    dateAddedMs = dateAddedMs,
                    dateModifiedMs = dateModifiedMs,
                )
            }
        }

        val cached = previous
            .filter { it.fingerprint.isNotBlank() }
            .associateBy { cacheKey(it.mediaStoreId, it.sizeBytes, it.dateModifiedMs) }
        val done = AtomicInteger(0)
        val total = drafts.size
        onProgress("Считаю контрольные суммы: 0 из $total")
        val pool = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors().coerceIn(2, 6))
        return try {
            drafts.map { draft ->
                pool.submit<Song> {
                    val previousSong = cached[cacheKey(draft.mediaStoreId, draft.sizeBytes, draft.dateModifiedMs)]
                    val reused = previousSong?.let {
                        ScanRules.reusableFingerprint(
                            stored = it.fingerprint,
                            storedSize = it.sizeBytes,
                            storedModifiedMs = it.dateModifiedMs,
                            size = draft.sizeBytes,
                            modifiedMs = draft.dateModifiedMs,
                        )
                    }
                    val fingerprint = reused ?: fingerprintOf(draft.uri, draft.data, draft.sizeBytes)
                    val current = done.incrementAndGet()
                    if (current == total || current % 25 == 0) {
                        onProgress("Считаю контрольные суммы: $current из $total")
                    }
                    Song(
                        id = draft.mediaStoreId,
                        title = draft.title,
                        artist = draft.artist,
                        album = draft.album,
                        durationMs = draft.durationMs,
                        uri = draft.uri.toString(),
                        path = draft.path,
                        folder = draft.folder,
                        mediaStoreId = draft.mediaStoreId,
                        fingerprint = fingerprint,
                        sizeBytes = draft.sizeBytes,
                        dateAddedMs = draft.dateAddedMs,
                        dateModifiedMs = draft.dateModifiedMs,
                    )
                }
            }.map { it.get() }
        } finally {
            pool.shutdown()
        }
    }

    private fun fingerprintOf(uri: Uri, data: String, size: Long): String {
        val fromFile = runCatching {
            val file = File(data)
            if (data.isNotBlank() && file.isFile) {
                FileInputStream(file).use { SongFingerprint.fromStream(it, file.length()) }
            } else {
                null
            }
        }.getOrNull()
        if (!fromFile.isNullOrBlank()) return fromFile
        return runCatching {
            context.contentResolver.openInputStream(uri)?.use { input ->
                SongFingerprint.fromStream(input, size)
            }
        }.getOrNull().orEmpty()
    }

    private fun cacheKey(mediaStoreId: Long, sizeBytes: Long, dateModifiedMs: Long): String =
        "$mediaStoreId:$sizeBytes:$dateModifiedMs"

    private data class Draft(
        val mediaStoreId: Long,
        val title: String,
        val artist: String,
        val album: String,
        val durationMs: Long,
        val uri: Uri,
        val path: String,
        val folder: String,
        val data: String,
        val sizeBytes: Long,
        val dateAddedMs: Long,
        val dateModifiedMs: Long,
    )
}
