// Co-authored-by: Claude Sonnet 5.6 <noreply@anthropic.com>
package com.github.se.pooltrack.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import com.github.se.pooltrack.ui.theme.PillShape
import com.github.se.pooltrack.ui.theme.PoolDimens
import com.github.se.pooltrack.ui.theme.spacing

/**
 * A row of mutually exclusive [options], one of them [selected]. Mirrors the `Segmented control`
 * component of the v2 Figma file: a 48 dp pill, the selected segment filled with the ice-blue
 * container. [label] names an option; [optionModifier] decorates one segment, e.g. with a test tag.
 */
@Composable
fun <T> PoolSegmentedControl(
    options: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    label: (T) -> String,
    modifier: Modifier = Modifier,
    optionModifier: (T) -> Modifier = { Modifier },
) {
  val scheme = MaterialTheme.colorScheme
  Surface(
      modifier = modifier.fillMaxWidth().heightIn(min = PoolDimens.SegmentedControlHeight),
      shape = PillShape,
      color = scheme.surfaceContainer,
      border = poolHairlineBorder(),
  ) {
    Row(modifier = Modifier.padding(MaterialTheme.spacing.xs)) {
      options.forEach { option ->
        val isSelected = option == selected
        Box(
            modifier =
                Modifier.weight(1f)
                    .heightIn(min = PoolDimens.SegmentHeight)
                    .then(optionModifier(option))
                    .selectable(
                        selected = isSelected,
                        onClick = { onSelect(option) },
                        role = Role.RadioButton,
                    ),
            contentAlignment = Alignment.Center,
        ) {
          Surface(
              modifier = Modifier.fillMaxWidth().heightIn(min = PoolDimens.SegmentHeight),
              shape = PillShape,
              color = if (isSelected) scheme.primaryContainer else scheme.surfaceContainer,
          ) {
            Box(contentAlignment = Alignment.Center) {
              ShrinkToFitText(
                  text = label(option),
                  style = MaterialTheme.typography.labelLarge,
                  color = if (isSelected) scheme.onPrimaryContainer else scheme.onSurfaceVariant,
              )
            }
          }
        }
      }
    }
  }
}
