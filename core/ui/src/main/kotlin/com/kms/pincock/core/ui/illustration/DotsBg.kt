package com.kms.pincock.core.ui.illustration

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kms.pincock.core.ui.preview.PincockPreview

/**
 * Decorative dot pattern for hero card backgrounds.
 * Pure draw — no composable children. Apply via [Modifier.then(dotsBgModifier())].
 */
@Composable
fun dotsBgModifier(
    color: Color = MaterialTheme.colorScheme.primary,
    tileDp: Float = 14f,
    radiusDp: Float = 1.4f,
    opacity: Float = 0.08f,
): Modifier {
    val tinted = color.copy(alpha = opacity)
    return Modifier.drawBehind {
        val tilePx = tileDp * density
        val radiusPx = radiusDp * density
        var y = tilePx / 2f
        while (y < size.height) {
            var x = tilePx / 2f
            while (x < size.width) {
                drawCircle(
                    color = tinted,
                    radius = radiusPx,
                    center = androidx.compose.ui.geometry.Offset(x, y),
                )
                x += tilePx
            }
            y += tilePx
        }
    }
}

@Preview(name = "DotsBg — light")
@Composable
private fun DotsBgPreviewLight() = PincockPreview(false) {
    Box(
        modifier = Modifier.size(width = 240.dp, height = 120.dp)
            .then(dotsBgModifier()),
    )
}

@Preview(name = "DotsBg — dark")
@Composable
private fun DotsBgPreviewDark() = PincockPreview(true) {
    Box(
        modifier = Modifier.size(width = 240.dp, height = 120.dp)
            .then(dotsBgModifier()),
    )
}
