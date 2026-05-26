package com.kms.pincock.core.designsystem.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kms.pincock.core.designsystem.R
import com.kms.pincock.core.designsystem.theme.PincockTheme

/** 콕이 마스코트 무드 8종 + `PECK` (디자인 캔버스의 "콕!" 모먼트, fallback). */
enum class KokiMood {
    HAPPY, EXCITED, THINKING, SLEEPY, SLEEPING, SHY, PARTY, HERO, PECK,
}

@DrawableRes
private fun KokiMood.drawable(): Int = when (this) {
    KokiMood.HAPPY -> R.drawable.koki_happy
    KokiMood.EXCITED -> R.drawable.koki_excited
    KokiMood.THINKING -> R.drawable.koki_thinking
    KokiMood.SLEEPY -> R.drawable.koki_sleepy
    KokiMood.SLEEPING -> R.drawable.koki_sleeping
    KokiMood.SHY -> R.drawable.koki_shy
    KokiMood.PARTY -> R.drawable.koki_party
    KokiMood.HERO -> R.drawable.koki_hero
    KokiMood.PECK -> R.drawable.koki_excited // fallback — 별도 PNG 없음
}

@Composable
fun PincockMascot(
    mood: KokiMood,
    modifier: Modifier = Modifier,
    contentDescription: String? = "콕이",
) {
    Image(
        painter = painterResource(id = mood.drawable()),
        contentDescription = contentDescription,
        modifier = modifier,
    )
}

/* ---------- Previews ----------------------------------------------------- */

@Preview(name = "Mascot — light", widthDp = 360, heightDp = 640)
@Composable
private fun PincockMascotPreviewLight() {
    PincockTheme(darkTheme = false) {
        MascotGrid()
    }
}

@Preview(name = "Mascot — dark", widthDp = 360, heightDp = 640)
@Composable
private fun PincockMascotPreviewDark() {
    PincockTheme(darkTheme = true) {
        MascotGrid()
    }
}

@Composable
private fun MascotGrid() {
    Surface(color = PincockTheme.colors.warmSurface) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(KokiMood.entries) { mood ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier.size(80.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        PincockMascot(mood = mood, modifier = Modifier.size(72.dp))
                    }
                    Text(text = mood.name.lowercase())
                }
            }
        }
    }
}
