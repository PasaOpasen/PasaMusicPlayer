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
    private var setVolume: ((Float) -> Unit)? = null
    private var setPauseAtEnd: ((Boolean) -> Unit)? = null
    private val fire = Runnable { finish() }
    private val fadeTick = object : Runnable {
        override fun run() {
            applyFade()
            if (_state.value.active && !_state.value.stopAfterSong) {
                handler.postDelayed(this, FADE_STEP_MS)
            }
        }
    }

    fun attach(pause: () -> Unit, volume: (Float) -> Unit, pauseAtEnd: (Boolean) -> Unit) {
        pausePlayback = pause
        setVolume = volume
        setPauseAtEnd = pauseAtEnd
        restore()
    }

    fun detach() {
        handler.removeCallbacks(fire)
        handler.removeCallbacks(fadeTick)
        restoreVolume()
        pausePlayback = null
        setVolume = null
        setPauseAtEnd = null
    }

    fun startMinutes(minutes: Int, nowMs: Long = System.currentTimeMillis()) {
        schedule(
            SleepTimerState(
                endAtMs = SleepTimer.endAtFromMinutes(nowMs, minutes),
                durationMinutes = minutes,
                rememberedMinutes = minutes,
            ),
        )
    }

    fun startClock(hour: Int, minute: Int, nowMs: Long = System.currentTimeMillis()) {
        schedule(
            SleepTimerState(
                endAtMs = SleepTimer.endAtFromClock(nowMs, hour, minute),
                clockHour = hour,
                clockMinute = minute,
                rememberedMinutes = _state.value.rememberedMinutes,
            ),
        )
    }

    fun startAfterSong() {
        handler.removeCallbacks(fire)
        handler.removeCallbacks(fadeTick)
        restoreVolume()
        persist(SleepTimerState(stopAfterSong = true, rememberedMinutes = _state.value.rememberedMinutes))
        setPauseAtEnd?.invoke(true)
    }

    fun restart(nowMs: Long = System.currentTimeMillis()) {
        val minutes = _state.value.rememberedMinutes ?: return
        startMinutes(minutes, nowMs)
    }

    fun cancel() {
        handler.removeCallbacks(fire)
        handler.removeCallbacks(fadeTick)
        restoreVolume()
        persist(SleepTimerState(rememberedMinutes = _state.value.rememberedMinutes))
        setPauseAtEnd?.invoke(false)
    }

    fun check(nowMs: Long = System.currentTimeMillis()) {
        val current = _state.value
        if (current.stopAfterSong) return
        if (current.endAtMs > 0L && nowMs >= current.endAtMs) {
            finish()
        } else {
            applyFade(nowMs)
        }
    }

    fun onCurrentSongEnded() {
        if (_state.value.stopAfterSong) finish()
    }

    private fun restore() {
        val saved = read()
        if (!saved.active) {
            _state.value = SleepTimerState(rememberedMinutes = saved.rememberedMinutes)
            restoreVolume()
            return
        }
        if (saved.stopAfterSong) {
            persist(saved)
            setPauseAtEnd?.invoke(true)
            return
        }
        if (saved.endAtMs <= System.currentTimeMillis()) {
            persist(SleepTimerState(rememberedMinutes = saved.rememberedMinutes))
            restoreVolume()
            return
        }
        schedule(saved)
    }

    private fun schedule(next: SleepTimerState) {
        handler.removeCallbacks(fire)
        handler.removeCallbacks(fadeTick)
        restoreVolume()
        persist(next)
        setPauseAtEnd?.invoke(false)
        val delay = (next.endAtMs - System.currentTimeMillis()).coerceAtLeast(0L)
        handler.postDelayed(fire, delay)
        handler.post(fadeTick)
    }

    private fun finish() {
        if (!_state.value.active) return
        handler.removeCallbacks(fire)
        handler.removeCallbacks(fadeTick)
        pausePlayback?.invoke()
        restoreVolume()
        TimerSignals.play(
            settings.settings.value.timerSignal,
            com.pasa.musicplayer.domain.TimerSignalVolume.amplitude(settings.settings.value.timerSignalVolume),
        )
        persist(SleepTimerState(rememberedMinutes = _state.value.rememberedMinutes))
        setPauseAtEnd?.invoke(false)
        _events.tryEmit("Таймер остановил музыку")
    }

    private fun applyFade(nowMs: Long = System.currentTimeMillis()) {
        val current = _state.value
        if (!current.active || current.stopAfterSong || current.endAtMs <= 0L) {
            restoreVolume()
            return
        }
        val remaining = current.endAtMs - nowMs
        setVolume?.invoke(SleepTimer.fadeVolume(remaining, settings.settings.value.timerFadeMs))
    }

    private fun restoreVolume() {
        setVolume?.invoke(1f)
    }

    private fun persist(next: SleepTimerState) {
        prefs.edit()
            .putLong(KEY_END, next.endAtMs)
            .putInt(KEY_MINUTES, next.durationMinutes ?: -1)
            .putInt(KEY_HOUR, next.clockHour ?: -1)
            .putInt(KEY_MINUTE, next.clockMinute ?: -1)
            .putBoolean(KEY_AFTER_SONG, next.stopAfterSong)
            .putInt(KEY_REMEMBERED, next.rememberedMinutes ?: -1)
            .apply()
        _state.value = next
    }

    private fun read(): SleepTimerState {
        val afterSong = prefs.getBoolean(KEY_AFTER_SONG, false)
        val endAt = prefs.getLong(KEY_END, 0L)
        val minutes = prefs.getInt(KEY_MINUTES, -1).takeIf { it in SleepTimer.PRESET_MINUTES }
        val remembered = prefs.getInt(KEY_REMEMBERED, -1).takeIf { it in SleepTimer.PRESET_MINUTES } ?: minutes
        if (afterSong) return SleepTimerState(stopAfterSong = true, rememberedMinutes = remembered)
        if (endAt <= 0L) return SleepTimerState(rememberedMinutes = remembered)
        val hour = prefs.getInt(KEY_HOUR, -1).takeIf { it >= 0 }
        val minute = prefs.getInt(KEY_MINUTE, -1).takeIf { it >= 0 }
        return SleepTimerState(
            endAtMs = endAt,
            durationMinutes = minutes,
            clockHour = hour,
            clockMinute = minute,
            rememberedMinutes = remembered,
        )
    }

    companion object {
        private const val PREFS = "pasa_timer"
        private const val KEY_END = "endAtMs"
        private const val KEY_MINUTES = "durationMinutes"
        private const val KEY_HOUR = "clockHour"
        private const val KEY_MINUTE = "clockMinute"
        private const val KEY_AFTER_SONG = "stopAfterSong"
        private const val KEY_REMEMBERED = "rememberedMinutes"
        private const val FADE_STEP_MS = 250L
    }
}
