package com.turkoglu.ezanvaktiapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.turkoglu.ezanvaktiapp.core.domain.Result
import com.turkoglu.ezanvaktiapp.core.location.LocationProvider
import com.turkoglu.ezanvaktiapp.core.location.LocationResult
import com.turkoglu.ezanvaktiapp.core.widget.WidgetAndNotificationBridge
import com.turkoglu.ezanvaktiapp.core.widget.WidgetSnapshot
import com.turkoglu.ezanvaktiapp.data.repository.DailyReadingRepository
import com.turkoglu.ezanvaktiapp.data.repository.PreferencesRepository
import com.turkoglu.ezanvaktiapp.data.repository.ReadingConsistencySummary
import com.turkoglu.ezanvaktiapp.domain.model.NextPrayerInfo
import com.turkoglu.ezanvaktiapp.domain.model.PrayerTimes
import com.turkoglu.ezanvaktiapp.domain.repository.HadithRepository
import com.turkoglu.ezanvaktiapp.domain.repository.PrayerRepository
import com.turkoglu.ezanvaktiapp.domain.repository.QuranRepository
import com.turkoglu.ezanvaktiapp.domain.repository.TefsirRepository
import com.turkoglu.ezanvaktiapp.domain.usecase.DailySpiritualPair
import com.turkoglu.ezanvaktiapp.domain.usecase.GetDailyTefsirAndHadithUseCase
import com.turkoglu.ezanvaktiapp.domain.usecase.GetNextPrayerTimeUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

data class HomeUiState(
    val selectedCity: String = "İstanbul",
    val selectedDistrict: String = "",
    val selectedCountry: String = "Turkey",
    val displayLocationLabel: String = "İstanbul, TR",
    val cacheLocationKey: String = "İstanbul",
    val latitude: Double = 41.0082,
    val longitude: Double = 28.9784,
    val useGpsLocation: Boolean = false,
    val todayPrayerTimes: PrayerTimes? = null,
    val monthlyPrayerTimes: List<PrayerTimes> = emptyList(),
    val nextPrayerInfo: NextPrayerInfo? = null,
    val dailySpiritualPair: DailySpiritualPair? = null,
    val dailyShuffleSalt: Int = 0,
    val readingConsistency: ReadingConsistencySummary = ReadingConsistencySummary(),
    val tefsirCount: Int = 0,
    val hadithCount: Int = 0,
    val lastReadSurahNumber: Int = 1,
    val lastReadSurahName: String = "Fâtiha",
    val lastReadPage: Int = 1,
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isDetectingLocation: Boolean = false,
    val locationStatusMessage: String? = null,
    val showLocationPicker: Boolean = false,
    val isFirstLaunchLocationPrompt: Boolean = false
)

class HomeViewModel(
    private val prayerRepository: PrayerRepository,
    private val quranRepository: QuranRepository,
    private val tefsirRepository: TefsirRepository,
    private val hadithRepository: HadithRepository,
    private val dailyReadingRepository: DailyReadingRepository,
    private val preferencesRepository: PreferencesRepository,
    private val locationProvider: LocationProvider,
    private val widgetAndNotificationBridge: WidgetAndNotificationBridge,
    private val getNextPrayerTimeUseCase: GetNextPrayerTimeUseCase,
    private val getDailyTefsirAndHadithUseCase: GetDailyTefsirAndHadithUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    private val dailyShuffleSalt = MutableStateFlow(0)
    private var lastPushedSnapshot: WidgetSnapshot? = null

    init {
        viewModelScope.launch {
            quranRepository.ensureInitialized()
            tefsirRepository.ensureInitialized()
            hadithRepository.ensureInitialized()
        }

        viewModelScope.launch {
            preferencesRepository.preferences.collect { prefs ->
                val current = _state.value
                val locationChanged = current.cacheLocationKey != prefs.cacheLocationKey ||
                    current.latitude != prefs.latitude ||
                    current.longitude != prefs.longitude ||
                    current.todayPrayerTimes == null

                val shouldPromptFirstLaunch = !prefs.hasCompletedLocationSetup && !current.showLocationPicker

                _state.update {
                    it.copy(
                        selectedCity = prefs.selectedCity,
                        selectedDistrict = prefs.selectedDistrict,
                        selectedCountry = prefs.selectedCountry,
                        displayLocationLabel = prefs.displayLocationLabel,
                        cacheLocationKey = prefs.cacheLocationKey,
                        latitude = prefs.latitude,
                        longitude = prefs.longitude,
                        useGpsLocation = prefs.useGpsLocation,
                        lastReadSurahNumber = prefs.lastReadSurahNumber,
                        lastReadSurahName = prefs.lastReadSurahName,
                        lastReadPage = prefs.lastReadPage,
                        showLocationPicker = if (shouldPromptFirstLaunch) true else it.showLocationPicker,
                        isFirstLaunchLocationPrompt = if (shouldPromptFirstLaunch) true else it.isFirstLaunchLocationPrompt
                    )
                }

                if (locationChanged) {
                    loadPrayerTimes(
                        locationKey = prefs.cacheLocationKey,
                        country = prefs.selectedCountry,
                        latitude = prefs.latitude,
                        longitude = prefs.longitude,
                        forceRefresh = false
                    )
                }
            }
        }

        viewModelScope.launch {
            dailyReadingRepository.observeConsistency().collect { consistency ->
                _state.update { it.copy(readingConsistency = consistency) }
            }
        }

        viewModelScope.launch {
            combine(
                tefsirRepository.observeAllTefsirs(),
                hadithRepository.observeAllHadiths(),
                dailyShuffleSalt
            ) { tefsirs, hadiths, salt ->
                val todayDate = Clock.System.now()
                    .toLocalDateTime(TimeZone.currentSystemDefault()).date
                val pair = getDailyTefsirAndHadithUseCase(
                    date = todayDate,
                    tefsirs = tefsirs,
                    hadiths = hadiths,
                    shuffleSalt = salt
                )
                Triple(pair, Pair(tefsirs.size, hadiths.size), salt)
            }.collect { (pair, counts, salt) ->
                _state.update {
                    it.copy(
                        dailySpiritualPair = pair,
                        dailyShuffleSalt = salt,
                        tefsirCount = counts.first,
                        hadithCount = counts.second
                    )
                }
                pushWidgetSnapshot()
            }
        }

        startCountdownTicker()
    }

    fun shuffleDailyPair() {
        dailyShuffleSalt.update { it + 1 }
    }

    private fun startCountdownTicker() {
        viewModelScope.launch {
            while (isActive) {
                val today = _state.value.todayPrayerTimes
                if (today != null) {
                    val nowTime = Clock.System.now()
                        .toLocalDateTime(TimeZone.currentSystemDefault()).time
                    val next = getNextPrayerTimeUseCase(today, nowTime)
                    _state.update { it.copy(nextPrayerInfo = next) }
                }
                delay(1_000L)
            }
        }
    }

    fun refreshPrayerTimes() {
        val current = _state.value
        loadPrayerTimes(
            locationKey = current.cacheLocationKey,
            country = current.selectedCountry,
            latitude = current.latitude,
            longitude = current.longitude,
            forceRefresh = true
        )
    }

    fun selectManualCity(cityName: String) {
        preferencesRepository.setManualCity(cityName)
        _state.update {
            it.copy(
                showLocationPicker = false,
                isFirstLaunchLocationPrompt = false,
                locationStatusMessage = null
            )
        }
    }

    fun onLocationPermissionResult(granted: Boolean) {
        if (!granted) {
            _state.update {
                it.copy(
                    isDetectingLocation = false,
                    locationStatusMessage = "Konum izni verilmedi. Aşağıdaki 81 il listesinden manuel seçim yapabilirsiniz."
                )
            }
            return
        }
        detectCurrentLocationWithGps()
    }

    fun detectCurrentLocationWithGps() {
        viewModelScope.launch {
            _state.update {
                it.copy(
                    isDetectingLocation = true,
                    locationStatusMessage = "Konumunuz alınıyor..."
                )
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
                    _state.update {
                        it.copy(
                            isDetectingLocation = false,
                            showLocationPicker = false,
                            isFirstLaunchLocationPrompt = false,
                            locationStatusMessage = null
                        )
                    }
                }
                LocationResult.PermissionDenied -> {
                    _state.update {
                        it.copy(
                            isDetectingLocation = false,
                            locationStatusMessage = "Konum izni kapalı. Cihaz ayarlarından izin verebilir veya aşağıdan şehir seçebilirsiniz."
                        )
                    }
                }
                LocationResult.LocationDisabled -> {
                    _state.update {
                        it.copy(
                            isDetectingLocation = false,
                            locationStatusMessage = "Konum servisi (GPS) kapalı görünüyor. GPS'i açın veya aşağıdan şehir seçin."
                        )
                    }
                }
                is LocationResult.Error -> {
                    _state.update {
                        it.copy(
                            isDetectingLocation = false,
                            locationStatusMessage = result.message
                        )
                    }
                }
            }
        }
    }

    fun openLocationPicker() {
        _state.update {
            it.copy(
                showLocationPicker = true,
                isFirstLaunchLocationPrompt = false,
                locationStatusMessage = null
            )
        }
    }

    fun dismissLocationPicker() {
        if (_state.value.isFirstLaunchLocationPrompt) {
            preferencesRepository.markLocationSetupCompleted()
        }
        _state.update {
            it.copy(
                showLocationPicker = false,
                isFirstLaunchLocationPrompt = false,
                locationStatusMessage = null
            )
        }
    }

    private fun loadPrayerTimes(
        locationKey: String,
        country: String,
        latitude: Double,
        longitude: Double,
        forceRefresh: Boolean
    ) {
        viewModelScope.launch {
            _state.update {
                it.copy(
                    isLoading = it.todayPrayerTimes == null,
                    isRefreshing = forceRefresh
                )
            }
            when (
                val result = prayerRepository.getPrayerTimes(
                    locationKey = locationKey,
                    country = country,
                    latitude = latitude,
                    longitude = longitude,
                    forceRefresh = forceRefresh
                )
            ) {
                is Result.Success -> {
                    val nowDateTime = Clock.System.now()
                        .toLocalDateTime(TimeZone.currentSystemDefault())
                    val today = result.data.firstOrNull { it.date == nowDateTime.date }
                        ?: result.data.firstOrNull()
                    val next = today?.let { getNextPrayerTimeUseCase(it, nowDateTime.time) }
                    _state.update {
                        it.copy(
                            todayPrayerTimes = today,
                            monthlyPrayerTimes = result.data,
                            nextPrayerInfo = next,
                            isLoading = false,
                            isRefreshing = false
                        )
                    }
                    pushWidgetSnapshot()
                }
                is Result.Error -> {
                    _state.update { it.copy(isLoading = false, isRefreshing = false) }
                }
            }
        }
    }

    private fun pushWidgetSnapshot() {
        val current = _state.value
        val today = current.todayPrayerTimes ?: return
        val prefs = preferencesRepository.preferences.value
        val tefsir = current.dailySpiritualPair?.tefsir
        val verseText = tefsir?.mealText?.takeIf { it.isNotBlank() }
            ?: "Bilesiniz ki, kalpler ancak Allah'ı anmakla huzur bulur."
        val verseRef = if (tefsir != null) "${tefsir.surahName}, ${tefsir.ayahRange}" else "Ra'd Suresi, 28"

        val snapshot = WidgetSnapshot(
            displayLocation = prefs.displayLocationLabel,
            dateIso = today.date.toString(),
            fajr = today.fajr,
            sun = today.sun,
            dhuhr = today.dhuhr,
            asr = today.asr,
            maghrib = today.maghrib,
            isha = today.isha,
            dailyVerseText = verseText,
            dailyVerseRef = verseRef,
            dailyVerseSurahNumber = tefsir?.surahNumber ?: 13,
            notificationWidgetEnabled = prefs.notificationWidgetEnabled,
            showVerseOnLockScreen = prefs.showVerseOnLockScreen,
            prayerAlertsEnabled = prefs.prayerAlertsEnabled,
            prePrayerReminderEnabled = prefs.prePrayerReminderEnabled
        )
        if (snapshot == lastPushedSnapshot) return
        lastPushedSnapshot = snapshot

        viewModelScope.launch(Dispatchers.IO) {
            widgetAndNotificationBridge.syncSnapshot(snapshot)
        }
    }
}
