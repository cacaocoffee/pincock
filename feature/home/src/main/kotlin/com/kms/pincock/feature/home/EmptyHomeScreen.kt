package com.kms.pincock.feature.home

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kms.pincock.core.designsystem.component.KokiMood
import com.kms.pincock.core.designsystem.component.PincockMascot
import com.kms.pincock.core.designsystem.theme.PincockTheme
import com.kms.pincock.core.ui.component.BtnVariant
import com.kms.pincock.core.ui.component.CardTone
import com.kms.pincock.core.ui.component.PincockButton
import com.kms.pincock.core.ui.component.PincockCard
import com.kms.pincock.core.ui.component.PincockIconButton
import com.kms.pincock.core.ui.component.ScreenBody
import com.kms.pincock.core.ui.preview.PincockPreview

private data class FeatureBlurb(val emoji: String, val title: String, val sub: String)

private val WELCOME_FEATURES = listOf(
    FeatureBlurb("🗓️", "캘린더 자동 동기화", "빈 시간만 모아 베스트 데이 추천"),
    FeatureBlurb("📌", "지도 위 후보 핀", "카카오·네이버 지도 URL 붙여넣기"),
    FeatureBlurb("🍷", "1차 · 2차 · 3차", "한국 모임 코스 그대로"),
    FeatureBlurb("✨", "자동 추억 로그", "약속이 끝나면 자동으로 아카이브에 저장"),
)

@Composable
fun EmptyHomeContent(
    userName: String,
    onCreateGroup: () -> Unit,
    onNotifications: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    ScreenBody(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "HEY, $userName",
                    color = cs.primary,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text(
                    text = "핀콕에\n오신 걸 환영!",
                    style = MaterialTheme.typography.displaySmall,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
            PincockIconButton(onClick = onNotifications) {
                Icon(Icons.Outlined.Notifications, contentDescription = "알림", modifier = Modifier.size(22.dp))
            }
        }

        PincockCard(
            tone = CardTone.WARM,
            contentPadding = androidx.compose.foundation.layout.PaddingValues(22.dp),
            modifier = Modifier.padding(top = 18.dp),
        ) {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.TopEnd) {
                Text(
                    text = "안녕!",
                    style = PincockTheme.typo.handAccent,
                    color = cs.primary,
                )
            }
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                PincockMascot(mood = KokiMood.HAPPY, modifier = Modifier.size(120.dp))
                Text(
                    text = "장소를 콕! 찍어드릴게요",
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(top = 8.dp),
                )
                Text(
                    text = "친구들과 약속 잡고 콕이가 함께 모이고 추억까지 알아서 정리해줘요",
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .padding(top = 6.dp)
                        .widthIn(max = 260.dp),
                )
                PincockButton(
                    text = "첫 그룹 만들기",
                    onClick = onCreateGroup,
                    variant = BtnVariant.PRIMARY,
                    block = true,
                    leading = { Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.padding(top = 16.dp),
                )
            }
        }

        Text(
            text = "핀콕이 도와줄게요",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 24.dp),
        )
        Column(
            modifier = Modifier.padding(top = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            WELCOME_FEATURES.forEach { f ->
                PincockCard(
                    flat = true,
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(14.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(cs.primaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(text = f.emoji, fontSize = 22.sp)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = f.title, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = f.sub,
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmptyHomeScreen() {
    val vm: HomeViewModel = hiltViewModel()
    val state by vm.uiState.collectAsStateWithLifecycle()
    var showCreate by remember { mutableStateOf(false) }
    EmptyHomeContent(userName = state.userName.ifBlank { "게스트" }, onCreateGroup = { showCreate = true })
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

/* ---------- Previews ----------------------------------------------------- */

@Preview(name = "Light")
@Composable
private fun EmptyHomePreviewLight() = PincockPreview(false) {
    EmptyHomeContent(userName = "지우", onCreateGroup = {})
}

@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun EmptyHomePreviewDark() = PincockPreview(true) {
    EmptyHomeContent(userName = "지우", onCreateGroup = {})
}
