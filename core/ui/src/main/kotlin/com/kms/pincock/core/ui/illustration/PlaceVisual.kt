package com.kms.pincock.core.ui.illustration

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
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

/**
 * Pin's place-card visual. Soft palette background + two decorative blobs +
 * centered emoji. Mirrors the JSX `PlaceVisual`.
 */
@Composable
fun PlaceVisual(
    emoji: String,
    seed: Int = 0,
    height: Dp = 84.dp,
    modifier: Modifier = Modifier,
    width: Dp? = null,
) {
    val palettes = PincockTheme.colors.illustrationPalettes
    val (bg, fg) = palettes[seed % palettes.size]

    val sizeMod = when {
        width != null -> Modifier.size(width = width, height = height)
        else -> Modifier.height(height)
    }

    Box(
        modifier = modifier
            .then(sizeMod)
            .clip(RoundedCornerShape(14.dp))
            .background(bg),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            drawCircle(
                color = fg.copy(alpha = 0.22f),
                radius = w * 0.20f,
                center = androidx.compose.ui.geometry.Offset(w * 0.80f, h * 0.18f),
            )
            drawCircle(
                color = fg.copy(alpha = 0.15f),
                radius = w * 0.16f,
                center = androidx.compose.ui.geometry.Offset(w * 0.14f, h * 0.78f),
            )
        }
        Text(
            text = emoji,
            fontSize = (height.value * 0.42f).sp,
        )
    }
}

@Preview(name = "PlaceVisual — light")
@Composable
private fun PlaceVisualPreviewLight() = PincockPreview(false) {
    androidx.compose.foundation.layout.Row(
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
    ) {
        PlaceVisual("🍝", seed = 0, height = 80.dp, width = 80.dp)
        PlaceVisual("🍷", seed = 1, height = 80.dp, width = 80.dp)
        PlaceVisual("🥾", seed = 2, height = 80.dp, width = 80.dp)
        PlaceVisual("🍶", seed = 3, height = 80.dp, width = 80.dp)
    }
}

@Preview(name = "PlaceVisual — dark")
@Composable
private fun PlaceVisualPreviewDark() = PincockPreview(true) {
    PlaceVisual("🍷", seed = 0, height = 120.dp)
}
