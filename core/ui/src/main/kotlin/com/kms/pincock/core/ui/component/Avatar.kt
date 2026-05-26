package com.kms.pincock.core.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kms.pincock.core.designsystem.theme.PincockTheme
import com.kms.pincock.core.ui.preview.PincockPreview

enum class AvatarSize(val dp: Dp, val fontSp: Int, val borderDp: Dp) {
    SM(24.dp, 10, 1.dp),
    MD(34.dp, 13, 2.dp),
    LG(56.dp, 18, 3.dp),
}

@Composable
fun Avatar(
    name: String,
    size: AvatarSize = AvatarSize.MD,
    modifier: Modifier = Modifier,
) {
    val initial = name.firstOrNull()?.toString() ?: "?"
    val palettes = PincockTheme.colors.illustrationPalettes
    val (bg, fg) = palettes[name.first().code % palettes.size]
    val border = MaterialTheme.colorScheme.surface

    Box(
        modifier = modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(bg)
            .border(size.borderDp, border, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = initial,
            color = fg,
            fontSize = size.fontSp.sp,
            style = MaterialTheme.typography.titleSmall,
        )
    }
}

@Composable
fun AvatarStack(
    names: List<String>,
    extra: Int = 0,
    size: AvatarSize = AvatarSize.SM,
    modifier: Modifier = Modifier,
) {
    val overlap = (-10).dp
    Row(modifier = modifier) {
        names.forEachIndexed { idx, n ->
            Avatar(
                name = n,
                size = size,
                modifier = if (idx > 0) Modifier.offset(x = overlap * idx) else Modifier,
            )
        }
        if (extra > 0) {
            val border = MaterialTheme.colorScheme.surface
            Box(
                modifier = Modifier
                    .offset(x = overlap * names.size)
                    .size(size.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.outlineVariant)
                    .border(size.borderDp, border, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "+$extra",
                    fontSize = size.fontSp.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/* ---------- Previews ----------------------------------------------------- */

@Preview(name = "Avatar — light")
@Composable
private fun AvatarPreviewLight() = PincockPreview(false) {
    Row {
        Avatar("지", AvatarSize.SM)
        Box(Modifier.size(8.dp))
        Avatar("민", AvatarSize.MD)
        Box(Modifier.size(8.dp))
        Avatar("혜", AvatarSize.LG)
    }
}

@Preview(name = "Avatar — dark")
@Composable
private fun AvatarPreviewDark() = PincockPreview(true) {
    Row {
        Avatar("지", AvatarSize.SM)
        Box(Modifier.size(8.dp))
        Avatar("민", AvatarSize.MD)
        Box(Modifier.size(8.dp))
        Avatar("혜", AvatarSize.LG)
    }
}

@Preview(name = "AvatarStack — light")
@Composable
private fun AvatarStackPreviewLight() = PincockPreview(false) {
    AvatarStack(names = listOf("지", "민", "혜", "도", "경"), extra = 1)
}
