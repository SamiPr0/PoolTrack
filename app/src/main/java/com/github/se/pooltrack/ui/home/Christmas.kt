package com.github.se.pooltrack.ui.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import java.time.LocalDate
import java.time.Month
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/** The days of December on which the gift of the [SunkenTree] can be opened. */
private val CHRISTMAS_DAYS = 24..26

/** How long the gift takes to open. */
internal const val OPEN_MILLIS = 700

/** Whether [date] is between 24 and 26 December. */
fun isChristmas(date: LocalDate): Boolean =
    date.month == Month.DECEMBER && date.dayOfMonth in CHRISTMAS_DAYS

/** Whether the gift was opened, and how far (0 closed, 1 open) it has got. */
@Stable
internal class GiftState(private val scope: CoroutineScope, initiallyOpen: Boolean) {
  private val animation = Animatable(if (initiallyOpen) 1f else 0f)

  var isOpened by mutableStateOf(initiallyOpen)
    private set

  val openness: Float
    get() = animation.value

  fun open() {
    isOpened = true
    scope.launch { animation.animateTo(1f, tween(OPEN_MILLIS, easing = LinearEasing)) }
  }
}

@Composable
internal fun rememberGiftState(initiallyOpen: Boolean = false): GiftState {
  val scope = rememberCoroutineScope()
  return remember(scope) { GiftState(scope, initiallyOpen) }
}
