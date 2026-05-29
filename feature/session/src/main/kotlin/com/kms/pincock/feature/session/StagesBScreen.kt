package com.kms.pincock.feature.session

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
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
import com.kms.pincock.core.model.Session
import com.kms.pincock.core.model.Stage
import com.kms.pincock.core.model.StageStatus
import com.kms.pincock.core.model.dateLabelKo
import com.kms.pincock.core.ui.component.BtnSize
import com.kms.pincock.core.ui.component.BtnVariant
import com.kms.pincock.core.ui.component.ChipSize
import com.kms.pincock.core.ui.component.ChipTone
import com.kms.pincock.core.ui.component.PincockButton
import com.kms.pincock.core.ui.component.PincockChip
import com.kms.pincock.core.ui.component.PincockIconButton
import com.kms.pincock.core.ui.component.PincockTopBar
import com.kms.pincock.core.ui.illustration.PlaceVisual
import com.kms.pincock.core.ui.preview.PincockPreview
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/* ---------- State ---------------------------------------------------------- */

data class StageRowItem(
    val id: String,
    val order: Int,
    val category: String,
    val emoji: String,
    val time: String,
    val status: StageStatus,
    val places: List<PlaceItem>,
) {
    val topPlace: PlaceItem? get() = places.maxByOrNull { it.score }
}

data class StagesBUiState(
    val sessionTitle: String = "",
    val metaLine: String = "",
    val chips: List<String> = emptyList(),
    val stages: List<StageRowItem> = emptyList(),
    val loading: Boolean = true,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class StagesBViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val sessionRepository: SessionRepository,
    private val placeRepository: PlaceRepository,
    private val groupRepository: GroupRepository,
) : ViewModel() {

    private val sessionId: String = savedStateHandle.get<String>("sessionId").orEmpty()

    val state: StateFlow<StagesBUiState> =
        sessionRepository.observeStagesForSession(sessionId)
            .flatMapLatest { stages ->
                val sessionGroupFlow = sessionRepository.observeSession(sessionId)
                    .combine(groupRepository.observeGroups()) { session, groups ->
                        session to groups.firstOrNull { it.id == session?.groupId }
                    }
                if (stages.isEmpty()) {
                    sessionGroupFlow.map { (session, group) -> buildState(session, group, emptyList()) }
                } else {
                    val placeFlows = stages.map { stage ->
                        placeRepository.observePlacesForStage(stage.id)
                    }
                    combine(placeFlows) { placeLists -> placeLists.toList() }
                        .combine(sessionGroupFlow) { placeLists, (session, group) ->
                            buildState(session, group, stages.mapIndexed { i, s -> s to placeLists[i] })
                        }
                }
            }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5_000),
                StagesBUiState(),
            )

    private fun buildState(
        session: Session?,
        group: Group?,
        stagePlaces: List<Pair<Stage, List<com.kms.pincock.core.model.Place>>>,
    ): StagesBUiState = StagesBUiState(
        sessionTitle = session?.let { "${it.title} ${it.emoji}" } ?: "세션",
        metaLine = "${group?.name ?: ""} · ${session?.dateLabelKo() ?: ""}",
        chips = listOfNotNull("D-2", session?.startTime?.let { "${it.formatHm()} 시작" }, session?.let { "${it.attendeeCount}/${it.totalMembers} 참여" }),
        stages = stagePlaces.map { (stage, places) ->
            StageRowItem(
                id = stage.id,
                order = stage.order,
                category = stage.category,
                emoji = stage.emoji,
                time = stage.time?.formatHm() ?: "",
                status = stage.status,
                places = places.map {
                    PlaceItem(it.id, it.name, it.tag, it.emoji, it.seed, it.proposedBy, it.upvotes, it.downvotes)
                },
            )
        },
        loading = false,
    )
}

/* ---------- Stateful entry point (hosts PlaceAdd sheet) -------------------- */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StagesBScreen(
    sessionId: String,
    onBack: () -> Unit,
    viewModel: StagesBViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var addStageId by remember { mutableStateOf<String?>(null) }

    StagesBContent(
        state = state,
        onBack = onBack,
        onAddPlace = { stageId -> addStageId = stageId },
    )

    val targetStage = addStageId
    if (targetStage != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { addStageId = null },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            PlaceAddSheet(
                stageId = targetStage,
                onDismiss = { addStageId = null },
            )
        }
    }
}

/* ---------- Stateless content ---------------------------------------------- */

@Composable
fun StagesBContent(
    state: StagesBUiState,
    onBack: () -> Unit,
    onAddPlace: (stageId: String) -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    Column(modifier = Modifier.fillMaxWidth()) {
        PincockTopBar(
            title = state.sessionTitle,
            onBack = onBack,
            actions = {
                PincockIconButton(onClick = {}, contentDescription = "공유") { Text("↗") }
                PincockIconButton(onClick = {}, contentDescription = "더보기") { Text("⋯") }
            },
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
                .padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
        ) {
            Text(state.metaLine, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
            Row(modifier = Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                state.chips.forEachIndexed { i, c ->
                    PincockChip(c, tone = if (i == 0) ChipTone.PRIMARY else ChipTone.DEFAULT)
                }
            }

            Text("오늘의 코스", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(top = 22.dp))

            Spacer(Modifier.height(14.dp))
            state.stages.forEachIndexed { i, stage ->
                StageTimelineRow(
                    stage = stage,
                    last = i == state.stages.lastIndex,
                    onAddPlace = { onAddPlace(stage.id) },
                )
            }
        }
        }
    }
}

@Composable
private fun StageTimelineRow(stage: StageRowItem, last: Boolean, onAddPlace: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val empty = stage.status == StageStatus.EMPTY
    Row(modifier = Modifier.fillMaxWidth()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(50.dp)) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(if (empty) cs.surfaceVariant else cs.primary)
                    .then(if (empty) Modifier.border(2.dp, cs.outline, CircleShape) else Modifier),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "${stage.order}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (empty) cs.onSurfaceVariant else cs.onPrimary,
                )
            }
            if (!last) {
                Box(
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .width(2.dp)
                        .height(if (empty) 80.dp else 150.dp)
                        .background(cs.outlineVariant),
                )
            }
        }
        Column(modifier = Modifier.weight(1f).padding(bottom = if (last) 6.dp else 22.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stage.emoji, fontSize = 18.sp)
                Text("${stage.order}차 · ${stage.category}", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                if (stage.time.isNotBlank()) {
                    Text(stage.time, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = cs.onSurfaceVariant)
                }
            }

            if (empty) {
                Column(
                    modifier = Modifier
                        .padding(top = 10.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.5.dp, cs.outline, RoundedCornerShape(14.dp))
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text("아직 장소 제안이 없어요", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                    PincockButton(
                        "+ 제안하기",
                        onClick = onAddPlace,
                        variant = BtnVariant.SOFT,
                        size = BtnSize.SM,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            } else {
                Row(modifier = Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("${stage.places.size}개 후보 · 투표 중", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant, modifier = Modifier.weight(1f))
                    stage.topPlace?.let {
                        PincockChip("★ ${it.name}", tone = ChipTone.PRIMARY, size = ChipSize.MD)
                    }
                }
                Row(
                    modifier = Modifier
                        .padding(top = 10.dp)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    stage.places.forEachIndexed { i, p ->
                        MiniPlaceCard(place = p, index = i + 1, top = p.id == stage.topPlace?.id)
                    }
                    Box(
                        modifier = Modifier
                            .width(96.dp)
                            .height(140.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.5.dp, cs.outline, RoundedCornerShape(14.dp))
                            .clickable(onClick = onAddPlace),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("+ 제안", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = cs.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniPlaceCard(place: PlaceItem, index: Int, top: Boolean) {
    val cs = MaterialTheme.colorScheme
    val ext = PincockTheme.colors
    Column(
        modifier = Modifier
            .width(156.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(cs.surface)
            .border(
                width = if (top) 1.5.dp else 1.dp,
                color = if (top) cs.primary else cs.outlineVariant,
                shape = RoundedCornerShape(14.dp),
            ),
    ) {
        Box {
            PlaceVisual(emoji = place.emoji, seed = place.seed, height = 84.dp, width = 156.dp)
            Box(
                modifier = Modifier
                    .padding(6.dp)
                    .clip(CircleShape)
                    .background(if (top) cs.primary else cs.surface)
                    .padding(horizontal = 7.dp, vertical = 2.dp),
            ) {
                Text(
                    if (top) "★ 1위" else "#$index",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (top) cs.onPrimary else cs.onSurface,
                )
            }
        }
        Column(modifier = Modifier.padding(10.dp)) {
            Text(place.name, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(place.tag, fontSize = 10.sp, color = cs.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 2.dp))
            Row(modifier = Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(
                    modifier = Modifier.clip(CircleShape).background(ext.successTint).semantics { contentDescription = "추천" }.padding(horizontal = 7.dp, vertical = 2.dp),
                ) { Text("▲ ${place.upvotes}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ext.success) }
                Box(
                    modifier = Modifier.clip(CircleShape).background(cs.surfaceVariant).semantics { contentDescription = "비추천" }.padding(horizontal = 7.dp, vertical = 2.dp),
                ) { Text("▼ ${place.downvotes}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = cs.onSurfaceVariant) }
            }
        }
    }
}

/* ---------- PlaceAdd sheet (own small VM, takes stageId) ------------------- */

data class PlaceAddUiState(
    val url: String = "",
    val submitting: Boolean = false,
) {
    val canSubmit: Boolean get() = url.isNotBlank() && !submitting
}

@HiltViewModel(assistedFactory = PlaceAddViewModel.Factory::class)
class PlaceAddViewModel @dagger.assisted.AssistedInject constructor(
    @dagger.assisted.Assisted private val stageId: String,
    private val placeRepository: PlaceRepository,
) : ViewModel() {

    @dagger.assisted.AssistedFactory
    interface Factory {
        fun create(stageId: String): PlaceAddViewModel
    }

    private val _state = kotlinx.coroutines.flow.MutableStateFlow(PlaceAddUiState())
    val state: StateFlow<PlaceAddUiState> = _state

    fun onUrlChange(value: String) {
        _state.value = _state.value.copy(url = value)
    }

    fun submit(onDone: () -> Unit) {
        val current = _state.value
        if (!current.canSubmit) return
        _state.value = current.copy(submitting = true)
        viewModelScope.launch {
            placeRepository.proposePlaceByUrl(stageId, current.url)
            _state.value = PlaceAddUiState()
            onDone()
        }
    }
}

@Composable
fun PlaceAddSheet(
    stageId: String,
    onDismiss: () -> Unit,
    viewModel: PlaceAddViewModel = hiltViewModel(
        creationCallback = { factory: PlaceAddViewModel.Factory -> factory.create(stageId) },
    ),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val clipboard = LocalClipboardManager.current
    PlaceAddContent(
        state = state,
        onUrlChange = viewModel::onUrlChange,
        onPaste = { clipboard.getText()?.text?.let(viewModel::onUrlChange) },
        onSubmit = { viewModel.submit(onDismiss) },
        onClose = onDismiss,
    )
}

@Composable
fun PlaceAddContent(
    state: PlaceAddUiState,
    onUrlChange: (String) -> Unit,
    onPaste: () -> Unit,
    onSubmit: () -> Unit,
    onClose: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val ext = PincockTheme.colors
    Column(modifier = Modifier.imePadding().padding(start = 20.dp, end = 20.dp, bottom = 28.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("📌 장소 제안", style = MaterialTheme.typography.headlineSmall)
            PincockIconButton(onClick = onClose, contentDescription = "닫기") { Text("✕") }
        }
        Text("카카오·네이버 지도에서 공유 → URL", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant, modifier = Modifier.padding(top = 2.dp))

        Text("지도 URL", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 18.dp))
        OutlinedTextField(
            value = state.url,
            onValueChange = onUrlChange,
            modifier = Modifier
                .padding(top = 8.dp)
                .fillMaxWidth(),
            singleLine = true,
            placeholder = {
                Text(
                    "https://place.map.kakao.com/…",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = cs.onSurfaceVariant,
                )
            },
            leadingIcon = { Text("🔗", fontSize = 16.sp) },
            shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            horizontalArrangement = Arrangement.End,
        ) {
            PincockButton("📋 붙여넣기", onClick = onPaste, variant = BtnVariant.GHOST, size = BtnSize.SM)
        }

        Row(
            modifier = Modifier
                .padding(top = 10.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(cs.secondaryContainer)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("💡", fontSize = 14.sp)
            Text(
                "카카오/네이버 지도의 공유 → Pin으로 자동 인식되게 처리 예정",
                fontSize = 11.sp,
                color = cs.onSecondaryContainer,
            )
        }

        Spacer(Modifier.height(16.dp))
        PincockButton(
            text = if (state.submitting) "추가 중…" else "후보로 추가",
            onClick = onSubmit,
            variant = BtnVariant.PRIMARY,
            block = true,
            enabled = state.canSubmit,
            modifier = Modifier.height(48.dp),
        )
    }
}

/* ---------- Previews ------------------------------------------------------- */

private val PreviewStagesBState = StagesBUiState(
    sessionTitle = "홍대 모임 🍻",
    metaLine = "대학 친구들 · 5/24 (토)",
    chips = listOf("D-2", "19:00 시작", "5/6 참여"),
    stages = listOf(
        StageRowItem("s1", 1, "식사", "🍽", "19:00", StageStatus.VOTING, PreviewPlaces),
        StageRowItem("s2", 2, "술", "🍷", "21:00", StageStatus.VOTING, listOf(
            PlaceItem("w1", "연남동 와인바", "🍷 와인바", "🍷", 0, "혜린", 4, 0),
            PlaceItem("w2", "홍대 이자카야", "🍶 이자카야", "🍶", 2, "경수", 3, 1),
        )),
        StageRowItem("s3", 3, "카페", "☕", "23:00", StageStatus.EMPTY, emptyList()),
    ),
    loading = false,
)

@Preview(name = "Light")
@Composable
private fun StagesBPreviewLight() = PincockPreview(false) {
    StagesBContent(PreviewStagesBState, {}, {})
}

@Preview(name = "Dark", uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun StagesBPreviewDark() = PincockPreview(true) {
    StagesBContent(PreviewStagesBState, {}, {})
}

@Preview(name = "PlaceAdd Light")
@Composable
private fun PlaceAddPreviewLight() = PincockPreview(false) {
    PlaceAddContent(PlaceAddUiState(url = "https://place.map.kakao.com/27381"), {}, {}, {}, {})
}
