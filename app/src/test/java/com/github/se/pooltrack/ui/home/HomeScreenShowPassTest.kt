package com.github.se.pooltrack.ui.home

import android.net.Uri
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.activity.result.contract.ActivityResultContract
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.core.app.ActivityOptionsCompat
import androidx.lifecycle.HasDefaultViewModelProviderFactory
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.github.se.pooltrack.model.subscription.Subscription
import com.github.se.pooltrack.ui.account.AccountViewModel
import com.github.se.pooltrack.ui.home.state.HomeViewModel
import com.github.se.pooltrack.ui.navigation.NavigationActions
import com.github.se.pooltrack.ui.navigation.Screen
import com.github.se.pooltrack.utils.FakeAuthRepository
import com.github.se.pooltrack.utils.FakeEntryRepository
import com.github.se.pooltrack.utils.FakeSubscriptionRepository
import com.github.se.pooltrack.utils.MainDispatcherRule
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Home's "Show pass" button for a pass restored from the backup, which has no PDF on the device.
 */
@Config(qualifiers = "w400dp-h1600dp")
@RunWith(RobolectricTestRunner::class)
class HomeScreenShowPassTest {

  private val mainDispatcherRule = MainDispatcherRule()
  private val composeRule = createComposeRule()

  @get:Rule val rules: RuleChain = RuleChain.outerRule(mainDispatcherRule).around(composeRule)

  private val restored = Subscription(id = "r", uri = "", displayName = "R", addedAtEpochMilli = 1L)
  private val subscriptions = FakeSubscriptionRepository(listOf(restored), "r")
  private val navigatedTo = mutableListOf<Screen>()
  private val navigationActions =
      object : NavigationActions(mockk(relaxed = true)) {
        override fun navigateTo(screen: Screen) {
          navigatedTo += screen
        }
      }
  private val launchedMimeTypes = mutableListOf<List<String>>()

  private class TestOwner : ViewModelStoreOwner, HasDefaultViewModelProviderFactory {
    override val viewModelStore = ViewModelStore()
    override val defaultViewModelProviderFactory: ViewModelProvider.Factory = viewModelFactory {
      initializer { AccountViewModel(FakeAuthRepository(FakeAuthRepository.GOOGLE_USER)) }
    }
    override val defaultViewModelCreationExtras: CreationExtras = CreationExtras.Empty
  }

  /** A picker that answers every request with [picked], or with a cancellation when `null`. */
  private fun showHome(picked: Uri?, navigation: NavigationActions? = navigationActions) {
    val registry =
        object : ActivityResultRegistry() {
          override fun <I, O> onLaunch(
              requestCode: Int,
              contract: ActivityResultContract<I, O>,
              input: I,
              options: ActivityOptionsCompat?,
          ) {
            @Suppress("UNCHECKED_CAST") launchedMimeTypes += (input as Array<String>).toList()
            dispatchResult(requestCode, picked)
          }
        }
    val registryOwner =
        object : ActivityResultRegistryOwner {
          override val activityResultRegistry = registry
        }
    val viewModel = HomeViewModel(FakeEntryRepository(), subscriptions, FakeAuthRepository())
    composeRule.setContent {
      CompositionLocalProvider(
          LocalViewModelStoreOwner provides TestOwner(),
          LocalActivityResultRegistryOwner provides registryOwner,
      ) {
        HomeScreen(viewModel, navigation)
      }
    }
  }

  @Test
  fun showPass_asksForThePdfThenAttachesItAndOpens_whenThePassHasNone() {
    showHome(Uri.parse("content://docs/pass.pdf"))

    composeRule.onNodeWithTag(HomeScreenTestTags.OPEN_SUBSCRIPTION_FAB).performClick()
    composeRule.waitForIdle()

    assertEquals("application/pdf", launchedMimeTypes.single().first())
    assertEquals("content://docs/pass.pdf", subscriptions.storedSubscriptions.single().uri)
    assertEquals(listOf<Screen>(Screen.SubscriptionQuickView), navigatedTo)
  }

  @Test
  fun showPass_opensNothing_whenThePickerIsCancelled() {
    showHome(picked = null)

    composeRule.onNodeWithTag(HomeScreenTestTags.OPEN_SUBSCRIPTION_FAB).performClick()
    composeRule.waitForIdle()

    assertEquals(1, launchedMimeTypes.size)
    assertEquals("", subscriptions.storedSubscriptions.single().uri)
    assertEquals(emptyList<Screen>(), navigatedTo)
  }

  @Test
  fun showPass_attachesThePdf_whenThereIsNoNavigation() {
    showHome(Uri.parse("content://docs/pass.pdf"), navigation = null)

    composeRule.onNodeWithTag(HomeScreenTestTags.OPEN_SUBSCRIPTION_FAB).performClick()
    composeRule.waitForIdle()

    assertEquals("content://docs/pass.pdf", subscriptions.storedSubscriptions.single().uri)
  }
}
