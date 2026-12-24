package com.pasa.musicplayer.domain

object PlaylistEdit {
    sealed interface Op {
        data class Remove(val index: Int) : Op
        data class Insert(val index: Int, val mediaId: String) : Op
        data class Move(val from: Int, val to: Int) : Op
    }

    fun ops(currentIds: List<String>, targetIds: List<String>): List<Op>? {
        if (hasDuplicates(currentIds) || hasDuplicates(targetIds)) return null
        val working = currentIds.toMutableList()
        val ops = mutableListOf<Op>()
        val targetSet = targetIds.toSet()
        for (index in working.lastIndex downTo 0) {
            if (working[index] !in targetSet) {
                ops += Op.Remove(index)
                working.removeAt(index)
            }
        }
        targetIds.forEachIndexed { index, mediaId ->
            if (index < working.size && working[index] == mediaId) return@forEachIndexed
            val from = working.indexOf(mediaId)
            if (from >= 0) {
                ops += Op.Move(from, index)
                working.removeAt(from)
                working.add(index, mediaId)
            } else {
                ops += Op.Insert(index, mediaId)
                working.add(index, mediaId)
            }
        }
        return ops.takeIf { working == targetIds }
    }

    fun sameMembers(currentIds: List<String>, targetIds: List<String>): Boolean {
        if (currentIds.size != targetIds.size) return false
        if (hasDuplicates(currentIds) || hasDuplicates(targetIds)) return false
        return currentIds.toSet() == targetIds.toSet()
    }

    fun reorderAround(
        targetIds: List<String>,
        currentId: String?,
    ): Pair<List<String>, List<String>>? {
        if (currentId == null || hasDuplicates(targetIds)) return null
        val index = targetIds.indexOf(currentId)
        if (index < 0) return null
        return targetIds.take(index) to targetIds.drop(index + 1)
    }

    fun apply(currentIds: List<String>, ops: List<Op>): List<String> {
        val working = currentIds.toMutableList()
        ops.forEach { op ->
            when (op) {
                is Op.Remove -> working.removeAt(op.index)
                is Op.Insert -> working.add(op.index, op.mediaId)
                is Op.Move -> {
                    val item = working.removeAt(op.from)
                    working.add(op.to, item)
                }
            }
        }
        return working
    }

    private fun hasDuplicates(ids: List<String>): Boolean =
        ids.groupingBy { it }.eachCount().any { it.value > 1 }
}
