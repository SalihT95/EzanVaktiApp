package com.turkoglu.ezanvaktiapp.domain.model

import kotlinx.datetime.LocalDate

data class PrayerTimes(
    val city: String,
    val country: String = "Turkey",
    val date: LocalDate,
    val hijriDate: String = "",
    val fajr: String,    // İmsak / Sabah
    val sun: String,     // Güneş
    val dhuhr: String,   // Öğle
    val asr: String,     // İkindi
    val maghrib: String, // Akşam
    val isha: String,    // Yatsı
    val midnight: String = "",
    val firstThird: String = "",
    val lastThird: String = "",
    val isOfflineEstimate: Boolean = false
) {
    /** İşrak / Duhâ (Kuşluk) başlangıcı: Güneş doğduktan ~45 dk sonra */
    val ishraqStart: String
        get() = shiftTimeMinutes(sun, 45)

    /** Öğle öncesi İstivâ kerahat başlangıcı: Öğleden ~45 dk önce */
    val kerahatStart: String
        get() = shiftTimeMinutes(dhuhr, -45)

    /** İşrak / Duhâ aralığı */
    val duhaRange: String
        get() = "$ishraqStart - $kerahatStart"

    /** İstivâ Kerahat aralığı */
    val kerahatRange: String
        get() = "$kerahatStart - $dhuhr"

    /** Evvâbîn namazı aralığı: Akşam ile Yatsı arası */
    val evvabinRange: String
        get() = "$maghrib - $isha"

    /** Gece Yarısı (Nısf-ı Leyl) */
    val midnightDisplay: String
        get() = midnight.ifBlank { computeNightFraction(maghrib, fajr, 0.5) }

    /** Teheccüd / Seher başlangıcı (Gecenin son üçte biri) */
    val teheccudStart: String
        get() = lastThird.ifBlank { computeNightFraction(maghrib, fajr, 2.0 / 3.0) }

    /** Teheccüd aralığı */
    val teheccudRange: String
        get() = "$teheccudStart - $fajr"

    /** Gecenin ilk üçte biri */
    val firstThirdDisplay: String
        get() = firstThird.ifBlank { computeNightFraction(maghrib, fajr, 1.0 / 3.0) }
}

private fun parseMinutes(hhMm: String): Int? {
    val clean = hhMm.substringBefore(" ").trim()
    val parts = clean.split(":")
    if (parts.size < 2) return null
    val h = parts[0].toIntOrNull() ?: return null
    val m = parts[1].toIntOrNull() ?: return null
    return h * 60 + m
}

private fun formatMinutes(totalMinutes: Int): String {
    val normalized = ((totalMinutes % 1440) + 1440) % 1440
    val h = normalized / 60
    val m = normalized % 60
    return "${h.toString().padStart(2, '0')}:${m.toString().padStart(2, '0')}"
}

private fun shiftTimeMinutes(hhMm: String, deltaMinutes: Int): String {
    val base = parseMinutes(hhMm) ?: return "--:--"
    return formatMinutes(base + deltaMinutes)
}

private fun computeNightFraction(maghrib: String, fajr: String, fraction: Double): String {
    val start = parseMinutes(maghrib) ?: return "--:--"
    val endRaw = parseMinutes(fajr) ?: return "--:--"
    val end = if (endRaw <= start) endRaw + 1440 else endRaw
    val duration = end - start
    return formatMinutes(start + (duration * fraction).toInt())
}

enum class PrayerName(val displayName: String) {
    FAJR("İmsak"),
    SUN("Güneş"),
    DHUHR("Öğle"),
    ASR("İkindi"),
    MAGHRIB("Akşam"),
    ISHA("Yatsı")
}

data class NextPrayerInfo(
    val prayerName: PrayerName,
    val prayerTime: String,
    val remainingHours: Int,
    val remainingMinutes: Int,
    val remainingSeconds: Int
) {
    val formattedCountdown: String
        get() = "${remainingHours.toString().padStart(2, '0')}:" +
            "${remainingMinutes.toString().padStart(2, '0')}:" +
            remainingSeconds.toString().padStart(2, '0')
}

data class CityOption(
    val name: String,
    val apiName: String,
    val country: String,
    val latitude: Double,
    val longitude: Double
)
