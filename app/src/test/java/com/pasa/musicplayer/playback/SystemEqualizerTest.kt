package com.pasa.musicplayer.playback

import android.media.audiofx.AudioEffect
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SystemEqualizerTest {
    @Test
    fun intentAsksThePhoneEqualizerForThisAppSession() {
        val intent = SystemEqualizer.intent("com.pasa.musicplayer", 42)
        assertEquals(AudioEffect.ACTION_DISPLAY_AUDIO_EFFECT_CONTROL_PANEL, intent.action)
        assertEquals("com.pasa.musicplayer", intent.getStringExtra(AudioEffect.EXTRA_PACKAGE_NAME))
        assertEquals(42, intent.getIntExtra(AudioEffect.EXTRA_AUDIO_SESSION, -1))
        assertEquals(
            AudioEffect.CONTENT_TYPE_MUSIC,
            intent.getIntExtra(AudioEffect.EXTRA_CONTENT_TYPE, -1),
        )
        assertEquals(0, SystemEqualizer.intent("com.pasa.musicplayer", -3).getIntExtra(AudioEffect.EXTRA_AUDIO_SESSION, -1))
    }
}
