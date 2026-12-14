package com.poetry.nia.core.data.repository

import com.poetry.nia.core.model.AccentColorTheme
import com.poetry.nia.core.model.Author
import com.poetry.nia.core.model.PaperTheme
import com.poetry.nia.core.model.Poem
import com.poetry.nia.core.model.PoemDetail
import com.poetry.nia.core.model.PoemFontStyle
import com.poetry.nia.core.model.PoemWithBookmark
import com.poetry.nia.core.model.ReadingPreferences
import kotlinx.coroutines.flow.Flow

interface PoemRepository {
    suspend fun getDailyPoem(daySeed: Long): Poem?
    suspend fun getRandomFeaturedPoem(): Poem?
    fun observePoemsByFilter(
        dynasty: String = "",
        category: String = "",
        tag: String = "",
        limit: Int = 60,
    ): Flow<List<PoemWithBookmark>>

    fun observePoemDetail(poemId: Long): Flow<PoemDetail?>
    suspend fun searchPoems(
        query: String,
        dynasty: String = "",
        category: String = "",
        limit: Int = 100,
    ): List<Poem>

    suspend fun getAuthor(name: String): Author?
}

interface BookmarkRepository {
    fun observeBookmarkedIds(): Flow<Set<Long>>
    fun observeBookmarkedPoems(): Flow<List<Poem>>
    suspend fun toggleBookmark(poemId: Long)
}

interface SearchHistoryRepository {
    fun observeRecentSearches(): Flow<List<String>>
    suspend fun addSearchQuery(query: String)
    suspend fun removeSearchQuery(query: String)
    suspend fun clearSearchHistory()
}

interface UserDataRepository {
    val readingPreferences: Flow<ReadingPreferences>
    suspend fun setShowPinyin(show: Boolean)
    suspend fun setPaperTheme(theme: PaperTheme)
    suspend fun setAccentTheme(accent: AccentColorTheme)
    suspend fun setFontStyle(fontStyle: PoemFontStyle)
    suspend fun setFontScale(scale: Float)
    suspend fun setVerticalLayout(vertical: Boolean)
}
