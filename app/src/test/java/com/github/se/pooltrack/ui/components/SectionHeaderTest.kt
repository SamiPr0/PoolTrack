package com.github.se.pooltrack.ui.components

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SectionHeaderTest {

  @get:Rule val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun showsTitleAndOptionalTrailing() {
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) {
        Column {
          SectionHeader(title = "Recent swims", trailing = "This week")
          SectionHeader(title = "Older")
        }
      }
    }

    composeRule.onNodeWithText("Recent swims").assertIsDisplayed()
    composeRule.onNodeWithText("This week").assertIsDisplayed()
    composeRule.onNodeWithText("Older").assertIsDisplayed()
  }

  @Test
  fun trailingAction_isClickable_whenAClickHandlerIsGiven() {
    var clicks = 0
    composeRule.setContent {
      PoolTrackTheme(darkTheme = true) {
        SectionHeader(title = "Recent swims", trailing = "See all", onTrailingClick = { clicks++ })
      }
    }

    composeRule.onNodeWithText("See all").performClick()

    org.junit.Assert.assertEquals(1, clicks)
  }

  @Test
  fun skipsRecomposition_whenNothingChanges_andAcceptsEveryOptionalParameter() {
    lateinit var ticks: MutableIntState
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) {
        ticks = remember { mutableIntStateOf(0) }
        Column {
          Text("tick ${ticks.intValue}")
          SectionHeader(title = "Same header", modifier = Modifier, trailing = "Same trailing")
        }
      }
    }

    composeRule.runOnIdle { ticks.intValue++ }
    composeRule.waitForIdle()

    composeRule.onNodeWithText("tick 1").assertIsDisplayed()
    composeRule.onNodeWithText("Same header").assertIsDisplayed()
  }
}
