package com.github.se.pooltrack.ui.home.swims

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.theme.PoolDimens
import com.github.se.pooltrack.ui.theme.poolColors
import com.github.se.pooltrack.ui.theme.spacing
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val HeroHeight = 216.dp
private val HeroTopPadding = 52.dp
private val BackWaveTop = 175.dp
private val BackWaveAmplitude = 5.dp
private val FrontWaveTop = 185.dp
private val FrontWaveAmplitude = 4.dp
private const val BACK_WAVE_ALPHA = 0.55f
private const val WIRE_ALPHA = 0.5f
private const val BULB_GLOW_ALPHA = 0.3f
/** Number of swells of a wave across the hero. */
private const val WAVE_PERIODS = 4
private val BuoyCenterX = 260.dp
private val BuoyCenterY = 153.dp
private val BuoyRadius = 24.dp
private val BuoyStroke = 19.dp
private const val BUOY_TILT = 10f
private const val BUOY_STRIPES = 4
private const val FULL_TURN = 360f
private const val BUOY_STRIPE_OFFSET = 22f
private const val BUOY_STRIPE_SWEEP = 46f
/** The light wire: how far it sags, where it is fixed and the size of a bulb. */
private val WireSag = 27.dp
private val WireTop = 6.dp
private val BulbWidth = 9.dp
private val BulbHeight = 11.dp
private val BulbHang = 2.dp
private val BulbGlowRadius = 9.dp
private const val HALF = 0.5f
/**
 * Height of a parabola of unit width whose end points are at 0, at its middle, is a quarter of
 * this.
 */
private const val PARABOLA_FACTOR = 2
private const val BULB_COUNT = 9
private const val GRADIENT_END = 0.714f
private const val HOURS_PER_DAY = 24L

/** The big text of the hero and the word after it: "3" and "days ago". */
data class LastSwimAgo(val number: String, val unit: String)

/** How long ago [lastSwim] was at [now]: in days, else in hours, else "Just now". */
fun lastSwimAgo(lastSwim: Instant, now: Instant): LastSwimAgo {
  val elapsed = Duration.between(lastSwim, now).coerceAtLeast(Duration.ZERO)
  val days = elapsed.toDays()
  val hours = elapsed.toHours()
  return when {
    days >= 1 -> LastSwimAgo("$days", if (days == 1L) "day ago" else "days ago")
    hours >= 1 -> LastSwimAgo("$hours", if (hours == 1L) "hour ago" else "hours ago")
    else -> LastSwimAgo("Just", "now")
  }
}

/** "Today · 14:05", or "Wednesday 18 Nov · 18:42" for an earlier day. */
fun lastSwimDetail(lastSwim: Instant, now: Instant, zone: ZoneId, locale: Locale): String {
  val time = lastSwim.atZone(zone)
  val clock = time.format(DateTimeFormatter.ofPattern("HH:mm", locale))
  val day =
      if (time.toLocalDate() == now.atZone(zone).toLocalDate()) "Today"
      else time.format(DateTimeFormatter.ofPattern("EEEE d MMM", locale))
  return "$day · $clock"
}

/**
 * The hero of Home (`Hero` of the Figma file): when the user last swam, or a welcome when they
 * never did, over festive lights, a lifebuoy and two waves.
 */
@Composable
fun LastSwimHero(
    lastSwim: Instant?,
    modifier: Modifier = Modifier,
    now: Instant = remember { Instant.now() },
    zone: ZoneId = ZoneId.systemDefault(),
    locale: Locale = Locale.getDefault(),
) {
  val pool = MaterialTheme.poolColors
  val scheme = MaterialTheme.colorScheme
  val ago = lastSwim?.let { lastSwimAgo(it, now) }
  Surface(
      modifier = modifier.fillMaxWidth().height(HeroHeight),
      shape = MaterialTheme.shapes.extraLarge,
      border = BorderStroke(PoolDimens.BorderHairline, scheme.outlineVariant),
      color = Color.Transparent,
  ) {
    Box(
        modifier =
            Modifier.fillMaxSize()
                .background(
                    Brush.linearGradient(
                        0f to pool.heroTop,
                        GRADIENT_END to pool.heroBottom,
                        start = Offset.Zero,
                        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
                    )
                )
    ) {
      HeroArt()
      Column(
          modifier =
              Modifier.padding(
                  start = MaterialTheme.spacing.s20,
                  top = HeroTopPadding,
                  bottom = MaterialTheme.spacing.s20,
              ),
          verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.xxs),
      ) {
        Text(
            text = if (ago == null) "WELCOME" else "LAST SWIM",
            style = MaterialTheme.typography.labelMedium,
            color = scheme.onSurfaceVariant,
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm),
            verticalAlignment = Alignment.Bottom,
        ) {
          Text(
              text = ago?.number ?: "0",
              style = MaterialTheme.typography.displayLarge,
              color = scheme.onSurface,
          )
          Text(
              text = ago?.unit ?: "swims yet",
              style = MaterialTheme.typography.titleLarge,
              color = scheme.onSurfaceVariant,
          )
        }
        Text(
            text =
                if (lastSwim == null) "Scan your pass to log one"
                else lastSwimDetail(lastSwim, now, zone, locale),
            style = MaterialTheme.typography.bodySmall,
            color = scheme.onSurfaceVariant,
        )
      }
    }
  }
}

/** The lights along the top, the two waves along the bottom and the lifebuoy on the right. */
@Composable
private fun HeroArt() {
  val pool = MaterialTheme.poolColors
  val bulbColors =
      listOf(
          pool.accentRed,
          pool.highlight,
          pool.laneWhite,
          MaterialTheme.colorScheme.inversePrimary,
      )
  Canvas(modifier = Modifier.fillMaxSize()) {
    drawWave(
        pool.heroDriftBack.copy(alpha = BACK_WAVE_ALPHA),
        top = BackWaveTop.toPx(),
        amplitude = BackWaveAmplitude.toPx(),
    )
    drawBuoy(pool.accentRed, pool.laneWhite)
    drawWave(
        pool.heroDriftFront,
        top = FrontWaveTop.toPx(),
        amplitude = FrontWaveAmplitude.toPx(),
    )
    drawWire(pool.onWater.copy(alpha = WIRE_ALPHA), bulbColors)
  }
}

private fun DrawScope.drawWave(color: Color, top: Float, amplitude: Float) {
  val path =
      Path().apply {
        moveTo(0f, top + amplitude)
        val step = size.width / WAVE_PERIODS
        for (i in 0 until WAVE_PERIODS) {
          val x = i * step
          val dip = if (i % 2 == 0) -amplitude else amplitude
          cubicTo(x + step / 3, top + dip, x + 2 * step / 3, top - dip, x + step, top + amplitude)
        }
        lineTo(size.width, size.height)
        lineTo(0f, size.height)
        close()
      }
  drawPath(path, color)
}

private fun DrawScope.drawBuoy(red: Color, white: Color) {
  val center = Offset(BuoyCenterX.toPx(), BuoyCenterY.toPx())
  val ring = BuoyRadius.toPx()
  val width = BuoyStroke.toPx()
  rotate(BUOY_TILT, center) {
    drawCircle(white, radius = ring, center = center, style = Stroke(width))
    for (quarter in 0 until BUOY_STRIPES) {
      drawArc(
          color = red,
          startAngle = quarter * FULL_TURN / BUOY_STRIPES + BUOY_STRIPE_OFFSET,
          sweepAngle = BUOY_STRIPE_SWEEP,
          useCenter = false,
          topLeft = Offset(center.x - ring, center.y - ring),
          size = Size(ring * 2, ring * 2),
          style = Stroke(width),
      )
    }
  }
}

private fun DrawScope.drawWire(wire: Color, bulbColors: List<Color>) {
  val sag = WireSag.toPx()
  val wireTop = WireTop.toPx()
  val path =
      Path().apply {
        moveTo(0f, wireTop)
        quadraticTo(size.width / 2, sag + wireTop, size.width, wireTop)
      }
  drawPath(path, wire, style = Stroke(PoolDimens.BorderHairline.toPx()))
  val bulb = Size(BulbWidth.toPx(), BulbHeight.toPx())
  for (i in 0 until BULB_COUNT) {
    val t = (i + HALF) / BULB_COUNT
    val x = size.width * t
    val y = wireTop + PARABOLA_FACTOR * sag * t * (1 - t) - BulbHang.toPx()
    val color = bulbColors[i % bulbColors.size]
    drawCircle(
        color.copy(alpha = BULB_GLOW_ALPHA),
        radius = BulbGlowRadius.toPx(),
        center = Offset(x, y + bulb.height / 2),
    )
    drawOval(color, topLeft = Offset(x - bulb.width / 2, y), size = bulb)
  }
}
