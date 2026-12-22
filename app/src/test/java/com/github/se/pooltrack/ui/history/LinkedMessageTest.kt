package com.github.se.pooltrack.ui.history

import org.junit.Assert.assertEquals
import org.junit.Test

class LinkedMessageTest {

  @Test
  fun countsTheEntries_inSingularAndPlural() {
    assertEquals("1 entry linked", linkedMessage(1))
    assertEquals("3 entries linked", linkedMessage(3))
  }
}
