package com.kms.pincock.feature.session

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.kms.pincock.core.data.repository.GroupRepository
import com.kms.pincock.core.data.repository.PlaceRepository
import com.kms.pincock.core.data.repository.SessionRepository
import com.kms.pincock.core.designsystem.component.KokiMood
import com.kms.pincock.core.designsystem.component.PincockMascot
import com.kms.pincock.core.designsystem.theme.PincockTheme
import com.kms.pincock.core.model.Group
import com.kms.pincock.core.model.Place
import com.kms.pincock.core.model.Session
import com.kms.pincock.core.model.Stage
import com.kms.pincock.core.model.StageStatus
import com.kms.pincock.core.model.dateLabelKo
import com.kms.pincock.core.ui.component.BtnVariant
import com.kms.pincock.core.ui.component.ChipTone
import com.kms.pincock.core.ui.component.PincockButton
import com.kms.pincock.core.ui.component.PincockChip
import com.kms.pincock.core.ui.component.PincockIconButton
import com.kms.pincock.core.ui.component.PincockTopBar
import com.kms.pincock.core.ui.illustration.MapArt
import com.kms.pincock.core.ui.illustration.MapPinSpec
import com.kms.pincock.core.ui.illustration.PlaceVisual
import com.kms.pincock.core.ui.preview.PincockPreview
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalTime
import javax.inject.Inject

/* ---------- State ---------------------------------------------------------- */

data class PlaceItem(
    val id: String,
    val name: String,
    val tag: String,
    val emoji: String,
    val seed: Int,
    val proposedBy: String,
    val upvotes: Int,
    val downvotes: Int,
) {
    val score: Int get() = upvotes - downvotes
}

data class StageTabItem(
    val id: String,
    val order: Int,
    val category: String,
    val emoji: String,
    val status: StageStatus,
)

data class StagesAUiState(
    val sessionTitle: String = "",
    val metaLine: String = "",
    val dDay: String = "",
    val attendees: String = "",
    val tabs: List<StageTabItem> = emptyList(),
    val activeStageId: String? = null,
    val activeCategory: String = "",
    val activeEmoji: String = "",
    val activeOrder: Int = 1,
    val activeTime: String = "",
    val places: List<PlaceItem> = emptyList(),
    val loading: Boolean = true,
) {
    val topPlaceId: String? get() = places.maxByOrNull { it.score }?.id
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class StagesAViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val sessionRepository: SessionRepository,
    private val placeRepository: PlaceRepository,
    private val groupRepository: GroupRepository,
) : ViewModel() {

    private val sessionId: String = savedStateHandle.get<String>("sessionId").orEmpty()
    private val selectedStageId = MutableStateFlow<String?>(null)

    val state: StateFlow<StagesAUiState> =
        combine(
            sessionRepository.observeSession(sessionId),
            sessionRepository.observeStagesForSession(sessionId),
            selectedStageId,
            groupRepository.observeGroups(),
        ) { session, stages, selected, groups ->
            val group = groups.firstOrNull { it.id == session?.groupId }
            StageInputs(session, stages, selected, group)
        }.flatMapLatest { (session, stages, selected, group) ->
            val active = stages.firstOrNull { it.id == selected } ?: stages.firstOrNull()
            val placesFlow = active?.let { placeRepository.observePlacesForStage(it.id) } ?: flowOf(emptyList())
            placesFlow.let { pf ->
                pf.map { places -> buildState(session, stages, active, places, group) }
            }
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            StagesAUiState(),
        )

    fun selectStage(stageId: String) {
        selectedStageId.value = stageId
    }

    fun vote(placeId: String, upvote: Boolean) {
        viewModelScope.launch { placeRepository.vote(placeId, upvote) }
    }

    fun confirmStage(stageId: String, winningPlaceId: String) {
        viewModelScope.launch { sessionRepository.confirmStage(stageId, winningPlaceId) }
    }

    private data class StageInputs(
        val session: Session?,
        val stages: List<Stage>,
        val selected: String?,
        val group: Group?,
    )

    private fun buildState(
        session: Session?,
        stages: List<Stage>,
        active: Stage?,
        places: List<Place>,
        group: Group?,
    ): StagesAUiState = StagesAUiState(
        sessionTitle = session?.let { "${it.title} ${it.emoji}" } ?: "세션",
        metaLine = "${group?.name ?: ""} · ${session?.dateLabelKo() ?: ""}",
        dDay = "D-2",
        attendees = session?.let { "${it.attendeeCount}/${it.totalMembers} 참여" } ?: "",
        tabs = stages.map { StageTabItem(it.id, it.order, it.category, it.emoji, it.status) },
        activeStageId = active?.id,
        activeCategory = active?.category ?: "",
        activeEmoji = active?.emoji ?: "",
        activeOrder = active?.order ?: 1,
        activeTime = active?.time?.formatHm() ?: "",
        places = places.map { it.toItem() },
        loading = false,
    )
}

private fun Place.toItem() = PlaceItem(
    id = id, name = name, tag = tag, emoji = emoji, seed = seed,
    proposedBy = proposedBy, upvotes = upvotes, downvotes = downvotes,
)

internal fun LocalTime.formatHm(): String =
    "%02d:%02d".format(hour, minute)

/* ---------- Stateful entry point ------------------------------------------- */

@Composable
fun StagesAScreen(
    sessionId: String,
    onBack: () -> Unit,
    onConfirm: (sessionId: String, stageId: String) -> Unit,
    onAddPlace: () -> Unit,
    viewModel: StagesAViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val activeIdx = state.tabs.indexOfFirst { it.id == state.activeStageId }
    StagesAContent(
        state = state,
        onBack = onBack,
        onSelectTab = viewModel::selectStage,
        onVote = viewModel::vote,
        onAddPlace = onAddPlace,
        onConfirmStage = {
            val stageId = state.activeStageId
            val winning = state.topPlaceId
            if (stageId != null && winning != null) {
                viewModel.confirmStage(stageId, winning)
                onConfirm(sessionId, stageId)
            }
        },
        onPrev = { if (activeIdx > 0) viewModel.selectStage(state.tabs[activeIdx - 1].id) },
        onNext = { if (activeIdx in 0 until state.tabs.lastIndex) viewModel.selectStage(state.tabs[activeIdx + 1].id) },
        canPrev = activeIdx > 0,
        canNext = activeIdx >= 0 && activeIdx < state.tabs.lastIndex,
        canConfirm = state.places.isNotEmpty() && state.topPlaceId != null,
    )
}

/* ---------- Stateless content ---------------------------------------------- */

@Composable
fun StagesAContent(
    state: StagesAUiState,
    onBack: () -> Unit,
    onSelectTab: (String) -> Unit,
    onVote: (placeId: String, upvote: Boolean) -> Unit,
    onAddPlace: () -> Unit,
    onConfirmStage: () -> Unit,
    onPrev: () -> Unit = {},
    onNext: () -> Unit = {},
    canPrev: Boolean = false,
    canNext: Boolean = false,
    canConfirm: Boolean = false,
) {
    val cs = MaterialTheme.colorScheme
    Column(modifier = Modifier.fillMaxWidth()) {
        PincockTopBar(
            title = state.sessionTitle,
            onBack = onBack,
            actions = { PincockIconButton(onClick = {}, contentDescription = "더보기") { Text("⋯") } },
        )
        if (state.loading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 80.dp),
                contentAlignment = Alignment.Center,
            ) {
                PincockMascot(mood = KokiMood.THINKING, modifier = Modifier.size(72.dp))
            }
        } else {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp),
        ) {
            Column(modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 14.dp)) {
                Text(state.metaLine, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                Row(modifier = Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (state.dDay.isNotBlank()) PincockChip(state.dDay, tone = ChipTone.PRIMARY)
                    if (state.attendees.isNotBlank()) PincockChip(state.attendees)
                }
            }

            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(start = 16.dp, end = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                state.tabs.forEach { tab ->
                    StageTabChip(
                        tab = tab,
                        active = tab.id == state.activeStageId,
                        onClick = { onSelectTab(tab.id) },
                    )
                }
            }

            Column(modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "STAGE ${state.activeOrder} · ${state.activeCategory} ${state.activeEmoji}",
                            color = cs.primary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text("어디서 먹을까?", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(top = 4.dp))
                    }
                    if (state.activeTime.isNotBlank()) PincockChip(state.activeTime, tone = ChipTone.SOLID)
                }
                Text(
                    "후보 ${state.places.size} · 마감 23시간 47분",
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }

            Box(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp)) {
                MapArt(
                    pins = state.places.take(3).mapIndexed { i, p ->
                        MapPinSpec(
                            nx = 0.25f + i * 0.22f,
                            ny = 0.30f - i * 0.04f,
                            n = i + 1,
                            votes = p.upvotes,
                            isTop = p.id == state.topPlaceId,
                        )
                    },
                    height = 150.dp,
                )
            }

            Column(
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                state.places.forEachIndexed { i, p ->
                    VoteCardCompact(
                        place = p,
                        index = i + 1,
                        top = p.id == state.topPlaceId,
                        onUpvote = { onVote(p.id, true) },
                        onDownvote = { onVote(p.id, false) },
                    )
                }
                AddPlaceButton(onClick = onAddPlace)
            }

            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .background(cs.surface)
                    .border(1.dp, cs.outlineVariant, CircleShape)
                    .padding(5.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PincockButton("← 이전", onClick = onPrev, variant = BtnVariant.GHOST, enabled = canPrev, modifier = Modifier.weight(1f))
                PincockButton("${state.activeOrder}차 확정", onClick = onConfirmStage, variant = BtnVariant.PRIMARY, enabled = canConfirm, modifier = Modifier.weight(1.4f))
                PincockButton("다음 →", onClick = onNext, variant = BtnVariant.GHOST, enabled = canNext, modifier = Modifier.weight(1f))
            }
            Spacer(Modifier.height(24.dp))
        }
        }
    }
}

@Composable
private fun StageTabChip(tab: StageTabItem, active: Boolean, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .width(92.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (active) cs.primaryContainer else cs.surface)
            .border(
                width = if (active) 1.5.dp else 1.dp,
                color = if (active) cs.primary else cs.outlineVariant,
                shape = RoundedCornerShape(14.dp),
            )
            .clickable(onClick = onClick)
            .padding(top = 10.dp, bottom = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(tab.emoji, fontSize = 22.sp)
        Text(
            "${tab.order}차",
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold,
            color = if (active) cs.primary else cs.onSurface,
            modifier = Modifier.padding(top = 4.dp),
        )
        Text(
            tab.category,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = if (active) cs.primary else cs.onSurfaceVariant,
            modifier = Modifier.padding(top = 2.dp),
        )
    }
}

@Composable
internal fun VoteCardCompact(
    place: PlaceItem,
    index: Int,
    top: Boolean,
    onUpvote: () -> Unit,
    onDownvote: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val ext = PincockTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(cs.surface)
            .border(
                width = if (top) 1.5.dp else 1.dp,
                color = if (top) cs.primary else cs.outlineVariant,
                shape = RoundedCornerShape(14.dp),
            )
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        PlaceVisual(emoji = place.emoji, seed = place.seed, height = 52.dp, width = 52.dp)
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (top) cs.primary else cs.surfaceVariant)
                        .padding(horizontal = 7.dp, vertical = 2.dp),
                ) {
                    Text(
                        if (top) "★ 1위" else "#$index",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (top) cs.onPrimary else cs.onSurfaceVariant,
                    )
                }
                Text(
                    place.name,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                "${place.tag} · ${place.proposedBy} 추천",
                fontSize = 11.sp,
                color = cs.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(ext.successTint)
                    .clickable(onClick = onUpvote)
                    .semantics { contentDescription = "추천" }
                    .padding(horizontal = 9.dp, vertical = 4.dp),
            ) {
                Text("▲ ${place.upvotes}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ext.success)
            }
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(cs.surfaceVariant)
                    .clickable(onClick = onDownvote)
                    .semantics { contentDescription = "비추천" }
                    .padding(horizontal = 9.dp, vertical = 4.dp),
            ) {
                Text("▼ ${place.downvotes}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = cs.onSurfaceVariant)
            }
        }
    }
}

@Composable
internal fun AddPlaceButton(onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.5.dp, cs.outline, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text("+ URL로 장소 제안", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = cs.onSurfaceVariant)
    }
}

/* ---------- Previews ------------------------------------------------------- */

internal val PreviewPlaces = listOf(
    PlaceItem("p1", "망원 파스타", "🍝 이탈리안", "🍝", 1, "민지", 4, 1),
    PlaceItem("p2", "연남 한식다이닝", "🍚 한식", "🍱", 0, "지우", 3, 0),
    PlaceItem("p3", "홍대 스시", "🍣 일식", "🍣", 4, "도현", 2, 2),
)

private val PreviewStagesAState = StagesAUiState(
    sessionTitle = "홍대 모임 🍻",
    metaLine = "대학 친구들 · 5/24 (토) 19:00",
    dDay = "D-2",
    attendees = "5/6 참여",
    tabs = listOf(
        StageTabItem("p1s", 1, "식사", "🍽", StageStatus.VOTING),
        StageTabItem("p2s", 2, "술", "🍷", StageStatus.VOTING),
        StageTabItem("p3s", 3, "카페", "☕", StageStatus.EMPTY),
    ),
    activeStageId = "p1s",
    activeCategory = "식사",
    activeEmoji = "🍽",
    activeOrder = 1,
    activeTime = "19:00",
    places = PreviewPlaces,
    loading = false,
)

@Preview(name = "Light")
@Composable
private fun StagesAPreviewLight() = PincockPreview(false) {
    StagesAContent(PreviewStagesAState, {}, {}, { _, _ -> }, {}, {})
}

@Preview(name = "Dark", uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun StagesAPreviewDark() = PincockPreview(true) {
    StagesAContent(PreviewStagesAState, {}, {}, { _, _ -> }, {}, {})
}
