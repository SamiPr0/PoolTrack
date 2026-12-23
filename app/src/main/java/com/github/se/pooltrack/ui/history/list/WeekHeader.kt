package com.github.se.pooltrack.ui.history.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import com.github.se.pooltrack.ui.history.HistoryScreenTestTags
import com.github.se.pooltrack.ui.theme.spacing

/**
 * The sticky title above the entries of one week: [label] and, next to it, the distance swum that
 * week. Both sit at the start so the add button never covers the distance. Mirrors the `Week
 * header` component of the v2 Figma file.
 *
 * @param meters The distance logged during the week, in metres; nothing is shown when it is 0.
 * @param pinned Whether the header is stuck at the top of the list, see [rememberIsPinned]. Only
 *   then does it get a surface, so that the rows scrolling under it don't run into its text.
 */
@Composable
internal fun WeekHeader(
    label: String,
    meters: Int,
    modifier: Modifier = Modifier,
    pinned: Boolean = false,
) {
  Surface(
      modifier = modifier.fillMaxWidth().testTag(HistoryScreenTestTags.WEEK_HEADER),
      shape = MaterialTheme.shapes.medium,
      color = if (pinned) MaterialTheme.colorScheme.surfaceContainer else Color.Transparent,
  ) {
    Row(
        modifier =
            Modifier.fillMaxWidth()
                .padding(
                    start = MaterialTheme.spacing.xs,
                    top = MaterialTheme.spacing.lg,
                    end = MaterialTheme.spacing.xs,
                    bottom = MaterialTheme.spacing.xs,
                ),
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

/** Whether the sticky header with this [key] is stuck at (or pushed past) the top of the list. */
@Composable
internal fun LazyListState.rememberIsPinned(key: Any): Boolean {
  val pinned by
      remember(this, key) {
        derivedStateOf {
          val layout = layoutInfo
          layout.visibleItemsInfo.any { it.key == key && it.offset <= layout.viewportStartOffset }
        }
      }
  return pinned
}
