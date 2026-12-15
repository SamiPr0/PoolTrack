package com.github.se.pooltrack.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
      modifier = modifier.fillMaxWidth(),
      shadowElevation = 6.dp,
      shape = MaterialTheme.shapes.small,
      color = MaterialTheme.colorScheme.inverseSurface,
      contentColor = MaterialTheme.colorScheme.inverseOnSurface,
  ) {
    Row(
        modifier =
            Modifier.padding(horizontal = MaterialTheme.spacing.md, vertical = SNACKBAR_PADDING),
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
          text = message,
          style = MaterialTheme.typography.bodySmall,
          modifier = Modifier.weight(1f),
      )
      if (actionLabel != null) {
        Text(
            text = actionLabel,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.inversePrimary,
            modifier = Modifier.clickable(onClick = onAction),
        )
      }
    }
  }
}

/** Figma pads the snackbar 14 above and below, between the spacing steps md and lg. */
private val SNACKBAR_PADDING = 14.dp
