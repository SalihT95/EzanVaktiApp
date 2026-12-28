package com.turkoglu.ezanvaktiapp.data.remote

import com.turkoglu.ezanvaktiapp.core.domain.DataError
import com.turkoglu.ezanvaktiapp.core.domain.Result
import com.turkoglu.ezanvaktiapp.data.remote.model.PrayerResponseDto
import com.turkoglu.ezanvaktiapp.data.remote.model.SurahEditionsResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.HttpResponse
import kotlinx.serialization.SerializationException

class PrayerApiService(
    private val httpClient: HttpClient
) {
    /**
     * Method 13 = Diyanet İşleri Başkanlığı (Turkey).
     * Uses exact coordinates for district-accurate prayer timings.
     */
    suspend fun getMonthlyCalendarByCoordinates(
        latitude: Double,
        longitude: Double,
        year: Int,
        month: Int,
        method: Int = 13
    ): Result<PrayerResponseDto, DataError> {
        return safeCall {
            httpClient.get("calendar/$year/$month") {
                parameter("latitude", latitude)
                parameter("longitude", longitude)
                parameter("method", method)
            }
        }
    }
}

class QuranApiService(
    private val httpClient: HttpClient
) {
    suspend fun getSurahArabicAndTurkish(surahNumber: Int): Result<SurahEditionsResponseDto, DataError> {
        return safeCall {
            httpClient.get("https://api.alquran.cloud/v1/surah/$surahNumber/editions/quran-uthmani,tr.diyanet")
        }
    }
}

private suspend inline fun <reified T> safeCall(
    execute: () -> HttpResponse
): Result<T, DataError> {
    val response = try {
        execute()
    } catch (_: HttpRequestTimeoutException) {
        return Result.Error(DataError.REQUEST_TIMEOUT)
    } catch (_: SerializationException) {
        return Result.Error(DataError.SERIALIZATION_ERROR)
    } catch (_: Exception) {
        return Result.Error(DataError.NO_INTERNET)
    }

    return when (response.status.value) {
        in 200..299 -> {
            try {
                Result.Success(response.body<T>())
            } catch (_: SerializationException) {
                Result.Error(DataError.SERIALIZATION_ERROR)
            } catch (_: Exception) {
                Result.Error(DataError.UNKNOWN)
            }
        }
        408 -> Result.Error(DataError.REQUEST_TIMEOUT)
        in 500..599 -> Result.Error(DataError.SERVER_ERROR)
        else -> Result.Error(DataError.UNKNOWN)
    }
}
