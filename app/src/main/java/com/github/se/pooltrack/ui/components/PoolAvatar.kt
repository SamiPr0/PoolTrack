package com.github.se.pooltrack.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.theme.PillShape

/**
 * The round profile avatar showing the user's [initial]. Mirrors the `Avatar / Profile` component
 * of the v2 Figma file. Pass [onClick] to make it open the account.
 */
@Composable
fun PoolAvatar(
    initial: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    description: String = "Profile",
) {
  val scheme = MaterialTheme.colorScheme
  val look = Modifier.size(40.dp).semantics { contentDescription = description }
  val content: @Composable () -> Unit = {
    Box(contentAlignment = Alignment.Center) {
      Text(
          text = initial.take(1).uppercase(),
          style = MaterialTheme.typography.titleMedium,
          color = scheme.onPrimaryContainer,
      )
    }
  }
  if (onClick == null) {
    Surface(
        modifier = modifier.then(look),
        shape = PillShape,
        color = scheme.primaryContainer,
        border = BorderStroke(1.dp, scheme.outlineVariant),
        content = content,
    )
  } else {
    Surface(
        onClick = onClick,
        modifier = modifier.then(look),
        shape = PillShape,
        color = scheme.primaryContainer,
        border = BorderStroke(1.dp, scheme.outlineVariant),
        content = content,
    )
  }
}
