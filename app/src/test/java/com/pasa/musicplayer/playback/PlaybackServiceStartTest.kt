package com.pasa.musicplayer.playback

import androidx.test.core.app.ApplicationProvider
import com.pasa.musicplayer.PasaMusicApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = PasaMusicApp::class)
class PlaybackServiceStartTest {
    @Test
    fun settingsApplyWhenTheServiceStarts() {
        val app = ApplicationProvider.getApplicationContext<PasaMusicApp>()
        app.settings.setSkipSilence(true)
        app.settings.setSongFadeInMs(5_000L)
        val service = Robolectric.buildService(PlaybackService::class.java).create().get()

        assertTrue(service.skipSilenceEnabledForTest())
        assertEquals(0f, service.playerVolumeForTest())
    }
}
