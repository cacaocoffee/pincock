package com.kms.pincock.core.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kms.pincock.core.designsystem.theme.PincockTheme
import com.kms.pincock.core.ui.preview.PincockPreview

enum class ChipTone { DEFAULT, SOLID, PRIMARY, ACCENT, SUCCESS, DANGER }
enum class ChipSize { MD, LG }

@Composable
fun PincockChip(
    text: String,
    tone: ChipTone = ChipTone.DEFAULT,
    size: ChipSize = ChipSize.MD,
    leading: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val ext = PincockTheme.colors

    val (bg, fg, borderColor) = when (tone) {
        ChipTone.DEFAULT -> Triple(cs.surface, cs.onSurfaceVariant, cs.outlineVariant)
        ChipTone.SOLID -> Triple(cs.onSurface, cs.background, cs.onSurface)
        ChipTone.PRIMARY -> Triple(cs.primaryContainer, cs.onPrimaryContainer, Color.Transparent)
        ChipTone.ACCENT -> Triple(cs.secondaryContainer, cs.onSecondaryContainer, Color.Transparent)
        ChipTone.SUCCESS -> Triple(ext.successTint, ext.success, Color.Transparent)
        ChipTone.DANGER -> Triple(cs.errorContainer, cs.onErrorContainer, Color.Transparent)
    }

    val (heightDp, padH, fontSp) = when (size) {
        ChipSize.MD -> Triple(28.dp, 10.dp, 12)
        ChipSize.LG -> Triple(34.dp, 14.dp, 13)
    }

    Row(
        modifier = modifier
            .height(heightDp)
            .clip(CircleShape)
            .background(bg)
            .border(width = 1.dp, color = borderColor, shape = CircleShape)
            .padding(horizontal = padH),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (leading != null) {
            Box(contentAlignment = Alignment.Center) { leading() }
        }
        Text(
            text = text,
            color = fg,
            fontSize = fontSp.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

/* ---------- Previews ----------------------------------------------------- */

@Preview(name = "Chip — light")
@Composable
private fun ChipPreviewLight() = PincockPreview(false) {
    androidx.compose.foundation.layout.Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            PincockChip("D-2", tone = ChipTone.SOLID)
            PincockChip("진행중", tone = ChipTone.PRIMARY)
            PincockChip("BEST", tone = ChipTone.ACCENT)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            PincockChip("기본")
            PincockChip("4명 확정", tone = ChipTone.SUCCESS)
            PincockChip("오류", tone = ChipTone.DANGER)
        }
        PincockChip("Large size", size = ChipSize.LG, tone = ChipTone.PRIMARY)
    }
}

@Preview(name = "Chip — dark")
@Composable
private fun ChipPreviewDark() = PincockPreview(true) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        PincockChip("D-2", tone = ChipTone.SOLID)
        PincockChip("진행중", tone = ChipTone.PRIMARY)
        PincockChip("BEST", tone = ChipTone.ACCENT)
        PincockChip("✓ ON", tone = ChipTone.SUCCESS)
    }
}
