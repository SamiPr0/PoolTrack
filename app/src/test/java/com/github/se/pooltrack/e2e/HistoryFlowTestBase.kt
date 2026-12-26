// Co-authored-by: Claude Sonnet 5.6 <noreply@anthropic.com>

package com.github.se.pooltrack.e2e

import com.github.se.pooltrack.ui.history.HistoryScreenTestTags
import com.github.se.pooltrack.ui.history.entry.AddPastEntrySheetTestTags
import com.github.se.pooltrack.ui.history.heatmap.HistoryOverviewTestTags
import com.github.se.pooltrack.ui.history.heatmap.month.MonthCalendarTestTags
import com.github.se.pooltrack.ui.navigation.NavigationTestTags
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.temporal.ChronoUnit
import kotlin.math.abs

/** What [HistoryFlowTest] and [HistoryEntryFlowTest] share. */
abstract class HistoryFlowTestBase : EndToEndTest() {

  protected fun openHistory() {
    click(NavigationTestTags.HISTORY_TAB)
  }

  protected fun daysAgoOf(day: LocalDate): Long = today.toEpochDay() - day.toEpochDay()

  protected fun expandCalendar() {
    click(HistoryOverviewTestTags.TOGGLE)
    composeRule.waitForIdle()
  }

  // ---------- naming the days picked in the calendar ----------

  /** The month the expanded month calendar is showing; it opens on the current one. */
  protected var shownMonth: YearMonth = YearMonth.from(today)

  /**
   * Shows the month of [day] in the expanded month calendar, then taps [day]. The calendar keeps
   * its month between picks, so it moves from the month it shows (on the 1st, two picks cross
   * months).
   */
  protected fun pickDayInMonthCalendar(day: LocalDate) {
    val target = YearMonth.from(day)
    val months = ChronoUnit.MONTHS.between(target, shownMonth)
    val step = if (months > 0) MonthCalendarTestTags.PREVIOUS else MonthCalendarTestTags.NEXT
    repeat(abs(months).toInt()) { click(step) }
    shownMonth = target
    click(MonthCalendarTestTags.day(day))
  }

  // ---------- snackbars and the list ----------

  protected fun addYesterdayAtNoon() {
    click(HistoryScreenTestTags.ADD_PAST_ENTRY_BUTTON)
    click(AddPastEntrySheetTestTags.YESTERDAY_CHIP)
    click(AddPastEntrySheetTestTags.ADD_BUTTON)
  }

  protected companion object {
    /** The time of day the sheet proposes. */
    val DEFAULT_ENTRY_TIME: LocalTime = LocalTime.NOON

    const val LONG_HISTORY_SIZE = 40
    const val LONG_HISTORY_SCROLL_INDEX = 30
  }
}
