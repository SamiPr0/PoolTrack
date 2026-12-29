// Co-authored-by: Claude Sonnet 5.6 <noreply@anthropic.com>
package com.github.se.pooltrack.ui.poolstay

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.model.swim.CANCEL_WINDOW
import com.github.se.pooltrack.ui.components.ShrinkToFitText
import java.time.Duration

/** The diameter of the [CountdownRing]. */
val CountdownRingSize: Dp = 200.dp

private val RingStroke = 10.dp
/** The countdown keeps this many stroke widths clear of the ring, counting both sides. */
private const val RING_CLEARANCE_STROKES = 4

/** Where the duck sits on the ring, from the ring's top-left corner (the Figma frame). */
private val DuckOffsetX = 112.dp
private val DuckOffsetY = (-18).dp

/** A full turn, in degrees. */
private const val FULL_CIRCLE_DEGREES = 360f

/** Where the arc starts: 12 o'clock (Canvas angles run clockwise from 3 o'clock). */
private const val ARC_START_DEGREES = -90f

/** How much of the cancel window is left, from 1 (just entered) to 0, clamped to that range. */
fun cancelProgress(remaining: Duration, window: Duration = CANCEL_WINDOW): Float =
    (remaining.toMillis().toFloat() / window.toMillis()).coerceIn(0f, 1f)

/**
 * The "In the pool" countdown of the v2 design: a primary arc on an outline track, both 10 dp thick
 * and starting at the top, that shrinks clockwise as the cancel window runs out. The time left is
 * inside it and the [SwimmingDuck] rides the top.
 */
@Composable
fun CountdownRing(remaining: Duration, modifier: Modifier = Modifier) {
  val track = MaterialTheme.colorScheme.outlineVariant
  val arc = MaterialTheme.colorScheme.primary
  val progress = cancelProgress(remaining)
  Box(modifier = modifier.size(CountdownRingSize), contentAlignment = Alignment.Center) {
    Canvas(modifier = Modifier.size(CountdownRingSize)) {
      val stroke = Stroke(width = RingStroke.toPx(), cap = StrokeCap.Butt)
      val inset = RingStroke.toPx() / 2
      val arcSize = Size(size.width - 2 * inset, size.height - 2 * inset)
      drawArc(track, 0f, FULL_CIRCLE_DEGREES, false, Offset(inset, inset), arcSize, style = stroke)
      drawArc(
          arc,
          ARC_START_DEGREES,
          FULL_CIRCLE_DEGREES * progress,
          false,
          Offset(inset, inset),
          arcSize,
          style = stroke,
      )
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      ShrinkToFitText(
          text = formatCountdown(remaining),
          style = MaterialTheme.typography.displayMedium,
          color = MaterialTheme.colorScheme.onSurface,
          modifier =
              Modifier.widthIn(max = CountdownRingSize - RingStroke * RING_CLEARANCE_STROKES)
                  .testTag(PoolStayScreenTestTags.COUNTDOWN),
      )
      Text(
          text = "to cancel",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    SwimmingDuck(
        modifier =
            Modifier.align(Alignment.TopStart)
                .offset(DuckOffsetX, DuckOffsetY)
                .testTag(PoolStayScreenTestTags.DUCK)
    )
  }
}
