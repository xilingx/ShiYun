package com.poetry.nia.feature.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.poetry.nia.core.data.repository.BookmarkRepository
import com.poetry.nia.core.data.repository.PoemRepository
import com.poetry.nia.core.data.repository.UserDataRepository
import com.poetry.nia.core.domain.pinyin.PinyinAnnotator
import com.poetry.nia.core.model.AccentColorTheme
import com.poetry.nia.core.model.PaperTheme
import com.poetry.nia.core.model.PinyinChar
import com.poetry.nia.core.model.PoemDetail
import com.poetry.nia.core.model.PoemFontStyle
import com.poetry.nia.core.model.ReadingPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PoemDetailUiState(
    val detail: PoemDetail? = null,
    val titlePinyin: List<PinyinChar> = emptyList(),
    val bodyPinyin: List<List<PinyinChar>> = emptyList(),
    val preferences: ReadingPreferences = ReadingPreferences(),
    val isLoading: Boolean = true,
)

@HiltViewModel
class PoemDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    poemRepository: PoemRepository,
    private val bookmarkRepository: BookmarkRepository,
    private val userDataRepository: UserDataRepository,
    private val pinyinAnnotator: PinyinAnnotator,
) : ViewModel() {

    private val poemId: Long = checkNotNull(savedStateHandle[POEM_ID_ARG])

    val uiState: StateFlow<PoemDetailUiState> = combine(
        poemRepository.observePoemDetail(poemId),
        userDataRepository.readingPreferences,
    ) { detail, prefs ->
        val titleAnnotated = detail?.poem?.title?.let { pinyinAnnotator.annotateLine(it) }.orEmpty()
        val bodyAnnotated = detail?.poem?.paragraphs?.let { pinyinAnnotator.annotateParagraphs(it) }.orEmpty()
        PoemDetailUiState(
            detail = detail,
            titlePinyin = titleAnnotated,
            bodyPinyin = bodyAnnotated,
            preferences = prefs,
            isLoading = false,
        )
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = PoemDetailUiState(),
        )

    fun toggleBookmark() {
        viewModelScope.launch { bookmarkRepository.toggleBookmark(poemId) }
    }

    fun setShowPinyin(show: Boolean) {
        viewModelScope.launch { userDataRepository.setShowPinyin(show) }
    }

    fun setPaperTheme(theme: PaperTheme) {
        viewModelScope.launch { userDataRepository.setPaperTheme(theme) }
    }

    fun setAccentTheme(accent: AccentColorTheme) {
        viewModelScope.launch { userDataRepository.setAccentTheme(accent) }
    }

    fun setFontStyle(style: PoemFontStyle) {
        viewModelScope.launch { userDataRepository.setFontStyle(style) }
    }

    fun setFontScale(scale: Float) {
        viewModelScope.launch { userDataRepository.setFontScale(scale) }
    }

    fun setVerticalLayout(vertical: Boolean) {
        viewModelScope.launch { userDataRepository.setVerticalLayout(vertical) }
    }
}
