package com.github.se.pooltrack.ui.subscription

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.activity.result.contract.ActivityResultContract
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.core.app.ActivityOptionsCompat
import androidx.lifecycle.HasDefaultViewModelProviderFactory
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.github.se.pooltrack.model.entry.Entry
import com.github.se.pooltrack.model.subscription.Subscription
import com.github.se.pooltrack.model.subscription.pdf.renderPassFirstPage
import com.github.se.pooltrack.ui.account.AccountViewModel
import com.github.se.pooltrack.ui.navigation.NavigationActions
import com.github.se.pooltrack.ui.navigation.NavigationTestTags
import com.github.se.pooltrack.ui.navigation.Screen
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import com.github.se.pooltrack.utils.FakeAuthRepository
import com.github.se.pooltrack.utils.FakeEntryRepository
import com.github.se.pooltrack.utils.FakeSubscriptionRepository
import com.github.se.pooltrack.utils.MainDispatcherRule
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import java.util.Locale
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** How long to wait for the pass preview to be rendered off the main thread. */
private const val PREVIEW_TIMEOUT_MILLIS = 5_000L

// Tall screen so the list, the pinned card and the FAB are all on screen.
@Config(qualifiers = "w400dp-h1600dp")
@RunWith(RobolectricTestRunner::class)
class SubscriptionScreenTest {

  private val mainDispatcherRule = MainDispatcherRule()
  private val composeRule = createAndroidComposeRule<ComponentActivity>()

  @get:Rule val rules: RuleChain = RuleChain.outerRule(mainDispatcherRule).around(composeRule)

  private lateinit var previousLocale: Locale
  private val renderedUris = mutableListOf<String>()
  private lateinit var pdfUri: Uri
  private lateinit var older: Subscription
  private lateinit var newer: Subscription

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
          Bitmap.createBitmap(2, 2, Bitmap.Config.ARGB_8888)
        }
    pdfUri = Uri.parse("content://pooltrack/pass.pdf")
    older =
        Subscription(
            id = "old",
            uri = pdfUri.toString(),
            displayName = "Old pass",
            addedAtEpochMilli = 1_000_000_000_000L,
        )
    newer = older.copy(id = "new", displayName = "New pass", addedAtEpochMilli = 1_700_000_000_000L)
  }

  @After
  fun tearDown() {
    Locale.setDefault(previousLocale)
    unmockkStatic("com.github.se.pooltrack.model.subscription.pdf.PdfThumbnailKt")
  }

  /** Registry that answers every launch with [result], recording the launched input. */
  private class FakeRegistry(private val result: Uri?) : ActivityResultRegistry() {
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

  private class RecordingNavigation : NavigationActions(mockk(relaxed = true)) {
    val destinations = mutableListOf<Screen>()

    override fun navigateTo(screen: Screen) {
      destinations += screen
    }
  }

  /** Gives the embedded AccountButton an AccountViewModel on a fake auth repository. */
  private class TestViewModelOwner(auth: FakeAuthRepository) :
      ViewModelStoreOwner, HasDefaultViewModelProviderFactory {
    override val viewModelStore = ViewModelStore()
    override val defaultViewModelProviderFactory: ViewModelProvider.Factory = viewModelFactory {
      initializer { AccountViewModel(auth) }
    }
    override val defaultViewModelCreationExtras: CreationExtras = CreationExtras.Empty
  }

  private fun setScreen(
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

  private fun tag(tag: String) = composeRule.onNodeWithTag(tag)

  private fun pressBack() {
    composeRule.runOnUiThread { composeRule.activity.onBackPressedDispatcher.onBackPressed() }
    composeRule.waitForIdle()
  }

  private fun openCard(name: String) {
    composeRule
        .onNode(hasTestTag(SubscriptionScreenTestTags.SUBSCRIPTION_ITEM) and hasText(name))
        .performClick()
    tag(SubscriptionScreenTestTags.DETAIL_PAGE).assertIsDisplayed()
  }

  private fun repoWith(vararg subs: Subscription, activeId: String? = null) =
      FakeSubscriptionRepository(subs.toList(), initialActiveId = activeId)

  // ---------- empty state ----------

  @Test
  fun emptyState_showsOnlyTheGhostCard_andNoFab() {
    setScreen()

    tag(SubscriptionScreenTestTags.EMPTY_ADD_BUTTON).assertIsDisplayed()
    tag(SubscriptionScreenTestTags.ADD_BUTTON).assertDoesNotExist()
    tag(SubscriptionScreenTestTags.SUBSCRIPTION_LIST).assertDoesNotExist()
  }

  @Test
  fun emptyState_ghostCard_launchesThePicker_thenOpensTheAddPage() {
    val registry = setScreen()

    tag(SubscriptionScreenTestTags.EMPTY_ADD_BUTTON).performClick()

    assertEquals(
        listOf("application/pdf", "image/png", "image/jpeg"),
        (registry.launchedInput as Array<*>).toList(),
    )
    tag(SubscriptionScreenTestTags.FORM_PAGE).assertIsDisplayed()
  }

  @Test
  fun pickerReturningNothing_opensNoPage() {
    val registry = setScreen(pickedUri = null)

    tag(SubscriptionScreenTestTags.EMPTY_ADD_BUTTON).performClick()

    assertEquals(1, registry.launches)
    tag(SubscriptionScreenTestTags.FORM_PAGE).assertDoesNotExist()
    tag(SubscriptionScreenTestTags.EMPTY_ADD_BUTTON).assertIsDisplayed()
  }

  // ---------- list ----------

  @Test
  fun list_pinsTheActivePassOnTop_andUnrollsTheOthersBelowOtherPasses() {
    setScreen(repoWith(older, newer, activeId = "old"))

    composeRule.onAllNodesWithTag(SubscriptionScreenTestTags.SUBSCRIPTION_ITEM).assertCountEquals(2)
    composeRule
        .onAllNodesWithTag(SubscriptionScreenTestTags.CANDY_EDGE, useUnmergedTree = true)
        .assertCountEquals(1)
    tag(SubscriptionScreenTestTags.OTHER_PASSES_HEADER).assertIsDisplayed()
    composeRule.onNodeWithText("Other passes").assertIsDisplayed()
    composeRule.onNodeWithText("Old pass").assertIsDisplayed()
    composeRule.onNodeWithText("New pass").assertIsDisplayed()
  }

  @Test
  fun list_withNoActivePass_listsEveryPassUnderPasses() {
    setScreen(repoWith(older, newer))

    composeRule.onAllNodesWithTag(SubscriptionScreenTestTags.SUBSCRIPTION_ITEM).assertCountEquals(2)
    composeRule
        .onAllNodesWithTag(SubscriptionScreenTestTags.CANDY_EDGE, useUnmergedTree = true)
        .assertCountEquals(0)
    composeRule.onNodeWithText("No active pass").assertIsDisplayed()
    composeRule
        .onNode(
            hasText("Passes") and
                hasAnyAncestor(hasTestTag(SubscriptionScreenTestTags.OTHER_PASSES_HEADER)),
            useUnmergedTree = true,
        )
        .assertExists()
  }

  @Test
  fun list_withOnlyTheActivePass_hasNoOtherPassesHeader() {
    setScreen(repoWith(older, activeId = "old"))

    tag(SubscriptionScreenTestTags.OTHER_PASSES_HEADER).assertDoesNotExist()
    composeRule.onAllNodesWithTag(SubscriptionScreenTestTags.SUBSCRIPTION_ITEM).assertCountEquals(1)
  }

  @Test
  fun list_cardsCountOnlyTheirOwnEntries() {
    val limited = newer.copy(maxEntries = 10)
    val entries =
        FakeEntryRepository(
            listOf(
                Entry(timestampEpochMilli = 1L, subscriptionId = "new"),
                Entry(timestampEpochMilli = 2L, subscriptionId = "new"),
                Entry(timestampEpochMilli = 3L, subscriptionId = "old"),
            )
        )
    setScreen(repoWith(older, limited), entries)

    composeRule.onNodeWithText("8 left").assertIsDisplayed()
  }

  @Test
  fun fab_addsAPass_whenThereAreSome() {
    val registry = setScreen(repoWith(older))

    tag(SubscriptionScreenTestTags.ADD_BUTTON).performClick()

    assertEquals(1, registry.launches)
    tag(SubscriptionScreenTestTags.FORM_PAGE).assertIsDisplayed()
  }

  // ---------- detail ----------

  @Test
  fun tappingACard_opensItsPage_andBackReturnsToTheList() {
    setScreen(repoWith(older, newer, activeId = "old"))

    openCard("New pass")
    tag(SubscriptionScreenTestTags.SET_ACTIVE_BUTTON).assertIsDisplayed()
    tag(SubscriptionScreenTestTags.DETAIL_BACK_BUTTON).performClick()

    tag(SubscriptionScreenTestTags.DETAIL_PAGE).assertDoesNotExist()
    tag(SubscriptionScreenTestTags.SUBSCRIPTION_LIST).assertExists()
  }

  @Test
  fun setActive_activatesThePass_andReturnsToTheList() {
    val repo = repoWith(older, newer, activeId = "old")
    setScreen(repo)

    openCard("New pass")
    tag(SubscriptionScreenTestTags.SET_ACTIVE_BUTTON).performClick()

    assertEquals("new", repo.storedActiveId)
    tag(SubscriptionScreenTestTags.DETAIL_PAGE).assertDoesNotExist()
  }

  @Test
  fun activePassPage_hasNoSetActiveButton() {
    setScreen(repoWith(older, activeId = "old"))

    openCard("Old pass")

    tag(SubscriptionScreenTestTags.SET_ACTIVE_BUTTON).assertDoesNotExist()
  }

  @Test
  fun systemBack_closesThePagesStepByStep() {
    setScreen(repoWith(older, activeId = "old"))

    openCard("Old pass")
    tag(SubscriptionScreenTestTags.EDIT_BUTTON).performClick()
    tag(SubscriptionScreenTestTags.FORM_PAGE).assertIsDisplayed()
    pressBack()
    tag(SubscriptionScreenTestTags.DETAIL_PAGE).assertIsDisplayed()
    pressBack()
    tag(SubscriptionScreenTestTags.SUBSCRIPTION_LIST).assertExists()
  }

  @Test
  fun aPageForAPassThatIsGone_fallsBackToTheList() {
    val repo = repoWith(older, newer, activeId = "old")
    setScreen(repo)
    openCard("New pass")

    runBlocking { repo.deleteSubscription("new") }
    composeRule.waitForIdle()

    tag(SubscriptionScreenTestTags.DETAIL_PAGE).assertDoesNotExist()
    tag(SubscriptionScreenTestTags.SUBSCRIPTION_LIST).assertExists()
  }

  // ---------- attach file ----------

  @Test
  fun restoredPass_canGetItsFileBack() {
    val restored = newer.copy(uri = "")
    val repo = repoWith(restored)
    setScreen(repo)

    openCard("New pass")
    tag(SubscriptionScreenTestTags.ATTACH_PDF_BUTTON).performClick()
    composeRule.waitForIdle()

    assertEquals(pdfUri.toString(), repo.storedSubscriptions.single().uri)
  }

  @Test
  fun restoredPass_staysWithoutAFile_whenThePickerReturnsNothing() {
    val repo = repoWith(newer.copy(uri = ""))
    setScreen(repo, pickedUri = null)

    openCard("New pass")
    tag(SubscriptionScreenTestTags.ATTACH_PDF_BUTTON).performClick()
    composeRule.waitForIdle()

    assertEquals("", repo.storedSubscriptions.single().uri)
  }

  // ---------- edit ----------

  @Test
  fun edit_savesTheNewName_andReturnsToThePass() {
    val repo = repoWith(older, activeId = "old")
    setScreen(repo)
    openCard("Old pass")

    tag(SubscriptionScreenTestTags.EDIT_BUTTON).performClick()
    tag(SubscriptionScreenTestTags.EDIT_NAME_FIELD).performTextClearance()
    tag(SubscriptionScreenTestTags.EDIT_NAME_FIELD).performTextInput("Renamed pass")
    tag(SubscriptionScreenTestTags.EXPIRATION_CONFIRM_BUTTON).performClick()
    composeRule.waitForIdle()

    assertEquals("Renamed pass", repo.storedSubscriptions.single().displayName)
    tag(SubscriptionScreenTestTags.DETAIL_PAGE).assertIsDisplayed()
  }

  @Test
  fun edit_close_changesNothing_andReturnsToThePass() {
    val repo = repoWith(older, activeId = "old")
    setScreen(repo)
    openCard("Old pass")

    tag(SubscriptionScreenTestTags.EDIT_BUTTON).performClick()
    tag(SubscriptionScreenTestTags.FORM_CLOSE_BUTTON).performClick()

    assertEquals("Old pass", repo.storedSubscriptions.single().displayName)
    tag(SubscriptionScreenTestTags.DETAIL_PAGE).assertIsDisplayed()
  }

  // ---------- add ----------

  @Test
  fun add_storesThePickedFile_andReturnsToTheList() {
    val repo = FakeSubscriptionRepository()
    setScreen(repo)

    tag(SubscriptionScreenTestTags.EMPTY_ADD_BUTTON).performClick()
    tag(SubscriptionScreenTestTags.EXPIRATION_ENTRIES_BUTTON).performClick()
    tag(SubscriptionScreenTestTags.EXPIRATION_ENTRIES_FIELD).performTextInput("10")
    tag(SubscriptionScreenTestTags.EXPIRATION_CONFIRM_BUTTON).performClick()
    composeRule.waitForIdle()

    val stored = repo.storedSubscriptions.single()
    assertEquals(pdfUri.toString(), stored.uri)
    assertEquals(10, stored.maxEntries)
    tag(SubscriptionScreenTestTags.FORM_PAGE).assertDoesNotExist()
    tag(SubscriptionScreenTestTags.SUBSCRIPTION_LIST).assertExists()
  }

  @Test
  fun add_close_storesNothing() {
    val repo = FakeSubscriptionRepository()
    setScreen(repo)

    tag(SubscriptionScreenTestTags.EMPTY_ADD_BUTTON).performClick()
    tag(SubscriptionScreenTestTags.FORM_CLOSE_BUTTON).performClick()

    assertEquals(emptyList<Subscription>(), repo.storedSubscriptions)
    tag(SubscriptionScreenTestTags.EMPTY_ADD_BUTTON).assertIsDisplayed()
  }

  @Test
  fun add_previewsThePickedFile() {
    setScreen()

    tag(SubscriptionScreenTestTags.EMPTY_ADD_BUTTON).performClick()
    // The page is rendered off the main thread, so waitForIdle alone can return before it is shown.
    composeRule.waitUntil(PREVIEW_TIMEOUT_MILLIS) {
      composeRule
          .onAllNodesWithContentDescription("Pass preview")
          .fetchSemanticsNodes()
          .isNotEmpty()
    }

    composeRule.onNodeWithContentDescription("Pass preview").assertIsDisplayed()
    assertEquals(listOf(pdfUri.toString()), renderedUris.distinct())
  }

  // ---------- delete ----------

  @Test
  fun delete_asksForConfirmation_andSaysEntriesStay() {
    val entries =
        FakeEntryRepository(listOf(Entry(timestampEpochMilli = 1L, subscriptionId = "old")))
    setScreen(repoWith(older, activeId = "old"), entries)
    openCard("Old pass")

    tag(SubscriptionScreenTestTags.DELETE_BUTTON).performClick()

    composeRule.onNodeWithText("Delete this pass?").assertIsDisplayed()
    tag(SubscriptionScreenTestTags.DELETE_ENTRIES_NOTE).assertIsDisplayed()
  }

  @Test
  fun delete_cancel_keepsThePass_onItsPage() {
    val repo = repoWith(older, activeId = "old")
    setScreen(repo)
    openCard("Old pass")

    tag(SubscriptionScreenTestTags.DELETE_BUTTON).performClick()
    tag(SubscriptionScreenTestTags.CANCEL_DELETE_BUTTON).performClick()

    assertEquals(1, repo.storedSubscriptions.size)
    tag(SubscriptionScreenTestTags.DETAIL_PAGE).assertIsDisplayed()
    tag(SubscriptionScreenTestTags.CONFIRM_DELETE_BUTTON).assertDoesNotExist()
  }

  @Test
  fun delete_confirm_removesOnlyThatPass_andShowsTheList() {
    val repo = repoWith(older, newer, activeId = "old")
    setScreen(repo)
    openCard("New pass")

    tag(SubscriptionScreenTestTags.DELETE_BUTTON).performClick()
    tag(SubscriptionScreenTestTags.CONFIRM_DELETE_BUTTON).performClick()
    composeRule.waitForIdle()

    assertEquals(listOf("old"), repo.storedSubscriptions.map { it.id })
    tag(SubscriptionScreenTestTags.SUBSCRIPTION_LIST).assertExists()
  }

  @Test
  fun delete_ofTheLastPass_showsTheEmptyState() {
    val repo = repoWith(older, activeId = "old")
    setScreen(repo)
    openCard("Old pass")

    tag(SubscriptionScreenTestTags.DELETE_BUTTON).performClick()
    tag(SubscriptionScreenTestTags.CONFIRM_DELETE_BUTTON).performClick()
    composeRule.waitForIdle()

    tag(SubscriptionScreenTestTags.EMPTY_ADD_BUTTON).assertIsDisplayed()
  }

  // ---------- header and navigation ----------

  @Test
  fun header_showsTheProfileAvatar() {
    setScreen()

    composeRule.onNodeWithContentDescription("Account").assertIsDisplayed()
    tag(NavigationTestTags.TOP_BAR_TITLE).assertTextEquals("Passes")
  }

  @Test
  fun header_signedOutAvatar_showsTheSignInErrorInASnackbar() {
    val auth =
        FakeAuthRepository(googleSignInResult = Result.failure(IllegalStateException("No network")))
    setScreen(auth = auth)

    composeRule.onNodeWithContentDescription("Sign in to back up your data").performClick()
    composeRule.waitForIdle()

    composeRule.onNodeWithText("No network").assertIsDisplayed()
  }

  @Test
  fun bottomBarTabs_navigateToTheirDestinations() {
    val navigation = RecordingNavigation()
    setScreen(navigation = navigation)

    tag(NavigationTestTags.HOME_TAB).performClick()
    tag(NavigationTestTags.HISTORY_TAB).performClick()

    assertEquals(listOf(Screen.Home, Screen.History), navigation.destinations)
  }

  @Test
  fun bottomBarTab_doesNothing_withoutNavigationActions() {
    setScreen(navigation = null)

    tag(NavigationTestTags.HOME_TAB).performClick()

    tag(SubscriptionScreenTestTags.EMPTY_ADD_BUTTON).assertIsDisplayed()
  }

  // ---------- states without their optional parameters ----------

  @Test
  fun emptyAndNoActiveStates_composeWithoutAModifier() {
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) {
        Column {
          NoActivePass()
          EmptyAddCard(onAdd = {})
        }
      }
    }

    composeRule.onNodeWithText("No active pass").assertIsDisplayed()
    composeRule.onNodeWithText("No passes yet").assertIsDisplayed()
  }
}
