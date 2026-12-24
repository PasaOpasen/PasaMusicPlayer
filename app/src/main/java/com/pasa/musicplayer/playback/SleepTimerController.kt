package com.pasa.musicplayer.playback

import android.content.Context
import android.os.Handler
import android.os.Looper
import com.pasa.musicplayer.data.SettingsStore
import com.pasa.musicplayer.domain.SleepTimer
import com.pasa.musicplayer.domain.SleepTimerState
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow

class SleepTimerController(
    context: Context,
    private val settings: SettingsStore,
) {
    private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    private val handler = Handler(Looper.getMainLooper())
    private val _state = MutableStateFlow(read())
    val state: StateFlow<SleepTimerState> = _state.asStateFlow()
    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val events: SharedFlow<String> = _events.asSharedFlow()

    private var pausePlayback: (() -> Unit)? = null
    private val fire = Runnable { finish() }

    fun attach(pause: () -> Unit) {
        pausePlayback = pause
        restore()
    }

    fun detach() {
        handler.removeCallbacks(fire)
        pausePlayback = null
        cancel()
    }

    fun startMinutes(minutes: Int, nowMs: Long = System.currentTimeMillis()) {
        schedule(
            SleepTimerState(
                endAtMs = SleepTimer.endAtFromMinutes(nowMs, minutes),
                durationMinutes = minutes,
            ),
        )
    }

    fun startClock(hour: Int, minute: Int, nowMs: Long = System.currentTimeMillis()) {
        schedule(
            SleepTimerState(
                endAtMs = SleepTimer.endAtFromClock(nowMs, hour, minute),
                clockHour = hour,
                clockMinute = minute,
            ),
        )
    }

    fun restart(nowMs: Long = System.currentTimeMillis()) {
        val minutes = _state.value.durationMinutes ?: return
        startMinutes(minutes, nowMs)
    }

    fun cancel() {
        handler.removeCallbacks(fire)
        persist(SleepTimerState())
    }

    fun check(nowMs: Long = System.currentTimeMillis()) {
        val endAt = _state.value.endAtMs
        if (endAt > 0L && nowMs >= endAt) finish()
    }

    private fun restore() {
        val saved = read()
        if (!saved.active) {
            _state.value = SleepTimerState()
            return
        }
        if (saved.endAtMs <= System.currentTimeMillis()) {
            persist(SleepTimerState())
            return
        }
        schedule(saved)
    }

    private fun schedule(next: SleepTimerState) {
        handler.removeCallbacks(fire)
        persist(next)
        val delay = (next.endAtMs - System.currentTimeMillis()).coerceAtLeast(0L)
        handler.postDelayed(fire, delay)
    }

    private fun finish() {
        if (!_state.value.active) return
        handler.removeCallbacks(fire)
        pausePlayback?.invoke()
        TimerSignals.play(settings.settings.value.timerSignal)
        persist(SleepTimerState())
        _events.tryEmit("Таймер остановил музыку")
    }

    private fun persist(next: SleepTimerState) {
        prefs.edit()
            .putLong(KEY_END, next.endAtMs)
            .putInt(KEY_MINUTES, next.durationMinutes ?: -1)
            .putInt(KEY_HOUR, next.clockHour ?: -1)
            .putInt(KEY_MINUTE, next.clockMinute ?: -1)
            .apply()
        _state.value = next
    }

    private fun read(): SleepTimerState {
        val endAt = prefs.getLong(KEY_END, 0L)
        if (endAt <= 0L) return SleepTimerState()
        val minutes = prefs.getInt(KEY_MINUTES, -1).takeIf { it > 0 }
        val hour = prefs.getInt(KEY_HOUR, -1).takeIf { it >= 0 }
        val minute = prefs.getInt(KEY_MINUTE, -1).takeIf { it >= 0 }
        return SleepTimerState(
            endAtMs = endAt,
            durationMinutes = minutes,
            clockHour = hour,
            clockMinute = minute,
        )
    }

    companion object {
        private const val PREFS = "pasa_timer"
        private const val KEY_END = "endAtMs"
        private const val KEY_MINUTES = "durationMinutes"
        private const val KEY_HOUR = "clockHour"
        private const val KEY_MINUTE = "clockMinute"
    }
}
