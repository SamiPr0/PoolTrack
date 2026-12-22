package com.github.se.pooltrack.ui.history.entry

import androidx.compose.ui.unit.Density
import org.junit.Assert.assertEquals
import org.junit.Test

class TimeSelectorUnderlinesTest {

  private val density = Density(1f)

  @Test
  fun a24HourPicker_centresTheTwoSelectors() {
    assertEquals(listOf(42f, 162f), density.timeSelectorUnderlines(true, width = 300f))
  }

  @Test
  fun a12HourPicker_shiftsThemForTheAmPmToggle() {
    assertEquals(listOf(10f, 130f), density.timeSelectorUnderlines(false, width = 300f))
  }
}
