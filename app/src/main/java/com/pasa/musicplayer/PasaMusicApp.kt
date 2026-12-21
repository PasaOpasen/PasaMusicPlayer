package com.pasa.musicplayer

import android.app.Application
import com.pasa.musicplayer.data.AppDatabase
import com.pasa.musicplayer.data.LibraryRepository
import com.pasa.musicplayer.data.MediaStoreScanner

class PasaMusicApp : Application() {
    lateinit var repository: LibraryRepository
        private set

    override fun onCreate() {
        super.onCreate()
        val db = AppDatabase.create(this)
        repository = LibraryRepository(db.libraryDao(), MediaStoreScanner(this))
    }
}
