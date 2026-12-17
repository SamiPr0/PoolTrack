package com.github.se.pooltrack.ui.history.entry

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.components.PoolButtonHeight
import com.github.se.pooltrack.ui.components.poolButtonHalo
import com.github.se.pooltrack.ui.theme.PillShape
import com.github.se.pooltrack.ui.theme.PoolDimens
import com.github.se.pooltrack.ui.theme.poolColors
import com.github.se.pooltrack.ui.theme.spacing

/**
 * The gold button that opens "Add past entry": its label while the list is at the top, only the
 * icon once it is scrolled ([expanded] false). Mirrors the `Add FAB` component of the v2 Figma
 * file: 56 high, a 56 circle when collapsed.
 */
@Composable
internal fun AddEntryFab(onClick: () -> Unit, expanded: Boolean, modifier: Modifier = Modifier) {
  val pool = MaterialTheme.poolColors
  Surface(
      onClick = onClick,
      modifier =
          modifier
              .poolButtonHalo()
              .defaultMinSize(minWidth = PoolButtonHeight)
              .height(PoolButtonHeight),
      shape = PillShape,
      color = pool.highlight,
      contentColor = pool.onHighlight,
  ) {
    Row(
        modifier =
            Modifier.padding(
                horizontal = if (expanded) MaterialTheme.spacing.xl else COLLAPSED_PADDING
            ),
        horizontalArrangement =
            Arrangement.spacedBy(MaterialTheme.spacing.s10, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
          Icons.Filled.Add,
          contentDescription = null,
          modifier = Modifier.size(PoolDimens.IconInButton),
      )
      if (expanded) Text(ADD_ENTRY_LABEL, style = MaterialTheme.typography.titleSmall)
    }
  }
}

internal const val ADD_ENTRY_LABEL = "Add past entry"

/** No side padding when only the icon shows. */
private val COLLAPSED_PADDING = 0.dp
