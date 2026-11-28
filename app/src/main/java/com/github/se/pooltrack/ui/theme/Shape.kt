package com.github.se.pooltrack.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * The corner radii of the v2 Figma file: `radius/xs` 4, `sm` 8, `md` 12, `lg` 16, `xl` 28. Buttons,
 * chips and avatars use the full (pill) radius, [PillShape].
 */
val Shapes =
    Shapes(
        extraSmall = RoundedCornerShape(4.dp),
        small = RoundedCornerShape(8.dp),
        medium = RoundedCornerShape(12.dp),
        large = RoundedCornerShape(16.dp),
        extraLarge = RoundedCornerShape(28.dp),
    )

/** `radius/full`: buttons, chips and avatars. */
val PillShape = CircleShape
