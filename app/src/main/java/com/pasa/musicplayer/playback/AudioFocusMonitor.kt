package com.pasa.musicplayer.playback

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import com.pasa.musicplayer.data.AppSettings
import com.pasa.musicplayer.domain.AudioFocusMode

class AudioFocusMonitor(
    context: Context,
    private val settings: () -> AppSettings,
    private val isPlaying: () -> Boolean,
    private val pause: () -> Unit,
    private val play: () -> Unit,
    private val setDucked: (Boolean) -> Unit,
) {
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private var pausedByFocus = false
    private var ducked = false
    private var pausingFromFocus = false
    private var request: AudioFocusRequest? = null

    private val listener = AudioManager.OnAudioFocusChangeListener { focus ->
        when (focus) {
            AudioManager.AUDIOFOCUS_GAIN -> onGain()
            AudioManager.AUDIOFOCUS_LOSS,
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT,
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK,
            -> onLoss()
        }
    }

    fun start() {
        applyMode()
    }

    fun stop() {
        abandon()
        pausedByFocus = false
        setDucked(false)
        ducked = false
    }

    fun onUserPlaybackChanged() {
        if (pausingFromFocus) return
        pausedByFocus = false
    }

    fun applyMode() {
        abandon()
        if (AudioFocusMode.normalize(settings().audioFocusMode) == AudioFocusMode.KEEP) return
        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()
        val next = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
            .setAudioAttributes(attributes)
            .setOnAudioFocusChangeListener(listener)
            .setWillPauseWhenDucked(true)
            .build()
        request = next
        if (isPlaying()) {
            audioManager.requestAudioFocus(next)
        }
    }

    fun onPlaybackStarted() {
        if (AudioFocusMode.normalize(settings().audioFocusMode) == AudioFocusMode.KEEP) return
        request?.let { audioManager.requestAudioFocus(it) } ?: applyMode()
    }

    private fun onLoss() {
        when (AudioFocusMode.normalize(settings().audioFocusMode)) {
            AudioFocusMode.KEEP -> Unit
            AudioFocusMode.PAUSE -> {
                if (!isPlaying()) return
                pausingFromFocus = true
                pause()
                pausingFromFocus = false
                pausedByFocus = true
                clearDuck()
            }
            else -> {
                ducked = true
                setDucked(true)
            }
        }
    }

    private fun onGain() {
        val resume = pausedByFocus
        pausedByFocus = false
        clearDuck()
        if (resume) play()
    }

    private fun clearDuck() {
        if (!ducked) return
        ducked = false
        setDucked(false)
    }

    private fun abandon() {
        request?.let { audioManager.abandonAudioFocusRequest(it) }
        request = null
    }
}
