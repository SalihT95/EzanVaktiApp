package com.turkoglu.ezanvaktiapp.domain.usecase

import com.turkoglu.ezanvaktiapp.domain.model.NextPrayerInfo
import com.turkoglu.ezanvaktiapp.domain.model.PrayerName
import com.turkoglu.ezanvaktiapp.domain.model.PrayerTimes
import kotlinx.datetime.LocalTime

class GetNextPrayerTimeUseCase {

    operator fun invoke(
        prayerTimes: PrayerTimes,
        currentTime: LocalTime
    ): NextPrayerInfo {
        val currentTotalSeconds =
            currentTime.hour * 3600 + currentTime.minute * 60 + currentTime.second

        val schedule = listOf(
            PrayerName.FAJR to prayerTimes.fajr,
            PrayerName.SUN to prayerTimes.sun,
            PrayerName.DHUHR to prayerTimes.dhuhr,
            PrayerName.ASR to prayerTimes.asr,
            PrayerName.MAGHRIB to prayerTimes.maghrib,
            PrayerName.ISHA to prayerTimes.isha
        )

        for ((name, timeStr) in schedule) {
            val targetSeconds = parseTimeToSeconds(timeStr) ?: continue
            if (targetSeconds > currentTotalSeconds) {
                val diff = targetSeconds - currentTotalSeconds
                return buildInfo(name, timeStr, diff)
            }
        }

        // All prayers for today passed -> next is tomorrow's Fajr
        val fajrSeconds = parseTimeToSeconds(prayerTimes.fajr) ?: (5 * 3600)
        val secondsUntilMidnight = 24 * 3600 - currentTotalSeconds
        val diff = secondsUntilMidnight + fajrSeconds
        return buildInfo(PrayerName.FAJR, prayerTimes.fajr, diff)
    }

    private fun buildInfo(name: PrayerName, timeStr: String, diffSeconds: Int): NextPrayerInfo {
        val safeDiff = diffSeconds.coerceAtLeast(0)
        val hours = safeDiff / 3600
        val minutes = (safeDiff % 3600) / 60
        val seconds = safeDiff % 60
        return NextPrayerInfo(
            prayerName = name,
            prayerTime = timeStr,
            remainingHours = hours,
            remainingMinutes = minutes,
            remainingSeconds = seconds
        )
    }

    private fun parseTimeToSeconds(time: String): Int? {
        val clean = time.substringBefore(" ").trim()
        val parts = clean.split(":")
        if (parts.size < 2) return null
        val h = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        return h * 3600 + m * 60
    }
}
