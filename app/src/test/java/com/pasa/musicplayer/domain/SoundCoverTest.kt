package com.pasa.musicplayer.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

class SoundCoverTest {
    @Test
    fun middleWindowTakesAtMostThirtySeconds() {
        val longSong = SoundCoverWindow.of(180_000L)
        assertEquals(75_000L, longSong.startMs)
        assertEquals(30_000L, longSong.lengthMs)

        val shortSong = SoundCoverWindow.of(12_000L)
        assertEquals(0L, shortSong.startMs)
        assertEquals(12_000L, shortSong.lengthMs)
    }

    @Test
    fun quietLowToneAndBrightNoiseGiveDifferentFeatures() {
        val rate = 16_000
        val quiet = SoundFeatures.fromMono(tone(rate, 180.0, 0.08f), rate)
        val bright = SoundFeatures.fromMono(noise(rate, 0.7f), rate)
        assertNotNull(quiet)
        assertNotNull(bright)
        assertTrue(quiet!!.loudness < bright!!.loudness)
        assertTrue(quiet.brightness < bright.brightness)
        assertTrue(quiet.density < bright.density)
    }

    @Test
    fun similarFeaturesGiveCloserLooksThanDistantOnes() {
        val calm = SoundFeatures(0.18f, 0.22f, 0.55f, 0.20f, 0.15f)
        val alsoCalm = SoundFeatures(0.20f, 0.24f, 0.52f, 0.22f, 0.18f)
        val harsh = SoundFeatures(0.86f, 0.80f, 0.18f, 0.84f, 0.70f)
        val calmLook = SoundCoverLook.from(calm)
        val alsoCalmLook = SoundCoverLook.from(alsoCalm)
        val harshLook = SoundCoverLook.from(harsh)
        assertTrue(colorDistance(calmLook.background, alsoCalmLook.background) < colorDistance(calmLook.background, harshLook.background))
        assertTrue(abs(calmLook.lineCount - alsoCalmLook.lineCount) < abs(calmLook.lineCount - harshLook.lineCount))
        assertTrue(lightness(calmLook.background) > lightness(harshLook.background))
        assertEquals(calm.packed(), SoundFeatures.parse(calm.packed())!!.packed())
        assertEquals(SoundCoverFamily.ORGANIC, calmLook.family)
        assertEquals(SoundCoverFamily.ORGANIC, alsoCalmLook.family)
        assertEquals(SoundCoverFamily.SHARDS, harshLook.family)
        assertEquals(
            SoundCoverFamily.WAVES,
            SoundCoverLook.familyOf(SoundFeatures(0.45f, 0.72f, 0.22f, 0.58f, 0.40f)),
        )
        assertEquals(
            SoundCoverFamily.GEOMETRY,
            SoundCoverLook.familyOf(SoundFeatures(0.22f, 0.40f, 0.30f, 0.24f, 0.18f)),
        )
    }

    private fun tone(rate: Int, hz: Double, amplitude: Float): FloatArray =
        FloatArray(rate * 2) { index ->
            (amplitude * sin(2.0 * PI * hz * index / rate)).toFloat()
        }

    private fun noise(rate: Int, amplitude: Float): FloatArray {
        var seed = 17
        return FloatArray(rate * 2) {
            seed = seed * 1_103_515_245 + 12_345
            amplitude * (((seed ushr 16) and 0x7fff) / 32768f * 2f - 1f)
        }
    }

    private fun colorDistance(left: Int, right: Int): Int {
        val dr = ((left shr 16) and 0xFF) - ((right shr 16) and 0xFF)
        val dg = ((left shr 8) and 0xFF) - ((right shr 8) and 0xFF)
        val db = (left and 0xFF) - (right and 0xFF)
        return dr * dr + dg * dg + db * db
    }

    private fun lightness(color: Int): Int {
        val r = (color shr 16) and 0xFF
        val g = (color shr 8) and 0xFF
        val b = color and 0xFF
        return r + g + b
    }
}
