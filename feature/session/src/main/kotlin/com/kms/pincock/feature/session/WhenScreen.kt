package com.kms.pincock.feature.session

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.kms.pincock.core.data.repository.SessionRepository
import com.kms.pincock.core.designsystem.theme.PincockTheme
import com.kms.pincock.core.model.Session
import com.kms.pincock.core.ui.component.Avatar
import com.kms.pincock.core.ui.component.AvatarSize
import com.kms.pincock.core.ui.component.BtnVariant
import com.kms.pincock.core.ui.component.CardTone
import com.kms.pincock.core.ui.component.ChipTone
import com.kms.pincock.core.ui.component.PincockButton
import com.kms.pincock.core.ui.component.PincockCard
import com.kms.pincock.core.ui.component.PincockChip
import com.kms.pincock.core.ui.component.PincockIconButton
import com.kms.pincock.core.ui.component.PincockTopBar
import com.kms.pincock.core.ui.component.ScreenBody
import com.kms.pincock.core.ui.preview.PincockPreview
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import javax.inject.Inject

/* ---------- State ---------------------------------------------------------- */

data class MemberResponse(val name: String, val available: Boolean)

data class CandidateDay(
    val day: Int,
    val weekday: String,
    val count: Int,
    val busy: Boolean = false,
    val best: Boolean = false,
)

data class WhenUiState(
    val sessionTitle: String = "",
    val groupLabel: String = "대학 친구들 · 5월 정기 모임",
    val total: Int = 6,
    val members: List<MemberResponse> = emptyList(),
    val days: List<CandidateDay> = emptyList(),
    val recommendedLabel: String = "",
    val timeSlots: List<String> = emptyList(),
    val selectedSlotIndex: Int = 1,
    val loading: Boolean = true,
) {
    val respondedCount: Int get() = members.count { it.available }
}

private val SeedDays = listOf(
    CandidateDay(22, "THU", 3),
    CandidateDay(23, "FRI", 5),
    CandidateDay(24, "SAT", 6, best = true),
    CandidateDay(25, "SUN", 4),
    CandidateDay(26, "MON", 2, busy = true),
    CandidateDay(27, "TUE", 4),
    CandidateDay(28, "WED", 5),
)

private val SeedMembers = listOf(
    MemberResponse("지우", true),
    MemberResponse("민지", true),
    MemberResponse("혜린", true),
    MemberResponse("도현", true),
    MemberResponse("경수", true),
    MemberResponse("하늘", false),
)

@HiltViewModel
class WhenViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val sessionRepository: SessionRepository,
) : ViewModel() {

    private val sessionId: String = savedStateHandle.get<String>("sessionId").orEmpty()

    val state: StateFlow<WhenUiState> =
        sessionRepository.observeSession(sessionId)
            .map { session -> buildState(session) }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5_000),
                WhenUiState(),
            )

    private fun buildState(session: Session?): WhenUiState =
        WhenUiState(
            sessionTitle = session?.title ?: "언제 만날까?",
            groupLabel = "대학 친구들 · 5월 정기 모임",
            total = session?.totalMembers ?: 6,
            members = SeedMembers,
            days = SeedDays,
            recommendedLabel = "5월 24일 (토) · 19:00",
            timeSlots = listOf("18:00", "19:00", "20:00", "21:00"),
            selectedSlotIndex = 1,
            loading = false,
        )

    fun confirm(onConfirmed: () -> Unit) {
        if (sessionId.isBlank()) {
            onConfirmed()
            return
        }
        viewModelScope.launch {
            sessionRepository.setSessionDate(
                sessionId = sessionId,
                date = LocalDate(2026, 5, 24),
                time = LocalTime(19, 0),
            )
            onConfirmed()
        }
    }
}

/* ---------- Stateful entry point (WhenA wired) ----------------------------- */

@Composable
fun WhenScreen(
    sessionId: String,
    onConfirmed: () -> Unit,
    onBack: () -> Unit,
    viewModel: WhenViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    WhenAContent(
        state = state,
        onBack = onBack,
        onConfirm = { viewModel.confirm(onConfirmed) },
    )
}

/* ---------- A — best-days heatmap ------------------------------------------ */

@Composable
fun WhenAContent(
    state: WhenUiState,
    onBack: () -> Unit,
    onConfirm: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val ext = PincockTheme.colors
    Column(modifier = Modifier.fillMaxWidth()) {
        PincockTopBar(onBack = onBack, actions = { PincockIconButton(onClick = {}) { Text("⋯") } })
        ScreenBody(horizontalPadding = 20.dp) {
            Text(
                "STEP 1 · 날짜",
                color = cs.primary,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
            )
            Text(state.sessionTitle, style = MaterialTheme.typography.displaySmall, modifier = Modifier.padding(top = 6.dp))
            Text(
                state.groupLabel,
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp),
            )

            PincockCard(modifier = Modifier.padding(top = 18.dp), tone = CardTone.WARM) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(cs.primary),
                        contentAlignment = Alignment.Center,
                    ) { Text("📅", fontSize = 18.sp) }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("iOS 캘린더 연결됨", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "바쁜 시간은 자동으로 빼드려요",
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant,
                        )
                    }
                    PincockChip("✓ ON", tone = ChipTone.SUCCESS)
                }
            }

            Row(
                modifier = Modifier
                    .padding(top = 22.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text("응답 현황 ", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "${state.respondedCount}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = cs.primary,
                    )
                    Text(
                        "/${state.total}",
                        style = MaterialTheme.typography.titleMedium,
                        color = cs.onSurfaceVariant,
                    )
                }
            }
            Row(
                modifier = Modifier.padding(top = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                state.members.forEach { m ->
                    Box {
                        Avatar(name = m.name, size = AvatarSize.MD)
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(if (m.available) ext.success else cs.outlineVariant)
                                .border(2.dp, cs.surface, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                if (m.available) "✓" else "?",
                                fontSize = 7.sp,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }
                }
            }

            Text("이번 주 가능한 날", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(top = 26.dp))
            Spacer(Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                state.days.chunked(7).forEach { week ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        week.forEach { day ->
                            DayCell(day = day, total = state.total, modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            PincockCard(
                modifier = Modifier.padding(top = 22.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(cs.primary)
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                ) {
                    Text(
                        "✨ PIN 추천",
                        color = cs.onPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(state.recommendedLabel, style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "6명 모두 가능 · 가장 빠른 주말",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant,
                    )
                    Row(
                        modifier = Modifier.padding(top = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        state.timeSlots.forEachIndexed { i, t ->
                            val selected = i == state.selectedSlotIndex
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) cs.primary else ext.warmSurface)
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    t,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) cs.onPrimary else cs.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            PincockButton(
                text = "이 시간으로 확정",
                onClick = onConfirm,
                variant = BtnVariant.PRIMARY,
                block = true,
                modifier = Modifier.height(52.dp),
            )
        }
    }
}

@Composable
private fun DayCell(day: CandidateDay, total: Int, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    val ratio = day.count.toFloat() / total
    val bg = when {
        day.busy -> cs.surfaceVariant
        day.best -> cs.primary
        ratio >= 0.7f -> cs.primaryContainer
        ratio >= 0.4f -> cs.secondaryContainer
        else -> cs.surface
    }
    val fg = when {
        day.best -> cs.onPrimary
        day.busy -> cs.onSurfaceVariant
        else -> cs.onSurface
    }
    Box(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(bg)
                .then(if (day.best) Modifier else Modifier.border(1.dp, cs.outlineVariant, RoundedCornerShape(12.dp)))
                .padding(top = 12.dp, bottom = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(day.weekday, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = fg)
            Text("${day.day}", style = MaterialTheme.typography.headlineSmall, color = fg)
            Text(
                if (day.busy) "바쁨" else "${day.count}/$total",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = fg,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
        if (day.best) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .clip(CircleShape)
                    .background(cs.secondary)
                    .padding(horizontal = 6.dp, vertical = 2.dp),
            ) {
                Text("BEST", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = cs.onSecondary)
            }
        }
    }
}

/* ---------- B — when2meet grid (alternate, not wired) ---------------------- */

@Composable
fun WhenBContent(
    state: WhenUiState,
    onBack: () -> Unit,
    onConfirm: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val ext = PincockTheme.colors
    val days = listOf(23 to "금", 24 to "토", 25 to "일", 26 to "월")
    val slots = listOf("11", "13", "15", "17", "19", "21")
    val matrix = listOf(
        listOf(1, 2, 2, 3, 4, 3),
        listOf(3, 4, 5, 5, 6, 5),
        listOf(3, 4, 4, 4, 5, 4),
        listOf(0, 0, 0, 2, 3, 2),
    )
    val max = 6
    Column(modifier = Modifier.fillMaxWidth()) {
        PincockTopBar(title = "언제 만날까?", onBack = onBack, actions = { PincockIconButton(onClick = {}) { Text("↗") } })
        ScreenBody(horizontalPadding = 20.dp) {
            PincockCard(tone = CardTone.WARM) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("🗓️", fontSize = 28.sp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text("각자 가능한 시간 표시해 주세요", style = MaterialTheme.typography.titleSmall)
                        Text("진하게 = 다 가능 · 마감 D-1", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                    }
                    PincockChip("📅 자동", tone = ChipTone.PRIMARY)
                }
            }

            Spacer(Modifier.height(18.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(Modifier.width(32.dp))
                days.forEach { (d, w) ->
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(w, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = cs.onSurfaceVariant)
                        Text("$d", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            slots.forEachIndexed { si, slot ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "${slot}시",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = cs.onSurfaceVariant,
                        modifier = Modifier.width(32.dp),
                    )
                    days.indices.forEach { di ->
                        val v = matrix[di][si]
                        val ratio = v.toFloat() / max
                        val isBest = di == 1 && si == 4
                        val bg = when {
                            isBest -> cs.primary
                            ratio >= 0.83f -> Color(0xFFFF8B70)
                            ratio >= 0.66f -> cs.primaryContainer
                            ratio >= 0.5f -> cs.secondaryContainer
                            ratio >= 0.33f -> ext.warmSurface
                            v == 0 -> cs.surfaceVariant
                            else -> cs.surface
                        }
                        val fg = when {
                            isBest -> cs.onPrimary
                            ratio >= 0.83f -> Color.White
                            else -> cs.onSurface
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(bg)
                                .then(if (v == 0) Modifier.border(1.dp, cs.outlineVariant, RoundedCornerShape(8.dp)) else Modifier)
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                if (v == 0) "—" else "$v/$max",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = fg,
                            )
                        }
                    }
                }
            }

            PincockCard(modifier = Modifier.padding(top = 22.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("✨ 베스트 매치", color = cs.primary, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                        Text("5/24 (토) 19시", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(top = 4.dp))
                        Text("6명 모두 가능", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                    }
                    PincockButton("확정", onClick = onConfirm, variant = BtnVariant.PRIMARY)
                }
            }
        }
    }
}

/* ---------- Previews ------------------------------------------------------- */

private val PreviewWhenState = WhenUiState(
    sessionTitle = "언제 만날까?",
    members = SeedMembers,
    days = SeedDays,
    recommendedLabel = "5월 24일 (토) · 19:00",
    timeSlots = listOf("18:00", "19:00", "20:00", "21:00"),
    loading = false,
)

@Preview(name = "Light")
@Composable
private fun WhenAPreviewLight() = PincockPreview(false) {
    WhenAContent(state = PreviewWhenState, onBack = {}, onConfirm = {})
}

@Preview(name = "Dark", uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun WhenAPreviewDark() = PincockPreview(true) {
    WhenAContent(state = PreviewWhenState, onBack = {}, onConfirm = {})
}

@Preview(name = "WhenB Light")
@Composable
private fun WhenBPreviewLight() = PincockPreview(false) {
    WhenBContent(state = PreviewWhenState, onBack = {}, onConfirm = {})
}
