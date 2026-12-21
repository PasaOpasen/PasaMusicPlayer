package com.pasa.musicplayer.domain

import java.io.InputStream
import java.security.MessageDigest

object SongFingerprint {
    const val SAMPLE_SIZE = 64 * 1024

    fun fromStream(input: InputStream, size: Long): String {
        val head = readAtMost(input, SAMPLE_SIZE)
        val tail = if (size > SAMPLE_SIZE) {
            val skip = (size - SAMPLE_SIZE - head.size).coerceAtLeast(0L)
            skipFully(input, skip)
            readAtMost(input, SAMPLE_SIZE)
        } else {
            ByteArray(0)
        }
        return fromSamples(size, head, tail)
    }

    fun fromSamples(size: Long, head: ByteArray, tail: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update(size.toString().toByteArray())
        digest.update(0)
        digest.update(head)
        digest.update(0)
        digest.update(tail)
        return digest.digest().joinToString("") { byte -> "%02x".format(byte) }
    }

    fun stableId(fingerprint: String): Long {
        val hex = fingerprint.filter { it.isDigit() || it.lowercaseChar() in 'a'..'f' }
        val slice = hex.padEnd(16, '0').take(16)
        return slice.toULong(16).toLong() and Long.MAX_VALUE
    }

    private fun readAtMost(input: InputStream, limit: Int): ByteArray {
        val buffer = ByteArray(limit)
        var offset = 0
        while (offset < limit) {
            val read = input.read(buffer, offset, limit - offset)
            if (read <= 0) break
            offset += read
        }
        return if (offset == limit) buffer else buffer.copyOf(offset)
    }

    private fun skipFully(input: InputStream, count: Long) {
        var remaining = count
        val buffer = ByteArray(8 * 1024)
        while (remaining > 0) {
            val skipped = input.skip(remaining)
            if (skipped > 0) {
                remaining -= skipped
                continue
            }
            val read = input.read(buffer, 0, minOf(buffer.size.toLong(), remaining).toInt())
            if (read <= 0) break
            remaining -= read
        }
    }
}
