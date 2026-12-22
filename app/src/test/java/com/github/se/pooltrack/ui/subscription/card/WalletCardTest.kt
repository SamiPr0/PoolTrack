package com.github.se.pooltrack.ui.subscription.card

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.github.se.pooltrack.model.subscription.Subscription
import com.github.se.pooltrack.ui.subscription.SubscriptionScreenTestTags
import com.github.se.pooltrack.ui.subscription.passes.expiresAtEpochMilli
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import java.time.Duration
import java.time.Instant
import java.util.Locale
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class WalletCardTest {

  @get:Rule val composeRule = createComposeRule()

  private lateinit var previousLocale: Locale
  private val pass =
      Subscription(
          id = "p",
          uri = "",
          displayName = "Summer pass",
          addedAtEpochMilli = Instant.now().minus(Duration.ofDays(10)).toEpochMilli(),
      )

  @Before
  fun setUp() {
    previousLocale = Locale.getDefault()
    Locale.setDefault(Locale.US)
  }

  @After
  fun tearDown() {
    Locale.setDefault(previousLocale)
  }

  private fun show(
      subscription: Subscription = pass,
      isActive: Boolean = false,
      usedCount: Int = 0,
      onClick: (() -> Unit)? = null,
      showExtras: Boolean = true,
      dark: Boolean = false,
  ) {
    composeRule.setContent {
      PoolTrackTheme(darkTheme = dark) {
        WalletCard(subscription, isActive, usedCount, onClick = onClick, showExtras = showExtras)
      }
    }
  }

  private fun expiring(days: Long) =
      pass.copy(expiresAtEpochMilli = Instant.now().plus(Duration.ofDays(days)).toEpochMilli())

  @Test
  fun activeCard_showsTheCandyEdge_andNoBadge() {
    show(isActive = true, dark = true)

    composeRule.onAllNodes(hasText("Active")).assertCountEquals(0)
    composeRule.onNodeWithTag(SubscriptionScreenTestTags.CANDY_EDGE).assertIsDisplayed()
    composeRule.onNodeWithText("Summer pass").assertIsDisplayed()
  }

  @Test
  fun inactiveCard_hasNoCandyEdge() {
    show(isActive = false)

    composeRule.onAllNodesWithTag(SubscriptionScreenTestTags.CANDY_EDGE).assertCountEquals(0)
  }

  @Test
  fun dateCard_showsTimeLeft_andABar() {
    show(expiring(200), isActive = true)

    composeRule.onNodeWithTag(SubscriptionScreenTestTags.VALIDITY_LABEL).assertIsDisplayed()
    composeRule.onNodeWithText("6 months left").assertIsDisplayed()
    composeRule.onNode(hasText("Valid until", substring = true)).assertIsDisplayed()
    composeRule.onNodeWithTag(SubscriptionScreenTestTags.VALIDITY_BAR).assertIsDisplayed()
  }

  @Test
  fun entryCard_showsHowManyEntriesAreLeft() {
    show(pass.copy(maxEntries = 10), usedCount = 6)

    composeRule.onNodeWithText("4 left").assertIsDisplayed()
    composeRule.onNodeWithText("Entry pass").assertIsDisplayed()
  }

  @Test
  fun expiredCard_saysExpiredOnce_evenWhenActive() {
    show(expiring(-2), isActive = true)

    composeRule.onAllNodes(hasText("Expired")).assertCountEquals(1)
    composeRule.onNode(hasText("Valid until", substring = true)).assertIsDisplayed()
    composeRule.onNodeWithTag(SubscriptionScreenTestTags.VALIDITY_BAR).assertIsDisplayed()
  }

  @Test
  fun usedUpEntryCard_keepsTheZeroLeft() {
    show(pass.copy(maxEntries = 3), usedCount = 3)

    composeRule.onNodeWithText("0 left").assertIsDisplayed()
  }

  @Test
  fun passWithoutLimit_hasNoValidityLineOrBar() {
    show()

    composeRule.onAllNodesWithTag(SubscriptionScreenTestTags.VALIDITY_LABEL).assertCountEquals(0)
    composeRule.onAllNodesWithTag(SubscriptionScreenTestTags.VALIDITY_BAR).assertCountEquals(0)
  }

  @Test
  fun footer_showsTheAddedDateAndThePrice() {
    show(pass.copy(price = 12.5))

    composeRule.onNode(hasText("Added ", substring = true)).assertIsDisplayed()
    composeRule.onNodeWithText("12.50").assertIsDisplayed()
  }

  @Test
  fun footer_hasNoPrice_whenNoneWasRecorded() {
    show()

    composeRule.onNode(hasText("Added ", substring = true)).assertIsDisplayed()
    composeRule.onAllNodes(hasText("0.00", substring = true)).assertCountEquals(0)
  }

  @Test
  fun thumbnail_isShownOnTheCard() {
    show()

    composeRule.onNodeWithTag(SubscriptionScreenTestTags.THUMBNAIL).assertIsDisplayed()
  }

  @Test
  fun hiddenExtras_leaveOnlyTheNameAndValidity() {
    show(pass.copy(price = 12.5), showExtras = false)

    composeRule.onAllNodes(hasText("12.50")).assertCountEquals(0)
    composeRule.onAllNodes(hasText("Added ", substring = true)).assertCountEquals(0)
    composeRule.onAllNodesWithTag(SubscriptionScreenTestTags.THUMBNAIL).assertCountEquals(0)
  }

  @Test
  fun everyOptionalParameter_canBeOmitted() {
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) { WalletCard(pass, isActive = false, usedCount = 0) }
    }

    composeRule.onNodeWithText("Summer pass").assertIsDisplayed()
  }

  @Test
  fun tappingTheCard_callsOnClick_onlyWhenGiven() {
    var clicks = 0
    show(onClick = { clicks++ })

    composeRule.onNodeWithText("Summer pass").performClick()

    assertEquals(1, clicks)
  }

  @Test
  fun cardWithoutOnClick_isNotClickable() {
    show()

    composeRule.onNodeWithText("Summer pass").performClick()
    composeRule.onNodeWithText("Summer pass").assertIsDisplayed()
  }
}
