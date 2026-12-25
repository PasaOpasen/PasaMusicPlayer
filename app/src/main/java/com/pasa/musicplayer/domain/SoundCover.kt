package com.pasa.musicplayer.domain

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

data class SoundCoverWindow(
    val startMs: Long,
    val lengthMs: Long,
) {
    companion object {
        const val MAX_MS = 30_000L

        fun of(durationMs: Long): SoundCoverWindow {
            val length = if (durationMs <= 0L) MAX_MS else min(MAX_MS, durationMs)
            val start = if (durationMs <= length) 0L else (durationMs - length) / 2L
            return SoundCoverWindow(startMs = start, lengthMs = length)
        }
    }
}

data class SoundFeatures(
    val loudness: Float,
    val brightness: Float,
    val bass: Float,
    val density: Float,
    val dynamics: Float,
) {
    fun packed(): String = listOf(loudness, brightness, bass, density, dynamics)
        .joinToString(",") { value -> String.format(java.util.Locale.US, "%.4f", value) }

    companion object {
        fun parse(raw: String): SoundFeatures? {
            val parts = raw.split(',')
            if (parts.size != 5) return null
            val values = parts.map { it.toFloatOrNull() ?: return null }
            return SoundFeatures(
                loudness = values[0].coerceIn(0f, 1f),
                brightness = values[1].coerceIn(0f, 1f),
                bass = values[2].coerceIn(0f, 1f),
                density = values[3].coerceIn(0f, 1f),
                dynamics = values[4].coerceIn(0f, 1f),
            )
        }

        fun fromMono(samples: FloatArray, sampleRate: Int): SoundFeatures? {
            if (samples.size < 256 || sampleRate <= 0) return null
            val window = 1024
            val hop = 512
            var offset = 0
            var windows = 0
            var rmsSum = 0.0
            var rmsSq = 0.0
            var centroidSum = 0.0
            var bassSum = 0.0
            var fluxSum = 0.0
            var zcrSum = 0.0
            var previousMag: FloatArray? = null
            val nyquist = sampleRate / 2f
            while (offset + window <= samples.size) {
                val slice = samples.copyOfRange(offset, offset + window)
                val rms = rms(slice)
                rmsSum += rms
                rmsSq += rms * rms
                val mag = SimpleFft.magnitudes(slice)
                centroidSum += spectralCentroid(mag, sampleRate) / nyquist
                bassSum += bassRatio(mag, sampleRate)
                zcrSum += zeroCrossingRate(slice)
                previousMag?.let { prev ->
                    var flux = 0f
                    for (i in mag.indices) {
                        val delta = mag[i] - prev[i]
                        if (delta > 0f) flux += delta
                    }
                    fluxSum += flux
                }
                previousMag = mag
                windows += 1
                offset += hop
            }
            if (windows == 0) return null
            val meanRms = (rmsSum / windows).toFloat()
            val variance = max(0.0, rmsSq / windows - meanRms * meanRms)
            val loudness = (ln(1.0 + meanRms * 12.0) / ln(13.0)).toFloat().coerceIn(0f, 1f)
            val brightness = (centroidSum / windows).toFloat().coerceIn(0f, 1f)
            val bass = (bassSum / windows).toFloat().coerceIn(0f, 1f)
            val density = (
                0.55f * (zcrSum / windows).toFloat().coerceIn(0f, 1f) * 4f +
                    0.45f * (fluxSum / max(1, windows - 1)).toFloat().coerceIn(0f, 8f) / 8f
                ).coerceIn(0f, 1f)
            val dynamics = (sqrt(variance) * 8.0).toFloat().coerceIn(0f, 1f)
            return SoundFeatures(loudness, brightness, bass, density, dynamics)
        }

        private fun rms(slice: FloatArray): Float {
            var energy = 0.0
            for (sample in slice) energy += sample * sample
            return sqrt(energy / slice.size).toFloat()
        }

        private fun zeroCrossingRate(slice: FloatArray): Float {
            var crosses = 0
            for (i in 1 until slice.size) {
                if (slice[i - 1] >= 0f && slice[i] < 0f || slice[i - 1] < 0f && slice[i] >= 0f) {
                    crosses += 1
                }
            }
            return crosses.toFloat() / slice.size
        }

        private fun spectralCentroid(mag: FloatArray, sampleRate: Int): Float {
            var weighted = 0.0
            var total = 0.0
            val binHz = sampleRate.toFloat() / (mag.size * 2)
            for (i in 1 until mag.size) {
                val value = mag[i].toDouble()
                weighted += value * (i * binHz)
                total += value
            }
            if (total <= 1e-9) return 0f
            return (weighted / total).toFloat()
        }

        private fun bassRatio(mag: FloatArray, sampleRate: Int): Float {
            val binHz = sampleRate.toFloat() / (mag.size * 2)
            var bass = 0.0
            var total = 0.0
            for (i in 1 until mag.size) {
                val value = mag[i].toDouble()
                total += value
                if (i * binHz <= 250f) bass += value
            }
            if (total <= 1e-9) return 0f
            return (bass / total).toFloat()
        }
    }
}

enum class SoundCoverFamily { ORGANIC, GEOMETRY, SHARDS, WAVES }

data class SoundCoverLook(
    val background: Int,
    val ink: Int,
    val accent: Int,
    val lineCount: Int,
    val blobCount: Int,
    val curved: Boolean,
    val stroke: Float,
    val family: SoundCoverFamily,
) {
    companion object {
        fun from(features: SoundFeatures): SoundCoverLook {
            val family = familyOf(features)
            val hue = when (family) {
                SoundCoverFamily.ORGANIC -> 32f + features.bass * 10f
                SoundCoverFamily.GEOMETRY -> 36f + features.brightness * 12f
                SoundCoverFamily.SHARDS -> 2f + features.dynamics * 8f
                SoundCoverFamily.WAVES -> 214f + features.brightness * 16f
            }
            val bgLight = when (family) {
                SoundCoverFamily.SHARDS -> 0.06f + (1f - features.loudness) * 0.06f
                SoundCoverFamily.WAVES -> 0.16f + (1f - features.loudness) * 0.10f
                else -> 0.90f - features.loudness * 0.28f
            }
            val inkLight = when (family) {
                SoundCoverFamily.SHARDS -> 0.86f
                SoundCoverFamily.WAVES -> 0.72f
                else -> 0.28f + features.brightness * 0.12f
            }
            val accentHue = when (family) {
                SoundCoverFamily.SHARDS -> 0f
                SoundCoverFamily.WAVES -> 48f
                else -> (hue + 18f + features.bass * 12f) % 360f
            }
            return SoundCoverLook(
                background = hsl(
                    hue,
                    when (family) {
                        SoundCoverFamily.SHARDS -> 0.18f
                        SoundCoverFamily.WAVES -> 0.62f
                        else -> 0.22f + features.bass * 0.10f
                    },
                    bgLight,
                ),
                ink = hsl(hue, 0.42f + features.density * 0.28f, inkLight),
                accent = hsl(accentHue, 0.62f + features.dynamics * 0.2f, if (bgLight > 0.5f) 0.42f else 0.58f),
                lineCount = (5 + features.density * 16f + features.dynamics * 4f).toInt().coerceIn(5, 24),
                blobCount = (1 + features.bass * 4f).toInt().coerceIn(1, 5),
                curved = features.density < 0.55f,
                stroke = 1.4f + features.loudness * 3.2f + features.bass * 1.4f,
                family = family,
            )
        }

        fun familyOf(features: SoundFeatures): SoundCoverFamily = when {
            features.loudness >= 0.55f && features.density >= 0.50f -> SoundCoverFamily.SHARDS
            features.brightness >= 0.55f && features.density >= 0.38f -> SoundCoverFamily.WAVES
            features.brightness >= 0.32f && features.bass < 0.48f -> SoundCoverFamily.GEOMETRY
            else -> SoundCoverFamily.ORGANIC
        }

        fun hsl(hue: Float, saturation: Float, lightness: Float): Int {
            val h = ((hue % 360f) + 360f) % 360f
            val s = saturation.coerceIn(0f, 1f)
            val l = lightness.coerceIn(0f, 1f)
            val c = (1f - abs(2f * l - 1f)) * s
            val x = c * (1f - abs((h / 60f) % 2f - 1f))
            val m = l - c / 2f
            val (r1, g1, b1) = when {
                h < 60f -> Triple(c, x, 0f)
                h < 120f -> Triple(x, c, 0f)
                h < 180f -> Triple(0f, c, x)
                h < 240f -> Triple(0f, x, c)
                h < 300f -> Triple(x, 0f, c)
                else -> Triple(c, 0f, x)
            }
            val r = ((r1 + m) * 255f).toInt().coerceIn(0, 255)
            val g = ((g1 + m) * 255f).toInt().coerceIn(0, 255)
            val b = ((b1 + m) * 255f).toInt().coerceIn(0, 255)
            return (0xFF shl 24) or (r shl 16) or (g shl 8) or b
        }
    }
}

internal object SimpleFft {
    fun magnitudes(samples: FloatArray): FloatArray {
        val n = Integer.highestOneBit(samples.size).coerceAtLeast(2)
        val real = FloatArray(n)
        val imag = FloatArray(n)
        val limit = min(n, samples.size)
        for (i in 0 until limit) {
            val hann = 0.5f * (1f - cos(2.0 * PI * i / (limit - 1)).toFloat())
            real[i] = samples[i] * hann
        }
        fft(real, imag)
        val half = n / 2
        val mag = FloatArray(half)
        for (i in 0 until half) {
            mag[i] = sqrt(real[i] * real[i] + imag[i] * imag[i])
        }
        return mag
    }

    private fun fft(real: FloatArray, imag: FloatArray) {
        val n = real.size
        var j = 0
        for (i in 1 until n) {
            var bit = n shr 1
            while (j and bit != 0) {
                j = j xor bit
                bit = bit shr 1
            }
            j = j xor bit
            if (i < j) {
                val tr = real[i]
                real[i] = real[j]
                real[j] = tr
                val ti = imag[i]
                imag[i] = imag[j]
                imag[j] = ti
            }
        }
        var len = 2
        while (len <= n) {
            val half = len / 2
            val angle = (-2.0 * PI / len).toFloat()
            val wLenR = cos(angle)
            val wLenI = sin(angle)
            var i = 0
            while (i < n) {
                var wr = 1f
                var wi = 0f
                for (k in 0 until half) {
                    val even = i + k
                    val odd = even + half
                    val tr = wr * real[odd] - wi * imag[odd]
                    val ti = wr * imag[odd] + wi * real[odd]
                    real[odd] = real[even] - tr
                    imag[odd] = imag[even] - ti
                    real[even] += tr
                    imag[even] += ti
                    val nextWr = wr * wLenR - wi * wLenI
                    wi = wr * wLenI + wi * wLenR
                    wr = nextWr
                }
                i += len
            }
            len = len shl 1
        }
    }
}
