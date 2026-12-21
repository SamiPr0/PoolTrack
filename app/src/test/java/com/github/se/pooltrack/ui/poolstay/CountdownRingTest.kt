package com.github.se.pooltrack.ui.poolstay

import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import java.time.Duration
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CountdownRingTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun countdownRing_showsTheTimeLeftAndTheDuck() {
    composeTestRule.setContent { CountdownRing(Duration.ofSeconds(545)) }

    composeTestRule.onNodeWithTag(PoolStayScreenTestTags.COUNTDOWN).assertTextEquals("9:05")
    composeTestRule.onNodeWithText("to cancel").assertIsDisplayed()
    composeTestRule.onNodeWithTag(PoolStayScreenTestTags.DUCK).assertIsDisplayed()
  }

  @Test
  fun countdownRing_appliesTheModifierItIsGiven() {
    composeTestRule.setContent {
      CountdownRing(Duration.ofMinutes(1), Modifier.testTag("custom-ring"))
    }

    composeTestRule.onNodeWithTag("custom-ring").assertIsDisplayed()
  }

  @Test
  fun countdownRing_drawsAtTheEndOfTheWindow() {
    composeTestRule.setContent { CountdownRing(Duration.ZERO) }

    composeTestRule.onNodeWithTag(PoolStayScreenTestTags.COUNTDOWN).assertTextEquals("0:00")
  }

  @Test
  fun cancelProgress_isTheShareOfTheWindowLeft() {
    assertEquals(1f, cancelProgress(Duration.ofMinutes(10)), 0.0001f)
    assertEquals(0.5f, cancelProgress(Duration.ofMinutes(5)), 0.0001f)
  }

  @Test
  fun cancelProgress_staysBetweenZeroAndOne() {
    assertEquals(0f, cancelProgress(Duration.ofSeconds(-5)), 0f)
    assertEquals(1f, cancelProgress(Duration.ofMinutes(30)), 0f)
  }

  @Test
  fun formatCountdown_showsMinutesAndPaddedSeconds() {
    assertEquals("10:00", formatCountdown(Duration.ofMinutes(10)))
    assertEquals("9:05", formatCountdown(Duration.ofSeconds(545)))
    assertEquals("0:00", formatCountdown(Duration.ofSeconds(-3)))
  }

  @Test
  fun countdownRing_drawsTheTrackAndTheArc() {
    composeTestRule.setContent { CountdownRing(Duration.ofSeconds(545), Modifier.testTag("ring")) }

    composeTestRule.onNodeWithTag("ring").captureToImage()
  }
}
