package com.pasa.musicplayer.data

import android.os.SystemClock
import kotlinx.coroutines.delay

object UiIdle {
    private const val QUIET_MS = 1_500L
    @Volatile
    private var lastTouchAt = 0L

    fun touch() {
        lastTouchAt = SystemClock.elapsedRealtime()
        PerfLog.userAction = "касание"
    }

    fun isBusy(): Boolean = SystemClock.elapsedRealtime() - lastTouchAt < QUIET_MS

    suspend fun awaitQuiet() {
        while (isBusy()) {
            delay(200)
        }
    }
}
