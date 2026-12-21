package com.github.se.pooltrack.ui.components

import androidx.activity.ComponentActivity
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
class PoolPickerFieldTest {

  @get:Rule val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun showsTheLabelAndTheValue_andOpensThePickerWhenTapped() {
    var taps = 0
    composeRule.setContent {
      PoolTrackTheme { PoolPickerField(label = "Time", value = "12:00", onClick = { taps++ }) }
    }

    composeRule.onNodeWithText("Time").assertIsDisplayed()
    composeRule.onNodeWithText("12:00").assertIsDisplayed().performClick()

    assertEquals(1, taps)
  }
}
