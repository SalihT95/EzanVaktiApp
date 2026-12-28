package com.turkoglu.ezanvaktiapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.turkoglu.ezanvaktiapp.data.local.entity.DailyReadingLogEntity
import com.turkoglu.ezanvaktiapp.data.local.entity.HadithEntity
import com.turkoglu.ezanvaktiapp.data.local.entity.QuranAyahEntity
import com.turkoglu.ezanvaktiapp.data.local.entity.QuranSurahEntity
import com.turkoglu.ezanvaktiapp.data.local.entity.TefsirEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface QuranDao {
    @Query("SELECT * FROM quran_surahs ORDER BY number ASC")
    fun observeAllSurahs(): Flow<List<QuranSurahEntity>>

    @Query("SELECT COUNT(*) FROM quran_surahs")
    suspend fun countSurahs(): Int

    @Query("SELECT * FROM quran_surahs WHERE number = :surahNumber LIMIT 1")
    suspend fun getSurah(surahNumber: Int): QuranSurahEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSurahs(surahs: List<QuranSurahEntity>)

    @Query("UPDATE quran_surahs SET isOfflineAvailable = 1 WHERE number = :surahNumber")
    suspend fun markSurahOfflineAvailable(surahNumber: Int)

    @Query("UPDATE quran_surahs SET isOfflineAvailable = 1")
    suspend fun markAllSurahsOfflineAvailable()

    @Query("SELECT * FROM quran_ayahs WHERE surahNumber = :surahNumber ORDER BY numberInSurah ASC")
    fun observeAyahs(surahNumber: Int): Flow<List<QuranAyahEntity>>

    @Query("SELECT * FROM quran_ayahs WHERE surahNumber = :surahNumber ORDER BY numberInSurah ASC")
    suspend fun getAyahs(surahNumber: Int): List<QuranAyahEntity>

    @Query("SELECT COUNT(*) FROM quran_ayahs")
    suspend fun countAyahs(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAyahs(ayahs: List<QuranAyahEntity>)
}

@Dao
interface TefsirDao {
    @Query("SELECT * FROM tefsirs ORDER BY surahNumber ASC, id ASC")
    fun observeAllTefsirs(): Flow<List<TefsirEntity>>

    @Query("SELECT * FROM tefsirs WHERE surahNumber = :surahNumber ORDER BY id ASC")
    fun observeTefsirsBySurah(surahNumber: Int): Flow<List<TefsirEntity>>

    @Query("SELECT * FROM tefsirs WHERE id = :id LIMIT 1")
    suspend fun getTefsirById(id: Int): TefsirEntity?

    @Query("SELECT COUNT(*) FROM tefsirs")
    suspend fun countTefsirs(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(items: List<TefsirEntity>)

    @Query("UPDATE tefsirs SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavorite(id: Int, isFavorite: Boolean)
}

@Dao
interface HadithDao {
    @Query("SELECT * FROM hadiths ORDER BY id ASC")
    fun observeAllHadiths(): Flow<List<HadithEntity>>

    @Query("SELECT * FROM hadiths WHERE id = :id LIMIT 1")
    suspend fun getHadithById(id: Int): HadithEntity?

    @Query("SELECT COUNT(*) FROM hadiths")
    suspend fun countHadiths(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(items: List<HadithEntity>)

    @Query("UPDATE hadiths SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavorite(id: Int, isFavorite: Boolean)
}

@Dao
interface DailyReadingDao {
    @Query("SELECT * FROM daily_reading_logs ORDER BY dateIso DESC LIMIT 60")
    fun observeRecentLogs(): Flow<List<DailyReadingLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLog(log: DailyReadingLogEntity)

    @Query("DELETE FROM daily_reading_logs WHERE dateIso = :dateIso")
    suspend fun deleteLog(dateIso: String)
}
