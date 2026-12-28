package com.pasa.musicplayer.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LibraryScanTest {
    @Test
    fun progressIsReportedEveryTwoHundredFiftyFilesAndAtTheEnd() {
        assertFalse(LibraryScan.reportProgress(1, 300))
        assertFalse(LibraryScan.reportProgress(249, 300))
        assertTrue(LibraryScan.reportProgress(250, 300))
        assertTrue(LibraryScan.reportProgress(300, 300))
        assertFalse(LibraryScan.reportProgress(0, 0))
    }

    @Test
    fun copiesShareOneKeyWhenSizeDateAndDurationMatch() {
        assertEquals(
            LibraryScan.copyKey(10, 20, 30),
            LibraryScan.copyKey(10, 20, 30),
        )
        assertFalse(LibraryScan.copyKey(10, 20, 30) == LibraryScan.copyKey(10, 20, 31))
    }
}
