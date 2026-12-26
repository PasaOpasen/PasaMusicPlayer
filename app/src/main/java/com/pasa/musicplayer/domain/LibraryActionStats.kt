package com.pasa.musicplayer.domain

object LibraryActionStats {
    fun tagDelta(
        before: Map<Long, Set<Long>>,
        after: Map<Long, Set<Long>>,
    ): Pair<Int, Int> {
        var assigned = 0
        var removed = 0
        (before.keys + after.keys).forEach { songId ->
            val old = before[songId].orEmpty()
            val next = after[songId].orEmpty()
            assigned += (next - old).size
            removed += (old - next).size
        }
        return assigned to removed
    }

    fun plus(current: Int, delta: Int): Int = (current + delta).coerceAtLeast(0)
}
