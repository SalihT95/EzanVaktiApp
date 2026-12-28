package com.turkoglu.ezanvaktiapp.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "prayer_times")
data class PrayerTimeEntity(
    @PrimaryKey val id: String,
    val city: String,
    val country: String,
    val dateIso: String,
    val hijriDate: String,
    val fajr: String,
    val sunrise: String,
    val dhuhr: String,
    val asr: String,
    val maghrib: String,
    val isha: String,
    val midnight: String = "",
    val firstThird: String = "",
    val lastThird: String = "",
    val isOfflineEstimate: Boolean
)

@Entity(tableName = "daily_reading_logs")
data class DailyReadingLogEntity(
    @PrimaryKey val dateIso: String,
    val tefsirId: Int,
    val completedAtEpochMs: Long
)

@Entity(tableName = "prayer_tracking")
data class PrayerTrackingEntity(
    @PrimaryKey val dateIso: String,
    val fajrDone: Boolean = false,
    val dhuhrDone: Boolean = false,
    val asrDone: Boolean = false,
    val maghribDone: Boolean = false,
    val ishaDone: Boolean = false
)

@Entity(tableName = "quran_surahs")
data class QuranSurahEntity(
    @PrimaryKey val number: Int,
    val arabicName: String,
    val turkishName: String,
    val meaning: String,
    val ayahCount: Int,
    val revelationType: String,
    val juzNumber: Int,
    val isOfflineAvailable: Boolean
)

@Entity(
    tableName = "quran_ayahs",
    indices = [Index(value = ["surahNumber"])]
)
data class QuranAyahEntity(
    @PrimaryKey val numberInQuran: Int,
    val surahNumber: Int,
    val numberInSurah: Int,
    val arabicText: String,
    val turkishText: String,
    val tefsirText: String = "",
    val juz: Int,
    val page: Int
)

@Entity(tableName = "tefsirs")
data class TefsirEntity(
    @PrimaryKey val id: Int,
    val surahNumber: Int,
    val surahName: String,
    val ayahRange: String,
    val title: String,
    val arabicExcerpt: String,
    val mealText: String,
    val tefsirText: String,
    val keyLessons: String,
    val revelationContext: String,
    val source: String,
    val isFavorite: Boolean = false
)

@Entity(tableName = "hadiths")
data class HadithEntity(
    @PrimaryKey val id: Int,
    val category: String,
    val title: String,
    val arabicText: String,
    val turkishText: String,
    val narrator: String,
    val source: String,
    val explanation: String,
    val grade: String = "",
    val attributionNote: String = "",
    val isFavorite: Boolean = false
)
