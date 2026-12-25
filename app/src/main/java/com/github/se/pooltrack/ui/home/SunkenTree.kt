package com.github.se.pooltrack.ui.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.components.PROGRESS_END
import com.github.se.pooltrack.ui.components.PROGRESS_START
import com.github.se.pooltrack.ui.components.rememberMotionEnabled
import com.github.se.pooltrack.ui.theme.poolColors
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

/** The tiers are stroked with their own color, which rounds their corners. */
private const val TIER_STROKE = 7f

/** The parts of the tree, as in its Figma frame. */
private val TreeShadow = Rect(Offset(4f, 108f), Size(96f, 14f))
private val Trunk = Rect(Offset(39f, 96f), Size(14f, 16f))
private val TrunkCorner = CornerRadius(3f)

private data class Tier(val color: Color, val apexY: Float, val baseY: Float, val halfWidth: Float)

/** Bottom one first. */
private val Tiers =
    listOf(
        Tier(Pine700, apexY = 56f, baseY = 98f, halfWidth = 36f),
        Tier(Pine600, apexY = 34f, baseY = 76f, halfWidth = 29f),
        Tier(Pine500, apexY = 14f, baseY = 53f, halfWidth = 21f),
    )

/** An ornament by its top left corner and diameter. */
private data class Ornament(val gold: Boolean, val x: Float, val y: Float, val diameter: Float)

private val Ornaments =
    listOf(
        Ornament(gold = false, x = 34f, y = 44f, diameter = 7f),
        Ornament(gold = true, x = 55f, y = 30f, diameter = 6f),
        Ornament(gold = true, x = 26f, y = 82f, diameter = 8f),
        Ornament(gold = false, x = 58f, y = 68f, diameter = 8f),
        Ornament(gold = true, x = 70f, y = 88f, diameter = 7f),
        Ornament(gold = true, x = 40f, y = 62f, diameter = 6f),
        Ornament(gold = false, x = 44f, y = 88f, diameter = 6f),
    )

/** The five-pointed star on top: its centre and outer radius. */
private val StarCenter = Offset(46f, 8f)
private const val STAR_OUTER = 10f

/** The closed gift's halo breathes between this and full brightness, this long each way. */
private const val PULSE_LOW = 0.5f
private const val PULSE_MILLIS = 1000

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
 * extra, so nothing here is announced, except while [christmas] makes the gift openable: then it
 * glows, is a button, and [gift] opens it.
 */
@Composable
internal fun SunkenTree(
    modifier: Modifier = Modifier,
    christmas: Boolean = false,
    gift: GiftState = rememberGiftState(),
) {
  val pool = MaterialTheme.poolColors
  val background = MaterialTheme.colorScheme.background
  val primary = MaterialTheme.colorScheme.primary
  val burst = remember { Animatable(PROGRESS_END) }
  val bursting by remember { derivedStateOf { burst.value < PROGRESS_END } }
  val scope = rememberCoroutineScope()
  val motion = rememberMotionEnabled()
  val openable = christmas && !gift.isOpened
  val pulse = if (openable && motion) rememberPulse() else null
  val burstOnTap: () -> Unit = {
    scope.launch {
      burst.snapTo(PROGRESS_START)
      burst.animateTo(PROGRESS_END, tween(BURST_MILLIS, easing = LinearEasing))
    }
  }
  val interaction = remember { MutableInteractionSource() }
  Box(modifier = modifier.size(TreeWidth, TreeHeight).testTag(SunkenTreeTestTags.TREE)) {
    Canvas(modifier = Modifier.size(TreeWidth, TreeHeight)) {
      // Everything below is in the units of the Figma frame.
      scale(size.width / TreeWidth.value, size.height / TreeHeight.value, Offset.Zero) {
        val openness = gift.openness
        val brightness = pulse?.value ?: PROGRESS_END
        if (christmas) drawGiftHalos(pool.glowFab, openness, brightness)
        drawTreeAndTrunk(background)
        drawOrnaments(pool.highlight, pool.accentRed)
        drawStar(pool.highlight, StarCenter, STAR_OUTER)
        translate(GiftStart.value, GiftTop.value) {
          drawGift(pool.highlight, pool.accentRed, background, openness)
        }
        if (christmas) {
          drawGiftSparkles(pool.highlight, primary, openness, brightness, bubbles = motion)
        }
      }
    }
    if (bursting) {
      Canvas(modifier = Modifier.size(TreeWidth, TreeHeight).testTag(SunkenTreeTestTags.BUBBLES)) {
        drawBubbles(primary, burst.value)
      }
    }
    Box(
        modifier =
            Modifier.offset(GiftStart, GiftTop)
                .size(GiftSize)
                .testTag(SunkenTreeTestTags.GIFT)
                .then(
                    if (openable) {
                      Modifier.clickable(
                              interactionSource = interaction,
                              indication = null,
                              onClickLabel = "Open the gift",
                              role = Role.Button,
                          ) {
                            gift.open()
                          }
                          .semantics { contentDescription = "Gift" }
                    } else {
                      // A bare gesture, not `clickable`: screen readers are not told about the egg.
                      Modifier.pointerInput(Unit) { detectTapGestures { burstOnTap() } }
                    }
                )
    )
  }
}

@Composable
private fun rememberPulse(): State<Float> =
    rememberInfiniteTransition(label = "gift")
        .animateFloat(
            initialValue = PULSE_LOW,
            targetValue = PROGRESS_END,
            animationSpec =
                infiniteRepeatable(tween(PULSE_MILLIS), repeatMode = RepeatMode.Reverse),
            label = "giftPulse",
        )

/** The shadow on the pool floor, the trunk and the three tiers, bottom one first. */
private fun DrawScope.drawTreeAndTrunk(background: Color) {
  drawOval(background.copy(alpha = SHADOW_ALPHA), TreeShadow.topLeft, TreeShadow.size)
  drawRoundRect(Gold800, Trunk.topLeft, Trunk.size, TrunkCorner)
  Tiers.forEach { drawTier(it) }
}

/** One tier: a triangle on the tree's axis, with rounded corners. */
private fun DrawScope.drawTier(tier: Tier) {
  val path =
      Path().apply {
        moveTo(StarCenter.x, tier.apexY)
        lineTo(StarCenter.x + tier.halfWidth, tier.baseY)
        lineTo(StarCenter.x - tier.halfWidth, tier.baseY)
        close()
      }
  drawPath(path, tier.color)
  drawPath(path, tier.color, style = Stroke(width = TIER_STROKE, join = StrokeJoin.Round))
}

private fun DrawScope.drawOrnaments(gold: Color, red: Color) {
  Ornaments.forEach {
    drawOval(if (it.gold) gold else red, Offset(it.x, it.y), Size(it.diameter, it.diameter))
  }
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
