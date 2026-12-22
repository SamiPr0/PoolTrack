package com.github.se.pooltrack.ui.home.pass

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.github.se.pooltrack.ui.components.PoolFab

/**
 * The gold "Show pass" button floating above the water bar (`Pass FAB` of the Figma file): a label
 * and a QR glyph while [expanded], the glyph alone once the screen is scrolled. [locked] grays it
 * out during the reopen cooldown; it stays clickable so tapping it can explain why.
 */
@Composable
fun PassFab(
    expanded: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    locked: Boolean = false,
) {
  PoolFab(
      label = "Show pass",
      icon = QrCodeIcon,
      onClick = onClick,
      modifier = modifier,
      expanded = expanded,
      locked = locked,
  )
}
