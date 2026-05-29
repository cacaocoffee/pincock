package com.kms.pincock.feature.viral

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kms.pincock.core.designsystem.component.KokiMood
import com.kms.pincock.core.designsystem.component.PincockMascot
import com.kms.pincock.core.designsystem.theme.PincockPalette
import com.kms.pincock.core.designsystem.theme.PincockTheme
import com.kms.pincock.core.model.Group
import com.kms.pincock.core.model.GroupStatus
import com.kms.pincock.core.ui.component.BtnVariant
import com.kms.pincock.core.ui.component.ChipTone
import com.kms.pincock.core.ui.component.PincockButton
import com.kms.pincock.core.ui.component.PincockChip
import com.kms.pincock.core.ui.component.PincockIconButton
import com.kms.pincock.core.ui.component.PincockTopBar
import com.kms.pincock.core.ui.preview.PincockPreview

/* ── UiState ──────────────────────────────────────────────────────────────── */

data class IGStoryStats(
    val meetingCount: Int,
    val photoCount: Int,
    val checkInCount: Int,
    val avgRating: Float,
    val nextMeetingLabel: String,
)

sealed interface IGStoryUiState {
    data object Loading : IGStoryUiState
    data class Success(
        val group: Group,
        val stats: IGStoryStats,
    ) : IGStoryUiState
    data class Error(val message: String) : IGStoryUiState
}

/* ── Stateful Screen ──────────────────────────────────────────────────────── */

@Composable
fun IGStoryScreen(
    groupId: String,
    onBack: () -> Unit,
    viewModel: IGStoryViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    IGStoryContent(
        state = state,
        onBack = onBack,
        onSaveStory = { context.shareText(viewModel.shareText()) },
        onShare = { context.shareText(viewModel.shareText()) },
    )
}

/* ── Stateless Content ────────────────────────────────────────────────────── */

@Composable
fun IGStoryContent(
    state: IGStoryUiState,
    onBack: () -> Unit,
    onSaveStory: () -> Unit,
    onShare: () -> Unit,
) {
    Scaffold(
        topBar = {
            PincockTopBar(title = "인스타 스토리", onBack = onBack)
        },
    ) { innerPadding ->
        when (state) {
            is IGStoryUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    PincockMascot(mood = KokiMood.THINKING, modifier = Modifier.size(80.dp))
                }
            }

            is IGStoryUiState.Error -> {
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

            is IGStoryUiState.Success -> {
                IGStorySuccessBody(
                    group = state.group,
                    stats = state.stats,
                    onSaveStory = onSaveStory,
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
private fun IGStorySuccessBody(
    group: Group,
    stats: IGStoryStats,
    onSaveStory: () -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Text(
            text = "INSTAGRAM STORY · 1080×1920",
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.08.sp,
            color = cs.primary,
        )
        Text(
            text = "이번 달 모임 자랑",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(top = 4.dp),
        )
        Text(
            text = "이미지로 저장 → 인스타 스토리 공유",
            style = MaterialTheme.typography.bodySmall,
            color = cs.onSurfaceVariant,
        )

        Spacer(Modifier.height(16.dp))

        /* ── 9:16 Story Canvas ──────────────────────────────────────────── */
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(9f / 16f)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFFFFE0CC),
                            Color(0xFFFFF1C8),
                            Color(0xFFFBF6EE),
                        ),
                    ),
                ),
        ) {
            /* Dot pattern overlay */
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x29A78BFA)),
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
            ) {
                /* Header: mascot + group name */
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PincockMascot(mood = KokiMood.PARTY, modifier = Modifier.size(36.dp))
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "핀콕 · PINCOCK",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = PincockPalette.Ink,
                        )
                        Text(
                            text = group.name,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = PincockPalette.Ink2,
                        )
                    }
                }

                Spacer(Modifier.height(22.dp))

                /* Big meeting count */
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "이번 달 우리가 만난 횟수",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = PincockPalette.Primary,
                        textAlign = TextAlign.Center,
                    )
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        modifier = Modifier.padding(top = 2.dp),
                    ) {
                        Text(
                            text = "${stats.meetingCount}",
                            fontSize = 110.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = PincockPalette.Primary,
                            lineHeight = 110.sp,
                        )
                        Text(
                            text = "번",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = PincockPalette.Ink2,
                            modifier = Modifier.padding(bottom = 16.dp, start = 6.dp),
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                /* Stats row */
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xD9FFFFFF))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    StatCell(value = "${stats.photoCount}", label = "사진")
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(36.dp)
                            .background(PincockPalette.Line),
                    )
                    StatCell(value = "${stats.checkInCount}", label = "체크인")
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(36.dp)
                            .background(PincockPalette.Line),
                    )
                    StatCell(value = String.format("%.1f", stats.avgRating), label = "평균★")
                }

                Spacer(Modifier.height(14.dp))

                /* Photo grid (2 rows × 3 cols of colored tiles) */
                val placeEmojis = listOf("🍷", "🥾", "🍝", "🌸", "🥂", "🌳")
                val seeds = listOf(0, 2, 1, 0, 0, 2)
                val ext = PincockTheme.colors
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    for (row in 0..1) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            for (col in 0..2) {
                                val idx = row * 3 + col
                                val palette = ext.illustrationPalettes[seeds[idx] % ext.illustrationPalettes.size]
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(palette.first),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(text = placeEmojis[idx], fontSize = 22.sp)
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                /* Next meeting label */
                Text(
                    text = "\"${stats.nextMeetingLabel}\"",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = PincockPalette.Primary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    horizontalArrangement = Arrangement.Center,
                ) {
                    PincockMascot(mood = KokiMood.HAPPY, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "PINCOCK",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = PincockPalette.Primary,
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        /* ── Action buttons ─────────────────────────────────────────────── */
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PincockButton(
                text = "📱 스토리에 공유",
                onClick = onSaveStory,
                variant = BtnVariant.PRIMARY,
                modifier = Modifier.weight(1f),
            )
            PincockIconButton(onClick = onShare, variant = BtnVariant.OUTLINE) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = "공유",
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        Text(
            text = "다른 템플릿",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
        )

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PincockChip(text = "🔥 이번 달", tone = ChipTone.SOLID)
            PincockChip(text = "🏆 연말 리캡")
            PincockChip(text = "📍 우리만의 장소 지도")
            PincockChip(text = "🎂 멤버 1년")
            PincockChip(text = "📷 베스트 사진")
        }

        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun StatCell(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            color = PincockPalette.Ink,
        )
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = PincockPalette.Ink2,
        )
    }
}

/* ── Previews ─────────────────────────────────────────────────────────────── */

private val previewGroup = Group(
    id = "g_uni",
    name = "대학 친구들",
    emoji = "🍻",
    seed = 0,
    memberCount = 6,
    status = GroupStatus.ACTIVE,
)

private val previewStats = IGStoryStats(
    meetingCount = 5,
    photoCount = 63,
    checkInCount = 14,
    avgRating = 4.4f,
    nextMeetingLabel = "다음 모임은 6/14 토요일!",
)

@Preview(name = "Light")
@Composable
private fun IGStoryPreviewLight() = PincockPreview(darkTheme = false) {
    IGStoryContent(
        state = IGStoryUiState.Success(previewGroup, previewStats),
        onBack = {},
        onSaveStory = {},
        onShare = {},
    )
}

@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun IGStoryPreviewDark() = PincockPreview(darkTheme = true) {
    IGStoryContent(
        state = IGStoryUiState.Success(previewGroup, previewStats),
        onBack = {},
        onSaveStory = {},
        onShare = {},
    )
}
