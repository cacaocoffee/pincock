package com.kms.pincock.core.designsystem.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Pincock corner radii mapped from `tokens.css`:
 *   --r-sm  10px → extraSmall
 *   --r-md  14px → small
 *   --r-lg  20px → medium
 *   --r-xl  26px → large
 *   --r-pill 999 → extraLarge (logical pill — also expose `PincockPillShape`)
 */
val PincockShapes: Shapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

val PincockPillShape = CircleShape
