package com.github.se.pooltrack.ui.poolstay

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.model.swim.CANCEL_WINDOW
import java.time.Duration

/** The diameter of the [CountdownRing]. */
val CountdownRingSize: Dp = 200.dp

private val RingStroke = 10.dp

/** Where the duck sits on the ring, from the ring's top-left corner (the Figma frame). */
private val DuckOffset = DpOffset(112.dp, (-18).dp)

/** How much of the cancel window is left, from 1 (just entered) to 0, clamped to that range. */
fun cancelProgress(remaining: Duration, window: Duration = CANCEL_WINDOW): Float =
    (remaining.toMillis().toFloat() / window.toMillis()).coerceIn(0f, 1f)

/**
 * The "In the pool" countdown of the v2 design: a primary arc on an outline track, both 10 dp thick
 * and starting at the top, that shrinks clockwise as the cancel window runs out. The time left is
 * inside it and the [RubberDuck] rides the top.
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
      drawArc(track, 0f, 360f, false, Offset(inset, inset), arcSize, style = stroke)
      drawArc(arc, -90f, 360f * progress, false, Offset(inset, inset), arcSize, style = stroke)
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Text(
          text = formatCountdown(remaining),
          style = MaterialTheme.typography.displayMedium,
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.testTag(PoolStayScreenTestTags.COUNTDOWN),
      )
      Text(
          text = "to cancel",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    RubberDuck(modifier = Modifier.align(Alignment.TopStart).offset(DuckOffset.x, DuckOffset.y))
  }
}
