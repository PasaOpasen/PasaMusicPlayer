package com.pasa.musicplayer

import android.app.Application
import com.pasa.musicplayer.data.AppDatabase
import com.pasa.musicplayer.data.LibraryRepository
import com.pasa.musicplayer.data.MediaStoreScanner
import com.pasa.musicplayer.data.QueueDiskExporter

class PasaMusicApp : Application() {
    lateinit var repository: LibraryRepository
        private set
    lateinit var exporter: QueueDiskExporter
        private set

    override fun onCreate() {
        super.onCreate()
        val db = AppDatabase.create(this)
        repository = LibraryRepository(db.libraryDao(), MediaStoreScanner(this))
        exporter = QueueDiskExporter(this)
    }
}
