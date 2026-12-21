package com.pasa.musicplayer.data

import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import com.pasa.musicplayer.domain.Folders
import com.pasa.musicplayer.domain.Song
import com.pasa.musicplayer.domain.SongFingerprint
import java.io.File
import java.io.FileInputStream

class MediaStoreScanner(private val context: Context) {
    fun scan(): List<Song> {
        val songs = mutableListOf<Song>()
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
        )
        if (Build.VERSION.SDK_INT >= 29) {
            projection += MediaStore.Audio.Media.RELATIVE_PATH
        }
        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"
        val sort = "${MediaStore.Audio.Media.TITLE} COLLATE NOCASE ASC"
        context.contentResolver.query(collection, projection.toTypedArray(), selection, null, sort)?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val albumCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val durationCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val displayCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DISPLAY_NAME)
            val dataCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)
            val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.SIZE)
            val relativeCol = if (Build.VERSION.SDK_INT >= 29) {
                cursor.getColumnIndex(MediaStore.Audio.Media.RELATIVE_PATH)
            } else {
                -1
            }
            while (cursor.moveToNext()) {
                val id = cursor.getLong(idCol)
                val title = cursor.getString(titleCol)?.ifBlank { "Без названия" } ?: "Без названия"
                val artist = cursor.getString(artistCol)?.ifBlank { "Неизвестный исполнитель" }
                    ?: "Неизвестный исполнитель"
                val album = cursor.getString(albumCol).orEmpty()
                val duration = cursor.getLong(durationCol).coerceAtLeast(0L)
                val displayName = cursor.getString(displayCol).orEmpty()
                val data = cursor.getString(dataCol).orEmpty()
                val size = cursor.getLong(sizeCol).coerceAtLeast(0L)
                val relative = if (relativeCol >= 0) cursor.getString(relativeCol).orEmpty() else ""
                val path = when {
                    data.isNotBlank() -> Folders.normalize(data)
                    relative.isNotBlank() -> Folders.normalize("$relative/$displayName")
                    else -> displayName
                }
                val folder = Folders.parent(path).ifEmpty { Folders.normalize(relative) }
                val uri = ContentUris.withAppendedId(collection, id)
                songs += Song(
                    id = id,
                    title = title,
                    artist = artist,
                    album = album,
                    durationMs = duration,
                    uri = uri.toString(),
                    path = path,
                    folder = folder,
                    mediaStoreId = id,
                    fingerprint = fingerprintOf(uri, data, size),
                    sizeBytes = size,
                )
            }
        }
        return songs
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
}
