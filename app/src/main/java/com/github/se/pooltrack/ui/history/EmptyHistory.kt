// Co-authored-by: Claude Sonnet 5.6 <noreply@anthropic.com>
package com.github.se.pooltrack.ui.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.components.PoolPageHeader
import com.github.se.pooltrack.ui.icons.ArrowDownwardIcon
import com.github.se.pooltrack.ui.icons.CalendarTodayIcon
import com.github.se.pooltrack.ui.theme.spacing

/** The page header of the Figma `History` frames: the title and the account avatar. */
@Composable
internal fun HistoryHeader(trailing: @Composable RowScope.() -> Unit) {
  PoolPageHeader("History", trailing)
}

/** The `Empty` view: a calendar mark, two lines of text and an arrow pointing at the add button. */
@Composable
internal fun EmptyHistory(modifier: Modifier) {
  val spacing = MaterialTheme.spacing
  Box(modifier = modifier.fillMaxSize()) {
    Column(
        // Clear of the arrow above and below, so enlarged text scrolls rather than run into it.
        modifier =
            Modifier.align(Alignment.Center)
                .padding(vertical = EMPTY_ARROW_BOTTOM + EMPTY_ARROW_SIZE)
                .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(spacing.md),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Box(contentAlignment = Alignment.Center, modifier = Modifier.size(EMPTY_MARK_SIZE)) {
        Icon(
            imageVector = CalendarTodayIcon,
            contentDescription = null,
            modifier = Modifier.size(EMPTY_ICON_SIZE),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Text(
          text = "No entries yet",
          style = MaterialTheme.typography.titleLarge,
          modifier = Modifier.testTag(HistoryScreenTestTags.EMPTY_MESSAGE),
      )
      Text(
          text = "Confirmed pool visits will show up here.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
      )
    }
    Icon(
        imageVector = ArrowDownwardIcon,
        contentDescription = null,
        modifier =
            Modifier.align(Alignment.BottomEnd)
                .padding(end = EMPTY_ARROW_END, bottom = EMPTY_ARROW_BOTTOM)
                .size(EMPTY_ARROW_SIZE),
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

private val EMPTY_MARK_SIZE = 96.dp

/** The calendar icon inside the empty mark. */
private val EMPTY_ICON_SIZE = 44.dp

/** The arrow pointing at the add button in the empty state. */
private val EMPTY_ARROW_SIZE = 24.dp

/** Places the arrow centred over the add button, 8 above it. */
private val EMPTY_ARROW_END = 63.dp
private val EMPTY_ARROW_BOTTOM = 84.dp
