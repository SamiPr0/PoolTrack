package com.github.se.pooltrack.ui.history.heatmap

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.history.heatmap.month.MonthDay
import com.github.se.pooltrack.ui.history.heatmap.month.buildWeekStrip
import com.github.se.pooltrack.ui.theme.PoolDimens
import com.github.se.pooltrack.ui.theme.poolColors
import com.github.se.pooltrack.ui.theme.spacing
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.TextStyle

object HistoryWeekStripTestTags {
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
fun HistoryWeekStrip(
    countsByDay: Map<LocalDate, Int>,
    today: LocalDate,
    selectedDate: LocalDate?,
    onDayClick: (LocalDate) -> Unit,
    firstDayOfWeek: DayOfWeek,
    modifier: Modifier = Modifier,
) {
  val locale = LocalLocale.current.platformLocale
  val days =
      remember(countsByDay, today, firstDayOfWeek) {
        buildWeekStrip(today, countsByDay, firstDayOfWeek)
      }
  Row(
      modifier = modifier.fillMaxWidth().testTag(HistoryWeekStripTestTags.STRIP),
      horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    days.forEach { day ->
      HistoryWeekStripDay(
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
 * disc and a coming day a thin ring.
 */
@Composable
private fun HistoryWeekStripDay(
    day: MonthDay,
    selected: Boolean,
    letter: String,
    onClick: () -> Unit,
) {
  val scheme = MaterialTheme.colorScheme
  val pool = MaterialTheme.poolColors
  val done = day.count > 0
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
              .testTag(HistoryWeekStripTestTags.day(day.date)),
  ) {
    Box(
        contentAlignment = Alignment.Center,
        modifier =
            Modifier.size(DOT_SIZE)
                .clip(CircleShape)
                .then(
                    when {
                      done -> Modifier.background(scheme.primary)
                      day.isFuture ->
                          Modifier.border(
                              PoolDimens.BorderStrong,
                              scheme.outlineVariant,
                              CircleShape,
                          )
                      else -> Modifier.background(scheme.surfaceContainerHigh)
                    }
                )
                .then(
                    when {
                      selected -> Modifier.border(RING_WIDTH, scheme.onSurface, CircleShape)
                      day.isToday -> Modifier.border(RING_WIDTH, pool.highlightStrong, CircleShape)
                      else -> Modifier
                    }
                ),
    ) {
      when {
        done ->
            Icon(
                Icons.Filled.Check,
                null,
                tint = scheme.onPrimary,
                modifier = Modifier.size(CHECK_SIZE),
            )
        day.isToday ->
            Box(Modifier.size(TODAY_DOT_SIZE).background(pool.highlightStrong, CircleShape))
      }
    }
    Text(
        text = letter,
        style = MaterialTheme.typography.labelMedium,
        color = if (day.isToday) pool.highlightStrong else scheme.onSurfaceVariant,
    )
  }
}

private val DOT_SIZE = 34.dp

/** The outline of today and of the picked day. */
private val RING_WIDTH = 2.dp

/** The check in a day with entries. */
private val CHECK_SIZE = 20.dp

/** The dot inside today's ring. */
private val TODAY_DOT_SIZE = 8.dp
