package com.github.se.pooltrack.ui.home

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.unit.Velocity
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

private const val THRESHOLD = 100f
private const val HALF_THRESHOLD = THRESHOLD / 2
private const val NO_TICK = 0
private const val ONE_TICK = 1
private const val TWO_TICKS = 2

class PullTickTest {

  private var ticks = NO_TICK

  private val haptics =
      object : HapticFeedback {
        override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) {
          ticks++
        }
      }

  private val pull = PullTick(haptics, THRESHOLD)

  private fun drag(y: Float, source: NestedScrollSource = NestedScrollSource.UserInput) =
      pull.onPostScroll(Offset.Zero, Offset(Offset.Zero.x, y), source)

  @Test
  fun aPullPastTheThreshold_ticksOnceAndTakesNoScroll() {
    drag(HALF_THRESHOLD)
    assertEquals(NO_TICK, ticks)

    drag(HALF_THRESHOLD)
    val taken = drag(THRESHOLD)

    assertEquals(ONE_TICK, ticks)
    assertEquals(Offset.Zero, taken)
  }

  @Test
  fun scrollingUpOrAFling_doesNotTick() {
    drag(-THRESHOLD)
    drag(THRESHOLD, NestedScrollSource.SideEffect)

    assertEquals(NO_TICK, ticks)
  }

  @Test
  fun liftingTheFinger_armsTheNextPull() = runTest {
    drag(THRESHOLD)
    pull.onPreFling(Velocity.Zero)
    drag(THRESHOLD)

    assertEquals(TWO_TICKS, ticks)
  }
}
