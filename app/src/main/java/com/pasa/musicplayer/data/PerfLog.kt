package com.pasa.musicplayer.data

import android.app.ActivityManager
import android.content.Context
import android.os.Debug
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PerfLog {
    private const val TAG = "PasaPerf"
    private const val MAX_BYTES = 512 * 1024
    private val lock = Any()
    private val timeFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US)
    private val pending = java.util.concurrent.LinkedBlockingQueue<String>()
    private var file: File? = null
    private var appContext: Context? = null
    private var writerStarted = false

    @Volatile
    var userAction: String = "запуск"

    @Volatile
    var scanning: Boolean = false

    @Volatile
    var songCount: Int = 0

    fun install(context: Context) {
        appContext = context.applicationContext
        file = File(context.filesDir, "pasa-perf.log")
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            writeCrash("необработанная ошибка в ${thread.name}", error)
            previous?.uncaughtException(thread, error)
        }
        if (!android.os.Build.FINGERPRINT.contains("robolectric", ignoreCase = true)) {
            startWriter()
            startWatchdog()
        }
        write("журнал запущен")
    }

    fun write(message: String) {
        val line = "${stamp()} $message"
        Log.i(TAG, line)
        if (writerStarted) {
            pending.offer(line)
        } else {
            append(line)
        }
    }

    private fun startWriter() {
        writerStarted = true
        Thread({
            while (true) {
                val line = try {
                    pending.take()
                } catch (_: InterruptedException) {
                    return@Thread
                }
                append(line)
            }
        }, "pasa-perf-log").apply {
            isDaemon = true
            start()
        }
    }

    private fun append(line: String) {
        synchronized(lock) {
            val target = file ?: return
            runCatching {
                if (target.exists() && target.length() > MAX_BYTES) {
                    val text = target.readText()
                    val keepFrom = (text.length - MAX_BYTES / 2).coerceAtLeast(0)
                    val cut = text.indexOf('\n', keepFrom).let { if (it >= 0) it + 1 else keepFrom }
                    target.writeText(text.substring(cut))
                }
                target.appendText(line + "\n")
            }
        }
    }

    fun writeCrash(title: String, error: Throwable) {
        val memory = memoryText()
        write(
            "$title: ${error.javaClass.name}: ${error.message}; $memory; песен $songCount; " +
                "сканирование ${if (scanning) "идёт" else "нет"}; действие $userAction",
        )
        write(error.stackTraceToString())
        drain()
    }

    private fun drain() {
        while (true) {
            val line = pending.poll() ?: break
            append(line)
        }
    }

    fun noteWait(name: String, waitedMs: Long) {
        if (waitedMs >= 50) write("ожидание $name: $waitedMs мс; действие $userAction")
    }

    private fun memoryText(): String {
        val runtime = Runtime.getRuntime()
        val free = (runtime.maxMemory() - (runtime.totalMemory() - runtime.freeMemory())) / (1024 * 1024)
        val native = Debug.getNativeHeapAllocatedSize() / (1024 * 1024)
        val context = appContext
        val low = if (context != null) {
            val info = ActivityManager.MemoryInfo()
            (context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager).getMemoryInfo(info)
            if (info.lowMemory) "мало памяти" else "памяти достаточно"
        } else {
            "память неизвестна"
        }
        return "свободно около $free МБ, native $native МБ, $low"
    }

    private fun stamp(): String = synchronized(timeFormat) { timeFormat.format(Date()) }

    private fun startWatchdog() {
        val main = Handler(Looper.getMainLooper())
        Thread({
            while (true) {
                val started = SystemClock.elapsedRealtime()
                val done = java.util.concurrent.atomic.AtomicBoolean(false)
                main.post { done.set(true) }
                try {
                    Thread.sleep(400)
                } catch (_: InterruptedException) {
                    return@Thread
                }
                if (!done.get()) {
                    val waited = SystemClock.elapsedRealtime() - started
                    write("главный поток не ответил $waited мс; действие $userAction; сканирование ${if (scanning) "идёт" else "нет"}")
                    if (waited >= 800) {
                        write(stackText(Looper.getMainLooper().thread))
                        Thread.getAllStackTraces().forEach { (thread, stack) ->
                            if (thread !== Looper.getMainLooper().thread && thread.name.startsWith("pasa")) {
                                write("поток ${thread.name}\n${stack.joinToString("\n")}")
                            }
                        }
                    }
                    try {
                        Thread.sleep(2_000)
                    } catch (_: InterruptedException) {
                        return@Thread
                    }
                }
            }
        }, "pasa-watchdog").apply {
            isDaemon = true
            start()
        }
    }

    private fun stackText(thread: Thread): String =
        thread.stackTrace.joinToString("\n") { "  at $it" }
}
