package com.github.se.pooltrack.ui.home.pass

import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.components.PoolButtonHaloElevation
import com.github.se.pooltrack.ui.theme.PillShape
import com.github.se.pooltrack.ui.theme.poolColors

/** Size of the QR icon. */
private val QrIconSize = 22.dp
private val NoElevation = 0.dp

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
  val pool = MaterialTheme.poolColors
  ExtendedFloatingActionButton(
      onClick = onClick,
      expanded = expanded,
      icon = {
        Icon(QrCodeIcon, contentDescription = "Show pass", modifier = Modifier.size(QrIconSize))
      },
      text = { Text("Show pass", style = MaterialTheme.typography.titleSmall) },
      modifier =
          if (locked) modifier
          else
              modifier.shadow(
                  PoolButtonHaloElevation,
                  PillShape,
                  ambientColor = pool.glowFab,
                  spotColor = pool.glowFab,
              ),
      shape = PillShape,
      containerColor = if (locked) pool.disabledContainer else pool.highlight,
      contentColor = if (locked) pool.onDisabled else pool.onHighlight,
      elevation =
          FloatingActionButtonDefaults.elevation(
              NoElevation,
              NoElevation,
              NoElevation,
              NoElevation,
          ),
  )
}
