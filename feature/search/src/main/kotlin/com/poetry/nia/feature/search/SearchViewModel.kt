package com.poetry.nia.feature.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.poetry.nia.core.data.repository.BookmarkRepository
import com.poetry.nia.core.data.repository.PoemRepository
import com.poetry.nia.core.data.repository.SearchHistoryRepository
import com.poetry.nia.core.model.PoemWithBookmark
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

data class SearchUiState(
    val query: String = "",
    val selectedDynasty: String = "",
    val selectedCategory: String = "",
    val recentSearches: List<String> = emptyList(),
    val results: List<PoemWithBookmark> = emptyList(),
    val isSearching: Boolean = false,
) {
    val hasActiveFilter: Boolean
        get() = query.isNotBlank() || selectedDynasty.isNotBlank() || selectedCategory.isNotBlank()
}

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val poemRepository: PoemRepository,
    private val bookmarkRepository: BookmarkRepository,
    private val searchHistoryRepository: SearchHistoryRepository,
) : ViewModel() {

    private val queryFlow = MutableStateFlow("")
    private val dynastyFlow = MutableStateFlow("")
    private val categoryFlow = MutableStateFlow("")

    private val searchTrigger = combine(
        queryFlow.debounce(250),
        dynastyFlow,
        categoryFlow,
    ) { q, d, c -> Triple(q.trim(), d, c) }

    private val resultsFlow = searchTrigger.flatMapLatest { (q, d, c) ->
        flow {
            if (q.isEmpty() && d.isEmpty() && c.isEmpty()) {
                emit(emptyList<com.poetry.nia.core.model.Poem>() to false)
            } else {
                emit(emptyList<com.poetry.nia.core.model.Poem>() to true)
                val list = withContext(Dispatchers.IO) {
                    poemRepository.searchPoems(query = q, dynasty = d, category = c, limit = 100)
                }
                emit(list to false)
            }
        }
    }

    val uiState: StateFlow<SearchUiState> = combine(
        queryFlow,
        dynastyFlow,
        categoryFlow,
        searchHistoryRepository.observeRecentSearches(),
        resultsFlow,
        bookmarkRepository.observeBookmarkedIds(),
    ) { values ->
        val query = values[0] as String
        val dynasty = values[1] as String
        val category = values[2] as String
        @Suppress("UNCHECKED_CAST")
        val recent = values[3] as List<String>
        @Suppress("UNCHECKED_CAST")
        val resultPair = values[4] as Pair<List<com.poetry.nia.core.model.Poem>, Boolean>
        val poems = resultPair.first
        val isSearching = resultPair.second
        @Suppress("UNCHECKED_CAST")
        val bookmarkedIds = values[5] as Set<Long>

        SearchUiState(
            query = query,
            selectedDynasty = dynasty,
            selectedCategory = category,
            recentSearches = recent,
            results = poems.map { PoemWithBookmark(it, it.id in bookmarkedIds) },
            isSearching = isSearching,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SearchUiState(),
    )

    fun onQueryChange(newQuery: String) {
        queryFlow.value = newQuery
    }

    fun submitQuery(query: String = queryFlow.value) {
        val trimmed = query.trim()
        queryFlow.value = trimmed
        if (trimmed.isNotEmpty()) {
            viewModelScope.launch {
                searchHistoryRepository.addSearchQuery(trimmed)
            }
        }
    }

    fun selectDynasty(dynasty: String) {
        dynastyFlow.value = if (dynastyFlow.value == dynasty) "" else dynasty
    }

    fun selectCategory(category: String) {
        categoryFlow.value = if (categoryFlow.value == category) "" else category
    }

    fun removeRecentSearch(query: String) {
        viewModelScope.launch { searchHistoryRepository.removeSearchQuery(query) }
    }

    fun clearRecentSearches() {
        viewModelScope.launch { searchHistoryRepository.clearSearchHistory() }
    }

    fun toggleBookmark(poemId: Long) {
        viewModelScope.launch { bookmarkRepository.toggleBookmark(poemId) }
    }
}
