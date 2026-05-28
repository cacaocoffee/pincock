package com.kms.pincock.feature.session

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kms.pincock.core.data.repository.GroupRepository
import com.kms.pincock.core.data.repository.SessionRepository
import com.kms.pincock.core.designsystem.theme.PincockTheme
import com.kms.pincock.core.ui.component.Avatar
import com.kms.pincock.core.ui.component.AvatarSize
import com.kms.pincock.core.ui.component.BtnSize
import com.kms.pincock.core.ui.component.BtnVariant
import com.kms.pincock.core.ui.component.ChipTone
import com.kms.pincock.core.ui.component.PincockButton
import com.kms.pincock.core.ui.component.PincockCard
import com.kms.pincock.core.ui.component.PincockChip
import com.kms.pincock.core.ui.component.PincockTopBar
import com.kms.pincock.core.ui.component.CardTone
import com.kms.pincock.core.ui.component.ScreenBody
import com.kms.pincock.core.ui.preview.PincockPreview
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

/* ---------- State ---------------------------------------------------------- */

enum class SessionMood(val emoji: String, val label: String) {
    DRINK("🍻", "술자리"),
    CAFE("☕", "카페"),
    MEAL("🍱", "식사"),
    OUTDOOR("🏞", "야외"),
    MOVIE("🎬", "영화"),
    ETC("⋯", "기타"),
}

data class SessionCreateUiState(
    val title: String = "",
    val mood: SessionMood = SessionMood.DRINK,
    val members: List<String> = emptyList(),
    val creating: Boolean = false,
) {
    val canCreate: Boolean get() = title.isNotBlank() && !creating
}

@HiltViewModel
class SessionCreateViewModel @Inject constructor(
    private val sessionRepository: SessionRepository,
    private val groupRepository: GroupRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(
        SessionCreateUiState(
            title = "5월 정기 모임 🍻",
            members = listOf("지우", "민지", "혜린", "도현", "경수", "하늘"),
        ),
    )
    val state: StateFlow<SessionCreateUiState> = _state.asStateFlow()

    fun onTitleChange(value: String) {
        _state.value = _state.value.copy(title = value)
    }

    fun onMoodSelect(mood: SessionMood) {
        _state.value = _state.value.copy(mood = mood)
    }

    fun create(onCreated: (sessionId: String) -> Unit) {
        val current = _state.value
        if (!current.canCreate) return
        _state.value = current.copy(creating = true)
        viewModelScope.launch {
            val groupId = groupRepository.observeGroups().first().firstOrNull()?.id ?: "g_uni"
            val session = sessionRepository.createSession(
                groupId = groupId,
                title = current.title,
                emoji = current.mood.emoji,
            )
            _state.value = _state.value.copy(creating = false)
            onCreated(session.id)
        }
    }
}

/* ---------- Stateful entry point ------------------------------------------- */

@Composable
fun SessionCreateScreen(
    onSessionCreated: (sessionId: String) -> Unit,
    onBack: () -> Unit,
    viewModel: SessionCreateViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    SessionCreateContent(
        state = state,
        onBack = onBack,
        onTitleChange = viewModel::onTitleChange,
        onMoodSelect = viewModel::onMoodSelect,
        onCreate = { viewModel.create(onSessionCreated) },
    )
}

/* ---------- Stateless content ---------------------------------------------- */

@Composable
fun SessionCreateContent(
    state: SessionCreateUiState,
    onBack: () -> Unit,
    onTitleChange: (String) -> Unit,
    onMoodSelect: (SessionMood) -> Unit,
    onCreate: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    Column(modifier = Modifier.fillMaxWidth()) {
        PincockTopBar(
            title = "새 세션",
            onBack = onBack,
            actions = { PincockButton("취소", onClick = onBack, variant = BtnVariant.GHOST, size = BtnSize.SM) },
        )
        ScreenBody(horizontalPadding = 20.dp) {
            Text("세션 이름", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
            Box(
                modifier = Modifier
                    .padding(top = 6.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(cs.surface)
                    .border(1.dp, cs.outlineVariant, RoundedCornerShape(14.dp))
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            ) {
                Text(
                    text = state.title.ifBlank { "세션 이름을 입력하세요" },
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (state.title.isBlank()) cs.onSurfaceVariant else cs.onSurface,
                )
            }

            Text(
                "분위기",
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurfaceVariant,
                modifier = Modifier.padding(top = 18.dp),
            )
            Column(modifier = Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SessionMood.entries.chunked(3).forEach { rowItems ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        rowItems.forEach { mood ->
                            MoodChip(
                                mood = mood,
                                selected = mood == state.mood,
                                onClick = { onMoodSelect(mood) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            PincockCard(
                modifier = Modifier.padding(top = 18.dp),
                tone = CardTone.WARM,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("🗓️", fontSize = 24.sp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text("캘린더 연결", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "iOS · Google · 카카오 일정에서 빈 시간 자동 채움",
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .width(44.dp)
                            .height(26.dp)
                            .clip(CircleShape)
                            .background(cs.primary),
                    )
                }
            }

            Text(
                "참여 멤버",
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurfaceVariant,
                modifier = Modifier.padding(top = 22.dp),
            )
            Column(modifier = Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                state.members.chunked(3).forEach { rowItems ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        rowItems.forEach { name ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(cs.surface)
                                    .border(1.dp, cs.outlineVariant, CircleShape)
                                    .padding(start = 4.dp, end = 12.dp, top = 4.dp, bottom = 4.dp),
                            ) {
                                Avatar(name = name, size = AvatarSize.SM)
                                Text(name, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(28.dp))
            PincockButton(
                text = if (state.creating) "만드는 중…" else "세션 만들고 일정 받기",
                onClick = onCreate,
                variant = BtnVariant.PRIMARY,
                block = true,
                enabled = state.canCreate,
                modifier = Modifier.height(52.dp),
            )
        }
    }
}

@Composable
private fun MoodChip(
    mood: SessionMood,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) cs.primaryContainer else cs.surface)
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) cs.primary else cs.outlineVariant,
                shape = RoundedCornerShape(14.dp),
            )
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(mood.emoji, fontSize = 22.sp)
        Text(
            mood.label,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = if (selected) cs.primary else cs.onSurface,
        )
    }
}

/* ---------- Previews ------------------------------------------------------- */

@Preview(name = "Light")
@Composable
private fun SessionCreatePreviewLight() = PincockPreview(false) {
    SessionCreateContent(
        state = SessionCreateUiState(
            title = "5월 정기 모임 🍻",
            members = listOf("지우", "민지", "혜린", "도현", "경수", "하늘"),
        ),
        onBack = {}, onTitleChange = {}, onMoodSelect = {}, onCreate = {},
    )
}

@Preview(name = "Dark", uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SessionCreatePreviewDark() = PincockPreview(true) {
    SessionCreateContent(
        state = SessionCreateUiState(
            title = "5월 정기 모임 🍻",
            members = listOf("지우", "민지", "혜린", "도현"),
        ),
        onBack = {}, onTitleChange = {}, onMoodSelect = {}, onCreate = {},
    )
}
