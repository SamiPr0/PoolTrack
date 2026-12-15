package com.github.se.pooltrack.ui.poolstay

import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PoolStayBackgroundTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun poolStayBackground_showsItsContent() {
    composeTestRule.setContent { PoolStayBackground { Text("inside") } }

    composeTestRule.onNodeWithText("inside").assertIsDisplayed()
  }

  @Test
  fun poolStayBackground_appliesTheModifierItIsGiven() {
    composeTestRule.setContent {
      PoolStayBackground(Modifier.testTag("custom-background")) { Text("inside") }
    }

    composeTestRule.onNodeWithTag("custom-background").assertIsDisplayed()
  }
}
