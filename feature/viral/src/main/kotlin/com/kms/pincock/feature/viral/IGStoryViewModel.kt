package com.kms.pincock.feature.viral

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kms.pincock.core.data.repository.GroupRepository
import com.kms.pincock.core.data.repository.MemoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class IGStoryViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    groupRepository: GroupRepository,
    memoryRepository: MemoryRepository,
) : ViewModel() {

    private val groupId: String = checkNotNull(savedStateHandle["groupId"])

    val uiState: StateFlow<IGStoryUiState> = combine(
        groupRepository.observeGroup(groupId),
        memoryRepository.observeMemories(groupId),
    ) { group, memories ->
        if (group == null) {
            IGStoryUiState.Error("그룹을 찾을 수 없어요")
        } else {
            val stats = IGStoryStats(
                meetingCount = memories.size,
                photoCount = memories.sumOf { it.photoCount },
                checkInCount = memories.sumOf { it.attendeeCount },
                avgRating = if (memories.isEmpty()) 0f
                            else memories.map { it.moodRating }.average().toFloat(),
                nextMeetingLabel = "다음 모임은 6/14 토요일!",
            )
            IGStoryUiState.Success(group = group, stats = stats)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = IGStoryUiState.Loading,
    )

    /**
     * Plain-text share payload sent via an Android ACTION_SEND intent at the UI layer.
     * (Real IG story image export is out of scope.)
     */
    fun shareText(): String {
        val s = uiState.value as? IGStoryUiState.Success ?: return "핀콕"
        val st = s.stats
        return buildString {
            appendLine("✨ ${s.group.name}")
            appendLine("🗓 ${st.meetingCount}번의 모임 · 📸 ${st.photoCount}장")
            append("⭐️ 평균 ${"%.1f".format(st.avgRating)}")
        }
    }
}
