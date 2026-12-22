package com.github.se.pooltrack.ui.navigation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.theme.HeadingFontFamily
import com.github.se.pooltrack.ui.theme.WaterDepth
import com.github.se.pooltrack.ui.theme.poolColors
import java.util.Locale

/** How far the Home screen's water goes down with each [WaterDepth]. */
private const val METRES_PER_DEPTH = 1.5f

/** Where the depth sign floats, from the top-left corner of the water. */
private val SignStart = 16.dp
private val SignTop = (-32).dp
private val SignCorner = 7.dp
private val SignEdge = 1.5.dp
private val SignHorizontalPadding = 10.dp
private val SignVerticalPadding = 4.dp

/** The width of the Figma frame the bubble positions are measured in, in dp. */
private const val FRAME_WIDTH = 360f

/** The bubbles as `(left, top, diameter)` in the water of the Figma frame, in dp. */
private val Bubbles =
    listOf(
        Triple(116f, 22f, 6f),
        Triple(126f, 8f, 5f),
        Triple(236f, 26f, 6f),
        Triple(246f, 10f, 5f),
    )
private val BubbleStroke = 1.5.dp

/** The fade from the page into the water (`Content fade`), and how dark it gets (`scrim/a85`). */
private val FadeHeight = 28.dp
private const val FADE_ALPHA = 0.85f

/** How visible the bubbles are at [depth] (`depth/bubbles` in Figma): none at the surface. */
internal fun bubbleAlpha(depth: WaterDepth): Float =
    when (depth) {
      WaterDepth.Surface -> 0f
      WaterDepth.Shallow -> 0.4f
      WaterDepth.Deep -> 0.7f
      WaterDepth.Abyss -> 1f
    }

/** What the depth sign says at [depth], e.g. "1.5 m". */
internal fun depthLabel(depth: WaterDepth): String =
    String.format(Locale.ROOT, "%.1f m", depth.ordinal * METRES_PER_DEPTH)

/** The pool tile sign (`Depth marker pill`) that floats just above the water. */
@Composable
internal fun DepthSign(depth: WaterDepth) {
  val pool = MaterialTheme.poolColors
  Surface(
      modifier = Modifier.offset(SignStart, SignTop).testTag(NavigationTestTags.DEPTH_SIGN),
      shape = RoundedCornerShape(SignCorner),
      color = pool.tileBg,
      contentColor = pool.tileText,
      border = BorderStroke(SignEdge, pool.tileEdge),
  ) {
    Text(
        text = depthLabel(depth),
        style =
            MaterialTheme.typography.labelMedium.copy(
                fontFamily = HeadingFontFamily,
                fontWeight = FontWeight.Bold,
            ),
        modifier =
            Modifier.padding(horizontal = SignHorizontalPadding, vertical = SignVerticalPadding),
    )
  }
}

/** The outlined bubbles in the water, spread over its width as in the Figma frame. */
internal fun DrawScope.drawBubbles(color: Color) {
  Bubbles.forEach { (left, top, diameter) ->
    val radius = diameter.dp.toPx() / 2
    drawCircle(
        color = color,
        radius = radius,
        center = Offset(size.width * left / FRAME_WIDTH + radius, top.dp.toPx() + radius),
        style = Stroke(BubbleStroke.toPx()),
    )
  }
}

/**
 * Darkens the content just above the bar. Drawn outside the bar's bounds, so the screens keep their
 * layout; it continues under the rounded corners.
 */
internal fun Modifier.contentFade(color: Color) = drawBehind {
  val fade = FadeHeight.toPx()
  drawRect(
      brush =
          Brush.verticalGradient(
              colors = listOf(color.copy(alpha = 0f), color.copy(alpha = FADE_ALPHA)),
              startY = -fade,
              endY = 0f,
          ),
      topLeft = Offset(0f, -fade),
      size = Size(size.width, fade * 2),
  )
}
