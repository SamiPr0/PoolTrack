package com.github.se.pooltrack.ui.home.stats

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

@GraphicsMode(GraphicsMode.Mode.NATIVE)
@RunWith(RobolectricTestRunner::class)
class LaneProgressTest {

  @get:Rule val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun bestMonthLabel_dropsDecimalsOfWholeNumbers() {
    assertEquals("Best month 10 km", bestMonthLabel(10.0, Locale.ENGLISH))
    assertEquals("Best month 9.5 km", bestMonthLabel(9.5, Locale.ENGLISH))
    assertEquals(bestMonthLabel(3.0, Locale.getDefault()), bestMonthLabel(3.0))
  }

  @Test
  fun showsTheLabels() {
    composeRule.setContent {
      PoolTrackTheme(darkTheme = true) {
        LaneProgress(0.7f, "0 km", "Best month 10 km", Modifier.testTag("l"))
      }
    }

    composeRule.onNodeWithText("0 km").assertIsDisplayed()
    composeRule.onNodeWithText("Best month 10 km").assertIsDisplayed()
  }

  @Test
  fun draws_anEmptyAndAnOverfullLane() {
    var fraction by androidx.compose.runtime.mutableFloatStateOf(0f)
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) { LaneProgress(fraction, "a", "b") }
    }
    composeRule.onNodeWithText("a").assertIsDisplayed()

    fraction = 3f
    composeRule.waitForIdle()

    composeRule.onNodeWithText("b").assertIsDisplayed()
  }

  @Test
  fun draws_theLaneAtSeveralFractions() {
    var fraction by androidx.compose.runtime.mutableFloatStateOf(0f)
    composeRule.setContent {
      PoolTrackTheme(darkTheme = true) { LaneProgress(fraction, "a", "b", Modifier.testTag("l")) }
    }

    composeRule.onNodeWithTag("l").captureToImage()
    fraction = 0.5f
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("l").captureToImage()
  }
}
