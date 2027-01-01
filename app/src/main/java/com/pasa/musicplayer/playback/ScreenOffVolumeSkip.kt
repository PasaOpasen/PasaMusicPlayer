package com.pasa.musicplayer.playback

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.os.PowerManager
import androidx.core.content.ContextCompat
import com.pasa.musicplayer.data.AppSettings
import com.pasa.musicplayer.domain.VolumeKeySkip

class ScreenOffVolumeSkip(
    private val context: Context,
    private val settings: () -> AppSettings,
    private val onChanged: () -> Unit,
    private val onSkip: (Int) -> Unit,
) {
    var screenOff: Boolean = false
        private set

    private val audio = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private var watchingVolume = false
    private var heldVolume = 0
    private var originalVolume = 0
    private var restoring = false

    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                Intent.ACTION_SCREEN_OFF -> screenOff = true
                Intent.ACTION_SCREEN_ON -> screenOff = false
            }
            if (settings().volumeKeysSkipWhenScreenOff) onChanged()
        }
    }

    private val volumeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action != VOLUME_CHANGED_ACTION) return
            if (intent.getIntExtra(EXTRA_VOLUME_STREAM_TYPE, -1) != AudioManager.STREAM_MUSIC) return
            if (restoring) return
            val newVolume = intent.getIntExtra(EXTRA_VOLUME_STREAM_VALUE, heldVolume)
            val direction = VolumeKeySkip.direction(heldVolume, newVolume)
            if (direction == VolumeKeySkip.NONE) return
            restoreHeldVolume()
            onSkip(direction)
        }
    }

    fun start() {
        val power = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        screenOff = !power.isInteractive
        ContextCompat.registerReceiver(
            context,
            screenReceiver,
            IntentFilter().apply {
                addAction(Intent.ACTION_SCREEN_OFF)
                addAction(Intent.ACTION_SCREEN_ON)
            },
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
    }

    fun setWatchingVolume(enabled: Boolean) {
        if (enabled == watchingVolume) return
        if (enabled) startWatchingVolume() else stopWatchingVolume()
    }

    fun stop() {
        stopWatchingVolume()
        runCatching { context.unregisterReceiver(screenReceiver) }
    }

    private fun startWatchingVolume() {
        originalVolume = audio.getStreamVolume(AudioManager.STREAM_MUSIC)
        val max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        heldVolume = VolumeKeySkip.holdVolume(originalVolume, max)
        if (heldVolume != originalVolume) {
            setMusicVolume(heldVolume)
        }
        ContextCompat.registerReceiver(
            context,
            volumeReceiver,
            IntentFilter(VOLUME_CHANGED_ACTION),
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
        watchingVolume = true
    }

    private fun stopWatchingVolume() {
        if (!watchingVolume) return
        watchingVolume = false
        runCatching { context.unregisterReceiver(volumeReceiver) }
        val current = audio.getStreamVolume(AudioManager.STREAM_MUSIC)
        if (current != originalVolume) {
            setMusicVolume(originalVolume)
        }
    }

    private fun restoreHeldVolume() {
        restoring = true
        setMusicVolume(heldVolume)
        restoring = false
    }

    private fun setMusicVolume(volume: Int) {
        runCatching {
            audio.setStreamVolume(AudioManager.STREAM_MUSIC, volume, 0)
        }
    }

    companion object {
        const val VOLUME_CHANGED_ACTION = "android.media.VOLUME_CHANGED_ACTION"
        const val EXTRA_VOLUME_STREAM_TYPE = "android.media.EXTRA_VOLUME_STREAM_TYPE"
        const val EXTRA_VOLUME_STREAM_VALUE = "android.media.EXTRA_VOLUME_STREAM_VALUE"
    }
}
