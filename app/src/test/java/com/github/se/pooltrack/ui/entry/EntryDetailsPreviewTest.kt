package com.github.se.pooltrack.ui.entry

import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The previews are the review aid of the Entry details screen: each one must compose. */
@RunWith(RobolectricTestRunner::class)
class EntryDetailsPreviewTest {

  @get:Rule val composeRule = createAndroidComposeRule<ComponentActivity>()

  private fun show(preview: @Composable () -> Unit) = composeRule.setContent { preview() }

  @Test
  fun defaultPreview_showsTheDistance() {
    show { EntryDetailsPreview() }
    composeRule.onNodeWithText("swum").assertIsDisplayed()
  }

  @Test
  fun notRecordedPreview_offersToAddTheDistance() {
    show { EntryNotRecordedPreview() }
    composeRule.onNodeWithText("Add distance").assertIsDisplayed()
  }

  @Test
  fun limitedPassPreview_showsTheCostOfTheEntry() {
    show { EntryLimitedPassPreview() }
    composeRule.onNodeWithText("Cost of this entry").assertIsDisplayed()
  }

  @Test
  fun noPassPreview_saysNone() {
    show { EntryNoPassPreview() }
    composeRule.onNodeWithText("None").assertIsDisplayed()
  }

  @Test
  fun editDistancePreview_showsTheDialog() {
    show { EntryEditDistancePreview() }
    composeRule.onNodeWithText("Edit distance").assertIsDisplayed()
  }

  @Test
  fun editDistanceInvalidPreview_showsTheError() {
    show { EntryEditDistanceInvalidPreview() }
    composeRule.onNodeWithText("Enter a distance between 1 and 50000 metres").assertIsDisplayed()
  }

  @Test
  fun deletePreview_asksToConfirm() {
    show { EntryDeletePreview() }
    composeRule.onNodeWithText("Delete this swim?").assertIsDisplayed()
  }
}
