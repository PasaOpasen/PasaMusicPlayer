package com.pasa.musicplayer

import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = PasaMusicApp::class)
class DebugIdentityTest {
    @Test
    fun debugBuildHasOwnPackageAndName() {
        val context = ApplicationProvider.getApplicationContext<PasaMusicApp>()
        assertEquals("com.pasa.musicplayer.debug", context.packageName)
        assertEquals("Pasa Music (Debug)", context.getString(R.string.app_name))
    }
}
