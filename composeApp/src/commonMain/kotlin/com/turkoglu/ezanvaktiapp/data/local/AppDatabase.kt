package com.turkoglu.ezanvaktiapp.data.local

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.turkoglu.ezanvaktiapp.data.local.dao.DailyReadingDao
import com.turkoglu.ezanvaktiapp.data.local.dao.HadithDao
import com.turkoglu.ezanvaktiapp.data.local.dao.PrayerDao
import com.turkoglu.ezanvaktiapp.data.local.dao.QuranDao
import com.turkoglu.ezanvaktiapp.data.local.dao.TefsirDao
import com.turkoglu.ezanvaktiapp.data.local.entity.DailyReadingLogEntity
import com.turkoglu.ezanvaktiapp.data.local.entity.HadithEntity
import com.turkoglu.ezanvaktiapp.data.local.entity.PrayerTimeEntity
import com.turkoglu.ezanvaktiapp.data.local.entity.PrayerTrackingEntity
import com.turkoglu.ezanvaktiapp.data.local.entity.QuranAyahEntity
import com.turkoglu.ezanvaktiapp.data.local.entity.QuranSurahEntity
import com.turkoglu.ezanvaktiapp.data.local.entity.TefsirEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

@Database(
    entities = [
        PrayerTimeEntity::class,
        PrayerTrackingEntity::class,
        QuranSurahEntity::class,
        QuranAyahEntity::class,
        TefsirEntity::class,
        HadithEntity::class,
        DailyReadingLogEntity::class
    ],
    version = 4,
    exportSchema = true
)
@ConstructedBy(AppDatabaseConstructor::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun prayerDao(): PrayerDao
    abstract fun quranDao(): QuranDao
    abstract fun tefsirDao(): TefsirDao
    abstract fun hadithDao(): HadithDao
    abstract fun dailyReadingDao(): DailyReadingDao
}

@Suppress("NO_ACTUAL_FOR_EXPECT", "KotlinNoActualForExpect")
expect object AppDatabaseConstructor : RoomDatabaseConstructor<AppDatabase> {
    override fun initialize(): AppDatabase
}

fun buildAppDatabase(builder: RoomDatabase.Builder<AppDatabase>): AppDatabase {
    return builder
        .setDriver(BundledSQLiteDriver())
        .setJournalMode(RoomDatabase.JournalMode.WRITE_AHEAD_LOGGING)
        .setQueryCoroutineContext(Dispatchers.IO)
        .fallbackToDestructiveMigration(dropAllTables = true)
        .build()
}
