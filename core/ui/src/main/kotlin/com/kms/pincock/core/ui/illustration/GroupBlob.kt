package com.kms.pincock.core.ui.illustration

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kms.pincock.core.designsystem.theme.PincockTheme
import com.kms.pincock.core.ui.preview.PincockPreview

/**
 * Group avatar blob — soft palette square with two decorative circles + emoji.
 */
@Composable
fun GroupBlob(
    seed: Int = 0,
    emoji: String,
    size: Dp = 56.dp,
    modifier: Modifier = Modifier,
) {
    val palettes = PincockTheme.colors.illustrationPalettes
    val (bg, fg) = palettes[seed % palettes.size]

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(18.dp))
            .background(bg),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = this.size.width
            val h = this.size.height
            drawCircle(
                color = fg.copy(alpha = 0.18f),
                radius = w * 0.30f,
                center = androidx.compose.ui.geometry.Offset(w * 0.78f, h * 0.20f),
            )
            drawCircle(
                color = fg.copy(alpha = 0.13f),
                radius = w * 0.23f,
                center = androidx.compose.ui.geometry.Offset(w * 0.16f, h * 0.85f),
            )
        }
        Text(
            text = emoji,
            fontSize = (size.value * 0.40f).sp,
        )
    }
}

@Preview(name = "GroupBlob — light")
@Composable
private fun GroupBlobPreviewLight() = PincockPreview(false) {
    androidx.compose.foundation.layout.Row(
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
    ) {
        listOf("🍻" to 0, "🥾" to 2, "📚" to 5, "🥗" to 3, "🏡" to 4).forEach { (e, s) ->
            GroupBlob(seed = s, emoji = e, size = 52.dp)
        }
    }
}

@Preview(name = "GroupBlob — dark")
@Composable
private fun GroupBlobPreviewDark() = PincockPreview(true) {
    GroupBlob(seed = 0, emoji = "🍻", size = 80.dp)
}
