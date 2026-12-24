package com.pasa.musicplayer.playback

object PlaybackGain {
    @Volatile var enabled: Boolean = false
    @Volatile var multiplier: Float = 1f
}
