package com.github.se.pooltrack.ui.theme

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PoolDimensTest {

  @Test
  fun spacing_growsStepByStep() {
    val s = Spacing()
    val steps =
        listOf(
            s.none,
            s.xxs,
            s.xs,
            s.s6,
            s.sm,
            s.s10,
            s.md,
            s.s14,
            s.lg,
            s.s20,
            s.xl,
            s.xxl,
            s.xxxl,
        )

    assertEquals(steps.sortedBy { it.value }, steps)
    assertEquals(steps.size, steps.distinct().size)
  }

  @Test
  fun dimens_fitTogether() {
    assertTrue(PoolDimens.BorderStrong > PoolDimens.BorderHairline)
    assertTrue(PoolDimens.IconInButton < PoolDimens.IconButton)
    assertTrue(PoolDimens.IconButton < PoolDimens.TopBarHeight)
    assertTrue(PoolDimens.Halo > Elevation.Card)
  }
}
