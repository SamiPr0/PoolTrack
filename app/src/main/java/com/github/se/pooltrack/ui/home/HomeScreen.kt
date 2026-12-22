package com.github.se.pooltrack.ui.home

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.se.pooltrack.ui.account.AccountButton
import com.github.se.pooltrack.ui.components.PoolSnackbar
import com.github.se.pooltrack.ui.components.SectionHeader
import com.github.se.pooltrack.ui.components.poolGlows
import com.github.se.pooltrack.ui.home.pass.NoPassCard
import com.github.se.pooltrack.ui.home.pass.PassBanner
import com.github.se.pooltrack.ui.home.pass.PassFab
import com.github.se.pooltrack.ui.home.pass.PassTicket
import com.github.se.pooltrack.ui.home.pass.passBannerText
import com.github.se.pooltrack.ui.home.state.HomeUiState
import com.github.se.pooltrack.ui.home.state.HomeViewModel
import com.github.se.pooltrack.ui.home.stats.DistanceCard
import com.github.se.pooltrack.ui.home.stats.LifetimeCard
import com.github.se.pooltrack.ui.home.swims.LastSwimHero
import com.github.se.pooltrack.ui.home.swims.RecentSwims
import com.github.se.pooltrack.ui.home.swims.SwimsPlaceholder
import com.github.se.pooltrack.ui.home.swims.WeekStrip
import com.github.se.pooltrack.ui.navigation.BottomNavigationMenu
import com.github.se.pooltrack.ui.navigation.NavigationActions
import com.github.se.pooltrack.ui.navigation.Screen
import com.github.se.pooltrack.ui.navigation.Tab
import com.github.se.pooltrack.ui.subscription.card.PASS_MIME_TYPES
import com.github.se.pooltrack.ui.subscription.formatCooldown
import com.github.se.pooltrack.ui.subscription.rememberRemainingCooldown
import com.github.se.pooltrack.ui.theme.PoolDimens
import com.github.se.pooltrack.ui.theme.WaterDepth
import com.github.se.pooltrack.ui.theme.spacing
import java.time.LocalDate
import java.time.LocalTime
import kotlinx.coroutines.launch

object HomeScreenTestTags {
  const val LAST_SWIM_HERO = "HomeScreenLastSwimHero"
  const val WEEK_STRIP = "HomeScreenWeekStrip"
  const val EXPIRATION_BANNER = "HomeScreenExpirationBanner"
  const val PASS_TICKET = "HomeScreenPassTicket"
  const val NO_PASS_CARD = "HomeScreenNoPassCard"
  const val DISTANCE_CARD = "HomeScreenDistanceCard"
  const val LIFETIME_CARD = "HomeScreenLifetimeCard"
  const val RECENT_SWIMS = "HomeScreenRecentSwims"
  const val SWIMS_PLACEHOLDER = "HomeScreenSwimsPlaceholder"
  const val DEEP_END_FOOTER = "HomeScreenDeepEndFooter"
  const val LOADING = "HomeScreenLoading"
  const val OPEN_SUBSCRIPTION_FAB = "HomeScreenOpenSubscriptionFab"
}

/** How much of the page is scrolled for each deeper step of the water, as a fraction. */
private val DEPTH_STEPS = listOf(0.25f, 0.5f, 0.75f)

/** The depth of the bottom bar's water once [scrolled] of [max] pixels were scrolled. */
fun waterDepthFor(scrolled: Int, max: Int): WaterDepth {
  if (max <= 0 || scrolled <= 0) return WaterDepth.Surface
  val fraction = scrolled.toFloat() / max
  return when (DEPTH_STEPS.count { fraction >= it }) {
    0 -> WaterDepth.Surface
    1 -> WaterDepth.Shallow
    2 -> WaterDepth.Deep
    else -> WaterDepth.Abyss
  }
}

private val BottomClearance = 92.dp

/**
 * HomeScreen: the app's landing page. A greeting, when the user last swam, this week, the active
 * pass (information only: the QR code is never shown here), the distance this month and all time,
 * the latest swims, and a gold "Show pass" button above the water bar that deepens as the user
 * scrolls.
 */
@Composable
fun HomeScreen(
    viewModel: HomeViewModel = viewModel(),
    navigationActions: NavigationActions? = null,
) {
  val state by viewModel.uiState.collectAsState()
  val lastEntryTimestamp by viewModel.lastEntryTimestamp.collectAsState()
  val remainingCooldown = rememberRemainingCooldown(lastEntryTimestamp)

  val snackbarHostState = remember { SnackbarHostState() }
  val coroutineScope = rememberCoroutineScope()
  val scrollState = rememberScrollState()
  val depth by remember {
    derivedStateOf { waterDepthFor(scrollState.value, scrollState.maxValue) }
  }

  val pickPdfLauncher =
      rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        viewModel.onPdfPicked(uri?.toString()) {
          navigationActions?.navigateTo(Screen.SubscriptionQuickView)
        }
      }

  Scaffold(
      containerColor = MaterialTheme.colorScheme.background,
      bottomBar = {
        BottomNavigationMenu(
            selectedTab = Tab.Home,
            onTabSelected = { tab -> navigationActions?.navigateTo(tab.destination) },
            depth = depth,
        )
      },
      snackbarHost = {
        SnackbarHost(
            snackbarHostState,
            modifier =
                Modifier.padding(
                    start = MaterialTheme.spacing.lg,
                    end = MaterialTheme.spacing.lg,
                    bottom = MaterialTheme.spacing.md,
                ),
        ) { data ->
          PoolSnackbar(message = data.visuals.message)
        }
      },
      floatingActionButton = floatingActionButton@{
            // Stays clickable even while "locked" (rather than enabled = false) so tapping it can
            // explain why, instead of silently doing nothing.
            val cooldown = remainingCooldown
            // No pass to show while loading, without a pass or once it expired.
            if (state.isLoading || state.pass?.isExpired != false) return@floatingActionButton
            PassFab(
                locked = cooldown != null,
                onClick = {
                  if (cooldown != null) {
                    coroutineScope.launch {
                      snackbarHostState.showSnackbar(
                          "Already entered the pool — reopen in ${formatCooldown(cooldown)}"
                      )
                    }
                  } else if (viewModel.needsPdf) {
                    pickPdfLauncher.launch(PASS_MIME_TYPES)
                  } else {
                    navigationActions?.navigateTo(Screen.SubscriptionQuickView)
                  }
                },
                modifier =
                    Modifier.padding(bottom = PoolDimens.FabLift)
                        .testTag(HomeScreenTestTags.OPEN_SUBSCRIPTION_FAB),
            )
          },
  ) { paddingValues ->
    Box(modifier = Modifier.fillMaxSize().poolGlows()) {
      Column(
          modifier =
              Modifier.fillMaxSize()
                  .nestedScroll(rememberPullTick())
                  .verticalScroll(scrollState)
                  .windowInsetsPadding(WindowInsets.statusBars)
                  .padding(
                      start = MaterialTheme.spacing.lg,
                      end = MaterialTheme.spacing.lg,
                      top = PoolDimens.PageTop,
                      bottom = paddingValues.calculateBottomPadding() + BottomClearance,
                  ),
          verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.lg),
      ) {
        HomeHeader(
            greeting = greetingFor(LocalTime.now().hour, state.userName),
            trailing = {
              AccountButton(
                  onError = { message ->
                    coroutineScope.launch { snackbarHostState.showSnackbar(message) }
                  },
              )
            },
        )
        if (state.isLoading) {
          HomeSkeleton(modifier = Modifier.testTag(HomeScreenTestTags.LOADING))
        } else {
          HomeContent(
              state = state,
              onOpenPasses = { navigationActions?.navigateTo(Screen.Subscription) },
              onSeeAll = { navigationActions?.navigateTo(Screen.History) },
              onSwimBackUp = { coroutineScope.launch { scrollState.animateScrollTo(0) } },
          )
        }
      }
    }
  }
}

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
        since = state.firstSwimMonth,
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
