package com.github.se.pooltrack.ui.entry

import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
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
  fun oldEntryPreview_showsTheDuration() {
    show { EntryOldEntryPreview() }
    composeRule.onNodeWithText("in the water").assertIsDisplayed()
  }

  @Test
  fun noPassPreview_saysNone() {
    show { EntryNoPassPreview() }
    composeRule.onNodeWithText("None").assertIsDisplayed()
  }
}
