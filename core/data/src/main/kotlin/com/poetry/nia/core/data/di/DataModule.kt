package com.poetry.nia.core.data.di

import com.poetry.nia.core.data.repository.BookmarkRepository
import com.poetry.nia.core.data.repository.OfflineFirstBookmarkRepository
import com.poetry.nia.core.data.repository.OfflineFirstPoemRepository
import com.poetry.nia.core.data.repository.OfflineFirstSearchHistoryRepository
import com.poetry.nia.core.data.repository.OfflineFirstUserDataRepository
import com.poetry.nia.core.data.repository.PoemRepository
import com.poetry.nia.core.data.repository.SearchHistoryRepository
import com.poetry.nia.core.data.repository.UserDataRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds
    abstract fun bindPoemRepository(impl: OfflineFirstPoemRepository): PoemRepository

    @Binds
    abstract fun bindBookmarkRepository(impl: OfflineFirstBookmarkRepository): BookmarkRepository

    @Binds
    abstract fun bindSearchHistoryRepository(impl: OfflineFirstSearchHistoryRepository): SearchHistoryRepository

    @Binds
    abstract fun bindUserDataRepository(impl: OfflineFirstUserDataRepository): UserDataRepository
}
