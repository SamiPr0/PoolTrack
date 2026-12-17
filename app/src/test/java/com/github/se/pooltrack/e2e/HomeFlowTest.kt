package com.github.se.pooltrack.e2e

import androidx.compose.ui.test.assertIsDisplayed
import com.github.se.pooltrack.ui.home.HomeScreenTestTags
import java.time.LocalTime
import org.junit.Test

/** Home: what the hero, the pass ticket, its banner and the distances say about the account. */
class HomeFlowTest : EndToEndTest() {

  @Test
  fun emptyAccount_welcomesTheUser_andAsksForAPass() {
    launchApp()

    assertShows(HomeScreenTestTags.LAST_SWIM_HERO, "swims yet")
    tag(HomeScreenTestTags.NO_SUBSCRIPTION_TODO).assertIsDisplayed()
    tag(HomeScreenTestTags.SWIMS_PLACEHOLDER).assertExists()
    tag(HomeScreenTestTags.DISTANCE_CARD).assertDoesNotExist()
  }

  @Test
  fun weeklySwimmer_seesTheirStreak_andTheirDistances() {
    seedSubscription(id = "sub-1", price = 60.0, maxEntries = 20)
    listOf(0L, 7L, 14L, 21L).forEach {
      seedEntry(daysAgo = it, subscriptionId = "sub-1", distance = 1000)
    }
    launchApp()

    assertShows(HomeScreenTestTags.LAST_SWIM_HERO, "Today")
    assertShows(HomeScreenTestTags.WEEK_STRIP, "4-week streak")
    assertShows(HomeScreenTestTags.PASS_TICKET, "16 left")
    tag(HomeScreenTestTags.DISTANCE_CARD).assertExists()
    assertShows(HomeScreenTestTags.LIFETIME_CARD, "4.0")
    assertShows(HomeScreenTestTags.RECENT_SWIMS, "1.00 km")
  }

  @Test
  fun lastSwimYesterday_isWordedAsOneDay() {
    seedEntryAtThisTime(daysAgo = 1)
    launchApp()
    assertShows(HomeScreenTestTags.LAST_SWIM_HERO, "day ago")
  }

  @Test
  fun lastSwimNineDaysAgo_isWordedInDays() {
    seedEntryAtThisTime(daysAgo = 9)
    seedEntryAtThisTime(daysAgo = 10)
    launchApp()

    assertShows(HomeScreenTestTags.LAST_SWIM_HERO, "9")
    assertShows(HomeScreenTestTags.LAST_SWIM_HERO, "days ago")
  }

  /**
   * The hero counts elapsed time, not calendar days: an entry at noon is under a day old at 00:30
   * the next day. Seeding at the current time of day keeps these tests independent of the hour.
   */
  private fun seedEntryAtThisTime(daysAgo: Long) {
    val now = LocalTime.now()
    seedEntry(daysAgo = daysAgo, hour = now.hour, minute = now.minute)
  }

  private fun passWith(expiresInDays: Long?, maxEntries: Int? = null, used: Int = 0) {
    seedSubscription(id = "sub-1", expiresInDays = expiresInDays, maxEntries = maxEntries)
    repeat(used) { seedEntry(daysAgo = (it + 1).toLong(), subscriptionId = "sub-1") }
    launchApp()
  }

  @Test
  fun passWithoutExpiry_saysSo_andHasNoBanner() {
    passWith(expiresInDays = null)

    assertShows(HomeScreenTestTags.PASS_TICKET, "No expiry")
    tag(HomeScreenTestTags.EXPIRATION_BANNER).assertDoesNotExist()
  }

  @Test
  fun passExpiringTomorrow_warnsInABanner() {
    passWith(expiresInDays = 1)

    assertShows(HomeScreenTestTags.EXPIRATION_BANNER, "Expires tomorrow")
  }

  @Test
  fun passExpiringInAFewDays_warnsInABanner() {
    passWith(expiresInDays = 3)

    assertShows(HomeScreenTestTags.EXPIRATION_BANNER, "Expires in 3 days")
    assertShows(HomeScreenTestTags.PASS_TICKET, "3 days left")
  }

  @Test
  fun passExpiringLater_hasNoBanner() {
    passWith(expiresInDays = 90)

    tag(HomeScreenTestTags.EXPIRATION_BANNER).assertDoesNotExist()
    assertShows(HomeScreenTestTags.PASS_TICKET, "left")
  }

  @Test
  fun expiredPass_asksForANewOne() {
    passWith(expiresInDays = -1)

    assertShows(HomeScreenTestTags.EXPIRATION_BANNER, "Add a new pass")
    assertShows(HomeScreenTestTags.PASS_TICKET, "EXPIRED")
  }

  @Test
  fun passWithEntries_countsTheOnesLeft() {
    passWith(expiresInDays = null, maxEntries = 10, used = 3)

    assertShows(HomeScreenTestTags.PASS_TICKET, "7 left")
  }

  @Test
  fun passWithTheLastEntries_warnsInABanner() {
    passWith(expiresInDays = null, maxEntries = 3, used = 2)

    assertShows(HomeScreenTestTags.EXPIRATION_BANNER, "1 entry left")
  }

  @Test
  fun usedUpPass_asksForANewOne() {
    passWith(expiresInDays = null, maxEntries = 2, used = 3)

    assertShows(HomeScreenTestTags.PASS_TICKET, "No entries left")
    assertShows(HomeScreenTestTags.EXPIRATION_BANNER, "Add a new pass")
  }

  @Test
  fun onlyTheEntriesOfTheActivePassCountAgainstItsLimit() {
    seedSubscription(id = "sub-1", maxEntries = 5)
    seedEntry(daysAgo = 2, subscriptionId = "sub-1")
    seedEntry(daysAgo = 3, subscriptionId = "other")
    seedEntry(daysAgo = 4)
    launchApp()

    assertShows(HomeScreenTestTags.PASS_TICKET, "4 left")
  }
}
