package com.github.se.pooltrack.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.theme.poolColors

/** The width of the [RubberDuck] (the `Easter egg / Duck` drawing of the Figma file). */
val DuckWidth: Dp = 33.dp

/** The height of the [RubberDuck]. */
val DuckHeight: Dp = 22.dp

/**
 * The drawing's own coordinate space, in the units of the Figma vector. The shapes below are that
 * vector's five ellipses; keep them as drawn.
 */
private const val DuckViewWidth = 33f
private const val DuckViewHeight = 22f

/** An ellipse by its centre and radii. */
private data class Ellipse(val cx: Float, val cy: Float, val rx: Float, val ry: Float)

private val Body = Ellipse(cx = 15f, cy = 15f, rx = 12f, ry = 7f)
private val Tail = Ellipse(cx = 4f, cy = 11f, rx = 4f, ry = 4f)
private val Head = Ellipse(cx = 23f, cy = 6f, rx = 6f, ry = 6f)
private val Beak = Ellipse(cx = 29.5f, cy = 7f, rx = 3.5f, ry = 2f)
private val Eye = Ellipse(cx = 24.25f, cy = 4.25f, rx = 1.25f, ry = 1.25f)

/**
 * The hidden rubber duck of the design: a gold body, tail and head, a cranberry beak and a light
 * eye, drawn from the five shapes of the Figma vector. Decorative: it is not announced.
 */
@Composable
fun RubberDuck(modifier: Modifier = Modifier) {
  val gold = MaterialTheme.poolColors.highlight
  val beak = MaterialTheme.poolColors.accentRed
  val eye = MaterialTheme.colorScheme.background
  Canvas(modifier = modifier.size(DuckWidth, DuckHeight)) { drawDuck(gold, beak, eye) }
}

private fun DrawScope.drawDuck(gold: Color, beak: Color, eye: Color) {
  val sx = size.width / DuckViewWidth
  val sy = size.height / DuckViewHeight
  fun oval(color: Color, shape: Ellipse) =
      drawOval(
          color,
          Offset((shape.cx - shape.rx) * sx, (shape.cy - shape.ry) * sy),
          Size(2 * shape.rx * sx, 2 * shape.ry * sy),
      )
  oval(gold, Body)
  oval(gold, Tail)
  oval(gold, Head)
  oval(beak, Beak)
  oval(eye, Eye)
}
