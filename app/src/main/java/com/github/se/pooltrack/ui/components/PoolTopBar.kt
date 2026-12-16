package com.github.se.pooltrack.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.github.se.pooltrack.ui.theme.PillShape
import com.github.se.pooltrack.ui.theme.PoolDimens
import com.github.se.pooltrack.ui.theme.spacing

/** The leading icon of a [PoolTopBar]. */
enum class TopBarLeading {
  Back,
  Close,
}

/** The size of the round icon buttons of a centred top bar. */
val PoolTopBarButtonSize = PoolDimens.IconButton

/**
 * The top bar of a page: a [leading] icon, the [title] and optional [actions] at the end. Mirrors
 * the `Top bar` component of the v2 Figma file. It has no container, so it blends into the page.
 * [leadingModifier] decorates the leading icon button, e.g. with a test tag.
 *
 * With [centered] the leading icon sits in an outlined 44 dp circle and the [title] is centred
 * between it and the [actions] (each a [PoolTopBarAction]); otherwise the title is left-aligned.
 */
@Composable
fun PoolTopBar(
    title: String,
    onLeadingClick: () -> Unit,
    modifier: Modifier = Modifier,
    leading: TopBarLeading = TopBarLeading.Back,
    leadingModifier: Modifier = Modifier,
    centered: Boolean = false,
    actions: @Composable RowScope.() -> Unit = {},
) {
  val scheme = MaterialTheme.colorScheme
  Row(
      modifier = modifier.fillMaxWidth().height(PoolDimens.TopBarHeight),
      verticalAlignment = Alignment.CenterVertically,
  ) {
    val icon: @Composable () -> Unit = {
      when (leading) {
        TopBarLeading.Back -> Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
        TopBarLeading.Close -> Icon(Icons.Filled.Close, contentDescription = "Close")
      }
    }
    if (centered) {
      Surface(
          onClick = onLeadingClick,
          modifier = leadingModifier.size(PoolTopBarButtonSize),
          shape = PillShape,
          color = scheme.surfaceContainer,
          border = BorderStroke(PoolDimens.BorderHairline, scheme.outlineVariant),
      ) {
        Box(contentAlignment = Alignment.Center) { icon() }
      }
    } else {
      IconButton(onClick = onLeadingClick, modifier = leadingModifier, content = icon)
    }
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = scheme.onSurface,
        textAlign = if (centered) TextAlign.Center else TextAlign.Start,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f).padding(horizontal = MaterialTheme.spacing.xs),
    )
    if (centered) {
      // Keeps the title centred when there is no action.
      Row(
          modifier = Modifier.widthIn(min = PoolTopBarButtonSize),
          horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.xs),
          content = actions,
      )
    } else {
      actions()
    }
  }
}

/**
 * An action of a centred [PoolTopBar]: an [icon] in a filled 44 dp circle, read as [description].
 */
@Composable
fun PoolTopBarAction(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  Surface(
      onClick = onClick,
      modifier = modifier.size(PoolTopBarButtonSize),
      shape = PillShape,
      color = MaterialTheme.colorScheme.surfaceContainer,
  ) {
    Box(contentAlignment = Alignment.Center) {
      Icon(
          icon,
          contentDescription = description,
          modifier = Modifier.size(PoolDimens.IconInButton),
      )
    }
  }
}
