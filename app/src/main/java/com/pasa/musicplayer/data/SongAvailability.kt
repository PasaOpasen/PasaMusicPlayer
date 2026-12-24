package com.pasa.musicplayer.data

import android.content.Context
import android.net.Uri
import com.pasa.musicplayer.domain.Song
import java.io.File

object SongAvailability {
    fun isAvailable(context: Context, song: Song): Boolean {
        if (song.path.startsWith("/") && File(song.path).isFile) return true
        return runCatching {
            context.contentResolver.openAssetFileDescriptor(Uri.parse(song.uri), "r")?.use { true } == true
        }.getOrDefault(false)
    }

    fun unavailableIds(context: Context, songs: List<Song>): Set<Long> =
        songs.mapNotNull { song -> song.id.takeUnless { isAvailable(context, song) } }.toSet()
}
