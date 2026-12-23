package com.pasa.musicplayer.domain

object PlaylistReorder {
    fun moves(currentIds: List<String>, targetIds: List<String>): List<Pair<Int, Int>>? {
        if (currentIds.size != targetIds.size) return null
        if (currentIds.groupingBy { it }.eachCount() != targetIds.groupingBy { it }.eachCount()) {
            return null
        }
        val order = currentIds.toMutableList()
        val moves = mutableListOf<Pair<Int, Int>>()
        targetIds.forEachIndexed { targetIndex, mediaId ->
            val from = order.indexOf(mediaId)
            if (from < 0) return null
            if (from != targetIndex) {
                moves += from to targetIndex
                order.removeAt(from)
                order.add(targetIndex, mediaId)
            }
        }
        return moves
    }
}
