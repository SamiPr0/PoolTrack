package com.github.se.pooltrack.ui.home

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
import androidx.compose.ui.test.performClick
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

@GraphicsMode(GraphicsMode.Mode.NATIVE)
@RunWith(RobolectricTestRunner::class)
class DeepEndFooterTest {

  @get:Rule val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun showsTheJokeAndSwimsBackUp() {
    var swamBack = 0
    composeRule.setContent {
      PoolTrackTheme(darkTheme = true) { DeepEndFooter({ swamBack++ }, Modifier.testTag("f")) }
    }

    composeRule.onNodeWithText("The deep end").assertIsDisplayed()
    composeRule.onNodeWithText("Even the duck went home.").assertIsDisplayed()
    composeRule.onNodeWithText("Swim back up").performClick()

    assertEquals(1, swamBack)
  }

  @Test
  fun works_withoutAModifier_inTheLightMode() {
    composeRule.setContent { PoolTrackTheme(darkTheme = false) { DeepEndFooter({}) } }

    composeRule.onNodeWithText("The deep end").assertIsDisplayed()
  }

  @Test
  fun draws_theFloorTheLaneAndTheTree() {
    composeRule.setContent {
      PoolTrackTheme(darkTheme = true) { DeepEndFooter({}, Modifier.testTag("f")) }
    }

    composeRule.onNodeWithTag("f").captureToImage()
  }
}
