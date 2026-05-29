package com.kms.pincock.feature.home

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.daysUntil
import kotlinx.datetime.toLocalDateTime
import com.kms.pincock.core.data.seed.SeedGroups
import com.kms.pincock.core.data.seed.SeedSessions
import com.kms.pincock.core.designsystem.component.KokiMood
import com.kms.pincock.core.designsystem.component.PincockMascot
import com.kms.pincock.core.designsystem.theme.PincockTheme
import com.kms.pincock.core.model.Group
import com.kms.pincock.core.model.GroupStatus
import com.kms.pincock.core.model.Session
import com.kms.pincock.core.ui.component.AvatarStack
import com.kms.pincock.core.ui.component.BtnSize
import com.kms.pincock.core.ui.component.BtnVariant
import com.kms.pincock.core.ui.component.CardTone
import com.kms.pincock.core.ui.component.ChipTone
import com.kms.pincock.core.ui.component.PincockButton
import com.kms.pincock.core.ui.component.PincockCard
import com.kms.pincock.core.ui.component.PincockChip
import com.kms.pincock.core.ui.component.PincockIconButton
import com.kms.pincock.core.ui.component.ScreenBody
import com.kms.pincock.core.ui.illustration.GroupBlob
import com.kms.pincock.core.ui.illustration.dotsBgModifier
import com.kms.pincock.core.ui.preview.PincockPreview
import kotlinx.datetime.LocalDate

private val WEEKDAY_KO = listOf("월", "화", "수", "목", "금", "토", "일")

internal fun Session.dateLabel(): String {
    val dow = WEEKDAY_KO[date.dayOfWeek.ordinal]
    val time = startTime?.let { "%02d:%02d".format(it.hour, it.minute) }
    val base = "${date.monthNumber}/${date.dayOfMonth} ($dow)"
    return if (time != null) "$base $time" else base
}

private val PREVIEW_AVATARS = listOf("지", "민", "혜", "도", "경")

/* ---------- HOME A (primary) -------------------------------------------- */

@Composable
fun HomeContent(
    state: HomeUiState,
    onOpenGroup: (String) -> Unit,
    onOpenSession: (String) -> Unit,
    onCreateGroup: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    ScreenBody(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PincockMascot(mood = KokiMood.HAPPY, modifier = Modifier.size(22.dp))
                    Text(
                        text = "핀콕 · HEY ${state.userName}",
                        color = cs.primary,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
                Text(
                    text = "오늘은 어디서 모일까요?",
                    style = MaterialTheme.typography.displaySmall,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
            PincockIconButton(onClick = {}) {
                Icon(Icons.Outlined.Search, contentDescription = "검색", modifier = Modifier.size(22.dp))
            }
            PincockIconButton(onClick = {}) {
                Icon(Icons.Outlined.Notifications, contentDescription = "알림", modifier = Modifier.size(22.dp))
            }
        }

        val hero = state.nextSession
        if (hero != null) {
            PincockCard(
                tone = CardTone.WARM,
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier.padding(top = 18.dp),
            ) {
                Box(modifier = Modifier.then(dotsBgModifier(color = cs.primary))) {
                    Column(modifier = Modifier.padding(22.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "다음 약속",
                                    style = PincockTheme.typo.handAccent,
                                    color = cs.primary,
                                )
                                Text(
                                    text = "${hero.title} ${hero.emoji}",
                                    style = MaterialTheme.typography.headlineSmall,
                                    modifier = Modifier.padding(top = 6.dp),
                                )
                                Text(
                                    text = "${state.nextSessionGroup?.name ?: ""} · ${hero.dateLabel()}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = cs.onSurfaceVariant,
                                )
                            }
                            PincockChip(text = dDayLabel(hero.date), tone = ChipTone.SOLID)
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            AvatarStack(names = PREVIEW_AVATARS, extra = 1)
                            Text(
                                text = "${hero.attendeeCount}/${hero.totalMembers} 확정",
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.onSurfaceVariant,
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            PincockButton(
                                text = "핀보드 열기",
                                onClick = { onOpenSession(hero.id) },
                                variant = BtnVariant.PRIMARY,
                                leading = { Icon(Icons.Outlined.PushPin, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                modifier = Modifier.weight(1f),
                            )
                            PincockIconButton(onClick = {}, variant = BtnVariant.OUTLINE) {
                                Icon(Icons.Outlined.Share, contentDescription = "공유", modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 28.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "내 그룹 ${state.groups.size}",
                style = MaterialTheme.typography.headlineSmall,
            )
            PincockButton(text = "전체 보기 ›", onClick = {}, variant = BtnVariant.GHOST, size = BtnSize.SM)
        }

        Column(
            modifier = Modifier.padding(top = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            state.groups.forEach { g ->
                GroupRow(group = g, onClick = { onOpenGroup(g.id) })
            }
            DashedAddButton(text = "새 그룹 / 초대 링크로 합류", onClick = onCreateGroup)
        }
    }
}

@Composable
private fun GroupRow(group: Group, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    PincockCard(
        flat = true,
        contentPadding = PaddingValues(14.dp),
        modifier = Modifier.clickable(onClick = onClick),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            GroupBlob(seed = group.seed, emoji = group.emoji, size = 52.dp)
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = group.name,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (group.unread > 0) {
                        PincockChip(text = group.unread.toString(), tone = ChipTone.PRIMARY)
                    }
                }
                Text(
                    text = groupSubtitle(group),
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }
        }
    }
}

private fun groupSubtitle(group: Group): String = when (group.status) {
    GroupStatus.IDLE -> "${group.memberCount}명 · 대기중"
    else -> "${group.memberCount}명 · 진행중"
}

@Composable
private fun DashedAddButton(text: String, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .border(1.5.dp, cs.outlineVariant, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Outlined.Add, contentDescription = null, tint = cs.onSurfaceVariant, modifier = Modifier.size(18.dp))
            Text(text = text, color = cs.onSurfaceVariant, style = MaterialTheme.typography.titleSmall)
        }
    }
}

/* ---------- HOME B (compact bento) -------------------------------------- */

@Composable
fun HomeBContent(
    state: HomeUiState,
    onOpenGroup: (String) -> Unit,
    onOpenSession: (String) -> Unit,
    onCreateGroup: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    ScreenBody(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PincockMascot(mood = KokiMood.HAPPY, modifier = Modifier.size(32.dp))
                Text(text = "핀콕", style = MaterialTheme.typography.displaySmall)
            }
            com.kms.pincock.core.ui.component.Avatar(name = state.userName.ifEmpty { "?" })
        }

        val hero = state.nextSession
        if (hero != null) {
            PincockCard(
                tone = CardTone.WARM,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                modifier = Modifier.padding(top = 18.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Column(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(cs.primary),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = "${hero.date.monthNumber}월",
                            color = cs.onPrimary,
                            style = MaterialTheme.typography.labelSmall,
                        )
                        Text(
                            text = hero.date.dayOfMonth.toString(),
                            color = cs.onPrimary,
                            style = MaterialTheme.typography.headlineSmall,
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${state.nextSessionGroup?.name ?: ""} · ${dDayLabel(hero.date)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant,
                        )
                        Text(
                            text = "${hero.title} ${hero.emoji}",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(top = 2.dp),
                        )
                    }
                    PincockButton(
                        text = "›",
                        onClick = { onOpenSession(hero.id) },
                        variant = BtnVariant.PRIMARY,
                    )
                }
            }
        }

        Text(
            text = "내 그룹 ${state.groups.size}",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(top = 18.dp),
        )
        Column(
            modifier = Modifier.padding(top = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            state.groups.chunked(2).forEach { rowGroups ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    rowGroups.forEach { g ->
                        Box(modifier = Modifier.weight(1f)) { BentoCell(group = g, onClick = { onOpenGroup(g.id) }) }
                    }
                    if (rowGroups.size == 1) Box(modifier = Modifier.weight(1f))
                }
            }
            DashedAddButton(text = "새 그룹", onClick = onCreateGroup)
        }
    }
}

@Composable
private fun BentoCell(group: Group, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    PincockCard(
        flat = true,
        contentPadding = PaddingValues(14.dp),
        modifier = Modifier.clickable(onClick = onClick),
    ) {
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.TopEnd) {
            if (group.unread > 0) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(cs.primary),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(text = group.unread.toString(), color = cs.onPrimary, style = MaterialTheme.typography.labelSmall)
                }
            }
            GroupBlob(seed = group.seed, emoji = group.emoji, size = 44.dp)
        }
        Text(text = group.name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 10.dp))
        Text(text = "${group.memberCount}명", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
        Text(
            text = if (group.status == GroupStatus.IDLE) "대기중" else "진행중",
            style = MaterialTheme.typography.bodySmall,
            color = cs.outline,
            modifier = Modifier.padding(top = 2.dp),
        )
    }
}

/* ---------- D-day helper ------------------------------------------------- */

internal fun dDayLabel(date: LocalDate): String {
    val today = Clock.System.now()
        .toLocalDateTime(TimeZone.currentSystemDefault()).date
    val days = today.daysUntil(date)
    return when {
        days == 0 -> "D-DAY"
        days > 0 -> "D-$days"
        else -> "D+${-days}"
    }
}

/* ---------- Stateful entry point ---------------------------------------- */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onOpenGroup: (String) -> Unit,
    onOpenSession: (String) -> Unit,
) {
    val vm: HomeViewModel = hiltViewModel()
    val state by vm.uiState.collectAsStateWithLifecycle()
    var showCreate by remember { mutableStateOf(false) }
    HomeContent(
        state = state,
        onOpenGroup = onOpenGroup,
        onOpenSession = onOpenSession,
        onCreateGroup = { showCreate = true },
    )
    if (showCreate) {
        ModalBottomSheet(
            onDismissRequest = { showCreate = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            CreateGroupSheet(
                onCreate = { name, emoji -> vm.createGroup(name, emoji) },
                onDismiss = { showCreate = false },
            )
        }
    }
}

/* ---------- Create-group bottom sheet ----------------------------------- */

private val GROUP_EMOJIS = listOf("🎉", "🍻", "🥾", "📚", "🥗", "🏡", "☕", "🎮")

@Composable
fun CreateGroupSheet(
    onCreate: (name: String, emoji: String) -> Unit,
    onDismiss: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    var name by remember { mutableStateOf("") }
    var emoji by remember { mutableStateOf(GROUP_EMOJIS.first()) }
    Column(modifier = Modifier.imePadding().padding(start = 20.dp, end = 20.dp, bottom = 28.dp)) {
        Text("새 그룹 만들기", style = MaterialTheme.typography.headlineSmall)
        Text(
            "함께 약속 잡을 친구들을 모아요",
            style = MaterialTheme.typography.bodySmall,
            color = cs.onSurfaceVariant,
            modifier = Modifier.padding(top = 2.dp),
        )
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            singleLine = true,
            placeholder = { Text("그룹 이름") },
            leadingIcon = { Text(emoji) },
        )
        Text(
            "이모지",
            style = MaterialTheme.typography.bodySmall,
            color = cs.onSurfaceVariant,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 16.dp),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            GROUP_EMOJIS.forEach { e ->
                val selected = e == emoji
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selected) cs.primaryContainer else cs.surface)
                        .border(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) cs.primary else cs.outlineVariant,
                            shape = RoundedCornerShape(12.dp),
                        )
                        .clickable { emoji = e },
                    contentAlignment = Alignment.Center,
                ) { Text(e) }
            }
        }
        PincockButton(
            text = "만들기",
            onClick = {
                onCreate(name.trim(), emoji)
                onDismiss()
            },
            variant = BtnVariant.PRIMARY,
            block = true,
            enabled = name.isNotBlank(),
            modifier = Modifier.padding(top = 20.dp),
        )
    }
}

/* ---------- Previews ----------------------------------------------------- */

private val previewState = HomeUiState(
    userName = "지우",
    groups = SeedGroups.ALL,
    nextSession = SeedSessions.HONGDAE,
    nextSessionGroup = SeedGroups.UNI_FRIENDS,
)

@Preview(name = "Light")
@Composable
private fun HomePreviewLight() = PincockPreview(false) {
    HomeContent(previewState, {}, {}, {})
}

@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HomePreviewDark() = PincockPreview(true) {
    HomeContent(previewState, {}, {}, {})
}

@Preview(name = "HomeB Light")
@Composable
private fun HomeBPreviewLight() = PincockPreview(false) {
    HomeBContent(previewState, {}, {}, {})
}

@Preview(name = "HomeB Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HomeBPreviewDark() = PincockPreview(true) {
    HomeBContent(previewState, {}, {}, {})
}
