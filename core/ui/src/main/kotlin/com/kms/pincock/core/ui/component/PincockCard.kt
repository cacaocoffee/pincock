package com.kms.pincock.core.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kms.pincock.core.designsystem.theme.PincockTheme
import com.kms.pincock.core.ui.preview.PincockPreview

enum class CardTone { DEFAULT, WARM, SOFT }

@Composable
fun PincockCard(
    modifier: Modifier = Modifier,
    tone: CardTone = CardTone.DEFAULT,
    flat: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val ext = PincockTheme.colors
    val cs = MaterialTheme.colorScheme
    val container = when (tone) {
        CardTone.DEFAULT -> cs.surface
        CardTone.WARM -> ext.warmSurface
        CardTone.SOFT -> ext.softSurface
    }
    val elevation = if (flat) 0.dp else 2.dp
    val border = if (flat) BorderStroke(1.dp, cs.outlineVariant) else null

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = container),
        elevation = CardDefaults.cardElevation(defaultElevation = elevation),
        border = border,
    ) {
        Column(modifier = Modifier.padding(contentPadding)) {
            content()
        }
    }
}

/* ---------- Previews ----------------------------------------------------- */

@Preview(name = "Card — light")
@Composable
private fun CardPreviewLight() = PincockPreview(false) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PincockCard {
            Text("기본 카드", style = MaterialTheme.typography.titleMedium)
            Text("크림 배경 위에 그림자 카드.", style = MaterialTheme.typography.bodyMedium)
        }
        PincockCard(tone = CardTone.WARM) {
            Text("WARM 카드 (다음 약속 히어로용)", style = MaterialTheme.typography.titleMedium)
        }
        PincockCard(tone = CardTone.SOFT) {
            Text("SOFT 카드", style = MaterialTheme.typography.titleMedium)
        }
        PincockCard(flat = true) {
            Text("Flat (outline only)", style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Preview(name = "Card — dark")
@Composable
private fun CardPreviewDark() = PincockPreview(true) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PincockCard {
            Text("기본 카드 (dark)", style = MaterialTheme.typography.titleMedium)
        }
        PincockCard(tone = CardTone.WARM) {
            Text("WARM 다크", style = MaterialTheme.typography.titleMedium)
        }
    }
}
