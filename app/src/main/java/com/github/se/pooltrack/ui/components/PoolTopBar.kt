package com.github.se.pooltrack.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.theme.spacing

/** The leading icon of a [PoolTopBar]. */
enum class TopBarLeading {
  Back,
  Close,
}

/**
 * The top bar of a page: a [leading] icon, the [title] and optional [actions] at the end. Mirrors
 * the `Top bar` component of the v2 Figma file. It has no container, so it blends into the page.
 * [leadingModifier] decorates the leading icon button, e.g. with a test tag.
 */
@Composable
fun PoolTopBar(
    title: String,
    onLeadingClick: () -> Unit,
    modifier: Modifier = Modifier,
    leading: TopBarLeading = TopBarLeading.Back,
    leadingModifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {},
) {
  Row(
      modifier = modifier.fillMaxWidth().height(48.dp),
      verticalAlignment = Alignment.CenterVertically,
  ) {
    IconButton(onClick = onLeadingClick, modifier = leadingModifier) {
      when (leading) {
        TopBarLeading.Back -> Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
        TopBarLeading.Close -> Icon(Icons.Filled.Close, contentDescription = "Close")
      }
    }
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f).padding(horizontal = MaterialTheme.spacing.xs),
    )
    actions()
  }
}
