package com.turkoglu.ezanvaktiapp.core.domain

enum class DataError : Error {
    // Ağ Hataları (Network)
    REQUEST_TIMEOUT,      // İstek zaman aşımına uğradı
    NO_INTERNET,          // İnternet bağlantısı yok
    SERVER_ERROR,         // Sunucu 500 hatası verdi
    SERIALIZATION_ERROR,  // Gelen JSON bozuk, parse edemedik

    // Yerel Veritabanı Hataları (Local)
    DISK_FULL,            // Hafıza dolu
    UNKNOWN               // Bilinmeyen bir hata
}