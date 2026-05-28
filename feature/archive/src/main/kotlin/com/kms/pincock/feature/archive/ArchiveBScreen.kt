package com.kms.pincock.feature.archive

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kms.pincock.core.data.seed.SeedGroups
import com.kms.pincock.core.data.seed.SeedMemories
import com.kms.pincock.core.model.Memory
import com.kms.pincock.core.ui.component.CardTone
import com.kms.pincock.core.ui.component.ChipTone
import com.kms.pincock.core.ui.component.PincockCard
import com.kms.pincock.core.ui.component.PincockChip
import com.kms.pincock.core.ui.component.PincockIconButton
import com.kms.pincock.core.ui.component.PincockTopBar
import com.kms.pincock.core.ui.component.ScreenBody
import com.kms.pincock.core.ui.illustration.GroupBlob
import com.kms.pincock.core.ui.illustration.PlaceVisual
import com.kms.pincock.core.ui.preview.PincockPreview

@Composable
fun ArchiveBContent(
    state: ArchiveUiState.Success,
    onOpenMemory: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        PincockTopBar(
            title = "추억 · 세션별",
            large = false,
            actions = {
                PincockIconButton(onClick = {}) {
                    Icon(Icons.Outlined.Search, contentDescription = "검색")
                }
            },
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            item { PincockChip("전체", tone = ChipTone.SOLID) }
            state.groups.forEach { group ->
                item {
                    PincockChip(
                        text = group.name,
                        leading = { GroupBlob(seed = group.seed, emoji = group.emoji, size = 18.dp) },
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        val totalPhotos = state.allMemories.sumOf { it.photoCount }
        val thisMonth = state.allMemories.size
        val avgMood = if (state.allMemories.isEmpty()) 0.0
        else state.allMemories.map { it.moodRating }.average()

        PincockCard(
            tone = CardTone.WARM,
            modifier = Modifier.padding(horizontal = 20.dp),
            contentPadding = PaddingValues(18.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text("이번 달", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text("$thisMonth", style = MaterialTheme.typography.headlineSmall)
                        Text(" 세션", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(32.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant),
                )
                Column {
                    Text("사진", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text("$totalPhotos", style = MaterialTheme.typography.headlineSmall)
                        Text(" 장", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(32.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant),
                )
                Column {
                    Text("평균 만족", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text("%.1f".format(avgMood), style = MaterialTheme.typography.headlineSmall)
                        Text(" ★", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        ScreenBody(bottomPadding = 100.dp) {
            state.allMemories.forEach { memory ->
                FeedRowCard(memory = memory, onClick = { onOpenMemory(memory.id) })
                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }
}

@Composable
private fun FeedRowCard(memory: Memory, onClick: () -> Unit) {
    PincockCard(flat = true, contentPadding = PaddingValues(14.dp)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .size(width = 56.dp, height = 72.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                val date = memory.date
                Text("${date.dayOfMonth}", style = MaterialTheme.typography.headlineSmall)
                Text(
                    "${date.monthNumber}월",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    GroupBlob(seed = memory.groupSeed, emoji = "", size = 18.dp)
                    Text(
                        "${memory.groupName} · ${memory.time.hour}:${memory.time.minute.toString().padStart(2, '0')}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    "${memory.placeEmoji}  ${memory.placeName}",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.padding(top = 4.dp),
                )
                Text(
                    memory.note,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    modifier = Modifier.padding(top = 2.dp),
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(top = 8.dp),
                ) {
                    PincockChip("📷 ${memory.photoCount}")
                    PincockChip("👥 ${memory.attendeeCount}")
                    PincockChip("★".repeat(memory.moodRating))
                }
            }

            PlaceVisual(emoji = memory.placeEmoji, seed = memory.placeSeed, height = 70.dp, width = 70.dp)
        }
    }
}

@Preview(name = "Light")
@Composable
private fun ArchiveBPreviewLight() = PincockPreview(false) {
    ArchiveBContent(
        state = ArchiveUiState.Success(
            groups = SeedGroups.ALL,
            memoriesByGroup = SeedMemories.ALL.groupBy { it.groupId },
            allMemories = SeedMemories.ALL,
            selectedFilter = ArchiveFilter.ALL,
        ),
        onOpenMemory = {},
    )
}

@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ArchiveBPreviewDark() = PincockPreview(true) {
    ArchiveBContent(
        state = ArchiveUiState.Success(
            groups = SeedGroups.ALL,
            memoriesByGroup = SeedMemories.ALL.groupBy { it.groupId },
            allMemories = SeedMemories.ALL,
            selectedFilter = ArchiveFilter.ALL,
        ),
        onOpenMemory = {},
    )
}
