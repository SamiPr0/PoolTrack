// Co-authored-by: Claude Sonnet 5.6 <noreply@anthropic.com>
package com.github.se.pooltrack.ui.home.stats

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.toRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.format.formatKm
import com.github.se.pooltrack.ui.theme.poolColors
import com.github.se.pooltrack.ui.theme.spacing
import java.util.Locale

private val LaneHeight = 44.dp
private val RopeThickness = 3.dp
private val RopeSegment = 16.dp
private val TileWidth = 72.dp
private const val ROPE_ALPHA = 0.85f
private const val TILE_LINE_ALPHA = 0.12f
private const val BACKGROUND_ALPHA = 0.65f
private val LineWidth = 1.dp
/** How far behind the filled end of the lane the swimmer's box starts, and its height. */
private val SwimmerReach = 53.dp
private val SwimmerHeight = 30.dp
private val SwimmerSplashes =
    listOf(
        SwimmerPart(x = 2, y = 8, width = 6, height = 6, alpha = 0.55f),
        SwimmerPart(x = -6, y = 13, width = 5, height = 5, alpha = 0.47f),
        SwimmerPart(x = -12, y = 6, width = 4, height = 4, alpha = 0.39f),
        SwimmerPart(x = -4, y = 19, width = 4, height = 4, alpha = 0.31f),
    )
/** The two legs, the arm pulling back and the arm reaching forward, tilted around their corner. */
private val SwimmerLimbs =
    listOf(
        SwimmerPart(x = 6, y = 10, width = 14, height = 4, alpha = 0.8f, degrees = -10f),
        SwimmerPart(x = 6, y = 16, width = 14, height = 4, alpha = 0.8f, degrees = 10f),
        SwimmerPart(x = 22, y = 20, width = 16, height = 4, alpha = 0.85f, degrees = -18f),
        SwimmerPart(x = 44, y = 6, width = 20, height = 4, alpha = 0.95f, degrees = 12f),
    )
private val SwimmerTorso = SwimmerPart(x = 18, y = 9, width = 28, height = 12, alpha = 0.95f)
private val SwimmerCap = SwimmerPart(x = 42, y = 8, width = 13, height = 13)
private val SwimmerPompom = SwimmerPart(x = 41, y = 12, width = 4, height = 4)
private const val PROGRESS_ALPHA = 0.95f
private const val BORDER_ALPHA = 0.45f

/** "Best month 10 km": [km] without decimals when it is whole, else with one. */
fun bestMonthLabel(km: Double, locale: Locale = Locale.getDefault()): String {
  val shown = if (km % 1.0 == 0.0) String.format(locale, "%.0f", km) else formatKm(km, locale)
  return "Best month $shown km"
}

/**
 * A swimming lane filled up to [fraction] (0 to 1) with a swimmer at the end (`Lane progress` of
 * the Figma file), and [startLabel] and [endLabel] under it.
 */
@Composable
fun LaneProgress(
    fraction: Float,
    startLabel: String,
    endLabel: String,
    modifier: Modifier = Modifier,
) {
  val pool = MaterialTheme.poolColors
  val scheme = MaterialTheme.colorScheme
  val clamped = fraction.coerceIn(0f, 1f)
  Column(
      modifier = modifier.fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm),
  ) {
    Canvas(modifier = Modifier.fillMaxWidth().height(LaneHeight)) {
      drawLane(
          progress = size.width * clamped,
          water = pool.lane,
          background = scheme.background,
          ink = scheme.onSurface,
          red = pool.accentRed,
          white = pool.laneWhite,
          outline = pool.laneBright,
      )
    }
    FlowRow(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
      Text(
          text = startLabel,
          style = MaterialTheme.typography.labelMedium,
          color = scheme.onSurfaceVariant,
      )
      Text(
          text = endLabel,
          style = MaterialTheme.typography.labelMedium,
          color = scheme.onSurfaceVariant,
      )
    }
  }
}

/**
 * The lane itself, cut to its pill shape: nothing of it (ropes, tile lines, swimmer) shows outside.
 */
internal fun DrawScope.drawLane(
    progress: Float,
    water: Color,
    background: Color,
    ink: Color,
    red: Color,
    white: Color,
    outline: Color,
) {
  val radius = CornerRadius(size.height / 2)
  val pill = Path().apply { addRoundRect(RoundRect(size.toRect(), radius)) }
  clipPath(pill) {
    drawRect(background.copy(alpha = BACKGROUND_ALPHA))
    if (progress > 0f) {
      drawRoundRect(
          water.copy(alpha = PROGRESS_ALPHA),
          size = Size(progress, size.height),
          cornerRadius = radius,
      )
    }
    var x = TileWidth.toPx()
    while (x < size.width) {
      drawRect(
          ink.copy(alpha = TILE_LINE_ALPHA),
          topLeft = Offset(x, 0f),
          size = Size(LineWidth.toPx(), size.height),
      )
      x += TileWidth.toPx()
    }
    drawRopes(red, white)
    drawSwimmer(progress, ink, red)
  }
  // Inside the pill, as in Figma: a stroke is centred on its path.
  val inset = LineWidth.toPx() / 2
  drawRoundRect(
      outline.copy(alpha = BORDER_ALPHA),
      topLeft = Offset(inset, inset),
      size = Size(size.width - 2 * inset, size.height - 2 * inset),
      cornerRadius = CornerRadius(radius.x - inset),
      style = Stroke(LineWidth.toPx()),
  )
}

/** The red and white rope along the top and the bottom of the lane. */
private fun DrawScope.drawRopes(red: Color, white: Color) {
  val segment = RopeSegment.toPx()
  val thickness = RopeThickness.toPx()
  var index = 0
  var x = 0f
  while (x < size.width) {
    val color = (if (index % 2 == 0) red else white).copy(alpha = ROPE_ALPHA)
    val width = minOf(segment, size.width - x)
    drawRect(color, Offset(x, 0f), Size(width, thickness))
    drawRect(color, Offset(x, size.height - thickness), Size(width, thickness))
    x += segment
    index++
  }
}

/**
 * The swimmer of the lane, drawn in its own 70x30 box whose head sits at [headX]: splashes behind,
 * the legs, the torso, both arms and a red cap with its pompom.
 */
private fun DrawScope.drawSwimmer(headX: Float, body: Color, cap: Color) {
  val left = (headX - SwimmerReach.toPx()).coerceAtLeast(0f)
  val top = (size.height - SwimmerHeight.toPx()) / 2
  translate(left, top) {
    SwimmerSplashes.forEach { oval(body, it) }
    SwimmerLimbs.forEach { limb ->
      val corner = Offset(limb.x.dp.toPx(), limb.y.dp.toPx())
      rotate(limb.degrees, pivot = corner) {
        drawRoundRect(
            body.copy(alpha = limb.alpha),
            topLeft = corner,
            size = Size(limb.width.dp.toPx(), limb.height.dp.toPx()),
            cornerRadius = CornerRadius(limb.height.dp.toPx() / 2),
        )
      }
    }
    oval(body, SwimmerTorso)
    oval(cap, SwimmerCap)
    oval(body, SwimmerPompom)
  }
}

/** A part of the swimmer: its box in dp, how opaque it is and its clockwise tilt. */
private class SwimmerPart(
    val x: Int,
    val y: Int,
    val width: Int,
    val height: Int,
    val alpha: Float = 1f,
    val degrees: Float = 0f,
)

private fun DrawScope.oval(color: Color, part: SwimmerPart) {
  drawOval(
      color.copy(alpha = part.alpha),
      topLeft = Offset(part.x.dp.toPx(), part.y.dp.toPx()),
      size = Size(part.width.dp.toPx(), part.height.dp.toPx()),
  )
}
