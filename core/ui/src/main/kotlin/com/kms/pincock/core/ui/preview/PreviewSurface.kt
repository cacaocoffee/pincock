package com.kms.pincock.core.ui.preview

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kms.pincock.core.designsystem.theme.PincockTheme

/**
 * Renders [content] inside a Pincock-themed Surface for previews.
 * The `darkTheme` parameter switches palette to validate both modes.
 */
@Composable
fun PincockPreview(
    darkTheme: Boolean = false,
    padding: PaddingValues = PaddingValues(16.dp),
    content: @Composable () -> Unit,
) {
    PincockTheme(darkTheme = darkTheme) {
        Surface(color = MaterialTheme.colorScheme.background) {
            Box(modifier = Modifier.padding(padding)) {
                content()
            }
        }
    }
}

@Preview(name = "light", showBackground = true)
@Composable
private fun PreviewSurfaceLight() {
    PincockPreview(darkTheme = false) {
        androidx.compose.material3.Text(
            text = "안녕, 핀콕!",
            style = MaterialTheme.typography.titleMedium,
        )
    }
}

@Preview(name = "dark", showBackground = true)
@Composable
private fun PreviewSurfaceDark() {
    PincockPreview(darkTheme = true) {
        androidx.compose.material3.Text(
            text = "안녕, 핀콕!",
            style = MaterialTheme.typography.titleMedium,
        )
    }
}
