package com.turkoglu.ezanvaktiapp.domain.repository

import com.turkoglu.ezanvaktiapp.core.domain.DataError
import com.turkoglu.ezanvaktiapp.core.domain.Result
import com.turkoglu.ezanvaktiapp.domain.model.Ayah
import com.turkoglu.ezanvaktiapp.domain.model.Hadith
import com.turkoglu.ezanvaktiapp.domain.model.Surah
import com.turkoglu.ezanvaktiapp.domain.model.Tefsir
import kotlinx.coroutines.flow.Flow

interface QuranRepository {
    suspend fun ensureInitialized()
    fun observeAllSurahs(): Flow<List<Surah>>
    fun observeAyahs(surahNumber: Int): Flow<List<Ayah>>
    suspend fun loadSurahAyahs(surahNumber: Int): Result<List<Ayah>, DataError>
}

interface TefsirRepository {
    suspend fun ensureInitialized()
    fun observeAllTefsirs(): Flow<List<Tefsir>>
    fun observeTefsirsBySurah(surahNumber: Int): Flow<List<Tefsir>>
    suspend fun getTefsirById(id: Int): Tefsir?
    suspend fun toggleFavorite(id: Int, isFavorite: Boolean)
}

interface HadithRepository {
    suspend fun ensureInitialized()
    fun observeAllHadiths(): Flow<List<Hadith>>
    suspend fun getHadithById(id: Int): Hadith?
    suspend fun toggleFavorite(id: Int, isFavorite: Boolean)
}
