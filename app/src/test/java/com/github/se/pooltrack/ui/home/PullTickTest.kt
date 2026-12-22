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

class PullTickTest {

  private var ticks = 0

  private val haptics =
      object : HapticFeedback {
        override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) {
          ticks++
        }
      }

  private val pull = PullTick(haptics, THRESHOLD)

  private fun drag(y: Float, source: NestedScrollSource = NestedScrollSource.UserInput) =
      pull.onPostScroll(Offset.Zero, Offset(0f, y), source)

  @Test
  fun aPullPastTheThreshold_ticksOnceAndTakesNoScroll() {
    drag(THRESHOLD / 2)
    assertEquals(0, ticks)

    drag(THRESHOLD / 2)
    val taken = drag(THRESHOLD)

    assertEquals(1, ticks)
    assertEquals(Offset.Zero, taken)
  }

  @Test
  fun scrollingUpOrAFling_doesNotTick() {
    drag(-THRESHOLD)
    drag(THRESHOLD, NestedScrollSource.SideEffect)

    assertEquals(0, ticks)
  }

  @Test
  fun liftingTheFinger_armsTheNextPull() = runTest {
    drag(THRESHOLD)
    pull.onPreFling(Velocity.Zero)
    drag(THRESHOLD)

    assertEquals(2, ticks)
  }
}
