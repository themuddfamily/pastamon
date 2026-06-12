package com.pastamon

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class PastamonApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Initialize any app-wide components here
    }
}
