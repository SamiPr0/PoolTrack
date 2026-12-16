package com.github.se.pooltrack.ui.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ErrorIconTest {

  @Test
  fun errorIcon_isA24UnitGlyphWithAShape() {
    assertEquals(24f, ErrorIcon.viewportWidth, 0f)
    assertEquals(24f, ErrorIcon.viewportHeight, 0f)
    assertTrue(ErrorIcon.root.size > 0)
  }
}
