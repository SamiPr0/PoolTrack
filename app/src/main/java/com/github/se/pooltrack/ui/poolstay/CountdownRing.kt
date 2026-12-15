package com.github.se.pooltrack.ui.poolstay

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.model.swim.CANCEL_WINDOW
import com.github.se.pooltrack.ui.theme.poolColors
import java.time.Duration

/** The diameter of the [CountdownRing]. */
val CountdownRingSize: Dp = 200.dp

private val RingStroke = 12.dp

/** How much of the cancel window is left, from 1 (just entered) to 0, clamped to that range. */
fun cancelProgress(remaining: Duration, window: Duration = CANCEL_WINDOW): Float =
    (remaining.toMillis().toFloat() / window.toMillis()).coerceIn(0f, 1f)

/**
 * The "In the pool" countdown of the v2 design: a primary arc on an outline track that shrinks as
 * the cancel window runs out, the time left inside it and a rubber duck riding the top.
 */
@Composable
fun CountdownRing(remaining: Duration, modifier: Modifier = Modifier) {
  val track = MaterialTheme.colorScheme.outlineVariant
  val arc = MaterialTheme.colorScheme.primary
  val progress = cancelProgress(remaining)
  Box(modifier = modifier.size(CountdownRingSize), contentAlignment = Alignment.Center) {
    Canvas(modifier = Modifier.size(CountdownRingSize)) {
      val stroke = Stroke(width = RingStroke.toPx(), cap = StrokeCap.Round)
      val inset = RingStroke.toPx() / 2
      val arcSize = Size(size.width - 2 * inset, size.height - 2 * inset)
      drawArc(track, 0f, 360f, false, Offset(inset, inset), arcSize, style = stroke)
      drawArc(arc, -90f, 360f * progress, false, Offset(inset, inset), arcSize, style = stroke)
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Text(
          text = formatCountdown(remaining),
          style = MaterialTheme.typography.displaySmall,
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.testTag(PoolStayScreenTestTags.COUNTDOWN),
      )
      Text(
          text = "to cancel",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    RubberDuck(modifier = Modifier.align(Alignment.TopCenter))
  }
}

/** The small rubber duck of the design: a flat body, head and beak in the gold of the pool. */
@Composable
fun RubberDuck(modifier: Modifier = Modifier) {
  val body = MaterialTheme.poolColors.highlight
  val beak = MaterialTheme.poolColors.highlightStrong
  val eye = MaterialTheme.colorScheme.surface
  Canvas(modifier = modifier.size(DuckWidth, DuckHeight).testTag(PoolStayScreenTestTags.DUCK)) {
    drawDuck(body, beak, eye)
  }
}

private val DuckWidth = 30.dp
private val DuckHeight = 22.dp

private fun DrawScope.drawDuck(body: Color, beak: Color, eye: Color) {
  val w = size.width
  val h = size.height
  drawOval(body, Offset(0f, h * 0.4f), Size(w * 0.75f, h * 0.6f))
  drawCircle(body, radius = h * 0.3f, center = Offset(w * 0.68f, h * 0.3f))
  drawRoundRect(
      beak,
      Offset(w * 0.82f, h * 0.22f),
      Size(w * 0.18f, h * 0.16f),
      cornerRadius = CornerRadius(h * 0.08f),
  )
  drawCircle(eye, radius = h * 0.05f, center = Offset(w * 0.72f, h * 0.24f))
}
