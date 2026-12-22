package com.github.se.pooltrack.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.MotionDurationScale

/** The two ends of an animation's progress. */
internal const val PROGRESS_START = 0f
internal const val PROGRESS_END = 1f

/** The duration scale the system applies when animations are turned off. */
private const val ANIMATIONS_OFF = 0f

/** Whether animations are on: `false` when the user turned them off in the system settings. */
@Composable
fun rememberMotionEnabled(): Boolean {
  val scope = rememberCoroutineScope()
  return remember(scope) {
    scope.coroutineContext[MotionDurationScale]?.scaleFactor != ANIMATIONS_OFF
  }
}
