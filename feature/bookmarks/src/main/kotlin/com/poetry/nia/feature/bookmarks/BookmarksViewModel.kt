package com.poetry.nia.feature.bookmarks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.poetry.nia.core.data.repository.BookmarkRepository
import com.poetry.nia.core.model.Poem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BookmarksUiState(
    val allBookmarks: List<Poem> = emptyList(),
    val filteredBookmarks: List<Poem> = emptyList(),
    val availableDynasties: List<String> = emptyList(),
    val selectedDynasty: String = "",
    val isLoading: Boolean = true,
)

@HiltViewModel
class BookmarksViewModel @Inject constructor(
    private val bookmarkRepository: BookmarkRepository,
) : ViewModel() {

    private val selectedDynasty = MutableStateFlow("")

    val uiState: StateFlow<BookmarksUiState> = combine(
        bookmarkRepository.observeBookmarkedPoems(),
        selectedDynasty,
    ) { poems, dynasty ->
        val dynasties = poems.map { it.dynasty }.filter { it.isNotBlank() }.distinct()
        val effectiveDynasty = if (dynasty in dynasties) dynasty else ""
        val filtered = if (effectiveDynasty.isEmpty()) poems else poems.filter { it.dynasty == effectiveDynasty }
        BookmarksUiState(
            allBookmarks = poems,
            filteredBookmarks = filtered,
            availableDynasties = dynasties,
            selectedDynasty = effectiveDynasty,
            isLoading = false,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BookmarksUiState(),
    )

    fun selectDynasty(dynasty: String) {
        selectedDynasty.value = if (selectedDynasty.value == dynasty) "" else dynasty
    }

    fun removeBookmark(poemId: Long) {
        viewModelScope.launch {
            bookmarkRepository.toggleBookmark(poemId)
        }
    }
}
