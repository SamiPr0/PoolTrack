package com.github.se.pooltrack.ui.history.entry

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.github.se.pooltrack.ui.components.PoolFab

/**
 * The gold button that opens "Add past entry": its label while the list is at the top, only the
 * icon once it is scrolled ([expanded] false). Mirrors the `Add FAB` component of the v2 Figma
 * file.
 */
@Composable
internal fun AddEntryFab(onClick: () -> Unit, expanded: Boolean, modifier: Modifier = Modifier) {
  PoolFab(
      label = ADD_ENTRY_LABEL,
      icon = Icons.Filled.Add,
      onClick = onClick,
      modifier = modifier,
      expanded = expanded,
  )
}

internal const val ADD_ENTRY_LABEL = "Add past entry"
