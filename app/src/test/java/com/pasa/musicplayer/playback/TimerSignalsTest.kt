package com.pasa.musicplayer.playback

import com.pasa.musicplayer.domain.TimerSignal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class TimerSignalsTest {
    @Test
    fun silenceHasNoSamples() {
        assertEquals(0, TimerSignals.samples(TimerSignal.NONE).size)
    }

    @Test
    fun everySignalIsSoftAndStartsAndEndsQuietly() {
        TimerSignal.entries.filter { it != TimerSignal.NONE }.forEach { signal ->
            val samples = TimerSignals.samples(signal)
            assertTrue(signal.title, samples.size > TimerSignals.SAMPLE_RATE / 5)
            val peak = samples.maxOf { abs(it.toInt()) }
            assertTrue(signal.title, peak in 1_000..12_000)
            assertTrue(signal.title, abs(samples.first().toInt()) < 400)
            assertTrue(signal.title, abs(samples.last().toInt()) < 400)
        }
    }
}
