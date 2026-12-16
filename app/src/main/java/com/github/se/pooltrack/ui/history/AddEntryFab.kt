package com.github.se.pooltrack.ui.history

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
import com.github.se.pooltrack.ui.components.poolButtonHalo
import com.github.se.pooltrack.ui.theme.PillShape
import com.github.se.pooltrack.ui.theme.poolColors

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
      modifier = modifier.poolButtonHalo().defaultMinSize(minWidth = FAB_SIZE).height(FAB_SIZE),
      shape = PillShape,
      color = pool.highlight,
      contentColor = pool.onHighlight,
  ) {
    Row(
        modifier =
            Modifier.padding(horizontal = if (expanded) EXPANDED_PADDING else COLLAPSED_PADDING),
        horizontalArrangement = Arrangement.spacedBy(ICON_LABEL_GAP, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(ICON_SIZE))
      if (expanded) Text(ADD_ENTRY_LABEL, style = MaterialTheme.typography.titleSmall)
    }
  }
}

private val FAB_SIZE = 56.dp
private val EXPANDED_PADDING = 24.dp

internal const val ADD_ENTRY_LABEL = "Add past entry"

/** No side padding when only the icon shows. */
private val COLLAPSED_PADDING = 0.dp

/** The gap between the add icon and its label (`Add FAB` in Figma). */
private val ICON_LABEL_GAP = 10.dp

/** The size of the add icon. */
private val ICON_SIZE = 22.dp
