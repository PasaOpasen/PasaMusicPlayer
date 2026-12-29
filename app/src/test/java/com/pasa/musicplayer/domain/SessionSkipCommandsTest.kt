package com.pasa.musicplayer.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionSkipCommandsTest {
    @Test
    fun sessionSkipFollowsAvailabilityAndKeepsLockScreenButtons() {
        assertTrue(SessionSkipCommands.keepSkipButtonsOnLockScreen())
        assertFalse(
            SessionSkipCommands.previousAllowed(
                hasPrevious = false,
                positionMs = 3_000,
                restartAfterMs = 3_000,
            ),
        )
        assertTrue(
            SessionSkipCommands.previousAllowed(
                hasPrevious = false,
                positionMs = 3_001,
                restartAfterMs = 3_000,
            ),
        )
        assertTrue(
            SessionSkipCommands.previousAllowed(
                hasPrevious = true,
                positionMs = 0,
                restartAfterMs = 10_000,
            ),
        )
        assertFalse(SessionSkipCommands.nextAllowed(hasNext = false))
        assertTrue(SessionSkipCommands.nextAllowed(hasNext = true))
        assertFalse(SessionSkipCommands.systemUiSkipCommandsAvailable(skipAllowed = false))
        assertTrue(SessionSkipCommands.systemUiSkipCommandsAvailable(skipAllowed = true))
    }
}
