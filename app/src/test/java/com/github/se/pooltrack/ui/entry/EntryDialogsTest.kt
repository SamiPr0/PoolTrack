package com.github.se.pooltrack.ui.entry

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.github.se.pooltrack.model.swim.SWIM_DISTANCE_ERROR
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class EntryDialogsTest {

  @get:Rule val composeRule = createAndroidComposeRule<ComponentActivity>()

  private var confirms = 0
  private var cancels = 0
  private var typed = ""

  private fun showEdit(input: String, isValid: Boolean) {
    composeRule.setContent {
      PoolTrackTheme {
        EditDistanceDialog(
            input = input,
            isValid = isValid,
            onInputChange = { typed = it },
            onSave = { confirms++ },
            onCancel = { cancels++ },
        )
      }
    }
  }

  @Test
  fun deleteDialog_asksFirst_thenConfirmsOrCancels() {
    composeRule.setContent {
      PoolTrackTheme(darkTheme = true) {
        DeleteEntryDialog(onConfirm = { confirms++ }, onDismiss = { cancels++ })
      }
    }
    composeRule.onNodeWithText("Delete this swim?").assertIsDisplayed()
    composeRule
        .onNodeWithText("It will be permanently removed from your history.")
        .assertIsDisplayed()

    composeRule.onNodeWithTag(EntryDetailsScreenTestTags.CANCEL_DELETE_BUTTON).performClick()
    composeRule.onNodeWithTag(EntryDetailsScreenTestTags.CONFIRM_DELETE_BUTTON).performClick()

    assertEquals(listOf(1, 1), listOf(cancels, confirms))
  }

  @Test
  fun editDialog_savesAValidDistance_andReportsWhatIsTyped() {
    showEdit("1250", isValid = true)
    composeRule.onNodeWithText("Edit distance").assertIsDisplayed()
    composeRule.onNodeWithText("Distance in metres").assertIsDisplayed()

    composeRule.onNodeWithTag(EntryDetailsScreenTestTags.DISTANCE_FIELD).performTextInput("5")
    composeRule.onNodeWithTag(EntryDetailsScreenTestTags.SAVE_DISTANCE_BUTTON).assertIsEnabled()
    composeRule.onNodeWithTag(EntryDetailsScreenTestTags.SAVE_DISTANCE_BUTTON).performClick()
    composeRule.onNodeWithTag(EntryDetailsScreenTestTags.CANCEL_EDIT_BUTTON).performClick()

    assertEquals(listOf("51250", 1, 1), listOf(typed, confirms, cancels))
    composeRule.onAllNodesWithText(SWIM_DISTANCE_ERROR).assertCountEquals(0)
  }

  @Test
  fun editDialog_refusesAnInvalidDistance_andSaysWhy() {
    showEdit("0", isValid = false)

    composeRule.onNodeWithTag(EntryDetailsScreenTestTags.SAVE_DISTANCE_BUTTON).assertIsNotEnabled()
    composeRule.onNodeWithText(SWIM_DISTANCE_ERROR).assertIsDisplayed()
  }

  @Test
  fun editDialog_staysQuiet_whileTheFieldIsEmpty() {
    showEdit("", isValid = false)

    composeRule.onNodeWithTag(EntryDetailsScreenTestTags.SAVE_DISTANCE_BUTTON).assertIsNotEnabled()
    composeRule.onAllNodesWithText(SWIM_DISTANCE_ERROR).assertCountEquals(0)
  }
}
