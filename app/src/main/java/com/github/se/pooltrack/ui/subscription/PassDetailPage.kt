package com.github.se.pooltrack.ui.subscription

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.model.subscription.Subscription
import com.github.se.pooltrack.model.subscription.addedAt
import com.github.se.pooltrack.model.subscription.hasPdf
import com.github.se.pooltrack.ui.components.PoolButton
import com.github.se.pooltrack.ui.components.PoolButtonStyle
import com.github.se.pooltrack.ui.components.PoolTopBar
import com.github.se.pooltrack.ui.theme.spacing

/**
 * One pass on a page of its own: its wallet card, a details card (the file, when it was added, the
 * price) and, for a pass that is not active, a pinned "Set active". Editing and deleting are in the
 * top bar. A pass restored on a new device has no file yet, so the details offer to add it.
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
  Column(
      modifier =
          modifier
              .fillMaxSize()
              .padding(horizontal = spacing.lg)
              .testTag(SubscriptionScreenTestTags.DETAIL_PAGE),
  ) {
    PoolTopBar(
        title = "Pass",
        onLeadingClick = onBack,
        leadingModifier = Modifier.testTag(SubscriptionScreenTestTags.DETAIL_BACK_BUTTON),
    ) {
      IconButton(
          onClick = onEdit,
          modifier = Modifier.testTag(SubscriptionScreenTestTags.EDIT_BUTTON),
      ) {
        Icon(Icons.Filled.Edit, contentDescription = "Edit pass")
      }
      IconButton(
          onClick = onDelete,
          modifier = Modifier.testTag(SubscriptionScreenTestTags.DELETE_BUTTON),
      ) {
        Icon(Icons.Filled.Delete, contentDescription = "Delete pass")
      }
    }
    Column(
        modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
      WalletCard(
          subscription = subscription,
          isActive = isActive,
          usedCount = usedCount,
          showFooter = false,
      )
      Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = MaterialTheme.shapes.large,
          color = MaterialTheme.colorScheme.surfaceContainer,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Column(modifier = Modifier.padding(horizontal = spacing.lg)) {
          val rows =
              buildList<Pair<String, @Composable () -> Unit>> {
                add(
                    "File" to
                        {
                          if (subscription.hasPdf) {
                            PassThumbnail(uri = subscription.uri)
                          } else {
                            PoolButton(
                                text = "Add the file",
                                onClick = onAttachPdf,
                                style = PoolButtonStyle.Secondary,
                                height = 40.dp,
                                modifier =
                                    Modifier.testTag(SubscriptionScreenTestTags.ATTACH_PDF_BUTTON),
                            )
                          }
                        }
                )
                add("Added" to { DetailValue(addedDateFormatter().format(subscription.addedAt)) })
                subscription.price?.let { add("Price" to { DetailValue(formatAmount(it)) }) }
                pricePerEntryLabel(subscription)?.let { add("Per entry" to { DetailValue(it) }) }
              }
          rows.forEachIndexed { index, (label, value) ->
            if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            DetailRow(label, value)
          }
        }
      }
    }
    if (!isActive) {
      PoolButton(
          text = "Set active",
          onClick = onSetActive,
          modifier =
              Modifier.fillMaxWidth()
                  .padding(vertical = spacing.lg)
                  .testTag(SubscriptionScreenTestTags.SET_ACTIVE_BUTTON),
      )
    }
  }
}

@Composable
private fun DetailValue(text: String) {
  Text(
      text = text,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurface,
  )
}

/** A label at the start and its value at the end. */
@Composable
private fun DetailRow(label: String, value: @Composable () -> Unit) {
  Row(
      modifier = Modifier.fillMaxWidth().padding(vertical = MaterialTheme.spacing.md),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(
        text = label,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    value()
  }
}
