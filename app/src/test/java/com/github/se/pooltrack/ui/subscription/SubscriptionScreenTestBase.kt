// Co-authored-by: Claude Sonnet 5.6 <noreply@anthropic.com>

package com.github.se.pooltrack.ui.subscription

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.activity.result.contract.ActivityResultContract
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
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
import com.github.se.pooltrack.model.subscription.pdf.renderPassFirstPage
import com.github.se.pooltrack.ui.account.AccountViewModel
import com.github.se.pooltrack.ui.navigation.NavigationActions
import com.github.se.pooltrack.ui.navigation.Screen
import com.github.se.pooltrack.utils.FakeAuthRepository
import com.github.se.pooltrack.utils.FakeEntryRepository
import com.github.se.pooltrack.utils.FakeSubscriptionRepository
import com.github.se.pooltrack.utils.MainDispatcherRule
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import java.util.Locale
import java.util.concurrent.CopyOnWriteArrayList
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val RENDERED_PIXELS = 2
private const val OLD_ADDED_AT = 1_000_000_000_000L
private const val NEW_ADDED_AT = 1_700_000_000_000L

/** What [SubscriptionScreenTest] and [SubscriptionScreenChangeTest] share. */
@Config(qualifiers = "w400dp-h1600dp")
@RunWith(RobolectricTestRunner::class)
abstract class SubscriptionScreenTestBase {

  protected val mainDispatcherRule = MainDispatcherRule()
  protected val composeRule = createAndroidComposeRule<ComponentActivity>()

  @get:Rule val rules: RuleChain = RuleChain.outerRule(mainDispatcherRule).around(composeRule)

  protected lateinit var previousLocale: Locale
  protected val renderedUris = CopyOnWriteArrayList<String>()
  protected lateinit var pdfUri: Uri
  protected lateinit var older: Subscription
  protected lateinit var newer: Subscription

  @Before
  fun setUp() {
    previousLocale = Locale.getDefault()
    Locale.setDefault(Locale.US)
    // PdfRenderer is a native Android class Robolectric cannot run, and renderPassFirstPage has no
    // injection seam, so the PDF boundary itself is stubbed: it "renders" a tiny bitmap.
    mockkStatic("com.github.se.pooltrack.model.subscription.pdf.PdfThumbnailKt")
    every { renderPassFirstPage(any(), any()) } answers
        {
          renderedUris += secondArg<Uri>().toString()
          Bitmap.createBitmap(RENDERED_PIXELS, RENDERED_PIXELS, Bitmap.Config.ARGB_8888)
        }
    pdfUri = Uri.parse("content://pooltrack/pass.pdf")
    older =
        Subscription(
            id = "old",
            uri = pdfUri.toString(),
            displayName = "Old pass",
            addedAtEpochMilli = OLD_ADDED_AT,
        )
    newer = older.copy(id = "new", displayName = "New pass", addedAtEpochMilli = NEW_ADDED_AT)
  }

  @After
  fun tearDown() {
    Locale.setDefault(previousLocale)
    unmockkStatic("com.github.se.pooltrack.model.subscription.pdf.PdfThumbnailKt")
  }

  /** Registry that answers every launch with [result], recording the launched input. */
  protected class FakeRegistry(private val result: Uri?) : ActivityResultRegistry() {
    var launches = 0
    var launchedInput: Any? = null

    override fun <I : Any?, O : Any?> onLaunch(
        requestCode: Int,
        contract: ActivityResultContract<I, O>,
        input: I,
        options: ActivityOptionsCompat?,
    ) {
      launches++
      launchedInput = input
      @Suppress("UNCHECKED_CAST") dispatchResult(requestCode, result as O)
    }
  }

  protected class RecordingNavigation : NavigationActions(mockk(relaxed = true)) {
    val destinations = mutableListOf<Screen>()

    override fun navigateTo(screen: Screen) {
      destinations += screen
    }
  }

  /** Gives the embedded AccountButton an AccountViewModel on a fake auth repository. */
  protected class TestViewModelOwner(auth: FakeAuthRepository) :
      ViewModelStoreOwner, HasDefaultViewModelProviderFactory {
    override val viewModelStore = ViewModelStore()
    override val defaultViewModelProviderFactory: ViewModelProvider.Factory = viewModelFactory {
      initializer { AccountViewModel(auth) }
    }
    override val defaultViewModelCreationExtras: CreationExtras = CreationExtras.Empty
  }

  protected fun setScreen(
      subscriptions: FakeSubscriptionRepository = FakeSubscriptionRepository(),
      entries: FakeEntryRepository = FakeEntryRepository(),
      pickedUri: Uri? = pdfUri,
      navigation: NavigationActions? = null,
      auth: FakeAuthRepository = FakeAuthRepository(initialUser = FakeAuthRepository.GOOGLE_USER),
  ): FakeRegistry {
    val registry = FakeRegistry(pickedUri)
    val owner =
        object : ActivityResultRegistryOwner {
          override val activityResultRegistry = registry
        }
    val viewModel = SubscriptionViewModel(subscriptions, entries)
    composeRule.setContent {
      CompositionLocalProvider(
          LocalActivityResultRegistryOwner provides owner,
          LocalViewModelStoreOwner provides TestViewModelOwner(auth),
      ) {
        SubscriptionScreen(viewModel, navigation)
      }
    }
    return registry
  }

  protected fun tag(tag: String) = composeRule.onNodeWithTag(tag)

  protected fun pressBack() {
    composeRule.runOnUiThread { composeRule.activity.onBackPressedDispatcher.onBackPressed() }
    composeRule.waitForIdle()
  }

  protected fun openCard(name: String) {
    composeRule
        .onNode(hasTestTag(SubscriptionScreenTestTags.SUBSCRIPTION_ITEM) and hasText(name))
        .performClick()
    tag(SubscriptionScreenTestTags.DETAIL_PAGE).assertIsDisplayed()
  }

  protected fun repoWith(vararg subs: Subscription, activeId: String? = null) =
      FakeSubscriptionRepository(subs.toList(), initialActiveId = activeId)
}
