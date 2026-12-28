package com.pasa.musicplayer.domain

import org.junit.Assert.assertTrue
import org.junit.Test

class BackupProgressTest {
    @Test
    fun restoreStepsNameTheWork() {
        assertTrue(BackupProgress.READING.contains("копию"))
        assertTrue(BackupProgress.RESTORING.contains("Восстанавливаю"))
        assertTrue(BackupProgress.MERGING.contains("Объединяю"))
        assertTrue(BackupProgress.REFRESHING.contains("библиотеку"))
    }
}
