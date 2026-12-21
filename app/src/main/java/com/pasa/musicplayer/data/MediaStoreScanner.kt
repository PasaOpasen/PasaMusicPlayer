package com.pasa.musicplayer.data

import android.content.ContentUris
import android.content.Context
import android.provider.MediaStore
import com.pasa.musicplayer.domain.Song

class MediaStoreScanner(private val context: Context) {
    fun scan(): List<Song> {
        val songs = mutableListOf<Song>()
        val collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.DURATION,
        )
        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"
        val sort = "${MediaStore.Audio.Media.TITLE} COLLATE NOCASE ASC"
        context.contentResolver.query(collection, projection, selection, null, sort)?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val albumCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val durationCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            while (cursor.moveToNext()) {
                val id = cursor.getLong(idCol)
                val title = cursor.getString(titleCol)?.ifBlank { "Без названия" } ?: "Без названия"
                val artist = cursor.getString(artistCol)?.ifBlank { "Неизвестный исполнитель" }
                    ?: "Неизвестный исполнитель"
                val album = cursor.getString(albumCol).orEmpty()
                val duration = cursor.getLong(durationCol).coerceAtLeast(0L)
                val uri = ContentUris.withAppendedId(collection, id).toString()
                songs += Song(
                    id = id,
                    title = title,
                    artist = artist,
                    album = album,
                    durationMs = duration,
                    uri = uri,
                )
            }
        }
        return songs
    }
}
