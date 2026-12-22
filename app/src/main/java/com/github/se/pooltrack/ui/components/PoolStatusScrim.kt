package com.github.se.pooltrack.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.theme.poolColors

private val ScrimHeight = 64.dp
/** Where the scrim starts to fade out, as a share of its height. */
private const val SCRIM_HOLD = 0.6f
private const val SCRIM_HOLD_ALPHA = 0.95f

/**
 * The fade under the status bar of every screen (`Status scrim` of the v2 Figma file), so content
 * scrolling up does not collide with the clock. Draw it above the screen, at the top.
 */
@Composable
fun PoolStatusScrim(modifier: Modifier = Modifier) {
  val color = MaterialTheme.poolColors.scrimTop
  Box(
      modifier
          .fillMaxWidth()
          .height(ScrimHeight)
          .background(
              Brush.verticalGradient(
                  0f to color,
                  SCRIM_HOLD to color.copy(alpha = SCRIM_HOLD_ALPHA),
                  1f to color.copy(alpha = 0f),
              )
          )
  )
}
