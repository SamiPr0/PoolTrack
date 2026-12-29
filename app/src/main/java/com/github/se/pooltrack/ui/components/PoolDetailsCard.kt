// Co-authored-by: Claude Sonnet 5.6 <noreply@anthropic.com>
package com.github.se.pooltrack.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.theme.spacing

private val ValueMinWidth = 64.dp

/** One row of a [PoolDetailsCard]: a [label] at the start, its [value] at the end. */
data class PoolDetail(val label: String, val value: String, val testTag: String? = null)

/**
 * A card of [details] separated by lines: the `Details card` of the v2 Figma file, used by the pass
 * page and the entry details.
 */
@Composable
fun PoolDetailsCard(details: List<PoolDetail>, modifier: Modifier = Modifier) {
  PoolCard(modifier) {
    Column(modifier = Modifier.padding(horizontal = MaterialTheme.spacing.lg)) {
      details.forEachIndexed { index, detail ->
        if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        PoolDetailRow(detail)
      }
    }
  }
}

/** A label at the start and its value at the end (`Detail row` in Figma). */
@Composable
private fun PoolDetailRow(detail: PoolDetail) {
  val tagged = detail.testTag?.let { Modifier.testTag(it) } ?: Modifier
  // An enlarged label leaves no room beside it: the value then takes the next line.
  FlowRow(
      modifier =
          tagged
              .semantics(mergeDescendants = true) {}
              .fillMaxWidth()
              .padding(vertical = MaterialTheme.spacing.s14),
      itemVerticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.lg),
  ) {
    Text(
        text = detail.label,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
        text = detail.value,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.End,
        modifier = Modifier.weight(1f).textMinWidth(ValueMinWidth),
    )
  }
}
