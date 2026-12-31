package com.pasa.musicplayer.playback

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.PowerManager
import androidx.core.content.ContextCompat
import com.pasa.musicplayer.data.AppSettings

class ScreenOffVolumeSkip(
    private val context: Context,
    private val settings: () -> AppSettings,
    private val onChanged: () -> Unit,
) {
    var screenOff: Boolean = false
        private set

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                Intent.ACTION_SCREEN_OFF -> screenOff = true
                Intent.ACTION_SCREEN_ON -> screenOff = false
            }
            if (settings().volumeKeysSkipWhenScreenOff) onChanged()
        }
    }

    fun start() {
        val power = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        screenOff = !power.isInteractive
        ContextCompat.registerReceiver(
            context,
            receiver,
            IntentFilter().apply {
                addAction(Intent.ACTION_SCREEN_OFF)
                addAction(Intent.ACTION_SCREEN_ON)
            },
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
    }

    fun stop() {
        runCatching { context.unregisterReceiver(receiver) }
    }
}