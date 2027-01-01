package com.pasa.musicplayer.domain

object VolumeKeySkip {
    const val NEXT = 1
    const val PREVIOUS = -1
    const val NONE = 0

    fun holdVolume(current: Int, max: Int): Int {
        if (max <= 1) return current.coerceAtLeast(0)
        return current.coerceIn(1, max - 1)
    }

    fun direction(heldVolume: Int, newVolume: Int): Int = when {
        newVolume > heldVolume -> NEXT
        newVolume < heldVolume -> PREVIOUS
        else -> NONE
    }
}
