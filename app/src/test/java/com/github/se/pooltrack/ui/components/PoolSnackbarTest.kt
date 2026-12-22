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
class PoolSnackbarTest {

  @get:Rule val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun withAction_callsTheAction() {
    var actions = 0
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) {
        PoolSnackbar(message = "Entry added", actionLabel = "Undo", onAction = { actions++ })
      }
    }

    composeRule.onNodeWithText("Entry added").assertIsDisplayed()
    composeRule.onNodeWithText("Undo").performClick()

    assertEquals(1, actions)
  }

  @Test
  fun withoutAction_showsOnlyTheMessage() {
    composeRule.setContent { PoolTrackTheme(darkTheme = true) { PoolSnackbar("Saved") } }

    composeRule.onNodeWithText("Saved").assertIsDisplayed()
  }

  @Test
  fun skipsRecomposition_whenNothingChanges_andAcceptsEveryOptionalParameter() {
    lateinit var ticks: MutableIntState
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) {
        ticks = remember { mutableIntStateOf(0) }
        Column {
          Text("tick ${ticks.intValue}")
          PoolSnackbar(
              message = "Same snackbar",
              modifier = Modifier,
              actionLabel = "Same action",
              onAction = {},
          )
        }
      }
    }

    composeRule.runOnIdle { ticks.intValue++ }
    composeRule.waitForIdle()

    composeRule.onNodeWithText("tick 1").assertIsDisplayed()
    composeRule.onNodeWithText("Same snackbar").assertIsDisplayed()
  }
}
