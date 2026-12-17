package com.github.se.pooltrack.ui.home.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import com.github.se.pooltrack.ui.theme.PillShape
import com.github.se.pooltrack.ui.theme.spacing
import java.util.Locale

/** "7.4": [km] with one decimal. */
fun formatKm(km: Double, locale: Locale = Locale.getDefault()): String =
    String.format(locale, "%.1f", km)

/** "1.25": [meters] in km with two decimals. */
fun formatSwimKm(meters: Int, locale: Locale = Locale.getDefault()): String =
    String.format(locale, "%.2f", meters / 1000.0)

/**
 * The big distance of a card: a gold [label], the [value] with its [unit] and, when there is one, a
 * [chip] at the end (the top of `Distance card` and `Lifetime card` of the Figma file).
 */
@Composable
fun DistanceFigure(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    unit: String = "km",
    chip: String? = null,
) {
  val scheme = MaterialTheme.colorScheme
  Row(
      modifier = modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.Bottom,
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.xs)) {
      Text(text = label, style = MaterialTheme.typography.labelMedium, color = scheme.tertiary)
      Row(
          horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.s6),
          verticalAlignment = Alignment.Bottom,
      ) {
        Text(text = value, style = MaterialTheme.typography.displaySmall, color = scheme.onSurface)
        Text(
            text = unit,
            style = MaterialTheme.typography.titleLarge,
            color = scheme.onSurfaceVariant,
        )
      }
    }
    if (chip != null) {
      Text(
          text = chip,
          style = MaterialTheme.typography.labelMedium,
          color = scheme.onPrimaryContainer,
          modifier =
              Modifier.clip(PillShape)
                  .background(scheme.primaryContainer)
                  .padding(
                      horizontal = MaterialTheme.spacing.s10,
                      vertical = MaterialTheme.spacing.xs,
                  ),
      )
    }
  }
}
