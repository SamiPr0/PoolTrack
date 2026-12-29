// Co-authored-by: Claude Sonnet 5.6 <noreply@anthropic.com>
package com.github.se.pooltrack.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.github.se.pooltrack.ui.theme.spacing

/** The title under the greeting. */
const val HOME_TITLE = "Ready for a swim?"

private const val NOON = 12
private const val EVENING = 18

/** "Good morning, Sami": the greeting for [hour] (0 to 23), with [name] when it is known. */
fun greetingFor(hour: Int, name: String?): String {
  val part =
      when {
        hour < NOON -> "morning"
        hour < EVENING -> "afternoon"
        else -> "evening"
      }
  return if (name.isNullOrBlank()) "Good $part" else "Good $part, $name"
}

/** Home's header: the [greeting], the title and the [trailing] account control. */
@Composable
fun HomeHeader(
    greeting: String,
    modifier: Modifier = Modifier,
    trailing: @Composable RowScope.() -> Unit = {},
) {
  Row(
      modifier = modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.xxs),
    ) {
      Text(
          text = greeting,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
          text = HOME_TITLE,
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onSurface,
      )
    }
    trailing()
  }
}
