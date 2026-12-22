package com.github.se.pooltrack.ui.home

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.github.se.pooltrack.ui.components.PROGRESS_END
import com.github.se.pooltrack.ui.components.PROGRESS_START
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// Everything here is in the units of the Figma frames of the sunken tree (108 x 124).

private const val SHADOW_ALPHA = 0.55f
private const val GIFT_SHADE_ALPHA = 0.18f

/** How far the gift's two bow loops lean. */
private const val BOW_TILT_DEGREES = 22f

private const val STAR_VERTICES = 10
/** Where the first point of a star is, in radians: straight up. */
private const val STAR_START_ANGLE = -PI / 2
private const val STAR_INNER_RATIO = 0.5f

/** The lid's move and turn (anticlockwise) in the `Opening` and `Open` frames. */
private val LidOpening = LidPose(dx = 3f, dy = -5f, degrees = 12f)
private val LidOpen = LidPose(dx = 4f, dy = -17.5f, degrees = 24f)

/** The centre of the lid with its bow, which the lid turns around. */
private val LidPivot = Offset(21f, 10.5f)

private data class LidPose(val dx: Float, val dy: Float, val degrees: Float)

/** A soft gold halo: its centre and size. */
private data class Halo(val center: Offset, val width: Float, val height: Float)

private val ClosedHalo = Halo(Offset(87f, 103f), 80f, 60f)
private val OpeningHalo = Halo(Offset(87f, 96f), 104f, 80f)
private val OpenHalo = Halo(Offset(87f, 84f), 132f, 112f)
private val StarHalo = Halo(Offset(46f, 8f), 60f, 48f)

/** Circles and stars as `(left, top, size)`. */
private val ClosedSparkles =
    listOf(Triple(64f, 78f, 9f), Triple(103f, 70f, 11f), Triple(96f, 88f, 7f))
private val OpenSparkles = listOf(Triple(82f, 74f, 10f), Triple(66f, 50f, 7f), Triple(96f, 48f, 8f))
private val OpeningBubbles = listOf(Triple(82f, 80f, 5f), Triple(98f, 74f, 4f))
private val OpenBubbles =
    listOf(Triple(70f, 66f, 6f), Triple(80f, 44f, 5f), Triple(100f, 30f, 6f), Triple(92f, 12f, 4f))

private val BubbleStroke = 1.5.dp

/** The parts of the gift, as in its Figma frame. */
private val Shadow = Rect(Offset(1.5f, 34f), Size(39f, 7f))
private val Box = Rect(Offset(4.5f, 14f), Size(33f, 22f))
private val BoxCorner = CornerRadius(3f)
private val Shade = Rect(Offset(4.5f, 32f), Size(33f, 4f))
private val ShadeCorner = CornerRadius(1.5f)
private val BoxRibbon = Rect(Offset(18.5f, 14f), Size(5f, 22f))
private val InsideLight = Rect(Offset(6.5f, 13f), Size(29f, 4f))
private val Lid = Rect(Offset(3f, 10f), Size(36f, 7f))
private val LidCorner = CornerRadius(2.5f)
private val LidRibbon = Rect(Offset(18.5f, 10f), Size(5f, 7f))
private val LeftLoop = Rect(Offset(8f, 4f), Size(11f, 7f))
private val RightLoop = Rect(Offset(23f, 4f), Size(11f, 7f))
private val Knot = Rect(Offset(18.5f, 7.5f), Size(5f, 5f))

/** A value that goes from [closed] through [opening] to [open] as the gift opens. */
private fun stage(openness: Float, closed: Float, opening: Float, open: Float): Float =
    if (openness < OPENING_STAGE) lerp(closed, opening, openness / OPENING_STAGE)
    else lerp(opening, open, (openness - OPENING_STAGE) / (PROGRESS_END - OPENING_STAGE))

private fun stage(openness: Float, closed: Halo, opening: Halo, open: Halo) =
    Halo(
        Offset(
            stage(openness, closed.center.x, opening.center.x, open.center.x),
            stage(openness, closed.center.y, opening.center.y, open.center.y),
        ),
        stage(openness, closed.width, opening.width, open.width),
        stage(openness, closed.height, opening.height, open.height),
    )

private fun DrawScope.drawHalo(color: Color, halo: Halo, alpha: Float) {
  scale(PROGRESS_END, halo.height / halo.width, halo.center) {
    drawCircle(
        Brush.radialGradient(
            listOf(color, color.copy(alpha = PROGRESS_START)),
            center = halo.center,
            radius = halo.width / 2,
        ),
        radius = halo.width / 2,
        center = halo.center,
        alpha = alpha,
    )
  }
}

/** A five-pointed star with its first point up. */
internal fun DrawScope.drawStar(
    color: Color,
    center: Offset,
    radius: Float,
    alpha: Float = PROGRESS_END,
) {
  val path = Path()
  repeat(STAR_VERTICES) { i ->
    val r = if (i % 2 == 0) radius else radius * STAR_INNER_RATIO
    val angle = 2 * PI * i / STAR_VERTICES + STAR_START_ANGLE
    val x = center.x + r * cos(angle).toFloat()
    val y = center.y + r * sin(angle).toFloat()
    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
  }
  path.close()
  drawPath(path, color, alpha)
}

/**
 * The halos behind the gift while it can be opened or is open. [pulse] is how bright the halo of
 * the closed gift is right now.
 */
internal fun DrawScope.drawGiftHalos(glow: Color, openness: Float, pulse: Float) {
  val halo = stage(openness, ClosedHalo, OpeningHalo, OpenHalo)
  drawHalo(glow, halo, lerp(pulse, PROGRESS_END, openness))
  if (openness > OPENING_STAGE) {
    drawHalo(glow, StarHalo, (openness - OPENING_STAGE) / (PROGRESS_END - OPENING_STAGE))
  }
}

/**
 * The stars around a closed or open gift and, with [bubbles], the ones coming out of it as it
 * opens.
 */
internal fun DrawScope.drawGiftSparkles(
    gold: Color,
    bubble: Color,
    openness: Float,
    pulse: Float,
    bubbles: Boolean,
) {
  val (sparkles, alpha) =
      when {
        openness == PROGRESS_START -> ClosedSparkles to pulse
        openness > OPENING_STAGE -> OpenSparkles to openness
        else -> emptyList<Triple<Float, Float, Float>>() to PROGRESS_START
      }
  sparkles.forEach { (x, y, size) ->
    drawStar(gold, Offset(x + size / 2, y + size / 2), size / 2, alpha)
  }
  if (bubbles && openness > PROGRESS_START) {
    val rising = if (openness > OPENING_STAGE) OpenBubbles else OpeningBubbles
    rising.forEach { (x, y, size) ->
      drawCircle(
          bubble,
          radius = size / 2,
          center = Offset(x + size / 2, y + size / 2 + (PROGRESS_END - openness) * size),
          style = Stroke(width = BubbleStroke.value),
      )
    }
  }
}

/** The gift, in the units of its own frame: box, shade, ribbon, and the lid with its bow. */
internal fun DrawScope.drawGift(gold: Color, red: Color, background: Color, openness: Float) {
  drawOval(background.copy(alpha = SHADOW_ALPHA), Shadow.topLeft, Shadow.size)
  drawRoundRect(red, Box.topLeft, Box.size, BoxCorner)
  drawRoundRect(background.copy(alpha = GIFT_SHADE_ALPHA), Shade.topLeft, Shade.size, ShadeCorner)
  drawRect(gold, BoxRibbon.topLeft, BoxRibbon.size)
  if (openness > PROGRESS_START) drawRect(gold, InsideLight.topLeft, InsideLight.size)
  translate(
      stage(openness, PROGRESS_START, LidOpening.dx, LidOpen.dx),
      stage(openness, PROGRESS_START, LidOpening.dy, LidOpen.dy),
  ) {
    rotate(-stage(openness, PROGRESS_START, LidOpening.degrees, LidOpen.degrees), LidPivot) {
      drawLid(gold, red)
    }
  }
}

private fun DrawScope.drawLid(gold: Color, red: Color) {
  drawRoundRect(red, Lid.topLeft, Lid.size, LidCorner)
  drawRect(gold, LidRibbon.topLeft, LidRibbon.size)
  rotate(BOW_TILT_DEGREES, LeftLoop.topLeft) { drawOval(gold, LeftLoop.topLeft, LeftLoop.size) }
  rotate(-BOW_TILT_DEGREES, RightLoop.topLeft) { drawOval(gold, RightLoop.topLeft, RightLoop.size) }
  drawOval(gold, Knot.topLeft, Knot.size)
}
