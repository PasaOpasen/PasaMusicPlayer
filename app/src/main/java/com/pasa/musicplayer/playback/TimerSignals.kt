package com.pasa.musicplayer.playback

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.pasa.musicplayer.domain.TimerSignal
import kotlin.math.PI
import kotlin.math.sin

object TimerSignals {
    const val SAMPLE_RATE = 22_050

    fun samples(signal: TimerSignal, amplitude: Double = AMPLITUDE): ShortArray {
        if (signal == TimerSignal.NONE) return ShortArray(0)
        val notes = when (signal) {
            TimerSignal.NONE -> emptyList()
            TimerSignal.SOFT -> listOf(Note(523.25, 780))
            TimerSignal.DOUBLE -> listOf(Note(523.25, 320), Note(0.0, 90), Note(659.25, 380))
            TimerSignal.RISING -> listOf(Note(440.0, 260), Note(523.25, 260), Note(659.25, 340))
            TimerSignal.FALLING -> listOf(Note(659.25, 260), Note(523.25, 260), Note(440.0, 340))
            TimerSignal.BELL -> listOf(Note(659.25, 900, overtone = 0.18, decay = true))
            TimerSignal.DROP -> listOf(Note(783.99, 180), Note(0.0, 70), Note(523.25, 420))
            TimerSignal.PULSE -> listOf(Note(493.88, 220), Note(0.0, 140), Note(493.88, 280))
            TimerSignal.LULLABY -> listOf(Note(392.0, 280), Note(440.0, 280), Note(349.23, 420))
        }
        val out = ArrayList<Short>()
        notes.forEach { note -> append(out, note, amplitude) }
        return out.toShortArray()
    }

    fun play(signal: TimerSignal, amplitude: Double = AMPLITUDE) {
        val data = samples(signal, amplitude)
        if (data.isEmpty()) return
        Thread {
            val track = runCatching {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ALARM)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build(),
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build(),
                    )
                    .setBufferSizeInBytes(data.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
            }.getOrNull() ?: return@Thread
            try {
                track.write(data, 0, data.size)
                track.play()
                Thread.sleep(data.size * 1000L / SAMPLE_RATE + 40L)
            } catch (_: Exception) {
            } finally {
                track.release()
            }
        }.start()
    }

    private fun append(out: MutableList<Short>, note: Note, amplitude: Double) {
        val count = (SAMPLE_RATE * note.durationMs / 1000).coerceAtLeast(1)
        if (note.frequency <= 0.0) {
            repeat(count) { out += 0 }
            return
        }
        val attack = (SAMPLE_RATE * 0.03).toInt().coerceAtLeast(1)
        val release = (SAMPLE_RATE * 0.16).toInt().coerceAtLeast(1)
        for (i in 0 until count) {
            val fade = when {
                i < attack -> i.toDouble() / attack
                i > count - release -> (count - i).toDouble() / release
                else -> 1.0
            }
            val decay = if (note.decay) 1.0 - (i.toDouble() / count) * 0.72 else 1.0
            val time = i.toDouble() / SAMPLE_RATE
            val wave = sin(2.0 * PI * note.frequency * time) +
                note.overtone * sin(4.0 * PI * note.frequency * time)
            val sample = (wave * fade * decay * amplitude * Short.MAX_VALUE).toInt()
            out += sample.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
    }

    private data class Note(
        val frequency: Double,
        val durationMs: Int,
        val overtone: Double = 0.0,
        val decay: Boolean = false,
    )

    private const val AMPLITUDE = 0.22
}
