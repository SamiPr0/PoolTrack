package com.github.se.pooltrack.ui.account

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.github.se.pooltrack.model.auth.AuthUser
import com.github.se.pooltrack.ui.components.PoolAvatar
import com.github.se.pooltrack.ui.components.PoolButton
import com.github.se.pooltrack.ui.components.PoolButtonDialogHeight
import com.github.se.pooltrack.ui.components.PoolButtonStyle
import com.github.se.pooltrack.ui.components.PoolDialog
import com.github.se.pooltrack.ui.components.PoolDialogActionWeight
import com.github.se.pooltrack.ui.theme.spacing

/** The name shown for [user]: their display name, else their email, else a generic label. */
internal fun accountName(user: AuthUser): String =
    user.displayName?.takeIf { it.isNotBlank() }
        ?: user.email?.takeIf { it.isNotBlank() }
        ?: "Your Google account"

/**
 * The Account dialog opened from the avatar (the `Account` view of the v2 Figma file): who is
 * signed in, what the sign-in is for, the app version, and `Close` / `Sign out`.
 */
@Composable
fun AccountDialog(user: AuthUser, onDismiss: () -> Unit, onSignOut: () -> Unit) {
  PoolDialog(
      title = "Signed in",
      onDismissRequest = onDismiss,
      modifier = Modifier.testTag(AccountButtonTestTags.SIGN_OUT_DIALOG),
      actions = {
        PoolButton(
            text = "Close",
            onClick = onDismiss,
            modifier = Modifier.weight(PoolDialogActionWeight),
            style = PoolButtonStyle.Text,
            height = PoolButtonDialogHeight,
        )
        PoolButton(
            text = "Sign out",
            onClick = onSignOut,
            modifier =
                Modifier.weight(PoolDialogActionWeight)
                    .testTag(AccountButtonTestTags.SIGN_OUT_BUTTON),
            style = PoolButtonStyle.Confirm,
            height = PoolButtonDialogHeight,
        )
      },
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.lg)) {
      Row(
          horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.md),
          verticalAlignment = Alignment.CenterVertically,
      ) {
        PoolAvatar(initial = accountInitial(user))
        Text(
            text = accountName(user),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
      }
      Text(
          text = "Subscriptions and entries are backed up to the cloud.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      AppVersionText()
    }
  }
}
