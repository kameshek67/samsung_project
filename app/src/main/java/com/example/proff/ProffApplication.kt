package com.example.proff

import android.app.Application
import com.example.proff.di.AppModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class ProffApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@ProffApplication)
            modules(AppModule.modules)
        }
    }
}
