package com.turkoglu.ezanvaktiapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.turkoglu.ezanvaktiapp.core.domain.Result
import com.turkoglu.ezanvaktiapp.data.repository.PreferencesRepository
import com.turkoglu.ezanvaktiapp.domain.model.Ayah
import com.turkoglu.ezanvaktiapp.domain.model.Surah
import com.turkoglu.ezanvaktiapp.domain.model.Tefsir
import com.turkoglu.ezanvaktiapp.domain.repository.QuranRepository
import com.turkoglu.ezanvaktiapp.domain.repository.TefsirRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TefsirUiState(
    val selectedTab: Int = 0, // 0 = Konulu Tefsirler (40), 1 = 114 Sure (el-Muhtasar)
    val allTefsirs: List<Tefsir> = emptyList(),
    val allSurahs: List<Surah> = emptyList(),
    val searchQuery: String = "",
    val onlyFavorites: Boolean = false,
    val surahFilter: Int? = null,
    val selectedTefsir: Tefsir? = null,
    val selectedSurah: Surah? = null,
    val selectedSurahAyahs: List<Ayah> = emptyList(),
    val surahAyahSearchQuery: String = "",
    val isLoadingSurahTefsir: Boolean = false,
    val fontScale: Float = 1.0f
) {
    val filteredTefsirs: List<Tefsir>
        get() = allTefsirs.filter { item ->
            val matchesFav = !onlyFavorites || item.isFavorite
            val matchesSurah = surahFilter == null || item.surahNumber == surahFilter
            val q = searchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                item.surahName.contains(q, ignoreCase = true) ||
                item.title.contains(q, ignoreCase = true) ||
                item.tefsirText.contains(q, ignoreCase = true) ||
                item.mealText.contains(q, ignoreCase = true)
            matchesFav && matchesSurah && matchesQuery
        }

    val filteredSurahs: List<Surah>
        get() {
            val q = searchQuery.trim()
            if (q.isEmpty()) return allSurahs
            return allSurahs.filter { surah ->
                surah.turkishName.contains(q, ignoreCase = true) ||
                    surah.meaning.contains(q, ignoreCase = true) ||
                    surah.arabicName.contains(q, ignoreCase = true) ||
                    surah.number.toString() == q
            }
        }

    val filteredSurahAyahs: List<Ayah>
        get() {
            val q = surahAyahSearchQuery.trim()
            if (q.isEmpty()) return selectedSurahAyahs
            return selectedSurahAyahs.filter { ayah ->
                ayah.numberInSurah.toString() == q ||
                    ayah.turkishText.contains(q, ignoreCase = true) ||
                    ayah.tefsirText.contains(q, ignoreCase = true)
            }
        }
}

class TefsirViewModel(
    private val tefsirRepository: TefsirRepository,
    private val quranRepository: QuranRepository,
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {

    private val _state = MutableStateFlow(TefsirUiState())
    val state: StateFlow<TefsirUiState> = _state.asStateFlow()

    private var observeSurahJob: Job? = null

    init {
        viewModelScope.launch {
            tefsirRepository.ensureInitialized()
            quranRepository.ensureInitialized()
        }
        viewModelScope.launch {
            tefsirRepository.observeAllTefsirs().collect { list ->
                _state.update { current ->
                    val updatedSelected = current.selectedTefsir?.let { sel ->
                        list.firstOrNull { it.id == sel.id } ?: sel
                    }
                    current.copy(allTefsirs = list, selectedTefsir = updatedSelected)
                }
            }
        }
        viewModelScope.launch {
            quranRepository.observeAllSurahs().collect { surahs ->
                _state.update { current ->
                    val updatedSurah = current.selectedSurah?.let { sel ->
                        surahs.firstOrNull { it.number == sel.number } ?: sel
                    }
                    current.copy(allSurahs = surahs, selectedSurah = updatedSurah)
                }
            }
        }
        viewModelScope.launch {
            preferencesRepository.preferences.collect { prefs ->
                _state.update { it.copy(fontScale = prefs.readingFontScale) }
            }
        }
    }

    fun selectTab(tabIndex: Int) {
        _state.update { it.copy(selectedTab = tabIndex.coerceIn(0, 1)) }
    }

    fun updateSearchQuery(query: String) {
        _state.update { it.copy(searchQuery = query) }
    }

    fun updateSurahAyahSearchQuery(query: String) {
        _state.update { it.copy(surahAyahSearchQuery = query) }
    }

    fun toggleOnlyFavorites() {
        _state.update { it.copy(onlyFavorites = !it.onlyFavorites) }
    }

    fun setSurahFilter(surahNumber: Int?) {
        _state.update { it.copy(surahFilter = surahNumber) }
    }

    fun selectTefsir(id: Int) {
        val found = _state.value.allTefsirs.firstOrNull { it.id == id }
        if (found != null) {
            _state.update { it.copy(selectedTefsir = found) }
        } else {
            viewModelScope.launch {
                val loaded = tefsirRepository.getTefsirById(id)
                _state.update { it.copy(selectedTefsir = loaded) }
            }
        }
    }

    fun openSurahTefsir(surahNumber: Int) {
        val surah = _state.value.allSurahs.firstOrNull { it.number == surahNumber }
        _state.update {
            it.copy(
                selectedSurah = surah,
                surahAyahSearchQuery = "",
                isLoadingSurahTefsir = true
            )
        }

        observeSurahJob?.cancel()
        observeSurahJob = viewModelScope.launch {
            quranRepository.observeAyahs(surahNumber).collect { ayahs ->
                if (ayahs.isNotEmpty()) {
                    _state.update { current ->
                        current.copy(
                            selectedSurah = current.selectedSurah
                                ?: current.allSurahs.firstOrNull { it.number == surahNumber },
                            selectedSurahAyahs = ayahs,
                            isLoadingSurahTefsir = false
                        )
                    }
                }
            }
        }

        viewModelScope.launch {
            when (val res = quranRepository.loadSurahAyahs(surahNumber)) {
                is Result.Success -> {
                    _state.update { current ->
                        current.copy(
                            selectedSurah = current.selectedSurah
                                ?: current.allSurahs.firstOrNull { it.number == surahNumber },
                            selectedSurahAyahs = res.data,
                            isLoadingSurahTefsir = false
                        )
                    }
                }
                is Result.Error -> {
                    _state.update { it.copy(isLoadingSurahTefsir = false) }
                }
            }
        }
    }

    fun toggleFavorite(tefsir: Tefsir) {
        viewModelScope.launch {
            tefsirRepository.toggleFavorite(tefsir.id, !tefsir.isFavorite)
        }
    }

    fun increaseFontScale() {
        preferencesRepository.setReadingFontScale(_state.value.fontScale + 0.1f)
    }

    fun decreaseFontScale() {
        preferencesRepository.setReadingFontScale(_state.value.fontScale - 0.1f)
    }
}
