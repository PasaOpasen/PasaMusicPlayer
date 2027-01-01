package com.pasa.musicplayer

import android.app.Activity
import android.os.Handler
import android.os.Looper
import android.os.StrictMode
import android.os.SystemClock
import android.view.FrameMetrics
import android.view.Window
import com.pasa.musicplayer.data.PerfLog

object DebugPerf {
    fun installApp() {
        StrictMode.setThreadPolicy(
            StrictMode.ThreadPolicy.Builder()
                .detectDiskReads()
                .detectDiskWrites()
                .detectCustomSlowCalls()
                .penaltyLog()
                .build(),
        )
        StrictMode.setVmPolicy(
            StrictMode.VmPolicy.Builder()
                .detectLeakedClosableObjects()
                .penaltyLog()
                .build(),
        )
    }

    fun installActivity(activity: Activity) {
        val handler = Handler(Looper.getMainLooper())
        activity.window.addOnFrameMetricsAvailableListener(
            Window.OnFrameMetricsAvailableListener { _, metrics, _ ->
                val totalMs = metrics.getMetric(FrameMetrics.TOTAL_DURATION) / 1_000_000.0
                if (totalMs >= 100.0) {
                    PerfLog.write(
                        "кадр ${"%.1f".format(totalMs)} мс; действие ${PerfLog.userAction}; " +
                            "сканирование ${if (PerfLog.scanning) "идёт" else "нет"}",
                    )
                }
            },
            handler,
        )
        val started = SystemClock.elapsedRealtime()
        handler.post {
            val waited = SystemClock.elapsedRealtime() - started
            if (waited >= 200) {
                PerfLog.write("долгая задача главного потока $waited мс; действие ${PerfLog.userAction}")
            }
        }
    }
}
