package com.pasa.musicplayer.data

import android.content.Context
import com.pasa.musicplayer.domain.TimerSignal
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class AppSettings(
    val themeId: String = AppSettings.DEFAULT_THEME,
    val showTagsInLists: Boolean = true,
    val compactSongRows: Boolean = false,
    val keepScreenOnWhilePlaying: Boolean = false,
    val scanLibraryOnStart: Boolean = true,
    val stopPlaybackOnClose: Boolean = false,
    val assignCreatedTagToOpenSong: Boolean = false,
    val timerSignal: TimerSignal = TimerSignal.NONE,
    val lastSeenVersion: String = "",
    val lastTab: String = "library",
) {
    companion object {
        const val DEFAULT_THEME = "system"
    }
}

class SettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    private val _settings = MutableStateFlow(read())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    fun setTheme(themeId: String) = update { it.copy(themeId = themeId) }

    fun setShowTagsInLists(enabled: Boolean) = update { it.copy(showTagsInLists = enabled) }

    fun setCompactSongRows(enabled: Boolean) = update { it.copy(compactSongRows = enabled) }

    fun setKeepScreenOnWhilePlaying(enabled: Boolean) = update { it.copy(keepScreenOnWhilePlaying = enabled) }

    fun setScanLibraryOnStart(enabled: Boolean) = update { it.copy(scanLibraryOnStart = enabled) }

    fun setStopPlaybackOnClose(enabled: Boolean) = update { it.copy(stopPlaybackOnClose = enabled) }

    fun setAssignCreatedTagToOpenSong(enabled: Boolean) = update {
        it.copy(assignCreatedTagToOpenSong = enabled)
    }

    fun setTimerSignal(signal: TimerSignal) = update { it.copy(timerSignal = signal) }

    fun setLastSeenVersion(version: String) = update { it.copy(lastSeenVersion = version) }

    fun setLastTab(tab: String) = update { it.copy(lastTab = tab) }

    private fun update(transform: (AppSettings) -> AppSettings) {
        val next = transform(_settings.value)
        prefs.edit()
            .putString(KEY_THEME, next.themeId)
            .putBoolean(KEY_TAGS, next.showTagsInLists)
            .putBoolean(KEY_COMPACT, next.compactSongRows)
            .putBoolean(KEY_SCREEN, next.keepScreenOnWhilePlaying)
            .putBoolean(KEY_SCAN, next.scanLibraryOnStart)
            .putBoolean(KEY_STOP_ON_CLOSE, next.stopPlaybackOnClose)
            .putBoolean(KEY_ASSIGN_CREATED_TAG, next.assignCreatedTagToOpenSong)
            .putString(KEY_TIMER_SIGNAL, next.timerSignal.id)
            .putString(KEY_SEEN_VERSION, next.lastSeenVersion)
            .putString(KEY_LAST_TAB, next.lastTab)
            .apply()
        _settings.update { next }
    }

    private fun read(): AppSettings = AppSettings(
        themeId = prefs.getString(KEY_THEME, AppSettings.DEFAULT_THEME) ?: AppSettings.DEFAULT_THEME,
        showTagsInLists = prefs.getBoolean(KEY_TAGS, true),
        compactSongRows = prefs.getBoolean(KEY_COMPACT, false),
        keepScreenOnWhilePlaying = prefs.getBoolean(KEY_SCREEN, false),
        scanLibraryOnStart = prefs.getBoolean(KEY_SCAN, true),
        stopPlaybackOnClose = prefs.getBoolean(KEY_STOP_ON_CLOSE, false),
        assignCreatedTagToOpenSong = prefs.getBoolean(KEY_ASSIGN_CREATED_TAG, false),
        timerSignal = TimerSignal.fromId(prefs.getString(KEY_TIMER_SIGNAL, TimerSignal.NONE.id)),
        lastSeenVersion = prefs.getString(KEY_SEEN_VERSION, "").orEmpty(),
        lastTab = prefs.getString(KEY_LAST_TAB, "library").orEmpty().ifBlank { "library" },
    )

    companion object {
        private const val PREFS = "pasa_settings"
        private const val KEY_THEME = "themeId"
        private const val KEY_TAGS = "showTagsInLists"
        private const val KEY_COMPACT = "compactSongRows"
        private const val KEY_SCREEN = "keepScreenOnWhilePlaying"
        private const val KEY_SCAN = "scanLibraryOnStart"
        private const val KEY_STOP_ON_CLOSE = "stopPlaybackOnClose"
        private const val KEY_ASSIGN_CREATED_TAG = "assignCreatedTagToOpenSong"
        private const val KEY_TIMER_SIGNAL = "timerSignal"
        private const val KEY_SEEN_VERSION = "lastSeenVersion"
        private const val KEY_LAST_TAB = "lastTab"
    }
}
