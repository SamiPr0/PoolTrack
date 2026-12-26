// Co-authored-by: Claude Sonnet 5.6 <noreply@anthropic.com>

package com.github.se.pooltrack.ui.subscription

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import com.github.se.pooltrack.model.entry.Entry
import com.github.se.pooltrack.model.subscription.Subscription
import com.github.se.pooltrack.ui.navigation.NavigationTestTags
import com.github.se.pooltrack.ui.navigation.Screen
import com.github.se.pooltrack.ui.subscription.passes.EmptyAddCard
import com.github.se.pooltrack.ui.subscription.passes.NoActivePass
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import com.github.se.pooltrack.utils.FakeAuthRepository
import com.github.se.pooltrack.utils.FakeEntryRepository
import com.github.se.pooltrack.utils.FakeSubscriptionRepository
import com.github.se.pooltrack.utils.awaitContentDescription
import org.junit.Assert.assertEquals
import org.junit.Test

private const val TYPED_ENTRIES = 10

/** Editing, adding and deleting passes, and the header and bottom bar. */
class SubscriptionScreenChangeTest : SubscriptionScreenTestBase() {

  // ---------- edit ----------

  /** Breaks if a saved edit keeps the old pass name or leaves the form open. */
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

  /** Breaks if closing the edit form saves it or leaves the pass page. */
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

  /** Breaks if a new pass loses its file or entry limit, or the form stays open. */
  @Test
  fun add_storesThePickedFile_andReturnsToTheList() {
    val repo = FakeSubscriptionRepository()
    setScreen(repo)

    tag(SubscriptionScreenTestTags.EMPTY_ADD_BUTTON).performClick()
    tag(SubscriptionScreenTestTags.EXPIRATION_ENTRIES_BUTTON).performClick()
    tag(SubscriptionScreenTestTags.EXPIRATION_ENTRIES_FIELD)
        .performTextInput(TYPED_ENTRIES.toString())
    tag(SubscriptionScreenTestTags.EXPIRATION_CONFIRM_BUTTON).performClick()
    composeRule.waitForIdle()

    val stored = repo.storedSubscriptions.single()
    assertEquals(pdfUri.toString(), stored.uri)
    assertEquals(TYPED_ENTRIES, stored.maxEntries)
    tag(SubscriptionScreenTestTags.FORM_PAGE).assertDoesNotExist()
    tag(SubscriptionScreenTestTags.SUBSCRIPTION_LIST).assertExists()
  }

  /** Breaks if closing the add form stores a pass. */
  @Test
  fun add_close_storesNothing() {
    val repo = FakeSubscriptionRepository()
    setScreen(repo)

    tag(SubscriptionScreenTestTags.EMPTY_ADD_BUTTON).performClick()
    tag(SubscriptionScreenTestTags.FORM_CLOSE_BUTTON).performClick()

    assertEquals(emptyList<Subscription>(), repo.storedSubscriptions)
    tag(SubscriptionScreenTestTags.EMPTY_ADD_BUTTON).assertIsDisplayed()
  }

  /** Breaks if the add form stops previewing the picked file. */
  @Test
  fun add_previewsThePickedFile() {
    setScreen()

    tag(SubscriptionScreenTestTags.EMPTY_ADD_BUTTON).performClick()
    composeRule.awaitContentDescription("Pass preview")

    composeRule.onNodeWithContentDescription("Pass preview").assertIsDisplayed()
    assertEquals(listOf(pdfUri.toString()), renderedUris.distinct())
  }

  // ---------- delete ----------

  /** Breaks if deleting skips the confirmation or stops saying that entries stay. */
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

  /** Breaks if cancelling a deletion removes the pass or leaves its page. */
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

  /** Breaks if confirming a deletion removes another pass or does not return to the list. */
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

  /** Breaks if deleting the last pass does not show the empty state. */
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

  /** Breaks if the header loses the account avatar or its title. */
  @Test
  fun header_showsTheProfileAvatar() {
    setScreen()

    composeRule.onNodeWithContentDescription("Account").assertIsDisplayed()
    tag(NavigationTestTags.TOP_BAR_TITLE).assertTextEquals("Passes")
  }

  /** Breaks if a failed sign-in from the header is not reported. */
  @Test
  fun header_signedOutAvatar_showsTheSignInErrorInASnackbar() {
    val auth =
        FakeAuthRepository(googleSignInResult = Result.failure(IllegalStateException("No network")))
    setScreen(auth = auth)

    composeRule.onNodeWithContentDescription("Sign in to back up your data").performClick()
    composeRule.waitForIdle()

    composeRule.onNodeWithText("No network").assertIsDisplayed()
  }

  /** Breaks if a bottom tab opens the wrong destination. */
  @Test
  fun bottomBarTabs_navigateToTheirDestinations() {
    val navigation = RecordingNavigation()
    setScreen(navigation = navigation)

    tag(NavigationTestTags.HOME_TAB).performClick()
    tag(NavigationTestTags.HISTORY_TAB).performClick()

    assertEquals(listOf(Screen.Home, Screen.History), navigation.destinations)
  }

  /** Breaks if tapping a tab without navigation actions crashes or changes the screen. */
  @Test
  fun bottomBarTab_doesNothing_withoutNavigationActions() {
    setScreen(navigation = null)

    tag(NavigationTestTags.HOME_TAB).performClick()

    tag(SubscriptionScreenTestTags.EMPTY_ADD_BUTTON).assertIsDisplayed()
  }

  // ---------- states without their optional parameters ----------

  /** Breaks if the empty states need a modifier to show their text. */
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
