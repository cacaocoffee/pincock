package com.kms.pincock.core.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/* ----- Raw token palette (1:1 with tokens.css) ---------------------------- */

object PincockPalette {
    // light
    val Bg = Color(0xFFFBF6EE)
    val Bg2 = Color(0xFFF4ECDD)
    val Surface = Color(0xFFFFFFFF)
    val SurfaceWarm = Color(0xFFFFF0DC)
    val SurfaceSoft = Color(0xFFFFF7E9)
    val Overlay = Color(0x73221A14) // alpha 0.45

    val Primary = Color(0xFFA78BFA)
    val PrimaryPressed = Color(0xFF7C4DC4)
    val PrimaryFg = Color(0xFFFFFFFF)
    val PrimaryTint = Color(0xFFEDE5FF)

    val Accent = Color(0xFFFFD400)
    val AccentTint = Color(0xFFFFF2B3)

    val Ink = Color(0xFF221A14)
    val Ink2 = Color(0xFF6E5D52)
    val Ink3 = Color(0xFFA89B91)

    val Line = Color(0xFFEEE3D2)
    val LineStrong = Color(0xFFE2D4BD)

    val Success = Color(0xFF2D9A6E)
    val SuccessTint = Color(0xFFDDF0E5)
    val Danger = Color(0xFFD14A3A)
    val DangerTint = Color(0xFFFCE3DF)
    val InfoTint = Color(0xFFE3EDF8)

    // dark
    val BgDark = Color(0xFF15110E)
    val Bg2Dark = Color(0xFF1C1612)
    val SurfaceDark = Color(0xFF221A17)
    val SurfaceWarmDark = Color(0xFF2C201A)
    val SurfaceSoftDark = Color(0xFF261D18)
    val OverlayDark = Color(0x99000000) // 0.6

    val PrimaryDark = Color(0xFFC9B6FF)
    val PrimaryPressedDark = Color(0xFFDCCCFF)
    val PrimaryFgDark = Color(0xFF1A1230)
    val PrimaryTintDark = Color(0xFF2A1F4A)

    val AccentDark = Color(0xFFFFD400)
    val AccentTintDark = Color(0xFF3A2E14)

    val InkDark = Color(0xFFFFF1E1)
    val Ink2Dark = Color(0xFFB3A095)
    val Ink3Dark = Color(0xFF7A6A60)

    val LineDark = Color(0xFF2E2520)
    val LineStrongDark = Color(0xFF3B2F28)

    val SuccessDark = Color(0xFF5BC495)
    val SuccessTintDark = Color(0xFF1B3328)
    val DangerDark = Color(0xFFF37061)
    val DangerTintDark = Color(0xFF3A1F1A)
    val InfoTintDark = Color(0xFF1F2A38)
}

/* ----- Material3 ColorScheme (light/dark) -------------------------------- */

internal val LightColors: ColorScheme = lightColorScheme(
    primary = PincockPalette.Primary,
    onPrimary = PincockPalette.PrimaryFg,
    primaryContainer = PincockPalette.PrimaryTint,
    onPrimaryContainer = PincockPalette.PrimaryPressed,
    inversePrimary = PincockPalette.PrimaryPressed,

    secondary = PincockPalette.Accent,
    onSecondary = PincockPalette.Ink,
    secondaryContainer = PincockPalette.AccentTint,
    onSecondaryContainer = PincockPalette.Ink,

    tertiary = PincockPalette.Accent,
    onTertiary = PincockPalette.Ink,
    tertiaryContainer = PincockPalette.AccentTint,
    onTertiaryContainer = PincockPalette.Ink,

    error = PincockPalette.Danger,
    onError = Color.White,
    errorContainer = PincockPalette.DangerTint,
    onErrorContainer = PincockPalette.Danger,

    background = PincockPalette.Bg,
    onBackground = PincockPalette.Ink,

    surface = PincockPalette.Surface,
    onSurface = PincockPalette.Ink,
    surfaceVariant = PincockPalette.Bg2,
    onSurfaceVariant = PincockPalette.Ink2,

    surfaceContainerLowest = PincockPalette.Surface,
    surfaceContainerLow = PincockPalette.Bg2,
    surfaceContainer = PincockPalette.Surface,
    surfaceContainerHigh = PincockPalette.SurfaceWarm,
    surfaceContainerHighest = PincockPalette.SurfaceSoft,

    outline = PincockPalette.Ink3,
    outlineVariant = PincockPalette.Line,
    scrim = PincockPalette.Overlay,
)

internal val DarkColors: ColorScheme = darkColorScheme(
    primary = PincockPalette.PrimaryDark,
    onPrimary = PincockPalette.PrimaryFgDark,
    primaryContainer = PincockPalette.PrimaryTintDark,
    onPrimaryContainer = PincockPalette.PrimaryPressedDark,
    inversePrimary = PincockPalette.PrimaryPressedDark,

    secondary = PincockPalette.AccentDark,
    onSecondary = PincockPalette.Ink,
    secondaryContainer = PincockPalette.AccentTintDark,
    onSecondaryContainer = PincockPalette.AccentDark,

    tertiary = PincockPalette.AccentDark,
    onTertiary = PincockPalette.Ink,
    tertiaryContainer = PincockPalette.AccentTintDark,
    onTertiaryContainer = PincockPalette.AccentDark,

    error = PincockPalette.DangerDark,
    onError = PincockPalette.Ink,
    errorContainer = PincockPalette.DangerTintDark,
    onErrorContainer = PincockPalette.DangerDark,

    background = PincockPalette.BgDark,
    onBackground = PincockPalette.InkDark,

    surface = PincockPalette.SurfaceDark,
    onSurface = PincockPalette.InkDark,
    surfaceVariant = PincockPalette.Bg2Dark,
    onSurfaceVariant = PincockPalette.Ink2Dark,

    surfaceContainerLowest = PincockPalette.SurfaceDark,
    surfaceContainerLow = PincockPalette.Bg2Dark,
    surfaceContainer = PincockPalette.SurfaceDark,
    surfaceContainerHigh = PincockPalette.SurfaceWarmDark,
    surfaceContainerHighest = PincockPalette.SurfaceSoftDark,

    outline = PincockPalette.Ink3Dark,
    outlineVariant = PincockPalette.LineDark,
    scrim = PincockPalette.OverlayDark,
)

/* ----- Extended colors (CompositionLocal) -------------------------------- */

@Immutable
data class PincockColors(
    val success: Color,
    val successTint: Color,
    val infoTint: Color,
    val overlay: Color,
    val shadowPop: Color,
    val warmSurface: Color,
    val softSurface: Color,
    val lineStrong: Color,
    /** seeded palette pairs (bg, fg) used by group blobs / place visuals. */
    val illustrationPalettes: List<Pair<Color, Color>>,
)

val LightPincockColors = PincockColors(
    success = PincockPalette.Success,
    successTint = PincockPalette.SuccessTint,
    infoTint = PincockPalette.InfoTint,
    overlay = PincockPalette.Overlay,
    shadowPop = Color(0x4DA78BFA), // 0.30 alpha primary
    warmSurface = PincockPalette.SurfaceWarm,
    softSurface = PincockPalette.SurfaceSoft,
    lineStrong = PincockPalette.LineStrong,
    illustrationPalettes = listOf(
        Color(0xFFFFD2BE) to Color(0xFFFF5A36), // warm coral
        Color(0xFFFFE3A8) to Color(0xFFF6C145), // mustard
        Color(0xFFD7F0DE) to Color(0xFF2D9A6E), // sage
        Color(0xFFD9E5FA) to Color(0xFF3A6BCC), // sky
        Color(0xFFF1D6E8) to Color(0xFFC73E89), // berry
        Color(0xFFE4D9F0) to Color(0xFF7C4DC4), // lilac
        Color(0xFFFFD9CF) to Color(0xFFE84720), // tomato
        Color(0xFFF5E4C8) to Color(0xFFA47030), // cinnamon
    ),
)

val DarkPincockColors = LightPincockColors.copy(
    success = PincockPalette.SuccessDark,
    successTint = PincockPalette.SuccessTintDark,
    infoTint = PincockPalette.InfoTintDark,
    overlay = PincockPalette.OverlayDark,
    shadowPop = Color(0x66A78BFA),
    warmSurface = PincockPalette.SurfaceWarmDark,
    softSurface = PincockPalette.SurfaceSoftDark,
    lineStrong = PincockPalette.LineStrongDark,
)

val LocalPincockColors = staticCompositionLocalOf { LightPincockColors }
