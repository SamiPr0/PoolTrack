package com.github.se.pooltrack.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.components.PROGRESS_END
import com.github.se.pooltrack.ui.components.PoolCard
import com.github.se.pooltrack.ui.components.poolHairlineBorder
import com.github.se.pooltrack.ui.theme.PillShape
import com.github.se.pooltrack.ui.theme.poolColors
import com.github.se.pooltrack.ui.theme.spacing
import java.time.Clock
import java.time.LocalDate

private val FooterHeight = 204.dp
private val TileSize = 34.dp
private val TileStep = 37.dp
private val TileInset = 1.dp
private val TileCorner = 6.dp
private const val TILE_ALPHA = 0.1f
private const val LANE_ALPHA = 0.9f
private val LaneSegment = 16.dp
private val LaneThickness = 6.dp
private val LaneTop = 13.dp

/** Position and width of the text column. */
private val TextStart = 23.dp
private val TextTop = 57.dp
private val TextWidth = 188.dp
private val TextBottom = 10.dp
private val ButtonEndPadding = 18.dp
private val ButtonVerticalPadding = 9.dp
private val ArrowWidth = 10.dp
private val ArrowHeight = 12.dp
private val ArrowStroke = 2.dp

/** Where the [SunkenTree] sits in the footer. */
private val TreeStart = 211.dp
private val TreeTop = 47.dp

/** The vignette: alpha of the dark colour at the centre, halfway and at the edge, and its reach. */
private const val VIGNETTE_CENTER_ALPHA = 0f
private const val VIGNETTE_MID_ALPHA = 0.15f
private const val VIGNETTE_EDGE_ALPHA = 0.85f
private const val VIGNETTE_MID_STOP = 0.6f
private const val VIGNETTE_RADIUS = 0.75f

/**
 * The end of Home (`Deep end footer` of the Figma file): a dark pool floor with a lane line, a
 * joke, a [SunkenTree] and a button, [onSwimBackUp], that takes the user back to the top. At
 * Christmas (see [isChristmas], by [clock]) the tree's gift opens and its message replaces the
 * joke, until the footer leaves the screen. It grows when large text needs the room.
 */
@Composable
fun DeepEndFooter(
    onSwimBackUp: () -> Unit,
    modifier: Modifier = Modifier,
    clock: Clock = Clock.systemDefaultZone(),
    initiallyOpen: Boolean = false,
) {
  val christmas = isChristmas(LocalDate.now(clock))
  val gift = rememberGiftState(initiallyOpen)
  val showMessage by remember { derivedStateOf { gift.openness >= MESSAGE_AT } }
  val scheme = MaterialTheme.colorScheme
  val pool = MaterialTheme.poolColors
  PoolCard(modifier.heightIn(min = FooterHeight), scheme.surfaceContainerLow) {
    Box {
      Canvas(modifier = Modifier.matchParentSize()) {
        drawFloor(pool.lane, scheme.background)
        drawLane(pool.accentRed, pool.laneWhite)
      }
      Column(
          modifier =
              Modifier.padding(start = TextStart, top = TextTop, bottom = TextBottom)
                  .width(TextWidth),
          verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.s6),
      ) {
        Column(
            modifier =
                Modifier.semantics(mergeDescendants = true) {
                      if (showMessage) liveRegion = LiveRegionMode.Polite
                    }
                    .graphicsLayer {
                      if (showMessage) {
                        alpha = (gift.openness - MESSAGE_AT) / (PROGRESS_END - MESSAGE_AT)
                      }
                    },
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.s6),
        ) {
          Text(
              text = if (showMessage) "Merry swim!" else "The deep end",
              style = MaterialTheme.typography.headlineSmall,
              color = scheme.onSurface,
          )
          Text(
              text =
                  if (showMessage) "May your water be warm and your lane be free."
                  else "Even the duck went home.",
              style = MaterialTheme.typography.bodyMedium,
              fontStyle = FontStyle.Italic,
              color = scheme.onSurfaceVariant,
          )
        }
        Row(
            modifier =
                Modifier.padding(top = MaterialTheme.spacing.s6)
                    .clip(PillShape)
                    .background(scheme.surfaceContainerHigh)
                    .border(poolHairlineBorder(), PillShape)
                    .clickable(onClick = onSwimBackUp)
                    .padding(
                        start = MaterialTheme.spacing.s14,
                        end = ButtonEndPadding,
                        top = ButtonVerticalPadding,
                        bottom = ButtonVerticalPadding,
                    ),
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
          UpArrow(MaterialTheme.poolColors.highlight)
          Text(
              text = "Swim back up",
              style = MaterialTheme.typography.labelLarge,
              color = scheme.onSurface,
          )
        }
      }
      SunkenTree(
          modifier = Modifier.padding(start = TreeStart, top = TreeTop),
          christmas = christmas,
          gift = gift,
      )
    }
  }
}

/** The up arrow of the "Swim back up" button: a shaft and a head, drawn as in Figma. */
@Composable
private fun UpArrow(color: Color) {
  Canvas(modifier = Modifier.size(ArrowWidth, ArrowHeight)) {
    val stroke = ArrowStroke.toPx()
    val tip = Offset(size.width / 2, stroke / 2)
    drawLine(color, Offset(size.width / 2, size.height), tip, stroke, StrokeCap.Round)
    drawLine(color, Offset(stroke / 2, size.width / 2), tip, stroke, StrokeCap.Round)
    drawLine(color, Offset(size.width - stroke / 2, size.width / 2), tip, stroke, StrokeCap.Round)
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
