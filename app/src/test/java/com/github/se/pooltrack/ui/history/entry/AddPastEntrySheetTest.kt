package com.github.se.pooltrack.ui.history.entry

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.github.se.pooltrack.ui.history.AddPastEntryError
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

// A tall screen, so the whole time picker is on it.
@Config(qualifiers = "w411dp-h1200dp")
@RunWith(RobolectricTestRunner::class)
class AddPastEntrySheetTest {

  @get:Rule val composeRule = createAndroidComposeRule<ComponentActivity>()

  private val zone = ZoneId.systemDefault()
  private val today = LocalDate.now(zone)
  private val noon = LocalTime.NOON

  private var inputChanges = 0
  private var added: Pair<LocalDate, LocalTime>? = null
  private var dismissals = 0

  private var shownError by mutableStateOf<AddPastEntryError?>(null)

  private fun show(date: LocalDate = today, error: AddPastEntryError? = null) {
    shownError = error
    composeRule.setContent {
      PoolTrackTheme {
        AddPastEntrySheet(
            initialDate = date,
            initialTime = noon,
            error = shownError,
            onInputChanged = { inputChanges++ },
            onAdd = { day, time -> added = day to time },
            onDismiss = { dismissals++ },
            zone = zone,
        )
      }
    }
  }

  @Test
  fun showsTheTitleTheChipsAndTheFields_withTodaySelected() {
    show()

    composeRule.onNodeWithText("Add a past entry").assertIsDisplayed()
    composeRule.onNodeWithTag(AddPastEntrySheetTestTags.TODAY_CHIP).assertIsSelected()
    composeRule.onNodeWithTag(AddPastEntrySheetTestTags.YESTERDAY_CHIP).assertIsNotSelected()
    composeRule.onNodeWithTag(AddPastEntrySheetTestTags.TIME_BUTTON).assertIsDisplayed()
    composeRule.onAllNodesWithTag(AddPastEntrySheetTestTags.ERROR).assertCountEquals(0)
  }

  @Test
  fun yesterdayChip_selectsYesterday_andAddReportsIt() {
    show()

    composeRule.onNodeWithTag(AddPastEntrySheetTestTags.YESTERDAY_CHIP).performClick()
    composeRule.onNodeWithTag(AddPastEntrySheetTestTags.YESTERDAY_CHIP).assertIsSelected()
    composeRule.onNodeWithTag(AddPastEntrySheetTestTags.TODAY_CHIP).performClick()
    composeRule.onNodeWithTag(AddPastEntrySheetTestTags.YESTERDAY_CHIP).performClick()
    composeRule.onNodeWithTag(AddPastEntrySheetTestTags.ADD_BUTTON).performClick()

    assertEquals(today.minusDays(1) to noon, added)
    assertEquals(3, inputChanges)
  }

  @Test
  fun aRefusedEntry_showsItsMessage() {
    show(error = AddPastEntryError.AlreadyRecorded)

    composeRule.onNodeWithTag(AddPastEntrySheetTestTags.ERROR).assertIsDisplayed()
    composeRule.onNodeWithText(AddPastEntryError.AlreadyRecorded.message).assertIsDisplayed()
  }

  @Test
  fun cancel_dismissesTheDialog() {
    show()

    composeRule.onNodeWithText("Cancel").performClick()

    assertEquals(1, dismissals)
  }

  @Test
  fun theDatePicker_keepsTheDay_whenOkIsTapped_andClosesOnCancel() {
    show()

    composeRule.onNodeWithTag(AddPastEntrySheetTestTags.DATE_BUTTON).performClick()
    composeRule.onNodeWithText("OK").assertIsDisplayed()
    composeRule.onNodeWithTag(AddPastEntrySheetTestTags.PICKER_OK).performClick()
    assertEquals(1, inputChanges)

    composeRule.onNodeWithTag(AddPastEntrySheetTestTags.DATE_BUTTON).performClick()
    composeRule.onAllNodesWithTag(AddPastEntrySheetTestTags.PICKER_OK).assertCountEquals(1)
    composeRule.onNodeWithTag(AddPastEntrySheetTestTags.PICKER_CANCEL).performClick()

    composeRule.onAllNodesWithTag(AddPastEntrySheetTestTags.PICKER_OK).assertCountEquals(0)
    assertEquals(1, inputChanges)
  }

  @Test
  fun theTimePicker_keepsTheTime_whenOkIsTapped() {
    show()

    composeRule.onNodeWithTag(AddPastEntrySheetTestTags.TIME_BUTTON).performClick()
    composeRule.onNodeWithText("Select time").assertIsDisplayed()
    composeRule.onNodeWithTag(AddPastEntrySheetTestTags.PICKER_OK).performClick()
    composeRule.onNodeWithTag(AddPastEntrySheetTestTags.ADD_BUTTON).performClick()

    assertEquals(today to noon, added)
    assertEquals(1, inputChanges)
  }

  @Test
  fun thePickers_surviveTheDialogBeingRecomposed() {
    show()

    composeRule.onNodeWithTag(AddPastEntrySheetTestTags.DATE_BUTTON).performClick()
    shownError = AddPastEntryError.AlreadyRecorded
    composeRule.waitForIdle()
    composeRule.onNodeWithTag(AddPastEntrySheetTestTags.PICKER_CANCEL).performClick()

    composeRule.onNodeWithTag(AddPastEntrySheetTestTags.TIME_BUTTON).performClick()
    shownError = null
    composeRule.waitForIdle()
    composeRule.onNodeWithTag(AddPastEntrySheetTestTags.PICKER_CANCEL).performClick()

    composeRule.onAllNodesWithTag(AddPastEntrySheetTestTags.PICKER_OK).assertCountEquals(0)
  }
}
