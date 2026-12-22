package com.github.se.pooltrack.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import com.github.se.pooltrack.ui.theme.spacing

/**
 * A field that opens a picker: a [label] over the chosen [value], on a line (`Date field` and `Time
 * field` of the v2 Figma file). There is no box: the dialogs have no box in a box.
 */
@Composable
fun PoolPickerField(
    label: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.clickable(role = Role.Button, onClick = onClick)) {
    Column(modifier = Modifier.padding(vertical = MaterialTheme.spacing.sm)) {
      Text(
          text = label,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
          text = value,
          style = MaterialTheme.typography.bodyLarge,
          color = MaterialTheme.colorScheme.onSurface,
      )
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
  }
}
