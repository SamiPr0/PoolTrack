package com.github.se.pooltrack.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.Dp
import com.github.se.pooltrack.ui.theme.PoolDimens
import com.github.se.pooltrack.ui.theme.poolColors

private const val SCRIM_HOLD_ALPHA = 0.95f

/**
 * The fade under the status bar of every screen (`Status scrim` of the v2 Figma file), so content
 * scrolling up does not collide with the clock. Draw it above the screen, at the top.
 *
 * It covers the status bar and fades out before [PoolDimens.PageTop], where the pages start their
 * content, so it never dims a page that is not scrolled.
 */
@Composable
fun PoolStatusScrim(
    modifier: Modifier = Modifier,
    statusBarHeight: Dp = WindowInsets.statusBars.asPaddingValues().calculateTopPadding(),
) {
  val color = MaterialTheme.poolColors.scrimTop
  val height = statusBarHeight + PoolDimens.PageTop
  Box(
      modifier
          .fillMaxWidth()
          .height(height)
          .background(
              Brush.verticalGradient(
                  0f to color,
                  statusBarHeight / height to color.copy(alpha = SCRIM_HOLD_ALPHA),
                  1f to color.copy(alpha = 0f),
              )
          )
  )
}
