package com.turkoglu.ezanvaktiapp.data.local

import com.turkoglu.ezanvaktiapp.domain.model.CityOption
import com.turkoglu.ezanvaktiapp.domain.model.PrayerTimes
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.offsetAt
import kotlinx.datetime.toInstant
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

/**
 * Pure Kotlin astronomical prayer time calculator (Diyanet / Turkey method: Fajr 18°, Isha 17°).
 * Uses dynamic device timezone (DST-aware) when no explicit timezone offset is provided.
 */
object OfflinePrayerTimeCalculator {

    private const val FAJR_ANGLE = 18.0
    private const val ISHA_ANGLE = 17.0
    private const val SUNRISE_ANGLE = 0.833

    fun calculateForDate(
        city: CityOption,
        date: LocalDate,
        timezoneOffsetHours: Double? = null
    ): PrayerTimes {
        val offsetHours = timezoneOffsetHours ?: resolveTimezoneOffsetHours(date, city.country)
        val jd = julianDate(date.year, date.monthNumber, date.dayOfMonth)
        val d = jd - 2451545.0

        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2 * g))
        val e = 23.439 - 0.00000036 * d

        val ra = atan2Deg(cosDeg(e) * sinDeg(l), cosDeg(l)) / 15.0
        val decl = asinDeg(sinDeg(e) * sinDeg(l))
        val eqTime = q / 15.0 - fixHour(ra)

        val dhuhr = fixHour(12.0 + offsetHours - city.longitude / 15.0 - eqTime)
        val sunrise = dhuhr - hourAngle(SUNRISE_ANGLE, city.latitude, decl)
        val maghrib = dhuhr + hourAngle(SUNRISE_ANGLE, city.latitude, decl)
        val fajr = dhuhr - hourAngle(FAJR_ANGLE, city.latitude, decl)
        val isha = dhuhr + hourAngle(ISHA_ANGLE, city.latitude, decl)
        val asr = dhuhr + asrTimeOffset(city.latitude, decl)

        val fajrAdj = fixHour(fajr)
        val maghribAdj = fixHour(maghrib + 7.0 / 60.0)
        val nightDuration = fixHour(fajrAdj - maghribAdj)
        val midnight = fixHour(maghribAdj + nightDuration * 0.5)
        val firstThird = fixHour(maghribAdj + nightDuration / 3.0)
        val lastThird = fixHour(maghribAdj + nightDuration * 2.0 / 3.0)

        // Diyanet temkin adjustments (minutes)
        return PrayerTimes(
            city = city.name,
            country = city.country,
            date = date,
            hijriDate = "",
            fajr = formatHours(fajrAdj),
            sun = formatHours(sunrise - 5.0 / 60.0),
            dhuhr = formatHours(dhuhr + 5.0 / 60.0),
            asr = formatHours(asr + 4.0 / 60.0),
            maghrib = formatHours(maghribAdj),
            isha = formatHours(isha),
            midnight = formatHours(midnight),
            firstThird = formatHours(firstThird),
            lastThird = formatHours(lastThird),
            isOfflineEstimate = true
        )
    }

    fun calculateForMonth(city: CityOption, year: Int, month: Int): List<PrayerTimes> {
        return calculateForMonth(
            cityName = city.name,
            country = city.country,
            latitude = city.latitude,
            longitude = city.longitude,
            year = year,
            month = month
        )
    }

    fun calculateForMonth(
        cityName: String,
        country: String,
        latitude: Double,
        longitude: Double,
        year: Int,
        month: Int
    ): List<PrayerTimes> {
        val option = CityOption(
            name = cityName,
            apiName = cityName,
            country = country,
            latitude = latitude,
            longitude = longitude
        )
        val daysInMonth = when (month) {
            1, 3, 5, 7, 8, 10, 12 -> 31
            4, 6, 9, 11 -> 30
            2 -> if ((year % 4 == 0 && year % 100 != 0) || year % 400 == 0) 29 else 28
            else -> 30
        }
        return (1..daysInMonth).map { day ->
            calculateForDate(option, LocalDate(year, month, day))
        }
    }

    private fun resolveTimezoneOffsetHours(date: LocalDate, country: String): Double {
        return try {
            val tz = when (country) {
                "Turkey" -> TimeZone.of("Europe/Istanbul")
                "Saudi Arabia" -> TimeZone.of("Asia/Riyadh")
                "Azerbaijan" -> TimeZone.of("Asia/Baku")
                "Germany" -> TimeZone.of("Europe/Berlin")
                "France" -> TimeZone.of("Europe/Paris")
                "Netherlands" -> TimeZone.of("Europe/Amsterdam")
                "United Kingdom" -> TimeZone.of("Europe/London")
                else -> TimeZone.currentSystemDefault()
            }
            val noon = LocalDateTime(date.year, date.monthNumber, date.dayOfMonth, 12, 0)
            tz.offsetAt(noon.toInstant(tz)).totalSeconds / 3600.0
        } catch (_: Exception) {
            val tz = TimeZone.currentSystemDefault()
            val noon = LocalDateTime(date.year, date.monthNumber, date.dayOfMonth, 12, 0)
            tz.offsetAt(noon.toInstant(tz)).totalSeconds / 3600.0
        }
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun hourAngle(angle: Double, lat: Double, decl: Double): Double {
        val numerator = -sinDeg(angle) - sinDeg(lat) * sinDeg(decl)
        val denominator = cosDeg(lat) * cosDeg(decl)
        val clamped = (numerator / denominator).coerceIn(-0.9999, 0.9999)
        return acosDeg(clamped) / 15.0
    }

    private fun asrTimeOffset(lat: Double, decl: Double): Double {
        val shadowRatio = 1.0 // Shafi / Diyanet standard
        val angle = -atanDeg(1.0 / (shadowRatio + tanDeg(abs(lat - decl))))
        val numerator = sinDeg(-angle) - sinDeg(lat) * sinDeg(decl)
        val denominator = cosDeg(lat) * cosDeg(decl)
        val clamped = (numerator / denominator).coerceIn(-0.9999, 0.9999)
        return acosDeg(clamped) / 15.0
    }

    private fun formatHours(hours: Double): String {
        val normalized = fixHour(hours + 0.5 / 60.0)
        val h = floor(normalized).toInt().coerceIn(0, 23)
        val m = floor((normalized - h) * 60.0).toInt().coerceIn(0, 59)
        return "${h.toString().padStart(2, '0')}:${m.toString().padStart(2, '0')}"
    }

    private fun fixAngle(a: Double): Double {
        var result = a - 360.0 * floor(a / 360.0)
        if (result < 0) result += 360.0
        return result
    }

    private fun fixHour(h: Double): Double {
        var result = h - 24.0 * floor(h / 24.0)
        if (result < 0) result += 24.0
        return result
    }

    private fun degToRad(d: Double) = d * PI / 180.0
    private fun radToDeg(r: Double) = r * 180.0 / PI
    private fun sinDeg(d: Double) = sin(degToRad(d))
    private fun cosDeg(d: Double) = cos(degToRad(d))
    private fun tanDeg(d: Double) = tan(degToRad(d))
    private fun asinDeg(x: Double) = radToDeg(asin(x))
    private fun acosDeg(x: Double) = radToDeg(acos(x))
    private fun atanDeg(x: Double) = radToDeg(atan(x))
    private fun atan2Deg(y: Double, x: Double) = radToDeg(atan2(y, x))
}
