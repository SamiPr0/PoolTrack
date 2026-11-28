package com.github.se.pooltrack.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * The heading family of the design is Sora and the body family Inter. Neither font is bundled yet,
 * so both fall back to the system font; point these two at the real families once the font files
 * are added and every style below picks them up.
 */
val HeadingFontFamily: FontFamily = FontFamily.Default
val BodyFontFamily: FontFamily = FontFamily.Default

private fun heading(
    weight: FontWeight,
    size: Int,
    lineHeight: Int,
    letterSpacing: Double,
): TextStyle =
    TextStyle(
        fontFamily = HeadingFontFamily,
        fontWeight = weight,
        fontSize = size.sp,
        lineHeight = lineHeight.sp,
        letterSpacing = letterSpacing.sp,
    )

private fun body(
    weight: FontWeight,
    size: Int,
    lineHeight: Int,
    letterSpacing: Double,
): TextStyle =
    TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = weight,
        fontSize = size.sp,
        lineHeight = lineHeight.sp,
        letterSpacing = letterSpacing.sp,
    )

/**
 * The type scale of the v2 Figma file (the display, headline, title, body and label text styles).
 */
val Typography =
    Typography(
        displayLarge = heading(FontWeight.Bold, 57, 64, -0.25),
        displayMedium = heading(FontWeight.Bold, 45, 52, -1.0),
        displaySmall = heading(FontWeight.Bold, 36, 44, -0.5),
        headlineLarge = heading(FontWeight.SemiBold, 32, 40, 0.0),
        headlineMedium = heading(FontWeight.SemiBold, 28, 36, 0.0),
        headlineSmall = heading(FontWeight.SemiBold, 24, 32, 0.0),
        titleLarge = heading(FontWeight.SemiBold, 22, 28, -0.2),
        titleMedium = heading(FontWeight.SemiBold, 16, 24, 0.15),
        titleSmall = heading(FontWeight.SemiBold, 14, 20, 0.1),
        bodyLarge = body(FontWeight.Normal, 16, 24, 0.5),
        bodyMedium = body(FontWeight.Normal, 14, 20, 0.25),
        bodySmall = body(FontWeight.Normal, 13, 18, 0.4),
        labelLarge = body(FontWeight.Medium, 14, 20, 0.1),
        labelMedium = body(FontWeight.Medium, 13, 18, 0.6),
        labelSmall = body(FontWeight.Normal, 12, 16, 1.2),
    )
