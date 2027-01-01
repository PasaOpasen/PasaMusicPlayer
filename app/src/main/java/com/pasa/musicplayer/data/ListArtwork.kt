package com.pasa.musicplayer.data

import android.content.Context
import android.graphics.Bitmap
import android.util.LruCache
import com.pasa.musicplayer.domain.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext

object ListArtwork {
    private val cache = LruCache<String, Bitmap>(256)
    private val missing = mutableSetOf<String>()
    private val loads = Semaphore(3)

    fun cached(song: Song): Bitmap? = synchronized(this) { cache.get(key(song)) }

    suspend fun load(context: Context, song: Song, maxPx: Int): Bitmap? = loads.withPermit {
        withContext(Dispatchers.IO) {
            val key = key(song)
            synchronized(this@ListArtwork) {
                cache.get(key)?.let { return@withContext it }
                if (key in missing) return@withContext null
            }
            val raw = SongArtwork.load(context, song)
            if (raw == null) {
                synchronized(this@ListArtwork) { missing.add(key) }
                return@withContext null
            }
            val scaled = scale(raw, maxPx.coerceAtLeast(48))
            synchronized(this@ListArtwork) { cache.put(key, scaled) }
            scaled
        }
    }

    private fun key(song: Song): String =
        song.fingerprint.ifBlank { song.id.toString() }

    private fun scale(bitmap: Bitmap, maxPx: Int): Bitmap {
        val longest = maxOf(bitmap.width, bitmap.height).coerceAtLeast(1)
        if (longest <= maxPx) return bitmap
        val scale = maxPx.toFloat() / longest.toFloat()
        val width = (bitmap.width * scale).toInt().coerceAtLeast(1)
        val height = (bitmap.height * scale).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, width, height, true)
    }
}
