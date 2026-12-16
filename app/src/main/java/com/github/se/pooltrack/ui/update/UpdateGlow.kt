package com.github.se.pooltrack.ui.update

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private const val GOLD_ALPHA = 0.22f
private const val CRANBERRY_ALPHA = 0.16f

/** `Glow / gold` of the Update Required frame: 460 dp across, its centre at (320, 0) dp. */
private val GOLD_GLOW = Color(0xFF8FD0EE)
private const val GOLD_RADIUS_DP = 230f
private const val GOLD_CENTER_X_DP = 320f
private const val GOLD_CENTER_Y_DP = 0f

/** `Glow / cranberry`: 380 dp across, its centre at (-40, 450) dp. */
private val CRANBERRY_GLOW = Color(0xFFD13347)
private const val CRANBERRY_RADIUS_DP = 190f
private const val CRANBERRY_CENTER_X_DP = -40f
private const val CRANBERRY_CENTER_Y_DP = 450f

/**
 * Paints the two soft radial glows behind the Update Required screen, at the places and sizes of
 * the Figma frame: gold (ice blue) at the top right and cranberry at the left.
 */
internal fun Modifier.updateGlow(): Modifier = drawBehind {
  drawGlow(GOLD_GLOW, GOLD_ALPHA, GOLD_RADIUS_DP, GOLD_CENTER_X_DP, GOLD_CENTER_Y_DP)
  drawGlow(
      CRANBERRY_GLOW,
      CRANBERRY_ALPHA,
      CRANBERRY_RADIUS_DP,
      CRANBERRY_CENTER_X_DP,
      CRANBERRY_CENTER_Y_DP,
  )
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawGlow(
    color: Color,
    alpha: Float,
    radiusDp: Float,
    centerXDp: Float,
    centerYDp: Float,
) {
  val center = Offset(centerXDp.dp.toPx(), centerYDp.dp.toPx())
  drawCircle(
      brush =
          Brush.radialGradient(
              colors = listOf(color.copy(alpha = alpha), color.copy(alpha = 0f)),
              center = center,
              radius = radiusDp.dp.toPx(),
          ),
      radius = radiusDp.dp.toPx(),
      center = center,
  )
}
