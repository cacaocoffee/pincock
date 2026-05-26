package com.kms.pincock.core.ui.illustration

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kms.pincock.core.designsystem.theme.PincockTheme
import com.kms.pincock.core.ui.preview.PincockPreview

/**
 * Wide hero cover — bigger sibling of [GroupBlob]. JSX uses two soft circles +
 * a wavy bottom curve on a soft palette.
 */
@Composable
fun GroupCover(
    seed: Int = 0,
    emoji: String,
    height: Dp = 100.dp,
    modifier: Modifier = Modifier,
) {
    val palettes = PincockTheme.colors.illustrationPalettes
    val (bg, fg) = palettes[seed % palettes.size]

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(20.dp))
            .background(bg),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            drawCircle(
                color = fg.copy(alpha = 0.22f),
                radius = h * 0.45f,
                center = Offset(w * 0.82f, h * 0.18f),
            )
            drawCircle(
                color = fg.copy(alpha = 0.18f),
                radius = h * 0.40f,
                center = Offset(w * 0.18f, h * 0.82f),
            )
            // Wavy bottom band — Path with quadratic curves.
            val band = Path().apply {
                moveTo(0f, h * 0.90f)
                quadraticTo(w * 0.25f, h * 0.78f, w * 0.50f, h * 0.90f)
                quadraticTo(w * 0.75f, h * 1.02f, w, h * 0.90f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(band, fg.copy(alpha = 0.12f))
        }
        Text(
            text = emoji,
            fontSize = (height.value * 0.45f).sp,
        )
    }
}

@Preview(name = "GroupCover — light")
@Composable
private fun GroupCoverPreviewLight() = PincockPreview(false) {
    androidx.compose.foundation.layout.Column(
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
    ) {
        GroupCover(seed = 0, emoji = "🍻")
        GroupCover(seed = 2, emoji = "🥾", height = 80.dp)
    }
}

@Preview(name = "GroupCover — dark")
@Composable
private fun GroupCoverPreviewDark() = PincockPreview(true) {
    GroupCover(seed = 3, emoji = "🥗")
}
