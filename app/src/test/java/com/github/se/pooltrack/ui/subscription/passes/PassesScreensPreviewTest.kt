package com.github.se.pooltrack.ui.subscription.passes

import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The previews are the review aid of the Passes screens: each one must compose without error. */
@RunWith(RobolectricTestRunner::class)
class PassesScreensPreviewTest {

  @get:Rule val composeRule = createAndroidComposeRule<ComponentActivity>()

  private fun show(preview: @Composable () -> Unit) = composeRule.setContent { preview() }

  @Test
  fun listPreviews_showTheActivePassAndTheOthers() {
    show { PassesListPreview() }
    composeRule.onNodeWithText("Unlimited pass").assertIsDisplayed()
    composeRule.onNodeWithText("Other passes").assertIsDisplayed()
  }

  @Test
  fun noActivePreview_saysSo() {
    show { PassesListNoActivePreview() }
    composeRule.onNodeWithText("No active pass").assertIsDisplayed()
  }

  @Test
  fun emptyPreview_offersToAddThePass() {
    show { PassesEmptyPreview() }
    composeRule.onNodeWithText("No passes yet").assertIsDisplayed()
  }

  @Test
  fun detailPreviews_compose() {
    show { PassDetailActivePreview() }
    composeRule.onNodeWithText("Unlimited pass").assertIsDisplayed()
  }

  @Test
  fun detailInactivePreview_offersSetActive() {
    show { PassDetailInactivePreview() }
    composeRule.onNodeWithText("Set active").assertIsDisplayed()
  }

  @Test
  fun detailExpiredPreview_saysExpired() {
    show { PassDetailExpiredPreview() }
    composeRule.onNodeWithText("Expired").assertIsDisplayed()
  }

  @Test
  fun deletePreview_asksToConfirm() {
    show { DeletePassPreview() }
    composeRule.onNodeWithText("Delete this pass?").assertIsDisplayed()
  }

  @Test
  fun editPreviews_showTheForm() {
    show { EditPassPreview() }
    composeRule.onNodeWithText("Edit pass").assertIsDisplayed()
  }

  @Test
  fun editByEntriesPreview_composes() {
    show { EditPassByEntriesPreview() }
    composeRule.onNodeWithText("Edit pass").assertIsDisplayed()
  }

  @Test
  fun editNoLimitPreview_composes() {
    show { EditPassNoLimitPreview() }
    composeRule.onNodeWithText("Edit pass").assertIsDisplayed()
  }

  @Test
  fun addPreview_showsThePassDetailsPage() {
    show { AddPassPreview() }
    composeRule.onNodeWithText("Pass details").assertIsDisplayed()
  }
}
