package com.github.se.pooltrack.ui.history.heatmap.month

import com.github.se.pooltrack.ui.history.heatmap.DAYS_PER_WEEK
import com.github.se.pooltrack.ui.history.heatmap.MAX_LEVEL
import com.github.se.pooltrack.ui.history.heatmap.entryCountsByDay
import com.github.se.pooltrack.ui.history.heatmap.intensityLevel
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.TemporalAdjusters

/**
 * One day of a [MonthGrid].
 *
 * @property level The intensity step from 0 to [MAX_LEVEL], see [intensityLevel].
 * @property isFuture Whether the day is after today, so nothing can have happened yet.
 */
data class MonthDay(
    val date: LocalDate,
    val count: Int,
    val level: Int,
    val isToday: Boolean,
    val isFuture: Boolean,
)

/**
 * A month laid out like a wall calendar: [weeks] of seven slots each, starting on a given weekday,
 * with `null` for the slots before the 1st and after the last day.
 */
data class MonthGrid(val month: YearMonth, val weeks: List<List<MonthDay?>>) {
  /** Entries confirmed during the month. */
  val visits: Int
    get() = weeks.sumOf { week -> week.sumOf { it?.count ?: 0 } }
}

/**
 * Lays out [month].
 *
 * @param countsByDay Entries per day, see [entryCountsByDay].
 * @param maxCount The busiest day to scale the intensity against; pass the same value for every
 *   month so that colors mean the same thing from one month to the next.
 */
fun buildMonthGrid(
    month: YearMonth,
    countsByDay: Map<LocalDate, Int>,
    today: LocalDate,
    firstDayOfWeek: DayOfWeek = DayOfWeek.MONDAY,
    maxCount: Int = countsByDay.values.maxOrNull() ?: 0,
): MonthGrid {
  val leadingBlanks =
      (month.atDay(1).dayOfWeek.value - firstDayOfWeek.value + DAYS_PER_WEEK) % DAYS_PER_WEEK
  val slots: List<MonthDay?> =
      List(leadingBlanks) { null } +
          (1..month.lengthOfMonth()).map { monthDay(month.atDay(it), countsByDay, today, maxCount) }
  val padded = slots + List((DAYS_PER_WEEK - slots.size % DAYS_PER_WEEK) % DAYS_PER_WEEK) { null }
  return MonthGrid(month, padded.chunked(DAYS_PER_WEEK))
}

/** Every month from [first] to [last], oldest first; just [last] if [first] is after it. */
fun monthsBetween(first: YearMonth, last: YearMonth): List<YearMonth> {
  if (first.isAfter(last)) return listOf(last)
  return generateSequence(first) { it.plusMonths(1) }.takeWhile { !it.isAfter(last) }.toList()
}

/**
 * The seven days of the week containing [today], oldest first, starting on [firstDayOfWeek].
 *
 * @param maxCount The busiest day to scale the intensity against, as for [buildMonthGrid].
 */
fun buildWeekStrip(
    today: LocalDate,
    countsByDay: Map<LocalDate, Int>,
    firstDayOfWeek: DayOfWeek = DayOfWeek.MONDAY,
    maxCount: Int = countsByDay.values.maxOrNull() ?: 0,
): List<MonthDay> {
  val start = today.with(TemporalAdjusters.previousOrSame(firstDayOfWeek))
  return (0 until DAYS_PER_WEEK).map {
    monthDay(start.plusDays(it.toLong()), countsByDay, today, maxCount)
  }
}

private fun monthDay(
    date: LocalDate,
    countsByDay: Map<LocalDate, Int>,
    today: LocalDate,
    maxCount: Int,
): MonthDay {
  val count = countsByDay[date] ?: 0
  return MonthDay(
      date = date,
      count = count,
      level = intensityLevel(count, maxCount),
      isToday = date == today,
      isFuture = date.isAfter(today),
  )
}
