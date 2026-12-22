package com.github.se.pooltrack.ui.history.list

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.history.HistoryScreenTestTags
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

  @Test
  fun weekHeader_followsItsParameters_whenTheyChange() {
    var label by mutableStateOf("This week")
    var meters by mutableStateOf(0)
    composeTestRule.setContent {
      WeekHeader(label = label, meters = meters, modifier = Modifier.padding(1.dp))
    }

    label = "Last week"
    meters = 2500
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithText("Last week").assertIsDisplayed()
    composeTestRule.onNodeWithText("2.5 km").assertIsDisplayed()
  }
}
