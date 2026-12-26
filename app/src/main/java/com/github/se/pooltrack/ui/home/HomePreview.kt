// Co-authored-by: Claude Sonnet 5.6 <noreply@anthropic.com>
package com.github.se.pooltrack.ui.home

import android.content.res.Configuration
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.components.MEDIUM_PHONE
import com.github.se.pooltrack.ui.components.poolGlows
import com.github.se.pooltrack.ui.home.pass.PassFab
import com.github.se.pooltrack.ui.home.state.DayStatus
import com.github.se.pooltrack.ui.home.state.HomeUiState
import com.github.se.pooltrack.ui.home.state.PassKind
import com.github.se.pooltrack.ui.home.state.PassSummary
import com.github.se.pooltrack.ui.home.state.RecentSwim
import com.github.se.pooltrack.ui.home.state.WeekDay
import com.github.se.pooltrack.ui.navigation.BottomNavigationMenu
import com.github.se.pooltrack.ui.navigation.Tab
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import com.github.se.pooltrack.ui.theme.WaterDepth
import com.github.se.pooltrack.ui.theme.spacing
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

/** Dark and Light on a Medium Phone, to compare Home with the Figma views in Android Studio. */
@Preview(
    name = "Dark",
    device = MEDIUM_PHONE,
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Preview(
    name = "Light",
    device = MEDIUM_PHONE,
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_NO,
)
private annotation class HomePreviews

private val PageTop = 48.dp
private val PageBottom = 164.dp
private val FabBottom = 72.dp
/** The hour of the day the previews pretend it is: the evening. */
private const val PREVIEW_HOUR = 18
private const val SECONDS_PER_DAY = 86_400L
/** Days since the swims of the previews. */
private const val LAST_SWIM_DAYS = 3L
private const val SECOND_SWIM_DAYS = 5L
private const val THIRD_SWIM_DAYS = 7L
private const val PASS_DAYS_LEFT = 242L
private val NOW = Instant.now()
private val ZONE = ZoneId.systemDefault()
private val TODAY = LocalDate.now(ZONE)
internal const val SCROLLED_SHALLOW = 700
internal const val SCROLLED_DEEP = 1_500
internal const val SCROLLED_FAR = 100_000

private val Week =
    listOf(
        WeekDay(DayStatus.Done, false),
        WeekDay(DayStatus.Missed, false),
        WeekDay(DayStatus.Done, false),
        WeekDay(DayStatus.Missed, false),
        WeekDay(DayStatus.Missed, false),
        WeekDay(DayStatus.Today, true),
        WeekDay(DayStatus.Future, false),
    )

private val UnlimitedPass =
    PassSummary(
        name = "Unlimited pass",
        kind = PassKind.Dated,
        isExpired = false,
        daysLeft = PASS_DAYS_LEFT,
        monthsLeft = 8,
        expiryDate = TODAY.plusDays(PASS_DAYS_LEFT),
        addedDate = TODAY.minusMonths(4),
        entriesLeft = null,
        fractionLeft = 0.65f,
    )

internal val PreviewDefault =
    HomeUiState(
        isLoading = false,
        userName = "Sami",
        lastSwim = NOW.minusSeconds(LAST_SWIM_DAYS * SECONDS_PER_DAY),
        week = Week,
        streakWeeks = 4,
        pass = UnlimitedPass,
        monthKm = 7.4,
        previousMonthKm = 6.2,
        bestMonthKm = 10.0,
        lifetimeKm = 186.4,
        firstDistanceMonth = YearMonth.of(2025, 3),
        recentSwims =
            listOf(
                RecentSwim(NOW.minusSeconds(LAST_SWIM_DAYS * SECONDS_PER_DAY), 1250),
                RecentSwim(NOW.minusSeconds(SECOND_SWIM_DAYS * SECONDS_PER_DAY), 1000),
                RecentSwim(NOW.minusSeconds(THIRD_SWIM_DAYS * SECONDS_PER_DAY), 750),
            ),
    )

internal val PreviewEmpty =
    PreviewDefault.copy(
        lastSwim = null,
        week = Week.map { it.copy(status = if (it.isToday) DayStatus.Today else DayStatus.Missed) },
        streakWeeks = 0,
        pass = null,
        recentSwims = emptyList(),
    )

internal val PreviewExpired =
    PreviewDefault.copy(
        pass =
            UnlimitedPass.copy(
                isExpired = true,
                daysLeft = null,
                monthsLeft = null,
                fractionLeft = 0f,
            )
    )

/** One Home view: the header, the [state] and the water bar over the page glows. */
@Composable
internal fun HomePage(state: HomeUiState, depth: WaterDepth, scrolled: Int) {
  PoolTrackTheme(darkTheme = isSystemInDarkTheme()) {
    Box(modifier = Modifier.fillMaxSize().poolGlows()) {
      Column(
          modifier =
              Modifier.fillMaxSize()
                  .verticalScroll(rememberScrollState(initial = scrolled))
                  .padding(
                      start = MaterialTheme.spacing.lg,
                      end = MaterialTheme.spacing.lg,
                      top = PageTop,
                      bottom = PageBottom,
                  ),
          verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.lg),
      ) {
        HomeHeader(greeting = greetingFor(PREVIEW_HOUR, state.userName))
        if (state.isLoading) HomeSkeleton()
        else HomeContent(state, onOpenPasses = {}, onSeeAll = {}, onSwimBackUp = {})
      }
      if (!state.isLoading && state.pass?.isExpired == false) {
        PassFab(
            onClick = {},
            modifier =
                Modifier.align(Alignment.BottomEnd)
                    .padding(end = MaterialTheme.spacing.lg, bottom = FabBottom),
        )
      }
      BottomNavigationMenu(
          selectedTab = Tab.Home,
          onTabSelected = {},
          modifier = Modifier.align(Alignment.BottomCenter),
          depth = depth,
      )
    }
  }
}

@HomePreviews
@Composable
private fun HomeDefaultPreview() = HomePage(PreviewDefault, WaterDepth.Surface, 0)

@HomePreviews
@Composable
private fun HomeEmptyPreview() = HomePage(PreviewEmpty, WaterDepth.Surface, 0)

@HomePreviews
@Composable
private fun HomeExpiredPreview() = HomePage(PreviewExpired, WaterDepth.Surface, 0)

@HomePreviews
@Composable
private fun HomeLoadingPreview() = HomePage(HomeUiState(userName = "Sami"), WaterDepth.Surface, 0)

@HomePreviews
@Composable
private fun HomeScrolledShallowPreview() =
    HomePage(PreviewDefault, WaterDepth.Shallow, SCROLLED_SHALLOW)

@HomePreviews
@Composable
private fun HomeScrolledDeepPreview() = HomePage(PreviewDefault, WaterDepth.Deep, SCROLLED_DEEP)

@HomePreviews
@Composable
private fun HomeScrolledAbyssPreview() = HomePage(PreviewDefault, WaterDepth.Abyss, SCROLLED_FAR)
