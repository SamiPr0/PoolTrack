package com.github.se.pooltrack.ui.home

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
import com.github.se.pooltrack.ui.theme.poolColors
import com.github.se.pooltrack.ui.theme.spacing
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val HeroHeight = 216.dp
private val HeroTopPadding = 52.dp
private val HeroPadding = 20.dp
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
      border = BorderStroke(1.dp, scheme.outlineVariant),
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
              Modifier.padding(start = HeroPadding, top = HeroTopPadding, bottom = HeroPadding),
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
    drawWave(pool.heroDriftBack.copy(alpha = 0.55f), top = 175.dp.toPx(), amplitude = 5.dp.toPx())
    drawBuoy(pool.accentRed, pool.laneWhite)
    drawWave(pool.heroDriftFront, top = 185.dp.toPx(), amplitude = 4.dp.toPx())
    drawWire(pool.onWater.copy(alpha = 0.5f), bulbColors)
  }
}

private fun DrawScope.drawWave(color: Color, top: Float, amplitude: Float) {
  val path =
      Path().apply {
        moveTo(0f, top + amplitude)
        val step = size.width / 4
        for (i in 0 until 4) {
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
  val center = Offset(260.dp.toPx(), 153.dp.toPx())
  val ring = 24.dp.toPx()
  val width = 19.dp.toPx()
  rotate(10f, center) {
    drawCircle(white, radius = ring, center = center, style = Stroke(width))
    for (quarter in 0 until 4) {
      drawArc(
          color = red,
          startAngle = quarter * 90f + 22f,
          sweepAngle = 46f,
          useCenter = false,
          topLeft = Offset(center.x - ring, center.y - ring),
          size = Size(ring * 2, ring * 2),
          style = Stroke(width),
      )
    }
  }
}

private fun DrawScope.drawWire(wire: Color, bulbColors: List<Color>) {
  val sag = 27.dp.toPx()
  val path =
      Path().apply {
        moveTo(0f, 6.dp.toPx())
        quadraticTo(size.width / 2, sag + 6.dp.toPx(), size.width, 6.dp.toPx())
      }
  drawPath(path, wire, style = Stroke(1.dp.toPx()))
  val bulb = Size(9.dp.toPx(), 11.dp.toPx())
  for (i in 0 until BULB_COUNT) {
    val t = (i + 0.5f) / BULB_COUNT
    val x = size.width * t
    val y = 6.dp.toPx() + 2 * sag * t * (1 - t) - 2.dp.toPx()
    val color = bulbColors[i % bulbColors.size]
    drawCircle(
        color.copy(alpha = 0.3f),
        radius = 9.dp.toPx(),
        center = Offset(x, y + bulb.height / 2),
    )
    drawOval(color, topLeft = Offset(x - bulb.width / 2, y), size = bulb)
  }
}
