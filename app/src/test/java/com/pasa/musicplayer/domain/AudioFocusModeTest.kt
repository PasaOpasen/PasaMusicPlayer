package com.pasa.musicplayer.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class AudioFocusModeTest {
    @Test
    fun defaultIsQuietDucking() {
        assertEquals(AudioFocusMode.DUCK, AudioFocusMode.DEFAULT)
        assertEquals(AudioFocusMode.DUCK, AudioFocusMode.normalize(null))
        assertEquals("Тихое приглушение", AudioFocusMode.label(AudioFocusMode.DUCK))
        assertEquals("Пауза", AudioFocusMode.label(AudioFocusMode.PAUSE))
        assertEquals("Не менять звучание", AudioFocusMode.label(AudioFocusMode.KEEP))
    }
}
