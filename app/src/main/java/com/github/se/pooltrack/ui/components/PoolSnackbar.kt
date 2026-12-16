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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.theme.Elevation
import com.github.se.pooltrack.ui.theme.spacing

/**
 * A short message at the bottom of a screen, with an optional action (e.g. "Undo"). Mirrors the
 * `Snackbar / Action` component of the v2 Figma file: 12 dp on the sides, 14 dp above and below,
 * and a plain text action.
 */
@Composable
fun PoolSnackbar(
    message: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: () -> Unit = {},
) {
  val spacing = MaterialTheme.spacing
  Surface(
      modifier = modifier.fillMaxWidth(),
      shape = MaterialTheme.shapes.small,
      color = MaterialTheme.colorScheme.inverseSurface,
      contentColor = MaterialTheme.colorScheme.inverseOnSurface,
      shadowElevation = Elevation.Overlay,
  ) {
    Row(
        modifier = Modifier.padding(horizontal = spacing.md, vertical = SnackbarVerticalPadding),
        horizontalArrangement = Arrangement.spacedBy(spacing.md),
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
            modifier = Modifier.clickable(role = Role.Button, onClick = onAction),
        )
      }
    }
  }
}

/** The vertical padding of a snackbar (`space/14` in the v2 Figma file). */
private val SnackbarVerticalPadding = 14.dp
