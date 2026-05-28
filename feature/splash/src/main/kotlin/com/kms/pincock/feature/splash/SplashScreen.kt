package com.kms.pincock.feature.splash

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kms.pincock.core.designsystem.component.KokiMood
import com.kms.pincock.core.designsystem.component.PincockMascot
import com.kms.pincock.core.ui.illustration.dotsBgModifier
import com.kms.pincock.core.ui.preview.PincockPreview
import kotlinx.coroutines.delay

private const val SPLASH_DELAY_MS = 1600L

@Composable
fun SplashContent(modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(cs.background)
            .then(dotsBgModifier(color = cs.primary, tileDp = 22f, radiusDp = 1.4f, opacity = 0.18f)),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterVertically),
        ) {
            PincockMascot(mood = KokiMood.HAPPY, modifier = Modifier.size(180.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "핀콕",
                    fontSize = 56.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-2.2).sp,
                    color = cs.onBackground,
                    style = MaterialTheme.typography.displayLarge,
                )
                Text(
                    text = "장소를 콕! 찍어주는 약속 메이트",
                    style = MaterialTheme.typography.bodyMedium,
                    color = cs.primary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 12.dp),
                )
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 60.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            repeat(3) { i ->
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (i == 0) cs.primary else cs.outlineVariant),
                )
            }
        }
    }
}

@Composable
fun SplashScreen(onFinish: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(SPLASH_DELAY_MS)
        onFinish()
    }
    SplashContent()
}

/* ---------- Previews ----------------------------------------------------- */

@Preview(name = "Light")
@Composable
private fun SplashPreviewLight() = PincockPreview(false) { SplashContent() }

@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SplashPreviewDark() = PincockPreview(true) { SplashContent() }
