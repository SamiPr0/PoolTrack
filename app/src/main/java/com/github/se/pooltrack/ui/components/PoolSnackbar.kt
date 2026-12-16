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
import com.github.se.pooltrack.ui.theme.Elevation
import com.github.se.pooltrack.ui.theme.spacing

/** The vertical padding of a snackbar that has no action (`space/14` in the v2 Figma file). */
private val MessageOnlyVerticalPadding = 14.dp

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
  val spacing = MaterialTheme.spacing
  Surface(
      modifier =
          modifier
              .fillMaxWidth()
              .then(if (actionLabel == null) Modifier else Modifier.heightIn(min = 48.dp)),
      shape = MaterialTheme.shapes.small,
      color = MaterialTheme.colorScheme.inverseSurface,
      contentColor = MaterialTheme.colorScheme.inverseOnSurface,
      shadowElevation = Elevation.Overlay,
  ) {
    Row(
        modifier = Modifier.padding(start = if (actionLabel == null) spacing.md else spacing.lg),
        verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
          text = message,
          style = MaterialTheme.typography.bodySmall,
          modifier =
              Modifier.weight(1f)
                  .padding(
                      vertical =
                          if (actionLabel == null) MessageOnlyVerticalPadding else spacing.md,
                  ),
      )
      if (actionLabel != null) {
        TextButton(onClick = onAction) {
          Text(actionLabel, color = MaterialTheme.colorScheme.inversePrimary)
        }
      }
    }
  }
}
