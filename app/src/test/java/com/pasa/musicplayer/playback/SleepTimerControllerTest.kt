package com.pasa.musicplayer.playback

import androidx.test.core.app.ApplicationProvider
import com.pasa.musicplayer.PasaMusicApp
import com.pasa.musicplayer.data.SettingsStore
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = PasaMusicApp::class)
class SleepTimerControllerTest {
    @Test
    fun detachKeepsTheRunningTimer() {
        val app = ApplicationProvider.getApplicationContext<PasaMusicApp>()
        val timer = SleepTimerController(app, SettingsStore(app))
        timer.attach(pause = {}, volume = {}, pauseAtEnd = {})
        timer.startMinutes(5)
        assertTrue(timer.state.value.active)

        timer.detach()

        assertTrue(timer.state.value.active)
        val restored = SleepTimerController(app, SettingsStore(app))
        restored.attach(pause = {}, volume = {}, pauseAtEnd = {})
        assertTrue(restored.state.value.active)
    }
}
