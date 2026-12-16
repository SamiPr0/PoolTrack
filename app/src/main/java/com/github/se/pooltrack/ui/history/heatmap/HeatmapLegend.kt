package com.github.se.pooltrack.ui.history.heatmap

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.theme.poolColors
import com.github.se.pooltrack.ui.theme.spacing

/** The shape of a day in the month calendar (Figma: radius 6). */
internal val DayTileShape = RoundedCornerShape(DAY_TILE_RADIUS)

/** The "Less, five squares, More" key explaining the colors, as in the Figma `Legend`. */
@Composable
fun HeatmapLegend(modifier: Modifier = Modifier) {
  Row(
      modifier = modifier,
      horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.xs),
      verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
        text = "Less",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    (0..MAX_LEVEL).forEach { level ->
      Box(
          modifier =
              Modifier.size(LEGEND_SWATCH_SIZE)
                  .background(
                      MaterialTheme.poolColors.heatmapLevel(level),
                      RoundedCornerShape(LEGEND_SWATCH_RADIUS),
                  )
      )
    }
    Text(
        text = "More",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

/** The corner radius of a day tile in the month calendar. */
private val DAY_TILE_RADIUS = 6.dp

/** The side of a square in the legend. */
private val LEGEND_SWATCH_SIZE = 12.dp

/** The corner radius of a square in the legend. */
private val LEGEND_SWATCH_RADIUS = 3.dp

/** The size of the chevrons that change month or year, and of the overview's toggle chevron. */
internal val NAV_ICON_SIZE = 24.dp

/** How faded the text of a day or month that hasn't come yet is. */
internal const val FUTURE_ALPHA = 0.3f

/** The outline of the current day or month. */
internal val TODAY_BORDER_WIDTH = 1.5.dp
