package com.github.se.pooltrack.ui.home.pass

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.github.se.pooltrack.ui.components.PoolFab
import com.github.se.pooltrack.ui.icons.QrCodeIcon

/**
 * The gold "Show pass" button floating above the water bar (`Pass FAB` of the Figma file). It keeps
 * its label however far the page is scrolled. [locked] grays it out during the reopen cooldown; it
 * stays clickable so tapping it can explain why.
 */
@Composable
fun PassFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    locked: Boolean = false,
) {
  PoolFab(
      label = "Show pass",
      icon = QrCodeIcon,
      onClick = onClick,
      modifier = modifier,
      locked = locked,
  )
}
