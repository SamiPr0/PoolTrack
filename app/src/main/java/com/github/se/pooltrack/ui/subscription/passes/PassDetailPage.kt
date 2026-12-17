package com.github.se.pooltrack.ui.subscription.passes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import com.github.se.pooltrack.model.subscription.Subscription
import com.github.se.pooltrack.model.subscription.addedAt
import com.github.se.pooltrack.model.subscription.hasPdf
import com.github.se.pooltrack.ui.components.PoolButton
import com.github.se.pooltrack.ui.components.PoolButtonHeight
import com.github.se.pooltrack.ui.components.PoolButtonStyle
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
  // Room under the content, so its end can scroll clear of the floating "Set active".
  val setActiveClearance = PoolButtonHeight + spacing.xxl
  Box(
      modifier =
          modifier
              .fillMaxSize()
              .padding(horizontal = spacing.lg)
              .testTag(SubscriptionScreenTestTags.DETAIL_PAGE),
  ) {
    Column(modifier = Modifier.fillMaxSize()) {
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
      Column(
          modifier =
              Modifier.weight(1f)
                  .verticalScroll(rememberScrollState())
                  .padding(
                      top = spacing.lg,
                      bottom = if (isActive) spacing.lg else setActiveClearance,
                  ),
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
              modifier =
                  Modifier.fillMaxWidth().testTag(SubscriptionScreenTestTags.ATTACH_PDF_BUTTON),
          )
        }
      }
    }
    if (!isActive) {
      PoolButton(
          text = "Set active",
          onClick = onSetActive,
          modifier =
              Modifier.align(Alignment.BottomCenter)
                  .fillMaxWidth()
                  .padding(bottom = spacing.lg)
                  .testTag(SubscriptionScreenTestTags.SET_ACTIVE_BUTTON),
      )
    }
  }
}

/** The `Details card`: when the pass was added, what it cost and what an entry costs. */
@Composable
private fun DetailsCard(subscription: Subscription) {
  val rows = buildList {
    add("Added" to addedDateFormatter().format(subscription.addedAt))
    priceLabel(subscription)?.let { add("Price" to it) }
    pricePerEntryLabel(subscription)?.let { add("Per entry" to it) }
  }
  Surface(
      modifier = Modifier.fillMaxWidth(),
      shape = MaterialTheme.shapes.large,
      color = MaterialTheme.colorScheme.surfaceContainer,
      border = BorderStroke(PoolDimens.BorderHairline, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(modifier = Modifier.padding(horizontal = MaterialTheme.spacing.lg)) {
      rows.forEachIndexed { index, (label, value) ->
        if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        DetailRow(label, value)
      }
    }
  }
}

/** A label at the start and its value at the end. */
@Composable
private fun DetailRow(label: String, value: String) {
  Row(
      modifier = Modifier.fillMaxWidth().padding(vertical = MaterialTheme.spacing.s14),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.lg),
  ) {
    Text(
        text = label,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
        text = value,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.End,
        modifier = Modifier.weight(1f),
    )
  }
}
