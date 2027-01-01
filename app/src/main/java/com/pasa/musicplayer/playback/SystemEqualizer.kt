package com.pasa.musicplayer.playback

import android.content.Context
import android.content.Intent
import android.media.audiofx.AudioEffect

object SystemEqualizer {
    fun intent(packageName: String, audioSessionId: Int): Intent =
        Intent(AudioEffect.ACTION_DISPLAY_AUDIO_EFFECT_CONTROL_PANEL).apply {
            putExtra(AudioEffect.EXTRA_PACKAGE_NAME, packageName)
            putExtra(AudioEffect.EXTRA_AUDIO_SESSION, audioSessionId.coerceAtLeast(0))
            putExtra(AudioEffect.EXTRA_CONTENT_TYPE, AudioEffect.CONTENT_TYPE_MUSIC)
        }

    fun open(context: Context, audioSessionId: Int): Boolean {
        val panel = intent(context.packageName, audioSessionId).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (panel.resolveActivity(context.packageManager) == null) return false
        return runCatching { context.startActivity(panel) }.isSuccess
    }
}
