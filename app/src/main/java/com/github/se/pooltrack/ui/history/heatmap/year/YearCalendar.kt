// Co-authored-by: Claude Sonnet 5.6 <noreply@anthropic.com>
package com.github.se.pooltrack.ui.history.heatmap.year

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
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
import com.github.se.pooltrack.ui.history.heatmap.FUTURE_ALPHA
import com.github.se.pooltrack.ui.history.heatmap.MAX_LEVEL
import com.github.se.pooltrack.ui.history.heatmap.NAV_ICON_SIZE
import com.github.se.pooltrack.ui.history.heatmap.entryCountsByDay
import com.github.se.pooltrack.ui.history.heatmap.entryMetersByDay
import com.github.se.pooltrack.ui.theme.PoolDimens
import com.github.se.pooltrack.ui.theme.poolColors
import com.github.se.pooltrack.ui.theme.spacing
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale
import kotlinx.coroutines.launch

object YearCalendarTestTags {
  const val CALENDAR = "YearCalendar"
  const val TITLE = "YearCalendarTitle"
  const val PREVIOUS = "YearCalendarPrevious"
  const val NEXT = "YearCalendarNext"

  fun month(month: YearMonth) = "YearCalendarMonth_$month"
}

private const val COLUMNS = 3
private val TILE_HEIGHT = 56.dp

/**
 * The zoomed-out calendar: a year as twelve tiles, each shaded by how often the user went that
 * month and showing the count. Tap a month to zoom in on it; swipe or use the buttons to change
 * year.
 *
 * @param years The years that can be shown, oldest first; it opens on [initialYear].
 * @param countsByDay Entries per day, see [entryCountsByDay].
 * @param metersByDay Distance per day in metres, see [entryMetersByDay].
 * @param today The current day; months after it are dimmed and can't be opened.
 * @param onMonthClick Called with the tapped month.
 * @param onYearChanged Called with the year on screen, on opening and after every swipe.
 */
@Composable
fun YearCalendar(
    years: List<Int>,
    countsByDay: Map<LocalDate, Int>,
    metersByDay: Map<LocalDate, Int>,
    today: LocalDate,
    onMonthClick: (YearMonth) -> Unit,
    modifier: Modifier = Modifier,
    initialYear: Int = years.last(),
    onYearChanged: (Int) -> Unit = {},
    locale: Locale = Locale.getDefault(),
) {
  require(years.isNotEmpty()) { "years must not be empty" }
  val initialPage = years.indexOf(initialYear).takeIf { it >= 0 } ?: years.lastIndex
  val pagerState = rememberPagerState(initialPage = initialPage) { years.size }
  val scope = rememberCoroutineScope()
  val monthCounts = remember(countsByDay) { monthCounts(countsByDay) }
  val monthMeters = remember(metersByDay) { monthMeters(metersByDay) }
  val maxCount = remember(monthCounts) { monthCounts.values.maxOrNull() ?: 0 }
  val year = years[pagerState.currentPage]
  LaunchedEffect(year) { onYearChanged(year) }

  Column(modifier = modifier.fillMaxWidth().testTag(YearCalendarTestTags.CALENDAR)) {
    YearHeader(
        year = year,
        meters = monthMeters.filterKeys { it.year == year }.values.sum(),
        canGoBack = pagerState.currentPage > 0,
        canGoForward = pagerState.currentPage < years.lastIndex,
        onBack = { scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) } },
        onForward = { scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) } },
    )

    HorizontalPager(
        state = pagerState,
        modifier = Modifier.fillMaxWidth().padding(top = MaterialTheme.spacing.sm),
    ) { page ->
      val tiles =
          remember(years[page], monthCounts, today, maxCount) {
            buildYearTiles(years[page], monthCounts, today, maxCount)
          }
      MonthTileGrid(tiles, monthMeters, today, locale, onMonthClick)
    }
  }
}

/** The year and its distance, with the previous and next buttons. */
@Composable
private fun YearHeader(
    year: Int,
    meters: Int,
    canGoBack: Boolean,
    canGoForward: Boolean,
    onBack: () -> Unit,
    onForward: () -> Unit,
) {
  Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
    Column(modifier = Modifier.weight(1f)) {
      Text(
          text = year.toString(),
          style = MaterialTheme.typography.titleLarge,
          modifier = Modifier.testTag(YearCalendarTestTags.TITLE),
      )
      Text(
          text = distanceOrNone(meters),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    IconButton(
        onClick = onBack,
        enabled = canGoBack,
        modifier = Modifier.testTag(YearCalendarTestTags.PREVIOUS),
    ) {
      Icon(
          Icons.AutoMirrored.Filled.KeyboardArrowLeft,
          contentDescription = "Previous year",
          modifier = Modifier.size(NAV_ICON_SIZE),
      )
    }
    IconButton(
        onClick = onForward,
        enabled = canGoForward,
        modifier = Modifier.testTag(YearCalendarTestTags.NEXT),
    ) {
      Icon(
          Icons.AutoMirrored.Filled.KeyboardArrowRight,
          contentDescription = "Next year",
          modifier = Modifier.size(NAV_ICON_SIZE),
      )
    }
  }
}

/** The twelve months of a year, [COLUMNS] to a row. */
@Composable
private fun MonthTileGrid(
    tiles: List<MonthTile>,
    monthMeters: Map<YearMonth, Int>,
    today: LocalDate,
    locale: Locale,
    onMonthClick: (YearMonth) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm)) {
    tiles.chunked(COLUMNS).forEach { rowTiles ->
      Row(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm)) {
        rowTiles.forEach { tile ->
          MonthTileCell(
              tile = tile,
              meters = monthMeters[tile.month] ?: 0,
              today = today,
              locale = locale,
              onClick = { onMonthClick(tile.month) },
              modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }
}

@Composable
private fun MonthTileCell(
    tile: MonthTile,
    meters: Int,
    today: LocalDate,
    locale: Locale,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  val scheme = MaterialTheme.colorScheme
  val pool = MaterialTheme.poolColors
  val isThisMonth = tile.month == YearMonth.from(today)
  val name = tile.month.month.getDisplayName(TextStyle.SHORT_STANDALONE, locale)
  val textColor =
      when {
        tile.isFuture -> scheme.onSurface.copy(alpha = FUTURE_ALPHA)
        tile.level == MAX_LEVEL -> pool.onHeatmapBusiest
        else -> scheme.onSurface
      }
  Box(
      contentAlignment = Alignment.Center,
      modifier =
          modifier
              .fillMaxWidth()
              .heightIn(min = TILE_HEIGHT)
              .background(
                  pool.heatmapLevel(if (tile.isFuture) 0 else tile.level),
                  MaterialTheme.shapes.large,
              )
              .then(
                  if (isThisMonth)
                      Modifier.border(
                          PoolDimens.BorderStrong,
                          scheme.primary,
                          MaterialTheme.shapes.large,
                      )
                  else Modifier
              )
              .then(if (tile.isFuture) Modifier else Modifier.clickable(onClick = onClick))
              .semantics {
                contentDescription = "$name ${tile.month.year}: ${distanceOrNone(meters)}"
              }
              .testTag(YearCalendarTestTags.month(tile.month)),
  ) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Text(
          text = name,
          style = MaterialTheme.typography.bodyMedium,
          color = textColor,
          textAlign = TextAlign.Center,
      )
      Text(
          text = if (tile.isFuture || meters == 0) "" else formatTotalDistance(meters),
          style = MaterialTheme.typography.labelSmall,
          color = textColor,
      )
    }
  }
}

private fun distanceOrNone(meters: Int): String =
    if (meters > 0) formatTotalDistance(meters) else "No distance logged"
