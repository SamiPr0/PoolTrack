package com.github.se.pooltrack.ui.subscription.passes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.model.subscription.Subscription
import com.github.se.pooltrack.ui.account.AccountButton
import com.github.se.pooltrack.ui.components.PoolButton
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
      snackbarHost = {
        SnackbarHost(
            snackbarHostState,
            modifier = Modifier.padding(start = spacing.lg, end = spacing.lg, bottom = spacing.md),
        ) { data ->
          PoolSnackbar(message = data.visuals.message)
        }
      },
      floatingActionButton = {
        if (subscriptions.isNotEmpty()) {
          PoolFab(
              label = "Add pass",
              icon = Icons.Filled.Add,
              onClick = onAdd,
              modifier =
                  Modifier.padding(bottom = PoolDimens.FabLift)
                      .testTag(SubscriptionScreenTestTags.ADD_BUTTON),
          )
        }
      },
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
        EmptyAddCard(onAdd = onAdd)
      } else {
        val active = subscriptions.find { it.id == activeId }
        val others = subscriptions.filter { it.id != activeId }
        if (active == null) {
          NoActivePass()
        } else {
          WalletCard(
              subscription = active,
              isActive = true,
              usedCount = entryCounts[active.id] ?: 0,
              onClick = { onOpen(active) },
              modifier = Modifier.testTag(SubscriptionScreenTestTags.SUBSCRIPTION_ITEM),
          )
        }
        LazyColumn(
            modifier = Modifier.weight(1f).testTag(SubscriptionScreenTestTags.SUBSCRIPTION_LIST),
            contentPadding = PaddingValues(bottom = LIST_BOTTOM_PADDING),
            verticalArrangement = Arrangement.spacedBy(spacing.md),
        ) {
          if (others.isNotEmpty()) {
            item {
              SectionHeader(
                  title = if (active != null) OTHER_PASSES_TITLE else PASSES_TITLE,
                  modifier = Modifier.testTag(SubscriptionScreenTestTags.OTHER_PASSES_HEADER),
              )
            }
          }
          items(others, key = { it.id }) { subscription ->
            WalletCard(
                subscription = subscription,
                isActive = false,
                usedCount = entryCounts[subscription.id] ?: 0,
                onClick = { onOpen(subscription) },
                modifier = Modifier.testTag(SubscriptionScreenTestTags.SUBSCRIPTION_ITEM),
            )
          }
        }
      }
    }
  }
}

/** What the list says when no pass is active: how to make one so. */
@Composable
internal fun NoActivePass(modifier: Modifier = Modifier) {
  Column(
      modifier = modifier,
      verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.md),
  ) {
    Text(
        text = "No active pass",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
    )
    Text(
        text = "Open a pass and tap Set active to use it.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

/** The empty state: a dashed card that says there are no passes and offers to add the first. */
@Composable
internal fun EmptyAddCard(onAdd: () -> Unit, modifier: Modifier = Modifier) {
  val color = MaterialTheme.colorScheme.outline
  val shape = MaterialTheme.shapes.large
  val corner = shape.topStart
  val spacing = MaterialTheme.spacing
  val density = LocalDensity.current
  val stroke =
      remember(density) {
        Stroke(
            width = with(density) { PoolDimens.BorderStrong.toPx() },
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(DASH_LENGTH, DASH_LENGTH)),
        )
      }
  Column(
      modifier =
          modifier
              .fillMaxWidth()
              .clip(shape)
              .drawBehind {
                drawRoundRect(
                    color = color,
                    cornerRadius = CornerRadius(corner.toPx(size, this)),
                    style = stroke,
                )
              }
              .padding(spacing.xl),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(spacing.md),
  ) {
    Box(Modifier.size(EMPTY_MARK_SIZE), contentAlignment = Alignment.Center) {
      Icon(
          Icons.Filled.Add,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(spacing.xxl),
      )
    }
    Text(
        text = "No passes yet",
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
    )
    Text(
        text = "Passes you add will show up here.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    PoolButton(
        text = "Add pass",
        onClick = onAdd,
        modifier =
            Modifier.width(EMPTY_BUTTON_WIDTH).testTag(SubscriptionScreenTestTags.EMPTY_ADD_BUTTON),
    )
  }
}

/** The room of the mark of the empty state, without a fill. */
private val EMPTY_MARK_SIZE = 64.dp

/** Room under the list for the add button and its margins. */
private val LIST_BOTTOM_PADDING = 88.dp

/** The width of the "Add pass" button of the empty state. */
private val EMPTY_BUTTON_WIDTH = 220.dp

/** Length of a dash, and of the gap after it, on the dashed border of the empty state. */
private const val DASH_LENGTH = 6f
private const val OTHER_PASSES_TITLE = "Other passes"
private const val PASSES_TITLE = "Passes"
