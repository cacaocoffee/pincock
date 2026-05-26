package com.kms.pincock.core.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kms.pincock.core.ui.preview.PincockPreview

enum class PincockTab(val label: String, val icon: ImageVector) {
    HOME("홈", Icons.Outlined.Home),
    PIN("세션", Icons.Outlined.PushPin),
    ARCHIVE("아카이브", Icons.AutoMirrored.Outlined.MenuBook),
    ME("나", Icons.Outlined.Person),
}

@Composable
fun PincockBottomBar(
    active: PincockTab,
    onTabClick: (PincockTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 18.dp)
            .height(64.dp)
            .clip(RoundedCornerShape(32.dp))
            .border(1.dp, cs.outlineVariant, RoundedCornerShape(32.dp)),
        shadowElevation = 8.dp,
        color = cs.surface,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround,
        ) {
            PincockTab.entries.forEach { tab ->
                val isActive = tab == active
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onTabClick(tab) }
                        .padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .width(22.dp)
                            .height(4.dp)
                            .background(
                                if (isActive) cs.primary else androidx.compose.ui.graphics.Color.Transparent,
                                shape = RoundedCornerShape(4.dp),
                            ),
                    )
                    Box(modifier = Modifier.size(2.dp))
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.label,
                        tint = if (isActive) cs.primary else cs.outline,
                        modifier = Modifier.size(22.dp),
                    )
                    Text(
                        text = tab.label,
                        color = if (isActive) cs.primary else cs.outline,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

/* ---------- Previews ----------------------------------------------------- */

@Preview(name = "BottomBar — light")
@Composable
private fun BottomBarPreviewLight() = PincockPreview(false) {
    PincockBottomBar(active = PincockTab.HOME, onTabClick = {})
}

@Preview(name = "BottomBar — dark")
@Composable
private fun BottomBarPreviewDark() = PincockPreview(true) {
    PincockBottomBar(active = PincockTab.ARCHIVE, onTabClick = {})
}
