package com.turkoglu.ezanvaktiapp.domain.repository

import com.turkoglu.ezanvaktiapp.core.domain.DataError
import com.turkoglu.ezanvaktiapp.core.domain.Result
import com.turkoglu.ezanvaktiapp.domain.model.PrayerTimes

interface PrayerRepository {

    // Fonksiyon sonucunda ya "List<PrayerTimes>" döneriz ya da "DataError" döneriz.
    // Asla Exception fırlatmayız (Clean Code prensibi).
    suspend fun getPrayerTimes(
        city: String,
        country: String
    ): Result<List<PrayerTimes>, DataError>

}