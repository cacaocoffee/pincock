package com.kms.pincock.feature.home

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kms.pincock.core.data.repository.GroupRepository
import com.kms.pincock.core.data.repository.SessionRepository
import com.kms.pincock.core.model.Group
import com.kms.pincock.core.model.Session
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class GroupDetailUiState(
    val group: Group? = null,
    val sessions: List<Session> = emptyList(),
) {
    val upcoming: List<Session> get() = sessions
}

const val GROUP_ID_ARG = "groupId"

@HiltViewModel
class GroupDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    groupRepository: GroupRepository,
    sessionRepository: SessionRepository,
) : ViewModel() {

    private val groupId: String = checkNotNull(savedStateHandle[GROUP_ID_ARG])

    val uiState: StateFlow<GroupDetailUiState> =
        combine(
            groupRepository.observeGroup(groupId),
            sessionRepository.observeSessionsForGroup(groupId),
        ) { group, sessions ->
            GroupDetailUiState(group = group, sessions = sessions)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), GroupDetailUiState())
}
