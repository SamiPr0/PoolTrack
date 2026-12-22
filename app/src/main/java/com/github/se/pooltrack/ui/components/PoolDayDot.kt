package com.github.se.pooltrack.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.theme.PoolDimens
import com.github.se.pooltrack.ui.theme.poolColors

/** What a day of a week strip shows. */
enum class DayDotState {
  /** A past day with a swim: a filled disc with a check. */
  Done,
  /** Today, already swum: a filled disc with a dot. */
  DoneToday,
  /** A past day without a swim: a quiet disc. */
  Missed,
  /** Today, not swum yet: a gold ring around a gold dot. */
  Today,
  /** A coming day: a thin ring. */
  Future,
}

/** The diameter of a day dot. */
val PoolDayDotSize = 34.dp

private val InnerDotSize = 8.dp
private val CheckWidth = 11.dp
private val CheckHeight = 9.dp
private val CheckStrokeWidth = 2.5.dp
/** The elbow of the check, as shares of its width and height. */
private const val CHECK_ELBOW_X = 4f / 11f
private const val CHECK_START_Y = 5f / 9f

/**
 * One day of a week strip (`Dot` of the v2 Figma `Week strip`), the same on Home and History.
 * [ring], when set, draws a thick ring in that color around the dot, e.g. around a picked day.
 */
@Composable
fun PoolDayDot(state: DayDotState, modifier: Modifier = Modifier, ring: Color? = null) {
  val scheme = MaterialTheme.colorScheme
  val gold = MaterialTheme.poolColors.highlightStrong
  val outline = ring ?: gold.takeIf { state == DayDotState.Today }
  Box(
      modifier =
          modifier
              .size(PoolDayDotSize)
              .clip(CircleShape)
              .then(
                  when (state) {
                    DayDotState.Done,
                    DayDotState.DoneToday -> Modifier.background(scheme.primary)
                    DayDotState.Missed -> Modifier.background(scheme.surfaceContainerHigh)
                    DayDotState.Today -> Modifier
                    DayDotState.Future ->
                        Modifier.border(
                            BorderStroke(PoolDimens.BorderStrong, scheme.outlineVariant),
                            CircleShape,
                        )
                  }
              )
              .then(
                  if (outline == null) Modifier
                  else Modifier.border(PoolDimens.BorderFocus, outline, CircleShape)
              ),
      contentAlignment = Alignment.Center,
  ) {
    when (state) {
      DayDotState.Done -> CheckMark(scheme.onPrimary)
      DayDotState.DoneToday -> InnerDot(scheme.onPrimary)
      DayDotState.Today -> InnerDot(gold)
      DayDotState.Missed,
      DayDotState.Future -> Unit
    }
  }
}

@Composable
private fun InnerDot(color: Color) {
  Box(Modifier.size(InnerDotSize).background(color, CircleShape))
}

@Composable
private fun CheckMark(color: Color) {
  Canvas(Modifier.size(CheckWidth, CheckHeight)) {
    val path =
        Path().apply {
          moveTo(0f, size.height * CHECK_START_Y)
          lineTo(size.width * CHECK_ELBOW_X, size.height)
          lineTo(size.width, 0f)
        }
    drawPath(
        path,
        color,
        style = Stroke(CheckStrokeWidth.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
  }
}
