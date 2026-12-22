package com.github.se.pooltrack.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.github.se.pooltrack.R

/** One weight of a bundled variable font. */
@OptIn(ExperimentalTextApi::class)
private fun variableFont(resId: Int, weight: FontWeight, style: FontStyle = FontStyle.Normal) =
    Font(
        resId = resId,
        weight = weight,
        style = style,
        variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
    )

/** Sora, the heading family of the design (SIL Open Font License, see `assets/licenses`). */
val HeadingFontFamily: FontFamily =
    FontFamily(
        variableFont(R.font.sora, FontWeight.SemiBold),
        variableFont(R.font.sora, FontWeight.Bold),
    )

/** Inter, the body family of the design (SIL Open Font License, see `assets/licenses`). */
val BodyFontFamily: FontFamily =
    FontFamily(
        variableFont(R.font.inter, FontWeight.Normal),
        variableFont(R.font.inter, FontWeight.Medium),
        variableFont(R.font.inter, FontWeight.SemiBold),
        variableFont(R.font.inter_italic, FontWeight.Normal, FontStyle.Italic),
    )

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
