package com.kms.pincock.feature.memory

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kms.pincock.core.data.repository.MemoryRepository
import com.kms.pincock.core.model.Memory
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

sealed interface MemoryUiState {
    data object Loading : MemoryUiState
    data class Success(val memory: Memory) : MemoryUiState
    data object NotFound : MemoryUiState
}

@HiltViewModel
class MemoryViewModel @Inject constructor(
    private val memoryRepository: MemoryRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val memoryId: String = checkNotNull(savedStateHandle["memoryId"])

    val uiState: StateFlow<MemoryUiState> = memoryRepository.observeMemory(memoryId)
        .map { memory ->
            if (memory != null) MemoryUiState.Success(memory)
            else MemoryUiState.NotFound
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = MemoryUiState.Loading,
        )
}
