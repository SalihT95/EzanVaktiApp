package com.turkoglu.ezanvaktiapp.data.remote.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PrayerResponseDto(
    val code: Int,
    val status: String,
    val data: List<PrayerDataDto> = emptyList()
)

@Serializable
data class PrayerDataDto(
    val timings: TimingsDto,
    val date: DateDto
)

@Serializable
data class TimingsDto(
    @SerialName("Fajr") val fajr: String,
    @SerialName("Sunrise") val sunrise: String,
    @SerialName("Dhuhr") val dhuhr: String,
    @SerialName("Asr") val asr: String,
    @SerialName("Sunset") val sunset: String = "",
    @SerialName("Maghrib") val maghrib: String,
    @SerialName("Isha") val isha: String,
    @SerialName("Imsak") val imsak: String = "",
    @SerialName("Midnight") val midnight: String = "",
    @SerialName("Firstthird") val firstThird: String = "",
    @SerialName("Lastthird") val lastThird: String = ""
)

@Serializable
data class DateDto(
    val readable: String = "",
    val gregorian: GregorianDto? = null,
    val hijri: HijriDto? = null
)

@Serializable
data class GregorianDto(
    val date: String // Format: "DD-MM-YYYY"
)

@Serializable
data class HijriDto(
    val date: String = "",
    val day: String = "",
    val month: HijriMonthDto? = null,
    val year: String = ""
)

@Serializable
data class HijriMonthDto(
    val number: Int = 0,
    val en: String = "",
    val ar: String = ""
)
