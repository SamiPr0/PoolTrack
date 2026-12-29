// Co-authored-by: Claude Sonnet 5.6 <noreply@anthropic.com>
package com.github.se.pooltrack.ui.history.heatmap.month

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.format.formatTotalDistance
import com.github.se.pooltrack.ui.history.heatmap.DAYS_PER_WEEK
import com.github.se.pooltrack.ui.history.heatmap.DayTileShape
import com.github.se.pooltrack.ui.history.heatmap.FUTURE_ALPHA
import com.github.se.pooltrack.ui.history.heatmap.MAX_LEVEL
import com.github.se.pooltrack.ui.history.heatmap.NAV_ICON_SIZE
import com.github.se.pooltrack.ui.history.heatmap.entryCountsByDay
import com.github.se.pooltrack.ui.history.heatmap.entryMetersByDay
import com.github.se.pooltrack.ui.theme.PoolDimens
import com.github.se.pooltrack.ui.theme.poolColors
import com.github.se.pooltrack.ui.theme.spacing
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale
import kotlinx.coroutines.launch

object MonthCalendarTestTags {
  const val CALENDAR = "MonthCalendar"
  const val TITLE = "MonthCalendarTitle"
  const val PREVIOUS = "MonthCalendarPrevious"
  const val NEXT = "MonthCalendarNext"
  const val ZOOM_OUT = "MonthCalendarZoomOut"

  fun day(date: LocalDate) = "MonthCalendarDay_$date"
}

/**
 * A month calendar in the spirit of the iPhone's: a title with previous/next buttons, a row of
 * weekday initials and a grid of days that fills the width, laid like the tiles of a pool. Days
 * with entries are filled, deeper blue for more entries. Swipe sideways or use the buttons to
 * change month.
 *
 * @param months The months that can be shown, oldest first; it opens on the last one.
 * @param countsByDay Entries per day, see [entryCountsByDay].
 * @param metersByDay Distance per day in metres, see [entryMetersByDay].
 * @param today The current day, marked with a ring; later days can't be selected.
 * @param selectedDate The highlighted day, if any.
 * @param onDayClick Called with the tapped day.
 * @param firstDayOfWeek The weekday the columns start on, usually the locale's.
 * @param initialMonth The month to open on; the last one if it isn't in [months].
 * @param onZoomOut When set, a "< year" button calls it with the month on screen.
 * @param onMonthChanged Called with the month on screen, on opening and after every swipe.
 */
@Composable
fun MonthCalendar(
    months: List<YearMonth>,
    countsByDay: Map<LocalDate, Int>,
    metersByDay: Map<LocalDate, Int>,
    today: LocalDate,
    selectedDate: LocalDate?,
    onDayClick: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    firstDayOfWeek: DayOfWeek = DayOfWeek.MONDAY,
    locale: Locale = Locale.getDefault(),
    initialMonth: YearMonth = months.last(),
    onZoomOut: ((YearMonth) -> Unit)? = null,
    onMonthChanged: (YearMonth) -> Unit = {},
) {
  require(months.isNotEmpty()) { "months must not be empty" }
  val initialPage = months.indexOf(initialMonth).takeIf { it >= 0 } ?: months.lastIndex
  val pagerState = rememberPagerState(initialPage = initialPage) { months.size }
  val scope = rememberCoroutineScope()
  val maxCount = remember(countsByDay) { countsByDay.values.maxOrNull() ?: 0 }
  val current = months[pagerState.currentPage]
  LaunchedEffect(current) { onMonthChanged(current) }

  Column(
      modifier = modifier.fillMaxWidth().testTag(MonthCalendarTestTags.CALENDAR),
      verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm),
  ) {
    if (onZoomOut != null) ZoomOutLink(current.year, onClick = { onZoomOut(current) })
    val meters = metersByDay.filterKeys { YearMonth.from(it) == current }.values.sum()
    MonthHeader(
        month = current,
        meters = meters,
        locale = locale,
        canGoBack = pagerState.currentPage > 0,
        canGoForward = pagerState.currentPage < months.lastIndex,
        onBack = { scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) } },
        onForward = { scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) } },
    )
    WeekdayInitials(firstDayOfWeek, locale)

    // A month has four to six weeks; the card follows the one on screen instead of leaving blanks.
    HorizontalPager(
        state = pagerState,
        modifier = Modifier.fillMaxWidth().animateContentSize(),
    ) { page ->
      val grid =
          remember(months[page], countsByDay, today, firstDayOfWeek, maxCount) {
            buildMonthGrid(months[page], countsByDay, today, firstDayOfWeek, maxCount)
          }
      MonthGridRows(grid, selectedDate, onDayClick)
    }
  }
}

/** Like the iPhone's "< 2026": one step back to the year. */
@Composable
private fun ZoomOutLink(year: Int, onClick: () -> Unit) {
  Row(
      modifier = Modifier.clickable(onClick = onClick).testTag(MonthCalendarTestTags.ZOOM_OUT),
      verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
        Icons.AutoMirrored.Filled.KeyboardArrowLeft,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(ZOOM_ICON_SIZE),
    )
    Text(
        text = year.toString(),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
    )
  }
}

/** The month's name and distance, with the previous and next buttons. */
@Composable
private fun MonthHeader(
    month: YearMonth,
    meters: Int,
    locale: Locale,
    canGoBack: Boolean,
    canGoForward: Boolean,
    onBack: () -> Unit,
    onForward: () -> Unit,
) {
  Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(
          text = "${month.month.getDisplayName(TextStyle.FULL_STANDALONE, locale)} ${month.year}",
          style = MaterialTheme.typography.titleLarge,
          modifier = Modifier.testTag(MonthCalendarTestTags.TITLE),
      )
      Text(
          text = if (meters > 0) formatTotalDistance(meters) else "No distance logged",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    IconButton(
        onClick = onBack,
        enabled = canGoBack,
        modifier = Modifier.size(NAV_BUTTON_SIZE).testTag(MonthCalendarTestTags.PREVIOUS),
    ) {
      Icon(
          Icons.AutoMirrored.Filled.KeyboardArrowLeft,
          contentDescription = "Previous month",
          modifier = Modifier.size(NAV_ICON_SIZE),
      )
    }
    IconButton(
        onClick = onForward,
        enabled = canGoForward,
        modifier = Modifier.size(NAV_BUTTON_SIZE).testTag(MonthCalendarTestTags.NEXT),
    ) {
      Icon(
          Icons.AutoMirrored.Filled.KeyboardArrowRight,
          contentDescription = "Next month",
          modifier = Modifier.size(NAV_ICON_SIZE),
      )
    }
  }
}

/** The row of weekday initials above the grid. */
@Composable
private fun WeekdayInitials(firstDayOfWeek: DayOfWeek, locale: Locale) {
  Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(GRID_GAP),
  ) {
    (0 until DAYS_PER_WEEK).forEach { offset ->
      Text(
          text = firstDayOfWeek.plus(offset.toLong()).getDisplayName(TextStyle.NARROW, locale),
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
          modifier = Modifier.weight(1f),
      )
    }
  }
}

/** The weeks of one month, a tile per day. */
@Composable
private fun MonthGridRows(
    grid: MonthGrid,
    selectedDate: LocalDate?,
    onDayClick: (LocalDate) -> Unit,
) {
  Column(
      modifier = Modifier.fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(GRID_GAP),
  ) {
    grid.weeks.forEach { week ->
      Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(GRID_GAP),
      ) {
        (0 until DAYS_PER_WEEK).forEach { column ->
          val day = week[column]
          Box(modifier = Modifier.weight(1f).heightIn(min = DAY_TILE_HEIGHT)) {
            if (day != null) {
              DayCell(
                  day,
                  selected = day.date == selectedDate,
                  onClick = { onDayClick(day.date) },
              )
            }
          }
        }
      }
    }
  }
}

private val GRID_GAP = 3.dp
private val NAV_BUTTON_SIZE = 40.dp
private val DAY_TILE_HEIGHT = 38.dp

@Composable
internal fun DayCell(
    day: MonthDay,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String = MonthCalendarTestTags.day(day.date),
) {
  val scheme = MaterialTheme.colorScheme
  val pool = MaterialTheme.poolColors
  val textColor =
      when {
        day.isFuture -> scheme.onSurface.copy(alpha = FUTURE_ALPHA)
        day.level == MAX_LEVEL -> pool.onHeatmapBusiest
        else -> scheme.onSurface
      }
  val ring =
      when {
        selected -> BorderStroke(SELECTED_BORDER_WIDTH, scheme.onSurface)
        day.isToday -> BorderStroke(PoolDimens.BorderStrong, scheme.primary)
        else -> null
      }
  val description =
      when (day.count) {
        0 -> "${day.date}: no entries"
        1 -> "${day.date}: 1 entry"
        else -> "${day.date}: ${day.count} entries"
      }
  Box(
      contentAlignment = Alignment.Center,
      modifier =
          Modifier.fillMaxWidth()
              .heightIn(min = DAY_TILE_HEIGHT)
              .background(pool.heatmapLevel(if (day.isFuture) 0 else day.level), DayTileShape)
              .then(if (ring != null) Modifier.border(ring, DayTileShape) else Modifier)
              .then(if (day.isFuture) Modifier else Modifier.clickable(onClick = onClick))
              .semantics { contentDescription = description }
              .testTag(testTag),
  ) {
    Text(
        text = day.date.dayOfMonth.toString(),
        style = MaterialTheme.typography.bodyMedium,
        color = textColor,
    )
  }
}

/** The size of the "back to the year" chevron. */
private val ZOOM_ICON_SIZE = 20.dp

/** The outline of the picked day. */
private val SELECTED_BORDER_WIDTH = 2.dp
