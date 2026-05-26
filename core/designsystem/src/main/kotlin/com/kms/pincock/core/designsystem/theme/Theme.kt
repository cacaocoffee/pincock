package com.kms.pincock.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable

/**
 * Root theme. Brand colors are fixed (no Material-You dynamic color) so the
 * Pincock palette stays consistent across devices.
 *
 * Use [PincockTheme] (the object) inside Composables to access extended tokens:
 *   PincockTheme.colors.success
 *   PincockTheme.typo.handAccent
 */
@Composable
fun PincockTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    val pincockColors = if (darkTheme) DarkPincockColors else LightPincockColors

    CompositionLocalProvider(
        LocalPincockColors provides pincockColors,
        LocalPincockTypography provides DefaultPincockTypographyExt,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = PincockTypography,
            shapes = PincockShapes,
            content = content,
        )
    }
}

object PincockTheme {
    val colors: PincockColors
        @Composable
        @ReadOnlyComposable
        get() = LocalPincockColors.current

    val typo: PincockTypographyExt
        @Composable
        @ReadOnlyComposable
        get() = LocalPincockTypography.current
}
