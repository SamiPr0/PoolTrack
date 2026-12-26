package com.github.se.pooltrack.ui.subscription.passes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.github.se.pooltrack.model.subscription.Subscription
import com.github.se.pooltrack.model.subscription.addedAt
import com.github.se.pooltrack.model.subscription.hasPdf
import com.github.se.pooltrack.ui.components.PoolButton
import com.github.se.pooltrack.ui.components.PoolButtonHeight
import com.github.se.pooltrack.ui.components.PoolButtonStyle
import com.github.se.pooltrack.ui.components.PoolDetail
import com.github.se.pooltrack.ui.components.PoolDetailsCard
import com.github.se.pooltrack.ui.components.PoolTopBar
import com.github.se.pooltrack.ui.components.PoolTopBarAction
import com.github.se.pooltrack.ui.subscription.SubscriptionScreenTestTags
import com.github.se.pooltrack.ui.subscription.card.PassPreview
import com.github.se.pooltrack.ui.subscription.card.WalletCard
import com.github.se.pooltrack.ui.subscription.card.addedDateFormatter
import com.github.se.pooltrack.ui.subscription.card.priceLabel
import com.github.se.pooltrack.ui.subscription.card.pricePerEntryLabel
import com.github.se.pooltrack.ui.theme.PoolDimens
import com.github.se.pooltrack.ui.theme.spacing

/**
 * One pass on a page of its own: its wallet card, a details card (when it was added, the price, the
 * price per entry), the file itself as a preview and, for a pass that is not active, a pinned "Set
 * active" over the bottom of the page. Editing and deleting are in the top bar. A pass restored on
 * a new device has no file yet, so the preview is a button to add it.
 */
@Composable
fun PassDetailPage(
    subscription: Subscription,
    isActive: Boolean,
    usedCount: Int,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onSetActive: () -> Unit,
    onAttachPdf: () -> Unit,
    modifier: Modifier = Modifier,
) {
  val spacing = MaterialTheme.spacing
  Box(
      modifier =
          modifier
              .fillMaxSize()
              .padding(start = spacing.lg, top = PoolDimens.PageTop, end = spacing.lg)
              .testTag(SubscriptionScreenTestTags.DETAIL_PAGE),
  ) {
    Column(modifier = Modifier.fillMaxSize()) {
      DetailTopBar(onBack = onBack, onEdit = onEdit, onDelete = onDelete)
      DetailBody(
          subscription = subscription,
          isActive = isActive,
          usedCount = usedCount,
          onAttachPdf = onAttachPdf,
          modifier = Modifier.weight(1f),
      )
    }
    if (!isActive) {
      PoolButton(
          text = "Set active",
          onClick = onSetActive,
          modifier =
              Modifier.align(Alignment.BottomCenter)
                  .fillMaxWidth()
                  .padding(bottom = spacing.s20)
                  .testTag(SubscriptionScreenTestTags.SET_ACTIVE_BUTTON),
      )
    }
  }
}

/** The page's top bar: back, then edit and delete. */
@Composable
private fun DetailTopBar(onBack: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit) {
  PoolTopBar(
      title = "Pass",
      onLeadingClick = onBack,
      centered = true,
      leadingModifier = Modifier.testTag(SubscriptionScreenTestTags.DETAIL_BACK_BUTTON),
  ) {
    PoolTopBarAction(
        icon = Icons.Filled.Edit,
        description = "Edit pass",
        onClick = onEdit,
        modifier = Modifier.testTag(SubscriptionScreenTestTags.EDIT_BUTTON),
    )
    PoolTopBarAction(
        icon = Icons.Filled.Delete,
        description = "Delete pass",
        onClick = onDelete,
        modifier = Modifier.testTag(SubscriptionScreenTestTags.DELETE_BUTTON),
    )
  }
}

/** The scrolling part: the wallet card, the details, and the file or the button that adds it. */
@Composable
private fun DetailBody(
    subscription: Subscription,
    isActive: Boolean,
    usedCount: Int,
    onAttachPdf: () -> Unit,
    modifier: Modifier = Modifier,
) {
  val spacing = MaterialTheme.spacing
  // Room under the content, so its end can scroll clear of the floating "Set active".
  val setActiveClearance = PoolButtonHeight + spacing.xxl
  Column(
      modifier =
          modifier
              .verticalScroll(rememberScrollState())
              .padding(top = spacing.lg, bottom = if (isActive) spacing.lg else setActiveClearance),
      verticalArrangement = Arrangement.spacedBy(spacing.lg),
  ) {
    WalletCard(
        subscription = subscription,
        isActive = isActive,
        usedCount = usedCount,
        showExtras = false,
    )
    DetailsCard(subscription)
    if (subscription.hasPdf) {
      // The preview wrap of the Figma file adds 12 dp above the preview.
      PassPreview(uri = subscription.uri, modifier = Modifier.padding(top = spacing.md))
    } else {
      PoolButton(
          text = "Add the file",
          onClick = onAttachPdf,
          style = PoolButtonStyle.Secondary,
          modifier = Modifier.fillMaxWidth().testTag(SubscriptionScreenTestTags.ATTACH_PDF_BUTTON),
      )
    }
  }
}

/** The `Details card`: when the pass was added, what it cost and what an entry costs. */
@Composable
private fun DetailsCard(subscription: Subscription) {
  val rows = buildList {
    add(PoolDetail("Added", addedDateFormatter().format(subscription.addedAt)))
    priceLabel(subscription)?.let { add(PoolDetail("Price", it)) }
    pricePerEntryLabel(subscription)?.let { add(PoolDetail("Per entry", it)) }
  }
  PoolDetailsCard(rows)
}
