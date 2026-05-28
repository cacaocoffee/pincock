package com.kms.pincock.feature.archive

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kms.pincock.core.data.repository.GroupRepository
import com.kms.pincock.core.data.repository.MemoryRepository
import com.kms.pincock.core.model.Group
import com.kms.pincock.core.model.Memory
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

sealed interface ArchiveUiState {
    data object Loading : ArchiveUiState
    data class Success(
        val groups: List<Group>,
        val memoriesByGroup: Map<String, List<Memory>>,
        val allMemories: List<Memory>,
        val selectedFilter: ArchiveFilter,
    ) : ArchiveUiState
}

enum class ArchiveFilter { ALL, THIS_MONTH, BY_PLACE, POPULAR }

@HiltViewModel
class ArchiveViewModel @Inject constructor(
    private val memoryRepository: MemoryRepository,
    private val groupRepository: GroupRepository,
) : ViewModel() {

    val uiState: StateFlow<ArchiveUiState> = combine(
        groupRepository.observeGroups(),
        memoryRepository.observeMemories(),
        memoryRepository.observeMemoriesGroupedByGroup(),
    ) { groups, memories, byGroup ->
        ArchiveUiState.Success(
            groups = groups,
            memoriesByGroup = byGroup,
            allMemories = memories,
            selectedFilter = ArchiveFilter.ALL,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ArchiveUiState.Loading,
    )
}
