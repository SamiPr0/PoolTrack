// Co-authored-by: Claude Sonnet 5.6 <noreply@anthropic.com>
package com.github.se.pooltrack.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.theme.PillShape
import com.github.se.pooltrack.ui.theme.PoolDimens
import com.github.se.pooltrack.ui.theme.poolColors
import com.github.se.pooltrack.ui.theme.spacing

/** How far the glow reaches beyond the button on each side (a 176x92 ellipse on a 150x56 one). */
private val GlowSpreadHorizontal = 13.dp
private val GlowSpreadVertical = 18.dp

/**
 * The gold floating button of the v2 Figma file (`Pass FAB` and `Add FAB`): an [icon] and a [label]
 * while [expanded], a circle with the icon alone otherwise, over a soft radial glow. [locked] grays
 * it out and drops the glow; it stays clickable so a tap can explain why. The label is the
 * description of the icon when the text is hidden.
 */
@Composable
fun PoolFab(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    expanded: Boolean = true,
    locked: Boolean = false,
) {
  val scheme = MaterialTheme.colorScheme
  val pool = MaterialTheme.poolColors
  Surface(
      onClick = onClick,
      modifier =
          modifier
              .then(if (locked) Modifier else Modifier.fabGlow(pool.fabGlow))
              .defaultMinSize(minWidth = PoolDimens.Fab)
              .heightIn(min = PoolDimens.Fab),
      shape = PillShape,
      color = if (locked) scheme.surfaceVariant else pool.highlight,
      contentColor = if (locked) scheme.onSurfaceVariant else pool.onHighlight,
  ) {
    Row(
        modifier =
            if (expanded) {
              Modifier.padding(start = MaterialTheme.spacing.s20, end = MaterialTheme.spacing.xl)
            } else {
              Modifier
            },
        horizontalArrangement =
            Arrangement.spacedBy(MaterialTheme.spacing.s10, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
          icon,
          contentDescription = if (expanded) null else label,
          modifier = Modifier.size(PoolDimens.IconInButton),
      )
      if (expanded) Text(label, style = MaterialTheme.typography.titleSmall)
    }
  }
}

/** A radial [color] ellipse behind the button, fading out around it. */
private fun Modifier.fabGlow(color: Color): Modifier = drawBehind {
  val radius = size.width / 2 + GlowSpreadHorizontal.toPx()
  val verticalRadius = size.height / 2 + GlowSpreadVertical.toPx()
  scale(scaleX = 1f, scaleY = verticalRadius / radius, pivot = center) {
    drawCircle(
        brush =
            Brush.radialGradient(
                colors = listOf(color, color.copy(alpha = 0f)),
                center = Offset(center.x, center.y),
                radius = radius,
            ),
        radius = radius,
        center = center,
    )
  }
}
