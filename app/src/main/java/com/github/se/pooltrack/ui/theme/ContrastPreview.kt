package com.github.se.pooltrack.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.github.se.pooltrack.ui.components.PoolPreviews
import com.github.se.pooltrack.ui.home.state.DayStatus
import com.github.se.pooltrack.ui.home.state.WeekDay
import com.github.se.pooltrack.ui.home.swims.WeekStrip
import com.github.se.pooltrack.ui.navigation.BottomNavigationMenu
import com.github.se.pooltrack.ui.navigation.Tab

private const val PREVIEW_STREAK_WEEKS = 4

private val PreviewWeek =
    listOf(
        WeekDay(DayStatus.Done, isToday = false),
        WeekDay(DayStatus.Missed, isToday = false),
        WeekDay(DayStatus.Today, isToday = true),
        WeekDay(DayStatus.Future, isToday = false),
    )

/**
 * The two places where small text sits closest to the 4.5:1 limit: the gold streak chip and the
 * faded tabs on the deepest water.
 */
@PoolPreviews
@Composable
internal fun ContrastPreview() {
  PoolTrackTheme(darkTheme = isSystemInDarkTheme()) {
    Surface(color = MaterialTheme.colorScheme.background) {
      Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.xxxl)) {
        WeekStrip(
            week = PreviewWeek,
            streakWeeks = PREVIEW_STREAK_WEEKS,
            modifier = Modifier.padding(MaterialTheme.spacing.lg),
        )
        BottomNavigationMenu(
            selectedTab = Tab.Home,
            onTabSelected = {},
            depth = WaterDepth.Abyss,
        )
      }
    }
  }
}
