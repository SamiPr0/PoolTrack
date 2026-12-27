// Co-authored-by: Claude Sonnet 5.6 <noreply@anthropic.com>
package com.github.se.pooltrack.ui.home

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.junit4.v2.createComposeRule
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
import com.github.se.pooltrack.ui.account.AccountViewModel
import com.github.se.pooltrack.ui.home.state.HomeViewModel
import com.github.se.pooltrack.ui.navigation.NavigationActions
import com.github.se.pooltrack.ui.navigation.Screen
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import com.github.se.pooltrack.utils.FakeAuthRepository
import com.github.se.pooltrack.utils.FakeEntryRepository
import com.github.se.pooltrack.utils.FakeSubscriptionRepository
import com.github.se.pooltrack.utils.MainDispatcherRule
import io.mockk.mockk
import java.time.Instant
import java.time.temporal.ChronoUnit
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

// Long enough for the scroll back to the top to finish.
private const val SCROLL_BACK_MILLIS = 3_000L

@Config(qualifiers = "w360dp-h480dp")
@RunWith(RobolectricTestRunner::class)
class HomeScreenScrollTest {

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

  private val swims =
      listOf(
          Entry(
              Instant.now().minus(10, ChronoUnit.DAYS).toEpochMilli(),
              "p",
              swimDistanceMeters = 1250,
          ),
          Entry(
              Instant.now().minus(20, ChronoUnit.DAYS).toEpochMilli(),
              "p",
              swimDistanceMeters = 1000,
          ),
      )

  @Test
  fun scrollingToTheEnd_andSwimmingBackUp_returnsToTheTop() {
    val viewModel =
        HomeViewModel(
            FakeEntryRepository(swims),
            FakeSubscriptionRepository(),
            FakeAuthRepository(),
        )
    composeRule.setContent {
      CompositionLocalProvider(LocalViewModelStoreOwner provides TestOwner()) {
        PoolTrackTheme(darkTheme = true) { HomeScreen(viewModel, navigationActions) }
      }
    }

    composeRule.onNodeWithText("Swim back up").performScrollTo()
    composeRule.waitForIdle()
    composeRule.onNodeWithText("Swim back up").performClick()
    composeRule.mainClock.advanceTimeBy(SCROLL_BACK_MILLIS)
    composeRule.waitForIdle()

    composeRule.onNodeWithText("Ready for a swim?").assertExists()
  }
}
