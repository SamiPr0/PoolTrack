package com.github.se.pooltrack.ui.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp

/** How far past the top the page has to be pulled to tick. */
private val PullThreshold = 32.dp
private const val NOT_PULLED = 0f

/**
 * One soft haptic tick each time the user drags [threshold] pixels past the top of a page. It takes
 * none of the scroll, so the page behaves as without it.
 */
internal class PullTick(private val haptics: HapticFeedback, private val threshold: Float) :
    NestedScrollConnection {
  private var pulled = NOT_PULLED
  private var ticked = false

  override fun onPostScroll(
      consumed: Offset,
      available: Offset,
      source: NestedScrollSource,
  ): Offset {
    // Only what the page could not scroll is left: downwards, that means it is already at the top.
    if (source == NestedScrollSource.UserInput && available.y > NOT_PULLED) {
      pulled += available.y
      if (!ticked && pulled >= threshold) {
        ticked = true
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
      }
    }
    return Offset.Zero
  }

  /** The finger lifted: the next pull can tick again. */
  override suspend fun onPreFling(available: Velocity): Velocity {
    pulled = NOT_PULLED
    ticked = false
    return Velocity.Zero
  }
}

@Composable
internal fun rememberPullTick(): NestedScrollConnection {
  val haptics = LocalHapticFeedback.current
  val threshold = with(LocalDensity.current) { PullThreshold.toPx() }
  return remember(haptics, threshold) { PullTick(haptics, threshold) }
}
