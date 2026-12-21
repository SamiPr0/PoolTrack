package com.github.se.pooltrack.ui.home.pass

import androidx.activity.ComponentActivity
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.github.se.pooltrack.ui.home.state.PassKind
import com.github.se.pooltrack.ui.home.state.PassSummary
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PassBannerTest {

  @get:Rule val composeRule = createAndroidComposeRule<ComponentActivity>()

  private val pass =
      PassSummary(
          name = "P",
          kind = PassKind.Dated,
          isExpired = false,
          daysLeft = 30,
          monthsLeft = 1,
          expiryDate = LocalDate.of(2027, 1, 1),
          addedDate = LocalDate.of(2026, 1, 1),
          entriesLeft = null,
          fractionLeft = 0.5f,
      )
  private val keep = "Add a new pass to keep scanning"

  @Test
  fun text_isNull_whenThereIsNothingToWarnAbout() {
    assertNull(passBannerText(pass))
    assertNull(passBannerText(pass.copy(kind = PassKind.Open, daysLeft = null, monthsLeft = null)))
    assertNull(passBannerText(pass.copy(daysLeft = null, entriesLeft = 3)))
  }

  @Test
  fun text_warnsWhenTheDateIsNear() {
    assertEquals(PassBannerText("Expires today", keep), passBannerText(pass.copy(daysLeft = 0)))
    assertEquals(PassBannerText("Expires tomorrow", keep), passBannerText(pass.copy(daysLeft = 1)))
    assertEquals(PassBannerText("Expires in 5 days", keep), passBannerText(pass.copy(daysLeft = 5)))
    assertEquals(PassBannerText("Expires in 7 days", keep), passBannerText(pass.copy(daysLeft = 7)))
    assertNull(passBannerText(pass.copy(daysLeft = 8)))
  }

  @Test
  fun text_warnsWhenFewEntriesAreLeft() {
    val limited = pass.copy(daysLeft = null, entriesLeft = 2)

    assertEquals(PassBannerText("2 entries left", keep), passBannerText(limited))
    assertEquals(
        PassBannerText("1 entry left", keep),
        passBannerText(limited.copy(entriesLeft = 1)),
    )
  }

  @Test
  fun text_asksForANewPass_whenExpired() {
    assertEquals(
        PassBannerText("Add a new pass", "to keep scanning"),
        passBannerText(pass.copy(isExpired = true, daysLeft = null)),
    )
  }

  @Test
  fun showsTheTextAndAddsAPass() {
    var added = 0
    composeRule.setContent {
      PoolTrackTheme(darkTheme = true) {
        PassBanner(PassBannerText("Expires in 5 days", keep), { added++ }, Modifier.testTag("b"))
      }
    }

    composeRule.onNodeWithText("Expires in 5 days").assertIsDisplayed()
    composeRule.onNodeWithText(keep).assertIsDisplayed()
    composeRule.onNodeWithText("Add pass").performClick()

    assertEquals(1, added)
  }

  @Test
  fun works_withoutAModifier_inTheLightMode() {
    composeRule.setContent {
      PoolTrackTheme(darkTheme = false) { PassBanner(PassBannerText("T", "S"), {}) }
    }

    composeRule.onNodeWithText("T").assertIsDisplayed()
  }
}
