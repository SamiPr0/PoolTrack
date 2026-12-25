package com.github.se.pooltrack.ui.history

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.se.pooltrack.ui.account.AccountButton
import com.github.se.pooltrack.ui.components.PoolGlowBackground
import com.github.se.pooltrack.ui.history.entry.AddEntryFab
import com.github.se.pooltrack.ui.navigation.BottomNavigationMenu
import com.github.se.pooltrack.ui.navigation.NavigationActions
import com.github.se.pooltrack.ui.navigation.Tab
import com.github.se.pooltrack.ui.theme.PoolDimens
import com.github.se.pooltrack.ui.theme.spacing
import java.time.DayOfWeek
import java.time.ZoneId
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

internal val ZONE = ZoneId.systemDefault()

/** History weeks always start on Monday, whatever the phone's locale says. */
internal val HISTORY_FIRST_DAY_OF_WEEK = DayOfWeek.MONDAY

/** HistoryScreen lists every confirmed pool entry, grouped by day, most recent first. */
@Composable
fun HistoryScreen(
    viewModel: HistoryViewModel = viewModel(),
    navigationActions: NavigationActions? = null,
) {
  val entries by viewModel.entries.collectAsState()
  var showAddSheet by remember { mutableStateOf(false) }
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  val linkSuggestions by viewModel.linkSuggestions.collectAsState()
  val listState = rememberLazyListState()
  val atTop by remember { derivedStateOf { listState.firstVisibleItemIndex == 0 } }
  val spacing = MaterialTheme.spacing
  val onAccountError: (String) -> Unit = { message ->
    scope.launch { snackbarHostState.showSnackbar(message) }
  }

  AddPastEntry(
      viewModel = viewModel,
      visible = showAddSheet,
      onClose = { showAddSheet = false },
      snackbarHostState = snackbarHostState,
      scope = scope,
  )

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
        HistoryList(
            entries = entries,
            linkSuggestions = linkSuggestions,
            listState = listState,
            snackbarHostState = snackbarHostState,
            scope = scope,
            onLink = viewModel::onLinkEntries,
            onUnlink = viewModel::onUnlinkEntries,
            onOpenEntry = { navigationActions?.navigateToEntryDetails(it.timestampEpochMilli) },
            onAccountError = onAccountError,
            contentPadding = paddingValues,
        )
      }
    }
  }
}
