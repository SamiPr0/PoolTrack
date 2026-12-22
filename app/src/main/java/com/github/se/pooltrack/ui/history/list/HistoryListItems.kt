package com.github.se.pooltrack.ui.history.list

import com.github.se.pooltrack.ui.history.heatmap.DAYS_PER_WEEK
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import java.util.Locale

/** The first day of the week that contains [day], where weeks start on [firstDayOfWeek]. */
internal fun weekStart(day: LocalDate, firstDayOfWeek: DayOfWeek): LocalDate =
    day.with(TemporalAdjusters.previousOrSame(firstDayOfWeek))

/**
 * Names the week starting on [weekStart]: "This week", "Last week", or its dates, e.g. "Oct 5 – 11"
 * or "Sep 28 – Oct 4". The year is added when the week isn't in [today]'s year (and both years when
 * it spans New Year's Eve).
 */
internal fun weekLabel(
    weekStart: LocalDate,
    today: LocalDate,
    firstDayOfWeek: DayOfWeek,
    locale: Locale = Locale.getDefault(),
): String {
  val thisWeek = weekStart(today, firstDayOfWeek)
  if (weekStart == thisWeek) return "This week"
  if (weekStart == thisWeek.minusWeeks(1)) return "Last week"

  val end = weekStart.plusDays(DAYS_PER_WEEK - 1L)
  fun format(date: LocalDate, pattern: String) =
      date.format(DateTimeFormatter.ofPattern(pattern, locale))
  return when {
    weekStart.year != end.year ->
        "${format(weekStart, "MMM d, yyyy")} – ${format(end, "MMM d, yyyy")}"
    else -> {
      val range =
          if (weekStart.month == end.month) "${format(weekStart, "MMM d")} – ${end.dayOfMonth}"
          else "${format(weekStart, "MMM d")} – ${format(end, "MMM d")}"
      if (weekStart.year == today.year) range else "$range, ${weekStart.year}"
    }
  }
}
