package com.github.se.pooltrack.ui.history.entry

import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import com.github.se.pooltrack.ui.history.AddPastEntryError
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The previews are the review aid of the Add past entry dialog: each one must compose. */
@RunWith(RobolectricTestRunner::class)
class AddPastEntryPreviewTest {

  @get:Rule val composeRule = createAndroidComposeRule<ComponentActivity>()

  private fun show(preview: @Composable () -> Unit) = composeRule.setContent { preview() }

  @Test
  fun sheetPreview_selectsToday() {
    show { AddPastEntrySheetPreview() }
    composeRule.onNodeWithTag(AddPastEntrySheetTestTags.TODAY_CHIP).assertIsSelected()
  }

  @Test
  fun errorPreview_saysThereIsAlreadyAnEntry() {
    show { AddPastEntryErrorPreview() }
    composeRule.onNodeWithText(AddPastEntryError.AlreadyRecorded.message).assertIsDisplayed()
  }

  @Test
  fun futurePreview_saysItHasNotHappened() {
    show { AddPastEntryFuturePreview() }
    composeRule.onNodeWithText(AddPastEntryError.InTheFuture.message).assertIsDisplayed()
  }

  @Test
  fun yesterdayPreview_selectsYesterday() {
    show { AddPastEntryYesterdayPreview() }
    composeRule.onNodeWithTag(AddPastEntrySheetTestTags.YESTERDAY_CHIP).assertIsSelected()
  }

  @Test
  fun datePickerPreview_offersOk() {
    show { AddPastEntryDatePickerPreview() }
    composeRule.onNodeWithText("OK").assertIsDisplayed()
  }

  @Test
  fun timePickerPreview_showsItsLabel() {
    show { AddPastEntryTimePickerPreview() }
    composeRule.onNodeWithText("Select time").assertIsDisplayed()
  }
}
