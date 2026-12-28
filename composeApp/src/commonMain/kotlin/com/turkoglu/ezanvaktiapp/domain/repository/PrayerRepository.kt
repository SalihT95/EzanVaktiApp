package com.turkoglu.ezanvaktiapp.domain.repository

import com.turkoglu.ezanvaktiapp.core.domain.DataError
import com.turkoglu.ezanvaktiapp.core.domain.Result
import com.turkoglu.ezanvaktiapp.domain.model.PrayerName
import com.turkoglu.ezanvaktiapp.domain.model.PrayerTimes
import com.turkoglu.ezanvaktiapp.domain.model.PrayerTracking
import kotlinx.coroutines.flow.Flow

interface PrayerRepository {
    suspend fun getPrayerTimes(
        locationKey: String,
        country: String,
        latitude: Double,
        longitude: Double,
        forceRefresh: Boolean = false
    ): Result<List<PrayerTimes>, DataError>

    suspend fun getCachedDaysCount(locationKey: String): Int

    fun observeTracking(dateIso: String): Flow<PrayerTracking>

    fun observeRecentTrackings(): Flow<List<PrayerTracking>>

    suspend fun togglePrayerCompleted(dateIso: String, prayerName: PrayerName)
}
