package com.turkoglu.ezanvaktiapp.domain.model

import kotlinx.datetime.LocalDate

// API'den gelen karmaşık veriyi UI'da kullanacağımız temiz hale getirilmiş sınıf.
data class PrayerTimes(
    val city: String,
    val date: LocalDate, // kotlinx-datetime kütüphanesi
    val fajr: String,    // İmsak
    val sun: String,     // Güneş
    val dhuhr: String,   // Öğle
    val asr: String,     // İkindi
    val maghrib: String, // Akşam
    val isha: String     // Yatsı
)