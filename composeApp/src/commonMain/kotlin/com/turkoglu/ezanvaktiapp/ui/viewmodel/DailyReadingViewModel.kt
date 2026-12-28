package com.turkoglu.ezanvaktiapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.turkoglu.ezanvaktiapp.data.local.seed.DailyReadingAyahSeed
import com.turkoglu.ezanvaktiapp.data.repository.DailyReadingRepository
import com.turkoglu.ezanvaktiapp.data.repository.PreferencesRepository
import com.turkoglu.ezanvaktiapp.data.repository.ReadingConsistencySummary
import com.turkoglu.ezanvaktiapp.domain.model.Ayah
import com.turkoglu.ezanvaktiapp.domain.repository.HadithRepository
import com.turkoglu.ezanvaktiapp.domain.repository.TefsirRepository
import com.turkoglu.ezanvaktiapp.domain.usecase.DailySpiritualPair
import com.turkoglu.ezanvaktiapp.domain.usecase.GetDailyTefsirAndHadithUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

data class DailyReadingUiState(
    val pair: DailySpiritualPair? = null,
    val ayahs: List<Ayah> = emptyList(),
    val consistency: ReadingConsistencySummary = ReadingConsistencySummary(),
    val fontScale: Float = 1.0f,
    val selectedTabIndex: Int = 0
)

class DailyReadingViewModel(
    private val tefsirRepository: TefsirRepository,
    private val hadithRepository: HadithRepository,
    private val dailyReadingRepository: DailyReadingRepository,
    private val preferencesRepository: PreferencesRepository,
    private val getDailyTefsirAndHadithUseCase: GetDailyTefsirAndHadithUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(DailyReadingUiState())
    val state: StateFlow<DailyReadingUiState> = _state.asStateFlow()

    private val shuffleSalt = MutableStateFlow(0)

    init {
        viewModelScope.launch {
            tefsirRepository.ensureInitialized()
            hadithRepository.ensureInitialized()
        }

        viewModelScope.launch {
            combine(
                tefsirRepository.observeAllTefsirs(),
                hadithRepository.observeAllHadiths(),
                dailyReadingRepository.observeConsistency(),
                preferencesRepository.preferences,
                shuffleSalt
            ) { tefsirs, hadiths, consistency, prefs, salt ->
                val todayDate = Clock.System.now()
                    .toLocalDateTime(TimeZone.currentSystemDefault()).date
                val pair = getDailyTefsirAndHadithUseCase(
                    date = todayDate,
                    tefsirs = tefsirs,
                    hadiths = hadiths,
                    shuffleSalt = salt
                )
                val ayahs = pair?.let {
                    DailyReadingAyahSeed.getAyahsForTefsir(
                        tefsirId = it.tefsir.id,
                        surahNumber = it.tefsir.surahNumber
                    )
                }.orEmpty()

                DailyReadingUiState(
                    pair = pair,
                    ayahs = ayahs,
                    consistency = consistency,
                    fontScale = prefs.readingFontScale,
                    selectedTabIndex = _state.value.selectedTabIndex
                )
            }.collect { next ->
                _state.value = next
            }
        }
    }

    fun applyInitialShuffleSalt(salt: Int) {
        shuffleSalt.value = salt
    }

    fun shuffleNextTopic() {
        shuffleSalt.update { it + 1 }
    }

    fun selectTab(index: Int) {
        _state.update { it.copy(selectedTabIndex = index.coerceIn(0, 2)) }
    }

    fun toggleTodayCompleted() {
        val tefsirId = _state.value.pair?.tefsir?.id ?: return
        val currentlyCompleted = _state.value.consistency.isTodayCompleted
        viewModelScope.launch {
            dailyReadingRepository.setTodayCompleted(tefsirId, !currentlyCompleted)
        }
    }

    fun toggleTefsirFavorite() {
        val tefsir = _state.value.pair?.tefsir ?: return
        viewModelScope.launch {
            tefsirRepository.toggleFavorite(tefsir.id, !tefsir.isFavorite)
        }
    }

    fun toggleHadithFavorite() {
        val hadith = _state.value.pair?.relatedHadith ?: return
        viewModelScope.launch {
            hadithRepository.toggleFavorite(hadith.id, !hadith.isFavorite)
        }
    }

    fun increaseFontScale() {
        preferencesRepository.setReadingFontScale(_state.value.fontScale + 0.1f)
    }

    fun decreaseFontScale() {
        preferencesRepository.setReadingFontScale(_state.value.fontScale - 0.1f)
    }
}
