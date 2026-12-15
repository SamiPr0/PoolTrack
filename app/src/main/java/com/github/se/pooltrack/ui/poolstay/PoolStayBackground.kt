package com.github.se.pooltrack.ui.poolstay

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val IceGlow = Color(0xFF8FD0EE)
private val CranberryGlow = Color(0xFFD13347)

private val IceGlowRadius = 230.dp
private val CranberryGlowRadius = 190.dp

/** The ice glow's centre sits this far left of the right edge, at the top. */
private val IceGlowInset = 40.dp

/** The cranberry glow's centre: this far left of the left edge, this far from the top. */
private val CranberryGlowInset = 40.dp
private val CranberryGlowTop = 450.dp

private const val IceGlowAlpha = 0.22f
private const val CranberryGlowAlpha = 0.16f

/**
 * The page of the Pool Stay screen: the background color with the two soft radial glows of the
 * Figma frame (`Glow / gold`, in ice blue, at the top right and `Glow / cranberry` at the left),
 * and the [content] on top.
 */
@Composable
fun PoolStayBackground(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
  Box(
      modifier =
          modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).drawBehind {
            drawGlow(IceGlow, IceGlowAlpha, IceGlowRadius, size.width - IceGlowInset.toPx(), 0f)
            drawGlow(
                CranberryGlow,
                CranberryGlowAlpha,
                CranberryGlowRadius,
                -CranberryGlowInset.toPx(),
                CranberryGlowTop.toPx(),
            )
          },
      content = { content() },
  )
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawGlow(
    color: Color,
    alpha: Float,
    radius: Dp,
    cx: Float,
    cy: Float,
) {
  val r = radius.toPx()
  drawCircle(
      brush =
          Brush.radialGradient(
              colors = listOf(color.copy(alpha = alpha), color.copy(alpha = 0f)),
              center = Offset(cx, cy),
              radius = r,
          ),
      radius = r,
      center = Offset(cx, cy),
  )
}
