package com.pasa.musicplayer.data

import android.os.SystemClock
import android.util.Log

object StartupTrace {
    private const val TAG = "PasaStartup"
    private val origin = SystemClock.elapsedRealtime()
    private val reported = mutableSetOf<String>()

    fun mark(stage: String) {
        if (!reported.add(stage)) return
        val elapsed = SystemClock.elapsedRealtime() - origin
        Log.i(TAG, "$stage: $elapsed мс")
    }

    fun duration(stage: String, startedAt: Long) {
        if (!reported.add(stage)) return
        val now = SystemClock.elapsedRealtime()
        Log.i(TAG, "$stage: ${now - startedAt} мс, с запуска ${now - origin} мс")
    }

    fun startedAt(): Long = SystemClock.elapsedRealtime()
}
