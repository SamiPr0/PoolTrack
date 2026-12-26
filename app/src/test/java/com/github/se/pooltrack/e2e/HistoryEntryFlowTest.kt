package com.github.se.pooltrack.e2e

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import com.github.se.pooltrack.model.entry.EntryRepositoryFirestore
import com.github.se.pooltrack.ui.entry.EntryDetailsScreenTestTags
import com.github.se.pooltrack.ui.history.HistoryScreenTestTags
import com.github.se.pooltrack.ui.history.entry.AddPastEntrySheetTestTags
import com.github.se.pooltrack.ui.history.heatmap.month.MonthCalendarTestTags
import com.github.se.pooltrack.ui.history.heatmap.year.YearCalendarTestTags
import java.time.Instant
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

private const val COVERED_DAYS = 200L
private const val FIRST_UNLINKED_DAYS_AGO = 3L
private const val SECOND_UNLINKED_DAYS_AGO = 4L
private const val PASS_ENTRIES = 10
private const val PASS_PRICE = 50.0
private const val FIRST_SWIM_DAYS_AGO = 8L
private const val FIRST_SWIM_METERS = 500
private const val SECOND_SWIM_METERS = 600
private const val EDITED_METERS = 750
private const val KEPT_SWIM_DAYS_AGO = 5L
private const val DELETED_SWIM_DAYS_AGO = 2L
private const val DELETED_SWIM_METERS = 400
private const val KEPT_SWIM_METERS = 900
private const val BOTH_ENTRIES = 2
private const val OLD_ENTRY_DAYS_AGO = 40L
private const val EARLIER_PICK_DAYS_AGO = 3L
private const val LAST_YEAR_DAY = 15
private const val OTHER_DAY = 16
private const val LONG_HISTORY_DAY_GAP = 3
private const val SAME_DAY_DAYS_AGO = 5L
private const val PREVIOUS_DAY_DAYS_AGO = 4L
private const val FIRST_SWIM_ROW = 2

/** Back-filling and linking entries, their details and the snackbars. */
class HistoryEntryFlowTest : HistoryFlowTestBase() {

  // ---------- adding a past entry ----------

  @Test
  fun addingAPastEntry_closesTheSheet_offersUndo_andUndoRemovesIt() {
    launchApp()
    openHistory()

    click(HistoryScreenTestTags.ADD_PAST_ENTRY_BUTTON)
    tag(AddPastEntrySheetTestTags.SHEET).assertIsDisplayed()
    click(AddPastEntrySheetTestTags.YESTERDAY_CHIP)
    click(AddPastEntrySheetTestTags.ADD_BUTTON)

    tag(AddPastEntrySheetTestTags.SHEET).assertDoesNotExist()
    composeRule.onNodeWithText("Entry added").assertIsDisplayed()
    assertEquals(1, storedEntries().size)
    tag(HistoryScreenTestTags.ENTRY_ITEM).assertIsDisplayed()

    clickText(HistoryScreenTestTags.UNDO_ADD_ACTION)

    assertTrue(storedEntries().isEmpty())
    tag(HistoryScreenTestTags.EMPTY_MESSAGE).assertIsDisplayed()
  }

  @Test
  fun addingAPastEntry_isRefused_forAMomentThatAlreadyHasOne_untilTheDayChanges() {
    val existing = seedEntry(daysAgo = 1, at = DEFAULT_ENTRY_TIME)
    launchApp()
    openHistory()

    // Yesterday at noon is the default time, and an entry is already there.
    click(HistoryScreenTestTags.ADD_PAST_ENTRY_BUTTON)
    click(AddPastEntrySheetTestTags.YESTERDAY_CHIP)
    click(AddPastEntrySheetTestTags.ADD_BUTTON)
    tag(AddPastEntrySheetTestTags.ERROR)
        .assertTextEquals("There's already an entry at that exact time.")
    assertEquals(listOf(existing), storedEntries())

    // Changing the day clears the stale message.
    click(AddPastEntrySheetTestTags.TODAY_CHIP)
    tag(AddPastEntrySheetTestTags.ERROR).assertDoesNotExist()
  }

  @Test
  fun cancellingTheDatePickerAndTheTimePicker_keepsTheSheetOpen() {
    launchApp()
    openHistory()
    click(HistoryScreenTestTags.ADD_PAST_ENTRY_BUTTON)

    click(AddPastEntrySheetTestTags.DATE_BUTTON)
    click(AddPastEntrySheetTestTags.PICKER_CANCEL)
    click(AddPastEntrySheetTestTags.TIME_BUTTON)
    click(AddPastEntrySheetTestTags.PICKER_CANCEL)

    tag(AddPastEntrySheetTestTags.SHEET).assertIsDisplayed()
    assertTrue(storedEntries().isEmpty())
  }

  @Test
  fun addingAPastEntry_withTheDateAndTimePickers() {
    launchApp()
    openHistory()
    click(HistoryScreenTestTags.ADD_PAST_ENTRY_BUTTON)

    // Yesterday, so that the default noon has certainly gone by. The pickers open on that day.
    click(AddPastEntrySheetTestTags.YESTERDAY_CHIP)
    click(AddPastEntrySheetTestTags.DATE_BUTTON)
    clickText("OK")
    click(AddPastEntrySheetTestTags.TIME_BUTTON)
    clickText("OK")
    click(AddPastEntrySheetTestTags.ADD_BUTTON)

    composeRule.onNodeWithText("Entry added").assertIsDisplayed()
    val added = storedEntries().single()
    assertEquals(
        today.minusDays(1).atTime(DEFAULT_ENTRY_TIME),
        Instant.ofEpochMilli(added.timestampEpochMilli).atZone(zone).toLocalDateTime(),
    )
  }

  @Test
  fun dismissingTheSheet_addsNothing() {
    launchApp()
    openHistory()

    click(HistoryScreenTestTags.ADD_PAST_ENTRY_BUTTON)
    pressBack()
    composeRule.waitForIdle()

    tag(AddPastEntrySheetTestTags.SHEET).assertDoesNotExist()
    assertTrue(storedEntries().isEmpty())
  }

  // ---------- linking entries to the subscription that covers them ----------

  @Test
  fun entriesWithoutASubscription_canBeLinkedToTheOneThatCoversThem_andUnlinked() {
    seedSubscription(id = "sub-1", expiresInDays = COVERED_DAYS)
    seedEntry(daysAgo = FIRST_UNLINKED_DAYS_AGO)
    seedEntry(daysAgo = PREVIOUS_DAY_DAYS_AGO)
    launchApp()
    openHistory()

    tag(HistoryScreenTestTags.LINK_BANNER).assertIsDisplayed()
    composeRule.onNodeWithText("Some entries aren't linked to a pass").assertIsDisplayed()
    click(HistoryScreenTestTags.LINK_BUTTON)

    composeRule.onNodeWithText("2 entries linked").assertIsDisplayed()
    assertTrue(storedEntries().all { it.subscriptionId == "sub-1" })
    tag(HistoryScreenTestTags.LINK_BANNER).assertDoesNotExist()

    clickText(HistoryScreenTestTags.UNDO_ADD_ACTION)
    assertTrue(storedEntries().all { it.subscriptionId == null })
    tag(HistoryScreenTestTags.LINK_BANNER).assertIsDisplayed()
  }

  @Test
  fun singleUnlinkedEntry_isLinked() {
    seedSubscription(id = "sub-1", expiresInDays = COVERED_DAYS)
    seedEntry(daysAgo = FIRST_UNLINKED_DAYS_AGO)
    launchApp()
    openHistory()

    composeRule.onNodeWithText("Some entries aren't linked to a pass").assertIsDisplayed()
    click(HistoryScreenTestTags.LINK_BUTTON)
    composeRule.onNodeWithText("1 entry linked").assertIsDisplayed()
  }

  // ---------- entry details ----------

  @Test
  fun entryDetails_showTheSwim_theDistanceCanBeEdited_andBackReturnsToHistory() {
    seedSubscription(
        id = "sub-1",
        name = "Season pass",
        maxEntries = PASS_ENTRIES,
        price = PASS_PRICE,
    )
    seedEntry(daysAgo = FIRST_SWIM_DAYS_AGO, subscriptionId = "sub-1", distance = FIRST_SWIM_METERS)
    seedEntry(daysAgo = 1, subscriptionId = "sub-1", distance = SECOND_SWIM_METERS)
    launchApp()
    openHistory()

    // The newer swim is the second one of the pass, the older one the first.
    composeRule.onAllNodesWithTag(HistoryScreenTestTags.ENTRY_ITEM)[0].performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithText("Entry details").assertIsDisplayed()
    unmerged(EntryDetailsScreenTestTags.DATE).assertExists()
    tag(EntryDetailsScreenTestTags.SWIM_DISTANCE).assertTextContains("0.60", substring = true)
    tag(EntryDetailsScreenTestTags.SUBSCRIPTION).assertTextContains("Season pass", substring = true)
    unmerged(EntryDetailsScreenTestTags.COST).assertExists()
    unmerged(EntryDetailsScreenTestTags.SINCE_PREVIOUS).assertExists()

    // Edit the distance: invalid values can't be saved, cancelling changes nothing.
    click(EntryDetailsScreenTestTags.EDIT_BUTTON)
    tag(EntryDetailsScreenTestTags.DISTANCE_FIELD).performTextClearance()
    tag(EntryDetailsScreenTestTags.SAVE_DISTANCE_BUTTON).assertIsNotEnabled()
    tag(EntryDetailsScreenTestTags.DISTANCE_FIELD).performTextInput("0")
    tag(EntryDetailsScreenTestTags.SAVE_DISTANCE_BUTTON).assertIsNotEnabled()
    click(EntryDetailsScreenTestTags.CANCEL_EDIT_BUTTON)
    assertEquals(SECOND_SWIM_METERS, storedEntries().first().swimDistanceMeters)

    click(EntryDetailsScreenTestTags.EDIT_BUTTON)
    tag(EntryDetailsScreenTestTags.DISTANCE_FIELD).performTextClearance()
    tag(EntryDetailsScreenTestTags.DISTANCE_FIELD).performTextInput(EDITED_METERS.toString())
    click(EntryDetailsScreenTestTags.SAVE_DISTANCE_BUTTON)
    assertEquals(EDITED_METERS, storedEntries().first().swimDistanceMeters)
    tag(EntryDetailsScreenTestTags.SWIM_DISTANCE).assertTextContains("0.75", substring = true)

    click(EntryDetailsScreenTestTags.BACK_BUTTON)
    tag(HistoryScreenTestTags.ENTRY_LIST).assertIsDisplayed()
    composeRule.onAllNodesWithText("0.75 km").onFirst().assertIsDisplayed()
  }

  @Test
  fun entryDetails_deletingASwim_asksFirst_thenRemovesItFromHistory() {
    seedEntry(daysAgo = DELETED_SWIM_DAYS_AGO, distance = DELETED_SWIM_METERS)
    seedEntry(daysAgo = KEPT_SWIM_DAYS_AGO, distance = KEPT_SWIM_METERS)
    launchApp()
    openHistory()
    composeRule.onAllNodesWithTag(HistoryScreenTestTags.ENTRY_ITEM)[0].performClick()
    composeRule.waitForIdle()

    click(EntryDetailsScreenTestTags.DELETE_BUTTON)
    composeRule.onNodeWithText("Delete this swim?").assertIsDisplayed()
    click(EntryDetailsScreenTestTags.CANCEL_DELETE_BUTTON)
    assertEquals(BOTH_ENTRIES, storedEntries().size)

    click(EntryDetailsScreenTestTags.DELETE_BUTTON)
    click(EntryDetailsScreenTestTags.CONFIRM_DELETE_BUTTON)

    assertEquals(listOf(KEPT_SWIM_METERS), storedEntries().map { it.swimDistanceMeters })
    tag(HistoryScreenTestTags.ENTRY_LIST).assertIsDisplayed()
    composeRule.onAllNodesWithTag(HistoryScreenTestTags.ENTRY_ITEM).assertCountEquals(1)
  }

  @Test
  fun entryDetails_ofASwimThatNoLongerExists_saysSo() {
    val entry = seedEntry(daysAgo = DELETED_SWIM_DAYS_AGO, distance = DELETED_SWIM_METERS)
    launchApp()
    openHistory()
    click(HistoryScreenTestTags.ENTRY_ITEM)
    unmerged(EntryDetailsScreenTestTags.DATE).assertExists()

    // It is deleted from elsewhere (another device) while it is open.
    runBlocking { EntryRepositoryFirestore(store).deleteEntry(entry) }
    composeRule.waitForIdle()

    tag(EntryDetailsScreenTestTags.NOT_FOUND_MESSAGE).assertIsDisplayed()
    tag(EntryDetailsScreenTestTags.DELETE_BUTTON).assertDoesNotExist()
  }

  @Test
  fun pickingADayWithoutAVisit_namesItRelativeToToday() {
    seedEntry(daysAgo = OLD_ENTRY_DAYS_AGO)
    launchApp()
    openHistory()
    expandCalendar()

    pickDayInMonthCalendar(today.minusDays(1))
    composeRule.onNodeWithText("No visit on Yesterday").assertIsDisplayed()

    // Another pick replaces the message that is still on screen.
    val earlier = today.minusDays(EARLIER_PICK_DAYS_AGO)
    pickDayInMonthCalendar(earlier)
    val pattern = if (earlier.year == today.year) "EEEE, MMM d" else "EEEE, MMM d, yyyy"
    val expected = earlier.format(DateTimeFormatter.ofPattern(pattern, Locale.US))
    composeRule.onNodeWithText("No visit on $expected").assertIsDisplayed()
  }

  @Test
  fun pickingADayOfAnotherYear_namesItWithItsYear() {
    val visit = today.minusYears(1).withDayOfMonth(LAST_YEAR_DAY)
    seedEntry(daysAgoOf(visit))
    launchApp()
    openHistory()
    expandCalendar()

    click(MonthCalendarTestTags.ZOOM_OUT)
    click(YearCalendarTestTags.PREVIOUS)
    click(YearCalendarTestTags.month(YearMonth.from(visit)))
    val other = visit.withDayOfMonth(OTHER_DAY)
    click(MonthCalendarTestTags.day(other))

    val expected = other.format(DateTimeFormatter.ofPattern("EEEE, MMM d, yyyy", Locale.US))
    composeRule.onNodeWithText("No visit on $expected").assertIsDisplayed()
  }

  @Test
  fun linkingAfterAdding_replacesTheAddedSnackbarWithTheLinkedOne() {
    seedSubscription(id = "sub-1", expiresInDays = COVERED_DAYS)
    seedEntry(daysAgo = FIRST_UNLINKED_DAYS_AGO)
    launchApp()
    openHistory()

    addYesterdayAtNoon()
    composeRule.onNodeWithText("Entry added").assertIsDisplayed()
    click(HistoryScreenTestTags.LINK_BUTTON)

    composeRule.onNodeWithText("1 entry linked").assertIsDisplayed()
    assertEquals(BOTH_ENTRIES, storedEntries().size)
  }

  @Test
  fun addingAfterLinking_replacesTheLinkedSnackbarWithTheAddedOne() {
    seedSubscription(id = "sub-1", expiresInDays = COVERED_DAYS)
    seedEntry(daysAgo = FIRST_UNLINKED_DAYS_AGO)
    launchApp()
    openHistory()

    click(HistoryScreenTestTags.LINK_BUTTON)
    composeRule.onNodeWithText("1 entry linked").assertIsDisplayed()
    addYesterdayAtNoon()

    composeRule.onNodeWithText("Entry added").assertIsDisplayed()
    assertEquals(BOTH_ENTRIES, storedEntries().size)
  }

  @Test
  fun longHistory_scrollsAway_andTheAddButtonCollapsesToItsIcon() {
    repeat(LONG_HISTORY_SIZE) { seedEntry(daysAgo = (it * LONG_HISTORY_DAY_GAP).toLong()) }
    launchApp()
    openHistory()
    val fabLabel = hasText("Add past entry")
    composeRule.onNode(fabLabel, useUnmergedTree = true).assertExists()

    tag(HistoryScreenTestTags.ENTRY_LIST).performScrollToIndex(LONG_HISTORY_SCROLL_INDEX)
    composeRule.waitForIdle()

    composeRule.onAllNodes(fabLabel, useUnmergedTree = true).assertCountEquals(0)
    tag(HistoryScreenTestTags.ADD_PAST_ENTRY_BUTTON).assertIsDisplayed()
  }

  @Test
  fun entryDetails_wordTheTimeSincePreviousSwim_andNumberTheSwims() {
    seedEntry(daysAgo = SAME_DAY_DAYS_AGO, minutesEarlier = 1)
    seedEntry(daysAgo = SAME_DAY_DAYS_AGO)
    seedEntry(daysAgo = PREVIOUS_DAY_DAYS_AGO)
    launchApp()
    openHistory()

    // Newest first: one day after the previous, then the same day, then the first swim.
    val items = composeRule.onAllNodesWithTag(HistoryScreenTestTags.ENTRY_ITEM)
    items[0].performClick()
    composeRule.waitForIdle()
    tag(EntryDetailsScreenTestTags.SINCE_PREVIOUS).assertTextContains("1 day", substring = true)
    click(EntryDetailsScreenTestTags.BACK_BUTTON)

    composeRule.onAllNodesWithTag(HistoryScreenTestTags.ENTRY_ITEM)[1].performClick()
    composeRule.waitForIdle()
    tag(EntryDetailsScreenTestTags.SINCE_PREVIOUS).assertTextContains("Same day", substring = true)
    click(EntryDetailsScreenTestTags.BACK_BUTTON)

    composeRule.onAllNodesWithTag(HistoryScreenTestTags.ENTRY_ITEM)[FIRST_SWIM_ROW].performClick()
    composeRule.waitForIdle()
    tag(EntryDetailsScreenTestTags.SINCE_PREVIOUS)
        .assertTextContains("First swim", substring = true)
  }
}
