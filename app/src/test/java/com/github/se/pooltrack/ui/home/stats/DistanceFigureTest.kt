package com.github.se.pooltrack.ui.home.stats

import androidx.activity.ComponentActivity
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.github.se.pooltrack.ui.format.formatKm
import com.github.se.pooltrack.ui.format.formatSwimKm
import com.github.se.pooltrack.ui.theme.PoolTrackTheme
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class DistanceFigureTest {

  @get:Rule val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun formats() {
    assertEquals("7.4", formatKm(7.4, Locale.ENGLISH))
    assertEquals("186.4", formatKm(186.44, Locale.ENGLISH))
    assertEquals("1.25", formatSwimKm(1250, Locale.ENGLISH))
    assertEquals("0.75", formatSwimKm(750, Locale.ENGLISH))
    assertEquals(formatKm(1.5), formatKm(1.5, Locale.getDefault()))
    assertEquals(formatSwimKm(500), formatSwimKm(500, Locale.getDefault()))
  }

  @Test
  fun showsTheLabelTheValueTheUnitAndTheChip() {
    composeRule.setContent {
      PoolTrackTheme(darkTheme = true) {
        DistanceFigure(
            "ALL TIME",
            "186.4",
            Modifier.testTag("f"),
            unit = "km",
            chip = "Since Mar 2025",
        )
      }
    }

    composeRule.onNodeWithText("ALL TIME").assertIsDisplayed()
    composeRule.onNodeWithText("186.4").assertIsDisplayed()
    composeRule.onNodeWithText("km").assertIsDisplayed()
    composeRule.onNodeWithText("Since Mar 2025").assertIsDisplayed()
  }

  @Test
  fun hasNoChip_whenNoneIsGiven() {
    composeRule.setContent { PoolTrackTheme(darkTheme = false) { DistanceFigure("L", "1.0") } }

    composeRule.onNodeWithText("L").assertIsDisplayed()
  }
}
