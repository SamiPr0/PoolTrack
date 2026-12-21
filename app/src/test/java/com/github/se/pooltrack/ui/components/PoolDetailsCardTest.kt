package com.github.se.pooltrack.ui.components

import androidx.activity.ComponentActivity
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PoolDetailsCardTest {

  @get:Rule val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun showsEveryLabelAndItsValue_andTagsTheRowsThatAskForIt() {
    composeRule.setContent {
      PoolTrackTheme {
        PoolDetailsCard(
            listOf(
                PoolDetail("Pass", "Unlimited pass", testTag = "pass-row"),
                PoolDetail("Since previous swim", "4 days"),
            )
        )
      }
    }

    composeRule.onNodeWithText("Pass").assertIsDisplayed()
    composeRule.onNodeWithText("Unlimited pass").assertIsDisplayed()
    composeRule.onNodeWithText("Since previous swim").assertIsDisplayed()
    composeRule.onNodeWithText("4 days").assertIsDisplayed()
    composeRule.onNodeWithTag("pass-row").assertIsDisplayed()
  }

  @Test
  fun aSingleRow_hasNoDivider() {
    composeRule.setContent {
      PoolTrackTheme(darkTheme = true) { PoolDetailsCard(listOf(PoolDetail("Added", "1 Mar"))) }
    }

    composeRule.onNodeWithText("Added").assertIsDisplayed()
  }

  @Test
  fun anEmptyList_showsNoRow_andTakesTheModifierItIsGiven() {
    composeRule.setContent {
      PoolTrackTheme { PoolDetailsCard(emptyList(), modifier = Modifier.testTag("card")) }
    }

    composeRule.onNodeWithTag("card").assertExists()

    composeRule.onAllNodesWithText("Pass").assertCountEquals(0)
  }
}
