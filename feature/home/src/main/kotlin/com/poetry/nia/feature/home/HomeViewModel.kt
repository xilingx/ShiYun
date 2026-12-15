package com.poetry.nia.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.poetry.nia.core.data.repository.BookmarkRepository
import com.poetry.nia.core.data.repository.PoemRepository
import com.poetry.nia.core.data.repository.UserDataRepository
import com.poetry.nia.core.domain.pinyin.PinyinAnnotator
import com.poetry.nia.core.model.AccentColorTheme
import com.poetry.nia.core.model.PaperTheme
import com.poetry.nia.core.model.PinyinChar
import com.poetry.nia.core.model.Poem
import com.poetry.nia.core.model.PoemFontStyle
import com.poetry.nia.core.model.PoemWithBookmark
import com.poetry.nia.core.model.ReadingPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import javax.inject.Inject

enum class HomeCollection(
    val label: String,
    val dynasty: String = "",
    val category: String = "",
    val tag: String = "",
) {
    TANG_300("唐诗三百首", dynasty = "唐", tag = "唐诗三百首"),
    SONG_CI_300("宋词三百首", dynasty = "宋", tag = "宋词三百首"),
    SHIJING("诗经", category = "诗经"),
    CHUCI("楚辞", category = "楚辞"),
    ALL_TANG("全唐诗", dynasty = "唐", category = "诗"),
    ALL_SONG_CI("全宋词", dynasty = "宋", category = "词"),
    ALL_SONG_SHI("全宋诗", dynasty = "宋", category = "诗"),
    MING("明代诗词", dynasty = "明"),
    QING("清代诗词", dynasty = "清"),
    YUAN_QU("元曲", dynasty = "元", category = "曲"),
    WEI_JIN("魏晋南北朝", dynasty = "魏晋南北朝"),
}

data class HomeUiState(
    val dailyPoem: Poem? = null,
    val dailyPreviewPinyin: List<List<PinyinChar>> = emptyList(),
    val isDailyBookmarked: Boolean = false,
    val selectedCollection: HomeCollection = HomeCollection.TANG_300,
    val poems: List<PoemWithBookmark> = emptyList(),
    val preferences: ReadingPreferences = ReadingPreferences(),
    val isLoading: Boolean = true,
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val poemRepository: PoemRepository,
    private val bookmarkRepository: BookmarkRepository,
    private val userDataRepository: UserDataRepository,
    private val pinyinAnnotator: PinyinAnnotator,
) : ViewModel() {

    private val selectedCollection = MutableStateFlow(HomeCollection.TANG_300)
    private val dailyPoemFlow = MutableStateFlow<Pair<Poem?, List<List<PinyinChar>>>>(null to emptyList())

    private val poemsFlow = selectedCollection.flatMapLatest { collection ->
        poemRepository.observePoemsByFilter(
            dynasty = collection.dynasty,
            category = collection.category,
            tag = collection.tag,
            limit = 60,
        )
    }

    val uiState: StateFlow<HomeUiState> = combine(
        dailyPoemFlow,
        selectedCollection,
        poemsFlow,
        bookmarkRepository.observeBookmarkedIds(),
        userDataRepository.readingPreferences,
    ) { (dailyPoem, dailyPinyin), collection, poems, bookmarkedIds, prefs ->
        HomeUiState(
            dailyPoem = dailyPoem,
            dailyPreviewPinyin = dailyPinyin,
            isDailyBookmarked = dailyPoem?.id in bookmarkedIds,
            selectedCollection = collection,
            poems = poems,
            preferences = prefs,
            isLoading = false,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState(),
    )

    init {
        loadDailyPoem()
    }

    private fun loadDailyPoem() {
        viewModelScope.launch {
            val poem = withContext(Dispatchers.IO) {
                poemRepository.getDailyPoem(LocalDate.now().toEpochDay())
                    ?: poemRepository.getRandomFeaturedPoem()
            }
            updateDailyPoem(poem)
        }
    }

    fun shuffleDailyPoem() {
        viewModelScope.launch {
            val poem = withContext(Dispatchers.IO) {
                poemRepository.getRandomFeaturedPoem()
            }
            updateDailyPoem(poem)
        }
    }

    private suspend fun updateDailyPoem(poem: Poem?) {
        val annotated = withContext(Dispatchers.Default) {
            poem?.paragraphs?.take(2)?.let { pinyinAnnotator.annotateParagraphs(it) }.orEmpty()
        }
        dailyPoemFlow.value = poem to annotated
    }

    fun selectCollection(collection: HomeCollection) {
        selectedCollection.value = collection
    }

    fun toggleBookmark(poemId: Long) {
        viewModelScope.launch {
            bookmarkRepository.toggleBookmark(poemId)
        }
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
