package com.github.se.pooltrack.ui.home.swims

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.theme.poolColors

/** A row of arches along the bottom of the hero, the drifts of the `Hero` component. */
private class Wave(val crestY: Int, val baseY: Int, val arches: Int)

private val BackWave = Wave(crestY = 176, baseY = 183, arches = 4)
private val FrontWave = Wave(crestY = 184, baseY = 191, arches = 3)
private const val BACK_WAVE_ALPHA = 0.2f
private const val FRONT_WAVE_ALPHA = 0.7f
/** A cubic with both controls `lift` above its ends rises by three quarters of `lift`. */
private const val ARCH_CONTROL = 4f / 3f
private const val THIRD = 1f / 3f

/** The width the art is drawn for; what runs along the hero scales with its real width. */
private const val DESIGN_WIDTH = 328f

private val BuoyCenterX = 270.dp
private val BuoyCenterY = 140.dp
private val BuoyOuterRadius = 34.dp
private val BuoyInnerRadius = 17.dp
private const val BUOY_STRIPES = 4
private const val STRIPE_SWEEP = 45f
private const val QUARTER_TURN = 90f
private val ShadowLeft = 235.dp
private val ShadowTop = 174.dp
private val ShadowWidth = 70.dp
private val ShadowHeight = 14.dp
private const val SHADOW_ALPHA = 0.4f
private const val EDGE_ALPHA = 0.3f
private val HoleEdgeWidth = 2.5.dp
private val OuterEdgeWidth = 1.5.dp
/** The highlight arc of the buoy, from its left end. */
private val GlintLeft = 244.dp
private val GlintTop = 114.dp
private val GlintWidth = 3.dp
/** The glint's curve, from [GlintLeft] and [GlintTop]: its start, two controls and end. */
private val GlintStart = DpOffset(x = 0.dp, y = 15.dp)
private val GlintFirstControl = DpOffset(x = 1.3.dp, y = 7.7.dp)
private val GlintSecondControl = DpOffset(x = 6.dp, y = 2.7.dp)
private val GlintEnd = DpOffset(x = 14.dp, y = 0.dp)
private const val GLINT_ALPHA = 0.6f

/** How far a cubic curve with two equal controls drops, per unit of t(1 - t). */
private const val CUBIC_SAG = 3
private val WireTop = 10.dp
private val WireSag = 26.7.dp
private val WireWidth = 1.5.dp
private val BulbWidth = 9.dp
private val BulbHeight = 11.dp
private val BulbHang = 2.dp
private val BulbGlowRadius = 11.dp
private const val BULB_COUNT = 9
private const val FIRST_BULB_CENTER = 23f
private const val BULB_STEP = 35.25f
private const val BULB_GLOW_ALPHA = 0.7f

/** The lights along the top, the two drifts along the bottom and the lifebuoy on the right. */
@Composable
internal fun HeroArt(modifier: Modifier = Modifier) {
  val pool = MaterialTheme.poolColors
  val scheme = MaterialTheme.colorScheme
  val bulbs = listOf(scheme.secondary, pool.highlight, pool.bulbWhite, scheme.primary)
  Canvas(modifier = modifier.fillMaxSize()) {
    drawWave(BackWave, pool.heroDriftBack.copy(alpha = BACK_WAVE_ALPHA))
    drawBuoy(pool.accentRed, pool.buoyWhite, scheme.background)
    drawWave(FrontWave, pool.heroDriftFront.copy(alpha = FRONT_WAVE_ALPHA))
    drawWire(scheme.onSurface)
    drawBulbs(bulbs, pool.bulbGlows)
  }
}

private fun DrawScope.drawWave(wave: Wave, color: Color) {
  val base = wave.baseY.dp.toPx()
  val control = base - (wave.baseY - wave.crestY).dp.toPx() * ARCH_CONTROL
  val step = size.width / wave.arches
  val path =
      Path().apply {
        moveTo(0f, base)
        for (i in 0 until wave.arches) {
          val x = i * step
          cubicTo(x + step * THIRD, control, x + step * 2 * THIRD, control, x + step, base)
        }
        lineTo(size.width, size.height)
        lineTo(0f, size.height)
        close()
      }
  drawPath(path, color)
}

private fun DrawScope.drawBuoy(red: Color, white: Color, shade: Color) {
  drawOval(
      shade.copy(alpha = SHADOW_ALPHA),
      topLeft = Offset(ShadowLeft.toPx(), ShadowTop.toPx()),
      size = Size(ShadowWidth.toPx(), ShadowHeight.toPx()),
  )
  val center = Offset(BuoyCenterX.toPx(), BuoyCenterY.toPx())
  val outer = BuoyOuterRadius.toPx()
  val inner = BuoyInnerRadius.toPx()
  val radius = (outer + inner) / 2
  val ring = Stroke(outer - inner)
  drawCircle(white, radius, center, style = ring)
  for (stripe in 0 until BUOY_STRIPES) {
    drawArc(
        color = red,
        startAngle = stripe * QUARTER_TURN - STRIPE_SWEEP / 2,
        sweepAngle = STRIPE_SWEEP,
        useCenter = false,
        topLeft = Offset(center.x - radius, center.y - radius),
        size = Size(radius * 2, radius * 2),
        style = ring,
    )
  }
  val edge = shade.copy(alpha = EDGE_ALPHA)
  drawCircle(edge, inner, center, style = Stroke(HoleEdgeWidth.toPx()))
  drawCircle(edge, outer, center, style = Stroke(OuterEdgeWidth.toPx()))
  val left = GlintLeft.toPx()
  val top = GlintTop.toPx()
  val glint =
      Path().apply {
        fun at(point: DpOffset) = Offset(left + point.x.toPx(), top + point.y.toPx())
        val start = at(GlintStart)
        val first = at(GlintFirstControl)
        val second = at(GlintSecondControl)
        val end = at(GlintEnd)
        moveTo(start.x, start.y)
        cubicTo(first.x, first.y, second.x, second.y, end.x, end.y)
      }
  drawPath(
      glint,
      white.copy(alpha = GLINT_ALPHA),
      style = Stroke(GlintWidth.toPx(), cap = StrokeCap.Round),
  )
}

private fun DrawScope.drawWire(color: Color) {
  val top = WireTop.toPx()
  val sag = WireSag.toPx()
  val path =
      Path().apply {
        moveTo(0f, top)
        cubicTo(size.width * THIRD, top + sag, size.width * 2 * THIRD, top + sag, size.width, top)
      }
  drawPath(path, color, style = Stroke(WireWidth.toPx()))
}

/** Where the wire is at [t] (0 to 1) along the hero, below [WireTop]. */
private fun wireDrop(t: Float): Float = CUBIC_SAG * t * (1 - t)

private fun DrawScope.drawBulbs(colors: List<Color>, glows: List<Color>) {
  val bulb = Size(BulbWidth.toPx(), BulbHeight.toPx())
  for (i in 0 until BULB_COUNT) {
    val t = (FIRST_BULB_CENTER + i * BULB_STEP) / DESIGN_WIDTH
    val x = size.width * t
    val y = WireTop.toPx() + WireSag.toPx() * wireDrop(t) - BulbHang.toPx()
    val center = Offset(x, y + bulb.height / 2)
    val glow = glows[i % glows.size].copy(alpha = BULB_GLOW_ALPHA)
    drawCircle(
        Brush.radialGradient(
            listOf(glow, glow.copy(alpha = 0f)),
            center = center,
            radius = BulbGlowRadius.toPx(),
        ),
        radius = BulbGlowRadius.toPx(),
        center = center,
    )
    drawOval(colors[i % colors.size], topLeft = Offset(x - bulb.width / 2, y), size = bulb)
  }
}
