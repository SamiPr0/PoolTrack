package com.github.se.pooltrack.ui.poolstay

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

private const val TAG = "duck"
private const val MID_SWIM_MILLIS = 300L
private const val PAST_SWIM_MILLIS = 2_000L
private const val START = 0f
private const val END = 1f
private const val ON_THE_WAY_OUT = 0.3f
private const val ON_THE_WAY_BACK = 0.7f
private const val SEAT = 0f
private const val RIGHT_EDGE = 110f
private const val LEFT_EDGE = -150f
private const val HIDDEN = 0f
private const val VISIBLE = 1f
private const val ANIMATIONS_OFF = 0f
private const val NO_TICK = 0
private const val ONE_TICK = 1

private class CountingHaptics : HapticFeedback {
  var ticks = NO_TICK

  override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) {
    ticks++
  }
}

private fun ComposeContentTestRule.showDuck(haptics: HapticFeedback) = setContent {
  CompositionLocalProvider(LocalHapticFeedback provides haptics) {
    SwimmingDuck(Modifier.testTag(TAG))
  }
}

private fun ComposeContentTestRule.body() =
    onNodeWithTag(SWIMMING_DUCK_BODY, useUnmergedTree = true)

private fun ComposeContentTestRule.tapDuck() = onNodeWithTag(TAG).performTouchInput { click() }

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class SwimmingDuckTest {

  @get:Rule val composeRule = createComposeRule()

  private val haptics = CountingHaptics()

  @Test
  fun theSwim_goesOutToTheRightAndComesBackFromTheLeft() {
    assertEquals(SEAT, swimOffsetX(START))
    assertEquals(SEAT, swimOffsetX(END))
    assert(swimOffsetX(ON_THE_WAY_OUT) > SEAT)
    assert(swimOffsetX(ON_THE_WAY_BACK) < SEAT)
  }

  @Test
  fun theDuck_fadesOnlyAtTheEdges() {
    assertEquals(VISIBLE, swimAlpha(SEAT))
    assertEquals(HIDDEN, swimAlpha(RIGHT_EDGE))
    assertEquals(HIDDEN, swimAlpha(LEFT_EDGE))
  }

  @Test
  fun tappingTheDuck_ticksAndSwimsItRoundToItsSeat() {
    composeRule.showDuck(haptics)
    composeRule.mainClock.autoAdvance = false
    val seat = composeRule.body().getBoundsInRoot()

    composeRule.tapDuck()
    composeRule.mainClock.advanceTimeBy(MID_SWIM_MILLIS)
    composeRule.onRoot().captureToImage()

    assertEquals(ONE_TICK, haptics.ticks)
    assertNotEquals(seat.left, composeRule.body().getBoundsInRoot().left)

    composeRule.mainClock.advanceTimeBy(PAST_SWIM_MILLIS)

    assertEquals(seat.left, composeRule.body().getBoundsInRoot().left)
  }

  @Test
  fun theDuck_isNotAnnouncedAsAButton() {
    composeRule.showDuck(haptics)

    composeRule.onNodeWithTag(TAG).assertHasNoClickAction()
  }
}

@RunWith(RobolectricTestRunner::class)
class SwimmingDuckReducedMotionTest {

  private object NoMotion : MotionDurationScale {
    override val scaleFactor = ANIMATIONS_OFF
  }

  @get:Rule val composeRule = createComposeRule(effectContext = NoMotion)

  @Test
  fun tappingTheDuck_onlyTicks_whenAnimationsAreOff() {
    val haptics = CountingHaptics()
    composeRule.showDuck(haptics)
    val seat = composeRule.body().getBoundsInRoot()

    composeRule.tapDuck()
    composeRule.waitForIdle()

    assertEquals(ONE_TICK, haptics.ticks)
    assertEquals(seat, composeRule.body().getBoundsInRoot())
  }
}
