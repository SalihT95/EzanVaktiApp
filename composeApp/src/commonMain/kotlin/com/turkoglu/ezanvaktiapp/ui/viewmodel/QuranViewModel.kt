package com.turkoglu.ezanvaktiapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.turkoglu.ezanvaktiapp.core.domain.DataError
import com.turkoglu.ezanvaktiapp.core.domain.Result
import com.turkoglu.ezanvaktiapp.data.repository.PreferencesRepository
import com.turkoglu.ezanvaktiapp.domain.model.Ayah
import com.turkoglu.ezanvaktiapp.domain.model.Surah
import com.turkoglu.ezanvaktiapp.domain.repository.QuranRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class QuranUiState(
    val allSurahs: List<Surah> = emptyList(),
    val searchQuery: String = "",
    val offlineOnlyFilter: Boolean = false,
    val selectedSurah: Surah? = null,
    val ayahs: List<Ayah> = emptyList(),
    val isLoadingAyahs: Boolean = false,
    val errorMessage: String? = null,
    val fontScale: Float = 1.0f,
    val lastReadSurahNumber: Int = 1,
    val lastReadPage: Int = 1,
    val markedAsReadMessage: String? = null
) {
    val filteredSurahs: List<Surah>
        get() = allSurahs.filter { surah ->
            val matchesOffline = !offlineOnlyFilter || surah.isOfflineAvailable
            val q = searchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                surah.turkishName.contains(q, ignoreCase = true) ||
                surah.meaning.contains(q, ignoreCase = true) ||
                surah.number.toString() == q
            matchesOffline && matchesQuery
        }

    val offlineSurahCount: Int
        get() = allSurahs.count { it.isOfflineAvailable }
}

class QuranViewModel(
    private val quranRepository: QuranRepository,
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {

    private val _state = MutableStateFlow(QuranUiState())
    val state: StateFlow<QuranUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            quranRepository.ensureInitialized()
        }
        viewModelScope.launch {
            quranRepository.observeAllSurahs().collect { surahs ->
                _state.update { current ->
                    val updatedSelected = current.selectedSurah?.let { sel ->
                        surahs.firstOrNull { it.number == sel.number } ?: sel
                    }
                    current.copy(allSurahs = surahs, selectedSurah = updatedSelected)
                }
            }
        }
        viewModelScope.launch {
            preferencesRepository.preferences.collect { prefs ->
                _state.update {
                    it.copy(
                        fontScale = prefs.readingFontScale,
                        lastReadSurahNumber = prefs.lastReadSurahNumber,
                        lastReadPage = prefs.lastReadPage
                    )
                }
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _state.update { it.copy(searchQuery = query) }
    }

    fun toggleOfflineOnlyFilter() {
        _state.update { it.copy(offlineOnlyFilter = !it.offlineOnlyFilter) }
    }

    fun openSurah(surahNumber: Int) {
        val surah = _state.value.allSurahs.firstOrNull { it.number == surahNumber }
        _state.update {
            it.copy(
                selectedSurah = surah,
                ayahs = emptyList(),
                isLoadingAyahs = true,
                errorMessage = null,
                markedAsReadMessage = null
            )
        }
        viewModelScope.launch {
            when (val result = quranRepository.loadSurahAyahs(surahNumber)) {
                is Result.Success -> {
                    val resolvedSurah = _state.value.allSurahs.firstOrNull { it.number == surahNumber }
                    _state.update {
                        it.copy(
                            selectedSurah = resolvedSurah ?: it.selectedSurah,
                            ayahs = result.data,
                            isLoadingAyahs = false,
                            errorMessage = null
                        )
                    }
                }
                is Result.Error -> {
                    val message = when (result.error) {
                        DataError.NO_INTERNET ->
                            "Bu sure henüz çevrimdışı önbelleğe indirilmemiş. İnternet bağlantısı olduğunda bir kez açmanız yeterlidir; sonrasında internetsiz okuyabilirsiniz."
                        DataError.REQUEST_TIMEOUT ->
                            "İstek zaman aşımına uğradı. Lütfen tekrar deneyin."
                        else ->
                            "Sure yüklenirken bir hata oluştu. Lütfen tekrar deneyin."
                    }
                    _state.update {
                        it.copy(isLoadingAyahs = false, errorMessage = message)
                    }
                }
            }
        }
    }

    fun markCurrentSurahAsRead() {
        val surah = _state.value.selectedSurah ?: return
        val lastPage = _state.value.ayahs.lastOrNull()?.page ?: _state.value.lastReadPage
        preferencesRepository.updateQuranProgress(surah.number, surah.turkishName, lastPage)
        _state.update {
            it.copy(markedAsReadMessage = "${surah.turkishName} Suresi okundu olarak kaydedildi.")
        }
    }

    fun increaseFontScale() {
        preferencesRepository.setReadingFontScale(_state.value.fontScale + 0.1f)
    }

    fun decreaseFontScale() {
        preferencesRepository.setReadingFontScale(_state.value.fontScale - 0.1f)
    }
}
