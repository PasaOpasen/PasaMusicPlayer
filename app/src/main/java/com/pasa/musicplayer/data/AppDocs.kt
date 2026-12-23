package com.pasa.musicplayer.data

import android.content.Context

object AppDocs {
    const val REPOSITORY_URL = "https://github.com/PasaOpasen/PasaMusicPlayer"

    fun changelog(context: Context): String = read(context, "CHANGELOG.md")

    fun guide(context: Context): String = read(context, "GUIDE.md")

    private fun read(context: Context, name: String): String =
        runCatching {
            context.assets.open(name).bufferedReader().use { it.readText() }
        }.getOrDefault("")
}
