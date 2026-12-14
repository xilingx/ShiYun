package com.poetry.nia

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.poetry.nia.core.data.repository.UserDataRepository
import com.poetry.nia.core.model.ReadingPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class MainActivityViewModel @Inject constructor(
    userDataRepository: UserDataRepository,
) : ViewModel() {

    val readingPreferences: StateFlow<ReadingPreferences> =
        userDataRepository.readingPreferences.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ReadingPreferences(),
        )
}
