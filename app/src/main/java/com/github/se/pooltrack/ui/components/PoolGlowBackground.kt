package com.github.se.pooltrack.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.theme.poolColors

/**
 * One soft radial glow of a page: [color] at the [center] fading to nothing at [radius]. The
 * [center] is measured from the top left corner of the page, and may lie outside of it.
 */
@Immutable data class PoolGlow(val color: Color, val center: DpOffset, val radius: Dp)

/** The radius of the top glow (a 460 dp circle in the v2 Figma file). */
val PoolGlowTopRadius = 230.dp

/** The radius of the lower glow (a 380 dp circle in the v2 Figma file). */
val PoolGlowLowerRadius = 190.dp

/** The top glow's centre: this far from the left edge, on the top edge, of a 360 dp frame. */
private val PoolGlowTopCenter = DpOffset(320.dp, 0.dp)

/** The lower glow's centre: left of the left edge, below the top edge. */
private val PoolGlowLowerCenter = DpOffset((-40).dp, 450.dp)

/** The alpha of a glow at its outer edge: fully faded out. */
private const val GLOW_EDGE_ALPHA = 0f

/**
 * The two glows of the Figma pages (`Glow / A` at the top right, `Glow / B` at the left, on a 360
 * dp wide frame), in the colors of the current mode.
 */
@Composable
fun poolPageGlows(): List<PoolGlow> {
  val pool = MaterialTheme.poolColors
  return listOf(
      PoolGlow(pool.glowA, PoolGlowTopCenter, PoolGlowTopRadius),
      PoolGlow(pool.glowB, PoolGlowLowerCenter, PoolGlowLowerRadius),
  )
}

/** Paints the two Figma page glows behind the content of this modifier. */
@Composable fun Modifier.poolGlows(): Modifier = poolGlows(poolPageGlows())

/**
 * Paints the [glows] behind the content of this modifier. Use it on a page that already has its own
 * background, e.g. a `Scaffold`.
 */
fun Modifier.poolGlows(glows: List<PoolGlow>): Modifier = drawBehind { drawGlows(glows) }

/** Draws each of the [glows] as a radial gradient fading from its color to transparent. */
internal fun DrawScope.drawGlows(glows: List<PoolGlow>) {
  glows.forEach { glow ->
    val center = Offset(glow.center.x.toPx(), glow.center.y.toPx())
    val radius = glow.radius.toPx()
    drawCircle(
        brush =
            Brush.radialGradient(
                listOf(glow.color, glow.color.copy(alpha = GLOW_EDGE_ALPHA)),
                center = center,
                radius = radius,
            ),
        radius = radius,
        center = center,
    )
  }
}

/**
 * A full page with the two Figma page glows: the background color, the glows on it and the
 * [content] on top. Mirrors the page frames of the v2 Figma file.
 */
@Composable
fun PoolGlowBackground(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
  PoolGlowBackground(modifier, poolPageGlows(), content)
}

/** A full page like the one above, with the [glows] of your choice instead of the page glows. */
@Composable
fun PoolGlowBackground(
    modifier: Modifier,
    glows: List<PoolGlow>,
    content: @Composable () -> Unit,
) {
  Box(
      modifier =
          modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).poolGlows(glows),
      content = { content() },
  )
}
