package com.github.se.pooltrack.e2e

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithTag
import com.github.se.pooltrack.ui.history.HistoryScreenTestTags
import com.github.se.pooltrack.ui.home.HomeScreenTestTags
import com.github.se.pooltrack.ui.navigation.NavigationTestTags
import com.github.se.pooltrack.ui.poolstay.PoolStayScreenTestTags
import com.github.se.pooltrack.ui.subscription.SubscriptionScreenTestTags
import java.time.Duration
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

/**
 * Error states: documents in the account that an older or newer version wrote, or that were edited
 * by hand, must never crash the app or trap the user. Unusable ones are skipped.
 */
class DamagedDataFlowTest : EndToEndTest() {

  private fun seedDamagedDocuments() {
    runBlocking {
      // Subscriptions missing a field the app cannot do without.
      store.set(
          "subscriptions",
          "no-id",
          mapOf("displayName" to "No id", "addedAtEpochMilli" to 1L),
      )
      store.set("subscriptions", "no-name", mapOf("id" to "no-name", "addedAtEpochMilli" to 1L))
      store.set(
          "subscriptions",
          "no-date",
          mapOf("id" to "no-date", "displayName" to "No date"),
      )
      store.set(
          "subscriptions",
          "wrong-type",
          mapOf("id" to "wrong-type", "displayName" to "Wrong type", "addedAtEpochMilli" to "soon"),
      )
      // Entries without a usable moment.
      store.set("entries", "no-time", mapOf("subscriptionId" to "sub-1"))
      store.set("entries", "text-time", mapOf("timestampEpochMilli" to "yesterday"))
    }
  }

  @Test
  fun unusableDocuments_areSkipped_andTheGoodOnesStillShow() {
    seedSubscription(id = "sub-1", name = "Good pass")
    seedEntry(daysAgo = 2, subscriptionId = "sub-1", distance = 300)
    seedDamagedDocuments()
    launchApp()

    tag(HomeScreenTestTags.PASS_TICKET).assertIsDisplayed()
    assertShows(HomeScreenTestTags.RECENT_SWIMS, "0.30 km")

    click(NavigationTestTags.SUBSCRIPTION_TAB)
    composeRule.onAllNodesWithTag(SubscriptionScreenTestTags.SUBSCRIPTION_ITEM).assertCountEquals(1)

    click(NavigationTestTags.HISTORY_TAB)
    composeRule.onAllNodesWithTag(HistoryScreenTestTags.ENTRY_ITEM).assertCountEquals(1)
  }

  @Test
  fun anEntryWhoseAwaitingFlagIsMissingOrNotABoolean_isSkipped_andNeverTrapsTheUser() {
    runBlocking {
      val timestamp = startedAt.minus(Duration.ofHours(AWAITING_FOR_HOURS)).toEpochMilli()
      store.set(
          "entries",
          "odd-1",
          mapOf("timestampEpochMilli" to timestamp, "awaitingDistance" to "yes"),
      )
      store.set(
          "entries",
          "odd-2",
          mapOf(
              "timestampEpochMilli" to timestamp - ONE_SECOND_MILLIS,
              "swimDistanceMeters" to 400,
          ),
      )
    }
    seedEntry(daysAgo = 2, subscriptionId = null, distance = 300)
    launchApp()

    tag(PoolStayScreenTestTags.LOG_TITLE).assertDoesNotExist()
    tag(NavigationTestTags.BOTTOM_NAVIGATION_MENU).assertIsDisplayed()
    val entries = storedEntries()
    assertEquals(1, entries.size)
    assertFalse(entries.any { it.awaitingDistance })
  }

  private companion object {
    const val AWAITING_FOR_HOURS = 3L
    const val ONE_SECOND_MILLIS = 1_000L
  }
}
