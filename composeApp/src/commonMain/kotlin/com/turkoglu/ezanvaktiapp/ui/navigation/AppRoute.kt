package com.turkoglu.ezanvaktiapp.ui.navigation

import kotlinx.serialization.Serializable

sealed interface AppRoute {
    @Serializable
    data object Home : AppRoute

    @Serializable
    data object MonthlyTimes : AppRoute

    @Serializable
    data class DailyReading(val shuffleSalt: Int = 0) : AppRoute

    @Serializable
    data object QuranList : AppRoute

    @Serializable
    data class QuranReader(val surahNumber: Int) : AppRoute

    @Serializable
    data class TefsirList(val surahNumber: Int? = null) : AppRoute

    @Serializable
    data class TefsirDetail(val tefsirId: Int) : AppRoute

    @Serializable
    data class SurahTefsir(val surahNumber: Int) : AppRoute

    @Serializable
    data class HadithList(val highlightHadithId: Int? = null) : AppRoute

    @Serializable
    data object Tracking : AppRoute

    @Serializable
    data object Settings : AppRoute
}
