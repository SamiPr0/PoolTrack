package com.github.se.pooltrack.ui.subscription.passes

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.github.se.pooltrack.model.subscription.Subscription
import com.github.se.pooltrack.ui.subscription.SubscriptionViewModel

/**
 * The full page [page] of a pass: its detail, or the form to add or edit one. [page] must come from
 * [openPassPage], so that its pass is among [subscriptions]. [onShow] moves to another page, `null`
 * being the list.
 */
@Composable
internal fun PassPageContent(
    page: PassPage,
    subscriptions: List<Subscription>,
    activeId: String?,
    entryCounts: Map<String, Int>,
    viewModel: SubscriptionViewModel,
    onShow: (PassPage?) -> Unit,
    onPickFile: () -> Unit,
    onDelete: (Subscription) -> Unit,
    onAttachPdf: (Subscription) -> Unit,
) {
  Scaffold { paddingValues ->
    val modifier = Modifier.padding(paddingValues)
    when (page) {
      is PassPage.Add ->
          PassFormPage(
              initial = null,
              pickedUri = page.uri,
              onClose = { onShow(null) },
              onChangeFile = onPickFile,
              onConfirm = { name, expiresAtEpochMilli, maxEntries, price, purchasedAtEpochMilli ->
                viewModel.onSubscriptionPicked(
                    page.uri,
                    expiresAtEpochMilli,
                    maxEntries,
                    price,
                    name,
                    purchasedAtEpochMilli,
                )
                onShow(null)
              },
              modifier = modifier,
          )
      is PassPage.Edit ->
          PassFormPage(
              initial = subscriptions.find { it.id == page.id },
              pickedUri = null,
              onClose = { onShow(PassPage.Detail(page.id)) },
              onConfirm = { name, expiresAtEpochMilli, maxEntries, price, purchasedAtEpochMilli ->
                viewModel.onEditSubscription(
                    page.id,
                    name,
                    expiresAtEpochMilli,
                    maxEntries,
                    price,
                    purchasedAtEpochMilli,
                )
                onShow(PassPage.Detail(page.id))
              },
              modifier = modifier,
          )
      is PassPage.Detail -> {
        val subscription = subscriptions.first { it.id == page.id }
        PassDetailPage(
            subscription = subscription,
            isActive = subscription.id == activeId,
            usedCount = entryCounts[subscription.id] ?: 0,
            onBack = { onShow(null) },
            onEdit = { onShow(PassPage.Edit(subscription.id)) },
            onDelete = { onDelete(subscription) },
            onSetActive = {
              viewModel.onSetActive(subscription.id)
              onShow(null)
            },
            onAttachPdf = { onAttachPdf(subscription) },
            modifier = modifier,
        )
      }
    }
  }
}
