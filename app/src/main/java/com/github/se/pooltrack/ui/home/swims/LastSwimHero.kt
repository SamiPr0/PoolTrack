// Co-authored-by: Claude Sonnet 5.6 <noreply@anthropic.com>
package com.github.se.pooltrack.ui.home.swims

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.components.PoolCard
import com.github.se.pooltrack.ui.theme.poolColors
import com.github.se.pooltrack.ui.theme.spacing
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val HeroHeight = 216.dp
private val HeroTopPadding = 52.dp
private const val GRADIENT_END = 0.714f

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
  PoolCard(
      modifier = modifier.heightIn(min = HeroHeight),
      color = Color.Transparent,
      shape = MaterialTheme.shapes.extraLarge,
  ) {
    Box(
        modifier =
            Modifier.fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        0f to pool.heroTop,
                        GRADIENT_END to pool.heroBottom,
                        start = Offset.Zero,
                        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
                    )
                )
    ) {
      HeroArt(Modifier.matchParentSize())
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
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm),
            itemVerticalAlignment = Alignment.Bottom,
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
