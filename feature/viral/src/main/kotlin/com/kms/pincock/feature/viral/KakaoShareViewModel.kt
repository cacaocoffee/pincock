package com.kms.pincock.feature.viral

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kms.pincock.core.data.repository.GroupRepository
import com.kms.pincock.core.data.repository.SessionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class KakaoShareViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    sessionRepository: SessionRepository,
    groupRepository: GroupRepository,
) : ViewModel() {

    private val sessionId: String = checkNotNull(savedStateHandle["sessionId"])

    val uiState: StateFlow<KakaoShareUiState> = combine(
        sessionRepository.observeSession(sessionId),
        groupRepository.observeGroups(),
    ) { session, groups ->
        if (session == null) {
            KakaoShareUiState.Error("약속을 찾을 수 없어요")
        } else {
            val groupName = groups.firstOrNull { it.id == session.groupId }?.name ?: ""
            KakaoShareUiState.Success(session = session, groupName = groupName)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = KakaoShareUiState.Loading,
    )

    /**
     * Plain-text share payload sent via an Android ACTION_SEND intent at the UI layer.
     * (Real Kakao SDK integration is out of scope — no API key.)
     */
    fun shareText(): String {
        val s = uiState.value as? KakaoShareUiState.Success ?: return "핀콕 약속 카드"
        val session = s.session
        val date = "${session.date.monthNumber}/${session.date.dayOfMonth}"
        val time = session.startTime?.let { "%02d:%02d".format(it.hour, it.minute) }.orEmpty()
        return buildString {
            appendLine("📌 [${s.groupName}] ${session.title} ${session.emoji}")
            appendLine("📅 $date${if (time.isNotEmpty()) " $time" else ""}")
            appendLine("👥 ${session.attendeeCount}/${session.totalMembers} 참여")
            append("핀콕에서 자세히 보기")
        }
    }
}
