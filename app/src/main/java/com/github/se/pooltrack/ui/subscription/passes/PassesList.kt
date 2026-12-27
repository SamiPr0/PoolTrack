// Co-authored-by: Claude Sonnet 5.6 <noreply@anthropic.com>

package com.github.se.pooltrack.ui.subscription.passes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.model.subscription.Subscription
import com.github.se.pooltrack.ui.account.AccountButton
import com.github.se.pooltrack.ui.components.PoolFab
import com.github.se.pooltrack.ui.components.PoolPageHeader
import com.github.se.pooltrack.ui.components.PoolSnackbar
import com.github.se.pooltrack.ui.components.SectionHeader
import com.github.se.pooltrack.ui.navigation.BottomNavigationMenu
import com.github.se.pooltrack.ui.navigation.NavigationActions
import com.github.se.pooltrack.ui.navigation.Tab
import com.github.se.pooltrack.ui.subscription.SubscriptionScreenTestTags
import com.github.se.pooltrack.ui.subscription.card.WalletCard
import com.github.se.pooltrack.ui.theme.PoolDimens
import com.github.se.pooltrack.ui.theme.spacing

/** The list: the active pass pinned on top, the others below "Other passes", or the empty card. */
@Composable
internal fun PassesList(
    subscriptions: List<Subscription>,
    activeId: String?,
    entryCounts: Map<String, Int>,
    snackbarHostState: SnackbarHostState,
    onAdd: () -> Unit,
    onOpen: (Subscription) -> Unit,
    onAccountError: (String) -> Unit,
    navigationActions: NavigationActions?,
) {
  val spacing = MaterialTheme.spacing
  Scaffold(
      bottomBar = {
        BottomNavigationMenu(
            selectedTab = Tab.Subscription,
            onTabSelected = { tab -> navigationActions?.navigateTo(tab.destination) },
        )
      },
      snackbarHost = { PassesSnackbarHost(snackbarHostState) },
      floatingActionButton = { if (subscriptions.isNotEmpty()) AddPassFab(onAdd) },
  ) { paddingValues ->
    Column(
        modifier =
            Modifier.fillMaxSize()
                .padding(paddingValues)
                .padding(start = spacing.lg, top = PoolDimens.PageTop, end = spacing.lg),
        verticalArrangement = Arrangement.spacedBy(spacing.lg),
    ) {
      PoolPageHeader(PASSES_TITLE) { AccountButton(onError = onAccountError) }
      if (subscriptions.isEmpty()) {
        EmptyAddCard(onAdd = onAdd, modifier = Modifier.verticalScroll(rememberScrollState()))
      } else {
        Passes(
            subscriptions = subscriptions,
            activeId = activeId,
            entryCounts = entryCounts,
            onOpen = onOpen,
            modifier = Modifier.weight(1f),
        )
      }
    }
  }
}

@Composable
private fun PassesSnackbarHost(hostState: SnackbarHostState) {
  val spacing = MaterialTheme.spacing
  SnackbarHost(
      hostState,
      modifier = Modifier.padding(start = spacing.lg, end = spacing.lg, bottom = spacing.md),
  ) { data ->
    PoolSnackbar(message = data.visuals.message)
  }
}

@Composable
private fun AddPassFab(onAdd: () -> Unit) {
  PoolFab(
      label = "Add pass",
      icon = Icons.Filled.Add,
      onClick = onAdd,
      modifier =
          Modifier.padding(bottom = PoolDimens.FabLift)
              .testTag(SubscriptionScreenTestTags.ADD_BUTTON),
  )
}

@Composable
private fun PassCard(
    subscription: Subscription,
    isActive: Boolean,
    entryCounts: Map<String, Int>,
    onOpen: (Subscription) -> Unit,
) {
  WalletCard(
      subscription = subscription,
      isActive = isActive,
      usedCount = entryCounts[subscription.id] ?: 0,
      onClick = { onOpen(subscription) },
      modifier = Modifier.testTag(SubscriptionScreenTestTags.SUBSCRIPTION_ITEM),
  )
}

/**
 * The active pass, then the others. They scroll as one list: enlarged text can make the active pass
 * alone taller than the page.
 */
@Composable
private fun Passes(
    subscriptions: List<Subscription>,
    activeId: String?,
    entryCounts: Map<String, Int>,
    onOpen: (Subscription) -> Unit,
    modifier: Modifier,
) {
  val active = subscriptions.find { it.id == activeId }
  val others = subscriptions.filter { it.id != activeId }
  val spacing = MaterialTheme.spacing
  LazyColumn(
      modifier = modifier.testTag(SubscriptionScreenTestTags.SUBSCRIPTION_LIST),
      contentPadding = PaddingValues(bottom = LIST_BOTTOM_PADDING),
      verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.md),
  ) {
    item {
      // Sets the active pass as far from the others as the page's header is from it.
      Box(Modifier.padding(bottom = spacing.lg - spacing.md)) {
        if (active == null) {
          NoActivePass()
        } else {
          PassCard(active, isActive = true, entryCounts, onOpen)
        }
      }
    }
    if (others.isNotEmpty()) {
      item {
        SectionHeader(
            title = if (active != null) OTHER_PASSES_TITLE else PASSES_TITLE,
            modifier = Modifier.testTag(SubscriptionScreenTestTags.OTHER_PASSES_HEADER),
        )
      }
    }
    items(others, key = { it.id }) { PassCard(it, isActive = false, entryCounts, onOpen) }
  }
}

/** Room under the list for the add button and its margins. */
private val LIST_BOTTOM_PADDING = 88.dp

private const val OTHER_PASSES_TITLE = "Other passes"
private const val PASSES_TITLE = "Passes"
