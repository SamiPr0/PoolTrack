// Co-authored-by: Claude Sonnet 5.6 <noreply@anthropic.com>
package com.github.se.pooltrack.ui.history.list

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.history.HistoryScreenTestTags
import com.github.se.pooltrack.ui.theme.poolColors
import com.github.se.pooltrack.ui.theme.spacing
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/** The weekday over the day of the month ("THU" over "8"); today's is tinted. */
@Composable
private fun DateBlock(day: LocalDate, isToday: Boolean) {
  val locale = LocalLocale.current.platformLocale
  val scheme = MaterialTheme.colorScheme
  Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier =
          Modifier.defaultMinSize(DATE_BLOCK_SIZE, DATE_BLOCK_SIZE)
              .background(
                  if (isToday) scheme.primaryContainer else scheme.surfaceContainerHighest,
                  MaterialTheme.shapes.medium,
              ),
      verticalArrangement = Arrangement.Center,
  ) {
    Text(
        text = day.format(DateTimeFormatter.ofPattern("EEE", locale)).uppercase(locale),
        style = MaterialTheme.typography.labelMedium,
        color = if (isToday) scheme.onPrimaryContainer else scheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
    )
    Text(
        text = day.dayOfMonth.toString(),
        style = MaterialTheme.typography.titleSmall,
        color = if (isToday) scheme.onPrimaryContainer else scheme.onSurface,
    )
  }
}

/**
 * A flat, compact row for one entry: the day it happened on, then its distance, time and swim
 * duration. It has no background of its own, so the page's glows show through. Tap it to open the
 * entry. Deleting is done from the entry's own screen, never from the list, so scrolling can't
 * delete a visit by accident. Mirrors the `History row` component of the v2 Figma file.
 *
 * @param day The day of the entry, shown in the date block.
 * @param isToday Whether [day] is today.
 * @param texts What the row says, see [entryRowTexts].
 * @param highlighted Whether to tint the row, e.g. because its day was picked in the calendar.
 * @param onClick Called when the row is tapped.
 */
@Composable
internal fun HistoryEntryRow(
    day: LocalDate,
    isToday: Boolean,
    texts: EntryRowTexts,
    highlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
  val scheme = MaterialTheme.colorScheme
  Column(modifier) {
    Surface(
        onClick = onClick,
        modifier = Modifier.testTag(HistoryScreenTestTags.ENTRY_ITEM),
        shape = MaterialTheme.shapes.medium,
        color = if (highlighted) MaterialTheme.poolColors.stateSelected else Color.Transparent,
    ) {
      Row(
          modifier =
              Modifier.fillMaxWidth()
                  .padding(
                      vertical = MaterialTheme.spacing.sm,
                      horizontal = MaterialTheme.spacing.xs,
                  ),
          verticalAlignment = Alignment.CenterVertically,
      ) {
        DateBlock(day = day, isToday = isToday)
        Column(
            modifier = Modifier.weight(1f).padding(horizontal = MaterialTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.xxs),
        ) {
          Text(
              text = texts.primary,
              style = MaterialTheme.typography.titleSmall,
              color = scheme.onSurface,
          )
          texts.secondary?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
            )
          }
        }
      }
    }
    // Outside the clickable surface, so its rounded corners don't clip the line.
    HorizontalDivider(color = scheme.outlineVariant)
  }
}

/** The side of the square date block (`History row` in Figma). */
private val DATE_BLOCK_SIZE = 46.dp
