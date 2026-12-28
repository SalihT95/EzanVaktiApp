package com.turkoglu.ezanvaktiapp

import android.app.Application
import com.turkoglu.ezanvaktiapp.di.initKoin
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.logger.Level

class EzanVaktiApp : Application() {
    override fun onCreate() {
        super.onCreate()

        initKoin {
            androidLogger(Level.ERROR)
            androidContext(this@EzanVaktiApp)
        }
    }
}
