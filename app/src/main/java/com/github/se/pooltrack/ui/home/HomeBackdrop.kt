package com.github.se.pooltrack.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.theme.poolColors

private val GlowATop = (-230).dp
private val GlowALeft = 90.dp
private val GlowASize = 460.dp
private val GlowBTop = 260.dp
private val GlowBLeft = (-230).dp
private val GlowBSize = 380.dp

/**
 * The two soft glows behind Home (`Glow / gold` and `Glow / cranberry` of the Figma file): one near
 * the top, one on the left, fading to transparent.
 */
@Composable
fun HomeBackdrop(modifier: Modifier = Modifier) {
  val pool = MaterialTheme.poolColors
  Canvas(modifier = modifier.fillMaxSize()) {
    fun glow(color: Color, left: Dp, top: Dp, size: Dp) {
      val radius = size.toPx() / 2
      val center = Offset(left.toPx() + radius, top.toPx() + radius)
      drawCircle(
          brush = Brush.radialGradient(listOf(color, color.copy(alpha = 0f)), center, radius),
          radius = radius,
          center = center,
      )
    }
    glow(pool.glowA, GlowALeft, GlowATop, GlowASize)
    glow(pool.glowB, GlowBLeft, GlowBTop, GlowBSize)
  }
}
