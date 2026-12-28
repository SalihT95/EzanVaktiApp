package com.turkoglu.ezanvaktiapp.data.repository

import com.russhwolf.settings.Settings
import com.turkoglu.ezanvaktiapp.data.local.seed.CityCatalog
import com.turkoglu.ezanvaktiapp.domain.model.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class UserPreferences(
    val selectedCity: String = "İstanbul",
    val selectedDistrict: String = "",
    val selectedCountry: String = "Turkey",
    val latitude: Double = 41.0082,
    val longitude: Double = 28.9784,
    val useGpsLocation: Boolean = false,
    val hasCompletedLocationSetup: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val prayerAlertsEnabled: Boolean = true,
    val prePrayerReminderEnabled: Boolean = false,
    val dailyQuoteEnabled: Boolean = true,
    val notificationWidgetEnabled: Boolean = false,
    val showVerseOnLockScreen: Boolean = true,
    val lastReadSurahNumber: Int = 1,
    val lastReadSurahName: String = "Fâtiha",
    val lastReadPage: Int = 1,
    val readingFontScale: Float = 1.0f
) {
    val displayLocationLabel: String
        get() = if (selectedDistrict.isNotBlank()) {
            "$selectedDistrict, $selectedCity"
        } else {
            val code = when (selectedCountry) {
                "Turkey" -> "TR"
                "Saudi Arabia" -> "SA"
                "Germany" -> "DE"
                "United Kingdom" -> "UK"
                "France" -> "FR"
                "Netherlands" -> "NL"
                "Azerbaijan" -> "AZ"
                "Cyprus" -> "KKTC"
                "Palestine" -> "PS"
                else -> selectedCountry.take(2).uppercase()
            }
            "$selectedCity, $code"
        }

    val cacheLocationKey: String
        get() = if (selectedDistrict.isNotBlank()) {
            "${selectedCity}_${selectedDistrict}"
        } else {
            selectedCity
        }
}

class PreferencesRepository(
    private val settings: Settings
) {
    private val _preferences = MutableStateFlow(load())
    val preferences: StateFlow<UserPreferences> = _preferences.asStateFlow()

    private fun load(): UserPreferences {
        val themeName = settings.getString(KEY_THEME, ThemeMode.SYSTEM.name)
        val themeMode = ThemeMode.entries.firstOrNull { it.name == themeName } ?: ThemeMode.SYSTEM
        val savedCity = settings.getString(KEY_CITY, "İstanbul")
        val fallbackCity = CityCatalog.findByNameOrDefault(savedCity)
        return UserPreferences(
            selectedCity = savedCity,
            selectedDistrict = settings.getString(KEY_DISTRICT, ""),
            selectedCountry = settings.getString(KEY_COUNTRY, fallbackCity.country),
            latitude = settings.getDouble(KEY_LATITUDE, fallbackCity.latitude),
            longitude = settings.getDouble(KEY_LONGITUDE, fallbackCity.longitude),
            useGpsLocation = settings.getBoolean(KEY_USE_GPS, false),
            hasCompletedLocationSetup = settings.getBoolean(KEY_LOCATION_SETUP_DONE, false),
            themeMode = themeMode,
            prayerAlertsEnabled = settings.getBoolean(KEY_PRAYER_ALERTS, true),
            prePrayerReminderEnabled = settings.getBoolean(KEY_PRE_REMINDER, false),
            dailyQuoteEnabled = settings.getBoolean(KEY_DAILY_QUOTE, true),
            notificationWidgetEnabled = settings.getBoolean(KEY_NOTIFICATION_WIDGET, false),
            showVerseOnLockScreen = settings.getBoolean(KEY_LOCK_SCREEN_VERSE, true),
            lastReadSurahNumber = settings.getInt(KEY_LAST_SURAH_NUM, 1),
            lastReadSurahName = settings.getString(KEY_LAST_SURAH_NAME, "Fâtiha"),
            lastReadPage = settings.getInt(KEY_LAST_PAGE, 1),
            readingFontScale = settings.getFloat(KEY_FONT_SCALE, 1.0f)
        )
    }

    fun setManualCity(cityName: String) {
        val city = CityCatalog.findByNameOrDefault(cityName)
        settings.putString(KEY_CITY, city.name)
        settings.putString(KEY_DISTRICT, "")
        settings.putString(KEY_COUNTRY, city.country)
        settings.putDouble(KEY_LATITUDE, city.latitude)
        settings.putDouble(KEY_LONGITUDE, city.longitude)
        settings.putBoolean(KEY_USE_GPS, false)
        settings.putBoolean(KEY_LOCATION_SETUP_DONE, true)
        _preferences.value = _preferences.value.copy(
            selectedCity = city.name,
            selectedDistrict = "",
            selectedCountry = city.country,
            latitude = city.latitude,
            longitude = city.longitude,
            useGpsLocation = false,
            hasCompletedLocationSetup = true
        )
    }

    fun setGpsLocation(
        city: String,
        district: String,
        country: String,
        latitude: Double,
        longitude: Double
    ) {
        settings.putString(KEY_CITY, city)
        settings.putString(KEY_DISTRICT, district)
        settings.putString(KEY_COUNTRY, country)
        settings.putDouble(KEY_LATITUDE, latitude)
        settings.putDouble(KEY_LONGITUDE, longitude)
        settings.putBoolean(KEY_USE_GPS, true)
        settings.putBoolean(KEY_LOCATION_SETUP_DONE, true)
        _preferences.value = _preferences.value.copy(
            selectedCity = city,
            selectedDistrict = district,
            selectedCountry = country,
            latitude = latitude,
            longitude = longitude,
            useGpsLocation = true,
            hasCompletedLocationSetup = true
        )
    }

    fun markLocationSetupCompleted() {
        settings.putBoolean(KEY_LOCATION_SETUP_DONE, true)
        _preferences.value = _preferences.value.copy(hasCompletedLocationSetup = true)
    }

    fun setThemeMode(mode: ThemeMode) {
        settings.putString(KEY_THEME, mode.name)
        _preferences.value = _preferences.value.copy(themeMode = mode)
    }

    fun setPrayerAlertsEnabled(enabled: Boolean) {
        settings.putBoolean(KEY_PRAYER_ALERTS, enabled)
        _preferences.value = _preferences.value.copy(prayerAlertsEnabled = enabled)
    }

    fun setPrePrayerReminderEnabled(enabled: Boolean) {
        settings.putBoolean(KEY_PRE_REMINDER, enabled)
        _preferences.value = _preferences.value.copy(prePrayerReminderEnabled = enabled)
    }

    fun setDailyQuoteEnabled(enabled: Boolean) {
        settings.putBoolean(KEY_DAILY_QUOTE, enabled)
        _preferences.value = _preferences.value.copy(dailyQuoteEnabled = enabled)
    }

    fun setNotificationWidgetEnabled(enabled: Boolean) {
        settings.putBoolean(KEY_NOTIFICATION_WIDGET, enabled)
        _preferences.value = _preferences.value.copy(notificationWidgetEnabled = enabled)
    }

    fun setShowVerseOnLockScreen(enabled: Boolean) {
        settings.putBoolean(KEY_LOCK_SCREEN_VERSE, enabled)
        _preferences.value = _preferences.value.copy(showVerseOnLockScreen = enabled)
    }

    fun updateQuranProgress(surahNumber: Int, surahName: String, page: Int) {
        settings.putInt(KEY_LAST_SURAH_NUM, surahNumber)
        settings.putString(KEY_LAST_SURAH_NAME, surahName)
        settings.putInt(KEY_LAST_PAGE, page.coerceIn(1, 604))
        _preferences.value = _preferences.value.copy(
            lastReadSurahNumber = surahNumber,
            lastReadSurahName = surahName,
            lastReadPage = page.coerceIn(1, 604)
        )
    }

    fun setReadingFontScale(scale: Float) {
        val clamped = scale.coerceIn(0.85f, 1.45f)
        settings.putFloat(KEY_FONT_SCALE, clamped)
        _preferences.value = _preferences.value.copy(readingFontScale = clamped)
    }

    private companion object {
        const val KEY_CITY = "selected_city"
        const val KEY_DISTRICT = "selected_district"
        const val KEY_COUNTRY = "selected_country"
        const val KEY_LATITUDE = "selected_latitude"
        const val KEY_LONGITUDE = "selected_longitude"
        const val KEY_USE_GPS = "use_gps_location"
        const val KEY_LOCATION_SETUP_DONE = "location_setup_done"
        const val KEY_THEME = "theme_mode"
        const val KEY_PRAYER_ALERTS = "prayer_alerts"
        const val KEY_PRE_REMINDER = "pre_prayer_reminder"
        const val KEY_DAILY_QUOTE = "daily_quote"
        const val KEY_NOTIFICATION_WIDGET = "notification_widget_enabled"
        const val KEY_LOCK_SCREEN_VERSE = "show_verse_on_lock_screen"
        const val KEY_LAST_SURAH_NUM = "last_read_surah_num"
        const val KEY_LAST_SURAH_NAME = "last_read_surah_name"
        const val KEY_LAST_PAGE = "last_read_page"
        const val KEY_FONT_SCALE = "reading_font_scale"
    }
}
