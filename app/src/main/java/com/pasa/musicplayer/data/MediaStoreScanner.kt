package com.pasa.musicplayer.data

import android.content.ContentUris
import android.content.Context
import android.os.Build
import android.provider.MediaStore
import com.pasa.musicplayer.domain.Folders
import com.pasa.musicplayer.domain.Song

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
                val relative = if (relativeCol >= 0) cursor.getString(relativeCol).orEmpty() else ""
                val path = when {
                    data.isNotBlank() -> Folders.normalize(data)
                    relative.isNotBlank() -> Folders.normalize("$relative/$displayName")
                    else -> displayName
                }
                val folder = Folders.parent(path).ifEmpty { Folders.normalize(relative) }
                val uri = ContentUris.withAppendedId(collection, id).toString()
                songs += Song(
                    id = id,
                    title = title,
                    artist = artist,
                    album = album,
                    durationMs = duration,
                    uri = uri,
                    path = path,
                    folder = folder,
                )
            }
        }
        return songs
    }
}
