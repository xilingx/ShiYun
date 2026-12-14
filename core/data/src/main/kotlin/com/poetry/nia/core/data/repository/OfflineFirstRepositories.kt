package com.poetry.nia.core.data.repository

import com.poetry.nia.core.database.dao.BookmarkDao
import com.poetry.nia.core.database.dao.PoemDao
import com.poetry.nia.core.database.dao.RecentSearchDao
import com.poetry.nia.core.database.model.BookmarkEntity
import com.poetry.nia.core.database.model.RecentSearchEntity
import com.poetry.nia.core.database.model.asExternalModel
import com.poetry.nia.core.datastore.PoetryPreferencesDataSource
import com.poetry.nia.core.model.AccentColorTheme
import com.poetry.nia.core.model.Author
import com.poetry.nia.core.model.PaperTheme
import com.poetry.nia.core.model.Poem
import com.poetry.nia.core.model.PoemDetail
import com.poetry.nia.core.model.PoemFontStyle
import com.poetry.nia.core.model.PoemWithBookmark
import com.poetry.nia.core.model.ReadingPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.abs

@Singleton
class OfflineFirstPoemRepository @Inject constructor(
    private val poemDao: PoemDao,
    private val bookmarkDao: BookmarkDao,
) : PoemRepository {

    override suspend fun getDailyPoem(daySeed: Long): Poem? {
        val count = poemDao.getFeaturedCount()
        if (count <= 0) return null
        val offset = (abs(daySeed) % count).toInt()
        return poemDao.getFeaturedPoemAtOffset(offset)?.asExternalModel()
    }

    override suspend fun getRandomFeaturedPoem(): Poem? =
        poemDao.getRandomFeaturedPoems(1).firstOrNull()?.asExternalModel()

    override fun observePoemsByFilter(
        dynasty: String,
        category: String,
        tag: String,
        limit: Int,
    ): Flow<List<PoemWithBookmark>> = combine(
        poemDao.observePoemsByFilter(dynasty, category, tag, limit),
        bookmarkDao.observeBookmarkedIds(),
    ) { entities, bookmarkedIds ->
        val idSet = bookmarkedIds.toSet()
        entities.map { entity ->
            PoemWithBookmark(
                poem = entity.asExternalModel(),
                isBookmarked = entity.id in idSet,
            )
        }
    }

    override fun observePoemDetail(poemId: Long): Flow<PoemDetail?> = combine(
        poemDao.observePoemById(poemId),
        bookmarkDao.observeIsBookmarked(poemId),
    ) { poemEntity, isBookmarked ->
        poemEntity?.let { entity ->
            val poem = entity.asExternalModel()
            val authorInfo = poemDao.getAuthorByName(poem.author)?.asExternalModel()
            PoemDetail(
                poem = poem,
                authorInfo = authorInfo,
                isBookmarked = isBookmarked,
            )
        }
    }

    override suspend fun searchPoems(
        query: String,
        dynasty: String,
        category: String,
        limit: Int,
    ): List<Poem> {
        val trimmed = query.trim()
        if (trimmed.isEmpty() && dynasty.isEmpty() && category.isEmpty()) {
            return poemDao.getRandomFeaturedPoems(30).map { it.asExternalModel() }
        }
        return poemDao.searchPoems(trimmed, dynasty, category, limit).map { it.asExternalModel() }
    }

    override suspend fun getAuthor(name: String): Author? =
        poemDao.getAuthorByName(name)?.asExternalModel()
}

@Singleton
class OfflineFirstBookmarkRepository @Inject constructor(
    private val poemDao: PoemDao,
    private val bookmarkDao: BookmarkDao,
) : BookmarkRepository {

    override fun observeBookmarkedIds(): Flow<Set<Long>> =
        bookmarkDao.observeBookmarkedIds().map { it.toSet() }

    override fun observeBookmarkedPoems(): Flow<List<Poem>> =
        bookmarkDao.observeBookmarks().map { bookmarks ->
            if (bookmarks.isEmpty()) {
                emptyList()
            } else {
                val ids = bookmarks.map { it.poemId }
                val poemsById = poemDao.getPoemsByIds(ids).associateBy { it.id }
                bookmarks.mapNotNull { poemsById[it.poemId]?.asExternalModel() }
            }
        }

    override suspend fun toggleBookmark(poemId: Long) {
        if (bookmarkDao.isBookmarked(poemId)) {
            bookmarkDao.deleteBookmark(poemId)
        } else {
            bookmarkDao.insertBookmark(
                BookmarkEntity(
                    poemId = poemId,
                    bookmarkedAt = System.currentTimeMillis(),
                ),
            )
        }
    }
}

@Singleton
class OfflineFirstSearchHistoryRepository @Inject constructor(
    private val recentSearchDao: RecentSearchDao,
) : SearchHistoryRepository {

    override fun observeRecentSearches(): Flow<List<String>> =
        recentSearchDao.observeRecentSearches().map { list -> list.map { it.query } }

    override suspend fun addSearchQuery(query: String) {
        val trimmed = query.trim()
        if (trimmed.isNotEmpty()) {
            recentSearchDao.upsertRecentSearch(
                RecentSearchEntity(query = trimmed, queriedAt = System.currentTimeMillis()),
            )
        }
    }

    override suspend fun removeSearchQuery(query: String) {
        recentSearchDao.deleteRecentSearch(query)
    }

    override suspend fun clearSearchHistory() {
        recentSearchDao.clearAll()
    }
}

@Singleton
class OfflineFirstUserDataRepository @Inject constructor(
    private val preferencesDataSource: PoetryPreferencesDataSource,
) : UserDataRepository {

    override val readingPreferences: Flow<ReadingPreferences> =
        preferencesDataSource.readingPreferences

    override suspend fun setShowPinyin(show: Boolean) =
        preferencesDataSource.setShowPinyin(show)

    override suspend fun setPaperTheme(theme: PaperTheme) =
        preferencesDataSource.setPaperTheme(theme)

    override suspend fun setAccentTheme(accent: AccentColorTheme) =
        preferencesDataSource.setAccentTheme(accent)

    override suspend fun setFontStyle(fontStyle: PoemFontStyle) =
        preferencesDataSource.setFontStyle(fontStyle)

    override suspend fun setFontScale(scale: Float) =
        preferencesDataSource.setFontScale(scale)

    override suspend fun setVerticalLayout(vertical: Boolean) =
        preferencesDataSource.setVerticalLayout(vertical)
}
