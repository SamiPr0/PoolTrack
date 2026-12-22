package com.github.se.pooltrack.ui.components

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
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
class PoolSegmentedControlTest {

  @get:Rule val composeRule = createComposeRule()

  private val options = listOf("One", "Two", "Three")

  @Test
  fun marksTheSelectedOption_andReportsTaps() {
    val selected = mutableStateOf("One")
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) {
        PoolSegmentedControl(
            options = options,
            selected = selected.value,
            onSelect = { selected.value = it },
            label = { it },
        )
      }
    }

    composeRule.onNodeWithText("One").assertIsSelected()
    composeRule.onNodeWithText("Two").assertIsNotSelected().performClick()

    assertEquals("Two", selected.value)
    composeRule.onNodeWithText("Two").assertIsSelected()
    composeRule.onNodeWithText("One").assertIsNotSelected()
  }

  @Test
  fun decoratesEachSegment_withItsOptionModifier() {
    composeRule.setContent {
      PoolTrackTheme(darkTheme = true) {
        PoolSegmentedControl(
            options = options,
            selected = "Three",
            onSelect = {},
            label = { it.uppercase() },
            optionModifier = { Modifier.testTag("segment-$it") },
        )
      }
    }

    composeRule.onNodeWithTag("segment-Two").assertIsNotSelected()
    composeRule.onNodeWithTag("segment-Three").assertIsSelected()
    composeRule.onNodeWithText("TWO").assertExists()
  }
}
