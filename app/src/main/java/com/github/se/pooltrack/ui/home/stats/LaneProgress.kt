package com.github.se.pooltrack.ui.home.stats

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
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
private val SwimmerBodyWidth = 26.dp
private val SwimmerBodyHeight = 8.dp
private val SwimmerCapRadius = 5.dp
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
      val radius = CornerRadius(size.height / 2)
      drawRoundRect(scheme.background.copy(alpha = BACKGROUND_ALPHA), cornerRadius = radius)
      val progress = size.width * clamped
      if (progress > 0f) {
        drawRoundRect(
            pool.lane.copy(alpha = PROGRESS_ALPHA),
            size = Size(progress, size.height),
            cornerRadius = radius,
        )
      }
      var x = TileWidth.toPx()
      while (x < size.width) {
        drawRect(
            scheme.onSurface.copy(alpha = TILE_LINE_ALPHA),
            topLeft = Offset(x, 0f),
            size = Size(LineWidth.toPx(), size.height),
        )
        x += TileWidth.toPx()
      }
      drawRopes(pool.accentRed, pool.laneWhite)
      drawSwimmer(progress, pool.accentRed, pool.laneWhite)
      drawRoundRect(
          pool.laneBright.copy(alpha = BORDER_ALPHA),
          cornerRadius = radius,
          style = Stroke(LineWidth.toPx()),
      )
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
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

/** A small swimmer (a cap and a body) whose head is at [headX]. */
private fun DrawScope.drawSwimmer(headX: Float, cap: Color, body: Color) {
  val bodyWidth = SwimmerBodyWidth.toPx()
  val bodyHeight = SwimmerBodyHeight.toPx()
  val centerY = size.height / 2
  val left = (headX - bodyWidth).coerceAtLeast(0f)
  drawRoundRect(
      body,
      topLeft = Offset(left, centerY - bodyHeight / 2),
      size = Size(bodyWidth, bodyHeight),
      cornerRadius = CornerRadius(bodyHeight / 2),
  )
  drawCircle(cap, radius = SwimmerCapRadius.toPx(), center = Offset(left + bodyWidth, centerY))
}
