package com.github.se.pooltrack.ui.home

import androidx.activity.ComponentActivity
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import java.time.YearMonth
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class LifetimeCardTest {

  @get:Rule val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun sinceLabel_namesTheMonth() {
    assertEquals("Since Mar 2025", sinceLabel(YearMonth.of(2025, 3), Locale.ENGLISH))
    assertEquals(
        sinceLabel(YearMonth.of(2025, 3)),
        sinceLabel(YearMonth.of(2025, 3), Locale.getDefault()),
    )
  }

  @Test
  fun showsTheLifetimeDistanceAndSince() {
    composeRule.setContent {
      PoolTrackTheme(darkTheme = true) {
        LifetimeCard(186.4, YearMonth.of(2025, 3), Modifier.testTag("x"), Locale.ENGLISH)
      }
    }

    composeRule.onNodeWithText("ALL TIME").assertIsDisplayed()
    composeRule.onNodeWithText("186.4").assertIsDisplayed()
    composeRule.onNodeWithText("Since Mar 2025").assertIsDisplayed()
  }

  @Test
  fun hasNoChip_withoutAFirstSwim() {
    composeRule.setContent { PoolTrackTheme(darkTheme = false) { LifetimeCard(0.0, null) } }

    composeRule.onNodeWithText("ALL TIME").assertIsDisplayed()
  }
}
