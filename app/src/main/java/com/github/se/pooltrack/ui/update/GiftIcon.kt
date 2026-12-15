package com.github.se.pooltrack.ui.update

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

private const val GIFT_VIEWPORT = 24f

/** The Material "card giftcard" glyph, which the core icon set lacks: an update is a gift. */
internal val GiftIcon: ImageVector =
    ImageVector.Builder(
            name = "Gift",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = GIFT_VIEWPORT,
            viewportHeight = GIFT_VIEWPORT,
        )
        .apply {
          path(fill = SolidColor(Color.Black)) {
            moveTo(20f, 6f)
            horizontalLineToRelative(-2.18f)
            curveToRelative(0.11f, -0.31f, 0.18f, -0.65f, 0.18f, -1f)
            curveToRelative(0f, -1.66f, -1.34f, -3f, -3f, -3f)
            curveToRelative(-1.05f, 0f, -1.96f, 0.54f, -2.5f, 1.35f)
            lineToRelative(-0.5f, 0.67f)
            lineToRelative(-0.5f, -0.68f)
            curveTo(10.96f, 2.54f, 10.05f, 2f, 9f, 2f)
            curveTo(7.34f, 2f, 6f, 3.34f, 6f, 5f)
            curveToRelative(0f, 0.35f, 0.07f, 0.69f, 0.18f, 1f)
            lineTo(4f, 6f)
            curveToRelative(-1.11f, 0f, -1.99f, 0.89f, -1.99f, 2f)
            lineTo(2f, 19f)
            curveToRelative(0f, 1.11f, 0.89f, 2f, 2f, 2f)
            horizontalLineToRelative(16f)
            curveToRelative(1.11f, 0f, 2f, -0.89f, 2f, -2f)
            lineTo(22f, 8f)
            curveToRelative(0f, -1.11f, -0.89f, -2f, -2f, -2f)
            close()
            moveTo(15f, 4f)
            curveToRelative(0.55f, 0f, 1f, 0.45f, 1f, 1f)
            reflectiveCurveToRelative(-0.45f, 1f, -1f, 1f)
            reflectiveCurveToRelative(-1f, -0.45f, -1f, -1f)
            reflectiveCurveToRelative(0.45f, -1f, 1f, -1f)
            close()
            moveTo(9f, 4f)
            curveToRelative(0.55f, 0f, 1f, 0.45f, 1f, 1f)
            reflectiveCurveToRelative(-0.45f, 1f, -1f, 1f)
            reflectiveCurveToRelative(-1f, -0.45f, -1f, -1f)
            reflectiveCurveToRelative(0.45f, -1f, 1f, -1f)
            close()
            moveTo(20f, 19f)
            lineTo(4f, 19f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(16f)
            verticalLineToRelative(2f)
            close()
            moveTo(20f, 14f)
            lineTo(4f, 14f)
            verticalLineToRelative(-5f)
            horizontalLineToRelative(5.08f)
            lineTo(7f, 11.83f)
            lineTo(8.62f, 13f)
            lineTo(11f, 9.76f)
            lineToRelative(1f, -1.36f)
            lineToRelative(1f, 1.36f)
            lineTo(15.38f, 13f)
            lineTo(17f, 11.83f)
            lineTo(14.92f, 9f)
            lineTo(20f, 9f)
            verticalLineToRelative(5f)
            close()
          }
        }
        .build()
