package com.pasa.musicplayer.ui

import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaybackSpeedMenuPositionTest {
    @Test
    fun speedListOpensAboveTheButton() {
        val anchor = IntRect(left = 20, top = 480, right = 78, bottom = 528)
        val popup = IntSize(width = 72, height = 240)
        val position = AboveAnchorPopupPositionProvider.calculatePosition(
            anchorBounds = anchor,
            windowSize = IntSize(width = 360, height = 720),
            layoutDirection = LayoutDirection.Ltr,
            popupContentSize = popup,
        )

        assertEquals(IntOffset(20, 240), position)
        assertTrue(position.y + popup.height <= anchor.top)
    }
}
