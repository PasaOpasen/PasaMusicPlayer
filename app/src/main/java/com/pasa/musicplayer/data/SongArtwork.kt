package com.pasa.musicplayer.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import com.pasa.musicplayer.domain.Song

object SongArtwork {
    fun load(context: Context, song: Song): Bitmap? {
        val bytes = bytes(context, song) ?: return null
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    }

    fun bytes(context: Context, song: Song): ByteArray? {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, Uri.parse(song.uri))
            retriever.embeddedPicture?.takeIf { it.isNotEmpty() }
        } catch (_: Exception) {
            null
        } finally {
            runCatching { retriever.release() }
        }
    }

    fun placeholderBytes(): ByteArray = PLACEHOLDER_PNG

    // Opaque 8×8 PNG. A song without a picture must still publish artwork,
    // otherwise the lock screen keeps the previous song's bitmap.
    private val PLACEHOLDER_PNG = byteArrayOf(
        0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A,
        0x00, 0x00, 0x00, 0x0D, 0x49, 0x48, 0x44, 0x52,
        0x00, 0x00, 0x00, 0x08, 0x00, 0x00, 0x00, 0x08,
        0x08, 0x02, 0x00, 0x00, 0x00, 0x4B, 0x6D, 0x29, 0xDC.toByte(),
        0x00, 0x00, 0x00, 0x0F, 0x49, 0x44, 0x41, 0x54,
        0x78, 0x9C.toByte(), 0x63, 0xD0.toByte(), 0xC2.toByte(), 0x01, 0x18, 0x86.toByte(),
        0x96.toByte(), 0x04, 0x00, 0x4F, 0x7C, 0x1F, 0x81.toByte(), 0x9D.toByte(),
        0x31, 0x15, 0x80.toByte(),
        0x00, 0x00, 0x00, 0x00, 0x49, 0x45, 0x4E, 0x44,
        0xAE.toByte(), 0x42, 0x60, 0x82.toByte(),
    )
}
