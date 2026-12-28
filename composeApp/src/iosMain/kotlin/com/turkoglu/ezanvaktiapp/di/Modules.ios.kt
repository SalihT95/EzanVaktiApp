package com.turkoglu.ezanvaktiapp.di

import androidx.room.Room
import androidx.room.RoomDatabase
import com.russhwolf.settings.NSUserDefaultsSettings
import com.russhwolf.settings.Settings
import com.turkoglu.ezanvaktiapp.core.location.IosLocationProvider
import com.turkoglu.ezanvaktiapp.core.location.LocationProvider
import com.turkoglu.ezanvaktiapp.core.widget.IosWidgetAndNotificationBridge
import com.turkoglu.ezanvaktiapp.core.widget.WidgetAndNotificationBridge
import com.turkoglu.ezanvaktiapp.data.local.AppDatabase
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.darwin.Darwin
import kotlinx.cinterop.ExperimentalForeignApi
import org.koin.dsl.module
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDefaults
import platform.Foundation.NSUserDomainMask

actual val platformModule = module {
    single<HttpClientEngine> { Darwin.create() }

    single<LocationProvider> { IosLocationProvider() }

    single<WidgetAndNotificationBridge> { IosWidgetAndNotificationBridge() }

    single<RoomDatabase.Builder<AppDatabase>> {
        val dbFilePath = iosDocumentDirectory() + "/ezan_vakti.db"
        Room.databaseBuilder<AppDatabase>(
            name = dbFilePath
        )
    }

    single<Settings> {
        NSUserDefaultsSettings(NSUserDefaults.standardUserDefaults)
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun iosDocumentDirectory(): String {
    val url = NSFileManager.defaultManager.URLForDirectory(
        directory = NSDocumentDirectory,
        inDomain = NSUserDomainMask,
        appropriateForURL = null,
        create = true,
        error = null
    )
    return requireNotNull(url?.path) { "iOS NSDocumentDirectory path could not be resolved" }
}
