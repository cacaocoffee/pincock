package com.kms.pincock.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kms.pincock.core.data.repository.AuthRepository
import com.kms.pincock.core.data.repository.GroupRepository
import com.kms.pincock.core.data.repository.SessionRepository
import com.kms.pincock.core.model.Group
import com.kms.pincock.core.model.Session
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val userName: String = "",
    val groups: List<Group> = emptyList(),
    val nextSession: Session? = null,
    val nextSessionGroup: Group? = null,
) {
    val isEmpty: Boolean get() = groups.isEmpty()
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    authRepository: AuthRepository,
    private val groupRepository: GroupRepository,
    sessionRepository: SessionRepository,
) : ViewModel() {

    fun createGroup(name: String, emoji: String) {
        viewModelScope.launch { groupRepository.createGroup(name, emoji) }
    }

    val uiState: StateFlow<HomeUiState> =
        combine(
            authRepository.currentUser,
            groupRepository.observeGroups(),
        ) { user, groups -> user to groups }
            .flatMapLatest { (user, groups) ->
                val hero = groups.firstOrNull { it.nextSessionId != null }
                val sessionFlow: Flow<Session?> =
                    hero?.nextSessionId?.let { sessionRepository.observeSession(it) } ?: flowOf(null)
                sessionFlow.map { session ->
                    HomeUiState(
                        userName = user?.name ?: "",
                        groups = groups,
                        nextSession = session,
                        nextSessionGroup = if (session != null) hero else null,
                    )
                }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())
}
