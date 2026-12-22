package com.github.se.pooltrack.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.MotionDurationScale

/** Whether animations are on: `false` when the user turned them off in the system settings. */
@Composable
fun rememberMotionEnabled(): Boolean {
  val scope = rememberCoroutineScope()
  return remember(scope) { scope.coroutineContext[MotionDurationScale]?.scaleFactor != 0f }
}
