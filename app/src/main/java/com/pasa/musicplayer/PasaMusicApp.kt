package com.pasa.musicplayer

import android.app.Application
import com.pasa.musicplayer.data.AppDatabase
import com.pasa.musicplayer.data.FolderSidecarReader
import com.pasa.musicplayer.data.LibraryRepository
import com.pasa.musicplayer.data.MediaStoreScanner
import com.pasa.musicplayer.data.QueueDiskExporter
import com.pasa.musicplayer.data.PerfLog
import com.pasa.musicplayer.data.SettingsStore
import com.pasa.musicplayer.data.SongSharer
import com.pasa.musicplayer.playback.SleepTimerController

class PasaMusicApp : Application() {
    lateinit var repository: LibraryRepository
        private set
    lateinit var exporter: QueueDiskExporter
        private set
    lateinit var sharer: SongSharer
        private set
    lateinit var settings: SettingsStore
        private set
    lateinit var sleepTimer: SleepTimerController
        private set

    @Volatile
    var playbackSessionId: Int = 0

    override fun onCreate() {
        super.onCreate()
        PerfLog.install(this)
        if (BuildConfig.DEBUG) {
            DebugPerf.installApp()
        }
        val db = AppDatabase.create(this)
        Thread({
            runCatching { db.openHelper.writableDatabase }
        }, "pasa-db-open").apply {
            isDaemon = true
            start()
        }
        repository = LibraryRepository(db.libraryDao(), MediaStoreScanner(this), FolderSidecarReader(this))
        exporter = QueueDiskExporter(this)
        sharer = SongSharer(this)
        settings = SettingsStore(this)
        sleepTimer = SleepTimerController(this, settings)
    }
}
