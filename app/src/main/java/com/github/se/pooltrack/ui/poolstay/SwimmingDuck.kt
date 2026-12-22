package com.github.se.pooltrack.ui.poolstay

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.components.PROGRESS_END
import com.github.se.pooltrack.ui.components.PROGRESS_START
import com.github.se.pooltrack.ui.components.RubberDuck
import com.github.se.pooltrack.ui.components.rememberMotionEnabled
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.launch

private const val SWIM_MILLIS = 1200

/** The duck's seat on the ring, and its height when it does not bob. */
private const val SEAT = 0f
private const val RESTING = 0f

/** The duck itself, which moves; the node around it stays on its seat. */
internal const val SWIMMING_DUCK_BODY = "SwimmingDuckBody"

/** How far the duck swims: out to the right, back in from the left, and on to its seat. */
private val SwimSpan = 260.dp

/** Past this far to the right of its seat the duck is out, and comes back in from the left. */
private val SwimExit = 110.dp

/** Over this distance to and from the edges the duck fades. */
private val SwimFade = 40.dp

/** How deep the duck's path dips on the way. */
private val SwimDip = 38.dp

/** How far up and down the resting duck bobs, and how long one way takes. */
private val Bob = 2.dp
private const val BOB_MILLIS = 1000

private val MarkStroke = 1.5.dp

/** The wake behind the duck, as `(left, width, alpha)`, and its height and depth. */
private val Wake =
    listOf(
        Triple((-22).dp, 16.dp, 1f),
        Triple((-46).dp, 14.dp, 0.65f),
        Triple((-66).dp, 10.dp, 0.35f),
    )
private val WakeTop = 16.dp
private val WakeHeight = 5.dp

/** The squeak: short strokes by the head, as `(start x, start y, end x, end y)`. */
private val Squeak =
    listOf(
        listOf(32.dp, (-2).dp, 39.dp, (-7).dp),
        listOf(35.dp, 5.dp, 43.dp, 5.dp),
        listOf(30.dp, (-7).dp, 33.dp, (-14).dp),
    )

/** Where the duck is, from its seat, [phase] of the way round. */
internal fun swimOffsetX(phase: Float): Float {
  val travelled = SwimSpan.value * phase
  return if (travelled <= SwimExit.value) travelled else travelled - SwimSpan.value
}

/** How visible the duck is at [offsetX] from its seat: it fades out at the edges of its swim. */
internal fun swimAlpha(offsetX: Float): Float {
  val toEdge =
      if (offsetX > SEAT) SwimExit.value - offsetX else offsetX - (SwimExit.value - SwimSpan.value)
  return (toEdge / SwimFade.value).coerceIn(PROGRESS_START, PROGRESS_END)
}

/**
 * The [RubberDuck] on the countdown ring. It bobs, and a tap makes it squeak (a haptic tick) and
 * swim across and back to its seat; with animations turned off only the tick happens. It is a
 * hidden extra, so nothing here is announced.
 */
@Composable
internal fun SwimmingDuck(modifier: Modifier = Modifier) {
  val motion = rememberMotionEnabled()
  val haptics = LocalHapticFeedback.current
  val scope = rememberCoroutineScope()
  val swim = remember { Animatable(PROGRESS_END) }
  val swimming by remember { derivedStateOf { swim.value < PROGRESS_END } }
  val bob = if (motion) rememberBob() else null
  DuckAt(
      phase = { swim.value },
      bob = { bob?.value ?: RESTING },
      marks = swimming,
      modifier =
          modifier.pointerInput(Unit) {
            detectTapGestures {
              haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              if (motion) {
                scope.launch {
                  swim.snapTo(PROGRESS_START)
                  swim.animateTo(PROGRESS_END, tween(SWIM_MILLIS, easing = LinearEasing))
                }
              }
            }
          },
  )
}

/** The duck [phase] of the way round its swim, with its wake and squeak when [marks]. */
@Composable
internal fun DuckAt(
    phase: () -> Float,
    modifier: Modifier = Modifier,
    bob: () -> Float = { RESTING },
    marks: Boolean = true,
) {
  val color = MaterialTheme.colorScheme.primary
  Box(
      modifier =
          modifier
              .offset {
                val x = swimOffsetX(phase())
                val y = SwimDip.value * sin(PI * phase()).toFloat() + bob()
                IntOffset(x.dp.toPx().roundToInt(), y.dp.toPx().roundToInt())
              }
              .graphicsLayer { alpha = swimAlpha(swimOffsetX(phase())) }
              .drawBehind { if (marks) drawMarks(color) }
  ) {
    RubberDuck(Modifier.testTag(SWIMMING_DUCK_BODY))
  }
}

@Composable
private fun rememberBob(): State<Float> =
    rememberInfiniteTransition(label = "duck")
        .animateFloat(
            initialValue = -Bob.value,
            targetValue = Bob.value,
            animationSpec = infiniteRepeatable(tween(BOB_MILLIS), repeatMode = RepeatMode.Reverse),
            label = "duckBob",
        )

private fun DrawScope.drawMarks(color: Color) {
  val stroke = Stroke(width = MarkStroke.toPx())
  Wake.forEach { (left, width, alpha) ->
    drawOval(
        color,
        Offset(left.toPx(), WakeTop.toPx()),
        Size(width.toPx(), WakeHeight.toPx()),
        alpha = alpha,
        style = stroke,
    )
  }
  Squeak.forEach { (startX, startY, endX, endY) ->
    drawLine(
        color,
        Offset(startX.toPx(), startY.toPx()),
        Offset(endX.toPx(), endY.toPx()),
        strokeWidth = MarkStroke.toPx(),
        cap = StrokeCap.Round,
    )
  }
}
