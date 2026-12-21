package com.pasa.musicplayer.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import java.io.ByteArrayInputStream

class SongFingerprintTest {
    @Test
    fun sameContentProducesSameFingerprintAndId() {
        val bytes = ByteArray(80_000) { index -> (index % 251).toByte() }
        val first = SongFingerprint.fromStream(ByteArrayInputStream(bytes), bytes.size.toLong())
        val second = SongFingerprint.fromStream(ByteArrayInputStream(bytes), bytes.size.toLong())
        assertEquals(first, second)
        assertEquals(SongFingerprint.stableId(first), SongFingerprint.stableId(second))
    }

    @Test
    fun differentContentProducesDifferentFingerprint() {
        val left = SongFingerprint.fromSamples(10, byteArrayOf(1, 2, 3), byteArrayOf())
        val right = SongFingerprint.fromSamples(10, byteArrayOf(1, 2, 4), byteArrayOf())
        assertNotEquals(left, right)
    }
}
