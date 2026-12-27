package com.gonhanh.app.ui.result

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.gonhanh.app.data.model.TypingResult
import com.gonhanh.app.data.repository.TypingRepository
import kotlinx.coroutines.flow.StateFlow

class ResultViewModel(
    repository: TypingRepository
) : ViewModel() {

    val result: StateFlow<TypingResult?> = repository.latestResult

    class Factory(private val repository: TypingRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ResultViewModel(repository) as T
        }
    }
}
