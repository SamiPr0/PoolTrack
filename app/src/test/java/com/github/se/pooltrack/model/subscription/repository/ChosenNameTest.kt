package com.github.se.pooltrack.model.subscription.repository

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ChosenNameTest {

  @Test
  fun keepsTheTypedName_trimmedAndCut() {
    assertEquals("Summer pass", chosenName("  Summer pass "))
    assertEquals(
        MAX_DISPLAY_NAME_LENGTH,
        chosenName("a".repeat(MAX_DISPLAY_NAME_LENGTH + 1))?.length,
    )
  }

  @Test
  fun isNull_whenNothingWasTyped() {
    assertNull(chosenName(null))
    assertNull(chosenName("   "))
  }
}
