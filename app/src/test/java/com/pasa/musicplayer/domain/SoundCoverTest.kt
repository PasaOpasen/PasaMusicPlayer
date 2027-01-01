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
    fun fourWindowsCoverDifferentPartsAndStayWithinTwentySeconds() {
        val windows = SoundCoverWindows.of(180_000L)
        assertEquals(4, windows.size)
        assertEquals(20_000L, windows[0].startMs)
        assertEquals(65_000L, windows[1].startMs)
        assertEquals(110_000L, windows[2].startMs)
        assertEquals(155_000L, windows[3].startMs)
        assertTrue(windows.all { it.lengthMs == 5_000L })
        assertEquals(20_000L, windows.sumOf { it.lengthMs })

        val shortSong = SoundCoverWindows.of(12_000L)
        assertEquals(4, shortSong.size)
        assertTrue(shortSong.sumOf { it.lengthMs } <= 12_000L)
        assertTrue(shortSong.all { it.startMs + it.lengthMs <= 12_000L })
    }

    @Test
    fun decodeSkipsSamplesFarBeforeTheWindow() {
        assertTrue(SoundCoverDecode.tooEarly(0L, 65_000L))
        assertTrue(SoundCoverDecode.tooEarly(63_000_000L, 65_000L))
        assertTrue(!SoundCoverDecode.tooEarly(64_000_000L, 65_000L))
        assertTrue(!SoundCoverDecode.tooEarly(65_000_000L, 65_000L))
        assertEquals(64_000L, SoundCoverDecode.prerollStartMs(65_000L))
        assertEquals(0L, SoundCoverDecode.prerollStartMs(400L))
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
        assertTrue(quiet.flatness < bright.flatness)
        assertEquals(8, quiet.bands.size)
        assertEquals(quiet.packed(), SoundFeatures.parse(quiet.packed())!!.packed())
        assertEquals(null, SoundFeatures.parse("0.1,0.2,0.3,0.4,0.5"))
    }

    @Test
    fun similarFeaturesGiveCloserLooksThanDistantOnes() {
        val calm = features(
            loudness = 0.18f,
            brightness = 0.22f,
            bass = 0.28f,
            density = 0.20f,
            dynamics = 0.15f,
            flatness = 0.22f,
            high = 0.14f,
            lowMid = 0.36f,
            bands = listOf(0.10f, 0.12f, 0.18f, 0.22f, 0.16f, 0.12f, 0.06f, 0.04f),
        )
        val alsoCalm = features(
            loudness = 0.20f,
            brightness = 0.24f,
            bass = 0.27f,
            density = 0.22f,
            dynamics = 0.18f,
            flatness = 0.24f,
            high = 0.15f,
            lowMid = 0.34f,
            bands = listOf(0.11f, 0.12f, 0.17f, 0.21f, 0.16f, 0.13f, 0.06f, 0.04f),
        )
        val harsh = features(
            loudness = 0.86f,
            brightness = 0.40f,
            bass = 0.16f,
            density = 0.92f,
            dynamics = 0.70f,
            flatness = 0.60f,
            high = 0.40f,
            lowMid = 0.16f,
            bands = listOf(0.08f, 0.07f, 0.07f, 0.10f, 0.14f, 0.26f, 0.18f, 0.10f),
        )
        val calmLook = SoundCoverLook.from(calm)
        val alsoCalmLook = SoundCoverLook.from(alsoCalm)
        val harshLook = SoundCoverLook.from(harsh)
        assertTrue(colorDistance(calmLook.background, alsoCalmLook.background) < colorDistance(calmLook.background, harshLook.background))
        assertTrue(abs(calmLook.lineCount - alsoCalmLook.lineCount) <= abs(calmLook.lineCount - harshLook.lineCount))
        assertTrue(lightness(calmLook.background) > lightness(harshLook.background))
        assertTrue(hueDistance(SoundCoverLook.hueOf(calm), SoundCoverLook.hueOf(alsoCalm)) < hueDistance(SoundCoverLook.hueOf(calm), SoundCoverLook.hueOf(harsh)))
        assertEquals(SoundCoverFamily.ORGANIC, calmLook.family)
        assertEquals(SoundCoverFamily.ORGANIC, alsoCalmLook.family)
        assertEquals(SoundCoverFamily.SHARDS, harshLook.family)
        assertEquals(
            SoundCoverFamily.WAVES,
            SoundCoverLook.familyOf(
                features(
                    loudness = 0.70f,
                    brightness = 0.36f,
                    bass = 0.16f,
                    density = 0.70f,
                    dynamics = 0.74f,
                    flatness = 0.50f,
                    high = 0.40f,
                    lowMid = 0.16f,
                    tempo = 0.86f,
                ),
            ),
        )
        assertEquals(
            SoundCoverFamily.GEOMETRY,
            SoundCoverLook.familyOf(
                features(
                    loudness = 0.42f,
                    brightness = 0.24f,
                    bass = 0.18f,
                    density = 0.40f,
                    dynamics = 0.28f,
                    flatness = 0.34f,
                    high = 0.16f,
                    lowMid = 0.38f,
                    mid = 0.34f,
                ),
            ),
        )
        assertEquals(
            SoundCoverFamily.CROSSES,
            SoundCoverLook.familyOf(
                features(
                    loudness = 0.62f,
                    brightness = 0.20f,
                    bass = 0.16f,
                    density = 0.70f,
                    dynamics = 0.70f,
                    flatness = 0.50f,
                    high = 0.20f,
                    lowMid = 0.22f,
                    mid = 0.24f,
                    tempo = 0.95f,
                    onset = 0.17f,
                ),
            ),
        )
        assertEquals(
            SoundCoverFamily.BLOCKS,
            SoundCoverLook.familyOf(
                features(
                    loudness = 0.58f,
                    brightness = 0.22f,
                    bass = 0.32f,
                    density = 0.50f,
                    dynamics = 0.30f,
                    flatness = 0.50f,
                    high = 0.16f,
                    lowMid = 0.28f,
                    mid = 0.22f,
                    tempo = 0.20f,
                ),
            ),
        )
        assertEquals(
            SoundCoverFamily.TRIANGLES,
            SoundCoverLook.familyOf(
                features(
                    loudness = 0.52f,
                    brightness = 0.20f,
                    bass = 0.16f,
                    density = 0.58f,
                    dynamics = 0.66f,
                    flatness = 0.42f,
                    high = 0.30f,
                    lowMid = 0.20f,
                    mid = 0.38f,
                    tempo = 0.28f,
                ),
            ),
        )
        assertEquals(
            SoundCoverFamily.SPIRALS,
            SoundCoverLook.familyOf(
                features(
                    loudness = 0.50f,
                    brightness = 0.20f,
                    bass = 0.16f,
                    density = 0.56f,
                    dynamics = 0.76f,
                    flatness = 0.28f,
                    high = 0.18f,
                    lowMid = 0.20f,
                    mid = 0.36f,
                    tempo = 0.30f,
                ),
            ),
        )
    }

    @Test
    fun averagedWindowsStayCloseToTheirParts() {
        val first = features(flatness = 0.30f, high = 0.20f, bands = List(8) { 0.10f + it * 0.01f })
        val second = features(flatness = 0.34f, high = 0.22f, bands = List(8) { 0.12f + it * 0.01f })
        val average = SoundFeatures.average(listOf(first, second))!!
        assertEquals(0.32f, average.flatness, 0.0001f)
        assertEquals(0.21f, average.high, 0.0001f)
        assertEquals(0.11f, average.bands[0], 0.0001f)
    }

    private fun features(
        loudness: Float = 0.5f,
        brightness: Float = 0.25f,
        bass: Float = 0.2f,
        density: Float = 0.5f,
        dynamics: Float = 0.4f,
        flatness: Float = 0.4f,
        high: Float = 0.3f,
        lowMid: Float = 0.2f,
        mid: Float = 0.3f,
        tempo: Float = 0.5f,
        onset: Float = 0.15f,
        bands: List<Float> = emptyList(),
    ) = SoundFeatures(
        loudness, brightness, bass, density, dynamics,
        flatness, high, lowMid, mid, tempo, onset, bands,
    )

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

    private fun hueDistance(left: Float, right: Float): Float {
        val delta = abs(left - right) % 360f
        return minOf(delta, 360f - delta)
    }

    private fun lightness(color: Int): Int {
        val r = (color shr 16) and 0xFF
        val g = (color shr 8) and 0xFF
        val b = color and 0xFF
        return r + g + b
    }
}
