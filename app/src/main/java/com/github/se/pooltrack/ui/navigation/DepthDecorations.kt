package com.github.se.pooltrack.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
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

/** The width of the Figma frame the bubble positions are measured in. */
private val FrameWidth = 360.dp

/** One bubble of the Figma frame: where its box is in the water, and how wide. */
private class BubbleSpec(val left: Dp, val top: Dp, val diameter: Dp)

private val Bubbles =
    listOf(
        BubbleSpec(left = 116.dp, top = 22.dp, diameter = 6.dp),
        BubbleSpec(left = 126.dp, top = 8.dp, diameter = 5.dp),
        BubbleSpec(left = 236.dp, top = 26.dp, diameter = 6.dp),
        BubbleSpec(left = 246.dp, top = 10.dp, diameter = 5.dp),
    )
private val BubbleStroke = 1.5.dp

/** The fade from the page into the water (`Content fade`), and how dark it gets (`scrim/a85`). */
private val FadeHeight = 28.dp
private const val FADE_ALPHA = 0.85f

private const val NO_BUBBLES = 0f
private const val SHALLOW_BUBBLE_ALPHA = 0.4f
private const val DEEP_BUBBLE_ALPHA = 0.7f
private const val ABYSS_BUBBLE_ALPHA = 1f

/** How visible the bubbles are at [depth] (`depth/bubbles` in Figma): none at the surface. */
internal fun bubbleAlpha(depth: WaterDepth): Float =
    when (depth) {
      WaterDepth.Surface -> NO_BUBBLES
      WaterDepth.Shallow -> SHALLOW_BUBBLE_ALPHA
      WaterDepth.Deep -> DEEP_BUBBLE_ALPHA
      WaterDepth.Abyss -> ABYSS_BUBBLE_ALPHA
    }

/** What the depth sign says at [depth], e.g. "1.5 m". */
internal fun depthLabel(depth: WaterDepth): String =
    String.format(Locale.ROOT, "%.1f m", depth.ordinal * METRES_PER_DEPTH)

/**
 * The pool tile sign (`Depth marker pill`) that floats just above the water. It is decoration:
 * screen readers skip it, and it takes no touches from the content under it.
 */
@Composable
internal fun DepthSign(depth: WaterDepth) {
  val pool = MaterialTheme.poolColors
  val shape = RoundedCornerShape(SignCorner)
  Box(
      modifier =
          Modifier.offset(SignStart, SignTop)
              .testTag(NavigationTestTags.DEPTH_SIGN)
              .clearAndSetSemantics { hideFromAccessibility() }
              .background(pool.tileBg, shape)
              .border(SignEdge, pool.tileEdge, shape)
              .padding(horizontal = SignHorizontalPadding, vertical = SignVerticalPadding),
  ) {
    Text(
        text = depthLabel(depth),
        color = pool.tileText,
        style =
            MaterialTheme.typography.labelMedium.copy(
                fontFamily = HeadingFontFamily,
                fontWeight = FontWeight.Bold,
            ),
    )
  }
}

/** The outlined bubbles in the water, spread over its width as in the Figma frame. */
internal fun DrawScope.drawBubbles(color: Color) {
  Bubbles.forEach { bubble ->
    val radius = bubble.diameter.toPx() / 2
    drawCircle(
        color = color,
        radius = radius,
        center =
            Offset(
                size.width * (bubble.left / FrameWidth) + radius,
                bubble.top.toPx() + radius,
            ),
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
