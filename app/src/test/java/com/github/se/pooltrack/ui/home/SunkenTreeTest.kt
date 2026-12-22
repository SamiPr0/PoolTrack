package com.github.se.pooltrack.ui.home

import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

private const val MID_BURST_MILLIS = 300L
private const val PAST_BURST_MILLIS = 2_000L

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class SunkenTreeTest {

  @get:Rule val composeRule = createComposeRule()

  private fun show() {
    composeRule.setContent { PoolTrackTheme(darkTheme = true) { SunkenTree() } }
  }

  private fun tapGift() {
    composeRule.onNodeWithTag(SunkenTreeTestTags.GIFT).performTouchInput { click() }
  }

  private fun bubbles() = composeRule.onNodeWithTag(SunkenTreeTestTags.BUBBLES)

  @Test
  fun tree_isDrawn_withoutBubbles() {
    show()

    composeRule.onNodeWithTag(SunkenTreeTestTags.TREE).captureToImage()
    bubbles().assertDoesNotExist()
  }

  @Test
  fun tappingTheGift_releasesBubblesThatRiseAndVanish() {
    show()
    composeRule.mainClock.autoAdvance = false

    tapGift()
    composeRule.mainClock.advanceTimeBy(MID_BURST_MILLIS)
    bubbles().captureToImage()

    composeRule.mainClock.advanceTimeBy(PAST_BURST_MILLIS)
    bubbles().assertDoesNotExist()
  }

  @Test
  fun gift_isNotAnnouncedAsAButton() {
    show()

    composeRule.onNodeWithTag(SunkenTreeTestTags.GIFT).assertHasNoClickAction()
  }
}

@RunWith(RobolectricTestRunner::class)
class SunkenTreeReducedMotionTest {

  private object NoMotion : MotionDurationScale {
    override val scaleFactor = 0f
  }

  @get:Rule val composeRule = createComposeRule(effectContext = NoMotion)

  @Test
  fun tappingTheGift_showsNoBubbles_whenAnimationsAreOff() {
    composeRule.setContent { PoolTrackTheme(darkTheme = false) { SunkenTree() } }

    composeRule.onNodeWithTag(SunkenTreeTestTags.GIFT).performTouchInput { click() }
    composeRule.waitForIdle()

    composeRule.onNodeWithTag(SunkenTreeTestTags.BUBBLES).assertDoesNotExist()
  }
}
