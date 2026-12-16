package com.github.se.pooltrack.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.theme.PillShape
import com.github.se.pooltrack.ui.theme.poolColors
import com.github.se.pooltrack.ui.theme.spacing

private val FooterHeight = 204.dp
private val TileSize = 34.dp
private val TileStep = 37.dp
private const val TILE_ALPHA = 0.14f
private const val LANE_ALPHA = 0.85f
private val LaneSegment = 16.dp
private val LaneThickness = 6.dp
private val LaneTop = 13.dp

// The tree's greens are the `pine/500`, `pine/600` and `pine/700` primitives of the Figma file.
private val Pine500 = Color(0xFF2E8B5E)
private val Pine600 = Color(0xFF1F6B4A)
private val Pine700 = Color(0xFF175038)

/**
 * The end of Home (`Deep end footer` of the Figma file): a dark pool floor with a lane line, a
 * joke, a Christmas tree and a button, [onSwimBackUp], that takes the user back to the top.
 */
@Composable
fun DeepEndFooter(onSwimBackUp: () -> Unit, modifier: Modifier = Modifier) {
  val scheme = MaterialTheme.colorScheme
  val pool = MaterialTheme.poolColors
  Surface(
      modifier = modifier.fillMaxWidth().height(FooterHeight),
      shape = MaterialTheme.shapes.large,
      color = scheme.surfaceContainerLow,
      border = BorderStroke(1.dp, scheme.outlineVariant),
  ) {
    Box {
      Canvas(modifier = Modifier.fillMaxWidth().height(FooterHeight)) {
        drawFloor(pool.lane, scheme.background)
        drawLane(pool.accentRed, pool.laneWhite)
      }
      Column(
          modifier = Modifier.padding(start = 23.dp, top = 57.dp).width(188.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Text(
            text = "The deep end",
            style = MaterialTheme.typography.headlineSmall,
            color = scheme.onSurface,
        )
        Text(
            text = "Even the duck went home.",
            style = MaterialTheme.typography.bodyMedium,
            fontStyle = FontStyle.Italic,
            color = scheme.onSurfaceVariant,
        )
        Row(
            modifier =
                Modifier.padding(top = 6.dp)
                    .clip(PillShape)
                    .background(scheme.surfaceContainerHigh)
                    .border(BorderStroke(1.dp, scheme.outlineVariant), PillShape)
                    .clickable(onClick = onSwimBackUp)
                    .padding(start = 14.dp, end = 18.dp, top = 9.dp, bottom = 9.dp),
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
              Icons.Filled.KeyboardArrowUp,
              contentDescription = null,
              tint = MaterialTheme.poolColors.highlightStrong,
              modifier = Modifier.size(16.dp),
          )
          Text(
              text = "Swim back up",
              style = MaterialTheme.typography.labelLarge,
              color = scheme.onSurface,
          )
        }
      }
      Canvas(modifier = Modifier.padding(start = 211.dp, top = 47.dp).size(108.dp, 124.dp)) {
        drawTree(pool.highlight, pool.accentRed)
      }
    }
  }
}

/** The grid of floor tiles with a dark vignette over it. */
private fun DrawScope.drawFloor(water: Color, dark: Color) {
  val step = TileStep.toPx()
  val tile = TileSize.toPx()
  var y = 1.dp.toPx()
  while (y < size.height) {
    var x = 1.dp.toPx()
    while (x < size.width) {
      drawRoundRect(
          water.copy(alpha = TILE_ALPHA),
          topLeft = Offset(x, y),
          size = Size(tile, tile),
          cornerRadius = CornerRadius(6.dp.toPx()),
      )
      x += step
    }
    y += step
  }
  drawRect(
      androidx.compose.ui.graphics.Brush.radialGradient(
          0f to dark.copy(alpha = 0f),
          0.6f to dark.copy(alpha = 0.15f),
          1f to dark.copy(alpha = 0.85f),
          center = center,
          radius = size.width * 0.75f,
      )
  )
}

/** The red and white lane line along the top. */
private fun DrawScope.drawLane(red: Color, white: Color) {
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

/** A small Christmas tree: three tiers, a trunk, a star and a gift. */
private fun DrawScope.drawTree(gold: Color, red: Color) {
  val w = size.width
  val tiers = listOf(Pine700 to 0.55f, Pine600 to 0.42f, Pine500 to 0.3f)
  tiers.forEachIndexed { i, (color, half) ->
    val top = size.height * (0.12f + i * 0.2f)
    val bottom = top + size.height * 0.34f
    val cx = w * 0.45f
    drawPath(
        Path().apply {
          moveTo(cx, top)
          lineTo(cx + w * half * 0.5f + w * 0.1f, bottom)
          lineTo(cx - w * half * 0.5f - w * 0.1f, bottom)
          close()
        },
        color,
    )
  }
  drawRect(
      Pine700,
      Offset(w * 0.45f - 4.dp.toPx(), size.height * 0.84f),
      Size(8.dp.toPx(), size.height * 0.14f),
  )
  drawCircle(gold, 7.dp.toPx(), Offset(w * 0.45f, size.height * 0.08f))
  drawRect(red, Offset(w * 0.72f, size.height * 0.74f), Size(w * 0.24f, size.height * 0.2f))
  drawRect(gold, Offset(w * 0.82f, size.height * 0.74f), Size(w * 0.04f, size.height * 0.2f))
}
