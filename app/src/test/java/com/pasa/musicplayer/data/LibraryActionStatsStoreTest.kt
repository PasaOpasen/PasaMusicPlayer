package com.pasa.musicplayer.data

import androidx.test.core.app.ApplicationProvider
import com.pasa.musicplayer.PasaMusicApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = PasaMusicApp::class)
class LibraryActionStatsStoreTest {
    @Test
    fun countersPersistAndAddUp() {
        val app = ApplicationProvider.getApplicationContext<PasaMusicApp>()
        val store = SettingsStore(app)
        val before = store.settings.value
        store.addLibraryActions(tagsCreated = 2, tagsAssigned = 5, tagsRemoved = 1, queuesCreated = 1, stationsCreated = 3)
        store.addLibraryActions(tagsCreated = 1, tagsAssigned = 2)

        val restored = SettingsStore(app).settings.value
        assertEquals(before.tagsCreated + 3, restored.tagsCreated)
        assertEquals(before.tagsAssigned + 7, restored.tagsAssigned)
        assertEquals(before.tagsRemoved + 1, restored.tagsRemoved)
        assertEquals(before.queuesCreated + 1, restored.queuesCreated)
        assertEquals(before.stationsCreated + 3, restored.stationsCreated)
    }

    @Test
    fun fiveNewTagsArmTheBackupReminderUntilItIsClosed() {
        val app = ApplicationProvider.getApplicationContext<PasaMusicApp>()
        val store = SettingsStore(app)
        store.acknowledgeBackupReminder()
        val start = store.settings.value.tagsCreated
        store.addLibraryActions(tagsCreated = 4)
        assertFalse(store.settings.value.backupReminderPending)
        store.addLibraryActions(tagsCreated = 1)
        assertTrue(store.settings.value.backupReminderPending)

        val restored = SettingsStore(app)
        assertTrue(restored.settings.value.backupReminderPending)
        restored.acknowledgeBackupReminder()
        assertFalse(restored.settings.value.backupReminderPending)
        assertEquals(start + 5, restored.settings.value.backupCheckpointTagsCreated)
    }
}
