package com.github.se.pooltrack.ui.subscription

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.se.pooltrack.SecureWindow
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
import com.github.se.pooltrack.ui.subscription.card.PASS_MIME_TYPES
import com.github.se.pooltrack.ui.subscription.card.WalletCard
import com.github.se.pooltrack.ui.subscription.passes.DeletePassDialog
import com.github.se.pooltrack.ui.subscription.passes.PassDetailPage
import com.github.se.pooltrack.ui.subscription.passes.PassFormPage
import com.github.se.pooltrack.ui.subscription.passes.expiresAtEpochMilli
import com.github.se.pooltrack.ui.subscription.quickview.SubscriptionQuickViewScreen
import com.github.se.pooltrack.ui.theme.PoolDimens
import com.github.se.pooltrack.ui.theme.spacing
import kotlinx.coroutines.launch

object SubscriptionScreenTestTags {
  const val EMPTY_ADD_BUTTON = "SubscriptionScreenEmptyAddButton"
  const val SUBSCRIPTION_LIST = "SubscriptionScreenList"
  const val SUBSCRIPTION_ITEM = "SubscriptionScreenItem"
  const val OTHER_PASSES_HEADER = "SubscriptionScreenOtherPassesHeader"
  const val THUMBNAIL = "SubscriptionScreenThumbnail"
  const val PREVIEW = "SubscriptionScreenPreview"
  const val CANDY_EDGE = "SubscriptionScreenCandyEdge"
  const val VALIDITY_LABEL = "SubscriptionScreenValidityLabel"
  const val VALIDITY_BAR = "SubscriptionScreenValidityBar"
  const val SET_ACTIVE_BUTTON = "SubscriptionScreenSetActiveButton"
  const val EDIT_BUTTON = "SubscriptionScreenEditButton"
  const val ATTACH_PDF_BUTTON = "SubscriptionScreenAttachPdfButton"
  const val EDIT_NAME_FIELD = "SubscriptionScreenEditNameField"
  const val DELETE_BUTTON = "SubscriptionScreenDeleteButton"
  const val DELETE_ENTRIES_NOTE = "SubscriptionScreenDeleteEntriesNote"
  const val CONFIRM_DELETE_BUTTON = "SubscriptionScreenConfirmDeleteButton"
  const val CANCEL_DELETE_BUTTON = "SubscriptionScreenCancelDeleteButton"
  const val ADD_BUTTON = "SubscriptionScreenAddButton"
  const val DETAIL_PAGE = "SubscriptionScreenDetailPage"
  const val DETAIL_BACK_BUTTON = "SubscriptionScreenDetailBackButton"
  const val FORM_PAGE = "SubscriptionScreenFormPage"
  const val FORM_CLOSE_BUTTON = "SubscriptionScreenFormCloseButton"
  const val EXPIRATION_NONE_BUTTON = "SubscriptionScreenExpirationNoneButton"
  const val EXPIRATION_DATE_BUTTON = "SubscriptionScreenExpirationDateButton"
  const val EXPIRATION_ENTRIES_BUTTON = "SubscriptionScreenExpirationEntriesButton"
  const val EXPIRATION_ENTRIES_FIELD = "SubscriptionScreenExpirationEntriesField"
  const val ENTRIES_MINUS = "SubscriptionScreenEntriesMinus"
  const val ENTRIES_PLUS = "SubscriptionScreenEntriesPlus"
  const val EXPIRATION_PURCHASE_DATE_BUTTON = "SubscriptionScreenExpirationPurchaseDateButton"
  const val EXPIRES_LINE = "SubscriptionScreenExpiresLine"
  const val EXPIRATION_PRICE_FIELD = "SubscriptionScreenExpirationPriceField"
  const val EXPIRATION_CONFIRM_BUTTON = "SubscriptionScreenExpirationConfirmButton"
}

/** The page of the Passes tab that is open on top of the list, if any. */
private sealed interface PassPage {
  /** The detail of the pass with this id. */
  data class Detail(val id: String) : PassPage

  /** The form to edit the pass with this id. */
  data class Edit(val id: String) : PassPage

  /** The form to add the picked file as a pass. */
  data class Add(val uri: String) : PassPage
}

/**
 * SubscriptionScreen is the Passes tab: the active pass pinned on top as a wallet card, the other
 * passes unrolled below "Other passes". Tapping a card opens its page (edit and delete in the top
 * bar, "Set active" pinned at the bottom); editing and adding are full pages too, and only the
 * delete confirmation is a dialog. The profile avatar at the top right keeps the account reachable,
 * as on the other tabs.
 *
 * It deliberately does not display the active pass itself: that would just duplicate
 * [SubscriptionQuickViewScreen], which Home's FAB already opens for that.
 */
@Composable
fun SubscriptionScreen(
    viewModel: SubscriptionViewModel = viewModel(),
    navigationActions: NavigationActions? = null,
) {
  SecureWindow()
  val subscriptions by viewModel.subscriptions.collectAsState()
  val activeSubscription by viewModel.activeSubscription.collectAsState()
  val entryCountsBySubscriptionId by viewModel.entryCountsBySubscriptionId.collectAsState()
  var page by remember { mutableStateOf<PassPage?>(null) }
  var subscriptionPendingDeletion by remember { mutableStateOf<Subscription?>(null) }
  var subscriptionGettingPdf by remember { mutableStateOf<Subscription?>(null) }
  val snackbarHostState = remember { SnackbarHostState() }
  val coroutineScope = rememberCoroutineScope()

  val pickPdfLauncher =
      rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) page = PassPage.Add(uri.toString())
      }

  val attachPdfLauncher =
      rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        subscriptionGettingPdf?.let { target ->
          if (uri != null) viewModel.onAttachPdf(target.id, uri.toString())
        }
        subscriptionGettingPdf = null
      }

  // A page for a pass that no longer exists (deleted) falls back to the list.
  val current = page
  val pageSubscription =
      when (current) {
        is PassPage.Detail -> subscriptions.find { it.id == current.id }
        is PassPage.Edit -> subscriptions.find { it.id == current.id }
        else -> null
      }
  val openPage = if (current is PassPage.Add || pageSubscription != null) current else null

  // Back closes the open page: an edit goes back to its pass, the rest to the list.
  BackHandler(enabled = openPage != null) {
    page = if (openPage is PassPage.Edit) PassPage.Detail(openPage.id) else null
  }

  subscriptionPendingDeletion?.let { subscription ->
    DeletePassDialog(
        subscription = subscription,
        entryCount = entryCountsBySubscriptionId[subscription.id] ?: 0,
        onConfirm = {
          viewModel.onDeleteSubscription(subscription.id)
          subscriptionPendingDeletion = null
          page = null
        },
        onDismiss = { subscriptionPendingDeletion = null },
    )
  }

  when (openPage) {
    is PassPage.Add ->
        Scaffold { paddingValues ->
          PassFormPage(
              initial = null,
              pickedUri = openPage.uri,
              onClose = { page = null },
              onChangeFile = { pickPdfLauncher.launch(PASS_MIME_TYPES) },
              onConfirm = { name, expiresAtEpochMilli, maxEntries, price, purchasedAtEpochMilli ->
                viewModel.onSubscriptionPicked(
                    openPage.uri,
                    expiresAtEpochMilli,
                    maxEntries,
                    price,
                    name,
                    purchasedAtEpochMilli,
                )
                page = null
              },
              modifier = Modifier.padding(paddingValues),
          )
        }
    is PassPage.Edit ->
        Scaffold { paddingValues ->
          PassFormPage(
              initial = pageSubscription,
              pickedUri = null,
              onClose = { page = PassPage.Detail(openPage.id) },
              onConfirm = { name, expiresAtEpochMilli, maxEntries, price, purchasedAtEpochMilli ->
                viewModel.onEditSubscription(
                    openPage.id,
                    name,
                    expiresAtEpochMilli,
                    maxEntries,
                    price,
                    purchasedAtEpochMilli,
                )
                page = PassPage.Detail(openPage.id)
              },
              modifier = Modifier.padding(paddingValues),
          )
        }
    is PassPage.Detail ->
        Scaffold { paddingValues ->
          val subscription = checkNotNull(pageSubscription)
          PassDetailPage(
              subscription = subscription,
              isActive = subscription.id == activeSubscription?.id,
              usedCount = entryCountsBySubscriptionId[subscription.id] ?: 0,
              onBack = { page = null },
              onEdit = { page = PassPage.Edit(subscription.id) },
              onDelete = { subscriptionPendingDeletion = subscription },
              onSetActive = {
                viewModel.onSetActive(subscription.id)
                page = null
              },
              onAttachPdf = {
                subscriptionGettingPdf = subscription
                attachPdfLauncher.launch(PASS_MIME_TYPES)
              },
              modifier = Modifier.padding(paddingValues),
          )
        }
    null ->
        PassesList(
            subscriptions = subscriptions,
            activeId = activeSubscription?.id,
            entryCounts = entryCountsBySubscriptionId,
            snackbarHostState = snackbarHostState,
            onAdd = { pickPdfLauncher.launch(PASS_MIME_TYPES) },
            onOpen = { page = PassPage.Detail(it.id) },
            onAccountError = { message ->
              coroutineScope.launch { snackbarHostState.showSnackbar(message) }
            },
            navigationActions = navigationActions,
        )
  }
}

/** The list: the active pass pinned on top, the others below "Other passes", or the empty card. */
@Composable
private fun PassesList(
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
