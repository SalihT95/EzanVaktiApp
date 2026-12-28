package com.turkoglu.ezanvaktiapp.data.remote.model

import kotlinx.serialization.Serializable

@Serializable
data class QuranResponseDto(
    val code: Int,
    val status: String,
    val data: QuranDataDto
)

@Serializable
data class QuranDataDto(
    val surahs: List<SurahDto> = emptyList(),
    val edition: EditionDto? = null
)

@Serializable
data class SurahEditionsResponseDto(
    val code: Int,
    val status: String,
    val data: List<SurahDto> = emptyList()
)

@Serializable
data class SurahDto(
    val number: Int,
    val name: String,
    val englishName: String = "",
    val englishNameTranslation: String = "",
    val numberOfAyahs: Int = 0,
    val revelationType: String = "",
    val ayahs: List<AyahDto> = emptyList()
)

@Serializable
data class AyahDto(
    val number: Int,
    val numberInSurah: Int,
    val text: String,
    val juz: Int = 1,
    val page: Int = 1
)

@Serializable
data class EditionDto(
    val identifier: String,
    val language: String,
    val name: String
)
