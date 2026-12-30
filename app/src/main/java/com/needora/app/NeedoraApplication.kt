package com.needora.app

import android.app.Application
import com.needora.app.di.AppContainer

class NeedoraApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(applicationContext)
    }
}
