package com.github.se.pooltrack.ui.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.se.pooltrack.model.entry.timestamp
import com.github.se.pooltrack.ui.account.AccountButton
import com.github.se.pooltrack.ui.components.PoolGlowBackground
import com.github.se.pooltrack.ui.history.entry.AddEntryFab
import com.github.se.pooltrack.ui.history.entry.AddPastEntrySheet
import com.github.se.pooltrack.ui.history.entry.LinkBanner
import com.github.se.pooltrack.ui.history.heatmap.HistoryOverview
import com.github.se.pooltrack.ui.history.heatmap.entryCountsByDay
import com.github.se.pooltrack.ui.history.heatmap.entryMetersByDay
import com.github.se.pooltrack.ui.history.list.ArrowDownwardIcon
import com.github.se.pooltrack.ui.history.list.CalendarTodayIcon
import com.github.se.pooltrack.ui.history.list.HistoryEntryRow
import com.github.se.pooltrack.ui.history.list.HistoryRow
import com.github.se.pooltrack.ui.history.list.WeekHeader
import com.github.se.pooltrack.ui.history.list.buildHistoryRows
import com.github.se.pooltrack.ui.history.list.entryRowTexts
import com.github.se.pooltrack.ui.history.list.indexOfDay
import com.github.se.pooltrack.ui.history.list.weekLabel
import com.github.se.pooltrack.ui.navigation.BottomNavigationMenu
import com.github.se.pooltrack.ui.navigation.NavigationActions
import com.github.se.pooltrack.ui.navigation.NavigationTestTags
import com.github.se.pooltrack.ui.navigation.Tab
import com.github.se.pooltrack.ui.theme.PoolDimens
import com.github.se.pooltrack.ui.theme.spacing
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

object HistoryScreenTestTags {
  const val EMPTY_MESSAGE = "HistoryScreenEmptyMessage"
  const val ENTRY_LIST = "HistoryScreenEntryList"
  const val WEEK_HEADER = "HistoryScreenWeekHeader"
  const val ENTRY_ITEM = "HistoryScreenEntryItem"
  const val ADD_PAST_ENTRY_BUTTON = "HistoryScreenAddPastEntryButton"
  const val UNDO_ADD_ACTION = "Undo"
  const val LINK_BANNER = "HistoryScreenLinkBanner"
  const val LINK_BUTTON = "HistoryScreenLinkButton"
}

private val ZONE = ZoneId.systemDefault()

/** History weeks always start on Monday, whatever the phone's locale says. */
internal val HISTORY_FIRST_DAY_OF_WEEK = DayOfWeek.MONDAY

// Built fresh on every call rather than cached as a val, so a locale change while the app is
// running (without a process restart) is picked up instead of baked in at class-init time.
private fun entryTimeFormatter(): DateTimeFormatter =
    DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT)
        .withLocale(Locale.getDefault())
        .withZone(ZONE)

/** HistoryScreen lists every confirmed pool entry, grouped by day, most recent first. */
@Composable
fun HistoryScreen(
    viewModel: HistoryViewModel = viewModel(),
    navigationActions: NavigationActions? = null,
) {
  val entries by viewModel.entries.collectAsState()
  var showAddSheet by remember { mutableStateOf(false) }
  var highlightedDate by remember { mutableStateOf<LocalDate?>(null) }
  // Remembered across openings, so adding several entries from the same day takes one tap each.
  var lastAddedDate by remember { mutableStateOf(LocalDate.now(ZONE)) }
  var lastAddedTime by remember { mutableStateOf(LocalTime.of(12, 0)) }
  val addResult by viewModel.addPastEntryResult.collectAsState()
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  val linkSuggestions by viewModel.linkSuggestions.collectAsState()
  val listState = rememberLazyListState()
  val atTop by remember { derivedStateOf { listState.firstVisibleItemIndex == 0 } }
  val spacing = MaterialTheme.spacing
  val onAccountError: (String) -> Unit = { message ->
    scope.launch { snackbarHostState.showSnackbar(message) }
  }

  // On success the sheet closes and an Undo snackbar appears. The snackbar is launched in its own
  // scope: clearing the result below would otherwise cancel this effect, and the snackbar with it.
  LaunchedEffect(addResult) {
    val added = addResult as? AddPastEntryResult.Added ?: return@LaunchedEffect
    showAddSheet = false
    viewModel.onAddPastEntryResultHandled()
    scope.launch {
      snackbarHostState.currentSnackbarData?.dismiss()
      val outcome =
          snackbarHostState.showSnackbar(
              message = "Entry added",
              actionLabel = HistoryScreenTestTags.UNDO_ADD_ACTION,
              duration = SnackbarDuration.Long,
          )
      if (outcome == SnackbarResult.ActionPerformed) viewModel.onDeleteEntry(added.entry)
    }
  }

  if (showAddSheet) {
    AddPastEntrySheet(
        initialDate = lastAddedDate,
        initialTime = lastAddedTime,
        error = (addResult as? AddPastEntryResult.Refused)?.error,
        onInputChanged = viewModel::onAddPastEntryResultHandled,
        onAdd = { date, time ->
          lastAddedDate = date
          lastAddedTime = time
          viewModel.onAddPastEntry(date.atTime(time).atZone(ZONE).toInstant())
        },
        onDismiss = {
          showAddSheet = false
          viewModel.onAddPastEntryResultHandled()
        },
    )
  }

  PoolGlowBackground {
    Scaffold(
        containerColor = Color.Transparent,
        snackbarHost = {
          HistorySnackbarHost(
              snackbarHostState,
              modifier =
                  Modifier.padding(start = spacing.lg, end = spacing.lg, bottom = spacing.md),
          )
        },
        floatingActionButton = {
          AddEntryFab(
              onClick = { showAddSheet = true },
              expanded = atTop,
              modifier =
                  Modifier.padding(bottom = PoolDimens.FabLift)
                      .testTag(HistoryScreenTestTags.ADD_PAST_ENTRY_BUTTON),
          )
        },
        bottomBar = {
          BottomNavigationMenu(
              selectedTab = Tab.History,
              onTabSelected = { tab -> navigationActions?.navigateTo(tab.destination) },
          )
        },
    ) { paddingValues ->
      if (entries.isEmpty()) {
        Column(
            modifier =
                Modifier.fillMaxSize()
                    .padding(paddingValues)
                    .padding(start = spacing.lg, top = PoolDimens.PageTop, end = spacing.lg),
        ) {
          HistoryHeader { AccountButton(onError = onAccountError) }
          EmptyHistory(modifier = Modifier.weight(1f))
        }
      } else {
        val today = LocalDate.now(ZONE)
        val firstDayOfWeek = HISTORY_FIRST_DAY_OF_WEEK
        val countsByDay = remember(entries) { entryCountsByDay(entries, ZONE) }
        val metersByDay = remember(entries) { entryMetersByDay(entries, ZONE) }
        val rows =
            remember(entries, firstDayOfWeek) { buildHistoryRows(entries, firstDayOfWeek, ZONE) }
        val headerClearance = with(LocalDensity.current) { STICKY_HEADER_CLEARANCE.roundToPx() }
        // The header and the overview, then the link banner when it shows, come before the rows.
        val leadingItems = 2 + (if (linkSuggestions.isEmpty()) 0 else 1)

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
                Modifier.fillMaxSize()
                    .padding(paddingValues)
                    .testTag(HistoryScreenTestTags.ENTRY_LIST),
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
                    viewModel.onLinkEntries(links)
                    scope.launch {
                      snackbarHostState.currentSnackbarData?.dismiss()
                      val outcome =
                          snackbarHostState.showSnackbar(
                              message = linkedMessage(links.size),
                              actionLabel = HistoryScreenTestTags.UNDO_ADD_ACTION,
                              duration = SnackbarDuration.Long,
                          )
                      if (outcome == SnackbarResult.ActionPerformed)
                          viewModel.onUnlinkEntries(links)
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
                        onClick = {
                          navigationActions?.navigateToEntryDetails(row.entry.timestampEpochMilli)
                        },
                    )
                  }
            }
          }
        }
      }
    }
  }
}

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

/** How long a day picked in the calendar keeps its row tinted. */
private const val HIGHLIGHT_MILLIS = 2_500L

/** How far below the top a scrolled-to row stops, so the sticky week header doesn't cover it. */
private val STICKY_HEADER_CLEARANCE = 56.dp

/** The page header of the Figma `History` frames: the title and the account avatar. */
@Composable
internal fun HistoryHeader(trailing: @Composable RowScope.() -> Unit) {
  Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
        text = "History",
        style = MaterialTheme.typography.headlineMedium,
        modifier = Modifier.weight(1f).testTag(NavigationTestTags.TOP_BAR_TITLE),
    )
    trailing()
  }
}

/** The `Empty` view: a calendar mark, two lines of text and an arrow pointing at the add button. */
@Composable
internal fun EmptyHistory(modifier: Modifier) {
  val spacing = MaterialTheme.spacing
  Box(modifier = modifier.fillMaxSize()) {
    Column(
        modifier = Modifier.align(Alignment.Center),
        verticalArrangement = Arrangement.spacedBy(spacing.md),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Box(contentAlignment = Alignment.Center, modifier = Modifier.size(EMPTY_MARK_SIZE)) {
        Icon(
            imageVector = CalendarTodayIcon,
            contentDescription = null,
            modifier = Modifier.size(EMPTY_ICON_SIZE),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Text(
          text = "No entries yet",
          style = MaterialTheme.typography.titleLarge,
          modifier = Modifier.testTag(HistoryScreenTestTags.EMPTY_MESSAGE),
      )
      Text(
          text = "Confirmed pool visits will show up here.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
      )
    }
    Icon(
        imageVector = ArrowDownwardIcon,
        contentDescription = null,
        modifier =
            Modifier.align(Alignment.BottomEnd)
                .padding(end = EMPTY_ARROW_END, bottom = EMPTY_ARROW_BOTTOM)
                .size(EMPTY_ARROW_SIZE),
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

private val EMPTY_MARK_SIZE = 96.dp

/** The calendar icon inside the empty mark. */
private val EMPTY_ICON_SIZE = 44.dp

/** The arrow pointing at the add button in the empty state. */
private val EMPTY_ARROW_SIZE = 24.dp

/** Places the arrow centred over the add button, 8 above it. */
private val EMPTY_ARROW_END = 63.dp
private val EMPTY_ARROW_BOTTOM = 84.dp

/** Room under the list for the add button (56) and the bottom bar's overlap. */
private val LIST_BOTTOM_PADDING = 88.dp
