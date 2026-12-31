package com.pasa.musicplayer.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HiddenTabsTest {
    @Test
    fun requiredTabsStayVisible() {
        assertFalse(HiddenTabs.canHide(HiddenTabs.HOME))
        assertFalse(HiddenTabs.canHide(HiddenTabs.LIBRARY))
        assertFalse(HiddenTabs.canHide(HiddenTabs.QUEUES))
        assertTrue(HiddenTabs.visible(setOf(HiddenTabs.HOME, HiddenTabs.STATIONS), HiddenTabs.HOME))
        assertFalse(HiddenTabs.visible(setOf(HiddenTabs.STATIONS), HiddenTabs.STATIONS))
    }

    @Test
    fun encodeKeepsOnlyHideableTabs() {
        assertEquals("stations,tags", HiddenTabs.encode(setOf("home", "stations", "tags", "library")))
        assertEquals(setOf("albums"), HiddenTabs.decode("albums,home,queues"))
    }
}
