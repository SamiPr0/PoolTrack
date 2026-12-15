package com.github.se.pooltrack.ui.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GiftIconTest {

  @Test
  fun giftIcon_isA24UnitGlyphWithAShape() {
    assertEquals(24f, GiftIcon.viewportWidth, 0f)
    assertEquals(24f, GiftIcon.viewportHeight, 0f)
    assertTrue(GiftIcon.root.size > 0)
  }
}
