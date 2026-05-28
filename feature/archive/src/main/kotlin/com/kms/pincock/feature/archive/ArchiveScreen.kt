package com.kms.pincock.feature.archive

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kms.pincock.core.data.seed.SeedGroups
import com.kms.pincock.core.data.seed.SeedMemories
import com.kms.pincock.core.model.Group
import com.kms.pincock.core.model.Memory
import com.kms.pincock.core.ui.component.AvatarSize
import com.kms.pincock.core.ui.component.AvatarStack
import com.kms.pincock.core.ui.component.BtnSize
import com.kms.pincock.core.ui.component.BtnVariant
import com.kms.pincock.core.ui.component.ChipTone
import com.kms.pincock.core.ui.component.PincockButton
import com.kms.pincock.core.ui.component.PincockCard
import com.kms.pincock.core.ui.component.PincockChip
import com.kms.pincock.core.ui.component.PincockIconButton
import com.kms.pincock.core.ui.component.PincockTopBar
import com.kms.pincock.core.ui.component.ScreenBody
import com.kms.pincock.core.ui.illustration.GroupBlob
import com.kms.pincock.core.ui.illustration.PlaceVisual
import com.kms.pincock.core.ui.preview.PincockPreview

// ── Stateless content ────────────────────────────────────────────────────────

@Composable
fun ArchiveAContent(
    state: ArchiveUiState.Success,
    onOpenMemory: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        PincockTopBar(
            title = "아카이브",
            kicker = "꽂아둔 추억",
            large = true,
            accent = true,
            actions = {
                PincockIconButton(onClick = {}) {
                    Icon(Icons.Outlined.FilterList, contentDescription = "필터")
                }
            },
        )

        val totalCount = state.allMemories.size
        val groupCount = state.memoriesByGroup.keys.size
        Text(
            text = "총 ${totalCount}개 세션 · ${groupCount} 그룹",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 20.dp),
        )

        Spacer(modifier = Modifier.height(18.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            item { PincockChip("전체", tone = ChipTone.SOLID) }
            item { PincockChip("이번 달") }
            item { PincockChip("장소별") }
            item { PincockChip("인기 ✨") }
        }

        Spacer(modifier = Modifier.height(22.dp))

        ScreenBody(horizontalPadding = 0.dp, bottomPadding = 100.dp) {
            val groupsWithMemories = state.groups.mapNotNull { group ->
                val memories = state.memoriesByGroup[group.id]
                if (memories.isNullOrEmpty()) null else group to memories
            }
            groupsWithMemories.forEachIndexed { idx, (group, memories) ->
                if (idx > 0) Spacer(modifier = Modifier.height(22.dp))
                GroupFolderSection(group = group, memories = memories, onOpenMemory = onOpenMemory)
            }
        }
    }
}

@Composable
private fun GroupFolderSection(
    group: Group,
    memories: List<Memory>,
    onOpenMemory: (String) -> Unit,
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            GroupBlob(seed = group.seed, emoji = group.emoji, size = 40.dp)
            Column(modifier = Modifier.weight(1f)) {
                Text(group.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    "${memories.size}개 세션",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            PincockButton(text = "모두 보기 ›", onClick = {}, variant = BtnVariant.GHOST, size = BtnSize.SM)
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(memories) { memory ->
                SessionTileCard(memory = memory, onClick = { onOpenMemory(memory.id) })
            }
        }
    }
}

@Composable
private fun SessionTileCard(memory: Memory, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .width(220.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick),
    ) {
        Box {
            PlaceVisual(
                emoji = memory.placeEmoji,
                seed = memory.placeSeed,
                height = 120.dp,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                text = "${memory.date.monthNumber}/${memory.date.dayOfMonth}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
                    .background(MaterialTheme.colorScheme.surface, CircleShape)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            )
            Text(
                text = "📷 ${memory.photoCount}",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .background(Color(0x80221A14), CircleShape)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
        Column(modifier = Modifier.padding(12.dp)) {
            Text(memory.placeName, style = MaterialTheme.typography.titleSmall)
            Text(
                memory.note,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                modifier = Modifier.padding(top = 2.dp),
            )
            Spacer(modifier = Modifier.height(8.dp))
            AvatarStack(
                names = listOf("지", "민", "혜"),
                extra = if (memory.attendeeCount > 3) memory.attendeeCount - 3 else 0,
                size = AvatarSize.SM,
            )
        }
    }
}

// ── Stateful screen ───────────────────────────────────────────────────────────

@Composable
fun ArchiveScreen(
    onOpenMemory: (String) -> Unit,
    viewModel: ArchiveViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    when (val s = state) {
        is ArchiveUiState.Loading -> Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Text("불러오는 중…", style = MaterialTheme.typography.bodyMedium)
        }
        is ArchiveUiState.Success -> ArchiveAContent(state = s, onOpenMemory = onOpenMemory)
    }
}

// ── Previews ──────────────────────────────────────────────────────────────────

private fun previewSuccessState() = ArchiveUiState.Success(
    groups = SeedGroups.ALL,
    memoriesByGroup = SeedMemories.ALL.groupBy { it.groupId },
    allMemories = SeedMemories.ALL,
    selectedFilter = ArchiveFilter.ALL,
)

@Preview(name = "Light")
@Composable
private fun ArchiveAPreviewLight() = PincockPreview(false) {
    ArchiveAContent(state = previewSuccessState(), onOpenMemory = {})
}

@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ArchiveAPreviewDark() = PincockPreview(true) {
    ArchiveAContent(state = previewSuccessState(), onOpenMemory = {})
}
