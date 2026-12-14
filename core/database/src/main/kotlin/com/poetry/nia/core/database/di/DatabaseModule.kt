package com.poetry.nia.core.database.di

import android.content.Context
import androidx.room.Room
import com.poetry.nia.core.database.PoetryDatabase
import com.poetry.nia.core.database.UserDatabase
import com.poetry.nia.core.database.dao.BookmarkDao
import com.poetry.nia.core.database.dao.PoemDao
import com.poetry.nia.core.database.dao.RecentSearchDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun providePoetryDatabase(
        @ApplicationContext context: Context,
    ): PoetryDatabase = Room.databaseBuilder(
        context,
        PoetryDatabase::class.java,
        "poetry_corpus.db",
    )
        .createFromAsset("database/poetry.db")
        .fallbackToDestructiveMigration()
        .build()

    @Provides
    @Singleton
    fun provideUserDatabase(
        @ApplicationContext context: Context,
    ): UserDatabase = Room.databaseBuilder(
        context,
        UserDatabase::class.java,
        "poetry_user.db",
    )
        .fallbackToDestructiveMigration()
        .build()

    @Provides
    fun providePoemDao(database: PoetryDatabase): PoemDao = database.poemDao()

    @Provides
    fun provideBookmarkDao(database: UserDatabase): BookmarkDao = database.bookmarkDao()

    @Provides
    fun provideRecentSearchDao(database: UserDatabase): RecentSearchDao = database.recentSearchDao()
}
