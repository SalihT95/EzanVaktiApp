package com.turkoglu.ezanvaktiapp.data.local.seed

import com.turkoglu.ezanvaktiapp.domain.model.CityOption
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

object CityCatalog {
    val cities: List<CityOption> = listOf(
        // Türkiye 81 İl (Plaka / Alfabetik kolay arama için en popülerler başta, sonra 81 il)
        CityOption("İstanbul", "Istanbul", "Turkey", 41.0082, 28.9784),
        CityOption("Ankara", "Ankara", "Turkey", 39.9334, 32.8597),
        CityOption("İzmir", "Izmir", "Turkey", 38.4237, 27.1428),
        CityOption("Adana", "Adana", "Turkey", 37.0000, 35.3213),
        CityOption("Adıyaman", "Adiyaman", "Turkey", 37.7648, 38.2786),
        CityOption("Afyonkarahisar", "Afyonkarahisar", "Turkey", 38.7507, 30.5567),
        CityOption("Ağrı", "Agri", "Turkey", 39.7191, 43.0503),
        CityOption("Aksaray", "Aksaray", "Turkey", 38.3687, 34.0370),
        CityOption("Amasya", "Amasya", "Turkey", 40.6499, 35.8353),
        CityOption("Antalya", "Antalya", "Turkey", 36.8969, 30.7133),
        CityOption("Ardahan", "Ardahan", "Turkey", 41.1105, 42.7022),
        CityOption("Artvin", "Artvin", "Turkey", 41.1828, 41.8183),
        CityOption("Aydın", "Aydin", "Turkey", 37.8560, 27.8416),
        CityOption("Balıkesir", "Balikesir", "Turkey", 39.6484, 27.8826),
        CityOption("Bartın", "Bartin", "Turkey", 41.6344, 32.3375),
        CityOption("Batman", "Batman", "Turkey", 37.8812, 41.1351),
        CityOption("Bayburt", "Bayburt", "Turkey", 40.2552, 40.2249),
        CityOption("Bilecik", "Bilecik", "Turkey", 40.1451, 29.9799),
        CityOption("Bingöl", "Bingol", "Turkey", 38.8855, 40.4966),
        CityOption("Bitlis", "Bitlis", "Turkey", 38.4006, 42.1095),
        CityOption("Bolu", "Bolu", "Turkey", 40.7350, 31.6061),
        CityOption("Burdur", "Burdur", "Turkey", 37.7204, 30.2908),
        CityOption("Bursa", "Bursa", "Turkey", 40.1885, 29.0610),
        CityOption("Çanakkale", "Canakkale", "Turkey", 40.1553, 26.4142),
        CityOption("Çankırı", "Cankiri", "Turkey", 40.6013, 33.6134),
        CityOption("Çorum", "Corum", "Turkey", 40.5506, 34.9556),
        CityOption("Denizli", "Denizli", "Turkey", 37.7765, 29.0864),
        CityOption("Diyarbakır", "Diyarbakir", "Turkey", 37.9144, 40.2306),
        CityOption("Düzce", "Duzce", "Turkey", 40.8438, 31.1565),
        CityOption("Edirne", "Edirne", "Turkey", 41.6818, 26.5623),
        CityOption("Elazığ", "Elazig", "Turkey", 38.6810, 39.2264),
        CityOption("Erzincan", "Erzincan", "Turkey", 39.7500, 39.5000),
        CityOption("Erzurum", "Erzurum", "Turkey", 39.9043, 41.2679),
        CityOption("Eskişehir", "Eskisehir", "Turkey", 39.7767, 30.5206),
        CityOption("Gaziantep", "Gaziantep", "Turkey", 37.0662, 37.3833),
        CityOption("Giresun", "Giresun", "Turkey", 40.9128, 38.3895),
        CityOption("Gümüşhane", "Gumushane", "Turkey", 40.4603, 39.4814),
        CityOption("Hakkâri", "Hakkari", "Turkey", 37.5833, 43.7333),
        CityOption("Hatay", "Hatay", "Turkey", 36.2023, 36.1613),
        CityOption("Iğdır", "Igdir", "Turkey", 39.9167, 44.0333),
        CityOption("Isparta", "Isparta", "Turkey", 37.7648, 30.5566),
        CityOption("Kahramanmaraş", "Kahramanmaras", "Turkey", 37.5858, 36.9371),
        CityOption("Karabük", "Karabuk", "Turkey", 41.2061, 32.6204),
        CityOption("Karaman", "Karaman", "Turkey", 37.1759, 33.2287),
        CityOption("Kars", "Kars", "Turkey", 40.6167, 43.1000),
        CityOption("Kastamonu", "Kastamonu", "Turkey", 41.3887, 33.7827),
        CityOption("Kayseri", "Kayseri", "Turkey", 38.7312, 35.4787),
        CityOption("Kırıkkale", "Kirikkale", "Turkey", 39.8468, 33.5153),
        CityOption("Kırklareli", "Kirklareli", "Turkey", 41.7333, 27.2167),
        CityOption("Kırşehir", "Kirsehir", "Turkey", 39.1425, 34.1709),
        CityOption("Kilis", "Kilis", "Turkey", 36.7184, 37.1212),
        CityOption("Kocaeli", "Kocaeli", "Turkey", 40.8533, 29.8815),
        CityOption("Konya", "Konya", "Turkey", 37.8746, 32.4932),
        CityOption("Kütahya", "Kutahya", "Turkey", 39.4167, 29.9833),
        CityOption("Malatya", "Malatya", "Turkey", 38.3552, 38.3095),
        CityOption("Manisa", "Manisa", "Turkey", 38.6191, 27.4289),
        CityOption("Mardin", "Mardin", "Turkey", 37.3212, 40.7245),
        CityOption("Mersin", "Mersin", "Turkey", 36.8121, 34.6415),
        CityOption("Muğla", "Mugla", "Turkey", 37.2153, 28.3636),
        CityOption("Muş", "Mus", "Turkey", 38.7432, 41.5064),
        CityOption("Nevşehir", "Nevsehir", "Turkey", 38.6244, 34.7239),
        CityOption("Niğde", "Nigde", "Turkey", 37.9667, 34.6833),
        CityOption("Ordu", "Ordu", "Turkey", 40.9839, 37.8764),
        CityOption("Osmaniye", "Osmaniye", "Turkey", 37.0742, 36.2478),
        CityOption("Rize", "Rize", "Turkey", 41.0201, 40.5234),
        CityOption("Sakarya", "Sakarya", "Turkey", 40.7569, 30.3781),
        CityOption("Samsun", "Samsun", "Turkey", 41.2867, 36.3300),
        CityOption("Siirt", "Siirt", "Turkey", 37.9333, 41.9500),
        CityOption("Sinop", "Sinop", "Turkey", 42.0231, 35.1531),
        CityOption("Sivas", "Sivas", "Turkey", 39.7477, 37.0179),
        CityOption("Şanlıurfa", "Sanliurfa", "Turkey", 37.1674, 38.7955),
        CityOption("Şırnak", "Sirnak", "Turkey", 37.5164, 42.4611),
        CityOption("Tekirdağ", "Tekirdag", "Turkey", 40.9833, 27.5167),
        CityOption("Tokat", "Tokat", "Turkey", 40.3167, 36.5500),
        CityOption("Trabzon", "Trabzon", "Turkey", 41.0027, 39.7168),
        CityOption("Tunceli", "Tunceli", "Turkey", 39.1079, 39.5401),
        CityOption("Uşak", "Usak", "Turkey", 38.6823, 29.4082),
        CityOption("Van", "Van", "Turkey", 38.4942, 43.3800),
        CityOption("Yalova", "Yalova", "Turkey", 40.6500, 29.2667),
        CityOption("Yozgat", "Yozgat", "Turkey", 39.8181, 34.8147),
        CityOption("Zonguldak", "Zonguldak", "Turkey", 41.4564, 31.7987),

        // Uluslararası Önemli Şehirler
        CityOption("Mekke", "Makkah", "Saudi Arabia", 21.4225, 39.8262),
        CityOption("Medine", "Madinah", "Saudi Arabia", 24.4672, 39.6112),
        CityOption("Kudüs", "Jerusalem", "Palestine", 31.7683, 35.2137),
        CityOption("Lefkoşa", "Nicosia", "Cyprus", 35.1856, 33.3823),
        CityOption("Bakü", "Baku", "Azerbaijan", 40.4093, 49.8671),
        CityOption("Berlin", "Berlin", "Germany", 52.5200, 13.4050),
        CityOption("Londra", "London", "United Kingdom", 51.5072, -0.1276),
        CityOption("Paris", "Paris", "France", 48.8566, 2.3522),
        CityOption("Amsterdam", "Amsterdam", "Netherlands", 52.3676, 4.9041)
    )

    fun findByNameOrDefault(name: String): CityOption {
        return cities.firstOrNull {
            it.name.equals(name, ignoreCase = true) || it.apiName.equals(name, ignoreCase = true)
        } ?: cities.first()
    }

    fun findNearestCity(latitude: Double, longitude: Double): CityOption {
        return cities.minByOrNull { city ->
            haversineKm(latitude, longitude, city.latitude, city.longitude)
        } ?: cities.first()
    }

    private fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = (lat2 - lat1) * PI / 180.0
        val dLon = (lon2 - lon1) * PI / 180.0
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(lat1 * PI / 180.0) * cos(lat2 * PI / 180.0) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }
}
