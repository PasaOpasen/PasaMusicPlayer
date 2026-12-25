package com.pasa.musicplayer.data

import com.pasa.musicplayer.domain.SoundFeatures
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.random.Random

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SoundCoverRendererTest {
    @Test
    fun rendersCoverBitmapAndJpegBytes() {
        val quiet = SoundCoverRenderer.render(
            SoundFeatures(0.15f, 0.25f, 0.50f, 0.18f, 0.12f),
            Random(1),
        )
        val loud = SoundCoverRenderer.render(
            SoundFeatures(0.90f, 0.70f, 0.20f, 0.80f, 0.60f),
            Random(1),
        )
        assertEquals(SoundCoverRenderer.SIZE, quiet.width)
        assertEquals(SoundCoverRenderer.SIZE, quiet.height)
        assertEquals(SoundCoverRenderer.SIZE, loud.width)
        assertTrue(SongSoundCover.bytes(quiet).isNotEmpty())
        assertTrue(SongSoundCover.bytes(loud).isNotEmpty())
    }
}
