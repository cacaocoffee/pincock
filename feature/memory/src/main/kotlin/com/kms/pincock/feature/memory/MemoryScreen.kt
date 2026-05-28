package com.kms.pincock.feature.memory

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kms.pincock.core.data.seed.SeedMemories
import com.kms.pincock.core.designsystem.theme.CaveatFont
import com.kms.pincock.core.model.Memory
import com.kms.pincock.core.ui.component.CardTone
import com.kms.pincock.core.ui.component.ChipTone
import com.kms.pincock.core.ui.component.PincockCard
import com.kms.pincock.core.ui.component.PincockChip
import com.kms.pincock.core.ui.component.PincockIconButton
import com.kms.pincock.core.ui.component.PincockTopBar
import com.kms.pincock.core.ui.component.ScreenBody
import com.kms.pincock.core.ui.illustration.PlaceVisual
import com.kms.pincock.core.ui.preview.PincockPreview

// ── UIMemoryA — story hero layout ────────────────────────────────────────────

@Composable
fun MemoryAContent(
    memory: Memory,
    onBack: () -> Unit,
    onShare: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        PincockTopBar(
            onBack = onBack,
            actions = {
                PincockIconButton(onClick = {}) {
                    Icon(Icons.Outlined.Favorite, contentDescription = "좋아요")
                }
                PincockIconButton(onClick = { onShare(memory.id) }) {
                    Icon(Icons.Outlined.Share, contentDescription = "공유")
                }
            },
        )

        ScreenBody(horizontalPadding = 0.dp, bottomPadding = 40.dp) {
            // hero visual with overlaid badge labels
            Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                PlaceVisual(
                    emoji = memory.placeEmoji,
                    seed = memory.placeSeed,
                    height = 220.dp,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    text = "${memory.date.monthNumber}월 ${memory.date.dayOfMonth}일",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(14.dp)
                        .background(MaterialTheme.colorScheme.surface, CircleShape)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                )
                Text(
                    text = "📷 ${memory.photoCount}장",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(14.dp)
                        .background(Color(0x8C221A14), CircleShape)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                Text(
                    text = "꽂힌 추억",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = CaveatFont,
                        fontSize = 20.sp,
                    ),
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = memory.placeName,
                    style = MaterialTheme.typography.displaySmall,
                    modifier = Modifier.padding(top = 6.dp),
                )
                Text(
                    text = "${memory.groupName} · ${memory.time.hour}:${memory.time.minute.toString().padStart(2, '0')} · ${memory.attendeeCount}명",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp),
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(top = 12.dp),
                ) {
                    PincockChip("★ ${"%.1f".format(memory.moodRating.toFloat())}", tone = ChipTone.ACCENT)
                    PincockChip(memory.placeEmoji)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            PincockCard(
                tone = CardTone.WARM,
                modifier = Modifier.padding(horizontal = 20.dp),
            ) {
                Text(
                    text = "\"${memory.note}\"",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = CaveatFont,
                        fontSize = 20.sp,
                    ),
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "— ${memory.groupName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text("사진 ${memory.photoCount}", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(12.dp))
                val photoEmojis = listOf("🍷", "🍝", "👥", "🌃", "🥂", "🍽", "😄", "🍰", "🎉")
                val grid = photoEmojis.take(minOf(9, memory.photoCount))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    grid.chunked(3).forEach { rowItems ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            rowItems.forEachIndexed { idx, emoji ->
                                PlaceVisual(
                                    emoji = emoji,
                                    seed = idx % 4,
                                    height = 100.dp,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            repeat(3 - rowItems.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

// ── Stateful screen (NavHost entry-point) ────────────────────────────────────

@Composable
fun MemoryScreen(
    memoryId: String,
    onBack: () -> Unit,
    onShare: (String) -> Unit,
    viewModel: MemoryViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    when (val s = state) {
        is MemoryUiState.Loading -> Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Text("불러오는 중…", style = MaterialTheme.typography.bodyMedium)
        }
        is MemoryUiState.NotFound -> Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Text("추억을 찾을 수 없어요.", style = MaterialTheme.typography.bodyMedium)
        }
        is MemoryUiState.Success -> MemoryAContent(
            memory = s.memory,
            onBack = onBack,
            onShare = onShare,
        )
    }
}

// ── Previews ──────────────────────────────────────────────────────────────────

@Preview(name = "Light")
@Composable
private fun MemoryAPreviewLight() = PincockPreview(false) {
    MemoryAContent(memory = SeedMemories.ALL.first(), onBack = {}, onShare = {})
}

@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun MemoryAPreviewDark() = PincockPreview(true) {
    MemoryAContent(memory = SeedMemories.ALL.first(), onBack = {}, onShare = {})
}
