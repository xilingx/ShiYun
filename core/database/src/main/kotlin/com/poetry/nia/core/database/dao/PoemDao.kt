package com.poetry.nia.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import com.poetry.nia.core.database.model.AuthorEntity
import com.poetry.nia.core.database.model.PoemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PoemDao {

    @Query("SELECT * FROM poems WHERE id = :id LIMIT 1")
    fun observePoemById(id: Long): Flow<PoemEntity?>

    @Query("SELECT * FROM poems WHERE id = :id LIMIT 1")
    suspend fun getPoemById(id: Long): PoemEntity?

    @Query("SELECT * FROM poems WHERE id IN (:ids)")
    suspend fun getPoemsByIds(ids: List<Long>): List<PoemEntity>

    @Query("SELECT COUNT(*) FROM poems WHERE is_featured = 1")
    suspend fun getFeaturedCount(): Int

    @Query("SELECT * FROM poems WHERE is_featured = 1 ORDER BY id ASC LIMIT 1 OFFSET :offset")
    suspend fun getFeaturedPoemAtOffset(offset: Int): PoemEntity?

    @Query("SELECT * FROM poems WHERE is_featured = 1 ORDER BY RANDOM() LIMIT :limit")
    suspend fun getRandomFeaturedPoems(limit: Int): List<PoemEntity>

    @Query(
        """
        SELECT * FROM poems
        WHERE (:dynasty = '' OR dynasty = :dynasty)
          AND (:category = '' OR category = :category)
          AND (:tag = '' OR tags LIKE '%' || :tag || '%')
        ORDER BY is_featured DESC, id ASC
        LIMIT :limit
        """
    )
    fun observePoemsByFilter(
        dynasty: String,
        category: String,
        tag: String,
        limit: Int = 80,
    ): Flow<List<PoemEntity>>

    @Query(
        """
        SELECT * FROM poems
        WHERE (title LIKE '%' || :query || '%'
            OR author LIKE '%' || :query || '%'
            OR content LIKE '%' || :query || '%'
            OR tags LIKE '%' || :query || '%')
          AND (:dynasty = '' OR dynasty = :dynasty)
          AND (:category = '' OR category = :category)
        ORDER BY
            CASE
                WHEN title = :query THEN 0
                WHEN author = :query THEN 1
                WHEN title LIKE :query || '%' THEN 2
                WHEN is_featured = 1 THEN 3
                ELSE 4
            END,
            id ASC
        LIMIT :limit
        """
    )
    suspend fun searchPoems(
        query: String,
        dynasty: String = "",
        category: String = "",
        limit: Int = 100,
    ): List<PoemEntity>

    @Query("SELECT * FROM authors WHERE name = :name LIMIT 1")
    suspend fun getAuthorByName(name: String): AuthorEntity?
}
