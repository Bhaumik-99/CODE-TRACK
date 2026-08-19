package com.codtrack.app

import android.app.Application
import com.codtrack.app.di.AppModule

class CodeTrackApp : Application() {

    lateinit var appModule: AppModule
        private set

    override fun onCreate() {
        super.onCreate()
        appModule = AppModule(this)
    }
}
