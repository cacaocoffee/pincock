package com.kms.pincock.core.ui.illustration

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kms.pincock.core.designsystem.theme.PincockTheme
import com.kms.pincock.core.ui.preview.PincockPreview

/** One pin on the [MapArt] map. Coordinates are normalized 0..1. */
data class MapPinSpec(
    val nx: Float,
    val ny: Float,
    val n: Int,
    val votes: Int,
    val isTop: Boolean = false,
)

private val LandColor = Color(0xFFF0E2C5)
private val ParkColor = Color(0xFFD6E8C2)
private val RiverColor = Color(0xFFB9D8E8)
private val RoadColor = Color(0xFFE8D7B0)
private val RoadDash = Color(0xFFFFFFFF)
private val BlockColor = Color(0xFFE0CFA6)

@Composable
fun MapArt(
    pins: List<MapPinSpec> = emptyList(),
    modifier: Modifier = Modifier,
    height: Dp = 220.dp,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(20.dp))
            .background(LandColor),
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height

            // Park 1 (large irregular blob top-left)
            val park = Path().apply {
                moveTo(w * 0.08f, h * 0.10f)
                quadraticTo(w * 0.30f, h * 0.06f, w * 0.50f, h * 0.16f)
                quadraticTo(w * 0.70f, h * 0.13f, w * 0.95f, h * 0.30f)
                lineTo(w * 0.95f, h * 0.42f)
                quadraticTo(w * 0.70f, h * 0.50f, w * 0.50f, h * 0.46f)
                quadraticTo(w * 0.25f, h * 0.45f, w * 0.05f, h * 0.40f)
                close()
            }
            drawPath(park, ParkColor.copy(alpha = 0.85f))

            // Park 2 (circle right)
            drawCircle(
                color = ParkColor,
                radius = h * 0.13f,
                center = Offset(w * 0.80f, h * 0.38f),
            )

            // River band
            val river = Path().apply {
                moveTo(0f, h * 0.63f)
                quadraticTo(w * 0.25f, h * 0.61f, w * 0.45f, h * 0.66f)
                quadraticTo(w * 0.70f, h * 0.71f, w, h * 0.68f)
                lineTo(w, h * 0.74f)
                lineTo(0f, h * 0.74f)
                close()
            }
            drawPath(river, RiverColor)

            // Roads
            val roadStroke = Stroke(width = (h * 0.045f).coerceAtLeast(6f))
            val road1 = Path().apply {
                moveTo(-h * 0.02f, h * 0.32f)
                quadraticTo(w * 0.33f, h * 0.35f, w * 0.66f, h * 0.30f)
                quadraticTo(w * 0.85f, h * 0.30f, w + h * 0.02f, h * 0.31f)
            }
            val road2 = Path().apply {
                moveTo(w * 0.20f, 0f)
                lineTo(w * 0.30f, h)
            }
            val road3 = Path().apply {
                moveTo(0f, h * 0.85f)
                lineTo(w, h * 0.88f)
            }
            listOf(road1, road2, road3).forEach { drawPath(it, RoadColor, style = roadStroke) }

            // Dashed white center stripes on the same roads
            val dashStroke = Stroke(
                width = 2.5f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 10f)),
            )
            listOf(road1, road2, road3).forEach {
                drawPath(it, RoadDash.copy(alpha = 0.7f), style = dashStroke)
            }

            // Block stubs
            listOf(
                Offset(w * 0.06f, h * 0.12f) to (Offset(w * 0.12f, h * 0.05f)),
                Offset(w * 0.40f, h * 0.12f) to (Offset(w * 0.13f, h * 0.05f)),
                Offset(w * 0.56f, h * 0.43f) to (Offset(w * 0.17f, h * 0.10f)),
                Offset(w * 0.11f, h * 0.75f) to (Offset(w * 0.15f, h * 0.06f)),
                Offset(w * 0.67f, h * 0.12f) to (Offset(w * 0.16f, h * 0.06f)),
            ).forEach { (origin, sz) ->
                drawRoundRect(
                    color = BlockColor.copy(alpha = 0.65f),
                    topLeft = origin,
                    size = androidx.compose.ui.geometry.Size(sz.x, sz.y),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(3f, 3f),
                )
            }
        }

        // Pin overlays
        pins.forEach { pin ->
            MapPin(
                pin = pin,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(
                        x = (height.value * 1.6f * pin.nx).dp - 36.dp,
                        y = (height.value * pin.ny).dp - 36.dp,
                    ),
            )
        }
    }
}

@Composable
private fun MapPin(pin: MapPinSpec, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    val bg = if (pin.isTop) cs.primary else cs.surface
    val fg = if (pin.isTop) cs.onPrimary else cs.onSurface
    Surface(
        modifier = modifier,
        color = bg,
        contentColor = fg,
        shape = CircleShape,
        border = if (pin.isTop) null
        else androidx.compose.foundation.BorderStroke(1.5.dp, cs.outlineVariant),
        shadowElevation = if (pin.isTop) 4.dp else 1.dp,
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            contentAlignment = Alignment.Center,
        ) {
            val label = if (pin.isTop) "★ 1위 ▲${pin.votes}" else "#${pin.n} ▲${pin.votes}"
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Preview(name = "MapArt — light")
@Composable
private fun MapArtPreviewLight() = PincockPreview(false) {
    MapArt(
        pins = listOf(
            MapPinSpec(nx = 0.25f, ny = 0.30f, n = 1, votes = 3),
            MapPinSpec(nx = 0.50f, ny = 0.22f, n = 2, votes = 5, isTop = true),
            MapPinSpec(nx = 0.70f, ny = 0.40f, n = 3, votes = 0),
        ),
        height = 200.dp,
    )
}

@Preview(name = "MapArt — dark")
@Composable
private fun MapArtPreviewDark() = PincockPreview(true) {
    MapArt(
        pins = listOf(
            MapPinSpec(nx = 0.30f, ny = 0.30f, n = 1, votes = 2),
            MapPinSpec(nx = 0.55f, ny = 0.20f, n = 2, votes = 4, isTop = true),
        ),
        height = 180.dp,
    )
}
