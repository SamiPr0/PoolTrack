package com.github.se.pooltrack.ui.history

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.github.se.pooltrack.ui.theme.PillShape
import com.github.se.pooltrack.ui.theme.poolColors

/**
 * The gold button that opens "Add past entry": its label while the list is at the top, only the
 * icon once it is scrolled ([expanded] false). Mirrors the `Add FAB` component of the v2 Figma
 * file.
 */
@Composable
internal fun AddEntryFab(onClick: () -> Unit, expanded: Boolean, modifier: Modifier = Modifier) {
  val pool = MaterialTheme.poolColors
  ExtendedFloatingActionButton(
      onClick = onClick,
      icon = { Icon(Icons.Filled.Add, contentDescription = null) },
      text = { Text(ADD_ENTRY_LABEL) },
      expanded = expanded,
      shape = PillShape,
      containerColor = pool.highlight,
      contentColor = pool.onHighlight,
      modifier = modifier,
  )
}

internal const val ADD_ENTRY_LABEL = "Add past entry"
