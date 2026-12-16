package com.github.se.pooltrack.ui.poolstay

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.theme.poolColors

/** The width of the [RubberDuck] (the `Easter egg / Duck` drawing of the Figma file). */
val DuckWidth: Dp = 33.dp

/** The height of the [RubberDuck]. */
val DuckHeight: Dp = 22.dp

/**
 * The drawing's own coordinate space, in the units of the Figma vector. The shapes below are that
 * vector's five ellipses as `(centre x, centre y, radius x, radius y)`; keep them as drawn.
 */
private const val DuckViewWidth = 33f
private const val DuckViewHeight = 22f

/**
 * The hidden rubber duck of the design: a gold body, tail and head, a cranberry beak and a light
 * eye, drawn from the five shapes of the Figma vector.
 */
@Composable
fun RubberDuck(modifier: Modifier = Modifier) {
  val gold = MaterialTheme.poolColors.highlight
  val beak = MaterialTheme.poolColors.accentRed
  val eye = MaterialTheme.colorScheme.background
  Canvas(modifier = modifier.size(DuckWidth, DuckHeight).testTag(PoolStayScreenTestTags.DUCK)) {
    drawDuck(gold, beak, eye)
  }
}

private fun DrawScope.drawDuck(gold: Color, beak: Color, eye: Color) {
  val sx = size.width / DuckViewWidth
  val sy = size.height / DuckViewHeight
  fun oval(color: Color, cx: Float, cy: Float, rx: Float, ry: Float) =
      drawOval(
          color,
          Offset((cx - rx) * sx, (cy - ry) * sy),
          Size(2 * rx * sx, 2 * ry * sy),
      )
  oval(gold, 15f, 15f, 12f, 7f) // body
  oval(gold, 4f, 11f, 4f, 4f) // tail
  oval(gold, 23f, 6f, 6f, 6f) // head
  oval(beak, 29.5f, 7f, 3.5f, 2f)
  oval(eye, 24.25f, 4.25f, 1.25f, 1.25f)
}
