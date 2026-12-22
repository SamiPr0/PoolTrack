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
import com.github.se.pooltrack.ui.components.PROGRESS_END
import com.github.se.pooltrack.ui.components.PROGRESS_START
import java.time.LocalDate
import java.time.Month
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/** The days of December on which the gift of the [SunkenTree] can be opened. */
private const val FIRST_CHRISTMAS_DAY = 24
private const val LAST_CHRISTMAS_DAY = 26
private val CHRISTMAS_DAYS = FIRST_CHRISTMAS_DAY..LAST_CHRISTMAS_DAY

/**
 * How long the gift takes to open, and when on the way its lid is half off and its message shows.
 */
internal const val OPEN_MILLIS = 700
private const val HALF_OFF_MILLIS = 300
private const val MESSAGE_MILLIS = 500

/** The same moments as shares of the opening. */
internal const val OPENING_STAGE = HALF_OFF_MILLIS.toFloat() / OPEN_MILLIS
internal const val MESSAGE_AT = MESSAGE_MILLIS.toFloat() / OPEN_MILLIS

/** Whether [date] is between 24 and 26 December. */
fun isChristmas(date: LocalDate): Boolean =
    date.month == Month.DECEMBER && date.dayOfMonth in CHRISTMAS_DAYS

/** Whether the gift was opened, and how far it has got. */
@Stable
internal class GiftState(private val scope: CoroutineScope, initiallyOpen: Boolean) {
  private val animation = Animatable(if (initiallyOpen) PROGRESS_END else PROGRESS_START)

  var isOpened by mutableStateOf(initiallyOpen)
    private set

  val openness: Float
    get() = animation.value

  fun open() {
    isOpened = true
    scope.launch { animation.animateTo(PROGRESS_END, tween(OPEN_MILLIS, easing = LinearEasing)) }
  }
}

@Composable
internal fun rememberGiftState(initiallyOpen: Boolean = false): GiftState {
  val scope = rememberCoroutineScope()
  return remember(scope) { GiftState(scope, initiallyOpen) }
}
