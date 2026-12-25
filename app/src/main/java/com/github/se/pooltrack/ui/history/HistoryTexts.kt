package com.github.se.pooltrack.ui.history

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** "Today", "Yesterday", or a weekday/date, omitting the year unless [day] isn't this year. */
internal fun dayLabel(day: LocalDate, today: LocalDate): String =
    when (day) {
      today -> "Today"
      today.minusDays(1) -> "Yesterday"
      else -> {
        val pattern = if (day.year == today.year) "EEEE, MMM d" else "EEEE, MMM d, yyyy"
        day.format(DateTimeFormatter.ofPattern(pattern, Locale.getDefault()))
      }
    }

/** What the snackbar says after [count] entries were linked to their pass. */
internal fun linkedMessage(count: Int): String =
    if (count == 1) "1 entry linked" else "$count entries linked"
