package com.showstream.app

import android.app.Application
import com.showstream.app.di.AppContainer

class ShowStreamApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
