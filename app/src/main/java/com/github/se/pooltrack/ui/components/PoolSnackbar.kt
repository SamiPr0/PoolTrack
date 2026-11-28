package com.github.se.pooltrack.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.theme.spacing

/**
 * A short message at the bottom of a screen, with an optional action (e.g. "Undo"). Mirrors the
 * `Snackbar / Action` component of the v2 Figma file.
 */
@Composable
fun PoolSnackbar(
    message: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: () -> Unit = {},
) {
  Surface(
      modifier = modifier.fillMaxWidth().heightIn(min = 48.dp),
      shape = MaterialTheme.shapes.small,
      color = MaterialTheme.colorScheme.inverseSurface,
      contentColor = MaterialTheme.colorScheme.inverseOnSurface,
  ) {
    Row(
        modifier = Modifier.padding(start = MaterialTheme.spacing.lg),
        verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
          text = message,
          style = MaterialTheme.typography.bodySmall,
          modifier = Modifier.weight(1f).padding(vertical = MaterialTheme.spacing.md),
      )
      if (actionLabel != null) {
        TextButton(onClick = onAction) {
          Text(actionLabel, color = MaterialTheme.colorScheme.inversePrimary)
        }
      }
    }
  }
}
