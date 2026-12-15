package com.github.se.pooltrack.ui.history

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class WeekHeaderTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun weekHeader_showsTheLabelAndTheDistance() {
    composeTestRule.setContent { WeekHeader(label = "This week", meters = 1300) }

    composeTestRule.onNodeWithTag(HistoryScreenTestTags.WEEK_HEADER).assertIsDisplayed()
    composeTestRule.onNodeWithText("This week").assertIsDisplayed()
    composeTestRule.onNodeWithText("1.3 km").assertIsDisplayed()
  }

  @Test
  fun weekHeader_showsNoDistance_whenNoneWasLogged() {
    composeTestRule.setContent { WeekHeader(label = "Last week", meters = 0) }

    composeTestRule.onNodeWithText("Last week").assertIsDisplayed()
    composeTestRule.onNodeWithText("0 m").assertDoesNotExist()
  }
}
