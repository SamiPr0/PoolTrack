package com.github.se.pooltrack.e2e

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pinch
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import com.github.se.pooltrack.model.entry.EntryRepositoryFirestore
import com.github.se.pooltrack.ui.entry.EntryDetailsScreenTestTags
import com.github.se.pooltrack.ui.history.HistoryScreenTestTags
import com.github.se.pooltrack.ui.history.entry.AddPastEntrySheetTestTags
import com.github.se.pooltrack.ui.history.heatmap.HistoryOverviewTestTags
import com.github.se.pooltrack.ui.history.heatmap.HistoryWeekStripTestTags
import com.github.se.pooltrack.ui.history.heatmap.month.MonthCalendarTestTags
import com.github.se.pooltrack.ui.history.heatmap.year.YearCalendarTestTags
import com.github.se.pooltrack.ui.navigation.NavigationTestTags
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters
import java.util.Locale
import kotlin.math.abs
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** The History tab: weeks, the calendar overview, back-filling entries, and entry details. */
class HistoryFlowTest : EndToEndTest() {

  private fun openHistory() {
    click(NavigationTestTags.HISTORY_TAB)
  }

  private fun daysAgoOf(day: LocalDate): Long = today.toEpochDay() - day.toEpochDay()

  private fun expandCalendar() {
    click(HistoryOverviewTestTags.TOGGLE)
    composeRule.waitForIdle()
  }

  // ---------- empty and listed ----------

  @Test
  fun emptyHistory_saysSo_andStillOffersToAddAPastEntry() {
    launchApp()
    openHistory()

    tag(HistoryScreenTestTags.EMPTY_MESSAGE).assertIsDisplayed()
    tag(HistoryOverviewTestTags.CARD).assertDoesNotExist()
    tag(HistoryScreenTestTags.ADD_PAST_ENTRY_BUTTON).assertIsDisplayed()
  }

  @Test
  fun entries_areGroupedInWeeksStartingOnMonday_mostRecentFirst() {
    // A Sunday and the Monday after it fall in two different weeks, a Monday and its Sunday in one.
    val lastSunday = today.with(TemporalAdjusters.previous(DayOfWeek.SUNDAY)).minusWeeks(2)
    val monday = lastSunday.plusDays(1)
    val nextSunday = monday.plusDays(6)
    listOf(lastSunday, monday, nextSunday).forEach { day -> seedEntry(daysAgoOf(day)) }
    seedEntry(daysAgo = 0, minutesEarlier = 2, distance = 1200)
    seedEntry(daysAgo = 0, minutesEarlier = 1, distance = 300, durationMillis = 72 * MINUTE_MILLIS)
    launchApp()
    openHistory()

    // This week (2 visits), the week of the Monday (2 visits), the week of the Sunday (1 visit).
    tag(HistoryScreenTestTags.ENTRY_LIST).assertIsDisplayed()
    composeRule.onAllNodesWithTag(HistoryScreenTestTags.WEEK_HEADER).assertCountEquals(3)
    composeRule.onNodeWithText("This week").assertIsDisplayed()
    composeRule
        .onNode(
            hasTestTag(HistoryScreenTestTags.WEEK_HEADER) and hasAnyDescendant(hasText("1.5 km"))
        )
        .assertExists()
    composeRule.onNodeWithText("1.20 km").assertIsDisplayed()
    composeRule.onNodeWithText("1 h 12 min", substring = true).assertIsDisplayed()
  }

  // ---------- the calendar overview ----------

  @Test
  fun weekStrip_pickingADayWithoutAVisit_saysSo_andOneWithAVisitKeepsTheList() {
    seedEntry(daysAgo = 40)
    launchApp()
    openHistory()

    click(HistoryWeekStripTestTags.day(today))
    composeRule.onNodeWithText("No visit on Today").assertIsDisplayed()
    // The picked row would be highlighted, but there is none: the list keeps its entry.
    composeRule.onAllNodesWithTag(HistoryScreenTestTags.ENTRY_ITEM).assertCountEquals(1)
  }

  @Test
  fun monthCalendar_buttonsAndSwipesChangeTheMonth() {
    val older = today.minusMonths(2).withDayOfMonth(12)
    seedEntry(daysAgoOf(older))
    seedEntry(daysAgo = 0)
    launchApp()
    openHistory()
    expandCalendar()

    val thisMonthTitle = textOf(MonthCalendarTestTags.TITLE)
    click(MonthCalendarTestTags.PREVIOUS)
    val previousTitle = textOf(MonthCalendarTestTags.TITLE)
    assertTrue(thisMonthTitle != previousTitle)
    click(MonthCalendarTestTags.PREVIOUS)

    // The month of the old entry: tapping its day highlights and scrolls to its row.
    click(MonthCalendarTestTags.day(older))
    composeRule.onAllNodesWithTag(HistoryScreenTestTags.ENTRY_ITEM).assertCountEquals(2)

    click(MonthCalendarTestTags.NEXT)
    assertEquals(previousTitle, textOf(MonthCalendarTestTags.TITLE))
    tag(MonthCalendarTestTags.CALENDAR).performTouchInput { swipeLeft() }
    composeRule.waitForIdle()
    assertEquals(thisMonthTitle, textOf(MonthCalendarTestTags.TITLE))
    tag(MonthCalendarTestTags.CALENDAR).performTouchInput { swipeRight() }
    composeRule.waitForIdle()
    assertEquals(previousTitle, textOf(MonthCalendarTestTags.TITLE))
  }

  @Test
  fun yearCalendar_showsEveryYearOfHistory_andReturnsToTheTappedMonth() {
    val lastYear = today.minusYears(1).withMonth(3).withDayOfMonth(8)
    seedEntry(daysAgoOf(lastYear))
    seedEntry(daysAgo = 0)
    launchApp()
    openHistory()
    expandCalendar()

    // Zoom out with the "< year" button, page to last year with the arrows, pick March.
    click(MonthCalendarTestTags.ZOOM_OUT)
    tag(YearCalendarTestTags.CALENDAR).assertIsDisplayed()
    val thisYear = textOf(YearCalendarTestTags.TITLE)
    click(YearCalendarTestTags.PREVIOUS)
    val lastYearTitle = textOf(YearCalendarTestTags.TITLE)
    assertTrue(thisYear != lastYearTitle)
    click(YearCalendarTestTags.NEXT)
    assertEquals(thisYear, textOf(YearCalendarTestTags.TITLE))
    click(YearCalendarTestTags.PREVIOUS)
    click(YearCalendarTestTags.month(YearMonth.from(lastYear)))

    tag(MonthCalendarTestTags.CALENDAR).assertIsDisplayed()
    click(MonthCalendarTestTags.day(lastYear))
    composeRule.onAllNodesWithTag(HistoryScreenTestTags.ENTRY_ITEM).assertCountEquals(2)
  }

  @Test
  fun pinchingTheCalendar_zoomsOutToTheYear_andBackIn() {
    seedEntry(daysAgo = 0)
    launchApp()
    openHistory()
    expandCalendar()

    tag(MonthCalendarTestTags.CALENDAR).performTouchInput {
      pinch(
          start0 = Offset(centerX - 10, centerY),
          end0 = Offset(centerX - 90, centerY),
          start1 = Offset(centerX + 10, centerY),
          end1 = Offset(centerX + 90, centerY),
      )
    }
    composeRule.waitForIdle()
    // Spreading the fingers is a zoom in, which on the month calendar changes nothing.
    tag(MonthCalendarTestTags.CALENDAR).assertIsDisplayed()

    tag(MonthCalendarTestTags.CALENDAR).performTouchInput {
      pinch(
          start0 = Offset(centerX - 90, centerY),
          end0 = Offset(centerX - 10, centerY),
          start1 = Offset(centerX + 90, centerY),
          end1 = Offset(centerX + 10, centerY),
      )
    }
    composeRule.waitForIdle()
    tag(YearCalendarTestTags.CALENDAR).assertIsDisplayed()

    tag(YearCalendarTestTags.CALENDAR).performTouchInput {
      pinch(
          start0 = Offset(centerX - 10, centerY),
          end0 = Offset(centerX - 90, centerY),
          start1 = Offset(centerX + 10, centerY),
          end1 = Offset(centerX + 90, centerY),
      )
    }
    composeRule.waitForIdle()
    tag(MonthCalendarTestTags.CALENDAR).assertIsDisplayed()
  }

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
    seedSubscription(id = "sub-1", expiresInDays = 200)
    seedEntry(daysAgo = 3)
    seedEntry(daysAgo = 4)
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
    seedSubscription(id = "sub-1", expiresInDays = 200)
    seedEntry(daysAgo = 3)
    launchApp()
    openHistory()

    composeRule.onNodeWithText("Some entries aren't linked to a pass").assertIsDisplayed()
    click(HistoryScreenTestTags.LINK_BUTTON)
    composeRule.onNodeWithText("1 entry linked").assertIsDisplayed()
  }

  // ---------- entry details ----------

  @Test
  fun entryDetails_showTheSwim_theDistanceCanBeEdited_andBackReturnsToHistory() {
    seedSubscription(id = "sub-1", name = "Season pass", maxEntries = 10, price = 50.0)
    seedEntry(daysAgo = 8, subscriptionId = "sub-1", distance = 500)
    seedEntry(daysAgo = 1, subscriptionId = "sub-1", distance = 600, durationMillis = 45 * 60_000L)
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
    assertEquals(600, storedEntries().first().swimDistanceMeters)

    click(EntryDetailsScreenTestTags.EDIT_BUTTON)
    tag(EntryDetailsScreenTestTags.DISTANCE_FIELD).performTextClearance()
    tag(EntryDetailsScreenTestTags.DISTANCE_FIELD).performTextInput("750")
    click(EntryDetailsScreenTestTags.SAVE_DISTANCE_BUTTON)
    assertEquals(750, storedEntries().first().swimDistanceMeters)
    tag(EntryDetailsScreenTestTags.SWIM_DISTANCE).assertTextContains("0.75", substring = true)

    click(EntryDetailsScreenTestTags.BACK_BUTTON)
    tag(HistoryScreenTestTags.ENTRY_LIST).assertIsDisplayed()
    composeRule.onAllNodesWithText("0.75 km").onFirst().assertIsDisplayed()
  }

  @Test
  fun entryDetails_deletingASwim_asksFirst_thenRemovesItFromHistory() {
    seedEntry(daysAgo = 2, distance = 400)
    seedEntry(daysAgo = 5, distance = 900)
    launchApp()
    openHistory()
    composeRule.onAllNodesWithTag(HistoryScreenTestTags.ENTRY_ITEM)[0].performClick()
    composeRule.waitForIdle()

    click(EntryDetailsScreenTestTags.DELETE_BUTTON)
    composeRule.onNodeWithText("Delete this swim?").assertIsDisplayed()
    click(EntryDetailsScreenTestTags.CANCEL_DELETE_BUTTON)
    assertEquals(2, storedEntries().size)

    click(EntryDetailsScreenTestTags.DELETE_BUTTON)
    click(EntryDetailsScreenTestTags.CONFIRM_DELETE_BUTTON)

    assertEquals(listOf(900), storedEntries().map { it.swimDistanceMeters })
    tag(HistoryScreenTestTags.ENTRY_LIST).assertIsDisplayed()
    composeRule.onAllNodesWithTag(HistoryScreenTestTags.ENTRY_ITEM).assertCountEquals(1)
  }

  @Test
  fun entryDetails_ofASwimThatNoLongerExists_saysSo() {
    val entry = seedEntry(daysAgo = 2, distance = 400)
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

  // ---------- naming the days picked in the calendar ----------

  /** The month the expanded month calendar is showing; it opens on the current one. */
  private var shownMonth: YearMonth = YearMonth.from(today)

  /**
   * Shows the month of [day] in the expanded month calendar, then taps [day]. The calendar keeps
   * its month between picks, so it moves from the month it shows (on the 1st, two picks cross
   * months).
   */
  private fun pickDayInMonthCalendar(day: LocalDate) {
    val target = YearMonth.from(day)
    val months = ChronoUnit.MONTHS.between(target, shownMonth)
    val step = if (months > 0) MonthCalendarTestTags.PREVIOUS else MonthCalendarTestTags.NEXT
    repeat(abs(months).toInt()) { click(step) }
    shownMonth = target
    click(MonthCalendarTestTags.day(day))
  }

  @Test
  fun pickingADayWithoutAVisit_namesItRelativeToToday() {
    seedEntry(daysAgo = 40)
    launchApp()
    openHistory()
    expandCalendar()

    pickDayInMonthCalendar(today.minusDays(1))
    composeRule.onNodeWithText("No visit on Yesterday").assertIsDisplayed()

    // Another pick replaces the message that is still on screen.
    val earlier = today.minusDays(3)
    pickDayInMonthCalendar(earlier)
    val pattern = if (earlier.year == today.year) "EEEE, MMM d" else "EEEE, MMM d, yyyy"
    val expected = earlier.format(DateTimeFormatter.ofPattern(pattern, Locale.US))
    composeRule.onNodeWithText("No visit on $expected").assertIsDisplayed()
  }

  @Test
  fun pickingADayOfAnotherYear_namesItWithItsYear() {
    val visit = today.minusYears(1).withDayOfMonth(15)
    seedEntry(daysAgoOf(visit))
    launchApp()
    openHistory()
    expandCalendar()

    click(MonthCalendarTestTags.ZOOM_OUT)
    click(YearCalendarTestTags.PREVIOUS)
    click(YearCalendarTestTags.month(YearMonth.from(visit)))
    val other = visit.withDayOfMonth(16)
    click(MonthCalendarTestTags.day(other))

    val expected = other.format(DateTimeFormatter.ofPattern("EEEE, MMM d, yyyy", Locale.US))
    composeRule.onNodeWithText("No visit on $expected").assertIsDisplayed()
  }

  // ---------- snackbars and the list ----------

  private fun addYesterdayAtNoon() {
    click(HistoryScreenTestTags.ADD_PAST_ENTRY_BUTTON)
    click(AddPastEntrySheetTestTags.YESTERDAY_CHIP)
    click(AddPastEntrySheetTestTags.ADD_BUTTON)
  }

  @Test
  fun linkingAfterAdding_replacesTheAddedSnackbarWithTheLinkedOne() {
    seedSubscription(id = "sub-1", expiresInDays = 200)
    seedEntry(daysAgo = 3)
    launchApp()
    openHistory()

    addYesterdayAtNoon()
    composeRule.onNodeWithText("Entry added").assertIsDisplayed()
    click(HistoryScreenTestTags.LINK_BUTTON)

    composeRule.onNodeWithText("1 entry linked").assertIsDisplayed()
    assertEquals(2, storedEntries().size)
  }

  @Test
  fun addingAfterLinking_replacesTheLinkedSnackbarWithTheAddedOne() {
    seedSubscription(id = "sub-1", expiresInDays = 200)
    seedEntry(daysAgo = 3)
    launchApp()
    openHistory()

    click(HistoryScreenTestTags.LINK_BUTTON)
    composeRule.onNodeWithText("1 entry linked").assertIsDisplayed()
    addYesterdayAtNoon()

    composeRule.onNodeWithText("Entry added").assertIsDisplayed()
    assertEquals(2, storedEntries().size)
  }

  @Test
  fun longHistory_scrollsAway_andTheAddButtonCollapsesToItsIcon() {
    repeat(LONG_HISTORY_SIZE) { seedEntry(daysAgo = (it * 3).toLong()) }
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
    seedEntry(daysAgo = 5, minutesEarlier = 1)
    seedEntry(daysAgo = 5)
    seedEntry(daysAgo = 4)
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

    composeRule.onAllNodesWithTag(HistoryScreenTestTags.ENTRY_ITEM)[2].performClick()
    composeRule.waitForIdle()
    tag(EntryDetailsScreenTestTags.SINCE_PREVIOUS)
        .assertTextContains("First swim", substring = true)
  }

  private companion object {
    /** The time of day the sheet proposes. */
    val DEFAULT_ENTRY_TIME: LocalTime = LocalTime.NOON

    const val MINUTE_MILLIS = 60_000L
    const val LONG_HISTORY_SIZE = 40
    const val LONG_HISTORY_SCROLL_INDEX = 30
  }
}
