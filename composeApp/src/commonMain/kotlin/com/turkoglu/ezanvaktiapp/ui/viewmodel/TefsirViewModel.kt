package com.turkoglu.ezanvaktiapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.turkoglu.ezanvaktiapp.data.repository.PreferencesRepository
import com.turkoglu.ezanvaktiapp.domain.model.Tefsir
import com.turkoglu.ezanvaktiapp.domain.repository.TefsirRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TefsirUiState(
    val allTefsirs: List<Tefsir> = emptyList(),
    val searchQuery: String = "",
    val onlyFavorites: Boolean = false,
    val surahFilter: Int? = null,
    val selectedTefsir: Tefsir? = null,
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
}

class TefsirViewModel(
    private val tefsirRepository: TefsirRepository,
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {

    private val _state = MutableStateFlow(TefsirUiState())
    val state: StateFlow<TefsirUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            tefsirRepository.ensureInitialized()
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
            preferencesRepository.preferences.collect { prefs ->
                _state.update { it.copy(fontScale = prefs.readingFontScale) }
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _state.update { it.copy(searchQuery = query) }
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
