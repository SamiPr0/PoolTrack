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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.github.se.pooltrack.ui.components.poolGlows
import com.github.se.pooltrack.ui.navigation.BottomNavigationMenu
import com.github.se.pooltrack.ui.navigation.Tab
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import com.github.se.pooltrack.ui.theme.WaterDepth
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

private const val MEDIUM_PHONE = "spec:width=411dp,height=914dp"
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
        daysLeft = 242,
        monthsLeft = 8,
        expiryDate = TODAY.plusDays(242),
        addedDate = TODAY.minusMonths(4),
        entriesLeft = null,
        fractionLeft = 0.65f,
    )

internal val PreviewDefault =
    HomeUiState(
        isLoading = false,
        userName = "Sami",
        lastSwim = NOW.minusSeconds(3 * 86_400L),
        week = Week,
        streakWeeks = 4,
        pass = UnlimitedPass,
        monthKm = 7.4,
        previousMonthKm = 6.2,
        bestMonthKm = 10.0,
        lifetimeKm = 186.4,
        firstSwimMonth = YearMonth.of(2025, 3),
        recentSwims =
            listOf(
                RecentSwim(NOW.minusSeconds(3 * 86_400L), 1250),
                RecentSwim(NOW.minusSeconds(5 * 86_400L), 1000),
                RecentSwim(NOW.minusSeconds(7 * 86_400L), 750),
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
                  .padding(start = 16.dp, end = 16.dp, top = 48.dp, bottom = 164.dp),
          verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        HomeHeader(greeting = greetingFor(18, state.userName))
        if (state.isLoading) HomeSkeleton()
        else HomeContent(state, onOpenPasses = {}, onSeeAll = {}, onSwimBackUp = {})
      }
      PassFab(
          expanded = scrolled == 0,
          onClick = {},
          modifier = Modifier.align(Alignment.BottomEnd).padding(end = 16.dp, bottom = 72.dp),
      )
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
