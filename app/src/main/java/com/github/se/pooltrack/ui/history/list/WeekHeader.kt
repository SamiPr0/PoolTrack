package com.github.se.pooltrack.ui.history.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.github.se.pooltrack.ui.format.formatTotalDistance
import com.github.se.pooltrack.ui.history.HistoryScreenTestTags
import com.github.se.pooltrack.ui.theme.spacing

/**
 * The sticky title above the entries of one week: [label] and, next to it, the distance swum that
 * week. Both sit at the start so the add button never covers the distance. Mirrors the `Week
 * header` component of the v2 Figma file.
 *
 * @param meters The distance logged during the week, in metres; nothing is shown when it is 0.
 */
@Composable
internal fun WeekHeader(label: String, meters: Int, modifier: Modifier = Modifier) {
  Surface(
      modifier = modifier.fillMaxWidth().testTag(HistoryScreenTestTags.WEEK_HEADER),
      color = MaterialTheme.colorScheme.background,
  ) {
    Row(
        modifier =
            Modifier.fillMaxWidth()
                .padding(top = MaterialTheme.spacing.lg, bottom = MaterialTheme.spacing.xs),
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.md),
        verticalAlignment = Alignment.Bottom,
    ) {
      Text(
          text = label,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
      )
      if (meters > 0) {
        Text(
            text = formatTotalDistance(meters),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}
