package com.pasa.musicplayer.playback

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Handler
import androidx.core.content.ContextCompat
import com.pasa.musicplayer.data.AppSettings
import com.pasa.musicplayer.domain.OutputDisconnect

class OutputDisconnectMonitor(
    private val context: Context,
    private val handler: Handler,
    private val settings: () -> AppSettings,
    private val isPlaying: () -> Boolean,
    private val pause: () -> Unit,
    private val play: () -> Unit,
) {
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private var pausedByDisconnect = false
    private var pausingFromDisconnect = false
    private var lastRemovedKind = OutputDisconnect.Kind.OTHER

    private val noisyReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action != AudioManager.ACTION_AUDIO_BECOMING_NOISY) return
            onOutputLost(lastRemovedKind)
        }
    }

    private val deviceCallback = object : AudioDeviceCallback() {
        override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>) {
            val kind = removedDevices
                .map { OutputDisconnect.kind(it.type) }
                .firstOrNull { it != OutputDisconnect.Kind.OTHER }
                ?: OutputDisconnect.Kind.OTHER
            lastRemovedKind = kind
            onOutputLost(kind)
        }

        override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>) {
            val current = settings()
            val restored = addedDevices.any { device ->
                val kind = OutputDisconnect.kind(device.type)
                kind == OutputDisconnect.Kind.WIRED || kind == OutputDisconnect.Kind.BLUETOOTH
            }
            if (current.resumeOnOutputReconnect && pausedByDisconnect && restored) {
                pausedByDisconnect = false
                play()
                return
            }
            val bluetoothAdded = addedDevices.any { device ->
                OutputDisconnect.kind(device.type) == OutputDisconnect.Kind.BLUETOOTH
            }
            if (current.playOnBluetoothConnect && bluetoothAdded && !isPlaying()) {
                play()
            }
        }
    }

    fun start() {
        ContextCompat.registerReceiver(
            context,
            noisyReceiver,
            IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY),
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
        audioManager.registerAudioDeviceCallback(deviceCallback, handler)
    }

    fun stop() {
        runCatching { context.unregisterReceiver(noisyReceiver) }
        audioManager.unregisterAudioDeviceCallback(deviceCallback)
        pausedByDisconnect = false
    }

    fun onUserPlaybackChanged() {
        if (pausingFromDisconnect) return
        pausedByDisconnect = false
    }

    private fun onOutputLost(kind: OutputDisconnect.Kind) {
        val current = settings()
        if (!OutputDisconnect.shouldPause(kind, current.pauseOnWiredDisconnect, current.pauseOnBluetoothDisconnect)) {
            return
        }
        if (!isPlaying()) return
        pausingFromDisconnect = true
        pause()
        pausingFromDisconnect = false
        pausedByDisconnect = true
    }
}
