package com.poetry.nia.core.database.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey
    @ColumnInfo(name = "poem_id")
    val poemId: Long,
    @ColumnInfo(name = "bookmarked_at")
    val bookmarkedAt: Long,
)

@Entity(tableName = "recent_searches")
data class RecentSearchEntity(
    @PrimaryKey
    val query: String,
    @ColumnInfo(name = "queried_at")
    val queriedAt: Long,
)
