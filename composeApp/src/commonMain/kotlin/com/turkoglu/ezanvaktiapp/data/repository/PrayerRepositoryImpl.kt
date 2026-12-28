package com.turkoglu.ezanvaktiapp.data.repository

import com.turkoglu.ezanvaktiapp.core.domain.DataError
import com.turkoglu.ezanvaktiapp.core.domain.Result
import com.turkoglu.ezanvaktiapp.data.local.OfflinePrayerTimeCalculator
import com.turkoglu.ezanvaktiapp.data.local.dao.PrayerDao
import com.turkoglu.ezanvaktiapp.data.local.entity.PrayerTimeEntity
import com.turkoglu.ezanvaktiapp.data.local.entity.PrayerTrackingEntity
import com.turkoglu.ezanvaktiapp.data.remote.PrayerApiService
import com.turkoglu.ezanvaktiapp.data.remote.model.PrayerDataDto
import com.turkoglu.ezanvaktiapp.domain.model.PrayerName
import com.turkoglu.ezanvaktiapp.domain.model.PrayerTimes
import com.turkoglu.ezanvaktiapp.domain.model.PrayerTracking
import com.turkoglu.ezanvaktiapp.domain.repository.PrayerRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

class PrayerRepositoryImpl(
    private val prayerDao: PrayerDao,
    private val prayerApiService: PrayerApiService
) : PrayerRepository {

    override suspend fun getPrayerTimes(
        locationKey: String,
        country: String,
        latitude: Double,
        longitude: Double,
        forceRefresh: Boolean
    ): Result<List<PrayerTimes>, DataError> {
        val today = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
        val yearMonthPrefix = "${today.year}-${today.monthNumber.toString().padStart(2, '0')}-%"

        val cached = prayerDao.getMonthlyPrayerTimes(locationKey, yearMonthPrefix)
        val hasVerifiedCache = cached.isNotEmpty() && cached.none { it.isOfflineEstimate }

        if (hasVerifiedCache && !forceRefresh) {
            return Result.Success(cached.map { it.toDomain() })
        }

        // Fetch verified Diyanet timings using exact coordinates (supports exact district GPS)
        when (
            val remote = prayerApiService.getMonthlyCalendarByCoordinates(
                latitude = latitude,
                longitude = longitude,
                year = today.year,
                month = today.monthNumber
            )
        ) {
            is Result.Success -> {
                val mapped = remote.data.data.mapNotNull { dto ->
                    dto.toEntityOrNull(locationKey, country)
                }
                if (mapped.isNotEmpty()) {
                    prayerDao.upsertPrayerTimes(mapped)
                    return Result.Success(mapped.map { it.toDomain() })
                }
            }
            is Result.Error -> {
                // Fall through to cached or offline calculation
            }
        }

        if (cached.isNotEmpty()) {
            return Result.Success(cached.map { it.toDomain() })
        }

        // True offline-first fallback using exact coordinates
        val calculated = OfflinePrayerTimeCalculator.calculateForMonth(
            cityName = locationKey,
            country = country,
            latitude = latitude,
            longitude = longitude,
            year = today.year,
            month = today.monthNumber
        )
        prayerDao.upsertPrayerTimes(calculated.map { it.toEntity() })
        return Result.Success(calculated)
    }

    override suspend fun getCachedDaysCount(locationKey: String): Int {
        return prayerDao.countVerifiedCachedDays(locationKey)
    }

    override fun observeTracking(dateIso: String): Flow<PrayerTracking> {
        return prayerDao.observeTracking(dateIso).map { entity ->
            entity?.toDomain() ?: PrayerTracking(dateIso = dateIso)
        }
    }

    override fun observeRecentTrackings(): Flow<List<PrayerTracking>> {
        return prayerDao.observeRecentTrackings().map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun togglePrayerCompleted(dateIso: String, prayerName: PrayerName) {
        val current = prayerDao.getTracking(dateIso) ?: PrayerTrackingEntity(dateIso = dateIso)
        val updated = when (prayerName) {
            PrayerName.FAJR -> current.copy(fajrDone = !current.fajrDone)
            PrayerName.DHUHR -> current.copy(dhuhrDone = !current.dhuhrDone)
            PrayerName.ASR -> current.copy(asrDone = !current.asrDone)
            PrayerName.MAGHRIB -> current.copy(maghribDone = !current.maghribDone)
            PrayerName.ISHA -> current.copy(ishaDone = !current.ishaDone)
            PrayerName.SUN -> current
        }
        prayerDao.upsertTracking(updated)
    }

    private fun PrayerDataDto.toEntityOrNull(locationKey: String, country: String): PrayerTimeEntity? {
        val dateIso = parseGregorianToIso(date.gregorian?.date) ?: return null
        val hijriMonth = date.hijri?.month?.en.orEmpty()
        val hijriFormatted = if (date.hijri != null && date.hijri.day.isNotBlank()) {
            "${date.hijri.day} $hijriMonth ${date.hijri.year}".trim()
        } else {
            ""
        }
        return PrayerTimeEntity(
            id = "${locationKey}_$dateIso",
            city = locationKey,
            country = country,
            dateIso = dateIso,
            hijriDate = hijriFormatted,
            fajr = cleanTime(timings.fajr),
            sunrise = cleanTime(timings.sunrise),
            dhuhr = cleanTime(timings.dhuhr),
            asr = cleanTime(timings.asr),
            maghrib = cleanTime(timings.maghrib),
            isha = cleanTime(timings.isha),
            midnight = cleanTime(timings.midnight),
            firstThird = cleanTime(timings.firstThird),
            lastThird = cleanTime(timings.lastThird),
            isOfflineEstimate = false
        )
    }

    private fun parseGregorianToIso(ddMmYyyy: String?): String? {
        if (ddMmYyyy.isNullOrBlank()) return null
        val parts = ddMmYyyy.split("-")
        if (parts.size != 3) return null
        val day = parts[0].padStart(2, '0')
        val month = parts[1].padStart(2, '0')
        val year = parts[2]
        return "$year-$month-$day"
    }

    private fun cleanTime(raw: String): String {
        return raw.substringBefore(" ").trim()
    }

    private fun PrayerTimeEntity.toDomain(): PrayerTimes = PrayerTimes(
        city = city,
        country = country,
        date = LocalDate.parse(dateIso),
        hijriDate = hijriDate,
        fajr = fajr,
        sun = sunrise,
        dhuhr = dhuhr,
        asr = asr,
        maghrib = maghrib,
        isha = isha,
        midnight = midnight,
        firstThird = firstThird,
        lastThird = lastThird,
        isOfflineEstimate = isOfflineEstimate
    )

    private fun PrayerTimes.toEntity(): PrayerTimeEntity {
        val iso = date.toString()
        return PrayerTimeEntity(
            id = "${city}_$iso",
            city = city,
            country = country,
            dateIso = iso,
            hijriDate = hijriDate,
            fajr = fajr,
            sunrise = sun,
            dhuhr = dhuhr,
            asr = asr,
            maghrib = maghrib,
            isha = isha,
            midnight = midnight,
            firstThird = firstThird,
            lastThird = lastThird,
            isOfflineEstimate = isOfflineEstimate
        )
    }

    private fun PrayerTrackingEntity.toDomain(): PrayerTracking = PrayerTracking(
        dateIso = dateIso,
        fajrDone = fajrDone,
        dhuhrDone = dhuhrDone,
        asrDone = asrDone,
        maghribDone = maghribDone,
        ishaDone = ishaDone
    )
}
