package com.pasa.musicplayer.domain

object LibraryScan {
    const val PROGRESS_EVERY = 250

    fun reportProgress(done: Int, total: Int): Boolean {
        if (total <= 0) return false
        return done == total || done % PROGRESS_EVERY == 0
    }

    fun copyKey(sizeBytes: Long, dateModifiedMs: Long, durationMs: Long): String =
        "$sizeBytes:$dateModifiedMs:$durationMs"
}
