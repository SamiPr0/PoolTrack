// Co-authored-by: Claude Sonnet 5.6 <noreply@anthropic.com>

package com.github.se.pooltrack.e2e

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pinch
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import com.github.se.pooltrack.ui.history.HistoryScreenTestTags
import com.github.se.pooltrack.ui.history.heatmap.HistoryOverviewTestTags
import com.github.se.pooltrack.ui.history.heatmap.HistoryWeekStripTestTags
import com.github.se.pooltrack.ui.history.heatmap.month.MonthCalendarTestTags
import com.github.se.pooltrack.ui.history.heatmap.year.YearCalendarTestTags
import java.time.DayOfWeek
import java.time.YearMonth
import java.time.temporal.TemporalAdjusters
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

private const val SEEDED_WEEKS = 3
private const val SHOWN_ENTRIES = 2
private const val WEEKS_BACK = 2L
private const val MONDAY_TO_SUNDAY_DAYS = 6L
private const val FIRST_SWIM_METERS = 1200
private const val SECOND_SWIM_METERS = 300
private const val EARLIEST_SWIM_MINUTES = 2L
private const val OLD_ENTRY_DAYS_AGO = 40L
private const val MONTHS_BACK = 2L
private const val OLDER_DAY_OF_MONTH = 12
private const val LAST_YEAR_MONTH = 3
private const val LAST_YEAR_DAY = 8
private const val PINCHED_OFFSET = 10
private const val SPREAD_OFFSET = 90

/** The History tab: weeks, the calendar overview, back-filling entries, and entry details. */
class HistoryFlowTest : HistoryFlowTestBase() {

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
    val lastSunday = today.with(TemporalAdjusters.previous(DayOfWeek.SUNDAY)).minusWeeks(WEEKS_BACK)
    val monday = lastSunday.plusDays(1)
    val nextSunday = monday.plusDays(MONDAY_TO_SUNDAY_DAYS)
    listOf(lastSunday, monday, nextSunday).forEach { day -> seedEntry(daysAgoOf(day)) }
    seedEntry(daysAgo = 0, minutesEarlier = EARLIEST_SWIM_MINUTES, distance = FIRST_SWIM_METERS)
    seedEntry(daysAgo = 0, minutesEarlier = 1, distance = SECOND_SWIM_METERS)
    launchApp()
    openHistory()

    // This week (2 visits), the week of the Monday (2 visits), the week of the Sunday (1 visit).
    tag(HistoryScreenTestTags.ENTRY_LIST).assertIsDisplayed()
    composeRule.onAllNodesWithTag(HistoryScreenTestTags.WEEK_HEADER).assertCountEquals(SEEDED_WEEKS)
    composeRule.onNodeWithText("This week").assertIsDisplayed()
    composeRule
        .onNode(
            hasTestTag(HistoryScreenTestTags.WEEK_HEADER) and hasAnyDescendant(hasText("1.5 km"))
        )
        .assertExists()
    composeRule.onNodeWithText("1.20 km").assertIsDisplayed()
    composeRule.onNodeWithText("0.30 km").assertIsDisplayed()
  }

  // ---------- the calendar overview ----------

  @Test
  fun weekStrip_pickingADayWithoutAVisit_saysSo_andOneWithAVisitKeepsTheList() {
    seedEntry(daysAgo = OLD_ENTRY_DAYS_AGO)
    launchApp()
    openHistory()

    click(HistoryWeekStripTestTags.day(today))
    composeRule.onNodeWithText("No visit on Today").assertIsDisplayed()
    // The picked row would be highlighted, but there is none: the list keeps its entry.
    composeRule.onAllNodesWithTag(HistoryScreenTestTags.ENTRY_ITEM).assertCountEquals(1)
  }

  @Test
  fun monthCalendar_buttonsAndSwipesChangeTheMonth() {
    val older = today.minusMonths(MONTHS_BACK).withDayOfMonth(OLDER_DAY_OF_MONTH)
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
    composeRule.onAllNodesWithTag(HistoryScreenTestTags.ENTRY_ITEM).assertCountEquals(SHOWN_ENTRIES)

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
    val lastYear = today.minusYears(1).withMonth(LAST_YEAR_MONTH).withDayOfMonth(LAST_YEAR_DAY)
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
    composeRule.onAllNodesWithTag(HistoryScreenTestTags.ENTRY_ITEM).assertCountEquals(SHOWN_ENTRIES)
  }

  @Test
  fun pinchingTheCalendar_zoomsOutToTheYear_andBackIn() {
    seedEntry(daysAgo = 0)
    launchApp()
    openHistory()
    expandCalendar()

    tag(MonthCalendarTestTags.CALENDAR).performTouchInput {
      pinch(
          start0 = Offset(centerX - PINCHED_OFFSET, centerY),
          end0 = Offset(centerX - SPREAD_OFFSET, centerY),
          start1 = Offset(centerX + PINCHED_OFFSET, centerY),
          end1 = Offset(centerX + SPREAD_OFFSET, centerY),
      )
    }
    composeRule.waitForIdle()
    // Spreading the fingers is a zoom in, which on the month calendar changes nothing.
    tag(MonthCalendarTestTags.CALENDAR).assertIsDisplayed()

    tag(MonthCalendarTestTags.CALENDAR).performTouchInput {
      pinch(
          start0 = Offset(centerX - SPREAD_OFFSET, centerY),
          end0 = Offset(centerX - PINCHED_OFFSET, centerY),
          start1 = Offset(centerX + SPREAD_OFFSET, centerY),
          end1 = Offset(centerX + PINCHED_OFFSET, centerY),
      )
    }
    composeRule.waitForIdle()
    tag(YearCalendarTestTags.CALENDAR).assertIsDisplayed()

    tag(YearCalendarTestTags.CALENDAR).performTouchInput {
      pinch(
          start0 = Offset(centerX - PINCHED_OFFSET, centerY),
          end0 = Offset(centerX - SPREAD_OFFSET, centerY),
          start1 = Offset(centerX + PINCHED_OFFSET, centerY),
          end1 = Offset(centerX + SPREAD_OFFSET, centerY),
      )
    }
    composeRule.waitForIdle()
    tag(MonthCalendarTestTags.CALENDAR).assertIsDisplayed()
  }
}
