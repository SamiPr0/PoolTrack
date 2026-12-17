package com.github.se.pooltrack.ui.home.stats

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.github.se.pooltrack.ui.home.CardPaddingVertical
import com.github.se.pooltrack.ui.theme.PoolDimens
import com.github.se.pooltrack.ui.theme.spacing
import java.time.Month
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.abs

/** "+1.2 km vs Oct": how this month compares with [previousMonth], or `null` if it can't. */
fun deltaLabel(
    monthKm: Double,
    previousKm: Double,
    previousMonth: Month,
    locale: Locale = Locale.getDefault(),
): String? {
  if (previousKm <= 0.0) return null
  val delta = monthKm - previousKm
  val sign = if (delta < 0) "-" else "+"
  val month = previousMonth.getDisplayName(TextStyle.SHORT, locale)
  return "$sign${formatKm(abs(delta), locale)} km vs $month"
}

/**
 * This month's distance in km, how it compares with last month, and how far it is from the best
 * month, as a lane (`Distance card` of the Figma file).
 */
@Composable
fun DistanceCard(
    monthKm: Double,
    previousKm: Double,
    bestKm: Double,
    previousMonth: Month,
    modifier: Modifier = Modifier,
    locale: Locale = Locale.getDefault(),
) {
  Surface(
      modifier = modifier.fillMaxWidth(),
      shape = MaterialTheme.shapes.large,
      color = MaterialTheme.colorScheme.surfaceContainer,
      border = BorderStroke(PoolDimens.BorderHairline, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(
        modifier =
            Modifier.padding(
                horizontal = MaterialTheme.spacing.s20,
                vertical = CardPaddingVertical,
            ),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.lg),
    ) {
      DistanceFigure(
          label = "DISTANCE THIS MONTH",
          value = formatKm(monthKm, locale),
          chip = deltaLabel(monthKm, previousKm, previousMonth, locale),
      )
      LaneProgress(
          fraction = if (bestKm > 0.0) (monthKm / bestKm).toFloat() else 0f,
          startLabel = "0 km",
          endLabel = bestMonthLabel(bestKm, locale),
      )
    }
  }
}
