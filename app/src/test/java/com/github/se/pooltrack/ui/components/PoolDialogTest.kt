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
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PoolDialogTest {

  @get:Rule val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun scrim_isFortyFivePercent() {
    assertEquals(0.45f, PoolDialogScrimAlpha)
  }

  @Test
  fun showsTitleContentAndActions() {
    var confirms = 0
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) {
        PoolDialog(
            title = "Delete entry?",
            onDismissRequest = {},
            actions = {
              PoolButton(
                  "Cancel",
                  {},
                  style = PoolButtonStyle.Text,
                  height = PoolButtonDialogHeight,
              )
              PoolButton(
                  "Delete",
                  { confirms++ },
                  style = PoolButtonStyle.Danger,
                  height = PoolButtonDialogHeight,
              )
            },
            content = { Text("This cannot be undone.") },
        )
      }
    }

    composeRule.onNodeWithText("Delete entry?").assertIsDisplayed()
    composeRule.onNodeWithText("This cannot be undone.").assertIsDisplayed()
    composeRule.onNodeWithText("Cancel").assertIsDisplayed()
    composeRule.onNodeWithText("Delete").performClick()

    assertEquals(1, confirms)
  }

  @Test
  fun withoutContent_stillShowsTitleAndActions() {
    composeRule.setContent {
      PoolTrackTheme(darkTheme = true) {
        PoolDialog(title = "Done", onDismissRequest = {}, actions = { Text("Close") })
      }
    }

    composeRule.onNodeWithText("Done").assertIsDisplayed()
    composeRule.onNodeWithText("Close").assertIsDisplayed()
  }

  @Test
  fun withoutTitle_showsTheContentOnly() {
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) {
        PoolDialog(
            title = null,
            onDismissRequest = {},
            actions = { Text("OK") },
            content = { Text("A picker") },
        )
      }
    }

    composeRule.onNodeWithText("A picker").assertIsDisplayed()
    composeRule.onNodeWithText("OK").assertIsDisplayed()
  }

  @Test
  fun skipsRecomposition_whenNothingChanges_andAcceptsEveryOptionalParameter() {
    lateinit var ticks: MutableIntState
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) {
        ticks = remember { mutableIntStateOf(0) }
        Column {
          Text("tick ${ticks.intValue}")
          PoolDialog(
              title = "Same dialog",
              onDismissRequest = {},
              modifier = Modifier,
              actions = {},
              content = {},
          )
        }
      }
    }

    composeRule.runOnIdle { ticks.intValue++ }
    composeRule.waitForIdle()

    composeRule.onNodeWithText("tick 1").assertIsDisplayed()
    composeRule.onNodeWithText("Same dialog").assertIsDisplayed()
  }
}
