package com.turkoglu.ezanvaktiapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.turkoglu.ezanvaktiapp.data.local.entity.PrayerTimeEntity
import com.turkoglu.ezanvaktiapp.data.local.entity.PrayerTrackingEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PrayerDao {
    @Query("SELECT * FROM prayer_times WHERE city = :city AND dateIso LIKE :yearMonthPrefix ORDER BY dateIso ASC")
    suspend fun getMonthlyPrayerTimes(city: String, yearMonthPrefix: String): List<PrayerTimeEntity>

    @Query("SELECT * FROM prayer_times WHERE city = :city AND dateIso = :dateIso LIMIT 1")
    suspend fun getPrayerTimeByDate(city: String, dateIso: String): PrayerTimeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPrayerTimes(items: List<PrayerTimeEntity>)

    @Query("SELECT COUNT(*) FROM prayer_times WHERE city = :city AND isOfflineEstimate = 0")
    suspend fun countVerifiedCachedDays(city: String): Int

    @Query("SELECT * FROM prayer_tracking WHERE dateIso = :dateIso LIMIT 1")
    fun observeTracking(dateIso: String): Flow<PrayerTrackingEntity?>

    @Query("SELECT * FROM prayer_tracking WHERE dateIso = :dateIso LIMIT 1")
    suspend fun getTracking(dateIso: String): PrayerTrackingEntity?

    @Query("SELECT * FROM prayer_tracking ORDER BY dateIso DESC LIMIT 30")
    fun observeRecentTrackings(): Flow<List<PrayerTrackingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTracking(entity: PrayerTrackingEntity)
}
