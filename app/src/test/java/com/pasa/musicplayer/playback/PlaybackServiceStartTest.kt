package com.pasa.musicplayer.playback

import android.content.Intent
import android.media.AudioManager
import androidx.test.core.app.ApplicationProvider
import com.pasa.musicplayer.PasaMusicApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = PasaMusicApp::class)
class PlaybackServiceStartTest {
    @Test
    fun settingsApplyWhenTheServiceStarts() {
        val app = ApplicationProvider.getApplicationContext<PasaMusicApp>()
        app.settings.resetSettingsTabToDefaults()
        app.settings.setSkipSilence(true)
        app.settings.setSongFadeInMs(5_000L)
        val controller = Robolectric.buildService(PlaybackService::class.java).create()
        val service = controller.get()

        assertTrue(service.skipSilenceEnabledForTest())
        assertEquals(0f, service.playerVolumeForTest())
        controller.destroy()
    }

    @Test
    fun listeningProfileAppliesSkipSilenceWhenTheServiceStarts() {
        val app = ApplicationProvider.getApplicationContext<PasaMusicApp>()
        app.settings.resetSettingsTabToDefaults()
        app.settings.setSettingsProfile(com.pasa.musicplayer.data.SettingsProfiles.LISTENING)
        val controller = Robolectric.buildService(PlaybackService::class.java).create()
        val service = controller.get()

        assertTrue(service.skipSilenceEnabledForTest())
        controller.destroy()
        app.settings.resetSettingsTabToDefaults()
        app.settings.setSettingsProfile(com.pasa.musicplayer.data.SettingsProfiles.BASIC)
    }

    @Test
    fun volumeKeysSkipWhenTheScreenIsAlreadyOffAtStart() {
        val app = ApplicationProvider.getApplicationContext<PasaMusicApp>()
        app.settings.setVolumeKeysSkipWhenScreenOff(true)
        val audio = app.getSystemService(AudioManager::class.java)
        audio.setStreamVolume(AudioManager.STREAM_MUSIC, 6, 0)
        shadowOf(app.getSystemService(android.os.PowerManager::class.java)).setIsInteractive(false)

        val controller = Robolectric.buildService(PlaybackService::class.java).create()
        val service = controller.get()

        assertTrue(service.volumeSkipActiveForTest())
        assertTrue(service.devicePlaybackLocalForTest())

        val before = audio.getStreamVolume(AudioManager.STREAM_MUSIC)
        audio.setStreamVolume(AudioManager.STREAM_MUSIC, before + 1, 0)
        app.sendBroadcast(
            Intent(ScreenOffVolumeSkip.VOLUME_CHANGED_ACTION)
                .putExtra(ScreenOffVolumeSkip.EXTRA_VOLUME_STREAM_TYPE, AudioManager.STREAM_MUSIC)
                .putExtra(ScreenOffVolumeSkip.EXTRA_VOLUME_STREAM_VALUE, before + 1),
        )
        shadowOf(android.os.Looper.getMainLooper()).idle()

        assertEquals(before, audio.getStreamVolume(AudioManager.STREAM_MUSIC))
        controller.destroy()
        app.settings.setVolumeKeysSkipWhenScreenOff(false)
    }
}
