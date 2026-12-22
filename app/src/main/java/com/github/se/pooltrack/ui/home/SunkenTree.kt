package com.github.se.pooltrack.ui.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.theme.poolColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.launch

internal object SunkenTreeTestTags {
  const val TREE = "SunkenTree"
  const val GIFT = "SunkenTreeGift"
  const val BUBBLES = "SunkenTreeBubbles"
}

/** The size of the `Easter egg / Sunken tree` frame of the Figma file. */
private val TreeWidth: Dp = 108.dp
private val TreeHeight: Dp = 124.dp

/** The gift's frame inside the tree's frame: where a tap releases the bubbles. */
private val GiftStart = 66.dp
private val GiftTop = 82.dp
private val GiftSize = 42.dp

// The colours of the Figma primitives the theme has no role for, the same in Light and Dark.
private val Pine500 = Color(0xFF2E8B5E)
private val Pine600 = Color(0xFF1F6B4A)
private val Pine700 = Color(0xFF175038)
private val Gold800 = Color(0xFF5A4200)

private const val SHADOW_ALPHA = 0.55f
private const val GIFT_SHADE_ALPHA = 0.18f

/** The tiers are stroked with their own color, which rounds their corners. */
private const val TIER_STROKE = 7f

/** The five-pointed star on top: its centre, and its outer and inner radius. */
private const val STAR_CENTER_X = 46f
private const val STAR_CENTER_Y = 8f
private const val STAR_OUTER = 10f
private const val STAR_INNER = 5f
private const val STAR_VERTICES = 10

/** How far the gift's two bow loops lean. */
private const val BOW_TILT_DEGREES = 22f

/** One burst: how long the bubbles rise, how far, and their ring width. */
private const val BURST_MILLIS = 900
private val BurstRise = 32.dp
private val BubbleStroke = 1.5.dp

/** The bubbles of a burst, as `(centre x, centre y, diameter)` above the gift. */
private val Bubbles =
    listOf(
        Triple(78.dp, 74.dp, 6.dp),
        Triple(88.dp, 60.dp, 5.dp),
        Triple(96.dp, 72.dp, 6.dp),
        Triple(104.dp, 58.dp, 5.dp),
    )

/**
 * The sunken Christmas tree and gift of the design, drawn from the shapes of the Figma frame. A tap
 * on the gift releases a burst of bubbles; with animations turned off nothing moves. It is a hidden
 * extra, so nothing here is announced.
 */
@Composable
internal fun SunkenTree(modifier: Modifier = Modifier) {
  val pool = MaterialTheme.poolColors
  val background = MaterialTheme.colorScheme.background
  val burst = remember { Animatable(1f) }
  val bursting by remember { derivedStateOf { burst.value < 1f } }
  val scope = rememberCoroutineScope()
  Box(modifier = modifier.size(TreeWidth, TreeHeight).testTag(SunkenTreeTestTags.TREE)) {
    Canvas(modifier = Modifier.size(TreeWidth, TreeHeight)) {
      // Everything below is in the units of the Figma frame.
      scale(size.width / TreeWidth.value, size.height / TreeHeight.value, Offset.Zero) {
        drawTreeAndTrunk(background)
        drawOrnaments(pool.highlight, pool.accentRed)
        drawStar(pool.highlight)
        translate(GiftStart.value, GiftTop.value) {
          drawGift(pool.highlight, pool.accentRed, background)
        }
      }
    }
    if (bursting) {
      Canvas(modifier = Modifier.size(TreeWidth, TreeHeight).testTag(SunkenTreeTestTags.BUBBLES)) {
        drawBubbles(pool.onWater, burst.value)
      }
    }
    Box(
        modifier =
            Modifier.offset(GiftStart, GiftTop)
                .size(GiftSize)
                .testTag(SunkenTreeTestTags.GIFT)
                // A bare gesture, not `clickable`: screen readers are not told about the egg.
                .pointerInput(Unit) {
                  detectTapGestures {
                    scope.launch {
                      burst.snapTo(0f)
                      burst.animateTo(1f, tween(BURST_MILLIS, easing = LinearEasing))
                    }
                  }
                }
    )
  }
}

/** The shadow on the pool floor, the trunk and the three tiers, bottom one first. */
private fun DrawScope.drawTreeAndTrunk(background: Color) {
  drawOval(background.copy(alpha = SHADOW_ALPHA), Offset(4f, 108f), Size(96f, 14f))
  drawRoundRect(Gold800, Offset(39f, 96f), Size(14f, 16f), CornerRadius(3f))
  drawTier(Pine700, apexY = 56f, baseY = 98f, halfWidth = 36f)
  drawTier(Pine600, apexY = 34f, baseY = 76f, halfWidth = 29f)
  drawTier(Pine500, apexY = 14f, baseY = 53f, halfWidth = 21f)
}

/** One tier: a triangle on the tree's axis, with rounded corners. */
private fun DrawScope.drawTier(color: Color, apexY: Float, baseY: Float, halfWidth: Float) {
  val path =
      Path().apply {
        moveTo(STAR_CENTER_X, apexY)
        lineTo(STAR_CENTER_X + halfWidth, baseY)
        lineTo(STAR_CENTER_X - halfWidth, baseY)
        close()
      }
  drawPath(path, color)
  drawPath(path, color, style = Stroke(width = TIER_STROKE, join = StrokeJoin.Round))
}

private fun DrawScope.drawOrnaments(gold: Color, red: Color) {
  fun ornament(color: Color, x: Float, y: Float, diameter: Float) =
      drawOval(color, Offset(x, y), Size(diameter, diameter))
  ornament(red, 34f, 44f, 7f)
  ornament(gold, 55f, 30f, 6f)
  ornament(gold, 26f, 82f, 8f)
  ornament(red, 58f, 68f, 8f)
  ornament(gold, 70f, 88f, 7f)
  ornament(gold, 40f, 62f, 6f)
  ornament(red, 44f, 88f, 6f)
}

private fun DrawScope.drawStar(gold: Color) {
  val path = Path()
  repeat(STAR_VERTICES) { i ->
    val radius = if (i % 2 == 0) STAR_OUTER else STAR_INNER
    // Vertex 0 points straight up.
    val angle = 2 * PI * i / STAR_VERTICES - PI / 2
    val x = STAR_CENTER_X + radius * cos(angle).toFloat()
    val y = STAR_CENTER_Y + radius * sin(angle).toFloat()
    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
  }
  path.close()
  drawPath(path, gold)
}

/** The gift, in the units of its own frame: box, lid, shade, ribbon and bow. */
private fun DrawScope.drawGift(gold: Color, red: Color, background: Color) {
  drawOval(background.copy(alpha = SHADOW_ALPHA), Offset(1.5f, 34f), Size(39f, 7f))
  drawRoundRect(red, Offset(4.5f, 14f), Size(33f, 22f), CornerRadius(3f))
  drawRoundRect(red, Offset(3f, 10f), Size(36f, 7f), CornerRadius(2.5f))
  drawRoundRect(
      background.copy(alpha = GIFT_SHADE_ALPHA),
      Offset(4.5f, 32f),
      Size(33f, 4f),
      CornerRadius(1.5f),
  )
  drawRect(gold, Offset(18.5f, 10f), Size(5f, 26f))
  val leftLoop = Offset(8f, 4f)
  rotate(BOW_TILT_DEGREES, leftLoop) { drawOval(gold, leftLoop, Size(11f, 7f)) }
  val rightLoop = Offset(23f, 4f)
  rotate(-BOW_TILT_DEGREES, rightLoop) { drawOval(gold, rightLoop, Size(11f, 7f)) }
  drawOval(gold, Offset(18.5f, 7.5f), Size(5f, 5f))
}

/** The bubbles [progress] (0 to 1) of the way up, fading as they rise. */
private fun DrawScope.drawBubbles(color: Color, progress: Float) {
  val rise = BurstRise.toPx() * progress
  Bubbles.forEach { (x, y, diameter) ->
    drawCircle(
        color.copy(alpha = 1f - progress),
        radius = diameter.toPx() / 2,
        center = Offset(x.toPx(), y.toPx() - rise),
        style = Stroke(width = BubbleStroke.toPx()),
    )
  }
}
