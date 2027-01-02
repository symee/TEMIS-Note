package com.temisnote

import android.app.Application
import com.temisnote.data.local.AppDatabase
import com.temisnote.util.ThemeManager
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class TemisNoteApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        ThemeManager.init(this)
        AppDatabase.getInstance(this)
    }
}