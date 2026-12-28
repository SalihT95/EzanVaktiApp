package com.turkoglu.ezanvaktiapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.turkoglu.ezanvaktiapp.core.domain.Result
import com.turkoglu.ezanvaktiapp.core.location.LocationProvider
import com.turkoglu.ezanvaktiapp.core.location.LocationResult
import com.turkoglu.ezanvaktiapp.core.widget.WidgetAndNotificationBridge
import com.turkoglu.ezanvaktiapp.core.widget.WidgetSnapshot
import com.turkoglu.ezanvaktiapp.data.local.seed.CityCatalog
import com.turkoglu.ezanvaktiapp.data.repository.PreferencesRepository
import com.turkoglu.ezanvaktiapp.data.repository.UserPreferences
import com.turkoglu.ezanvaktiapp.domain.model.CityOption
import com.turkoglu.ezanvaktiapp.domain.model.PrayerName
import com.turkoglu.ezanvaktiapp.domain.model.PrayerTimes
import com.turkoglu.ezanvaktiapp.domain.model.PrayerTracking
import com.turkoglu.ezanvaktiapp.domain.model.ThemeMode
import com.turkoglu.ezanvaktiapp.domain.repository.PrayerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

data class TrackingUiState(
    val todayDateIso: String = "",
    val todayTracking: PrayerTracking = PrayerTracking(""),
    val todayPrayerTimes: PrayerTimes? = null,
    val totalPrayersCompletedLast30Days: Int = 0,
    val fullDaysCountLast30Days: Int = 0
)

class TrackingViewModel(
    private val prayerRepository: PrayerRepository,
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {

    private val todayIso: String
        get() = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date.toString()

    private val _state = MutableStateFlow(TrackingUiState(todayDateIso = todayIso))
    val state: StateFlow<TrackingUiState> = _state.asStateFlow()

    init {
        val dateIso = todayIso
        viewModelScope.launch {
            prayerRepository.observeTracking(dateIso).collect { tracking ->
                _state.update { it.copy(todayDateIso = dateIso, todayTracking = tracking) }
            }
        }
        viewModelScope.launch {
            prayerRepository.observeRecentTrackings().collect { recent ->
                val total = recent.sumOf { it.completedCount }
                val fullDays = recent.count { it.completedCount == 5 }
                _state.update {
                    it.copy(
                        totalPrayersCompletedLast30Days = total,
                        fullDaysCountLast30Days = fullDays
                    )
                }
            }
        }
        viewModelScope.launch {
            preferencesRepository.preferences.collect { prefs ->
                val result = prayerRepository.getPrayerTimes(
                    locationKey = prefs.cacheLocationKey,
                    country = prefs.selectedCountry,
                    latitude = prefs.latitude,
                    longitude = prefs.longitude
                )
                if (result is Result.Success) {
                    val todayDate = Clock.System.now()
                        .toLocalDateTime(TimeZone.currentSystemDefault()).date
                    val today = result.data.firstOrNull { it.date == todayDate }
                        ?: result.data.firstOrNull()
                    _state.update { it.copy(todayPrayerTimes = today) }
                }
            }
        }
    }

    fun togglePrayer(prayerName: PrayerName) {
        viewModelScope.launch {
            prayerRepository.togglePrayerCompleted(todayIso, prayerName)
        }
    }
}

data class SettingsUiState(
    val preferences: UserPreferences = UserPreferences(),
    val availableCities: List<CityOption> = CityCatalog.cities,
    val cachedVerifiedDays: Int = 0,
    val isSyncing: Boolean = false,
    val isDetectingLocation: Boolean = false,
    val syncMessage: String? = null
)

class SettingsViewModel(
    private val preferencesRepository: PreferencesRepository,
    private val prayerRepository: PrayerRepository,
    private val locationProvider: LocationProvider,
    private val widgetAndNotificationBridge: WidgetAndNotificationBridge
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsUiState())
    val state: StateFlow<SettingsUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            preferencesRepository.preferences.collect { prefs ->
                val count = prayerRepository.getCachedDaysCount(prefs.cacheLocationKey)
                _state.update {
                    it.copy(preferences = prefs, cachedVerifiedDays = count)
                }
            }
        }
    }

    fun setManualCity(cityName: String) {
        preferencesRepository.setManualCity(cityName)
        syncMonthlyTimes()
    }

    fun onLocationPermissionResult(granted: Boolean) {
        if (!granted) {
            _state.update {
                it.copy(
                    isDetectingLocation = false,
                    syncMessage = "Konum izni verilmedi. 81 il listesinden manuel seçim yapabilirsiniz."
                )
            }
            return
        }
        detectGpsLocation()
    }

    fun detectGpsLocation() {
        viewModelScope.launch {
            _state.update {
                it.copy(isDetectingLocation = true, syncMessage = "GPS konumu alınıyor...")
            }
            when (val result = locationProvider.getCurrentLocation()) {
                is LocationResult.Success -> {
                    val loc = result.location
                    preferencesRepository.setGpsLocation(
                        city = loc.city,
                        district = loc.district,
                        country = loc.country,
                        latitude = loc.latitude,
                        longitude = loc.longitude
                    )
                    _state.update { it.copy(isDetectingLocation = false) }
                    syncMonthlyTimes()
                }
                LocationResult.PermissionDenied -> {
                    _state.update {
                        it.copy(
                            isDetectingLocation = false,
                            syncMessage = "Konum izni kapalı. Cihaz ayarlarından izin verebilirsiniz."
                        )
                    }
                }
                LocationResult.LocationDisabled -> {
                    _state.update {
                        it.copy(
                            isDetectingLocation = false,
                            syncMessage = "GPS kapalı görünüyor. Konum servisini açıp tekrar deneyin."
                        )
                    }
                }
                is LocationResult.Error -> {
                    _state.update {
                        it.copy(
                            isDetectingLocation = false,
                            syncMessage = result.message
                        )
                    }
                }
            }
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        preferencesRepository.setThemeMode(mode)
    }

    fun setPrayerAlerts(enabled: Boolean) {
        preferencesRepository.setPrayerAlertsEnabled(enabled)
        syncWidgetsWithLatestTimes()
    }

    fun setPrePrayerReminder(enabled: Boolean) {
        preferencesRepository.setPrePrayerReminderEnabled(enabled)
        syncWidgetsWithLatestTimes()
    }

    fun setDailyQuote(enabled: Boolean) {
        preferencesRepository.setDailyQuoteEnabled(enabled)
    }

    fun setNotificationWidgetEnabled(enabled: Boolean) {
        preferencesRepository.setNotificationWidgetEnabled(enabled)
        syncWidgetsWithLatestTimes()
    }

    fun setShowVerseOnLockScreen(enabled: Boolean) {
        preferencesRepository.setShowVerseOnLockScreen(enabled)
        syncWidgetsWithLatestTimes()
    }

    private fun syncWidgetsWithLatestTimes() {
        val prefs = preferencesRepository.preferences.value
        viewModelScope.launch {
            val result = prayerRepository.getPrayerTimes(
                locationKey = prefs.cacheLocationKey,
                country = prefs.selectedCountry,
                latitude = prefs.latitude,
                longitude = prefs.longitude,
                forceRefresh = false
            )
            if (result is Result.Success) {
                val todayDate = Clock.System.now()
                    .toLocalDateTime(TimeZone.currentSystemDefault()).date
                val today = result.data.firstOrNull { it.date == todayDate } ?: result.data.firstOrNull()
                if (today != null) {
                    widgetAndNotificationBridge.syncSnapshot(
                        WidgetSnapshot(
                            displayLocation = prefs.displayLocationLabel,
                            dateIso = today.date.toString(),
                            fajr = today.fajr,
                            sun = today.sun,
                            dhuhr = today.dhuhr,
                            asr = today.asr,
                            maghrib = today.maghrib,
                            isha = today.isha,
                            notificationWidgetEnabled = prefs.notificationWidgetEnabled,
                            showVerseOnLockScreen = prefs.showVerseOnLockScreen,
                            prayerAlertsEnabled = prefs.prayerAlertsEnabled,
                            prePrayerReminderEnabled = prefs.prePrayerReminderEnabled
                        )
                    )
                }
            }
        }
    }

    fun syncMonthlyTimes() {
        val prefs = preferencesRepository.preferences.value
        viewModelScope.launch {
            _state.update { it.copy(isSyncing = true, syncMessage = null) }
            val result = prayerRepository.getPrayerTimes(
                locationKey = prefs.cacheLocationKey,
                country = prefs.selectedCountry,
                latitude = prefs.latitude,
                longitude = prefs.longitude,
                forceRefresh = true
            )
            val count = prayerRepository.getCachedDaysCount(prefs.cacheLocationKey)
            val msg = when (result) {
                is Result.Success -> {
                    val isEstimate = result.data.firstOrNull()?.isOfflineEstimate == true
                    if (isEstimate) {
                        "İnternet yok. ${prefs.displayLocationLabel} koordinatlarıyla çevrimdışı vakitler hesaplandı."
                    } else {
                        "${prefs.displayLocationLabel} için ${result.data.size} günlük Diyanet uyumlu vakit çevrimdışı kaydedildi."
                    }
                }
                is Result.Error -> "Senkronizasyon başarısız. Mevcut çevrimdışı veriler korunuyor."
            }
            _state.update {
                it.copy(
                    isSyncing = false,
                    cachedVerifiedDays = count,
                    syncMessage = msg
                )
            }
        }
    }
}
