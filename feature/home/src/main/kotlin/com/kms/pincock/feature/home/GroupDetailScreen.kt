package com.kms.pincock.feature.home

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kms.pincock.core.data.seed.SeedGroups
import com.kms.pincock.core.data.seed.SeedSessions
import com.kms.pincock.core.model.Group
import com.kms.pincock.core.model.Session
import com.kms.pincock.core.model.SessionStatus
import com.kms.pincock.core.ui.component.BtnVariant
import com.kms.pincock.core.ui.component.CardTone
import com.kms.pincock.core.ui.component.ChipTone
import com.kms.pincock.core.ui.component.PincockButton
import com.kms.pincock.core.ui.component.PincockCard
import com.kms.pincock.core.ui.component.PincockChip
import com.kms.pincock.core.ui.component.PincockTopBar
import com.kms.pincock.core.ui.component.ScreenBody
import com.kms.pincock.core.ui.illustration.GroupCover
import com.kms.pincock.core.ui.preview.PincockPreview

@Composable
fun GroupDetailContent(
    state: GroupDetailUiState,
    onBack: () -> Unit,
    onOpenSession: (String) -> Unit,
    onCreateSession: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val group = state.group
    Column(modifier = modifier.fillMaxWidth()) {
        PincockTopBar(
            title = group?.name ?: "그룹",
            onBack = onBack,
        )
        ScreenBody {
            if (group != null) {
                GroupCover(seed = group.seed, emoji = group.emoji, height = 100.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    PincockChip(text = "${group.memberCount}명", tone = ChipTone.DEFAULT)
                    PincockChip(
                        text = groupStatusLabel(group),
                        tone = if (group.unread > 0) ChipTone.PRIMARY else ChipTone.DEFAULT,
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(text = "세션 ${state.sessions.size}", style = MaterialTheme.typography.headlineSmall)
                PincockButton(
                    text = "새 세션",
                    onClick = onCreateSession,
                    variant = BtnVariant.SOFT,
                    leading = { Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp)) },
                )
            }

            if (state.sessions.isEmpty()) {
                EmptySessions(modifier = Modifier.padding(top = 16.dp))
            } else {
                Column(
                    modifier = Modifier.padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    state.sessions.forEach { s ->
                        SessionRow(session = s, onClick = { onOpenSession(s.id) })
                    }
                }
            }
        }
    }
}

@Composable
private fun SessionRow(session: Session, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val tone = if (session.status == SessionStatus.CONFIRMED) CardTone.SOFT else CardTone.DEFAULT
    PincockCard(
        tone = tone,
        contentPadding = PaddingValues(16.dp),
        modifier = Modifier.clickable(onClick = onClick),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(
                modifier = Modifier.size(48.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(text = session.emoji, style = MaterialTheme.typography.displaySmall)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(text = session.title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "${session.dateLabel()} · ${session.attendeeCount}/${session.totalMembers}",
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
            PincockChip(text = sessionStatusLabel(session.status), tone = statusTone(session.status))
        }
    }
}

@Composable
private fun EmptySessions(modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    PincockCard(tone = CardTone.WARM, modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(text = "아직 세션이 없어요", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "새 세션을 만들어 약속을 잡아보세요",
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}

private fun groupStatusLabel(group: Group): String = when (group.status) {
    com.kms.pincock.core.model.GroupStatus.ACTIVE -> "진행중"
    com.kms.pincock.core.model.GroupStatus.CONFIRMED -> "확정"
    com.kms.pincock.core.model.GroupStatus.IDLE -> "대기중"
}

private fun sessionStatusLabel(status: SessionStatus): String = when (status) {
    SessionStatus.PLANNING -> "준비중"
    SessionStatus.VOTING -> "투표중"
    SessionStatus.CONFIRMED -> "확정"
    SessionStatus.COMPLETED -> "완료"
}

private fun statusTone(status: SessionStatus): ChipTone = when (status) {
    SessionStatus.VOTING -> ChipTone.PRIMARY
    SessionStatus.CONFIRMED -> ChipTone.SUCCESS
    SessionStatus.COMPLETED -> ChipTone.DEFAULT
    SessionStatus.PLANNING -> ChipTone.ACCENT
}

/* ---------- Stateful entry point ---------------------------------------- */

@Composable
fun GroupDetailScreen(
    onBack: () -> Unit,
    onOpenSession: (String) -> Unit,
    onCreateSession: () -> Unit,
) {
    val vm: GroupDetailViewModel = hiltViewModel()
    val state by vm.uiState.collectAsStateWithLifecycle()
    GroupDetailContent(
        state = state,
        onBack = onBack,
        onOpenSession = onOpenSession,
        onCreateSession = onCreateSession,
    )
}

/* ---------- Previews ----------------------------------------------------- */

private val previewDetailState = GroupDetailUiState(
    group = SeedGroups.UNI_FRIENDS,
    sessions = listOf(SeedSessions.HONGDAE, SeedSessions.BUKHAN),
)

@Preview(name = "Light")
@Composable
private fun GroupDetailPreviewLight() = PincockPreview(false) {
    GroupDetailContent(previewDetailState, {}, {}, {})
}

@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun GroupDetailPreviewDark() = PincockPreview(true) {
    GroupDetailContent(previewDetailState, {}, {}, {})
}
