package com.pasa.musicplayer.data

import com.pasa.musicplayer.domain.Song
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
            SoundFeatures(
                loudness = 0.18f, brightness = 0.22f, bass = 0.28f, density = 0.20f, dynamics = 0.15f,
                flatness = 0.22f, high = 0.14f, lowMid = 0.36f,
                bands = listOf(0.10f, 0.12f, 0.18f, 0.22f, 0.16f, 0.12f, 0.06f, 0.04f),
            ),
            Random(1),
        )
        val loud = SoundCoverRenderer.render(
            SoundFeatures(
                loudness = 0.86f, brightness = 0.40f, bass = 0.16f, density = 0.92f, dynamics = 0.70f,
                flatness = 0.60f, high = 0.40f, lowMid = 0.16f,
                bands = listOf(0.08f, 0.07f, 0.07f, 0.10f, 0.14f, 0.26f, 0.18f, 0.10f),
            ),
            Random(1),
        )
        val waves = SoundCoverRenderer.render(
            SoundFeatures(
                loudness = 0.70f, brightness = 0.36f, bass = 0.16f, density = 0.70f, dynamics = 0.74f,
                flatness = 0.50f, high = 0.40f, lowMid = 0.16f, tempo = 0.86f,
            ),
            Random(2),
        )
        val geometry = SoundCoverRenderer.render(
            SoundFeatures(
                loudness = 0.42f, brightness = 0.24f, bass = 0.18f, density = 0.40f, dynamics = 0.28f,
                flatness = 0.34f, high = 0.16f, lowMid = 0.38f, mid = 0.34f,
            ),
            Random(3),
        )
        val crosses = SoundCoverRenderer.render(
            SoundFeatures(
                loudness = 0.62f, brightness = 0.20f, bass = 0.16f, density = 0.70f, dynamics = 0.70f,
                flatness = 0.50f, high = 0.20f, lowMid = 0.22f, mid = 0.24f, tempo = 0.95f, onset = 0.17f,
            ),
            Random(4),
        )
        val blocks = SoundCoverRenderer.render(
            SoundFeatures(
                loudness = 0.58f, brightness = 0.22f, bass = 0.32f, density = 0.50f, dynamics = 0.30f,
                flatness = 0.50f, high = 0.16f, lowMid = 0.28f, mid = 0.22f, tempo = 0.20f,
            ),
            Random(5),
        )
        val triangles = SoundCoverRenderer.render(
            SoundFeatures(
                loudness = 0.52f, brightness = 0.20f, bass = 0.16f, density = 0.58f, dynamics = 0.66f,
                flatness = 0.42f, high = 0.30f, lowMid = 0.20f, mid = 0.38f, tempo = 0.28f,
            ),
            Random(6),
        )
        val spirals = SoundCoverRenderer.render(
            SoundFeatures(
                loudness = 0.50f, brightness = 0.20f, bass = 0.16f, density = 0.56f, dynamics = 0.76f,
                flatness = 0.28f, high = 0.18f, lowMid = 0.20f, mid = 0.36f, tempo = 0.30f,
            ),
            Random(7),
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
        assertTrue(uniqueSampledColors(crosses) > 40)
        assertTrue(uniqueSampledColors(blocks) > 40)
        assertTrue(uniqueSampledColors(triangles) > 40)
        assertTrue(uniqueSampledColors(spirals) > 40)
        assertTrue(sampledDistance(quiet, loud) > sampledDistance(quiet, geometry))
        assertTrue(sampledDistance(loud, waves) > 20_000)
    }

    @Test
    fun previewCoverIsStableForTheSameSongAndDiffersAcrossSongs() {
        val first = Song(
            id = 1,
            title = "Gunman",
            artist = "Ogan",
            album = "",
            durationMs = 120_000L,
            uri = "content://song/1",
            fingerprint = "aaa",
        )
        val same = first.copy(title = "Other title")
        val second = first.copy(id = 2, fingerprint = "bbb")
        val preview = SongSoundCover.preview(first)
        val again = SongSoundCover.preview(same)
        val other = SongSoundCover.preview(second)
        assertEquals(SoundCoverRenderer.SIZE, preview.width)
        assertEquals(0, sampledDistance(preview, again))
        assertTrue(sampledDistance(preview, other) > 0)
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
