package com.kms.pincock.feature.viral

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kms.pincock.core.designsystem.component.KokiMood
import com.kms.pincock.core.designsystem.component.PincockMascot
import com.kms.pincock.core.model.Session
import com.kms.pincock.core.model.SessionStatus
import com.kms.pincock.core.designsystem.theme.PincockTheme
import com.kms.pincock.core.ui.component.PincockButton
import com.kms.pincock.core.ui.component.BtnVariant
import com.kms.pincock.core.ui.component.PincockTopBar
import com.kms.pincock.core.ui.preview.PincockPreview
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

/* ── UiState ──────────────────────────────────────────────────────────────── */

sealed interface KakaoShareUiState {
    data object Loading : KakaoShareUiState
    data class Success(val session: Session, val groupName: String) : KakaoShareUiState
    data class Error(val message: String) : KakaoShareUiState
}

/* ── Stateful Screen ──────────────────────────────────────────────────────── */

@Composable
fun KakaoShareScreen(
    sessionId: String,
    onBack: () -> Unit,
    viewModel: KakaoShareViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    KakaoShareContent(
        state = state,
        onBack = onBack,
        onShare = { context.shareText(viewModel.shareText()) },
    )
}

/* ── Stateless Content ────────────────────────────────────────────────────── */

@Composable
fun KakaoShareContent(
    state: KakaoShareUiState,
    onBack: () -> Unit,
    onShare: () -> Unit,
) {
    Scaffold(
        topBar = {
            PincockTopBar(title = "카카오 공유", onBack = onBack)
        },
    ) { innerPadding ->
        when (state) {
            is KakaoShareUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    PincockMascot(
                        mood = KokiMood.THINKING,
                        modifier = Modifier.size(80.dp),
                    )
                }
            }

            is KakaoShareUiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        PincockMascot(mood = KokiMood.SLEEPY, modifier = Modifier.size(80.dp))
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            is KakaoShareUiState.Success -> {
                KakaoShareSuccessBody(
                    session = state.session,
                    groupName = state.groupName,
                    onShare = onShare,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                )
            }
        }
    }
}

@Composable
private fun KakaoShareSuccessBody(
    session: Session,
    groupName: String,
    onShare: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = PincockTheme.colors
    val cs = MaterialTheme.colorScheme

    Column(modifier = modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
        Text(
            text = "카톡 단톡방에 공유해요",
            style = MaterialTheme.typography.titleMedium,
            color = cs.onBackground,
        )
        Text(
            text = "아래 카드가 친구들에게 전달돼요",
            style = MaterialTheme.typography.bodySmall,
            color = cs.onSurfaceVariant,
        )

        Spacer(Modifier.height(16.dp))

        /* ── Share Card Preview ─────────────────────────────────────────── */
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(cs.surface),
        ) {
            Column {
                /* Hero strip */
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    cs.primary,
                                    Color(0xFFFF8B70),
                                ),
                            ),
                        )
                        .padding(start = 16.dp, top = 14.dp, bottom = 14.dp, end = 72.dp),
                ) {
                    Column {
                        Text(
                            text = "📌 약속이 정해졌어요",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            letterSpacing = 0.08.sp,
                        )
                        Spacer(Modifier.height(4.dp))
                        val dateLabel = with(session) {
                            "${date.monthNumber}/${date.dayOfMonth} · ${
                                startTime?.let { String.format("%02d:%02d", it.hour, it.minute) } ?: ""
                            }"
                        }
                        Text(
                            text = dateLabel,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = (-56).dp, bottom = (-16).dp),
                    ) {
                        PincockMascot(mood = KokiMood.PARTY, modifier = Modifier.size(56.dp))
                    }
                }

                /* Body */
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                    /* Stage rows (up to 2) */
                    val stageItems = listOf(
                        Triple("🍷", "1차", session.stageIds.getOrNull(0)?.let { "연남동 와인바" } ?: session.title),
                        Triple("🍶", "2차", session.stageIds.getOrNull(1)?.let { "홍대 이자카야" } ?: ""),
                    )

                    stageItems.forEachIndexed { idx, (emoji, round, place) ->
                        if (place.isBlank()) return@forEachIndexed
                        if (idx > 0) {
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 10.dp),
                                color = cs.outlineVariant,
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (idx == 0) cs.primaryContainer else ext.softSurface,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(text = emoji, fontSize = 16.sp)
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "$round · ${
                                        session.startTime?.let {
                                            val h = it.hour + (idx * 2)
                                            String.format("%02d:00", h)
                                        } ?: ""
                                    }",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (idx == 0) cs.primary else cs.onSurfaceVariant,
                                    letterSpacing = 0.04.sp,
                                )
                                Text(
                                    text = place,
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    /* Participants row */
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(cs.surfaceVariant)
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AvatarStack(count = minOf(session.attendeeCount, 5))
                        Spacer(Modifier.weight(1f))
                        Text(
                            text = "${session.attendeeCount}/${session.totalMembers} 참여",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = cs.onSurfaceVariant,
                        )
                    }
                }

                /* Footer CTA */
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(cs.primary)
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "핀콕에서 자세히 보기 →",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = cs.onPrimary,
                    )
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        PincockButton(
            text = "카카오톡으로 공유하기",
            onClick = onShare,
            variant = BtnVariant.PRIMARY,
            block = true,
        )
    }
}

@Composable
private fun AvatarStack(count: Int) {
    val colors = listOf(
        Color(0xFFFFD9CF), Color(0xFFFFE3A8), Color(0xFFD7F0DE),
        Color(0xFFD9E5FA), Color(0xFFF1D6E8),
    )
    Row {
        repeat(count) { idx ->
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .offset(x = (-(idx * 6)).dp)
                    .clip(CircleShape)
                    .background(colors[idx % colors.size]),
            )
        }
    }
}

/* ── Previews ─────────────────────────────────────────────────────────────── */

private val previewSession = Session(
    id = "s_hongdae",
    groupId = "g_uni",
    title = "홍대 모임",
    emoji = "🍻",
    date = LocalDate(2026, 5, 24),
    startTime = LocalTime(19, 0),
    status = SessionStatus.CONFIRMED,
    attendeeCount = 5,
    totalMembers = 6,
    stageIds = listOf("st_1", "st_2"),
)

@Preview(name = "Light")
@Composable
private fun KakaoSharePreviewLight() = PincockPreview(darkTheme = false) {
    KakaoShareContent(
        state = KakaoShareUiState.Success(previewSession, "대학 친구들"),
        onBack = {},
        onShare = {},
    )
}

@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun KakaoSharePreviewDark() = PincockPreview(darkTheme = true) {
    KakaoShareContent(
        state = KakaoShareUiState.Success(previewSession, "대학 친구들"),
        onBack = {},
        onShare = {},
    )
}
