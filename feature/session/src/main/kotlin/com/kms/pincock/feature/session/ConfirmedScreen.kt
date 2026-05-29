package com.kms.pincock.feature.session

import android.content.Context
import android.content.Intent
import android.provider.CalendarContract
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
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
import com.kms.pincock.core.model.dateLabelKo
import com.kms.pincock.core.ui.component.AvatarStack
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
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import javax.inject.Inject

/* ---------- State ---------------------------------------------------------- */

data class ConfirmedUiState(
    val dateLabel: String = "",
    val groupLabel: String = "",
    val attendeeNames: List<String> = emptyList(),
    val placeName: String = "",
    val placeTag: String = "",
    val placeEmoji: String = "🍷",
    val placeSeed: Int = 0,
    val shareText: String = "",
    val eventEpochMillis: Long? = null,
    val loading: Boolean = true,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ConfirmedViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val sessionRepository: SessionRepository,
    private val placeRepository: PlaceRepository,
    private val groupRepository: GroupRepository,
) : ViewModel() {

    private val sessionId: String = savedStateHandle.get<String>("sessionId").orEmpty()
    private val stageId: String = savedStateHandle.get<String>("stageId").orEmpty()

    val state: StateFlow<ConfirmedUiState> =
        sessionRepository.observeStagesForSession(sessionId)
            .flatMapLatest { stages ->
                val stage = stages.firstOrNull { it.id == stageId } ?: stages.firstOrNull()
                val winningId = stage?.winningPlaceId
                val placeFlow = winningId?.let { placeRepository.observePlace(it) } ?: flowOf(null)
                combine(
                    sessionRepository.observeSession(sessionId),
                    placeFlow,
                    groupRepository.observeGroups(),
                ) { session, place, groups ->
                    val group = groups.firstOrNull { it.id == session?.groupId }
                    buildState(session, stage, place, group)
                }
            }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5_000),
                ConfirmedUiState(),
            )

    private fun buildState(session: Session?, stage: Stage?, place: Place?, group: Group?): ConfirmedUiState {
        val dateLabel = session?.dateLabelKo() ?: ""
        val placeName = place?.name ?: "연남동 와인바"
        val epochMillis = session?.let { s ->
            s.startTime?.let { t ->
                LocalDateTime(s.date, t).toInstant(TimeZone.currentSystemDefault()).toEpochMilliseconds()
            }
        }
        return ConfirmedUiState(
            dateLabel = dateLabel,
            groupLabel = "${group?.name ?: ""} · ${session?.attendeeCount ?: 0}명 참여",
            // TODO: real members when model supports it
            attendeeNames = listOf("지", "민", "혜", "도", "경"),
            placeName = placeName,
            placeTag = place?.tag ?: "🍷 와인바",
            placeEmoji = place?.emoji ?: stage?.emoji ?: "🍷",
            placeSeed = place?.seed ?: 0,
            shareText = "📌 $placeName · $dateLabel\n핀콕에서 자세히 보기",
            eventEpochMillis = epochMillis,
            loading = false,
        )
    }
}

/* ---------- Stateful entry point (ConfirmedA wired) ------------------------ */

@Composable
fun ConfirmedScreen(
    sessionId: String,
    stageId: String,
    onBack: () -> Unit,
    onShare: () -> Unit,
    viewModel: ConfirmedViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    ConfirmedAContent(
        state = state,
        onBack = onBack,
        onShare = onShare,
        onAddCalendar = { addToCalendar(context, state.placeName, state.eventEpochMillis) },
        onCopyLink = { clipboard.setText(AnnotatedString(state.shareText)) },
    )
}

/**
 * Opens the system calendar app's "new event" UI prefilled with the confirmed place/time.
 * We do NOT use resolveActivity() to guard — on targetSdk 30+ it is subject to package
 * visibility filtering and returns null even when a calendar app exists, silently disabling
 * the button. startActivity() on an implicit intent is exempt; we catch the no-handler case.
 */
private fun addToCalendar(context: Context, title: String, beginMillis: Long?) {
    val intent = Intent(Intent.ACTION_INSERT).apply {
        data = CalendarContract.Events.CONTENT_URI
        putExtra(CalendarContract.Events.TITLE, title)
        beginMillis?.let { putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, it) }
    }
    try {
        context.startActivity(intent)
    } catch (_: android.content.ActivityNotFoundException) {
        // No calendar app installed — no-op (mock build).
    }
}

/* ---------- A — celebration hero ------------------------------------------- */

@Composable
fun ConfirmedAContent(
    state: ConfirmedUiState,
    onBack: () -> Unit,
    onShare: () -> Unit,
    onAddCalendar: () -> Unit = {},
    onCopyLink: () -> Unit = {},
) {
    val cs = MaterialTheme.colorScheme
    Column(modifier = Modifier.fillMaxWidth()) {
        PincockTopBar(onBack = onBack, actions = { PincockIconButton(onClick = onShare, contentDescription = "공유") { Text("↗") } })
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
        ScreenBody(horizontalPadding = 20.dp) {
            PincockCard(tone = CardTone.WARM, contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 28.dp, bottom = 24.dp, start = 22.dp, end = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    PincockMascot(mood = KokiMood.PARTY, modifier = Modifier.size(140.dp))
                    Text(
                        "약속이 정해졌어요!",
                        style = PincockTheme.typo.handAccent,
                        color = cs.primary,
                        fontSize = 22.sp,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                    Text(state.dateLabel, style = MaterialTheme.typography.displaySmall, modifier = Modifier.padding(top = 6.dp))
                    Text(
                        state.groupLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                    Spacer(Modifier.height(18.dp))
                    AvatarStack(names = state.attendeeNames, size = AvatarSize.MD)
                }
            }

            PincockCard(modifier = Modifier.padding(top = 14.dp), contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)) {
                Box {
                    PlaceVisual(emoji = state.placeEmoji, seed = state.placeSeed, height = 140.dp)
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        PincockChip("10분")
                    }
                }
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(state.placeName, style = MaterialTheme.typography.headlineSmall)
                    Text(
                        state.placeTag,
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                        modifier = Modifier.padding(top = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        PincockChip("🗺 길찾기")
                        PincockChip("📞 전화")
                        PincockChip("🪑 예약")
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
            PincockButton(
                text = "단톡방에 핀콕 카드 보내기",
                onClick = onShare,
                variant = BtnVariant.PRIMARY,
                block = true,
                modifier = Modifier.height(52.dp),
            )
            Row(modifier = Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PincockButton("📅 캘린더", onClick = onAddCalendar, variant = BtnVariant.OUTLINE, modifier = Modifier.weight(1f))
                PincockButton("🔗 링크 복사", onClick = onCopyLink, variant = BtnVariant.OUTLINE, modifier = Modifier.weight(1f))
            }
        }
        }
    }
}

/* ---------- B — itinerary checklist (alternate, not wired) ----------------- */

private data class ItineraryStep(
    val time: String,
    val title: String,
    val sub: String,
    val done: Boolean = false,
    val primary: Boolean = false,
    val muted: Boolean = false,
)

@Composable
fun ConfirmedBContent(
    state: ConfirmedUiState,
    onBack: () -> Unit,
    onShare: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val steps = listOf(
        ItineraryStep("18:30", "홍대입구역 9번 출구 집합", "경민이 늦을 수도 있음", done = true),
        ItineraryStep("19:00", "${state.placeName} 도착", "🍷 1차 · 6명 예약", primary = true),
        ItineraryStep("21:00", "2차는 그때 정해요", "maybe 이자카야?", muted = true),
    )
    Column(modifier = Modifier.fillMaxWidth()) {
        PincockTopBar(title = "확정 완료", onBack = onBack, actions = { PincockIconButton(onClick = onShare, contentDescription = "공유") { Text("↗") } })
        ScreenBody(horizontalPadding = 20.dp) {
            PincockCard(tone = CardTone.SOFT) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Column(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(cs.primary),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text("MAY · SAT", color = cs.onPrimary, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                        Text("24", color = cs.onPrimary, fontSize = 36.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("홍대 모임 🍻", style = MaterialTheme.typography.headlineSmall)
                        Text(state.groupLabel, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                        Row(modifier = Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            AvatarStack(names = state.attendeeNames, size = AvatarSize.SM, extra = 1)
                            Text("5/6", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant, modifier = Modifier.padding(start = 6.dp))
                        }
                    }
                }
            }

            Text("ITINERARY", color = cs.primary, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(top = 22.dp))
            Text("그날의 흐름", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(top = 4.dp))

            Spacer(Modifier.height(16.dp))
            steps.forEachIndexed { i, step ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(36.dp)) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(
                                    when {
                                        step.primary -> cs.primary
                                        step.done -> PincockTheme.colors.success
                                        else -> cs.surface
                                    },
                                )
                                .then(if (step.primary || step.done) Modifier else Modifier.border(2.dp, cs.outline, RoundedCornerShape(999.dp))),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                if (step.done) "✓" else if (step.primary) "◆" else "${i + 1}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (step.primary || step.done) cs.onPrimary else cs.onSurfaceVariant,
                            )
                        }
                        if (i != steps.lastIndex) {
                            Box(modifier = Modifier.padding(top = 4.dp).width(2.dp).height(48.dp).background(cs.outlineVariant))
                        }
                    }
                    Column(modifier = Modifier.weight(1f).padding(start = 6.dp, bottom = if (i == steps.lastIndex) 0.dp else 22.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(step.time, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = if (step.primary) cs.primary else cs.onSurfaceVariant)
                            if (step.primary) PincockChip("장소 확정", tone = ChipTone.PRIMARY)
                        }
                        Text(step.title, style = MaterialTheme.typography.titleSmall, color = if (step.muted) cs.onSurfaceVariant else cs.onSurface, modifier = Modifier.padding(top = 4.dp))
                        Text(step.sub, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant, modifier = Modifier.padding(top = 2.dp))
                    }
                }
            }

            PincockCard(modifier = Modifier.padding(top = 16.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    PlaceVisual(emoji = state.placeEmoji, seed = state.placeSeed, height = 64.dp, width = 64.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(state.placeName, style = MaterialTheme.typography.titleSmall)
                        Text(
                            state.placeTag,
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            Row(modifier = Modifier.padding(top = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PincockButton("↗ 공유", onClick = onShare, variant = BtnVariant.PRIMARY, modifier = Modifier.weight(1f))
                PincockButton("📅 캘린더", onClick = {}, variant = BtnVariant.OUTLINE, modifier = Modifier.weight(1f))
            }
        }
    }
}

/* ---------- Previews ------------------------------------------------------- */

private val PreviewConfirmedState = ConfirmedUiState(
    dateLabel = "5/24 (토) 19:00",
    groupLabel = "대학 친구들 · 5명 참여",
    attendeeNames = listOf("지", "민", "혜", "도", "경"),
    placeName = "연남동 와인바",
    placeTag = "🍷 와인바",
    placeEmoji = "🍷",
    placeSeed = 0,
    loading = false,
)

@Preview(name = "Light")
@Composable
private fun ConfirmedAPreviewLight() = PincockPreview(false) {
    ConfirmedAContent(PreviewConfirmedState, {}, {})
}

@Preview(name = "Dark", uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ConfirmedAPreviewDark() = PincockPreview(true) {
    ConfirmedAContent(PreviewConfirmedState, {}, {})
}

@Preview(name = "ConfirmedB Light")
@Composable
private fun ConfirmedBPreviewLight() = PincockPreview(false) {
    ConfirmedBContent(PreviewConfirmedState, {}, {})
}
