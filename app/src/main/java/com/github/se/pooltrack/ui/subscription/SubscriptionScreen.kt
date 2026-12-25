package com.github.se.pooltrack.ui.subscription

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.se.pooltrack.SecureWindow
import com.github.se.pooltrack.model.subscription.Subscription
import com.github.se.pooltrack.ui.navigation.NavigationActions
import com.github.se.pooltrack.ui.subscription.card.PASS_MIME_TYPES
import com.github.se.pooltrack.ui.subscription.passes.DeletePassDialog
import com.github.se.pooltrack.ui.subscription.passes.PassPage
import com.github.se.pooltrack.ui.subscription.passes.PassPageContent
import com.github.se.pooltrack.ui.subscription.passes.PassesList
import com.github.se.pooltrack.ui.subscription.passes.openPassPage
import com.github.se.pooltrack.ui.subscription.passes.pageBehind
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

  val openPage = openPassPage(page, subscriptions)

  BackHandler(enabled = openPage != null) { page = openPage?.let(::pageBehind) }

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

  if (openPage == null) {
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
  } else {
    PassPageContent(
        page = openPage,
        subscriptions = subscriptions,
        activeId = activeSubscription?.id,
        entryCounts = entryCountsBySubscriptionId,
        viewModel = viewModel,
        onShow = { page = it },
        onPickFile = { pickPdfLauncher.launch(PASS_MIME_TYPES) },
        onDelete = { subscriptionPendingDeletion = it },
        onAttachPdf = {
          subscriptionGettingPdf = it
          attachPdfLauncher.launch(PASS_MIME_TYPES)
        },
    )
  }
}
