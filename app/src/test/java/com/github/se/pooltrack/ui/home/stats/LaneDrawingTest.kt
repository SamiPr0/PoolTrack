package com.github.se.pooltrack.ui.home.stats

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/** The size of the lane of the Figma frame, at one pixel per dp. */
private const val WIDTH = 286
private const val HEIGHT = 44

/** A column away from the rounded ends, the tile lines and the swimmer of an empty lane. */
private const val OPEN_WATER_COLUMN = 120

/** Just left of the pill's outline, where the first rope segment would be if nothing cut it. */
private const val OUTSIDE_COLUMN = 2
private const val ROPE_ROW = 1
private const val MIDDLE_ROW = 22

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class LaneDrawingTest {

  private fun draw(progress: Float): PixelMap =
      ImageBitmap(WIDTH, HEIGHT)
          .also { bitmap ->
            CanvasDrawScope().draw(
                Density(1f),
                LayoutDirection.Ltr,
                Canvas(bitmap),
                Size(WIDTH.toFloat(), HEIGHT.toFloat()),
            ) {
              drawLane(
                  progress = progress,
                  water = Color.Blue,
                  background = Color.Black,
                  ink = Color.White,
                  red = Color.Red,
                  white = Color.Green,
                  outline = Color.Yellow,
              )
            }
          }
          .toPixelMap()

  @Test
  fun nothingShowsOutsideThePill() {
    val pixels = draw(progress = 0f)

    assertEquals(0f, pixels[OUTSIDE_COLUMN, ROPE_ROW].alpha)
    assertEquals(0f, pixels[WIDTH - OUTSIDE_COLUMN, HEIGHT - ROPE_ROW - 1].alpha)
  }

  @Test
  fun theWaterFillsOnlyTheSwumPart() {
    val empty = draw(progress = 0f)[OPEN_WATER_COLUMN, MIDDLE_ROW]
    val swum = draw(progress = WIDTH.toFloat())[OPEN_WATER_COLUMN, MIDDLE_ROW]

    assertEquals(0f, empty.blue)
    assertEquals(true, swum.blue > empty.blue)
  }
}
