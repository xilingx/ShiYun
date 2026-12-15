package com.poetry.nia.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.poetry.nia.core.database.dao.BookmarkDao
import com.poetry.nia.core.database.dao.PoemDao
import com.poetry.nia.core.database.dao.RecentSearchDao
import com.poetry.nia.core.database.model.AuthorEntity
import com.poetry.nia.core.database.model.BookmarkEntity
import com.poetry.nia.core.database.model.PoemEntity
import com.poetry.nia.core.database.model.RecentSearchEntity

@Database(
    entities = [
        PoemEntity::class,
        AuthorEntity::class,
    ],
    version = 3,
    exportSchema = false,
)
abstract class PoetryDatabase : RoomDatabase() {
    abstract fun poemDao(): PoemDao
}

@Database(
    entities = [
        BookmarkEntity::class,
        RecentSearchEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class UserDatabase : RoomDatabase() {
    abstract fun bookmarkDao(): BookmarkDao
    abstract fun recentSearchDao(): RecentSearchDao
}
