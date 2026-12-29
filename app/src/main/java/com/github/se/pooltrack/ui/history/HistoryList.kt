// Co-authored-by: Claude Sonnet 5.6 <noreply@anthropic.com>
package com.github.se.pooltrack.ui.history

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.model.entry.Entry
import com.github.se.pooltrack.model.entry.timestamp
import com.github.se.pooltrack.ui.account.AccountButton
import com.github.se.pooltrack.ui.components.textEnlargement
import com.github.se.pooltrack.ui.history.entry.LinkBanner
import com.github.se.pooltrack.ui.history.heatmap.HistoryOverview
import com.github.se.pooltrack.ui.history.heatmap.entryCountsByDay
import com.github.se.pooltrack.ui.history.heatmap.entryMetersByDay
import com.github.se.pooltrack.ui.history.list.HistoryEntryRow
import com.github.se.pooltrack.ui.history.list.HistoryRow
import com.github.se.pooltrack.ui.history.list.WeekHeader
import com.github.se.pooltrack.ui.history.list.buildHistoryRows
import com.github.se.pooltrack.ui.history.list.entryRowTexts
import com.github.se.pooltrack.ui.history.list.indexOfDay
import com.github.se.pooltrack.ui.history.list.pinnedState
import com.github.se.pooltrack.ui.history.list.weekLabel
import com.github.se.pooltrack.ui.theme.PoolDimens
import com.github.se.pooltrack.ui.theme.spacing
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * The entries: the header and the overview, the banner offering to link entries to their pass when
 * [linkSuggestions] has some, then one row per entry under its week. Messages are shown through
 * [snackbarHostState] from [scope], which outlives the list.
 */
@Composable
internal fun HistoryList(
    entries: List<Entry>,
    linkSuggestions: List<EntryLink>,
    listState: LazyListState,
    snackbarHostState: SnackbarHostState,
    scope: CoroutineScope,
    onLink: (List<EntryLink>) -> Unit,
    onUnlink: (List<EntryLink>) -> Unit,
    onOpenEntry: (Entry) -> Unit,
    onAccountError: (String) -> Unit,
    contentPadding: PaddingValues,
) {
  val spacing = MaterialTheme.spacing
  val today = LocalDate.now(ZONE)
  val firstDayOfWeek = HISTORY_FIRST_DAY_OF_WEEK
  val countsByDay = remember(entries) { entryCountsByDay(entries, ZONE) }
  val metersByDay = remember(entries) { entryMetersByDay(entries, ZONE) }
  val rows = remember(entries, firstDayOfWeek) { buildHistoryRows(entries, firstDayOfWeek, ZONE) }
  val clearance = STICKY_HEADER_CLEARANCE * textEnlargement()
  val headerClearance = with(LocalDensity.current) { clearance.roundToPx() }
  // The header and the overview, then the link banner when it shows, come before the rows.
  val leadingItems = HEADER_AND_OVERVIEW_ITEMS + (if (linkSuggestions.isEmpty()) 0 else 1)

  var highlightedDate by remember { mutableStateOf<LocalDate?>(null) }

  // A picked day stays highlighted for a moment, so the eye can find its row.
  LaunchedEffect(highlightedDate) {
    if (highlightedDate != null) {
      delay(HIGHLIGHT_MILLIS)
      highlightedDate = null
    }
  }

  val onDayPicked: (LocalDate) -> Unit = { day ->
    highlightedDate = day
    val index = rows.indexOfDay(day)
    scope.launch {
      if (index != null) {
        listState.animateScrollToItem(leadingItems + index, scrollOffset = -headerClearance)
      } else {
        snackbarHostState.currentSnackbarData?.dismiss()
        snackbarHostState.showSnackbar("No visit on ${dayLabel(day, today)}")
      }
    }
  }

  LazyColumn(
      state = listState,
      modifier =
          Modifier.fillMaxSize().padding(contentPadding).testTag(HistoryScreenTestTags.ENTRY_LIST),
      contentPadding =
          PaddingValues(
              start = spacing.lg,
              end = spacing.lg,
              top = PoolDimens.PageTop,
              bottom = LIST_BOTTOM_PADDING,
          ),
  ) {
    item(key = "header") {
      Box(Modifier.padding(bottom = spacing.lg)) {
        HistoryHeader { AccountButton(onError = onAccountError) }
      }
    }
    item(key = "overview") {
      HistoryOverview(
          countsByDay = countsByDay,
          metersByDay = metersByDay,
          today = today,
          firstDayOfWeek = firstDayOfWeek,
          selectedDate = highlightedDate,
          onDayClick = onDayPicked,
          modifier = Modifier.padding(bottom = spacing.lg),
      )
    }
    if (linkSuggestions.isNotEmpty()) {
      item(key = "link-banner") {
        LinkBanner(
            modifier = Modifier.padding(bottom = spacing.lg),
            onLink = {
              val links = linkSuggestions
              onLink(links)
              scope.launch {
                snackbarHostState.showUndo(linkedMessage(links.size)) { onUnlink(links) }
              }
            },
        )
      }
    }
    rows.forEach { row ->
      when (row) {
        is HistoryRow.Week ->
            stickyHeader(key = row.key) {
              WeekHeader(
                  label = weekLabel(row.start, today, firstDayOfWeek),
                  meters = row.meters,
                  pinned = remember { listState.pinnedState(row.key) }.value,
              )
            }
        is HistoryRow.Item ->
            item(key = row.key) {
              HistoryEntryRow(
                  day = row.day,
                  isToday = row.day == today,
                  texts =
                      entryRowTexts(
                          row.entry,
                          entryTimeFormatter().format(row.entry.timestamp),
                      ),
                  highlighted = row.day == highlightedDate,
                  onClick = { onOpenEntry(row.entry) },
              )
            }
      }
    }
  }
}

// Built fresh on every call rather than cached as a val, so a locale change while the app is
// running (without a process restart) is picked up instead of baked in at class-init time.
private fun entryTimeFormatter(): DateTimeFormatter =
    DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT)
        .withLocale(Locale.getDefault())
        .withZone(ZONE)

/** The list items above the rows that are always there. */
private const val HEADER_AND_OVERVIEW_ITEMS = 2
/** How long a day picked in the calendar keeps its row tinted. */
private const val HIGHLIGHT_MILLIS = 2_500L

/** How far below the top a scrolled-to row stops, so the sticky week header doesn't cover it. */
private val STICKY_HEADER_CLEARANCE = 56.dp

/** Room under the list for the add button (56) and the bottom bar's overlap. */
private val LIST_BOTTOM_PADDING = 88.dp
