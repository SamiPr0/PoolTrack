package com.github.se.pooltrack.ui.home

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.HasDefaultViewModelProviderFactory
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.github.se.pooltrack.model.entry.Entry
import com.github.se.pooltrack.model.entry.EntryRepository
import com.github.se.pooltrack.model.subscription.Subscription
import com.github.se.pooltrack.ui.account.AccountViewModel
import com.github.se.pooltrack.ui.home.state.HomeViewModel
import com.github.se.pooltrack.ui.navigation.NavigationActions
import com.github.se.pooltrack.ui.navigation.NavigationTestTags
import com.github.se.pooltrack.ui.navigation.Screen
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import com.github.se.pooltrack.ui.theme.WaterDepth
import com.github.se.pooltrack.utils.FakeAuthRepository
import com.github.se.pooltrack.utils.FakeEntryRepository
import com.github.se.pooltrack.utils.FakeSubscriptionRepository
import com.github.se.pooltrack.utils.MainDispatcherRule
import io.mockk.mockk
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@Config(qualifiers = "w400dp-h1600dp")
@RunWith(RobolectricTestRunner::class)
class HomeScreenTest {

  private val mainDispatcherRule = MainDispatcherRule()
  private val composeRule = createComposeRule()

  @get:Rule val rules: RuleChain = RuleChain.outerRule(mainDispatcherRule).around(composeRule)

  private val navigatedTo = mutableListOf<Screen>()
  private val navigationActions =
      object : NavigationActions(mockk(relaxed = true)) {
        override fun navigateTo(screen: Screen) {
          navigatedTo += screen
        }
      }

  private class TestOwner : ViewModelStoreOwner, HasDefaultViewModelProviderFactory {
    override val viewModelStore = ViewModelStore()
    override val defaultViewModelProviderFactory: ViewModelProvider.Factory = viewModelFactory {
      initializer { AccountViewModel(FakeAuthRepository(FakeAuthRepository.GOOGLE_USER)) }
      initializer {
        HomeViewModel(FakeEntryRepository(), FakeSubscriptionRepository(), FakeAuthRepository())
      }
    }
    override val defaultViewModelCreationExtras: CreationExtras = CreationExtras.Empty
  }

  private val now = Instant.now()
  private val swims =
      listOf(
          Entry(now.minus(10, ChronoUnit.DAYS).toEpochMilli(), "p", swimDistanceMeters = 1250),
          Entry(now.minus(20, ChronoUnit.DAYS).toEpochMilli(), "p", swimDistanceMeters = 1000),
      )

  private fun pass(daysLeft: Long? = 200, maxEntries: Int? = null) =
      Subscription(
          id = "p",
          uri = "content://p",
          displayName = "Unlimited pass",
          addedAtEpochMilli = now.minus(100, ChronoUnit.DAYS).toEpochMilli(),
          expiresAtEpochMilli = daysLeft?.let { now.plus(it, ChronoUnit.DAYS).toEpochMilli() },
          maxEntries = maxEntries,
      )

  private fun show(
      entries: EntryRepository = FakeEntryRepository(swims),
      pass: Subscription? = pass(),
  ) {
    val subscriptions = FakeSubscriptionRepository(listOfNotNull(pass), pass?.id)
    val viewModel = HomeViewModel(entries, subscriptions, FakeAuthRepository())
    composeRule.setContent {
      CompositionLocalProvider(LocalViewModelStoreOwner provides TestOwner()) {
        PoolTrackTheme(darkTheme = true) {
          HomeScreen(viewModel, navigationActions, Clock.fixed(now, ZoneOffset.UTC))
        }
      }
    }
  }

  private fun tag(tag: String) = composeRule.onNodeWithTag(tag)

  @Test
  fun waterDepthFor_deepensAsThePageIsScrolled() {
    assertEquals(WaterDepth.Surface, waterDepthFor(0, 1000))
    assertEquals(WaterDepth.Surface, waterDepthFor(100, 0))
    assertEquals(WaterDepth.Surface, waterDepthFor(200, 1000))
    assertEquals(WaterDepth.Shallow, waterDepthFor(300, 1000))
    assertEquals(WaterDepth.Deep, waterDepthFor(600, 1000))
    assertEquals(WaterDepth.Abyss, waterDepthFor(900, 1000))
  }

  @Test
  fun default_showsEverySection() {
    show()

    tag(HomeScreenTestTags.LAST_SWIM_HERO).assertIsDisplayed()
    tag(HomeScreenTestTags.WEEK_STRIP).assertIsDisplayed()
    tag(HomeScreenTestTags.PASS_TICKET).assertIsDisplayed()
    tag(HomeScreenTestTags.DISTANCE_CARD).assertExists()
    tag(HomeScreenTestTags.LIFETIME_CARD).assertExists()
    tag(HomeScreenTestTags.RECENT_SWIMS).assertExists()
    tag(HomeScreenTestTags.DEEP_END_FOOTER).assertExists()
    tag(HomeScreenTestTags.EXPIRATION_BANNER).assertDoesNotExist()
    tag(HomeScreenTestTags.LOADING).assertDoesNotExist()
    composeRule.onNodeWithText("Ready for a swim?").assertIsDisplayed()
  }

  @Test
  fun empty_showsTheWelcomeThePlaceholderAndNoDistance() {
    show(entries = FakeEntryRepository(), pass = null)

    composeRule.onNodeWithText("WELCOME").assertIsDisplayed()
    tag(HomeScreenTestTags.NO_PASS_CARD).assertIsDisplayed()
    tag(HomeScreenTestTags.SWIMS_PLACEHOLDER).assertExists()
    tag(HomeScreenTestTags.DISTANCE_CARD).assertDoesNotExist()
    tag(HomeScreenTestTags.LIFETIME_CARD).assertDoesNotExist()
  }

  @Test
  fun loading_showsTheSkeleton_untilTheEntriesAreRead() {
    val never =
        object : EntryRepository by FakeEntryRepository() {
          override fun getEntries(): Flow<List<Entry>> = emptyFlow()
        }

    show(entries = never)

    tag(HomeScreenTestTags.LOADING).assertIsDisplayed()
    tag(HomeScreenTestTags.PASS_TICKET).assertDoesNotExist()
  }

  @Test
  fun expiredPass_showsTheBanner_andAddPassOpensThePasses() {
    show(pass = pass(daysLeft = -3))

    tag(HomeScreenTestTags.EXPIRATION_BANNER).assertIsDisplayed()
    composeRule.onNodeWithText("Add pass").performClick()

    assertEquals(listOf<Screen>(Screen.Subscription), navigatedTo)
  }

  @Test
  fun passWithFewEntriesLeft_showsTheBanner() {
    show(pass = pass(daysLeft = null, maxEntries = 3))

    composeRule.onNodeWithText("1 entry left").assertIsDisplayed()
  }

  @Test
  fun importPdf_opensThePasses() {
    show(entries = FakeEntryRepository(), pass = null)

    composeRule.onNodeWithText("Import PDF").performClick()

    assertEquals(listOf<Screen>(Screen.Subscription), navigatedTo)
  }

  @Test
  fun seeAll_opensTheHistory() {
    show()

    composeRule.onNodeWithText("See all").performScrollTo().performClick()

    assertEquals(listOf<Screen>(Screen.History), navigatedTo)
  }

  @Test
  fun swimBackUp_scrollsToTheTop() {
    show()

    composeRule.onNodeWithText("Swim back up").performScrollTo().performClick()
    composeRule.waitForIdle()

    composeRule.onNodeWithText("Ready for a swim?").assertIsDisplayed()
  }

  @Test
  fun showPass_opensThePass() {
    show()

    tag(HomeScreenTestTags.OPEN_SUBSCRIPTION_FAB).performClick()

    assertEquals(listOf<Screen>(Screen.SubscriptionQuickView), navigatedTo)
  }

  @Test
  fun showPass_explainsTheCooldown_afterARecentEntry() {
    val recent = Entry(now.minusSeconds(60).toEpochMilli(), "p")
    show(entries = FakeEntryRepository(listOf(recent)))

    tag(HomeScreenTestTags.OPEN_SUBSCRIPTION_FAB).performClick()
    composeRule.waitForIdle()

    composeRule.onNodeWithText("Already entered the pool", substring = true).assertIsDisplayed()
    assertEquals(emptyList<Screen>(), navigatedTo)
  }

  @Test
  fun bottomBar_navigatesToTheOtherTabs() {
    show()

    tag(NavigationTestTags.HISTORY_TAB).performClick()

    assertEquals(listOf<Screen>(Screen.History), navigatedTo)
  }

  private fun showWithoutNavigation(pass: Subscription?) {
    val viewModel =
        HomeViewModel(
            FakeEntryRepository(swims),
            FakeSubscriptionRepository(listOfNotNull(pass), pass?.id),
            FakeAuthRepository(),
        )
    composeRule.setContent {
      CompositionLocalProvider(LocalViewModelStoreOwner provides TestOwner()) {
        PoolTrackTheme(darkTheme = false) { HomeScreen(viewModel) }
      }
    }
  }

  @Test
  fun works_withoutNavigationActions() {
    showWithoutNavigation(pass())

    tag(HomeScreenTestTags.OPEN_SUBSCRIPTION_FAB).performClick()
    tag(NavigationTestTags.HISTORY_TAB).performClick()
    composeRule.onNodeWithText("See all").performScrollTo().performClick()
  }

  @Test
  fun withoutAPass_thereIsNoFab_andImportWorksWithoutNavigationActions() {
    showWithoutNavigation(pass = null)

    tag(HomeScreenTestTags.OPEN_SUBSCRIPTION_FAB).assertDoesNotExist()
    composeRule.onNodeWithText("Import PDF").performClick()
  }

  @Test
  fun usesTheViewModelOfTheOwner_whenNoneIsGiven() {
    composeRule.setContent {
      CompositionLocalProvider(LocalViewModelStoreOwner provides TestOwner()) {
        PoolTrackTheme(darkTheme = false) { HomeScreen() }
      }
    }

    composeRule.onNodeWithText("WELCOME").assertIsDisplayed()
  }
}
