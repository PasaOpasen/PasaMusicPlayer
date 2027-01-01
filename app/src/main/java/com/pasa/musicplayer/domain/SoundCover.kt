package com.pasa.musicplayer.domain

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

data class SoundCoverWindow(
    val startMs: Long,
    val lengthMs: Long,
)

object SoundCoverWindows {
    const val PART_MS = 5_000L
    const val PARTS = 4

    fun of(durationMs: Long): List<SoundCoverWindow> {
        if (durationMs <= 0L) return listOf(SoundCoverWindow(0L, PART_MS))
        if (durationMs <= PART_MS) return listOf(SoundCoverWindow(0L, durationMs))
        if (durationMs <= PART_MS * PARTS) {
            val length = (durationMs / PARTS).coerceAtLeast(1L)
            return (0 until PARTS).map { index ->
                val start = (index * length).coerceAtMost((durationMs - length).coerceAtLeast(0L))
                SoundCoverWindow(start, min(length, durationMs - start))
            }
        }
        val centers = listOf(0.125, 0.375, 0.625, 0.875)
        return centers.map { center ->
            val start = (durationMs * center - PART_MS / 2.0).toLong()
                .coerceIn(0L, durationMs - PART_MS)
            SoundCoverWindow(start, PART_MS)
        }
    }
}

object SoundCoverDecode {
    const val MAX_PREROLL_MS = 1_000L

    fun tooEarly(sampleTimeUs: Long, windowStartMs: Long): Boolean {
        if (sampleTimeUs < 0L) return false
        val minTimeUs = (windowStartMs - MAX_PREROLL_MS).coerceAtLeast(0L) * 1_000L
        return sampleTimeUs < minTimeUs
    }

    fun prerollStartMs(windowStartMs: Long): Long =
        (windowStartMs - MAX_PREROLL_MS).coerceAtLeast(0L)
}

data class SoundFeatures(
    val loudness: Float,
    val brightness: Float,
    val bass: Float,
    val density: Float,
    val dynamics: Float,
    val flatness: Float = 0.40f,
    val high: Float = 0.30f,
    val lowMid: Float = 0.20f,
    val mid: Float = 0.30f,
    val tempo: Float = 0.50f,
    val onset: Float = 0.15f,
    val bands: List<Float> = emptyList(),
) {
    fun packed(): String {
        val values = listOf(
            loudness, brightness, bass, density, dynamics,
            flatness, high, lowMid, mid, tempo, onset,
        ) + bands
        return "v2," + values.joinToString(",") { value ->
            String.format(java.util.Locale.US, "%.4f", value)
        }
    }

    companion object {
        fun parse(raw: String): SoundFeatures? {
            if (!raw.startsWith("v2,")) return null
            val parts = raw.removePrefix("v2,").split(',')
            if (parts.size != 19) return null
            val values = parts.map { it.toFloatOrNull() ?: return null }
            return SoundFeatures(
                loudness = values[0].coerceIn(0f, 1f),
                brightness = values[1].coerceIn(0f, 1f),
                bass = values[2].coerceIn(0f, 1f),
                density = values[3].coerceIn(0f, 1f),
                dynamics = values[4].coerceIn(0f, 1f),
                flatness = values[5].coerceIn(0f, 1f),
                high = values[6].coerceIn(0f, 1f),
                lowMid = values[7].coerceIn(0f, 1f),
                mid = values[8].coerceIn(0f, 1f),
                tempo = values[9].coerceIn(0f, 1f),
                onset = values[10].coerceIn(0f, 1f),
                bands = values.drop(11).map { it.coerceIn(0f, 1f) },
            )
        }

        fun average(parts: List<SoundFeatures>): SoundFeatures? {
            if (parts.isEmpty()) return null
            fun mean(selector: (SoundFeatures) -> Float) = parts.map(selector).average().toFloat()
            val bandCount = parts.minOf { it.bands.size }
            val bands = if (bandCount == 0) {
                emptyList()
            } else {
                (0 until bandCount).map { index -> parts.map { it.bands[index] }.average().toFloat() }
            }
            return SoundFeatures(
                loudness = mean { it.loudness },
                brightness = mean { it.brightness },
                bass = mean { it.bass },
                density = mean { it.density },
                dynamics = mean { it.dynamics },
                flatness = mean { it.flatness },
                high = mean { it.high },
                lowMid = mean { it.lowMid },
                mid = mean { it.mid },
                tempo = mean { it.tempo },
                onset = mean { it.onset },
                bands = bands,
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
            var flatSum = 0.0
            var highSum = 0.0
            var lowMidSum = 0.0
            var midSum = 0.0
            val bandSum = DoubleArray(BAND_EDGES.size - 1)
            val flux = ArrayList<Float>()
            var previousMag: FloatArray? = null
            val nyquist = sampleRate / 2f
            while (offset + window <= samples.size) {
                val slice = samples.copyOfRange(offset, offset + window)
                val rms = rms(slice)
                rmsSum += rms
                rmsSq += rms * rms
                val mag = SimpleFft.magnitudes(slice)
                centroidSum += spectralCentroid(mag, sampleRate) / nyquist
                bassSum += bandRatio(mag, sampleRate, 0f, 250f)
                highSum += bandRatio(mag, sampleRate, 3000f, nyquist)
                lowMidSum += bandRatio(mag, sampleRate, 250f, 1000f)
                midSum += bandRatio(mag, sampleRate, 1000f, 3000f)
                flatSum += spectralFlatness(mag)
                for (i in bandSum.indices) {
                    bandSum[i] += bandRatio(mag, sampleRate, BAND_EDGES[i], BAND_EDGES[i + 1]).toDouble()
                }
                zcrSum += zeroCrossingRate(slice)
                previousMag?.let { prev ->
                    var step = 0f
                    for (i in mag.indices) {
                        val delta = mag[i] - prev[i]
                        if (delta > 0f) step += delta
                    }
                    flux += step
                    fluxSum += step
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
            return SoundFeatures(
                loudness = loudness,
                brightness = brightness,
                bass = bass,
                density = density,
                dynamics = dynamics,
                flatness = (flatSum / windows).toFloat().coerceIn(0f, 1f),
                high = (highSum / windows).toFloat().coerceIn(0f, 1f),
                lowMid = (lowMidSum / windows).toFloat().coerceIn(0f, 1f),
                mid = (midSum / windows).toFloat().coerceIn(0f, 1f),
                tempo = tempoOf(flux, sampleRate, hop),
                onset = onsetOf(flux),
                bands = bandSum.map { (it / windows).toFloat().coerceIn(0f, 1f) },
            )
        }

        private val BAND_EDGES = floatArrayOf(0f, 120f, 250f, 500f, 1000f, 2000f, 4000f, 6000f, 8000f)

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

        private fun spectralFlatness(mag: FloatArray): Float {
            var logSum = 0.0
            var sum = 0.0
            var count = 0
            for (i in 1 until mag.size) {
                val value = mag[i].toDouble().coerceAtLeast(1e-12)
                logSum += ln(value)
                sum += value
                count += 1
            }
            if (count == 0 || sum <= 1e-9) return 0f
            return (kotlin.math.exp(logSum / count) / (sum / count)).toFloat().coerceIn(0f, 1f)
        }

        private fun bandRatio(mag: FloatArray, sampleRate: Int, fromHz: Float, toHz: Float): Float {
            val binHz = sampleRate.toFloat() / (mag.size * 2)
            var band = 0.0
            var total = 0.0
            for (i in 1 until mag.size) {
                val value = mag[i].toDouble()
                total += value
                val hz = i * binHz
                if (hz >= fromHz && hz < toHz) band += value
            }
            if (total <= 1e-9) return 0f
            return (band / total).toFloat()
        }

        private fun onsetOf(flux: List<Float>): Float {
            if (flux.size < 4) return 0f
            val mean = flux.average()
            val variance = flux.map { (it - mean) * (it - mean) }.average()
            val threshold = mean + sqrt(variance)
            return flux.count { it > threshold }.toFloat() / flux.size
        }

        private fun tempoOf(flux: List<Float>, sampleRate: Int, hop: Int): Float {
            if (flux.size < 16) return 0.5f
            val mean = flux.average().toFloat()
            val env = FloatArray(flux.size) { flux[it] - mean }
            val hopsPerSec = sampleRate.toFloat() / hop
            val minLag = max(1, (hopsPerSec * 60f / 200f).toInt())
            val maxLag = min(env.size - 1, (hopsPerSec * 60f / 60f).toInt())
            if (maxLag <= minLag) return 0.5f
            var bestLag = minLag
            var best = Float.NEGATIVE_INFINITY
            for (lag in minLag..maxLag) {
                var sum = 0f
                for (i in 0 until env.size - lag) sum += env[i] * env[i + lag]
                if (sum > best) {
                    best = sum
                    bestLag = lag
                }
            }
            val bpm = 60f * hopsPerSec / bestLag
            return ((bpm - 60f) / 140f).coerceIn(0f, 1f)
        }
    }
}

enum class SoundCoverFamily { ORGANIC, GEOMETRY, SHARDS, WAVES, CROSSES, BLOCKS, TRIANGLES, SPIRALS }

data class SoundCoverLook(
    val background: Int,
    val ink: Int,
    val accent: Int,
    val highlight: Int,
    val lineCount: Int,
    val blobCount: Int,
    val curved: Boolean,
    val stroke: Float,
    val family: SoundCoverFamily,
) {
    companion object {
        fun from(features: SoundFeatures): SoundCoverLook {
            val family = familyOf(features)
            val hue = hueOf(features)
            val bgLight = when (family) {
                SoundCoverFamily.SHARDS -> 0.03f + (1f - features.loudness) * 0.04f
                SoundCoverFamily.WAVES -> 0.08f + (1f - features.loudness) * 0.06f
                SoundCoverFamily.CROSSES, SoundCoverFamily.TRIANGLES, SoundCoverFamily.SPIRALS ->
                    0.06f + (1f - features.loudness) * 0.06f
                else -> 0.34f - features.loudness * 0.12f
            }
            val inkLight = when (family) {
                SoundCoverFamily.SHARDS -> 0.62f
                SoundCoverFamily.WAVES -> 0.72f
                SoundCoverFamily.CROSSES, SoundCoverFamily.TRIANGLES, SoundCoverFamily.SPIRALS -> 0.70f
                else -> 0.62f + features.high * 0.10f
            }
            return SoundCoverLook(
                background = hsl(
                    hue,
                    when (family) {
                        SoundCoverFamily.SHARDS -> 0.48f + features.flatness * 0.16f
                        SoundCoverFamily.WAVES -> 0.72f
                        SoundCoverFamily.CROSSES, SoundCoverFamily.TRIANGLES, SoundCoverFamily.SPIRALS ->
                            0.64f + features.density * 0.12f
                        else -> 0.42f + features.lowMid * 0.16f
                    },
                    bgLight,
                ),
                ink = hsl(hue, 0.58f + features.density * 0.20f, inkLight),
                accent = hsl(coolHue((hue + 18f + features.lowMid * 16f) % 360f), 0.68f + features.dynamics * 0.16f, if (bgLight > 0.5f) 0.42f else 0.62f),
                highlight = hsl(coolHue((hue + 156f + features.high * 18f) % 360f), 0.62f, if (bgLight > 0.5f) 0.46f else 0.66f),
                lineCount = (5 + features.onset * 18f + features.tempo * 8f).toInt().coerceIn(5, 24),
                blobCount = (1 + features.lowMid * 5f).toInt().coerceIn(1, 5),
                curved = features.flatness < 0.48f && features.density < 0.62f,
                stroke = 1.4f + features.loudness * 3.2f + features.bass * 1.4f,
                family = family,
            )
        }

        fun familyOf(features: SoundFeatures): SoundCoverFamily {
            val flat = stretch(features.flatness, 0.18f, 0.62f)
            val high = stretch(features.high, 0.12f, 0.42f)
            val lowMid = stretch(features.lowMid, 0.14f, 0.40f)
            val loud = stretch(features.loudness, 0.38f, 0.78f)
            val dyn = stretch(features.dynamics, 0.25f, 0.78f)
            val tempo = features.tempo.coerceIn(0f, 1f)
            val mid = stretch(features.mid, 0.22f, 0.36f)
            val bright = stretch(features.brightness, 0.16f, 0.36f)
            val harsh = features.flatness >= 0.58f && features.density >= 0.88f
            if (!harsh && bright >= 0.68f) return SoundCoverFamily.WAVES
            val shards = 0.46f * flat + 0.32f * high + 0.22f * loud
            val organic = 0.42f * (1f - flat) + 0.32f * lowMid + 0.26f * (1f - loud)
            val waves = 0.34f * high + 0.24f * dyn + 0.22f * tempo + 0.20f * bright
            val geometry = 0.40f * lowMid + 0.30f * mid + 0.30f * (1f - high)
            val base = listOf(
                SoundCoverFamily.SHARDS to shards,
                SoundCoverFamily.ORGANIC to organic,
                SoundCoverFamily.WAVES to waves,
                SoundCoverFamily.GEOMETRY to geometry,
            ).maxBy { it.second }.first
            if (base == SoundCoverFamily.WAVES) {
                if (bright < 0.68f && features.dynamics >= 0.62f && features.flatness < 0.50f) {
                    return SoundCoverFamily.SPIRALS
                }
                return base
            }
            if (base == SoundCoverFamily.ORGANIC) return base
            val denseLoud = features.density >= 0.78f && features.loudness >= 0.56f && features.flatness >= 0.48f
            if (denseLoud) return SoundCoverFamily.SHARDS
            val bass = stretch(features.bass, 0.10f, 0.32f)
            val onset = stretch(features.onset, 0.08f, 0.18f)
            val crosses = 0.46f * tempo + 0.24f * onset + 0.30f * dyn
            val blocks = 0.50f * bass + 0.28f * lowMid + 0.22f * (1f - high)
            val triangles = 0.40f * mid + 0.30f * dyn + 0.30f * high
            val spirals = 0.38f * dyn + 0.32f * mid + 0.30f * (1f - flat)
            val shape = listOf(
                SoundCoverFamily.GEOMETRY to geometry,
                SoundCoverFamily.CROSSES to crosses,
                SoundCoverFamily.BLOCKS to blocks,
                SoundCoverFamily.TRIANGLES to triangles,
                SoundCoverFamily.SPIRALS to spirals,
            ).maxBy { it.second }.first
            if (shape == SoundCoverFamily.TRIANGLES && features.dynamics >= 0.78f && features.mid < 0.34f) {
                return SoundCoverFamily.SPIRALS
            }
            return shape
        }

        fun hueOf(features: SoundFeatures): Float {
            val raw = if (features.bands.size >= 8) {
                val logs = FloatArray(8) { index -> ln(features.bands[index].coerceAtLeast(1e-4f).toDouble()).toFloat() }
                val mean = logs.average().toFloat()
                var axis1 = 0f
                var axis2 = 0f
                for (index in 0 until 8) {
                    val shape = logs[index] - mean
                    axis1 += shape * HUE_AXIS_1[index]
                    axis2 += shape * HUE_AXIS_2[index]
                }
                var hue = Math.toDegrees(atan2(axis2.toDouble(), axis1.toDouble())).toFloat()
                if (hue < 0f) hue += 360f
                val cool = stretch(features.high + features.brightness * 0.4f - features.bass, -0.10f, 0.28f)
                (hue + cool * 28f) % 360f
            } else {
                (208f + features.high * 48f + features.flatness * 28f + features.bass * 16f) % 360f
            }
            return coolHue(raw)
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

        private val HUE_AXIS_1 = floatArrayOf(-0.0496f, 0.3024f, 0.4544f, 0.3479f, 0.1847f, -0.2693f, -0.5075f, -0.4630f)
        private val HUE_AXIS_2 = floatArrayOf(0.4465f, 0.5543f, 0.1210f, -0.4600f, -0.5008f, -0.1231f, -0.0317f, -0.0062f)

        private fun stretch(value: Float, low: Float, high: Float): Float =
            ((value - low) / (high - low)).coerceIn(0f, 1f)

        private fun coolHue(hue: Float): Float {
            val wrapped = ((hue % 360f) + 360f) % 360f
            val mapped = if (wrapped in 24f..168f) {
                196f + (wrapped - 24f) * (68f / 144f)
            } else {
                wrapped
            }
            return quantize(mapped, 12f)
        }

        private fun quantize(hue: Float, step: Float): Float {
            val wrapped = ((hue % 360f) + 360f) % 360f
            return ((wrapped / step).toInt() * step) % 360f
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
