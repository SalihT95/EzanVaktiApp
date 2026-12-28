package com.turkoglu.ezanvaktiapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.turkoglu.ezanvaktiapp.data.local.seed.OfflineHadithSeed
import com.turkoglu.ezanvaktiapp.domain.model.Hadith
import com.turkoglu.ezanvaktiapp.domain.repository.HadithRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HadithUiState(
    val allHadiths: List<Hadith> = emptyList(),
    val categories: List<String> = listOf("Tümü", "Favoriler") + OfflineHadithSeed.categories.drop(1),
    val selectedCategory: String = "Tümü",
    val searchQuery: String = "",
    val selectedHadith: Hadith? = null
) {
    val filteredHadiths: List<Hadith>
        get() = allHadiths.filter { item ->
            val matchesCat = when (selectedCategory) {
                "Tümü" -> true
                "Favoriler" -> item.isFavorite
                else -> item.category == selectedCategory
            }
            val q = searchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                item.title.contains(q, ignoreCase = true) ||
                item.turkishText.contains(q, ignoreCase = true) ||
                item.narrator.contains(q, ignoreCase = true) ||
                item.source.contains(q, ignoreCase = true)
            matchesCat && matchesQuery
        }
}

class HadithViewModel(
    private val hadithRepository: HadithRepository
) : ViewModel() {

    private val _state = MutableStateFlow(HadithUiState())
    val state: StateFlow<HadithUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            hadithRepository.ensureInitialized()
        }
        viewModelScope.launch {
            hadithRepository.observeAllHadiths().collect { list ->
                val dynamicCategories = listOf("Tümü", "Favoriler") +
                    list.map { it.category }.distinct()
                _state.update { current ->
                    val updatedSelected = current.selectedHadith?.let { sel ->
                        list.firstOrNull { it.id == sel.id } ?: sel
                    }
                    current.copy(
                        allHadiths = list,
                        categories = dynamicCategories,
                        selectedHadith = updatedSelected
                    )
                }
            }
        }
    }

    fun selectCategory(category: String) {
        _state.update { it.copy(selectedCategory = category) }
    }

    fun updateSearchQuery(query: String) {
        _state.update { it.copy(searchQuery = query) }
    }

    fun openHadithDetail(hadith: Hadith?) {
        _state.update { it.copy(selectedHadith = hadith) }
    }

    fun openHadithById(hadithId: Int) {
        val found = _state.value.allHadiths.firstOrNull { it.id == hadithId }
        if (found != null) {
            _state.update { it.copy(selectedHadith = found) }
        } else {
            viewModelScope.launch {
                val loaded = hadithRepository.getHadithById(hadithId)
                _state.update { it.copy(selectedHadith = loaded) }
            }
        }
    }

    fun toggleFavorite(hadith: Hadith) {
        viewModelScope.launch {
            hadithRepository.toggleFavorite(hadith.id, !hadith.isFavorite)
        }
    }
}
