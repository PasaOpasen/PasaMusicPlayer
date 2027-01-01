package com.pasa.musicplayer.data

import android.os.SystemClock
import android.util.Log

object StartupTrace {
    private const val TAG = "PasaStartup"
    private val origin = SystemClock.elapsedRealtime()

    fun mark(stage: String) {
        val elapsed = SystemClock.elapsedRealtime() - origin
        val line = "$stage: $elapsed мс"
        Log.i(TAG, line)
        PerfLog.write(line)
    }

    fun duration(stage: String, startedAt: Long) {
        val now = SystemClock.elapsedRealtime()
        val line = "$stage: ${now - startedAt} мс, с запуска ${now - origin} мс"
        Log.i(TAG, line)
        PerfLog.write(line)
    }

    fun startedAt(): Long = SystemClock.elapsedRealtime()
}
