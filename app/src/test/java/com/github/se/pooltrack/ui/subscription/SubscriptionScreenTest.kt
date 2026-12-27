// Co-authored-by: Claude Sonnet 5.6 <noreply@anthropic.com>

package com.github.se.pooltrack.ui.subscription

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.github.se.pooltrack.model.entry.Entry
import com.github.se.pooltrack.utils.FakeEntryRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

private const val BOTH_PASSES = 2
private const val LIMITED_ENTRIES = 10
private const val NEW_PASS_ENTRY_AT = 2L
private const val OLD_PASS_ENTRY_AT = 3L

// Tall screen so the list, the pinned card and the FAB are all on screen.
class SubscriptionScreenTest : SubscriptionScreenTestBase() {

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

    composeRule
        .onAllNodesWithTag(SubscriptionScreenTestTags.SUBSCRIPTION_ITEM)
        .assertCountEquals(BOTH_PASSES)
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

    composeRule
        .onAllNodesWithTag(SubscriptionScreenTestTags.SUBSCRIPTION_ITEM)
        .assertCountEquals(BOTH_PASSES)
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
    val limited = newer.copy(maxEntries = LIMITED_ENTRIES)
    val entries =
        FakeEntryRepository(
            listOf(
                Entry(timestampEpochMilli = 1L, subscriptionId = "new"),
                Entry(timestampEpochMilli = NEW_PASS_ENTRY_AT, subscriptionId = "new"),
                Entry(timestampEpochMilli = OLD_PASS_ENTRY_AT, subscriptionId = "old"),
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
}
