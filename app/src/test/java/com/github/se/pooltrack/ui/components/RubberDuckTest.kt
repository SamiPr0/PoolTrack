package com.github.se.pooltrack.ui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class RubberDuckTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun rubberDuck_isDrawn() {
    composeTestRule.setContent { RubberDuck(Modifier.testTag("duck")) }

    composeTestRule.onNodeWithTag("duck").assertIsDisplayed()
  }

  @Test
  fun rubberDuck_appliesTheModifierItIsGiven() {
    composeTestRule.setContent { RubberDuck(Modifier.testTag("custom-duck")) }

    composeTestRule.onNodeWithTag("custom-duck").assertIsDisplayed()
  }

  @Test
  fun rubberDuck_drawsItsShapes() {
    composeTestRule.setContent { RubberDuck(Modifier.testTag("duck")) }

    composeTestRule.onNodeWithTag("duck").captureToImage()
  }
}
