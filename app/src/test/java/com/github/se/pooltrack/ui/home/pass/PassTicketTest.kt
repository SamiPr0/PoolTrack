package com.github.se.pooltrack.ui.home.pass

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.github.se.pooltrack.ui.home.state.PassKind
import com.github.se.pooltrack.ui.home.state.PassSummary
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import java.time.LocalDate
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PassTicketTest {

  @get:Rule val composeRule = createAndroidComposeRule<ComponentActivity>()

  private val en = Locale.ENGLISH
  private val dated =
      PassSummary(
          name = "Unlimited pass",
          kind = PassKind.Dated,
          isExpired = false,
          daysLeft = 242,
          monthsLeft = 8,
          expiryDate = LocalDate.of(2027, 7, 21),
          addedDate = LocalDate.of(2026, 3, 1),
          entriesLeft = null,
          fractionLeft = 0.6f,
      )
  private val limited =
      dated.copy(
          name = "Pool 10x",
          kind = PassKind.Limited,
          daysLeft = null,
          monthsLeft = null,
          expiryDate = null,
          entriesLeft = 4,
          fractionLeft = 0.4f,
      )
  private val open = limited.copy(kind = PassKind.Open, entriesLeft = null, fractionLeft = null)

  @Test
  fun headline_saysWhatIsLeft() {
    assertEquals("8 months left", passHeadline(dated, en))
    assertEquals("1 month left", passHeadline(dated.copy(monthsLeft = 1), en))
    assertEquals("5 days left", passHeadline(dated.copy(monthsLeft = 0, daysLeft = 5), en))
    assertEquals("1 day left", passHeadline(dated.copy(monthsLeft = 0, daysLeft = 1), en))
    assertEquals("Last day", passHeadline(dated.copy(monthsLeft = 0, daysLeft = 0), en))
    assertEquals("Expired 21 Jul 2027", passHeadline(dated.copy(isExpired = true), en))
    assertEquals("4 left", passHeadline(limited, en))
    assertEquals("No entries left", passHeadline(limited.copy(isExpired = true), en))
    assertEquals("No expiry", passHeadline(open, en))
  }

  @Test
  fun footnote_saysUntilWhenOrSinceWhen() {
    assertEquals("Valid until 21 Jul 2027", passFootnote(dated, en))
    assertNull(passFootnote(dated.copy(isExpired = true), en))
    assertEquals("Added 1 Mar 2026", passFootnote(limited, en))
    assertEquals("Added 1 Mar 2026", passFootnote(open, en))
  }

  @Test
  fun label_isTheUppercaseNameAndExpired() {
    assertEquals("UNLIMITED PASS", passLabel(dated, en))
    assertEquals("UNLIMITED PASS · EXPIRED", passLabel(dated.copy(isExpired = true), en))
  }

  @Test
  fun segmentsLeft_roundsUpAndClamps() {
    assertNull(segmentsLeft(null))
    assertEquals(0, segmentsLeft(0f))
    assertEquals(5, segmentsLeft(0.4f))
    assertEquals(PASS_SEGMENTS, segmentsLeft(1f))
    assertEquals(PASS_SEGMENTS, segmentsLeft(2f))
  }

  @Test
  fun showsADatedPass() {
    composeRule.setContent {
      PoolTrackTheme(darkTheme = true) { PassTicket(dated, Modifier.testTag("t"), en) }
    }

    composeRule.onNodeWithText("UNLIMITED PASS").assertIsDisplayed()
    composeRule.onNodeWithText("8 months left").assertIsDisplayed()
    composeRule.onNodeWithText("Valid until 21 Jul 2027").assertIsDisplayed()
  }

  @Test
  fun showsAnExpiredPassWithoutAFootnote() {
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) {
        PassTicket(dated.copy(isExpired = true, fractionLeft = 0f), locale = en)
      }
    }

    composeRule.onNodeWithText("UNLIMITED PASS · EXPIRED").assertIsDisplayed()
    composeRule.onNodeWithText("Valid until 21 Jul 2027").assertDoesNotExist()
  }

  @Test
  fun showsAnOpenPassWithoutProgress_withTheDefaultLocale() {
    composeRule.setContent { PoolTrackTheme(darkTheme = false) { PassTicket(open) } }

    composeRule.onNodeWithText("No expiry").assertIsDisplayed()
  }

  @Test
  fun recomposes_withoutChanges_andWhenAnArgumentChanges() {
    var ticks by androidx.compose.runtime.mutableIntStateOf(0)
    var arg by androidx.compose.runtime.mutableStateOf(dated)
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) {
        androidx.compose.material3.Text("tick $ticks")
        PassTicket(arg, locale = en)
      }
    }

    composeRule.runOnIdle { ticks++ }
    composeRule.waitForIdle()
    composeRule.runOnIdle { arg = limited }
    composeRule.waitForIdle()
  }

  @Test
  fun recomposes_whenEveryParameterChanges() {
    var pass by androidx.compose.runtime.mutableStateOf(dated)
    var locale by androidx.compose.runtime.mutableStateOf(Locale.ENGLISH)
    var modifier by androidx.compose.runtime.mutableStateOf<Modifier>(Modifier)

    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) { PassTicket(pass, modifier, locale) }
    }

    composeRule.runOnIdle {
      pass = open
      locale = Locale.US
      modifier = Modifier.testTag("changed")
    }
    composeRule.waitForIdle()
  }
}
