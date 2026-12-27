// Co-authored-by: Claude Sonnet 5.6 <noreply@anthropic.com>
package com.github.se.pooltrack.ui.home.swims

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.components.DayDotState
import com.github.se.pooltrack.ui.components.PoolDayDot
import com.github.se.pooltrack.ui.home.state.DayStatus
import com.github.se.pooltrack.ui.home.state.WeekDay
import com.github.se.pooltrack.ui.theme.PillShape
import com.github.se.pooltrack.ui.theme.poolColors
import com.github.se.pooltrack.ui.theme.spacing

private val ChipVerticalPadding = 5.dp
private val StarSize = 12.dp
internal const val CHIP_ALPHA = 0.2f
private val DAY_LABELS = listOf("M", "T", "W", "T", "F", "S", "S")

/** "4-week streak". */
fun streakLabel(weeks: Int): String = "$weeks-week streak"

/**
 * The seven days of this week with a dot each (`Week strip` of the Figma file), and the streak of
 * consecutive weeks with a swim when there is one.
 */
@Composable
fun WeekStrip(week: List<WeekDay>, streakWeeks: Int, modifier: Modifier = Modifier) {
  Column(
      modifier = modifier.fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.s14),
  ) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
          text = "This week",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
      )
      if (streakWeeks > 0) StreakChip(streakWeeks)
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
      week.forEachIndexed { index, day -> DayDot(DAY_LABELS[index], day) }
    }
  }
}

@Composable
private fun StreakChip(weeks: Int) {
  val gold = MaterialTheme.poolColors.highlightStrong
  Row(
      modifier =
          Modifier.clip(PillShape)
              .background(gold.copy(alpha = CHIP_ALPHA))
              .padding(
                  start = MaterialTheme.spacing.s10,
                  end = MaterialTheme.spacing.md,
                  top = ChipVerticalPadding,
                  bottom = ChipVerticalPadding,
              ),
      horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.s6),
      verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
        Icons.Filled.Star,
        contentDescription = null,
        tint = gold,
        modifier = Modifier.size(StarSize),
    )
    Text(text = streakLabel(weeks), style = MaterialTheme.typography.labelMedium, color = gold)
  }
}

@Composable
private fun DayDot(label: String, day: WeekDay) {
  val scheme = MaterialTheme.colorScheme
  val gold = MaterialTheme.poolColors.highlightStrong
  Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.s6),
  ) {
    PoolDayDot(dotState(day))
    Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = if (day.isToday) gold else scheme.onSurfaceVariant,
    )
  }
}

private fun dotState(day: WeekDay): DayDotState =
    when (day.status) {
      DayStatus.Done -> if (day.isToday) DayDotState.DoneToday else DayDotState.Done
      DayStatus.Missed -> DayDotState.Missed
      DayStatus.Today -> DayDotState.Today
      DayStatus.Future -> DayDotState.Future
    }
