// Co-authored-by: Claude Sonnet 5.6 <noreply@anthropic.com>

package com.github.se.pooltrack.ui.home

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp

private val TileSize = 34.dp
private val TileStep = 37.dp
private val TileInset = 1.dp
private val TileCorner = 6.dp
private const val TILE_ALPHA = 0.1f
private const val LANE_ALPHA = 0.9f
private val LaneSegment = 16.dp
private val LaneThickness = 6.dp
private val LaneTop = 14.dp

/** The vignette: alpha of the dark colour at the centre, halfway and at the edge, and its reach. */
private const val VIGNETTE_CENTER_ALPHA = 0f
private const val VIGNETTE_MID_ALPHA = 0.15f
private const val VIGNETTE_EDGE_ALPHA = 0.85f
private const val VIGNETTE_MID_STOP = 0.6f
private const val VIGNETTE_RADIUS = 0.75f

/** The grid of floor tiles with a dark vignette over it. */
internal fun DrawScope.drawFloor(water: Color, dark: Color) {
  val step = TileStep.toPx()
  val tile = TileSize.toPx()
  var y = TileInset.toPx()
  while (y < size.height) {
    var x = TileInset.toPx()
    while (x < size.width) {
      drawRoundRect(
          water.copy(alpha = TILE_ALPHA),
          topLeft = Offset(x, y),
          size = Size(tile, tile),
          cornerRadius = CornerRadius(TileCorner.toPx()),
      )
      x += step
    }
    y += step
  }
  drawRect(
      Brush.radialGradient(
          0f to dark.copy(alpha = VIGNETTE_CENTER_ALPHA),
          VIGNETTE_MID_STOP to dark.copy(alpha = VIGNETTE_MID_ALPHA),
          1f to dark.copy(alpha = VIGNETTE_EDGE_ALPHA),
          center = center,
          radius = size.width * VIGNETTE_RADIUS,
      )
  )
}

/** The red and white lane line along the top. */
internal fun DrawScope.drawLane(red: Color, white: Color) {
  val segment = LaneSegment.toPx()
  var index = 0
  var x = 0f
  while (x < size.width) {
    drawRect(
        (if (index % 2 == 0) red else white).copy(alpha = LANE_ALPHA),
        topLeft = Offset(x, LaneTop.toPx()),
        size = Size(segment, LaneThickness.toPx()),
    )
    x += segment
    index++
  }
}
