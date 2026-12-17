package com.github.se.pooltrack.e2e

import androidx.compose.ui.test.assertIsDisplayed
import com.github.se.pooltrack.ui.home.HomeScreenTestTags
import com.github.se.pooltrack.ui.navigation.NavigationTestTags
import com.github.se.pooltrack.ui.poolstay.PoolStayScreenTestTags
import com.github.se.pooltrack.ui.subscription.quickview.SubscriptionQuickViewScreenTestTags
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** What the scanner's verdict does to the entries of the pass shown at the pool entrance. */
class ScanDecisionFlowTest : EndToEndTest() {

  private fun launchAppWithAPass() {
    seedSubscription(maxEntries = PASS_ENTRIES)
    launchApp()
  }

  @Test
  fun declinedScan_isNotCounted() {
    launchAppWithAPass()

    showThePass()
    click(NavigationTestTags.GO_BACK_BUTTON)

    assertTrue(storedEntries().isEmpty())
    assertShows(HomeScreenTestTags.PASS_TICKET, "$PASS_ENTRIES left")
  }

  @Test
  fun acceptedScan_isCounted_andTheStayTakesOverTheApp() {
    launchAppWithAPass()

    showThePass()
    click(SubscriptionQuickViewScreenTestTags.ACCEPT_BUTTON)

    assertEquals(1, storedEntries().size)
    tag(PoolStayScreenTestTags.ENJOY_MESSAGE).assertIsDisplayed()
    tag(NavigationTestTags.BOTTOM_NAVIGATION_MENU).assertDoesNotExist()
  }

  @Test
  fun scanCancelledByMistake_removesTheEntry_andGivesTheAppBack() {
    launchAppWithAPass()
    showThePass()
    click(SubscriptionQuickViewScreenTestTags.ACCEPT_BUTTON)

    click(PoolStayScreenTestTags.CANCEL_BUTTON)

    assertTrue(storedEntries().isEmpty())
    tag(NavigationTestTags.BOTTOM_NAVIGATION_MENU).assertIsDisplayed()
    assertShows(HomeScreenTestTags.PASS_TICKET, "$PASS_ENTRIES left")
  }

  private companion object {
    const val PASS_ENTRIES = 10
  }
}
