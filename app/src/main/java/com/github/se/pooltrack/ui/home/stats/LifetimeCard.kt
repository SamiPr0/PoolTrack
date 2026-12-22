package com.github.se.pooltrack.ui.home.stats

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.github.se.pooltrack.ui.components.PoolCard
import com.github.se.pooltrack.ui.format.formatKm
import com.github.se.pooltrack.ui.home.CardPaddingVertical
import com.github.se.pooltrack.ui.theme.spacing
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

/** "Since Mar 2025". */
fun sinceLabel(month: YearMonth, locale: Locale = Locale.getDefault()): String =
    "Since ${month.format(DateTimeFormatter.ofPattern("MMM yyyy", locale))}"

/** The distance swum in total and since when (`Lifetime card` of the Figma file). */
@Composable
fun LifetimeCard(
    lifetimeKm: Double,
    since: YearMonth?,
    modifier: Modifier = Modifier,
    locale: Locale = Locale.getDefault(),
) {
  PoolCard(modifier) {
    DistanceFigure(
        label = "ALL TIME",
        value = formatKm(lifetimeKm, locale),
        chip = since?.let { sinceLabel(it, locale) },
        modifier =
            Modifier.padding(
                horizontal = MaterialTheme.spacing.s20,
                vertical = CardPaddingVertical,
            ),
    )
  }
}
