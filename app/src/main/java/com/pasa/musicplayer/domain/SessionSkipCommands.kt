package com.pasa.musicplayer.domain

object SessionSkipCommands {
    fun previousAllowed(
        hasPrevious: Boolean,
        positionMs: Long,
        restartAfterMs: Long,
    ): Boolean = SkipAvailability.canSkipPrevious(hasPrevious, positionMs, restartAfterMs)

    fun nextAllowed(hasNext: Boolean): Boolean = SkipAvailability.canSkipNext(hasNext)

    fun keepSkipButtonsOnLockScreen(): Boolean = true

    fun systemUiSkipCommandsAvailable(skipAllowed: Boolean): Boolean = skipAllowed
}
