package com.github.se.pooltrack.ui.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.components.MEDIUM_PHONE
import com.github.se.pooltrack.ui.components.PoolAvatar
import com.github.se.pooltrack.ui.components.PoolGlowBackground
import com.github.se.pooltrack.ui.components.PoolSnackbar
import com.github.se.pooltrack.ui.history.entry.AddEntryFab
import com.github.se.pooltrack.ui.history.entry.LinkBanner
import com.github.se.pooltrack.ui.history.heatmap.HistoryOverview
import com.github.se.pooltrack.ui.history.heatmap.month.MonthCalendar
import com.github.se.pooltrack.ui.history.heatmap.year.YearCalendar
import com.github.se.pooltrack.ui.history.list.EntryRowTexts
import com.github.se.pooltrack.ui.history.list.HistoryEntryRow
import com.github.se.pooltrack.ui.history.list.WeekHeader
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import com.github.se.pooltrack.ui.theme.spacing
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

// Previews of the History views of the v2 Figma file, to review in Android Studio. They use fixed
// sample data and need no ViewModel: open this file and use the Preview panel (Light and Dark).

private const val THIS_WEEK_METERS = 3_100
private const val LAST_WEEK_METERS = 4_000
private val Today: LocalDate = LocalDate.of(2026, 11, 12)
private val Monday = DayOfWeek.MONDAY
/** The sample row shown tinted, as after picking its day in the calendar. */
private val HighlightedDay: LocalDate = LocalDate.of(2026, 11, 10)

private val Counts =
    mapOf(
        LocalDate.of(2026, 11, 12) to 1,
        LocalDate.of(2026, 11, 10) to 1,
        LocalDate.of(2026, 11, 9) to 1,
        LocalDate.of(2026, 11, 5) to 2,
        LocalDate.of(2026, 11, 3) to 1,
        LocalDate.of(2026, 10, 30) to 1,
        LocalDate.of(2026, 10, 27) to 1,
    )
private val Meters =
    mapOf(
        LocalDate.of(2026, 11, 12) to 1250,
        LocalDate.of(2026, 11, 10) to 750,
        LocalDate.of(2026, 11, 9) to 1100,
        LocalDate.of(2026, 11, 5) to 1800,
        LocalDate.of(2026, 11, 3) to 1500,
        LocalDate.of(2026, 10, 30) to 1000,
        LocalDate.of(2026, 10, 27) to 1500,
    )

private val Rows =
    listOf(
        Triple(LocalDate.of(2026, 11, 12), "1.25 km", "19:10 · 50 min"),
        Triple(LocalDate.of(2026, 11, 10), "0.75 km", "07:30 · 35 min"),
        Triple(LocalDate.of(2026, 11, 9), "1.10 km", "18:05 · 45 min"),
    )

@Composable private fun PreviewHeader() = HistoryHeader { PoolAvatar(initial = "S") }

@Composable
private fun PreviewList(banner: @Composable () -> Unit) {
  Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.lg)) {
    PreviewHeader()
    HistoryOverview(
        countsByDay = Counts,
        metersByDay = Meters,
        today = Today,
        firstDayOfWeek = Monday,
        selectedDate = null,
        onDayClick = {},
    )
    banner()
    WeekHeader(label = "This week", meters = THIS_WEEK_METERS)
    Rows.forEach { (day, primary, secondary) ->
      HistoryEntryRow(
          day = day,
          isToday = false,
          texts = EntryRowTexts(primary, secondary),
          highlighted = day == HighlightedDay,
          onClick = {},
      )
    }
  }
}

@Composable
private fun PreviewPage(
    fabExpanded: Boolean,
    overlay: @Composable BoxScope.() -> Unit,
    content: @Composable () -> Unit,
) {
  PoolGlowBackground {
    Box(Modifier.fillMaxSize().padding(MaterialTheme.spacing.lg)) {
      content()
      overlay()
      AddEntryFab(
          onClick = {},
          expanded = fabExpanded,
          modifier = Modifier.align(Alignment.BottomEnd),
      )
    }
  }
}

@Composable internal fun DefaultView() = PreviewPage(true, {}) { PreviewList {} }

@Composable
internal fun LinkBannerView() = PreviewPage(true, {}) { PreviewList { LinkBanner(onLink = {}) } }

@Composable
internal fun MonthView() =
    PreviewPage(true, {}) {
      Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.lg)) {
        PreviewHeader()
        MonthCalendar(
            months = listOf(YearMonth.from(Today).minusMonths(1), YearMonth.from(Today)),
            countsByDay = Counts,
            metersByDay = Meters,
            today = Today,
            selectedDate = null,
            onDayClick = {},
            onZoomOut = {},
        )
      }
    }

@Composable
internal fun YearView() =
    PreviewPage(true, {}) {
      Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.lg)) {
        PreviewHeader()
        YearCalendar(
            years = listOf(Today.year),
            countsByDay = Counts,
            metersByDay = Meters,
            today = Today,
            onMonthClick = {},
        )
      }
    }

@Composable
internal fun ScrolledView() =
    PreviewPage(false, {}) {
      Column {
        WeekHeader(label = "Last week", meters = LAST_WEEK_METERS, pinned = true)
        Rows.forEach { (day, primary, secondary) ->
          HistoryEntryRow(
              day = day.minusWeeks(1),
              isToday = false,
              texts = EntryRowTexts(primary, secondary),
              highlighted = false,
              onClick = {},
          )
        }
      }
    }

@Composable
internal fun EmptyView() =
    PreviewPage(true, {}) {
      Column {
        PreviewHeader()
        EmptyHistory(modifier = Modifier.weight(1f))
      }
    }

@Composable
internal fun EntryAddedView() =
    PreviewPage(
        true,
        {
          PoolSnackbar(
              message = "Entry added",
              actionLabel = "Undo",
              modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = SNACKBAR_LIFT),
          )
        },
    ) {
      PreviewList {}
    }

@Preview(name = "Default - Light", device = MEDIUM_PHONE)
@Composable
private fun DefaultLight() = PoolTrackTheme(darkTheme = false) { DefaultView() }

@Preview(name = "Default - Dark", device = MEDIUM_PHONE)
@Composable
private fun DefaultDark() = PoolTrackTheme(darkTheme = true) { DefaultView() }

@Preview(name = "Link banner - Light", device = MEDIUM_PHONE)
@Composable
private fun LinkBannerLight() = PoolTrackTheme(darkTheme = false) { LinkBannerView() }

@Preview(name = "Link banner - Dark", device = MEDIUM_PHONE)
@Composable
private fun LinkBannerDark() = PoolTrackTheme(darkTheme = true) { LinkBannerView() }

@Preview(name = "Calendar month - Light", device = MEDIUM_PHONE)
@Composable
private fun MonthLight() = PoolTrackTheme(darkTheme = false) { MonthView() }

@Preview(name = "Calendar month - Dark", device = MEDIUM_PHONE)
@Composable
private fun MonthDark() = PoolTrackTheme(darkTheme = true) { MonthView() }

@Preview(name = "Calendar year - Light", device = MEDIUM_PHONE)
@Composable
private fun YearLight() = PoolTrackTheme(darkTheme = false) { YearView() }

@Preview(name = "Calendar year - Dark", device = MEDIUM_PHONE)
@Composable
private fun YearDark() = PoolTrackTheme(darkTheme = true) { YearView() }

@Preview(name = "Scrolled - Light", device = MEDIUM_PHONE)
@Composable
private fun ScrolledLight() = PoolTrackTheme(darkTheme = false) { ScrolledView() }

@Preview(name = "Scrolled - Dark", device = MEDIUM_PHONE)
@Composable
private fun ScrolledDark() = PoolTrackTheme(darkTheme = true) { ScrolledView() }

@Preview(name = "Empty - Light", device = MEDIUM_PHONE)
@Composable
private fun EmptyLight() = PoolTrackTheme(darkTheme = false) { EmptyView() }

@Preview(name = "Empty - Dark", device = MEDIUM_PHONE)
@Composable
private fun EmptyDark() = PoolTrackTheme(darkTheme = true) { EmptyView() }

@Preview(name = "Entry added - Light", device = MEDIUM_PHONE)
@Composable
private fun EntryAddedLight() = PoolTrackTheme(darkTheme = false) { EntryAddedView() }

@Preview(name = "Entry added - Dark", device = MEDIUM_PHONE)
@Composable
private fun EntryAddedDark() = PoolTrackTheme(darkTheme = true) { EntryAddedView() }

/** How far the sample snackbar sits above the page bottom, clear of the add button. */
private val SNACKBAR_LIFT = 84.dp
