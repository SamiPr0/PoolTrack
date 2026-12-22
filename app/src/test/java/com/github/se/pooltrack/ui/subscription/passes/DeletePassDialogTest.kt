package com.github.se.pooltrack.ui.subscription.passes

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.github.se.pooltrack.model.subscription.Subscription
import com.github.se.pooltrack.ui.subscription.SubscriptionScreenTestTags
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class DeletePassDialogTest {

  @get:Rule val composeRule = createComposeRule()

  private val pass = Subscription("p", "content://pass", "Summer pass", 1L)
  private var confirmed = 0
  private var dismissed = 0

  private fun show(entryCount: Int) {
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) {
        DeletePassDialog(pass, entryCount, onConfirm = { confirmed++ }, onDismiss = { dismissed++ })
      }
    }
  }

  @Test
  fun namesThePass_andSaysItsEntriesStay() {
    show(entryCount = 2)

    composeRule.onNodeWithText("Delete this pass?").assertIsDisplayed()
    composeRule.onNodeWithText("\"Summer pass\" will be permanently removed.").assertIsDisplayed()
    composeRule.onNodeWithTag(SubscriptionScreenTestTags.DELETE_ENTRIES_NOTE).assertIsDisplayed()
  }

  @Test
  fun omitsTheEntriesNote_whenThePassHasNoEntries() {
    show(entryCount = 0)

    composeRule.onNodeWithTag(SubscriptionScreenTestTags.DELETE_ENTRIES_NOTE).assertDoesNotExist()
  }

  @Test
  fun confirmAndCancel_reportTheirChoice() {
    show(entryCount = 0)

    composeRule.onNodeWithTag(SubscriptionScreenTestTags.CANCEL_DELETE_BUTTON).performClick()
    composeRule.onNodeWithTag(SubscriptionScreenTestTags.CONFIRM_DELETE_BUTTON).performClick()

    assertEquals(1, dismissed)
    assertEquals(1, confirmed)
  }
}
