package com.pasa.musicplayer.data

import com.pasa.musicplayer.domain.Song
import java.io.File

object SongAvailability {
    fun isAvailable(song: Song): Boolean {
        val paths = song.allPaths().filter { it.startsWith("/") }
        if (paths.isEmpty()) return song.uri.isNotBlank()
        return paths.any { path -> File(path).isFile }
    }

    fun unavailableIds(
        songs: List<Song>,
        previous: Set<Long> = emptySet(),
        checkIds: Set<Long>? = null,
    ): Set<Long> {
        if (checkIds == null) {
            return songs.mapNotNull { song -> song.id.takeUnless { isAvailable(song) } }.toSet()
        }
        val currentIds = songs.mapTo(HashSet(songs.size)) { it.id }
        val kept = previous.filterTo(HashSet()) { it in currentIds && it !in checkIds }
        if (checkIds.isEmpty()) return kept
        val byId = songs.associateBy { it.id }
        checkIds.forEach { id ->
            val song = byId[id] ?: return@forEach
            if (isAvailable(song)) kept.remove(id) else kept.add(id)
        }
        return kept
    }
}
