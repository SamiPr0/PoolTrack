package com.github.se.pooltrack.ui.components

import androidx.activity.ComponentActivity
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.text.input.KeyboardType
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PoolUnderlineTextFieldTest {

  @get:Rule val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun showsTheLabelAndTheValue_andReportsWhatIsTyped() {
    var typed = ""
    composeRule.setContent {
      PoolTrackTheme {
        var value by remember { mutableStateOf("") }
        PoolUnderlineTextField(
            value = value,
            onValueChange = {
              value = it
              typed = it
            },
            label = "Distance in metres",
            modifier = Modifier.testTag("field"),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        )
      }
    }

    composeRule.onNodeWithText("Distance in metres").assertIsDisplayed()
    composeRule.onNodeWithTag("field").performTextInput("125")

    assertEquals("125", typed)
  }

  @Test
  fun showsTheError_onlyWhenThereIsOne() {
    var error by mutableStateOf<String?>(null)
    composeRule.setContent {
      PoolTrackTheme(darkTheme = true) {
        PoolUnderlineTextField(value = "0", onValueChange = {}, label = "Distance", error = error)
      }
    }
    composeRule.onAllNodesWithText("Too short").assertCountEquals(0)

    error = "Too short"
    composeRule.waitForIdle()

    composeRule.onNodeWithText("Too short").assertIsDisplayed()
  }
}
