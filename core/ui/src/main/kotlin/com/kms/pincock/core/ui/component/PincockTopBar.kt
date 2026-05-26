package com.kms.pincock.core.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kms.pincock.core.ui.preview.PincockPreview

@Composable
fun PincockTopBar(
    title: String? = null,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    kicker: String? = null,
    large: Boolean = false,
    accent: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val padH = if (large) 24.dp else 20.dp
    val padTop = if (large) 8.dp else 4.dp

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = padH, end = padH, top = padTop, bottom = 8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().height(40.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (onBack != null) {
                    PincockIconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "뒤로",
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
                if (!large && title != null) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                content = actions,
            )
        }

        if (large) {
            if (kicker != null) {
                Text(
                    text = kicker.uppercase(),
                    color = if (accent) cs.primary else cs.onSurfaceVariant,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 14.dp),
                )
            }
            if (title != null) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.displaySmall,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
        }
    }
}

/* ---------- Previews ----------------------------------------------------- */

@Preview(name = "TopBar — small")
@Composable
private fun TopBarSmallPreview() = PincockPreview(false) {
    PincockTopBar(
        title = "홍대 모임 🍻",
        onBack = {},
        actions = {
            PincockIconButton(onClick = {}) { Text("⋯") }
        }
    )
}

@Preview(name = "TopBar — large kicker")
@Composable
private fun TopBarLargePreview() = PincockPreview(false) {
    PincockTopBar(
        title = "언제 만날까?",
        onBack = {},
        kicker = "STEP 1 · 날짜",
        large = true,
        accent = true,
    )
}

@Preview(name = "TopBar — dark")
@Composable
private fun TopBarDarkPreview() = PincockPreview(true) {
    PincockTopBar(
        title = "새 세션",
        onBack = {},
    )
}
