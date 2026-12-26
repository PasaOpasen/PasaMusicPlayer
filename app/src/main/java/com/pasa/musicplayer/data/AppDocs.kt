package com.pasa.musicplayer.data

import android.content.Context

object AppDocs {
    const val REPOSITORY_URL = "https://github.com/PasaOpasen/PasaMusicPlayer"
    const val LATEST_RELEASE_URL = "https://github.com/PasaOpasen/PasaMusicPlayer/releases/latest"

    fun changelog(context: Context): String = read(context, "CHANGELOG.md")

    fun guide(context: Context): String = read(context, "GUIDE.md")

    fun intro(context: Context): String = read(context, "INTRO.md")

    fun backupReminder(context: Context): String = read(context, "BACKUP_REMINDER.md")

    private fun read(context: Context, name: String): String =
        runCatching {
            context.assets.open(name).bufferedReader().use { it.readText() }
        }.getOrDefault("")
}
