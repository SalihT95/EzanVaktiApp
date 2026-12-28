package com.turkoglu.ezanvaktiapp.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import com.russhwolf.settings.Settings
import com.russhwolf.settings.SharedPreferencesSettings
import com.turkoglu.ezanvaktiapp.core.location.AndroidLocationProvider
import com.turkoglu.ezanvaktiapp.core.location.LocationProvider
import com.turkoglu.ezanvaktiapp.core.widget.AndroidWidgetAndNotificationBridge
import com.turkoglu.ezanvaktiapp.core.widget.WidgetAndNotificationBridge
import com.turkoglu.ezanvaktiapp.data.local.AppDatabase
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.okhttp.OkHttp
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

actual val platformModule = module {
    single<HttpClientEngine> { OkHttp.create() }

    single<LocationProvider> {
        AndroidLocationProvider(androidContext().applicationContext)
    }

    single<WidgetAndNotificationBridge> {
        AndroidWidgetAndNotificationBridge(androidContext().applicationContext)
    }

    single<RoomDatabase.Builder<AppDatabase>> {
        val appContext = androidContext().applicationContext
        val dbFile = appContext.getDatabasePath("ezan_vakti.db")
        Room.databaseBuilder<AppDatabase>(
            context = appContext,
            name = dbFile.absolutePath
        )
    }

    single<Settings> {
        val prefs = androidContext().getSharedPreferences("ezan_vakti_prefs", Context.MODE_PRIVATE)
        SharedPreferencesSettings(prefs)
    }
}
