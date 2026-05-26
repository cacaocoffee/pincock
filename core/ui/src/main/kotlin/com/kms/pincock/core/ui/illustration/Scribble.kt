package com.kms.pincock.core.ui.illustration

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kms.pincock.core.ui.preview.PincockPreview

/**
 * Sketchy underline accent. JSX equivalent:
 *   M2 6 Q15 1 30 6 T 60 6 T 78 5
 *
 * The viewBox is 80×10. We scale to the requested [width].
 */
@Composable
fun Scribble(
    color: Color = MaterialTheme.colorScheme.primary,
    width: Dp = 80.dp,
    strokeWidth: Dp = 2.4.dp,
    modifier: Modifier = Modifier,
) {
    val aspectRatio = 8f // 80/10
    Canvas(
        modifier = modifier
            .width(width)
            .height(width / aspectRatio),
    ) {
        val sx = size.width / 80f
        val sy = size.height / 10f
        val path = Path().apply {
            moveTo(2f * sx, 6f * sy)
            quadraticTo(15f * sx, 1f * sy, 30f * sx, 6f * sy)
            // T 60 6 → reflect previous control point; we approximate
            quadraticTo(45f * sx, 11f * sy, 60f * sx, 6f * sy)
            quadraticTo(75f * sx, 1f * sy, 78f * sx, 5f * sy)
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round),
        )
    }
}

@Preview(name = "Scribble — light")
@Composable
private fun ScribblePreviewLight() = PincockPreview(false) {
    Scribble()
}

@Preview(name = "Scribble — dark")
@Composable
private fun ScribblePreviewDark() = PincockPreview(true) {
    Scribble()
}
