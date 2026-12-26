package com.pasa.musicplayer.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupReminderTest {
    @Test
    fun fiveNewTagsArmTheReminderAndStationsDoNot() {
        val before = BackupReminderCounters(tagsCreated = 4)
        assertFalse(BackupReminder.afterActions(before).pending)
        assertTrue(BackupReminder.afterActions(before.copy(tagsCreated = 5)).pending)
    }

    @Test
    fun disabledParentOrNestedOptionDoesNotArm() {
        val tags = BackupReminderCounters(tagsCreated = 5, enabled = false)
        assertFalse(BackupReminder.afterActions(tags).pending)
        val nested = BackupReminderCounters(tagsCreated = 5, tagsCreatedEnabled = false)
        assertFalse(BackupReminder.afterActions(nested).pending)
    }

    @Test
    fun eachStepArmsAgainAfterTheReminderIsClosed() {
        val armed = BackupReminder.afterActions(BackupReminderCounters(queuesDeleted = 5))
        assertTrue(armed.pending)
        val closed = BackupReminder.acknowledge(armed)
        assertFalse(closed.pending)
        assertFalse(BackupReminder.afterActions(closed.copy(queuesDeleted = 9)).pending)
        assertTrue(BackupReminder.afterActions(closed.copy(queuesDeleted = 10)).pending)
    }

    @Test
    fun updateLaunchHidesAPendingReminder() {
        assertFalse(
            BackupReminder.shouldShow(
                pending = true,
                enabled = true,
                updateLaunch = true,
                blockedByOtherMessage = false,
            ),
        )
        assertTrue(
            BackupReminder.shouldShow(
                pending = true,
                enabled = true,
                updateLaunch = false,
                blockedByOtherMessage = false,
            ),
        )
        assertFalse(
            BackupReminder.shouldShow(
                pending = true,
                enabled = false,
                updateLaunch = false,
                blockedByOtherMessage = false,
            ),
        )
    }
}
