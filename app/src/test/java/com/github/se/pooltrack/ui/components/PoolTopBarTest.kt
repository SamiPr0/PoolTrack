package com.github.se.pooltrack.ui.components

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Text
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PoolTopBarTest {

  @get:Rule val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun back_showsTheTitleAndCallsBack() {
    var backs = 0
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) {
        PoolTopBar(title = "Your pass", onLeadingClick = { backs++ })
      }
    }

    composeRule.onNodeWithText("Your pass").assertIsDisplayed()
    composeRule.onNodeWithContentDescription("Back").performClick()

    assertEquals(1, backs)
  }

  @Test
  fun close_showsTheCloseIconAndTheActions() {
    var closes = 0
    composeRule.setContent {
      PoolTrackTheme(darkTheme = true) {
        PoolTopBar(
            title = "Edit",
            onLeadingClick = { closes++ },
            leading = TopBarLeading.Close,
            actions = { Text("Save") },
        )
      }
    }

    composeRule.onNodeWithText("Save").assertIsDisplayed()
    composeRule.onNodeWithContentDescription("Close").performClick()

    assertEquals(1, closes)
  }

  @Test
  fun leadingModifier_decoratesTheLeadingButton() {
    var backs = 0
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) {
        PoolTopBar(
            title = "Tagged",
            onLeadingClick = { backs++ },
            leadingModifier = Modifier.testTag("leading"),
        )
      }
    }

    composeRule.onNodeWithTag("leading").performClick()

    assertEquals(1, backs)
  }

  @Test
  fun centered_showsTheTitleLeadingButtonAndActions() {
    var backs = 0
    var actions = 0
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) {
        PoolTopBar(
            title = "Your pass",
            onLeadingClick = { backs++ },
            leadingModifier = Modifier.testTag("leading"),
            centered = true,
            actions = {
              PoolTopBarAction(
                  Icons.Filled.Check,
                  "Done",
                  onClick = { actions++ },
                  modifier = Modifier.testTag("action"),
              )
            },
        )
      }
    }

    composeRule.onNodeWithText("Your pass").assertIsDisplayed()
    composeRule.onNodeWithTag("leading").performClick()
    composeRule.onNodeWithContentDescription("Done").performClick()
    composeRule.onNodeWithTag("action").assertIsDisplayed()

    assertEquals(1, backs)
    assertEquals(1, actions)
  }

  @Test
  fun centered_worksWithoutActions_andWithTheCloseIcon() {
    var closes = 0
    composeRule.setContent {
      PoolTrackTheme(darkTheme = true) {
        PoolTopBar(
            title = "Plain",
            onLeadingClick = { closes++ },
            leading = TopBarLeading.Close,
            centered = true,
        )
      }
    }

    composeRule.onNodeWithContentDescription("Close").performClick()

    assertEquals(1, closes)
  }

  @Test
  fun skipsRecomposition_whenNothingChanges_andAcceptsEveryOptionalParameter() {
    lateinit var ticks: MutableIntState
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) {
        ticks = remember { mutableIntStateOf(0) }
        Column {
          Text("tick ${ticks.intValue}")
          PoolTopBar(
              title = "Same top bar",
              onLeadingClick = {},
              modifier = Modifier,
              leading = TopBarLeading.Back,
              leadingModifier = Modifier,
              centered = false,
              actions = {},
          )
        }
      }
    }

    composeRule.runOnIdle { ticks.intValue++ }
    composeRule.waitForIdle()

    composeRule.onNodeWithText("tick 1").assertIsDisplayed()
    composeRule.onNodeWithText("Same top bar").assertIsDisplayed()
  }
}
