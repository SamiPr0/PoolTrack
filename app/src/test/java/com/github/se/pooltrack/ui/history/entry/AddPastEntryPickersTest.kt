package com.github.se.pooltrack.ui.history.entry

import com.github.se.pooltrack.ui.components.pickedDate
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class AddPastEntryPickersTest {

  private val fallback = LocalDate.of(2026, 11, 21)

  @Test
  fun pickedDate_isTheDayOfTheUtcMillis() {
    val nov16 = LocalDate.of(2026, 11, 16).toEpochDay() * 86_400_000L

    assertEquals(LocalDate.of(2026, 11, 16), pickedDate(nov16, fallback))
  }

  @Test
  fun pickedDate_keepsTheFallback_whenNothingIsSelected() {
    assertEquals(fallback, pickedDate(null, fallback))
  }
}
