package com.github.se.pooltrack.ui.history.heatmap

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.github.se.pooltrack.ui.components.DayDotState
import com.github.se.pooltrack.ui.components.PoolDayDot
import com.github.se.pooltrack.ui.history.heatmap.month.MonthDay
import com.github.se.pooltrack.ui.history.heatmap.month.buildWeekStrip
import com.github.se.pooltrack.ui.theme.poolColors
import com.github.se.pooltrack.ui.theme.spacing
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

object WeekStripTestTags {
  const val STRIP = "WeekStrip"

  fun day(date: LocalDate) = "WeekStripDay_$date"
}

/**
 * The current week as one row of seven round days, filled for the days the user went. It is the
 * compact stand-in for the month calendar: one glance answers "did I swim this week?".
 *
 * @param countsByDay Entries per day, see [entryCountsByDay].
 * @param today The current day, marked with a ring; later days can't be tapped.
 * @param selectedDate The highlighted day, if any.
 * @param onDayClick Called with the tapped day.
 */
@Composable
fun WeekStrip(
    countsByDay: Map<LocalDate, Int>,
    today: LocalDate,
    selectedDate: LocalDate?,
    onDayClick: (LocalDate) -> Unit,
    firstDayOfWeek: DayOfWeek,
    modifier: Modifier = Modifier,
    locale: Locale = Locale.getDefault(),
) {
  val days =
      remember(countsByDay, today, firstDayOfWeek) {
        buildWeekStrip(today, countsByDay, firstDayOfWeek)
      }
  Row(
      modifier = modifier.fillMaxWidth().testTag(WeekStripTestTags.STRIP),
      horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    days.forEach { day ->
      WeekStripDay(
          day = day,
          selected = day.date == selectedDate,
          letter = day.date.dayOfWeek.getDisplayName(TextStyle.NARROW, locale),
          onClick = { onDayClick(day.date) },
      )
    }
  }
}

/**
 * One day of the strip, as in the Figma `Week strip`: a 34 dot above the weekday letter. A day with
 * entries is a filled disc with a check, today a gold ring around a dot, an empty past day a quiet
 * disc and a coming day a thin ring (see [PoolDayDot]).
 */
@Composable
private fun WeekStripDay(day: MonthDay, selected: Boolean, letter: String, onClick: () -> Unit) {
  val scheme = MaterialTheme.colorScheme
  val pool = MaterialTheme.poolColors
  val state =
      when {
        day.count > 0 -> if (day.isToday) DayDotState.DoneToday else DayDotState.Done
        day.isToday -> DayDotState.Today
        day.isFuture -> DayDotState.Future
        else -> DayDotState.Missed
      }
  val description =
      when (day.count) {
        0 -> "${day.date}: no entries"
        1 -> "${day.date}: 1 entry"
        else -> "${day.date}: ${day.count} entries"
      }
  Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.s6),
      modifier =
          Modifier.then(if (day.isFuture) Modifier else Modifier.clickable(onClick = onClick))
              .semantics { contentDescription = description }
              .testTag(WeekStripTestTags.day(day.date)),
  ) {
    PoolDayDot(state, ring = scheme.onSurface.takeIf { selected })
    Text(
        text = letter,
        style = MaterialTheme.typography.labelMedium,
        color = if (day.isToday) pool.highlightStrong else scheme.onSurfaceVariant,
    )
  }
}
