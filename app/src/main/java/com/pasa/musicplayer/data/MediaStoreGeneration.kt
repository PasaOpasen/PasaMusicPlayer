package com.pasa.musicplayer.data

import android.content.Context
import android.os.Build
import android.provider.MediaStore

object MediaStoreGeneration {
    fun read(context: Context): String {
        if (Build.VERSION.SDK_INT >= 29) {
            val version = runCatching {
                MediaStore.getVersion(context, MediaStore.VOLUME_EXTERNAL)
            }.getOrNull()
            if (!version.isNullOrBlank()) return version
        }
        return fallback(context)
    }

    private fun fallback(context: Context): String {
        val uri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        return runCatching {
            context.contentResolver.query(
                uri,
                arrayOf(MediaStore.Audio.Media.DATE_MODIFIED),
                null,
                null,
                null,
            )?.use { cursor ->
                var count = 0
                var maxModified = 0L
                val modified = cursor.getColumnIndex(MediaStore.Audio.Media.DATE_MODIFIED)
                while (cursor.moveToNext()) {
                    count += 1
                    if (modified >= 0) maxModified = maxOf(maxModified, cursor.getLong(modified))
                }
                "$count:$maxModified"
            }.orEmpty()
        }.getOrDefault("")
    }
}
