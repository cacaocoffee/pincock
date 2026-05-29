package com.kms.pincock.core.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class BtnVariant { DEFAULT, PRIMARY, GHOST, OUTLINE, SOFT, INK }
enum class BtnSize { SM, MD }

private data class BtnLook(
    val bg: Color, val fg: Color, val borderColor: Color, val borderWidth: Dp,
)

@Composable
private fun lookForVariant(variant: BtnVariant): BtnLook {
    val cs = MaterialTheme.colorScheme
    return when (variant) {
        BtnVariant.DEFAULT -> BtnLook(cs.surface, cs.onSurface, Color.Transparent, 0.dp)
        BtnVariant.PRIMARY -> BtnLook(cs.primary, cs.onPrimary, Color.Transparent, 0.dp)
        BtnVariant.GHOST -> BtnLook(Color.Transparent, cs.onSurface, Color.Transparent, 0.dp)
        BtnVariant.OUTLINE -> BtnLook(Color.Transparent, cs.onSurface, cs.outline, 1.dp)
        BtnVariant.SOFT -> BtnLook(cs.primaryContainer, cs.primary, Color.Transparent, 0.dp)
        BtnVariant.INK -> BtnLook(cs.onSurface, cs.background, Color.Transparent, 0.dp)
    }
}

@Composable
fun PincockButton(
    text: String,
    onClick: () -> Unit,
    variant: BtnVariant = BtnVariant.DEFAULT,
    size: BtnSize = BtnSize.MD,
    block: Boolean = false,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val look = lookForVariant(variant)
    val (heightDp, padH, fontSp) = when (size) {
        BtnSize.SM -> Triple(34.dp, 12.dp, 13)
        BtnSize.MD -> Triple(44.dp, 18.dp, 15)
    }

    val widthMod = if (block) Modifier.fillMaxWidth() else Modifier

    Row(
        modifier = modifier
            .then(widthMod)
            .height(heightDp)
            .clip(CircleShape)
            .then(
                if (look.borderWidth > 0.dp)
                    Modifier.border(look.borderWidth, look.borderColor, CircleShape)
                else Modifier
            )
            .background(look.bg)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = padH),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
    ) {
        if (leading != null) leading()
        Text(
            text = text,
            color = look.fg,
            fontSize = fontSp.sp,
            fontWeight = FontWeight.Bold,
        )
        if (trailing != null) trailing()
    }
}

@Composable
fun PincockIconButton(
    onClick: () -> Unit,
    variant: BtnVariant = BtnVariant.GHOST,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    content: @Composable () -> Unit,
) {
    val look = lookForVariant(variant)
    Box(
        modifier = modifier
            .size(40.dp)
            .clip(CircleShape)
            .then(
                if (look.borderWidth > 0.dp)
                    Modifier.border(look.borderWidth, look.borderColor, CircleShape)
                else Modifier
            )
            .then(
                if (contentDescription != null)
                    Modifier.semantics { this.contentDescription = contentDescription }
                else Modifier
            )
            .background(look.bg)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

/* ---------- Previews ----------------------------------------------------- */

@Preview(name = "Button — light")
@Composable
private fun ButtonPreviewLight() =
    com.kms.pincock.core.ui.preview.PincockPreview(false) {
        androidx.compose.foundation.layout.Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PincockButton("기본", onClick = {})
            PincockButton("Primary CTA", onClick = {}, variant = BtnVariant.PRIMARY, block = true)
            PincockButton("Ghost", onClick = {}, variant = BtnVariant.GHOST)
            PincockButton("Outline", onClick = {}, variant = BtnVariant.OUTLINE)
            PincockButton("Soft", onClick = {}, variant = BtnVariant.SOFT)
            PincockButton("Ink", onClick = {}, variant = BtnVariant.INK)
            PincockButton("Small", onClick = {}, size = BtnSize.SM, variant = BtnVariant.OUTLINE)
        }
    }

@Preview(name = "Button — dark")
@Composable
private fun ButtonPreviewDark() =
    com.kms.pincock.core.ui.preview.PincockPreview(true) {
        androidx.compose.foundation.layout.Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PincockButton("Primary", onClick = {}, variant = BtnVariant.PRIMARY, block = true)
            PincockButton("Outline", onClick = {}, variant = BtnVariant.OUTLINE)
        }
    }
