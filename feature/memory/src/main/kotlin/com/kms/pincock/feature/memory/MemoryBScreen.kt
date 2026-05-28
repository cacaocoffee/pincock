package com.kms.pincock.feature.memory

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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kms.pincock.core.data.seed.SeedMemories
import com.kms.pincock.core.model.Memory
import com.kms.pincock.core.ui.component.Avatar
import com.kms.pincock.core.ui.component.AvatarSize
import com.kms.pincock.core.ui.component.BtnSize
import com.kms.pincock.core.ui.component.BtnVariant
import com.kms.pincock.core.ui.component.ChipTone
import com.kms.pincock.core.ui.component.PincockButton
import com.kms.pincock.core.ui.component.PincockCard
import com.kms.pincock.core.ui.component.PincockChip
import com.kms.pincock.core.ui.component.PincockIconButton
import com.kms.pincock.core.ui.component.PincockTopBar
import com.kms.pincock.core.ui.component.ScreenBody
import com.kms.pincock.core.ui.illustration.PlaceVisual
import com.kms.pincock.core.ui.preview.PincockPreview

// ── UIMemoryB — stats-first layout ───────────────────────────────────────────

@Composable
fun MemoryBContent(
    memory: Memory,
    onBack: () -> Unit,
    onShare: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        val dateLabel = "${memory.date.monthNumber}월 ${memory.date.dayOfMonth}일"
        PincockTopBar(
            title = dateLabel,
            onBack = onBack,
            actions = {
                PincockIconButton(onClick = {}) {
                    Icon(Icons.Outlined.MoreVert, contentDescription = "더보기")
                }
            },
        )

        ScreenBody(bottomPadding = 40.dp) {
            // place hero row
            Row(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.Top,
                modifier = Modifier.padding(top = 6.dp),
            ) {
                PlaceVisual(
                    emoji = memory.placeEmoji,
                    seed = memory.placeSeed,
                    height = 88.dp,
                    width = 88.dp,
                )
                Column(modifier = Modifier.weight(1f)) {
                    PincockChip(memory.groupName, tone = ChipTone.PRIMARY)
                    Text(
                        text = memory.placeName,
                        style = MaterialTheme.typography.displaySmall,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                    Text(
                        text = "${memory.time.hour}:${memory.time.minute.toString().padStart(2, '0')}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // stat grid
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                listOf(
                    Triple("${memory.attendeeCount}", "참여", "${memory.attendeeCount} 참석"),
                    Triple("${memory.photoCount}", "사진", "+ 메모"),
                    Triple("${memory.moodRating}.0", "만족도", "★ 평균"),
                ).forEach { (num, label, sub) ->
                    PincockCard(
                        flat = true,
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(14.dp),
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = num,
                                style = MaterialTheme.typography.headlineSmall.copy(fontSize = 28.sp),
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(top = 2.dp),
                            )
                            Text(
                                text = sub,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 2.dp),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // who came
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("함께한 사람", style = MaterialTheme.typography.titleMedium)
                Text(
                    "${memory.attendeeCount}/${memory.attendeeCount + 1}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            val attendeeNames = listOf("지우", "민지", "혜린", "도현", "경수").take(memory.attendeeCount)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                attendeeNames.forEach { name ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.width(56.dp),
                    ) {
                        Avatar(name = name.first().toString(), size = AvatarSize.MD)
                        Text(
                            text = name,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(top = 6.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            // check-in timeline
            Text("체크인 타임라인", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(14.dp))
            CheckinTimeline(memory = memory)

            Spacer(modifier = Modifier.height(24.dp))

            // photo strip header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("사진 ${memory.photoCount}", style = MaterialTheme.typography.titleMedium)
                PincockButton(text = "갤러리 ›", onClick = {}, variant = BtnVariant.GHOST, size = BtnSize.SM)
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun CheckinTimeline(memory: Memory) {
    val baseHour = memory.time.hour
    val baseMin = memory.time.minute
    val checkins = listOf(
        Triple("$baseHour:${baseMin.toString().padStart(2, '0')}", "지우", "도착!"),
        Triple("$baseHour:${(baseMin + 8).toString().padStart(2, '0')}", "민지", "지하철 내림 🚇"),
        Triple("$baseHour:${(baseMin + 14).toString().padStart(2, '0')}", "혜린", "주차 중 🅿️"),
    )

    Column(modifier = Modifier.padding(start = 4.dp)) {
        checkins.forEachIndexed { idx, (time, name, msg) ->
            Row(
                verticalAlignment = Alignment.Top,
                modifier = Modifier.padding(bottom = if (idx < checkins.lastIndex) 14.dp else 0.dp),
            ) {
                Text(
                    text = time,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .width(50.dp)
                        .padding(top = 2.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .padding(top = 4.dp, end = 12.dp)
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                )
                Column {
                    Text(name, style = MaterialTheme.typography.titleSmall)
                    Text(
                        msg,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
            }
        }
    }
}

@Preview(name = "Light")
@Composable
private fun MemoryBPreviewLight() = PincockPreview(false) {
    MemoryBContent(
        memory = SeedMemories.ALL.first(),
        onBack = {},
        onShare = {},
    )
}

@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun MemoryBPreviewDark() = PincockPreview(true) {
    MemoryBContent(
        memory = SeedMemories.ALL.first(),
        onBack = {},
        onShare = {},
    )
}
