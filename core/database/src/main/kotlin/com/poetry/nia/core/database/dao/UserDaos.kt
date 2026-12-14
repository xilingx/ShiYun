package com.poetry.nia.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.poetry.nia.core.database.model.BookmarkEntity
import com.poetry.nia.core.database.model.RecentSearchEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BookmarkDao {
    @Query("SELECT * FROM bookmarks ORDER BY bookmarked_at DESC")
    fun observeBookmarks(): Flow<List<BookmarkEntity>>

    @Query("SELECT poem_id FROM bookmarks")
    fun observeBookmarkedIds(): Flow<List<Long>>

    @Query("SELECT EXISTS(SELECT 1 FROM bookmarks WHERE poem_id = :poemId)")
    fun observeIsBookmarked(poemId: Long): Flow<Boolean>

    @Query("SELECT EXISTS(SELECT 1 FROM bookmarks WHERE poem_id = :poemId)")
    suspend fun isBookmarked(poemId: Long): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE poem_id = :poemId")
    suspend fun deleteBookmark(poemId: Long)
}

@Dao
interface RecentSearchDao {
    @Query("SELECT * FROM recent_searches ORDER BY queried_at DESC LIMIT :limit")
    fun observeRecentSearches(limit: Int = 12): Flow<List<RecentSearchEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRecentSearch(entity: RecentSearchEntity)

    @Query("DELETE FROM recent_searches WHERE `query` = :query")
    suspend fun deleteRecentSearch(query: String)

    @Query("DELETE FROM recent_searches")
    suspend fun clearAll()
}
