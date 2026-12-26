// Co-authored-by: Claude Sonnet 5.6 <noreply@anthropic.com>
package com.github.se.pooltrack.ui.home

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.github.se.pooltrack.ui.components.SectionHeader
import com.github.se.pooltrack.ui.home.pass.NoPassCard
import com.github.se.pooltrack.ui.home.pass.PassBanner
import com.github.se.pooltrack.ui.home.pass.PassTicket
import com.github.se.pooltrack.ui.home.pass.passBannerText
import com.github.se.pooltrack.ui.home.state.HomeUiState
import com.github.se.pooltrack.ui.home.stats.DistanceCard
import com.github.se.pooltrack.ui.home.stats.LifetimeCard
import com.github.se.pooltrack.ui.home.swims.LastSwimHero
import com.github.se.pooltrack.ui.home.swims.RecentSwims
import com.github.se.pooltrack.ui.home.swims.SwimsPlaceholder
import com.github.se.pooltrack.ui.home.swims.WeekStrip
import java.time.LocalDate

/** The page under the header once loaded, top to bottom. */
@Composable
internal fun HomeContent(
    state: HomeUiState,
    onOpenPasses: () -> Unit,
    onSeeAll: () -> Unit,
    onSwimBackUp: () -> Unit,
) {
  LastSwimHero(
      lastSwim = state.lastSwim,
      modifier = Modifier.testTag(HomeScreenTestTags.LAST_SWIM_HERO),
  )
  WeekStrip(
      week = state.week,
      streakWeeks = state.streakWeeks,
      modifier = Modifier.testTag(HomeScreenTestTags.WEEK_STRIP),
  )
  val pass = state.pass
  if (pass == null) {
    NoPassCard(
        onImport = onOpenPasses,
        modifier = Modifier.testTag(HomeScreenTestTags.NO_PASS_CARD),
    )
  } else {
    passBannerText(pass)?.let {
      PassBanner(
          text = it,
          onAddPass = onOpenPasses,
          modifier = Modifier.testTag(HomeScreenTestTags.EXPIRATION_BANNER),
      )
    }
    PassTicket(pass = pass, modifier = Modifier.testTag(HomeScreenTestTags.PASS_TICKET))
  }
  if (state.isEmpty) {
    SwimsPlaceholder(modifier = Modifier.testTag(HomeScreenTestTags.SWIMS_PLACEHOLDER))
  } else {
    DistanceCard(
        monthKm = state.monthKm,
        previousKm = state.previousMonthKm,
        bestKm = state.bestMonthKm,
        previousMonth = LocalDate.now().minusMonths(1).month,
        modifier = Modifier.testTag(HomeScreenTestTags.DISTANCE_CARD),
    )
    LifetimeCard(
        lifetimeKm = state.lifetimeKm,
        since = state.firstDistanceMonth,
        modifier = Modifier.testTag(HomeScreenTestTags.LIFETIME_CARD),
    )
    SectionHeader(title = "Recent swims", trailing = "See all", onTrailingClick = onSeeAll)
    RecentSwims(
        swims = state.recentSwims,
        modifier = Modifier.testTag(HomeScreenTestTags.RECENT_SWIMS),
    )
    DeepEndFooter(
        onSwimBackUp = onSwimBackUp,
        modifier = Modifier.testTag(HomeScreenTestTags.DEEP_END_FOOTER),
    )
  }
}
