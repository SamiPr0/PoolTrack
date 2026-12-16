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
private val TileInset = 1.dp
private val TileCorner = 6.dp
private const val TILE_ALPHA = 0.14f
private const val LANE_ALPHA = 0.85f
private val LaneSegment = 16.dp
private val LaneThickness = 6.dp
private val LaneTop = 13.dp
private val BorderWidth = 1.dp

/** Position and width of the text column. */
private val TextStart = 23.dp
private val TextTop = 57.dp
private val TextWidth = 188.dp
private val TextGap = 6.dp
private val ButtonTopGap = 6.dp
private val ButtonStartPadding = 14.dp
private val ButtonEndPadding = 18.dp
private val ButtonVerticalPadding = 9.dp
private val ButtonIconSize = 16.dp

/** Position and size of the tree. */
private val TreeStart = 211.dp
private val TreeTop = 47.dp
private val TreeWidth = 108.dp
private val TreeHeight = 124.dp
private val TrunkHalfWidth = 4.dp
private val StarRadius = 7.dp

/** The vignette: alpha of the dark colour at the centre, halfway and at the edge, and its reach. */
private const val VIGNETTE_CENTER_ALPHA = 0f
private const val VIGNETTE_MID_ALPHA = 0.15f
private const val VIGNETTE_EDGE_ALPHA = 0.85f
private const val VIGNETTE_MID_STOP = 0.6f
private const val VIGNETTE_RADIUS = 0.75f

/** Tree proportions, as fractions of its box: tier tops, tier height, widths and the trunk. */
private const val TREE_AXIS = 0.45f
private const val TIER_FIRST_TOP = 0.12f
private const val TIER_TOP_STEP = 0.2f
private const val TIER_HEIGHT = 0.34f
private const val TIER_HALF_WIDTH_SHARE = 0.5f
private const val TIER_OVERHANG = 0.1f
private const val TIER_WIDE = 0.55f
private const val TIER_MIDDLE = 0.42f
private const val TIER_NARROW = 0.3f
private const val TRUNK_TOP = 0.84f
private const val TRUNK_HEIGHT = 0.14f
private const val STAR_Y = 0.08f
private const val GIFT_TOP = 0.74f
private const val GIFT_HEIGHT = 0.2f
private const val GIFT_START = 0.72f
private const val GIFT_WIDTH = 0.24f
private const val RIBBON_START = 0.82f
private const val RIBBON_WIDTH = 0.04f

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
      border = BorderStroke(BorderWidth, scheme.outlineVariant),
  ) {
    Box {
      Canvas(modifier = Modifier.fillMaxWidth().height(FooterHeight)) {
        drawFloor(pool.lane, scheme.background)
        drawLane(pool.accentRed, pool.laneWhite)
      }
      Column(
          modifier = Modifier.padding(start = TextStart, top = TextTop).width(TextWidth),
          verticalArrangement = Arrangement.spacedBy(TextGap),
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
                Modifier.padding(top = ButtonTopGap)
                    .clip(PillShape)
                    .background(scheme.surfaceContainerHigh)
                    .border(BorderStroke(BorderWidth, scheme.outlineVariant), PillShape)
                    .clickable(onClick = onSwimBackUp)
                    .padding(
                        start = ButtonStartPadding,
                        end = ButtonEndPadding,
                        top = ButtonVerticalPadding,
                        bottom = ButtonVerticalPadding,
                    ),
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
              Icons.Filled.KeyboardArrowUp,
              contentDescription = null,
              tint = MaterialTheme.poolColors.highlightStrong,
              modifier = Modifier.size(ButtonIconSize),
          )
          Text(
              text = "Swim back up",
              style = MaterialTheme.typography.labelLarge,
              color = scheme.onSurface,
          )
        }
      }
      Canvas(
          modifier = Modifier.padding(start = TreeStart, top = TreeTop).size(TreeWidth, TreeHeight)
      ) {
        drawTree(pool.highlight, pool.accentRed)
      }
    }
  }
}

/** The grid of floor tiles with a dark vignette over it. */
private fun DrawScope.drawFloor(water: Color, dark: Color) {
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
      androidx.compose.ui.graphics.Brush.radialGradient(
          0f to dark.copy(alpha = VIGNETTE_CENTER_ALPHA),
          VIGNETTE_MID_STOP to dark.copy(alpha = VIGNETTE_MID_ALPHA),
          1f to dark.copy(alpha = VIGNETTE_EDGE_ALPHA),
          center = center,
          radius = size.width * VIGNETTE_RADIUS,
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
  val h = size.height
  val tiers = listOf(Pine700 to TIER_WIDE, Pine600 to TIER_MIDDLE, Pine500 to TIER_NARROW)
  val axis = w * TREE_AXIS
  tiers.forEachIndexed { i, (color, share) ->
    val top = h * (TIER_FIRST_TOP + i * TIER_TOP_STEP)
    val bottom = top + h * TIER_HEIGHT
    val reach = w * share * TIER_HALF_WIDTH_SHARE + w * TIER_OVERHANG
    drawPath(
        Path().apply {
          moveTo(axis, top)
          lineTo(axis + reach, bottom)
          lineTo(axis - reach, bottom)
          close()
        },
        color,
    )
  }
  drawRect(
      Pine700,
      Offset(axis - TrunkHalfWidth.toPx(), h * TRUNK_TOP),
      Size(TrunkHalfWidth.toPx() * 2, h * TRUNK_HEIGHT),
  )
  drawCircle(gold, StarRadius.toPx(), Offset(axis, h * STAR_Y))
  drawRect(red, Offset(w * GIFT_START, h * GIFT_TOP), Size(w * GIFT_WIDTH, h * GIFT_HEIGHT))
  drawRect(gold, Offset(w * RIBBON_START, h * GIFT_TOP), Size(w * RIBBON_WIDTH, h * GIFT_HEIGHT))
}
