package com.pasa.musicplayer.domain

object LibraryScan {
    const val PROGRESS_EVERY = 250

    fun reportProgress(done: Int, total: Int): Boolean {
        if (total <= 0) return false
        return done == total || done % PROGRESS_EVERY == 0
    }

    fun copyKey(sizeBytes: Long, dateModifiedMs: Long, durationMs: Long): String =
        "$sizeBytes:$dateModifiedMs:$durationMs"

    fun presentSongIds(librarySongs: List<Song>, scanned: List<Song>): Set<Long> {
        val mediaStoreIds = HashSet<Long>(scanned.size)
        val fingerprints = HashSet<String>(scanned.size)
        scanned.forEach { song ->
            if (song.mediaStoreId != 0L) mediaStoreIds += song.mediaStoreId
            if (song.fingerprint.isNotBlank()) fingerprints += song.fingerprint
        }
        return librarySongs.mapNotNullTo(HashSet(librarySongs.size)) { song ->
            val found = song.mediaStoreId in mediaStoreIds ||
                (song.fingerprint.isNotBlank() && song.fingerprint in fingerprints)
            song.id.takeIf { found }
        }
    }
}
