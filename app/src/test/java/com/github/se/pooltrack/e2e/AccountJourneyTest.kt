package com.github.se.pooltrack.e2e

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performTextInput
import com.github.se.pooltrack.ui.account.AccountButtonTestTags
import com.github.se.pooltrack.ui.account.SignInScreenTestTags
import com.github.se.pooltrack.ui.history.HistoryScreenTestTags
import com.github.se.pooltrack.ui.history.entry.AddPastEntrySheetTestTags
import com.github.se.pooltrack.ui.home.HomeScreenTestTags
import com.github.se.pooltrack.ui.navigation.NavigationTestTags
import com.github.se.pooltrack.ui.subscription.SubscriptionScreenTestTags
import com.github.se.pooltrack.utils.FakeAuthRepository
import org.junit.Assert.assertEquals
import org.junit.Test

/** The account behind the app: what signing in brings back, and what is backed up to it. */
class AccountJourneyTest : EndToEndTest() {

  @Test
  fun signingIn_bringsBackThePassAndTheSwimsOfTheAccount() {
    seedSubscription(maxEntries = PASS_ENTRIES)
    seedEntry(daysAgo = 2, subscriptionId = "sub-1", distance = SWIM_METERS)
    auth = FakeAuthRepository(initialUser = null)
    launchApp()

    click(SignInScreenTestTags.SIGN_IN_BUTTON)

    assertShows(HomeScreenTestTags.PASS_TICKET, "${PASS_ENTRIES - 1} left")
    assertShows(HomeScreenTestTags.RECENT_SWIMS, "0.40 km")
  }

  @Test
  fun signingOutAndInAgain_keepsTheDataOfTheAccount() {
    seedSubscription(maxEntries = PASS_ENTRIES)
    launchApp()

    click(AccountButtonTestTags.BUTTON)
    click(AccountButtonTestTags.SIGN_OUT_BUTTON)
    click(SignInScreenTestTags.SIGN_IN_BUTTON)

    assertShows(HomeScreenTestTags.PASS_TICKET, "$PASS_ENTRIES left")
  }

  @Test
  fun addedPass_isBackedUpToTheAccount_withItsEntryLimit() {
    launchApp()

    click(NavigationTestTags.SUBSCRIPTION_TAB)
    click(SubscriptionScreenTestTags.EMPTY_ADD_BUTTON)
    click(SubscriptionScreenTestTags.EXPIRATION_ENTRIES_BUTTON)
    tag(SubscriptionScreenTestTags.EXPIRATION_ENTRIES_FIELD).performTextInput("$PASS_ENTRIES")
    click(SubscriptionScreenTestTags.EXPIRATION_CONFIRM_BUTTON)

    val backedUp = store.document("subscriptions", store.ids("subscriptions").single())!!
    assertEquals(PASS_ENTRIES, (backedUp["maxEntries"] as Number).toInt())
  }

  @Test
  fun addedPastEntry_isBackedUp_andHomeStopsAskingForTheFirstSwim() {
    launchApp()

    click(NavigationTestTags.HISTORY_TAB)
    click(HistoryScreenTestTags.ADD_PAST_ENTRY_BUTTON)
    click(AddPastEntrySheetTestTags.YESTERDAY_CHIP)
    click(AddPastEntrySheetTestTags.ADD_BUTTON)
    click(NavigationTestTags.HOME_TAB)

    assertEquals(1, store.ids("entries").size)
    tag(HomeScreenTestTags.LAST_SWIM_HERO).assertIsDisplayed()
    composeRule
        .onNode(
            hasTestTag(HomeScreenTestTags.LAST_SWIM_HERO) and
                hasAnyDescendant(hasText("swims yet", substring = true))
        )
        .assertDoesNotExist()
  }

  private companion object {
    const val PASS_ENTRIES = 10
    const val SWIM_METERS = 400
  }
}
