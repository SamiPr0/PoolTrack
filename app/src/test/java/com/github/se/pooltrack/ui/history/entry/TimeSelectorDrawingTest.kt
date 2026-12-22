package com.github.se.pooltrack.ui.history.entry

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TimePickerSelectionMode
import androidx.compose.material3.TimePickerState
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

private const val WIDTH = 300
private const val HEIGHT = 100

/** A row inside the thick underline only, and one inside both. */
private const val THICK_ROW = 77
private const val BASE_ROW = 79

/** A column under each selector of a centred 24 hour picker of [WIDTH]. */
private const val HOUR_COLUMN = 90
private const val MINUTE_COLUMN = 210

@OptIn(ExperimentalMaterial3Api::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class TimeSelectorDrawingTest {

  private val state = TimePickerState(initialHour = 9, initialMinute = 30, is24Hour = true)

  private fun draw() =
      ImageBitmap(WIDTH, HEIGHT).also { bitmap ->
        CanvasDrawScope().draw(
            Density(1f),
            LayoutDirection.Ltr,
            Canvas(bitmap),
            Size(WIDTH.toFloat(), HEIGHT.toFloat()),
        ) {
          drawTimeSelectorUnderlines(state, Color.Red, Color.Blue)
        }
      }

  @Test
  fun theHourIsUnderlinedThicker_whileItIsBeingSet() {
    val pixels = draw().toPixelMap()

    assertEquals(Color.Red, pixels[HOUR_COLUMN, THICK_ROW])
    assertEquals(Color.Red, pixels[HOUR_COLUMN, BASE_ROW])
    assertEquals(Color.Transparent, pixels[MINUTE_COLUMN, THICK_ROW])
    assertEquals(Color.Blue, pixels[MINUTE_COLUMN, BASE_ROW])
  }

  @Test
  fun theUnderlinesSwap_whileTheMinuteIsBeingSet() {
    state.selection = TimePickerSelectionMode.Minute

    val pixels = draw().toPixelMap()

    assertEquals(Color.Blue, pixels[HOUR_COLUMN, BASE_ROW])
    assertEquals(Color.Red, pixels[MINUTE_COLUMN, THICK_ROW])
  }
}
