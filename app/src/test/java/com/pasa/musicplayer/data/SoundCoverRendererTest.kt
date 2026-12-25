package com.pasa.musicplayer.data

import com.pasa.musicplayer.domain.SoundFeatures
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.random.Random

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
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
        val waves = SoundCoverRenderer.render(
            SoundFeatures(0.45f, 0.72f, 0.22f, 0.58f, 0.40f),
            Random(2),
        )
        val geometry = SoundCoverRenderer.render(
            SoundFeatures(0.22f, 0.40f, 0.30f, 0.24f, 0.18f),
            Random(3),
        )
        assertEquals(SoundCoverRenderer.SIZE, quiet.width)
        assertEquals(SoundCoverRenderer.SIZE, quiet.height)
        assertEquals(SoundCoverRenderer.SIZE, loud.width)
        assertTrue(SongSoundCover.bytes(quiet).isNotEmpty())
        assertTrue(SongSoundCover.bytes(loud).isNotEmpty())
        assertTrue(averageLightness(quiet) > averageLightness(loud))
        assertTrue(uniqueSampledColors(quiet) > 40)
        assertTrue(uniqueSampledColors(loud) > 40)
        assertTrue(uniqueSampledColors(waves) > 40)
        assertTrue(uniqueSampledColors(geometry) > 40)
        assertTrue(sampledDistance(quiet, loud) > sampledDistance(quiet, geometry))
        assertTrue(sampledDistance(loud, waves) > 20_000)
    }

    private fun averageLightness(bitmap: android.graphics.Bitmap): Int {
        var sum = 0L
        var count = 0
        var y = 0
        while (y < bitmap.height) {
            var x = 0
            while (x < bitmap.width) {
                val color = bitmap.getPixel(x, y)
                sum += ((color shr 16) and 0xFF) + ((color shr 8) and 0xFF) + (color and 0xFF)
                count += 1
                x += 8
            }
            y += 8
        }
        return (sum / count).toInt()
    }

    private fun uniqueSampledColors(bitmap: android.graphics.Bitmap): Int {
        val colors = mutableSetOf<Int>()
        var y = 0
        while (y < bitmap.height) {
            var x = 0
            while (x < bitmap.width) {
                colors += bitmap.getPixel(x, y) and 0x00FFFFFF
                x += 6
            }
            y += 6
        }
        return colors.size
    }

    private fun sampledDistance(left: android.graphics.Bitmap, right: android.graphics.Bitmap): Long {
        var sum = 0L
        var y = 0
        while (y < left.height) {
            var x = 0
            while (x < left.width) {
                val a = left.getPixel(x, y)
                val b = right.getPixel(x, y)
                val dr = ((a shr 16) and 0xFF) - ((b shr 16) and 0xFF)
                val dg = ((a shr 8) and 0xFF) - ((b shr 8) and 0xFF)
                val db = (a and 0xFF) - (b and 0xFF)
                sum += dr * dr + dg * dg + db * db
                x += 8
            }
            y += 8
        }
        return sum
    }
}
