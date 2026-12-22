package com.github.se.pooltrack.ui.subscription.passes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.github.se.pooltrack.model.subscription.Subscription
import com.github.se.pooltrack.ui.components.PoolButton
import com.github.se.pooltrack.ui.components.PoolButtonDialogHeight
import com.github.se.pooltrack.ui.components.PoolButtonStyle
import com.github.se.pooltrack.ui.components.PoolDialog
import com.github.se.pooltrack.ui.components.PoolDialogActionWeight
import com.github.se.pooltrack.ui.subscription.SubscriptionScreenTestTags
import com.github.se.pooltrack.ui.subscription.card.DELETION_ENTRIES_NOTE
import com.github.se.pooltrack.ui.theme.spacing

/**
 * Asks to confirm the deletion of [subscription]. [entryCount] is how many entries were made with
 * it: they stay in the history, which the dialog says.
 */
@Composable
fun DeletePassDialog(
    subscription: Subscription,
    entryCount: Int,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
  PoolDialog(
      title = "Delete this pass?",
      onDismissRequest = onDismiss,
      actions = {
        PoolButton(
            text = "Cancel",
            onClick = onDismiss,
            style = PoolButtonStyle.Text,
            height = PoolButtonDialogHeight,
            modifier =
                Modifier.weight(PoolDialogActionWeight)
                    .testTag(SubscriptionScreenTestTags.CANCEL_DELETE_BUTTON),
        )
        PoolButton(
            text = "Delete",
            onClick = onConfirm,
            style = PoolButtonStyle.Danger,
            height = PoolButtonDialogHeight,
            modifier =
                Modifier.weight(PoolDialogActionWeight)
                    .testTag(SubscriptionScreenTestTags.CONFIRM_DELETE_BUTTON),
        )
      },
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.md)) {
      Text(
          text = "\"${subscription.displayName}\" will be permanently removed.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      if (entryCount > 0) {
        Text(
            text = DELETION_ENTRIES_NOTE,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.testTag(SubscriptionScreenTestTags.DELETE_ENTRIES_NOTE),
        )
      }
    }
  }
}
