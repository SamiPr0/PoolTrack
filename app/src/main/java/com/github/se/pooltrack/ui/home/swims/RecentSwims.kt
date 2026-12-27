// Co-authored-by: Claude Sonnet 5.6 <noreply@anthropic.com>
package com.github.se.pooltrack.ui.home.swims

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.components.PoolCard
import com.github.se.pooltrack.ui.components.textMinWidth
import com.github.se.pooltrack.ui.format.formatSwimKm
import com.github.se.pooltrack.ui.home.SwimTileSize
import com.github.se.pooltrack.ui.home.state.RecentSwim
import com.github.se.pooltrack.ui.theme.PoolDimens
import com.github.se.pooltrack.ui.theme.spacing
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val SwimTextMinWidth = 80.dp
private const val MORNING_END = 12
private const val AFTERNOON_END = 17
private const val EVENING_END = 22

/** "Monday evening": the weekday and the part of the day of [swim]. */
fun swimTitle(swim: RecentSwim, zone: ZoneId, locale: Locale): String {
  val time = swim.at.atZone(zone)
  val part =
      when {
        time.hour < MORNING_END -> "morning"
        time.hour < AFTERNOON_END -> "afternoon"
        time.hour < EVENING_END -> "evening"
        else -> "night"
      }
  return "${time.format(DateTimeFormatter.ofPattern("EEEE", locale))} $part"
}

/** "1.25 km", or a dash while the distance is not logged. */
fun swimDistanceLabel(swim: RecentSwim, locale: Locale): String =
    swim.distanceMeters?.let { "${formatSwimKm(it, locale)} km" } ?: "–"

/** The latest swims in one card (`Recent swims list` of the Figma file), one `Swim row` each. */
@Composable
fun RecentSwims(
    swims: List<RecentSwim>,
    modifier: Modifier = Modifier,
    zone: ZoneId = remember { ZoneId.systemDefault() },
    locale: Locale = Locale.getDefault(),
) {
  val scheme = MaterialTheme.colorScheme
  PoolCard(modifier) {
    Column {
      swims.forEachIndexed { index, swim ->
        if (index > 0)
            Box(
                Modifier.fillMaxWidth()
                    .height(PoolDimens.BorderHairline)
                    .background(scheme.outlineVariant)
            )
        SwimRow(swim, zone, locale)
      }
    }
  }
}

@Composable
private fun SwimRow(swim: RecentSwim, zone: ZoneId, locale: Locale) {
  val scheme = MaterialTheme.colorScheme
  val time = swim.at.atZone(zone)
  Row(
      modifier =
          Modifier.fillMaxWidth()
              .padding(horizontal = MaterialTheme.spacing.lg, vertical = MaterialTheme.spacing.md),
      horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.md),
      verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(
        modifier =
            Modifier.defaultMinSize(SwimTileSize, SwimTileSize)
                .clip(MaterialTheme.shapes.medium)
                .background(scheme.surfaceContainerHighest),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
      Text(
          text = time.format(DateTimeFormatter.ofPattern("MMM", locale)).uppercase(locale),
          style = MaterialTheme.typography.labelMedium,
          color = scheme.onSurfaceVariant,
      )
      Text(
          text = "${time.dayOfMonth}",
          style = MaterialTheme.typography.titleSmall,
          color = scheme.onSurface,
      )
    }
    // With enlarged text the distance moves under the title rather than squeeze it.
    FlowRow(
        modifier = Modifier.weight(1f),
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.md),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
      Column(
          modifier = Modifier.weight(1f).textMinWidth(SwimTextMinWidth),
          verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.xxs),
      ) {
        Text(
            text = swimTitle(swim, zone, locale),
            style = MaterialTheme.typography.bodyMedium,
            color = scheme.onSurface,
        )
        Text(
            text = time.format(DateTimeFormatter.ofPattern("HH:mm", locale)),
            style = MaterialTheme.typography.bodySmall,
            color = scheme.onSurfaceVariant,
        )
      }
      Text(
          text = swimDistanceLabel(swim, locale),
          style = MaterialTheme.typography.titleSmall,
          color = scheme.onSurface,
      )
    }
  }
}
