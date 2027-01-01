package com.pasa.musicplayer

import android.content.Intent
import android.os.Bundle
import android.view.KeyEvent
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.ViewModelProvider
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pasa.musicplayer.playback.PlaybackService
import com.pasa.musicplayer.ui.PasaMusicRoot
import com.pasa.musicplayer.ui.PlayerViewModel
import com.pasa.musicplayer.ui.theme.PasaMusicTheme
import com.pasa.musicplayer.ui.theme.themeIsDark

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (BuildConfig.DEBUG) {
            DebugPerf.installActivity(this)
        }
        enableEdgeToEdge()
        val app = application as PasaMusicApp
        setContent {
            val settings by app.settings.settings.collectAsStateWithLifecycle()
            PasaMusicTheme(themeId = settings.themeId) {
                val dark = themeIsDark(settings.themeId, isSystemInDarkTheme())
                val view = LocalView.current
                SideEffect {
                    WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !dark
                    WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !dark
                }
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                    contentColor = MaterialTheme.colorScheme.onBackground,
                ) {
                    PasaMusicRoot()
                }
            }
        }
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (PlaybackService.volumeSkipActive()) {
            when (event.keyCode) {
                KeyEvent.KEYCODE_VOLUME_UP, KeyEvent.KEYCODE_VOLUME_DOWN -> {
                    if (event.action == KeyEvent.ACTION_DOWN && event.repeatCount == 0) {
                        PlaybackService.skipFromVolumeKey(event.keyCode == KeyEvent.KEYCODE_VOLUME_UP)
                    }
                    return true
                }
            }
        }
        return super.dispatchKeyEvent(event)
    }

    fun setKeepScreenOn(enabled: Boolean) {
        if (enabled) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    override fun onStop() {
        val viewModel = runCatching {
            ViewModelProvider(this)[PlayerViewModel::class.java]
        }.getOrNull()
        viewModel?.flushPlaybackProgress()
        val settings = (application as PasaMusicApp).settings.settings.value
        if (!isChangingConfigurations && settings.pauseOnBackground) {
            viewModel?.pauseIfPlaying()
        }
        (application as PasaMusicApp).settings.setLastLeftAt(System.currentTimeMillis())
        super.onStop()
    }

    fun closeAppFully() {
        val app = application as PasaMusicApp
        app.settings.setLastLeftAt(System.currentTimeMillis())
        app.sleepTimer.cancel()
        PlaybackService.requestShutdown(this)
        finishAndRemoveTask()
    }

    override fun onDestroy() {
        val app = application as PasaMusicApp
        if (isFinishing && app.settings.settings.value.stopPlaybackOnClose) {
            PlaybackService.requestShutdown(this)
        }
        super.onDestroy()
    }
}
