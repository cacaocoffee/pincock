package com.kms.pincock.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.kms.pincock.core.designsystem.R

val PretendardFont = FontFamily(
    Font(R.font.pretendard_regular, FontWeight.Normal),
    Font(R.font.pretendard_medium, FontWeight.Medium),
    Font(R.font.pretendard_bold, FontWeight.Bold),
    Font(R.font.pretendard_extrabold, FontWeight.ExtraBold),
)

val CaveatFont = FontFamily(
    Font(R.font.caveat, FontWeight.Bold),
)

/**
 * Material3 Typography mapped from `tokens.css`.
 *
 * css → m3 slot
 *   h1 (28sp/800/-0.02em) → displaySmall
 *   h2 (20sp/700)         → headlineSmall
 *   h3 (16sp/700)         → titleMedium
 *   body (15sp/400)       → bodyMedium
 *   small (13sp/400)      → bodySmall
 *   xs (11sp)             → labelSmall
 */
val PincockTypography: Typography = Typography().run {
    val base = this
    Typography(
        displaySmall = TextStyle(
            fontFamily = PretendardFont,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 28.sp,
            lineHeight = 32.sp,
            letterSpacing = (-0.56).sp,
        ),
        headlineSmall = TextStyle(
            fontFamily = PretendardFont,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            lineHeight = 24.sp,
            letterSpacing = (-0.2).sp,
        ),
        titleMedium = TextStyle(
            fontFamily = PretendardFont,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            lineHeight = 20.sp,
            letterSpacing = (-0.08).sp,
        ),
        titleSmall = TextStyle(
            fontFamily = PretendardFont,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            lineHeight = 18.sp,
        ),
        bodyLarge = TextStyle(
            fontFamily = PretendardFont,
            fontWeight = FontWeight.Normal,
            fontSize = 16.sp,
            lineHeight = 22.sp,
        ),
        bodyMedium = TextStyle(
            fontFamily = PretendardFont,
            fontWeight = FontWeight.Normal,
            fontSize = 15.sp,
            lineHeight = 21.sp,
            letterSpacing = (-0.075).sp,
        ),
        bodySmall = TextStyle(
            fontFamily = PretendardFont,
            fontWeight = FontWeight.Normal,
            fontSize = 13.sp,
            lineHeight = 18.sp,
        ),
        labelLarge = TextStyle(
            fontFamily = PretendardFont,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            lineHeight = 20.sp,
        ),
        labelMedium = TextStyle(
            fontFamily = PretendardFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            lineHeight = 16.sp,
        ),
        labelSmall = TextStyle(
            fontFamily = PretendardFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            letterSpacing = 0.4.sp,
        ),
    ).copy(
        displayLarge = base.displayLarge.copy(fontFamily = PretendardFont),
        displayMedium = base.displayMedium.copy(fontFamily = PretendardFont),
        headlineLarge = base.headlineLarge.copy(fontFamily = PretendardFont),
        headlineMedium = base.headlineMedium.copy(fontFamily = PretendardFont),
        titleLarge = base.titleLarge.copy(fontFamily = PretendardFont),
    )
}

/**
 * Pincock-specific accents that don't fit the M3 slots:
 * - `handAccent` — Caveat handwriting, used for "꽂힌 추억", "안녕!" style labels.
 * - `numTabular` — tabular figures for dates/times/counts.
 */
@Immutable
data class PincockTypographyExt(
    val handAccent: TextStyle,
    val numTabular: TextStyle,
)

val DefaultPincockTypographyExt = PincockTypographyExt(
    handAccent = TextStyle(
        fontFamily = CaveatFont,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 22.sp,
    ),
    numTabular = TextStyle(
        fontFamily = PretendardFont,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        // Compose-side equivalent of CSS `font-variant-numeric: tabular-nums` is
        // handled per usage via PlatformTextStyle/FeatureSettings if needed.
    ),
)

val LocalPincockTypography = staticCompositionLocalOf { DefaultPincockTypographyExt }
