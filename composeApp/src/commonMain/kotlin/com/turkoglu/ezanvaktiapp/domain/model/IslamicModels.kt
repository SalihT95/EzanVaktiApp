package com.turkoglu.ezanvaktiapp.domain.model

data class Surah(
    val number: Int,
    val arabicName: String,
    val turkishName: String,
    val meaning: String,
    val ayahCount: Int,
    val revelationType: String,
    val juzNumber: Int,
    val isOfflineAvailable: Boolean
)

data class Ayah(
    val numberInQuran: Int,
    val surahNumber: Int,
    val numberInSurah: Int,
    val arabicText: String,
    val turkishText: String,
    val juz: Int,
    val page: Int,
    val tefsirText: String = ""
)

data class Tefsir(
    val id: Int,
    val surahNumber: Int,
    val surahName: String,
    val ayahRange: String,
    val title: String,
    val arabicExcerpt: String,
    val mealText: String,
    val tefsirText: String,
    val keyLessons: List<String>,
    val revelationContext: String,
    val source: String,
    val isFavorite: Boolean
)

data class Hadith(
    val id: Int,
    val category: String,
    val title: String,
    val arabicText: String,
    val turkishText: String,
    val narrator: String,
    val source: String,
    val explanation: String,
    val grade: String = "",
    val attributionNote: String = "",
    val isFavorite: Boolean
)

data class PrayerTracking(
    val dateIso: String,
    val fajrDone: Boolean = false,
    val dhuhrDone: Boolean = false,
    val asrDone: Boolean = false,
    val maghribDone: Boolean = false,
    val ishaDone: Boolean = false
) {
    val completedCount: Int
        get() = listOf(fajrDone, dhuhrDone, asrDone, maghribDone, ishaDone).count { it }
}

enum class ThemeMode(val label: String) {
    SYSTEM("Sistem"),
    LIGHT("Açık"),
    SOFT_GRAY("Göz Dostu Gri"),
    DARK("Koyu")
}
