package com.gonhanh.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gonhanh.app.data.model.Difficulty
import com.gonhanh.app.data.model.Language
import com.gonhanh.app.data.model.PracticeMode
import com.gonhanh.app.data.model.TypingConfig
import com.gonhanh.app.data.repository.TypingRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

data class HomeUiState(
    val config: TypingConfig = TypingConfig(),
    val recordWpm: Double = 0.0
)

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(
    private val repository: TypingRepository
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = repository.selectedConfig
        .flatMapLatest { config ->
            repository.observeRecordWpm(config).combine(repository.selectedConfig) { record, currentConfig ->
                HomeUiState(
                    config = currentConfig,
                    recordWpm = record
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HomeUiState(config = repository.selectedConfig.value)
        )

    fun selectLanguage(language: Language) {
        repository.updateConfig(repository.selectedConfig.value.copy(language = language))
    }

    fun selectDifficulty(difficulty: Difficulty) {
        repository.updateConfig(repository.selectedConfig.value.copy(difficulty = difficulty))
    }

    fun selectMode(mode: PracticeMode) {
        repository.updateConfig(repository.selectedConfig.value.copy(mode = mode))
    }

    class Factory(private val repository: TypingRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HomeViewModel(repository) as T
        }
    }
}
