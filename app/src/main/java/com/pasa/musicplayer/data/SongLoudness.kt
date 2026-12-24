package com.pasa.musicplayer.data

import android.content.Context
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.net.Uri
import com.pasa.musicplayer.domain.LoudnessGain
import java.nio.ByteBuffer
import java.nio.ByteOrder

object SongLoudness {
    fun multiplier(context: Context, uri: String, fingerprint: String): Float {
        if (fingerprint.isBlank()) return 1f
        val prefs = cache(context)
        if (prefs.contains(fingerprint)) return prefs.getFloat(fingerprint, 1f)
        val rms = runCatching { rms(context, Uri.parse(uri)) }.getOrDefault(0f)
        val gain = LoudnessGain.multiplier(rms)
        if (rms > 0f) cache(context).edit().putFloat(fingerprint, gain).apply()
        return gain
    }

    private fun cache(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun rms(context: Context, uri: Uri): Float {
        val extractor = MediaExtractor()
        extractor.setDataSource(context, uri, null)
        val track = (0 until extractor.trackCount).firstOrNull { index ->
            extractor.getTrackFormat(index).getString(MediaFormat.KEY_MIME)?.startsWith("audio/") == true
        } ?: return 0f
        extractor.selectTrack(track)
        val format = extractor.getTrackFormat(track)
        val mime = format.getString(MediaFormat.KEY_MIME) ?: return 0f
        val codec = MediaCodec.createDecoderByType(mime)
        return try {
            codec.configure(format, null, null, 0)
            codec.start()
            decodeRms(extractor, codec)
        } finally {
            runCatching { codec.stop() }
            codec.release()
            extractor.release()
        }
    }

    private fun decodeRms(extractor: MediaExtractor, codec: MediaCodec): Float {
        val info = MediaCodec.BufferInfo()
        var inputDone = false
        var samples = 0
        var energy = 0.0
        val limit = 48_000 * 3
        while (samples < limit) {
            if (!inputDone) {
                val index = codec.dequeueInputBuffer(5_000)
                if (index >= 0) {
                    val buffer = codec.getInputBuffer(index) ?: ByteBuffer.allocate(0)
                    val size = extractor.readSampleData(buffer, 0)
                    if (size < 0) {
                        codec.queueInputBuffer(index, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                        inputDone = true
                    } else {
                        codec.queueInputBuffer(index, 0, size, extractor.sampleTime, 0)
                        extractor.advance()
                    }
                }
            }
            val output = codec.dequeueOutputBuffer(info, 5_000)
            if (output >= 0) {
                val buffer = codec.getOutputBuffer(output)
                if (buffer != null && info.size > 0) {
                    buffer.order(ByteOrder.LITTLE_ENDIAN)
                    buffer.position(info.offset)
                    buffer.limit(info.offset + info.size)
                    while (buffer.remaining() >= 2 && samples < limit) {
                        val sample = buffer.short / 32768f
                        energy += sample * sample
                        samples += 1
                    }
                }
                codec.releaseOutputBuffer(output, false)
                if (info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) break
            } else if (inputDone && output == MediaCodec.INFO_TRY_AGAIN_LATER) {
                break
            }
        }
        if (samples == 0) return 0f
        return kotlin.math.sqrt(energy / samples).toFloat()
    }

    private const val PREFS = "pasa_loudness"
}
