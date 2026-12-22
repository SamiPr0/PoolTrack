package com.github.se.pooltrack.ui.poolstay

import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextInput
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class DistanceFieldTest {

  @get:Rule val composeTestRule = createComposeRule()

  private val error = "Enter a distance between 1 and 50000 metres"

  @Test
  fun distanceField_showsTheLabel_withoutErrorWhenEmpty() {
    composeTestRule.setContent { DistanceField("", isDistanceValid = false, onValueChange = {}) }

    composeTestRule.onNodeWithText("Distance").assertIsDisplayed()
    composeTestRule.onNodeWithText(error).assertDoesNotExist()
  }

  @Test
  fun distanceField_showsTheMetreSuffix_onceSomethingIsTyped() {
    composeTestRule.setContent { DistanceField("5", isDistanceValid = true, onValueChange = {}) }

    composeTestRule.onNodeWithText("m").assertIsDisplayed()
  }

  @Test
  fun distanceField_showsTheError_whenTheTypedValueIsInvalid() {
    composeTestRule.setContent { DistanceField("0", isDistanceValid = false, onValueChange = {}) }

    composeTestRule.onNodeWithText(error).assertIsDisplayed()
  }

  @Test
  fun distanceField_hidesTheError_whenTheTypedValueIsValid() {
    composeTestRule.setContent { DistanceField("900", isDistanceValid = true, onValueChange = {}) }

    composeTestRule.onNodeWithText(error).assertDoesNotExist()
  }

  @Test
  fun distanceField_reportsWhatTheUserTypes() {
    var typed = ""
    composeTestRule.setContent {
      DistanceField("", isDistanceValid = false, onValueChange = { typed = it })
    }

    composeTestRule.onNodeWithTag(PoolStayScreenTestTags.DISTANCE_INPUT).performTextInput("75")

    assertEquals("75", typed)
  }

  @Test
  fun distanceField_appliesTheModifierItIsGiven() {
    composeTestRule.setContent {
      DistanceField("5", true, onValueChange = {}, modifier = Modifier.testTag("custom-field"))
    }

    composeTestRule.onNodeWithTag("custom-field").assertIsDisplayed()
  }

  @Test
  fun distanceField_tagsTheErrorMessage() {
    composeTestRule.setContent { DistanceField("0", isDistanceValid = false, onValueChange = {}) }

    composeTestRule.onNodeWithTag(PoolStayScreenTestTags.DISTANCE_ERROR).assertIsDisplayed()
  }
}
