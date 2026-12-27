package com.pasa.musicplayer.data

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.net.Uri
import com.pasa.musicplayer.domain.Song
import com.pasa.musicplayer.domain.SoundCoverWindow
import com.pasa.musicplayer.domain.SoundCoverWindows
import com.pasa.musicplayer.domain.SoundFeatures
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.min
import kotlin.random.Random

object SongSoundCover {
    private const val TARGET_RATE = 16_000
    private const val PREFS = "pasa_sound_cover"

    fun bitmap(context: Context, song: Song, random: Random = Random.Default): Bitmap? {
        val features = features(context, song) ?: return null
        return SoundCoverRenderer.render(features, random)
    }

    fun bytes(bitmap: Bitmap): ByteArray {
        val out = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 88, out)
        return out.toByteArray()
    }

    fun features(context: Context, song: Song): SoundFeatures? {
        val key = song.fingerprint
        if (key.isNotBlank()) {
            cache(context).getString(key, null)?.let(SoundFeatures::parse)?.let { return it }
        }
        val features = decodeFeatures(context, Uri.parse(song.uri), song.durationMs) ?: return null
        if (key.isNotBlank()) {
            cache(context).edit().putString(key, features.packed()).apply()
        }
        return features
    }

    private fun cache(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun decodeFeatures(
        context: Context,
        uri: Uri,
        durationMs: Long,
    ): SoundFeatures? {
        val windows = SoundCoverWindows.of(durationMs)
        val extractor = MediaExtractor()
        return try {
            extractor.setDataSource(context, uri, null)
            val track = (0 until extractor.trackCount).firstOrNull { index ->
                extractor.getTrackFormat(index).getString(MediaFormat.KEY_MIME)?.startsWith("audio/") == true
            } ?: return null
            extractor.selectTrack(track)
            val format = extractor.getTrackFormat(track)
            val mime = format.getString(MediaFormat.KEY_MIME) ?: return null
            val codec = MediaCodec.createDecoderByType(mime)
            try {
                codec.configure(format, null, null, 0)
                codec.start()
                val parts = windows.mapNotNull { window ->
                    extractor.seekTo(window.startMs * 1000L, MediaExtractor.SEEK_TO_PREVIOUS_SYNC)
                    codec.flush()
                    val decoded = decodeWindow(extractor, codec, window) ?: return@mapNotNull null
                    SoundFeatures.fromMono(decoded.first, decoded.second)
                }
                SoundFeatures.average(parts)
            } finally {
                runCatching { codec.stop() }
                codec.release()
            }
        } catch (_: Exception) {
            null
        } finally {
            extractor.release()
        }
    }

    private fun decodeWindow(
        extractor: MediaExtractor,
        codec: MediaCodec,
        window: SoundCoverWindow,
    ): Pair<FloatArray, Int>? {
        val info = MediaCodec.BufferInfo()
        var inputDone = false
        var sampleRate = 44_100
        var channels = 1
        var pcmEncoding = android.media.AudioFormat.ENCODING_PCM_16BIT
        val mono = ArrayList<Float>(TARGET_RATE * 8)
        val startUs = window.startMs * 1000L
        val endUs = (window.startMs + window.lengthMs) * 1000L
        var reachedEnd = false
        while (!reachedEnd) {
            if (!inputDone) {
                val index = codec.dequeueInputBuffer(5_000)
                if (index >= 0) {
                    val buffer = codec.getInputBuffer(index) ?: ByteBuffer.allocate(0)
                    val size = extractor.readSampleData(buffer, 0)
                    val timeUs = extractor.sampleTime
                    if (size < 0 || timeUs > endUs) {
                        codec.queueInputBuffer(index, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                        inputDone = true
                    } else {
                        codec.queueInputBuffer(index, 0, size, timeUs, 0)
                        extractor.advance()
                    }
                }
            }
            val output = codec.dequeueOutputBuffer(info, 5_000)
            when {
                output == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                    val out = codec.outputFormat
                    sampleRate = out.getInteger(MediaFormat.KEY_SAMPLE_RATE).coerceAtLeast(8_000)
                    channels = out.getInteger(MediaFormat.KEY_CHANNEL_COUNT).coerceAtLeast(1)
                    pcmEncoding = if (out.containsKey(MediaFormat.KEY_PCM_ENCODING)) {
                        out.getInteger(MediaFormat.KEY_PCM_ENCODING)
                    } else {
                        android.media.AudioFormat.ENCODING_PCM_16BIT
                    }
                }
                output >= 0 -> {
                    val buffer = codec.getOutputBuffer(output)
                    if (buffer != null && info.size > 0 && info.presentationTimeUs + 20_000 >= startUs) {
                        appendMono(buffer, info, channels, pcmEncoding, mono)
                    }
                    codec.releaseOutputBuffer(output, false)
                    if (info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) {
                        reachedEnd = true
                    }
                    if (info.presentationTimeUs >= endUs) {
                        reachedEnd = true
                    }
                }
                inputDone && output == MediaCodec.INFO_TRY_AGAIN_LATER -> reachedEnd = true
            }
        }
        if (mono.size < 256) return null
        return resample(mono, sampleRate, TARGET_RATE) to TARGET_RATE
    }

    private fun appendMono(
        buffer: ByteBuffer,
        info: MediaCodec.BufferInfo,
        channels: Int,
        pcmEncoding: Int,
        mono: MutableList<Float>,
    ) {
        buffer.order(ByteOrder.LITTLE_ENDIAN)
        buffer.position(info.offset)
        buffer.limit(info.offset + info.size)
        if (pcmEncoding == android.media.AudioFormat.ENCODING_PCM_FLOAT) {
            while (buffer.remaining() >= 4 * channels) {
                var sum = 0f
                repeat(channels) { sum += buffer.float }
                mono += (sum / channels).coerceIn(-1f, 1f)
            }
        } else {
            while (buffer.remaining() >= 2 * channels) {
                var sum = 0f
                repeat(channels) { sum += buffer.short / 32768f }
                mono += (sum / channels).coerceIn(-1f, 1f)
            }
        }
    }

    private fun resample(source: List<Float>, sourceRate: Int, targetRate: Int): FloatArray {
        if (sourceRate == targetRate) return source.toFloatArray()
        val outSize = min(
            (source.size.toLong() * targetRate / sourceRate).toInt().coerceAtLeast(1),
            targetRate * 12,
        )
        val out = FloatArray(outSize)
        val step = sourceRate.toDouble() / targetRate
        for (i in 0 until outSize) {
            val pos = i * step
            val left = pos.toInt().coerceIn(0, source.lastIndex)
            val right = (left + 1).coerceAtMost(source.lastIndex)
            val frac = (pos - left).toFloat()
            out[i] = source[left] * (1f - frac) + source[right] * frac
        }
        return out
    }
}
