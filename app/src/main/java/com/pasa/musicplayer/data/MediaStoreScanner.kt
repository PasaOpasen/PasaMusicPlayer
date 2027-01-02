package com.pasa.musicplayer.data

import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import com.pasa.musicplayer.domain.Folders
import com.pasa.musicplayer.domain.LibraryScan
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
        excludedFolders: Set<String> = emptySet(),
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
            MediaStore.Audio.Media.MIME_TYPE,
            MediaStore.Audio.Media.YEAR,
        )
        if (Build.VERSION.SDK_INT >= 29) {
            projection += MediaStore.Audio.Media.RELATIVE_PATH
        }
        if (Build.VERSION.SDK_INT >= 30) {
            projection += MediaStore.Audio.Media.GENRE
        }
        context.contentResolver.query(collection, projection.toTypedArray(), null, null, null)?.use { cursor ->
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
            val mimeCol = cursor.getColumnIndex(MediaStore.Audio.Media.MIME_TYPE)
            val yearCol = cursor.getColumnIndex(MediaStore.Audio.Media.YEAR)
            val genreCol = if (Build.VERSION.SDK_INT >= 30) {
                cursor.getColumnIndex(MediaStore.Audio.Media.GENRE)
            } else {
                -1
            }
            while (cursor.moveToNext()) {
                val id = cursor.getLong(idCol)
                val rawTitle = cursor.getString(titleCol).orEmpty()
                val rawArtist = cursor.getString(artistCol).orEmpty()
                val title = SongTitles.clean(rawTitle, rawArtist)
                val mimeType = if (mimeCol >= 0) cursor.getString(mimeCol).orEmpty() else ""
                val year = if (yearCol >= 0) cursor.getInt(yearCol).coerceAtLeast(0) else 0
                val genre = if (genreCol >= 0) cursor.getString(genreCol).orEmpty() else ""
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
                    originalTitle = rawTitle.trim().ifBlank { title },
                    mimeType = mimeType,
                    year = year,
                    genre = genre,
                    bitrateKbps = com.pasa.musicplayer.domain.SongDetails.bitrateKbps(size, duration),
                )
            }
        }

        val cachedExact = previous
            .filter { it.fingerprint.isNotBlank() }
            .associateBy { cacheKey(it.mediaStoreId, it.sizeBytes, it.dateModifiedMs) }
        val cachedCopy = HashMap<String, String>()
        previous.forEach { song ->
            if (song.fingerprint.isBlank()) return@forEach
            cachedCopy.putIfAbsent(
                LibraryScan.copyKey(song.sizeBytes, song.dateModifiedMs, song.durationMs),
                song.fingerprint,
            )
        }
        val fingerprints = HashMap<Int, String>(drafts.size)
        val toHash = LinkedHashMap<String, Int>()
        drafts.forEachIndexed { index, draft ->
            val previousSong = cachedExact[cacheKey(draft.mediaStoreId, draft.sizeBytes, draft.dateModifiedMs)]
            val reused = previousSong?.let {
                ScanRules.reusableFingerprint(
                    stored = it.fingerprint,
                    storedSize = it.sizeBytes,
                    storedModifiedMs = it.dateModifiedMs,
                    size = draft.sizeBytes,
                    modifiedMs = draft.dateModifiedMs,
                )
            }
            val copy = LibraryScan.copyKey(draft.sizeBytes, draft.dateModifiedMs, draft.durationMs)
            when {
                reused != null -> fingerprints[index] = reused
                !LibraryScan.needsFingerprint(draft.folder, excludedFolders) -> fingerprints[index] = ""
                cachedCopy[copy] != null -> fingerprints[index] = cachedCopy.getValue(copy)
                else -> toHash.putIfAbsent(copy, index)
            }
        }
        if (toHash.isEmpty()) {
            onProgress("Контрольные суммы уже известны")
        } else {
            val done = AtomicInteger(0)
            val total = toHash.size
            onProgress("Считаю контрольные суммы: 0 из $total")
            val pool = Executors.newFixedThreadPool(2) { runnable ->
                Thread(runnable, "pasa-fingerprint").apply {
                    priority = Thread.MIN_PRIORITY
                }
            }
            try {
                val hashed = toHash.map { (key, index) ->
                    pool.submit<Pair<String, String>> {
                        val draft = drafts[index]
                        val fingerprint = fingerprintOf(draft.uri, draft.data, draft.sizeBytes)
                        val current = done.incrementAndGet()
                        if (LibraryScan.reportProgress(current, total)) {
                            onProgress("Считаю контрольные суммы: $current из $total")
                        }
                        key to fingerprint
                    }
                }.map { it.get() }.toMap()
                drafts.forEachIndexed { index, draft ->
                    if (index !in fingerprints) {
                        fingerprints[index] = hashed.getValue(
                            LibraryScan.copyKey(draft.sizeBytes, draft.dateModifiedMs, draft.durationMs),
                        )
                    }
                }
            } finally {
                pool.shutdown()
            }
        }
        return drafts.mapIndexed { index, draft ->
            song(draft, fingerprints[index].orEmpty())
        }
    }

    private fun song(draft: Draft, fingerprint: String): Song = Song(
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
        originalTitle = draft.originalTitle,
        mimeType = draft.mimeType,
        year = draft.year,
        genre = draft.genre,
        bitrateKbps = draft.bitrateKbps,
    )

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
        val originalTitle: String,
        val mimeType: String,
        val year: Int,
        val genre: String,
        val bitrateKbps: Int,
    )
}
