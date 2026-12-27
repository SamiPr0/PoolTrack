// Co-authored-by: Claude Sonnet 5.6 <noreply@anthropic.com>
package com.github.se.pooltrack.ui.components

import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.theme.PillShape
import com.github.se.pooltrack.ui.theme.PoolDimens
import com.github.se.pooltrack.ui.theme.spacing

private val ChipHeight = 36.dp

/**
 * A pill to filter or pick one of a few values. Mirrors the `Filter chip` component of the v2 Figma
 * file: outlined when not [selected], a filled ice-blue container when selected.
 */
@Composable
fun PoolFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  val scheme = MaterialTheme.colorScheme
  FilterChip(
      selected = selected,
      onClick = onClick,
      label = { Text(label, style = MaterialTheme.typography.labelLarge) },
      leadingIcon = if (selected) ({ CheckIcon() }) else null,
      modifier = modifier.heightIn(min = ChipHeight),
      shape = PillShape,
      colors =
          FilterChipDefaults.filterChipColors(
              containerColor = Color.Transparent,
              labelColor = scheme.onSurfaceVariant,
              selectedContainerColor = scheme.primaryContainer,
              selectedLabelColor = scheme.onPrimaryContainer,
          ),
      border =
          FilterChipDefaults.filterChipBorder(
              enabled = true,
              selected = selected,
              borderColor = scheme.outline,
              selectedBorderColor = Color.Transparent,
              borderWidth = PoolDimens.BorderHairline,
              selectedBorderWidth = MaterialTheme.spacing.none,
          ),
  )
}

@Composable
private fun CheckIcon() {
  Icon(
      Icons.Filled.Check,
      contentDescription = null,
      // 12 dp from the pill edge: the chip itself already pads 8 dp.
      modifier =
          Modifier.padding(start = MaterialTheme.spacing.xs).size(FilterChipDefaults.IconSize),
  )
}
